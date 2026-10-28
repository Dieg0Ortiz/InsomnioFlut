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

	// --- Pesadillas: aparición ---
	public int maxPesadillasNivel1 = 1;
	public int maxPesadillasNivel2 = 2;
	public int maxPesadillasNivel3 = 4;
	/** Cada cuántos ticks se intenta generar una pesadilla por jugador. */
	public int intervaloSpawn = 100;
	public double probabilidadSpawn = 0.4;
	/** Fuera de la noche solo aparecen si la luz en el jugador es menor o igual a esto. */
	public int luzMaximaSpawn = 7;

	// --- Pesadillas: atributos y vuelo ---
	public double vidaPesadilla = 24;
	public double velocidadVuelo = 0.45;
	public double multiplicadorVelocidadNivel3 = 1.4;
	public double radioAcechoNivel1 = 26;
	public double radioAcechoNivel2 = 16;
	public double radioAcechoNivel3 = 12;

	// --- Picada y agarre ---
	public int cooldownPicadaNivel2Min = 160;
	public int cooldownPicadaNivel2Max = 320;
	public int cooldownPicadaNivel3Min = 80;
	public int cooldownPicadaNivel3Max = 160;
	/** Ticks máximos de una picada antes de abortarla y volver a acechar. */
	public int duracionMaximaPicada = 80;
	public double multiplicadorVelocidadPicada = 2.2;
	/** Bloques que sube con el jugador antes de soltarlo. */
	public double alturaSoltar = 40;
	/** Ticks máximos cargando al jugador antes de soltarlo aunque no haya llegado a la altura. */
	public int tiempoMaximoCarga = 240;
	public double velocidadSubidaNivel2 = 0.3;
	public double velocidadSubidaNivel3 = 0.4;
	public double velocidadAlejarse = 0.2;

	// --- Forcejeo (QTE) ---
	/** Progreso que suma cada pulso de la tecla (la barra va de 0 a 1). */
	public double progresoPorPulso = 0.07;
	/** Lo que se vacía la barra por tick según el nivel. */
	public double vaciadoNivel2 = 0.006;
	public double vaciadoNivel3 = 0.016;
	/** Golpear a la pesadilla que te carga suma esto a la barra. */
	public double progresoPorGolpe = 0.15;
	/** Ticks mínimos entre pulsos aceptados por el servidor (anti-macro). */
	public int ticksMinimosEntrePulsos = 2;
	public int ticksAturdida = 60;
	public int duracionCaidaLentaTrasForcejeo = 100;
	/** Tecla del forcejeo (clave de traducción de InputUtil, p. ej. key.keyboard.space o key.mouse.right). */
	public String teclaForcejeo = "key.keyboard.space";

	// --- Luz ---
	/** Nivel de luz desde el que las pesadillas no entran ni pueden agarrarte. */
	public int luzSegura = 12;
	/** Radio (bloques) de la zona segura del Farol de Vigilia encendido. */
	public double radioFarol = 6;
	/** Combustible máximo del farol, en ticks sosteniéndolo (6000 = 5 min). */
	public int combustibleMaximoFarol = 6000;
	public int combustiblePorGlowstone = 1500;

	// --- Curas ---
	/** Distancia máxima (bloques) entre la cama y un Atrapasueños para poder dormir en Delirio. */
	public int radioAtrapasuenos = 3;
	/** Enfriamiento del Té de Valeriana en ticks (6000 = 5 min). */
	public int cooldownTe = 6000;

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

	public int maxPesadillas(int nivel) {
		return switch (nivel) {
			case 1 -> maxPesadillasNivel1;
			case 2 -> maxPesadillasNivel2;
			case 3 -> maxPesadillasNivel3;
			default -> 0;
		};
	}

	public double radioAcecho(int nivel) {
		return switch (nivel) {
			case 1 -> radioAcechoNivel1;
			case 2 -> radioAcechoNivel2;
			default -> radioAcechoNivel3;
		};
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
