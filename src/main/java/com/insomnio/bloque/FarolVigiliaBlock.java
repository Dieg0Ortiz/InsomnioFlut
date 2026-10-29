package com.insomnio.bloque;

import com.insomnio.config.InsomnioConfig;
import com.insomnio.item.FarolVigiliaItem;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Farol de Vigilia colocado: de pie o colgado, como el farol vanilla. Encendido da luz 15 y una zona segura de
 * {@code radioFarol} bloques que las pesadillas no cruzan. Colocado no gasta combustible: lo guarda en su
 * block entity y lo devuelve al item al romperlo. Clic derecho con polvo de glowstone lo recarga.
 */
public class FarolVigiliaBlock extends LanternBlock implements BlockEntityProvider {
	public static final BooleanProperty LIT = Properties.LIT;

	public FarolVigiliaBlock(Settings settings) {
		super(settings);
		// Encendido por defecto: los shaders (Iris) y mods de luz dinámica leen la luz del estado por defecto
		// del bloque para iluminar el item en la mano.
		setDefaultState(getDefaultState().with(LIT, true));
	}

	@Override
	protected void appendProperties(StateManager.Builder<net.minecraft.block.Block, BlockState> builder) {
		super.appendProperties(builder);
		builder.add(LIT);
	}

	@Nullable
	@Override
	public BlockState getPlacementState(ItemPlacementContext contexto) {
		BlockState estado = super.getPlacementState(contexto);
		return estado == null ? null : estado.with(LIT, FarolVigiliaItem.getCombustible(contexto.getStack()) > 0);
	}

	@Override
	public void onPlaced(World mundo, BlockPos pos, BlockState estado, @Nullable LivingEntity colocador, ItemStack stack) {
		if (mundo.getBlockEntity(pos) instanceof FarolVigiliaBlockEntity farol) {
			farol.setCombustible(FarolVigiliaItem.getCombustible(stack));
		}
	}

	@Override
	public ActionResult onUse(BlockState estado, World mundo, BlockPos pos, PlayerEntity jugador, Hand mano, BlockHitResult golpe) {
		ItemStack enMano = jugador.getStackInHand(mano);
		if (!enMano.isOf(Items.GLOWSTONE_DUST) || !(mundo.getBlockEntity(pos) instanceof FarolVigiliaBlockEntity farol)) {
			return ActionResult.PASS;
		}
		InsomnioConfig config = InsomnioConfig.get();
		if (farol.getCombustible() >= config.combustibleMaximoFarol) {
			return ActionResult.PASS;
		}
		if (!mundo.isClient) {
			if (!jugador.getAbilities().creativeMode) {
				enMano.decrement(1);
			}
			farol.setCombustible(Math.min(config.combustibleMaximoFarol, farol.getCombustible() + config.combustiblePorGlowstone));
			mundo.setBlockState(pos, estado.with(LIT, true));
			mundo.playSound(null, pos, SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.BLOCKS, 0.6f, 1.4f);
		}
		return ActionResult.success(mundo.isClient);
	}

	@Override
	public void randomDisplayTick(BlockState estado, World mundo, BlockPos pos, Random random) {
		if (estado.get(LIT) && random.nextInt(3) == 0) {
			mundo.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.3 + random.nextDouble() * 0.4,
					pos.getY() + 0.2 + random.nextDouble() * 0.5, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.01, 0);
		}
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState estado) {
		return new FarolVigiliaBlockEntity(pos, estado);
	}
}
