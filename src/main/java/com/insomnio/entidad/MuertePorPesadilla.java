package com.insomnio.entidad;

import com.insomnio.Insomnio;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Daño "pesadilla" y seguimiento de los jugadores soltados desde el cielo: si mueren por la caída (o al vacío),
 * el daño se reemplaza por el nuestro para que el mensaje sea "&lt;jugador&gt; fue llevado por sus pesadillas".
 */
public final class MuertePorPesadilla {
	public static final RegistryKey<DamageType> PESADILLA = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Insomnio.id("pesadilla"));
	/** Tiempo máximo que dura la marca de "soltado" si el jugador nunca toca el suelo (p. ej. Caída Lenta). */
	private static final int TICKS_MARCA = 600;

	private record Marca(@Nullable UUID pesadilla, long expira) {
	}

	private static final Map<UUID, Marca> SOLTADOS = new HashMap<>();

	private MuertePorPesadilla() {
	}

	public static DamageSource fuente(World mundo, @Nullable Entity pesadilla) {
		return new DamageSource(mundo.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(PESADILLA), pesadilla);
	}

	public static void marcarSoltado(ServerPlayerEntity jugador, PesadillaEntity pesadilla) {
		SOLTADOS.put(jugador.getUuid(), new Marca(pesadilla.getUuid(), jugador.getServer().getTicks() + TICKS_MARCA));
	}

	public static void registrar() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entidad, fuente, cantidad) -> {
			if (!(entidad instanceof ServerPlayerEntity jugador)) {
				return true;
			}
			Marca marca = SOLTADOS.get(jugador.getUuid());
			if (marca == null || !(fuente.isIn(DamageTypeTags.IS_FALL) || fuente.isOf(DamageTypes.OUT_OF_WORLD))) {
				return true;
			}
			SOLTADOS.remove(jugador.getUuid());
			Entity pesadilla = marca.pesadilla() == null ? null : jugador.getServerWorld().getEntity(marca.pesadilla());
			jugador.damage(fuente(jugador.getWorld(), pesadilla), cantidad);
			return false;
		});

		ServerTickEvents.END_SERVER_TICK.register(MuertePorPesadilla::limpiar);
	}

	private static void limpiar(MinecraftServer server) {
		long ahora = server.getTicks();
		SOLTADOS.entrySet().removeIf(entrada -> {
			ServerPlayerEntity jugador = server.getPlayerManager().getPlayer(entrada.getKey());
			// La marca se pierde al aterrizar sin morir, al caer al agua o al expirar.
			return jugador == null || !jugador.isAlive() || ahora > entrada.getValue().expira()
					|| ((jugador.isOnGround() || jugador.isTouchingWater()) && jugador.fallDistance == 0f);
		});
	}
}
