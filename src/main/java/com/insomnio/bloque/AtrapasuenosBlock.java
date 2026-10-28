package com.insomnio.bloque;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * Atrapasueños: decoración colgante sin colisión. Colocado cerca de una cama (≤ 3 bloques por defecto) permite
 * dormir aunque estés en Delirio.
 */
public class AtrapasuenosBlock extends Block {
	private static final VoxelShape FORMA = Block.createCuboidShape(2, 0, 2, 14, 16, 14);

	public AtrapasuenosBlock(Settings settings) {
		super(settings);
	}

	@Override
	public VoxelShape getOutlineShape(BlockState estado, BlockView mundo, BlockPos pos, ShapeContext contexto) {
		return FORMA;
	}
}
