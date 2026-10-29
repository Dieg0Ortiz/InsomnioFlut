package com.insomnio.luz;

import com.insomnio.config.InsomnioConfig;
import com.insomnio.item.FarolVigiliaItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Luz que ahuyenta a las pesadillas: la del mundo más la zona segura de los Faroles de Vigilia encendidos (en la mano o colocados). */
public final class LuzSegura {
	private LuzSegura() {
	}

	public static int nivelLuz(World mundo, Vec3d pos) {
		int luz = mundo.getLightLevel(BlockPos.ofFloored(pos));
		return dentroDeFarol(mundo, pos) || FarolesColocados.cerca(mundo, pos, InsomnioConfig.get().radioFarol) ? Math.max(luz, 15) : luz;
	}

	public static boolean esSegura(World mundo, Vec3d pos) {
		return nivelLuz(mundo, pos) >= InsomnioConfig.get().luzSegura;
	}

	/** El jugador está protegido si la luz en sus pies o en su cabeza llega al umbral. */
	public static boolean protegido(PlayerEntity jugador) {
		return esSegura(jugador.getWorld(), jugador.getPos()) || esSegura(jugador.getWorld(), jugador.getEyePos());
	}

	private static boolean dentroDeFarol(World mundo, Vec3d pos) {
		double radio = InsomnioConfig.get().radioFarol;
		for (PlayerEntity jugador : mundo.getPlayers()) {
			if (!jugador.isSpectator() && jugador.squaredDistanceTo(pos) <= radio * radio && FarolVigiliaItem.llevaFarolEncendido(jugador)) {
				return true;
			}
		}
		return false;
	}
}
