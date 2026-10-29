package com.insomnio.registro;

import com.insomnio.Insomnio;
import com.insomnio.bloque.AtrapasuenosBlock;
import com.insomnio.bloque.FarolVigiliaBlock;
import com.insomnio.bloque.FarolVigiliaBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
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

	public static final Block FAROL_VIGILIA = Registry.register(Registries.BLOCK, Insomnio.id("farol_vigilia"),
			new FarolVigiliaBlock(AbstractBlock.Settings.create()
					.mapColor(MapColor.IRON_GRAY)
					.solid()
					.strength(3.5f)
					.sounds(BlockSoundGroup.LANTERN)
					.luminance(estado -> estado.get(FarolVigiliaBlock.LIT) ? 15 : 0)
					.nonOpaque()));

	public static final BlockEntityType<FarolVigiliaBlockEntity> FAROL_VIGILIA_ENTIDAD = Registry.register(Registries.BLOCK_ENTITY_TYPE,
			Insomnio.id("farol_vigilia"), FabricBlockEntityTypeBuilder.create(FarolVigiliaBlockEntity::new, FAROL_VIGILIA).build());

	private InsomnioBloques() {
	}

	public static void inicializar() {
	}
}
