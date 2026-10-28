package com.insomnio.client;

import com.insomnio.config.InsomnioConfig;
import com.insomnio.registro.InsomnioSonidos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.random.Random;

/** Aleteos y susurros ocasionales alrededor del jugador mientras no duerme. Solo los oye el jugador local. */
public final class SonidosAmbiente {
	private SonidosAmbiente() {
	}

	public static void tick(MinecraftClient client) {
		ClientPlayerEntity jugador = client.player;
		if (jugador == null || client.world == null || client.isPaused() || EstadoCliente.nivel() <= 0) {
			return;
		}
		Random random = jugador.getRandom();
		if (random.nextDouble() >= InsomnioConfig.get().probabilidadSonidoAmbiente * EstadoCliente.nivel()) {
			return;
		}
		SoundEvent sonido = random.nextBoolean() ? InsomnioSonidos.ALETEO : InsomnioSonidos.SUSURRO;
		// En un punto aleatorio a unos bloques, para que parezca venir de algún lado.
		double angulo = random.nextDouble() * Math.PI * 2;
		double distancia = 4 + random.nextDouble() * 6;
		double x = jugador.getX() + Math.cos(angulo) * distancia;
		double y = jugador.getEyeY() + random.nextDouble() * 4 - 1;
		double z = jugador.getZ() + Math.sin(angulo) * distancia;
		float tono = 0.7f + random.nextFloat() * 0.3f;
		client.world.playSound(x, y, z, sonido, SoundCategory.AMBIENT, 0.6f, tono, false);
	}
}
