package com.insomnio.efecto;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * Efecto de estado "Insomnio" (I, II, III = amplificador 0, 1, 2).
 * No hace nada por sí mismo: {@link com.insomnio.sueno.Insomnios} lee su nivel para aplicar
 * los efectos adicionales y las pesadillas.
 */
public class InsomnioEfecto extends StatusEffect {
	public InsomnioEfecto() {
		super(StatusEffectCategory.HARMFUL, 0x2B1B4A);
	}
}
