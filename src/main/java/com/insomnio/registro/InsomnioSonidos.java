package com.insomnio.registro;

import com.insomnio.Insomnio;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/** Eventos de sonido propios. sounds.json los apunta a audios vanilla; un resource pack puede reemplazarlos. */
public final class InsomnioSonidos {
	public static final SoundEvent ALETEO = registrar("ambiente.aleteo");
	public static final SoundEvent SUSURRO = registrar("ambiente.susurro");
	public static final SoundEvent LATIDO = registrar("ambiente.latido");

	private InsomnioSonidos() {
	}

	private static SoundEvent registrar(String nombre) {
		Identifier id = Insomnio.id(nombre);
		return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
	}

	public static void inicializar() {
	}
}
