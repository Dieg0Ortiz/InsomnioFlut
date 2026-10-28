package com.insomnio.client;

import com.insomnio.sueno.Insomnios;
import net.minecraft.client.MinecraftClient;

/** Estado del jugador local. El nivel sale del efecto Insomnio, que vanilla ya sincroniza. */
public final class EstadoCliente {
	private EstadoCliente() {
	}

	public static int nivel() {
		MinecraftClient client = MinecraftClient.getInstance();
		return client.player == null ? 0 : Insomnios.nivelEfecto(client.player);
	}
}
