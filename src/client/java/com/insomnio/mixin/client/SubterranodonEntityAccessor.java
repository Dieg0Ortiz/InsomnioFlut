package com.insomnio.mixin.client;

import com.github.alexmodguy.alexscaves.server.entity.living.SubterranodonEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Acceso a los campos de animación del Subterranodon de Alex's Caves (no se modifica su comportamiento).
 * Sus nombres no pasan por mappings de Minecraft, por eso remap = false.
 */
@Mixin(value = SubterranodonEntity.class, remap = false)
public interface SubterranodonEntityAccessor {
	@Accessor("flyProgress")
	void insomnio$setFlyProgress(float valor);

	@Accessor("prevFlyProgress")
	void insomnio$setPrevFlyProgress(float valor);

	@Accessor("hoverProgress")
	void insomnio$setHoverProgress(float valor);

	@Accessor("prevHoverProgress")
	void insomnio$setPrevHoverProgress(float valor);

	@Accessor("flapAmount")
	void insomnio$setFlapAmount(float valor);

	@Accessor("prevFlapAmount")
	void insomnio$setPrevFlapAmount(float valor);

	@Accessor("flightPitch")
	void insomnio$setFlightPitch(float valor);

	@Accessor("prevFlightPitch")
	void insomnio$setPrevFlightPitch(float valor);

	@Accessor("flightRoll")
	void insomnio$setFlightRoll(float valor);

	@Accessor("prevFlightRoll")
	void insomnio$setPrevFlightRoll(float valor);

	@Accessor("tailYaw")
	void insomnio$setTailYaw(float valor);

	@Accessor("prevTailYaw")
	void insomnio$setPrevTailYaw(float valor);
}
