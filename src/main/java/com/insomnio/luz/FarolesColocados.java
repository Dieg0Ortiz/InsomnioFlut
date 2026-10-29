package com.insomnio.luz;

import com.insomnio.bloque.FarolVigiliaBlock;
import com.insomnio.bloque.FarolVigiliaBlockEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Posiciones de los Faroles de Vigilia colocados en chunks cargados, por mundo. */
public final class FarolesColocados {
	private static final Map<World, Set<BlockPos>> FAROLES = new HashMap<>();

	private FarolesColocados() {
	}

	public static void registrar() {
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> FAROLES.clear());
		ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((entidad, mundo) -> {
			if (entidad instanceof FarolVigiliaBlockEntity) {
				FAROLES.computeIfAbsent(mundo, m -> new HashSet<>()).add(entidad.getPos().toImmutable());
			}
		});
		ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((entidad, mundo) -> {
			if (entidad instanceof FarolVigiliaBlockEntity) {
				Set<BlockPos> faroles = FAROLES.get(mundo);
				if (faroles != null) {
					faroles.remove(entidad.getPos());
				}
			}
		});
	}

	/** ¿Hay un farol colocado y encendido a menos de {@code radio} bloques? */
	public static boolean cerca(World mundo, Vec3d pos, double radio) {
		Set<BlockPos> faroles = FAROLES.get(mundo);
		if (faroles == null) {
			return false;
		}
		for (BlockPos farol : faroles) {
			if (farol.getSquaredDistanceFromCenter(pos.x, pos.y, pos.z) <= radio * radio) {
				BlockState estado = mundo.getBlockState(farol);
				if (estado.getBlock() instanceof FarolVigiliaBlock && estado.get(FarolVigiliaBlock.LIT)) {
					return true;
				}
			}
		}
		return false;
	}
}
