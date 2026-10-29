package com.insomnio.registro;

import com.insomnio.Insomnio;
import com.insomnio.item.FarolVigiliaItem;
import com.insomnio.item.TeValerianaItem;
import net.minecraft.util.Rarity;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class InsomnioItems {
	public static final Item HUEVO_PESADILLA = registrar("pesadilla_spawn_egg",
			new SpawnEggItem(InsomnioEntidades.PESADILLA, 0x1A0F2E, 0xB01030, new Item.Settings()));

	public static final Item FAROL_VIGILIA = registrar("farol_vigilia",
			new FarolVigiliaItem(InsomnioBloques.FAROL_VIGILIA, new Item.Settings().maxCount(1)));

	public static final Item PLUMA_ONIRICA = registrar("pluma_onirica",
			new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));

	public static final Item TE_VALERIANA = registrar("te_valeriana",
			new TeValerianaItem(new Item.Settings().maxCount(16)));

	private InsomnioItems() {
	}

	private static <T extends Item> T registrar(String nombre, T item) {
		return Registry.register(Registries.ITEM, Insomnio.id(nombre), item);
	}

	/** Pestaña del creativo con todos los objetos del mod. */
	public static final ItemGroup PESTANA = Registry.register(Registries.ITEM_GROUP, Insomnio.id("insomnio"),
			FabricItemGroup.builder()
					.displayName(Text.translatable("itemGroup.insomnio"))
					.icon(() -> new ItemStack(PLUMA_ONIRICA))
					.entries((contexto, entradas) -> {
						entradas.add(FAROL_VIGILIA);
						entradas.add(InsomnioBloques.ATRAPASUENOS_ITEM);
						entradas.add(PLUMA_ONIRICA);
						entradas.add(TE_VALERIANA);
						entradas.add(HUEVO_PESADILLA);
					})
					.build());

	public static void inicializar() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entradas -> entradas.add(HUEVO_PESADILLA));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entradas -> entradas.add(FAROL_VIGILIA));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entradas -> entradas.add(PLUMA_ONIRICA));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entradas -> entradas.add(TE_VALERIANA));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entradas -> entradas.add(InsomnioBloques.ATRAPASUENOS_ITEM));
	}
}
