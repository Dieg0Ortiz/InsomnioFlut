package com.insomnio.sueno;

import com.insomnio.config.InsomnioConfig;
import com.insomnio.registro.InsomnioBloques;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Reglas para poder dormir estando en Delirio (nivel 3). */
public final class Descanso {
	private Descanso() {
	}

	/** En Delirio solo se duerme si hay un Atrapasueños cerca de la cama. */
	public static boolean puedeDormirEnDelirio(PlayerEntity jugador, BlockPos cama) {
		World mundo = jugador.getWorld();
		int radio = InsomnioConfig.get().radioAtrapasuenos;
		for (BlockPos pos : BlockPos.iterate(cama.add(-radio, -radio, -radio), cama.add(radio, radio, radio))) {
			if (mundo.getBlockState(pos).isOf(InsomnioBloques.ATRAPASUENOS)) {
				return true;
			}
		}
		return false;
	}
}
