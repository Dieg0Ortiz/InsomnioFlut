package com.insomnio.client;

import com.insomnio.Insomnio;
import com.insomnio.item.FarolVigiliaItem;
import com.insomnio.registro.InsomnioBloques;
import com.insomnio.registro.InsomnioItems;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import com.insomnio.client.render.PesadillaModelo;
import com.insomnio.client.render.PesadillaRenderer;
import com.insomnio.red.InsomnioRed;
import com.insomnio.registro.InsomnioEntidades;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class InsomnioClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(InsomnioRed.FORCEJEO, (client, handler, buf, sender) -> {
			float progreso = buf.readFloat();
			client.execute(() -> Forcejeo.recibirProgreso(progreso));
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			Forcejeo.reiniciar();
		});

		EntityModelLayerRegistry.registerModelLayer(PesadillaModelo.CAPA, PesadillaModelo::getTexturedModelData);
		EntityRendererRegistry.register(InsomnioEntidades.PESADILLA, PesadillaRenderer::new);
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), InsomnioBloques.ATRAPASUENOS, InsomnioBloques.FAROL_VIGILIA);
		ModelPredicateProviderRegistry.register(InsomnioItems.FAROL_VIGILIA, Insomnio.id("encendido"),
				(stack, mundo, entidad, semilla) -> FarolVigiliaItem.luzDe(FarolVigiliaItem.getCombustible(stack)) / 15f);

		HudRenderCallback.EVENT.register(InsomnioHud::render);
		HudRenderCallback.EVENT.register(Forcejeo::render);
		ClientTickEvents.END_CLIENT_TICK.register(SonidosAmbiente::tick);
		ClientTickEvents.END_CLIENT_TICK.register(EfectosCarga::tick);
		ClientTickEvents.END_CLIENT_TICK.register(Forcejeo::tick);
	}
}
