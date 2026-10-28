package com.insomnio.client;

import com.insomnio.Insomnio;
import com.insomnio.config.InsomnioConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Viñeta oscura según el nivel e icono de ojo junto a la hotbar. */
public final class InsomnioHud {
	private static final Identifier VINIETA = Insomnio.id("textures/gui/vinieta.png");
	private static final Identifier[] OJOS = {
			Insomnio.id("textures/gui/ojo_0.png"),
			Insomnio.id("textures/gui/ojo_1.png"),
			Insomnio.id("textures/gui/ojo_2.png"),
			Insomnio.id("textures/gui/ojo_3.png"),
	};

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

		float objetivo = switch (EstadoCliente.nivel) {
			case 1 -> config.vinietaNivel1;
			case 2 -> config.vinietaNivel2;
			case 3 -> config.vinietaNivel3;
			default -> 0f;
		};
		vinietaActual = MathHelper.lerp(0.05f, vinietaActual, objetivo);
		if (vinietaActual > 0.01f) {
			// Latido lento: la viñeta respira un poco en niveles altos.
			float pulso = EstadoCliente.nivel >= 2 ? 0.08f * MathHelper.sin((client.player.age + tickDelta) * 0.15f) : 0f;
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			RenderSystem.setShaderColor(1f, 1f, 1f, MathHelper.clamp(vinietaActual + pulso, 0f, 1f));
			ctx.drawTexture(VINIETA, 0, 0, 0, 0, ancho, alto, ancho, alto);
			RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
			RenderSystem.disableBlend();
		}

		if (config.hudMostrarOjo && !client.player.isSpectator()) {
			int x = ancho / 2 + 96 + config.hudOjoOffsetX;
			int y = alto - 20 + config.hudOjoOffsetY;
			RenderSystem.enableBlend();
			ctx.drawTexture(OJOS[MathHelper.clamp(EstadoCliente.nivel, 0, 3)], x, y, 0, 0, 16, 16, 16, 16);
			RenderSystem.disableBlend();
		}
	}
}
