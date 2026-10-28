package com.insomnio.entidad;

import com.insomnio.config.InsomnioConfig;
import com.insomnio.luz.LuzSegura;
import com.insomnio.registro.InsomnioEntidades;
import com.insomnio.sueno.Insomnios;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.RaycastContext;

/**
 * Hace aparecer pesadillas cerca de cada jugador con insomnio: de noche o donde la luz sea baja, fuera de su campo
 * de visión y hasta el máximo de su nivel.
 */
public final class GeneradorPesadillas {
	private static final int INTENTOS = 12;

	private GeneradorPesadillas() {
	}

	public static void registrar() {
		ServerTickEvents.END_SERVER_TICK.register(GeneradorPesadillas::tick);
	}

	private static void tick(MinecraftServer server) {
		InsomnioConfig config = InsomnioConfig.get();
		if (server.getTicks() % config.intervaloSpawn != 0) {
			return;
		}
		for (ServerPlayerEntity jugador : server.getPlayerManager().getPlayerList()) {
			intentarGenerar(jugador, config);
		}
	}

	public static int contarPesadillasDe(ServerPlayerEntity jugador) {
		return jugador.getServerWorld().getEntitiesByClass(PesadillaEntity.class,
				jugador.getBoundingBox().expand(128), p -> p.esSonador(jugador)).size();
	}

	private static void intentarGenerar(ServerPlayerEntity jugador, InsomnioConfig config) {
		ServerWorld mundo = jugador.getServerWorld();
		if (!jugador.isAlive() || jugador.isCreative() || jugador.isSpectator() || jugador.isSleeping()
				|| mundo.getDifficulty() == Difficulty.PEACEFUL) {
			return;
		}
		int nivel = Insomnios.getNivel(jugador);
		if (nivel <= 0 || contarPesadillasDe(jugador) >= config.maxPesadillas(nivel)) {
			return;
		}
		boolean oscuro = !mundo.isDay() || mundo.getLightLevel(jugador.getBlockPos()) <= config.luzMaximaSpawn;
		if (!oscuro || jugador.getRandom().nextDouble() >= config.probabilidadSpawn) {
			return;
		}

		Vec3d posicion = buscarPosicion(jugador, nivel);
		if (posicion == null) {
			return;
		}
		PesadillaEntity pesadilla = InsomnioEntidades.PESADILLA.create(mundo);
		if (pesadilla == null) {
			return;
		}
		pesadilla.setSonador(jugador.getUuid());
		pesadilla.refreshPositionAndAngles(posicion.x, posicion.y, posicion.z, jugador.getRandom().nextFloat() * 360f, 0f);
		mundo.spawnEntity(pesadilla);
		pesadilla.anunciarAparicion();
	}

	/** Un punto detrás del jugador (fuera de su vista), en el aire, sin sol directo. */
	private static Vec3d buscarPosicion(ServerPlayerEntity jugador, int nivel) {
		ServerWorld mundo = jugador.getServerWorld();
		Random random = jugador.getRandom();
		Vec3d mirada = jugador.getRotationVec(1f).multiply(1, 0, 1).normalize();
		double distanciaMin = nivel == 1 ? 30 : 20;

		for (int i = 0; i < INTENTOS; i++) {
			double angulo = Math.toRadians(jugador.getYaw() + 90 + 180) + (random.nextDouble() - 0.5) * 2.4;
			double distancia = distanciaMin + random.nextDouble() * 10;
			Vec3d direccion = new Vec3d(Math.cos(angulo), 0, Math.sin(angulo));
			if (mirada.lengthSquared() > 0 && direccion.dotProduct(mirada) > 0.2) {
				continue;
			}
			double altura = 8 + random.nextDouble() * 8;
			Vec3d ojos = jugador.getEyePos();
			HitResult techo = mundo.raycast(new RaycastContext(ojos, ojos.add(0, altura, 0),
					RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, jugador));
			if (techo.getType() != HitResult.Type.MISS) {
				altura = Math.max(1.5, techo.getPos().y - ojos.y - 2);
			}
			Vec3d candidato = ojos.add(direccion.multiply(distancia)).add(0, altura, 0);
			BlockPos pos = BlockPos.ofFloored(candidato);
			if (!mundo.isAir(pos) || !mundo.isAir(pos.up()) || !mundo.getWorldBorder().contains(pos)) {
				continue;
			}
			if ((mundo.isDay() && mundo.isSkyVisible(pos)) || LuzSegura.esSegura(mundo, candidato)) {
				continue;
			}
			return new Vec3d(MathHelper.floor(candidato.x) + 0.5, pos.getY(), MathHelper.floor(candidato.z) + 0.5);
		}
		return null;
	}
}
