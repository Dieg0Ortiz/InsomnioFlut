package com.insomnio.registro;

import com.insomnio.Insomnio;
import com.insomnio.bloque.AtrapasuenosBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

public final class InsomnioBloques {
	public static final Block ATRAPASUENOS = Registry.register(Registries.BLOCK, Insomnio.id("atrapasuenos"),
			new AtrapasuenosBlock(AbstractBlock.Settings.create()
					.mapColor(MapColor.BROWN)
					.noCollision()
					.nonOpaque()
					.strength(0.3f)
					.sounds(BlockSoundGroup.WOOL)));

	public static final Item ATRAPASUENOS_ITEM = Registry.register(Registries.ITEM, Insomnio.id("atrapasuenos"),
			new BlockItem(ATRAPASUENOS, new Item.Settings()));

	private InsomnioBloques() {
	}

	public static void inicializar() {
	}
}
