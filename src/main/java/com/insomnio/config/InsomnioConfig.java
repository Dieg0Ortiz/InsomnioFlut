package com.insomnio.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.insomnio.Insomnio;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Configuración editable en config/insomnio.json. Los campos que falten se rellenan con los valores por defecto
 * y el archivo se reescribe al cargar, así siempre muestra todas las opciones disponibles.
 */
public class InsomnioConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path RUTA = FabricLoader.getInstance().getConfigDir().resolve("insomnio.json");

	private static InsomnioConfig instancia = new InsomnioConfig();

	public static InsomnioConfig get() {
		return instancia;
	}

	// --- Niveles (días de Minecraft sin dormir; 1 día = 24000 ticks) ---
	public double diasNivel1 = 2;
	public double diasNivel2 = 4;
	public double diasNivel3 = 6;
	/** Pone doInsomnia=false la primera vez que se carga un mundo con el mod, para que no se encimen los phantoms. */
	public boolean desactivarPhantomsVanilla = true;

	// --- Efectos por nivel ---
	public int intervaloEfectosNivel2 = 600;
	public double probabilidadEfectosNivel2 = 0.5;
	public int duracionLentitudFatiga = 160;
	public int intervaloOscuridadNivel3 = 400;
	public int duracionOscuridadNivel3 = 100;
	public int intervaloNauseaNivel3 = 900;
	public int duracionNauseaNivel3 = 140;

	// --- Cliente ---
	public boolean hudMostrarOjo = true;
	/** Desplazamiento del ojo respecto a su posición por defecto (a la derecha de la hotbar). */
	public int hudOjoOffsetX = 0;
	public int hudOjoOffsetY = 0;
	public float vinietaNivel1 = 0.35f;
	public float vinietaNivel2 = 0.6f;
	public float vinietaNivel3 = 0.85f;
	/** Probabilidad por tick de un sonido ambiental (aleteo/susurro), multiplicada por el nivel. */
	public double probabilidadSonidoAmbiente = 0.002;

	public long ticksNivel(int nivel) {
		double dias = switch (nivel) {
			case 1 -> diasNivel1;
			case 2 -> diasNivel2;
			case 3 -> diasNivel3;
			default -> 0;
		};
		return Math.round(dias * 24000);
	}

	public static void cargar() {
		InsomnioConfig leida = null;
		if (Files.exists(RUTA)) {
			try (Reader reader = Files.newBufferedReader(RUTA)) {
				leida = GSON.fromJson(reader, InsomnioConfig.class);
			} catch (Exception e) {
				Insomnio.LOGGER.error("No se pudo leer {}; se usan los valores por defecto", RUTA, e);
			}
		}
		instancia = leida != null ? leida : new InsomnioConfig();
		guardar();
	}

	public static void guardar() {
		try {
			Files.createDirectories(RUTA.getParent());
			try (Writer writer = Files.newBufferedWriter(RUTA)) {
				GSON.toJson(instancia, writer);
			}
		} catch (IOException e) {
			Insomnio.LOGGER.error("No se pudo escribir {}", RUTA, e);
		}
	}
}
