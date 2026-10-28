package com.insomnio.registro;

import com.insomnio.Insomnio;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class InsomnioItems {
	public static final Item HUEVO_PESADILLA = registrar("pesadilla_spawn_egg",
			new SpawnEggItem(InsomnioEntidades.PESADILLA, 0x1A0F2E, 0xB01030, new Item.Settings()));

	private InsomnioItems() {
	}

	private static <T extends Item> T registrar(String nombre, T item) {
		return Registry.register(Registries.ITEM, Insomnio.id(nombre), item);
	}

	public static void inicializar() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entradas -> entradas.add(HUEVO_PESADILLA));
	}
}
