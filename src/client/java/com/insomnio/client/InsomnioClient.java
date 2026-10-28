package com.insomnio.client;

import com.github.alexmodguy.alexscaves.client.model.SubterranodonModel;
import com.insomnio.Insomnio;
import net.fabricmc.api.ClientModInitializer;

public class InsomnioClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Comprobación temprana de que el modelo de Alex's Caves está en el classpath.
		Insomnio.LOGGER.info("Modelo base de las pesadillas: {}", SubterranodonModel.class.getName());
	}
}
