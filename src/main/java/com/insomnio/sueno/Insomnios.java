package com.insomnio.sueno;

import com.insomnio.Insomnio;
import com.insomnio.config.InsomnioConfig;
import com.insomnio.red.InsomnioRed;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.GameRules;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Contador de insomnio por jugador, niveles, efectos y sincronización con el cliente. */
public final class Insomnios {
	public static final int NIVEL_MAX = 3;

	/** Último nivel enviado a cada jugador, para sincronizar solo cuando cambia. */
	private static final Map<UUID, Integer> NIVEL_ENVIADO = new HashMap<>();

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

	public static int getNivel(PlayerEntity jugador) {
		return nivelDeTicks(getTicks(jugador));
	}

	/** Coloca el contador justo al inicio del nivel indicado (comando de debug y Té de Valeriana). */
	public static void setNivel(ServerPlayerEntity jugador, int nivel) {
		setTicks(jugador, InsomnioConfig.get().ticksNivel(Math.max(0, Math.min(NIVEL_MAX, nivel))));
		sincronizar(jugador);
	}

	public static void resetear(ServerPlayerEntity jugador) {
		setTicks(jugador, 0);
		sincronizar(jugador);
	}

	public static void sincronizar(ServerPlayerEntity jugador) {
		int nivel = getNivel(jugador);
		Integer anterior = NIVEL_ENVIADO.put(jugador.getUuid(), nivel);
		if (anterior == null || anterior != nivel) {
			InsomnioRed.enviarNivel(jugador, nivel);
		}
	}

	public static void registrar() {
		ServerLifecycleEvents.SERVER_STARTED.register(Insomnios::configurarMundo);
		ServerTickEvents.END_SERVER_TICK.register(Insomnios::tick);

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			NIVEL_ENVIADO.remove(handler.player.getUuid());
			sincronizar(handler.player);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> NIVEL_ENVIADO.remove(handler.player.getUuid()));

		// Morir resetea el contador (el jugador nuevo no copia el valor); volver del End sí lo conserva.
		ServerPlayerEvents.COPY_FROM.register((viejo, nuevo, vivo) -> {
			if (vivo) {
				setTicks(nuevo, getTicks(viejo));
			}
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((viejo, nuevo, vivo) -> {
			NIVEL_ENVIADO.remove(nuevo.getUuid());
			sincronizar(nuevo);
		});

		// Dormir en cama al menos los 5 s que pide vanilla resetea el contador.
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
			if (jugador.isAlive() && !jugador.isSleeping()) {
				setTicks(jugador, getTicks(jugador) + 1);
			}
			sincronizar(jugador);
			aplicarEfectos(jugador);
		}
	}

	private static void aplicarEfectos(ServerPlayerEntity jugador) {
		if (jugador.isCreative() || jugador.isSpectator() || !jugador.isAlive()) {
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
