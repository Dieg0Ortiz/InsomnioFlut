package com.insomnio.bloque;

import com.insomnio.config.InsomnioConfig;
import com.insomnio.item.FarolVigiliaItem;
import com.insomnio.registro.InsomnioBloques;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

/** Combustible del Farol de Vigilia colocado: se gasta con el tiempo y fija la luz del bloque. */
public class FarolVigiliaBlockEntity extends BlockEntity {
	private int combustible;

	public FarolVigiliaBlockEntity(BlockPos pos, BlockState estado) {
		super(InsomnioBloques.FAROL_VIGILIA_ENTIDAD, pos, estado);
	}

	public int getCombustible() {
		return combustible;
	}

	public void setCombustible(int valor) {
		combustible = Math.max(0, Math.min(InsomnioConfig.get().combustibleMaximoFarol, valor));
		markDirty();
		actualizarLuz();
	}

	/** Solo en el servidor: gasta 20 ticks de combustible cada segundo, igual que en la mano. */
	void tick() {
		if (world == null || world.getTime() % 20 != 0) {
			return;
		}
		if (combustible <= 0) {
			// Un farol puesto con /setblock no trae combustible: se apaga solo.
			actualizarLuz();
			return;
		}
		setCombustible(combustible - 20);
		if (combustible == 0) {
			world.playSound(null, pos, SoundEvents.BLOCK_CANDLE_EXTINGUISH, SoundCategory.BLOCKS, 1f, 0.8f);
		}
	}

	private void actualizarLuz() {
		if (world == null || world.isClient) {
			return;
		}
		BlockState estado = world.getBlockState(pos);
		int luz = FarolVigiliaItem.luzDe(combustible);
		if (estado.getBlock() instanceof FarolVigiliaBlock && estado.get(FarolVigiliaBlock.LUZ) != luz) {
			world.setBlockState(pos, estado.with(FarolVigiliaBlock.LUZ, luz));
		}
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		nbt.putInt("Combustible", combustible);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		combustible = nbt.getInt("Combustible");
	}
}
