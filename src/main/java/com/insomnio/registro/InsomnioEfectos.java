package com.insomnio.registro;

import com.insomnio.Insomnio;
import com.insomnio.efecto.InsomnioEfecto;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class InsomnioEfectos {
	public static final StatusEffect INSOMNIO = Registry.register(Registries.STATUS_EFFECT, Insomnio.id("insomnio"), new InsomnioEfecto());

	private InsomnioEfectos() {
	}

	public static void inicializar() {
	}
}
