package com.insomnio.client;

import com.insomnio.Insomnio;
import com.insomnio.config.InsomnioConfig;
import com.insomnio.red.InsomnioRed;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

/**
 * QTE del forcejeo en el cliente: lee la tecla configurada, manda pulsos al servidor y dibuja la barra.
 * <p>
 * La tecla se lee directo del teclado en vez de registrar un KeyBinding: el ESPACIO por defecto ya es la tecla de
 * salto, y dos KeyBindings en la misma tecla hacen que vanilla solo active uno (se rompería el salto). El progreso
 * real lo calcula el servidor; aquí solo se muestra el último valor recibido.
 */
public final class Forcejeo {
	private static float progreso = -1f;
	private static float progresoMostrado;
	private static boolean teclaAntes;
	private static InputUtil.Key tecla;
	private static String teclaConfigurada;

	private Forcejeo() {
	}

	public static void recibirProgreso(float valor) {
		if (progreso < 0 && valor >= 0) {
			progresoMostrado = valor;
		}
		progreso = valor;
	}

	public static void reiniciar() {
		progreso = -1f;
	}

	public static InputUtil.Key tecla() {
		String configurada = InsomnioConfig.get().teclaForcejeo;
		if (tecla == null || !configurada.equals(teclaConfigurada)) {
			teclaConfigurada = configurada;
			try {
				tecla = InputUtil.fromTranslationKey(configurada);
			} catch (IllegalArgumentException e) {
				Insomnio.LOGGER.warn("teclaForcejeo inválida '{}', se usa ESPACIO", configurada);
				tecla = InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_SPACE);
			}
		}
		return tecla;
	}

	private static boolean teclaPulsada(MinecraftClient client) {
		InputUtil.Key k = tecla();
		long ventana = client.getWindow().getHandle();
		if (k.getCategory() == InputUtil.Type.MOUSE) {
			return GLFW.glfwGetMouseButton(ventana, k.getCode()) == GLFW.GLFW_PRESS;
		}
		return InputUtil.isKeyPressed(ventana, k.getCode());
	}

	public static void tick(MinecraftClient client) {
		boolean activo = progreso >= 0 && EfectosCarga.estaCargado(client) && client.currentScreen == null;
		if (!EfectosCarga.estaCargado(client)) {
			progreso = -1f;
		}
		boolean pulsada = activo && teclaPulsada(client);
		if (pulsada && !teclaAntes) {
			ClientPlayNetworking.send(InsomnioRed.PULSO, PacketByteBufs.empty());
		}
		teclaAntes = pulsada;
	}

	public static Text avisoForcejeo() {
		return Text.translatable("mensaje.insomnio.forcejea", tecla().getLocalizedText().copy().formatted(Formatting.YELLOW));
	}

	public static void render(DrawContext ctx, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (progreso < 0 || client.options.hudHidden || !EfectosCarga.estaCargado(client)) {
			return;
		}
		progresoMostrado = MathHelper.lerp(0.35f, progresoMostrado, progreso);
		int ancho = 140, alto = 9;
		int x = (ctx.getScaledWindowWidth() - ancho) / 2;
		int y = ctx.getScaledWindowHeight() / 2 + 28;

		// La barra tiembla más cuanto más vacía está.
		float urgencia = 1f - progresoMostrado;
		int temblor = Math.round(MathHelper.sin((client.player.age + tickDelta) * 1.9f) * 2f * urgencia);
		x += temblor;

		ctx.fill(x - 1, y - 1, x + ancho + 1, y + alto + 1, 0xFF000000);
		ctx.fill(x, y, x + ancho, y + alto, 0xFF2A0F1E);
		int lleno = Math.round(ancho * MathHelper.clamp(progresoMostrado, 0f, 1f));
		int color = progresoMostrado > 0.75f ? 0xFFE8E2EE : progresoMostrado > 0.4f ? 0xFFB07CFF : 0xFFC0203A;
		ctx.fill(x, y, x + lleno, y + alto, color);

		Text texto = avisoForcejeo();
		int anchoTexto = client.textRenderer.getWidth(texto);
		ctx.drawTextWithShadow(client.textRenderer, texto, (ctx.getScaledWindowWidth() - anchoTexto) / 2 + temblor, y - 12, 0xFFFFFFFF);
	}
}
