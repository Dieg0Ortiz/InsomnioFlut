package com.insomnio.mixin.client;

import com.insomnio.client.EfectosCarga;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tiembla la cámara mientras una pesadilla te carga. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Inject(method = "tiltViewWhenHurt", at = @At("TAIL"))
	private void insomnio$temblar(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
		EfectosCarga.aplicarTemblor(matrices, tickDelta);
	}
}
