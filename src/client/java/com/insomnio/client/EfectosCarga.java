package com.insomnio.client;

import com.insomnio.entidad.PesadillaEntity;
import com.insomnio.registro.InsomnioSonidos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Efectos del jugador local mientras una pesadilla lo carga: temblor de cámara, latidos y aviso. */
public final class EfectosCarga {
	private static int ticksCargado;

	private EfectosCarga() {
	}

	public static boolean estaCargado(MinecraftClient client) {
		return client.player != null && client.player.getVehicle() instanceof PesadillaEntity;
	}

	public static void tick(MinecraftClient client) {
		ClientPlayerEntity jugador = client.player;
		if (jugador == null || client.isPaused()) {
			return;
		}
		if (!estaCargado(client)) {
			ticksCargado = 0;
			return;
		}
		if (ticksCargado == 0) {
			// Reemplaza el "Pulsa Shift para bajar" de vanilla: aquí no sirve.
			client.inGameHud.setOverlayMessage(Text.translatable("mensaje.insomnio.te_llevan").formatted(Formatting.DARK_RED)
					.append(" ").append(Forcejeo.avisoForcejeo()), false);
		}
		int intervalo = EstadoCliente.nivel() >= 3 ? 9 : 13;
		if (ticksCargado % intervalo == 0) {
			client.getSoundManager().play(PositionedSoundInstance.master(InsomnioSonidos.LATIDO, 1f, 1.2f));
		}
		ticksCargado++;
	}

	public static void aplicarTemblor(MatrixStack matrices, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (!estaCargado(client)) {
			return;
		}
		float t = ticksCargado + tickDelta;
		float fuerza = Math.min(1f, t / 20f) * (EstadoCliente.nivel() >= 3 ? 1.6f : 1f);
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(t * 2.3f) * 1.5f * fuerza));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.sin(t * 3.1f + 1f) * 1.0f * fuerza));
	}
}
