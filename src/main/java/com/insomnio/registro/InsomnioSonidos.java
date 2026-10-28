package com.insomnio.registro;

import com.insomnio.Insomnio;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/**
 * Eventos de sonido propios. sounds.json los apunta a audios vanilla o a los eventos del Subterranodon de
 * Alex's Caves (por referencia, sin copiar audios); un resource pack puede reemplazarlos.
 */
public final class InsomnioSonidos {
	public static final SoundEvent ALETEO = registrar("ambiente.aleteo");
	public static final SoundEvent SUSURRO = registrar("ambiente.susurro");
	public static final SoundEvent LATIDO = registrar("ambiente.latido");

	public static final SoundEvent PESADILLA_AMBIENTE = registrar("pesadilla.ambiente");
	public static final SoundEvent PESADILLA_HERIDA = registrar("pesadilla.herida");
	public static final SoundEvent PESADILLA_MUERTE = registrar("pesadilla.muerte");
	public static final SoundEvent PESADILLA_CHILLIDO = registrar("pesadilla.chillido");
	public static final SoundEvent PESADILLA_APARECER = registrar("pesadilla.aparecer");
	public static final SoundEvent PESADILLA_DESVANECER = registrar("pesadilla.desvanecer");

	private InsomnioSonidos() {
	}

	private static SoundEvent registrar(String nombre) {
		Identifier id = Insomnio.id(nombre);
		return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
	}

	public static void inicializar() {
	}
}
