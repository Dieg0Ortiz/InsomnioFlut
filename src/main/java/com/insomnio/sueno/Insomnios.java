package com.insomnio.sueno;

import com.insomnio.Insomnio;
import com.insomnio.config.InsomnioConfig;
import com.insomnio.registro.InsomnioEfectos;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.GameRules;

/**
 * Contador de insomnio por jugador, el efecto de estado "Insomnio" y los efectos adicionales.
 * El contador de días sin dormir aplica el efecto con duración infinita; también puede darse con
 * {@code /effect} (temporal), y entonces manda el nivel más alto de los dos.
 */
public final class Insomnios {
	public static final int NIVEL_MAX = 3;

	private Insomnios() {
	}

	public static long getTicks(PlayerEntity jugador) {
		return ((InsomnioJugador) jugador).insomnio$getTicksSinDormir();
	}

	public static void setTicks(PlayerEntity jugador, long ticks) {
		((InsomnioJugador) jugador).insomnio$setTicksSinDormir(ticks);
	}

	public static int nivelDeTicks(long ticks) {
		InsomnioConfig config = InsomnioConfig.get();
		for (int nivel = NIVEL_MAX; nivel >= 1; nivel--) {
			if (ticks >= config.ticksNivel(nivel)) {
				return nivel;
			}
		}
		return 0;
	}

	/** Nivel del efecto Insomnio (0 si no lo tiene). En el cliente solo existe este dato. */
	public static int nivelEfecto(PlayerEntity jugador) {
		StatusEffectInstance efecto = jugador.getStatusEffect(InsomnioEfectos.INSOMNIO);
		return efecto == null ? 0 : Math.min(NIVEL_MAX, efecto.getAmplifier() + 1);
	}

	/**
	 * Nivel efectivo: el mayor entre el efecto y el contador. El contador cubre el tick en que la leche
	 * quita el efecto antes de que se vuelva a aplicar, para que las pesadillas no se desvanezcan.
	 */
	public static int getNivel(PlayerEntity jugador) {
		return Math.max(nivelEfecto(jugador), nivelDeTicks(getTicks(jugador)));
	}

	/** Coloca el contador justo al inicio del nivel indicado (comando de debug y Té de Valeriana). */
	public static void setNivel(ServerPlayerEntity jugador, int nivel) {
		setTicks(jugador, InsomnioConfig.get().ticksNivel(Math.max(0, Math.min(NIVEL_MAX, nivel))));
		jugador.removeStatusEffect(InsomnioEfectos.INSOMNIO);
		actualizarEfecto(jugador);
	}

	public static void resetear(ServerPlayerEntity jugador) {
		setTicks(jugador, 0);
		jugador.removeStatusEffect(InsomnioEfectos.INSOMNIO);
	}

	/** Mantiene el efecto infinito al nivel que marca el contador, sin pisar un efecto temporal más alto. */
	public static void actualizarEfecto(ServerPlayerEntity jugador) {
		int contador = nivelDeTicks(getTicks(jugador));
		StatusEffectInstance actual = jugador.getStatusEffect(InsomnioEfectos.INSOMNIO);
		if (actual != null) {
			int nivelActual = actual.getAmplifier() + 1;
			if (actual.isInfinite() ? nivelActual == contador : nivelActual >= contador) {
				return;
			}
			jugador.removeStatusEffect(InsomnioEfectos.INSOMNIO);
		}
		if (contador > 0) {
			jugador.addStatusEffect(new StatusEffectInstance(InsomnioEfectos.INSOMNIO, StatusEffectInstance.INFINITE, contador - 1, false, false, true));
		}
	}

	public static void registrar() {
		ServerLifecycleEvents.SERVER_STARTED.register(Insomnios::configurarMundo);
		ServerTickEvents.END_SERVER_TICK.register(Insomnios::tick);

		// Morir resetea el contador (el jugador nuevo no copia el valor); volver del End sí lo conserva.
		ServerPlayerEvents.COPY_FROM.register((viejo, nuevo, vivo) -> {
			if (vivo) {
				setTicks(nuevo, getTicks(viejo));
			}
		});

		// Dormir en cama al menos los 5 s que pide vanilla resetea el contador y quita el efecto.
		EntitySleepEvents.STOP_SLEEPING.register((entidad, pos) -> {
			if (entidad instanceof ServerPlayerEntity jugador && jugador.getSleepTimer() >= 100) {
				resetear(jugador);
			}
		});

		EntitySleepEvents.ALLOW_SLEEPING.register((jugador, pos) -> {
			if (!jugador.getWorld().isClient && getNivel(jugador) >= 3 && !Descanso.puedeDormirEnDelirio(jugador, pos)) {
				jugador.sendMessage(Text.translatable("mensaje.insomnio.no_puedes_dormir").formatted(Formatting.DARK_PURPLE), true);
				return PlayerEntity.SleepFailureReason.OTHER_PROBLEM;
			}
			return null;
		});
	}

	private static void configurarMundo(MinecraftServer server) {
		EstadoMundoInsomnio estado = EstadoMundoInsomnio.de(server);
		if (!estado.isInicializado()) {
			if (InsomnioConfig.get().desactivarPhantomsVanilla) {
				server.getGameRules().get(GameRules.DO_INSOMNIA).set(false, server);
				Insomnio.LOGGER.info("doInsomnia=false: las pesadillas reemplazan a los phantoms en este mundo");
			}
			estado.marcarInicializado();
		}
	}

	private static void tick(MinecraftServer server) {
		for (ServerPlayerEntity jugador : server.getPlayerManager().getPlayerList()) {
			if (!jugador.isAlive()) {
				continue;
			}
			if (!jugador.isSleeping()) {
				setTicks(jugador, getTicks(jugador) + 1);
			}
			actualizarEfecto(jugador);
			aplicarEfectos(jugador);
		}
	}

	/** Efectos adicionales según el nivel, aparte del propio Insomnio. */
	private static void aplicarEfectos(ServerPlayerEntity jugador) {
		if (jugador.isCreative() || jugador.isSpectator()) {
			return;
		}
		int nivel = getNivel(jugador);
		InsomnioConfig config = InsomnioConfig.get();
		int edad = jugador.age;

		if (nivel >= 2 && edad % config.intervaloEfectosNivel2 == 0
				&& jugador.getRandom().nextDouble() < config.probabilidadEfectosNivel2) {
			jugador.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, config.duracionLentitudFatiga, 0, true, false, true));
			jugador.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, config.duracionLentitudFatiga, 0, true, false, true));
		}
		if (nivel >= 3) {
			if (edad % config.intervaloOscuridadNivel3 == 0) {
				jugador.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, config.duracionOscuridadNivel3, 0, true, false, true));
			}
			if (edad % config.intervaloNauseaNivel3 == 0) {
				jugador.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, config.duracionNauseaNivel3, 0, true, false, true));
			}
		}
	}
}
