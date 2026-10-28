package com.insomnio.mixin.client;

import com.insomnio.Insomnio;
import com.insomnio.registro.InsomnioEfectos;
import com.insomnio.sueno.Insomnios;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.SpriteAtlasHolder;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.StatusEffectSpriteManager;
import net.minecraft.entity.effect.StatusEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Un icono por nivel para el efecto Insomnio: insomnio (I), insomnio_2 (II) e insomnio_3 (III).
 * Vanilla solo dibuja los efectos del jugador local, así que basta con leer su nivel.
 */
@Mixin(StatusEffectSpriteManager.class)
public abstract class StatusEffectSpriteManagerMixin extends SpriteAtlasHolder {
	private StatusEffectSpriteManagerMixin() {
		super(null, null, null);
	}

	@Inject(method = "getSprite(Lnet/minecraft/entity/effect/StatusEffect;)Lnet/minecraft/client/texture/Sprite;", at = @At("HEAD"), cancellable = true)
	private void insomnio$iconoPorNivel(StatusEffect efecto, CallbackInfoReturnable<Sprite> cir) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (efecto == InsomnioEfectos.INSOMNIO && client.player != null) {
			int nivel = Insomnios.nivelEfecto(client.player);
			if (nivel >= 2) {
				cir.setReturnValue(getSprite(Insomnio.id("insomnio_" + nivel)));
			}
		}
	}
}
