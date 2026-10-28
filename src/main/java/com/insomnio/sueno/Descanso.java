package com.insomnio.sueno;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

/** Reglas para poder dormir estando en Delirio (nivel 3). */
public final class Descanso {
	private Descanso() {
	}

	public static boolean puedeDormirEnDelirio(PlayerEntity jugador, BlockPos cama) {
		return false;
	}
}
