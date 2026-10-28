package com.insomnio.client.render;

import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.living.SubterranodonEntity;
import com.insomnio.entidad.PesadillaEntity;
import com.insomnio.mixin.client.SubterranodonEntityAccessor;
import net.minecraft.world.World;

/**
 * Un SubterranodonEntity que solo existe en el cliente (nunca se añade al mundo). Antes de animar el modelo de
 * Alex's Caves se le copian los valores de animación de la pesadilla, así SubterranodonModel#setupAnim lee los
 * nuestros sin tener que heredar de la entidad de AC.
 */
public final class MarionetaSubterranodon {
	private static SubterranodonEntity marioneta;

	private MarionetaSubterranodon() {
	}

	public static SubterranodonEntity preparar(PesadillaEntity pesadilla) {
		World mundo = pesadilla.getWorld();
		if (marioneta == null || marioneta.getWorld() != mundo) {
			marioneta = new SubterranodonEntity(ACEntityRegistry.SUBTERRANODON.get(), mundo);
		}
		SubterranodonEntity m = marioneta;
		m.age = pesadilla.age;
		m.bodyYaw = pesadilla.bodyYaw;
		m.prevBodyYaw = pesadilla.prevBodyYaw;
		m.headYaw = pesadilla.headYaw;
		m.prevHeadYaw = pesadilla.prevHeadYaw;
		m.setYaw(pesadilla.getYaw());
		m.prevYaw = pesadilla.prevYaw;
		m.setPitch(pesadilla.getPitch());
		m.prevPitch = pesadilla.prevPitch;
		m.setFlying(true);

		boolean suspendida = pesadilla.getEstado() == PesadillaEntity.Estado.ATURDIDA;
		SubterranodonEntityAccessor a = (SubterranodonEntityAccessor) m;
		a.insomnio$setFlyProgress(5f);
		a.insomnio$setPrevFlyProgress(5f);
		a.insomnio$setHoverProgress(suspendida ? 5f : 0f);
		a.insomnio$setPrevHoverProgress(suspendida ? 5f : 0f);
		a.insomnio$setFlapAmount(pesadilla.aleteo);
		a.insomnio$setPrevFlapAmount(pesadilla.aleteoPrevio);
		a.insomnio$setFlightPitch(pesadilla.pitchVuelo);
		a.insomnio$setPrevFlightPitch(pesadilla.pitchVueloPrevio);
		a.insomnio$setFlightRoll(pesadilla.rollVuelo);
		a.insomnio$setPrevFlightRoll(pesadilla.rollVueloPrevio);
		a.insomnio$setTailYaw(pesadilla.colaYaw);
		a.insomnio$setPrevTailYaw(pesadilla.colaYawPrevio);
		return m;
	}

	/** Al salir del mundo se suelta la referencia para no retener el ClientWorld anterior. */
	public static void liberar() {
		marioneta = null;
	}
}
