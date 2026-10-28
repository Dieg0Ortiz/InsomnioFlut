package com.insomnio.sueno;

/**
 * Datos de insomnio guardados en el NBT del jugador (implementado por {@code PlayerEntityMixin}).
 * Persisten al reconectar; al morir el jugador nuevo empieza en 0 porque no se copian.
 */
public interface InsomnioJugador {
	long insomnio$getTicksSinDormir();

	void insomnio$setTicksSinDormir(long ticks);
}
