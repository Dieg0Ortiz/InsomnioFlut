package com.insomnio.client;

import com.insomnio.Insomnio;
import com.insomnio.config.InsomnioConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Viñeta oscura según el nivel de insomnio. */
public final class InsomnioHud {
	private static final Identifier VINIETA = Insomnio.id("textures/gui/vinieta.png");

	/** Intensidad de la viñeta suavizada entre frames para que no salte al cambiar de nivel. */
	private static float vinietaActual;

	private InsomnioHud() {
	}

	public static void render(DrawContext ctx, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.options.hudHidden) {
			return;
		}
		int ancho = ctx.getScaledWindowWidth();
		int alto = ctx.getScaledWindowHeight();
		InsomnioConfig config = InsomnioConfig.get();

		float objetivo = switch (EstadoCliente.nivel()) {
			case 1 -> config.vinietaNivel1;
			case 2 -> config.vinietaNivel2;
			case 3 -> config.vinietaNivel3;
			default -> 0f;
		};
		vinietaActual = MathHelper.lerp(0.05f, vinietaActual, objetivo);
		if (vinietaActual > 0.01f) {
			// Latido lento: la viñeta respira un poco en niveles altos.
			float pulso = EstadoCliente.nivel() >= 2 ? 0.08f * MathHelper.sin((client.player.age + tickDelta) * 0.15f) : 0f;
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			RenderSystem.setShaderColor(1f, 1f, 1f, MathHelper.clamp(vinietaActual + pulso, 0f, 1f));
			ctx.drawTexture(VINIETA, 0, 0, 0, 0, ancho, alto, ancho, alto);
			RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
			RenderSystem.disableBlend();
		}
	}
}
