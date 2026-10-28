package com.insomnio.client;

import com.insomnio.Insomnio;
import com.insomnio.client.render.MarionetaSubterranodon;
import com.insomnio.item.FarolVigiliaItem;
import com.insomnio.registro.InsomnioBloques;
import com.insomnio.registro.InsomnioItems;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import com.insomnio.client.render.PesadillaRenderer;
import com.insomnio.client.render.TexturaPesadilla;
import com.insomnio.red.InsomnioRed;
import com.insomnio.registro.InsomnioEntidades;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class InsomnioClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(InsomnioRed.NIVEL, (client, handler, buf, sender) -> {
			int nivel = buf.readVarInt();
			client.execute(() -> EstadoCliente.nivel = nivel);
		});
		ClientPlayNetworking.registerGlobalReceiver(InsomnioRed.FORCEJEO, (client, handler, buf, sender) -> {
			float progreso = buf.readFloat();
			client.execute(() -> Forcejeo.recibirProgreso(progreso));
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			EstadoCliente.reiniciar();
			Forcejeo.reiniciar();
			MarionetaSubterranodon.liberar();
		});

		EntityRendererRegistry.register(InsomnioEntidades.PESADILLA, PesadillaRenderer::new);
		BlockRenderLayerMap.INSTANCE.putBlock(InsomnioBloques.ATRAPASUENOS, RenderLayer.getCutout());
		ModelPredicateProviderRegistry.register(InsomnioItems.FAROL_VIGILIA, Insomnio.id("encendido"),
				(stack, mundo, entidad, semilla) -> FarolVigiliaItem.encendido(stack) ? 1f : 0f);
		TexturaPesadilla.registrar();

		HudRenderCallback.EVENT.register(InsomnioHud::render);
		HudRenderCallback.EVENT.register(Forcejeo::render);
		ClientTickEvents.END_CLIENT_TICK.register(SonidosAmbiente::tick);
		ClientTickEvents.END_CLIENT_TICK.register(EfectosCarga::tick);
		ClientTickEvents.END_CLIENT_TICK.register(Forcejeo::tick);
	}
}
