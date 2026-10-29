package com.insomnio.bloque;

import com.insomnio.config.InsomnioConfig;
import com.insomnio.registro.InsomnioBloques;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

/** Guarda el combustible del Farol de Vigilia mientras está colocado. */
public class FarolVigiliaBlockEntity extends BlockEntity {
	private int combustible = InsomnioConfig.get().combustibleMaximoFarol;

	public FarolVigiliaBlockEntity(BlockPos pos, BlockState estado) {
		super(InsomnioBloques.FAROL_VIGILIA_ENTIDAD, pos, estado);
	}

	public int getCombustible() {
		return combustible;
	}

	public void setCombustible(int valor) {
		combustible = Math.max(0, valor);
		markDirty();
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		nbt.putInt("Combustible", combustible);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		if (nbt.contains("Combustible")) {
			combustible = nbt.getInt("Combustible");
		}
	}
}
