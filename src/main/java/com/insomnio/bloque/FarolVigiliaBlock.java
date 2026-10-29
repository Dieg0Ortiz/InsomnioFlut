package com.insomnio.bloque;

import com.insomnio.config.InsomnioConfig;
import com.insomnio.item.FarolVigiliaItem;
import com.insomnio.registro.InsomnioBloques;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Farol de Vigilia colocado: de pie o colgado, como el farol vanilla. Su luz ({@link #LUZ}, 0-15) y su zona segura
 * dependen del combustible que le queda, que se sigue gastando mientras está colocado. Sin combustible no alumbra
 * ni ahuyenta pesadillas. Clic derecho con polvo de glowstone lo recarga (con Shift, todo el montón que quepa).
 */
public class FarolVigiliaBlock extends LanternBlock implements BlockEntityProvider {
	public static final IntProperty LUZ = Properties.LEVEL_15;

	public FarolVigiliaBlock(Settings settings) {
		super(settings);
		// Luz 15 en el estado por defecto: los shaders (Iris) leen la luz del estado por defecto del bloque para
		// iluminar el item en la mano.
		setDefaultState(getDefaultState().with(LUZ, 15));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		super.appendProperties(builder);
		builder.add(LUZ);
	}

	@Nullable
	@Override
	public BlockState getPlacementState(ItemPlacementContext contexto) {
		BlockState estado = super.getPlacementState(contexto);
		return estado == null ? null : estado.with(LUZ, FarolVigiliaItem.luzDe(FarolVigiliaItem.getCombustible(contexto.getStack())));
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
		int espacio = MathHelper.ceilDiv(config.combustibleMaximoFarol - farol.getCombustible(), config.combustiblePorGlowstone);
		if (espacio <= 0) {
			return ActionResult.PASS;
		}
		if (!mundo.isClient) {
			int polvos = jugador.isSneaking() ? Math.min(espacio, enMano.getCount()) : 1;
			if (!jugador.getAbilities().creativeMode) {
				enMano.decrement(polvos);
			}
			farol.setCombustible(farol.getCombustible() + polvos * config.combustiblePorGlowstone);
			mundo.playSound(null, pos, SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.BLOCKS, 0.6f, 1.4f);
		}
		return ActionResult.success(mundo.isClient);
	}

	@Override
	public void randomDisplayTick(BlockState estado, World mundo, BlockPos pos, Random random) {
		int luz = estado.get(LUZ);
		if (luz > 0 && random.nextInt(18) < luz) {
			mundo.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.3 + random.nextDouble() * 0.4,
					pos.getY() + 0.2 + random.nextDouble() * 0.5, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.01, 0);
		}
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState estado) {
		return new FarolVigiliaBlockEntity(pos, estado);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World mundo, BlockState estado, BlockEntityType<T> tipo) {
		return mundo.isClient || tipo != InsomnioBloques.FAROL_VIGILIA_ENTIDAD ? null
				: (m, pos, est, entidad) -> ((FarolVigiliaBlockEntity) entidad).tick();
	}
}
