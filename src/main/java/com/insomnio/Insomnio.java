package com.insomnio;

import com.insomnio.comando.InsomnioComando;
import com.insomnio.config.InsomnioConfig;
import com.insomnio.entidad.GeneradorPesadillas;
import com.insomnio.entidad.MuertePorPesadilla;
import com.insomnio.luz.FarolesColocados;
import com.insomnio.red.InsomnioRed;
import com.insomnio.registro.InsomnioBloques;
import com.insomnio.registro.InsomnioEfectos;
import com.insomnio.registro.InsomnioEntidades;
import com.insomnio.registro.InsomnioItems;
import com.insomnio.registro.InsomnioSonidos;
import com.insomnio.sueno.Insomnios;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Insomnio implements ModInitializer {
	public static final String MOD_ID = "insomnio";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		InsomnioConfig.cargar();
		InsomnioSonidos.inicializar();
		InsomnioEfectos.inicializar();
		InsomnioEntidades.inicializar();
		InsomnioBloques.inicializar();
		InsomnioItems.inicializar();
		Insomnios.registrar();
		GeneradorPesadillas.registrar();
		MuertePorPesadilla.registrar();
		InsomnioRed.registrar();
		FarolesColocados.registrar();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> InsomnioComando.registrar(dispatcher));
	}
}
