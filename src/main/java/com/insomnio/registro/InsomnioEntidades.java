package com.insomnio.registro;

import com.insomnio.Insomnio;
import com.insomnio.entidad.PesadillaEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class InsomnioEntidades {
	public static final EntityType<PesadillaEntity> PESADILLA = Registry.register(Registries.ENTITY_TYPE, Insomnio.id("pesadilla"),
			FabricEntityTypeBuilder.<PesadillaEntity>create(SpawnGroup.MONSTER, PesadillaEntity::new)
					.dimensions(EntityDimensions.fixed(1.6f, 1.0f))
					.trackRangeChunks(10)
					// Se actualiza cada tick para que el jugador cargado se mueva fluido.
					.trackedUpdateRate(1)
					.forceTrackedVelocityUpdates(true)
					.build());

	private InsomnioEntidades() {
	}

	public static void inicializar() {
		FabricDefaultAttributeRegistry.register(PESADILLA, PesadillaEntity.crearAtributos());
	}
}
