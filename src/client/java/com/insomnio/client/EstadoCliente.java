package com.insomnio.client;

/** Estado del jugador local recibido del servidor. */
public final class EstadoCliente {
	public static int nivel;

	private EstadoCliente() {
	}

	public static void reiniciar() {
		nivel = 0;
	}
}
