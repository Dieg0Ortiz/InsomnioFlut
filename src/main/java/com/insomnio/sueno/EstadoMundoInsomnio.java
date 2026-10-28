package com.insomnio.sueno;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

/** Marca por mundo para aplicar la configuración inicial (doInsomnia=false) una sola vez. */
public class EstadoMundoInsomnio extends PersistentState {
	private static final String ID = "insomnio";
	private boolean inicializado;

	public static EstadoMundoInsomnio de(MinecraftServer server) {
		return server.getWorld(World.OVERWORLD).getPersistentStateManager()
				.getOrCreate(EstadoMundoInsomnio::leer, EstadoMundoInsomnio::new, ID);
	}

	private static EstadoMundoInsomnio leer(NbtCompound nbt) {
		EstadoMundoInsomnio estado = new EstadoMundoInsomnio();
		estado.inicializado = nbt.getBoolean("Inicializado");
		return estado;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		nbt.putBoolean("Inicializado", inicializado);
		return nbt;
	}

	public boolean isInicializado() {
		return inicializado;
	}

	public void marcarInicializado() {
		inicializado = true;
		markDirty();
	}
}
