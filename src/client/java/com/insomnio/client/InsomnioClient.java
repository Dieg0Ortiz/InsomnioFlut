package com.insomnio.client;

import com.insomnio.red.InsomnioRed;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class InsomnioClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(InsomnioRed.NIVEL, (client, handler, buf, sender) -> {
			int nivel = buf.readVarInt();
			client.execute(() -> EstadoCliente.nivel = nivel);
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> EstadoCliente.reiniciar());

		HudRenderCallback.EVENT.register(InsomnioHud::render);
		ClientTickEvents.END_CLIENT_TICK.register(SonidosAmbiente::tick);
	}
}
