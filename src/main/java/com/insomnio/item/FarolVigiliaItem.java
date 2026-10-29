package com.insomnio.item;

import com.insomnio.config.InsomnioConfig;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Farol de Vigilia: sostenido (en cualquier mano) y con combustible, crea alrededor del jugador una zona de luz
 * segura que las pesadillas no cruzan. Gasta combustible mientras se sostiene; clic derecho lo recarga con polvo de
 * glowstone del inventario. Un farol recién fabricado viene lleno. Clic derecho sobre un bloque lo coloca
 * ({@link com.insomnio.bloque.FarolVigiliaBlock}).
 */
public class FarolVigiliaItem extends BlockItem {
	private static final String NBT_COMBUSTIBLE = "Combustible";

	public FarolVigiliaItem(Block bloque, Settings settings) {
		super(bloque, settings);
	}

	public static int getCombustible(ItemStack stack) {
		var nbt = stack.getNbt();
		int maximo = InsomnioConfig.get().combustibleMaximoFarol;
		return nbt != null && nbt.contains(NBT_COMBUSTIBLE) ? MathHelper.clamp(nbt.getInt(NBT_COMBUSTIBLE), 0, maximo) : maximo;
	}

	public static void setCombustible(ItemStack stack, int valor) {
		stack.getOrCreateNbt().putInt(NBT_COMBUSTIBLE, Math.max(0, valor));
	}

	public static boolean encendido(ItemStack stack) {
		return stack.getItem() instanceof FarolVigiliaItem && getCombustible(stack) > 0;
	}

	public static boolean llevaFarolEncendido(PlayerEntity jugador) {
		return encendido(jugador.getMainHandStack()) || encendido(jugador.getOffHandStack());
	}

	@Override
	public void inventoryTick(ItemStack stack, World mundo, Entity entidad, int ranura, boolean seleccionado) {
		if (!(entidad instanceof PlayerEntity jugador) || !encendido(stack)) {
			return;
		}
		boolean enMano = jugador.getMainHandStack() == stack || jugador.getOffHandStack() == stack;
		if (!enMano) {
			return;
		}
		if (!mundo.isClient) {
			// Se descuenta una vez por segundo para no sincronizar el inventario cada tick.
			if (!jugador.getAbilities().creativeMode && mundo.getTime() % 20 == 0) {
				setCombustible(stack, getCombustible(stack) - 20);
				if (getCombustible(stack) == 0) {
					mundo.playSound(null, jugador.getBlockPos(), SoundEvents.BLOCK_CANDLE_EXTINGUISH, SoundCategory.PLAYERS, 1f, 0.8f);
				}
			}
		} else if (mundo.random.nextInt(4) == 0) {
			double radio = InsomnioConfig.get().radioFarol;
			double angulo = mundo.random.nextDouble() * Math.PI * 2;
			double r = radio * (0.6 + mundo.random.nextDouble() * 0.4);
			mundo.addParticle(ParticleTypes.END_ROD, jugador.getX() + Math.cos(angulo) * r,
					jugador.getY() + 0.2 + mundo.random.nextDouble() * 2, jugador.getZ() + Math.sin(angulo) * r, 0, 0.01, 0);
		}
	}

	@Override
	public TypedActionResult<ItemStack> use(World mundo, PlayerEntity jugador, Hand mano) {
		ItemStack farol = jugador.getStackInHand(mano);
		InsomnioConfig config = InsomnioConfig.get();
		if (getCombustible(farol) >= config.combustibleMaximoFarol) {
			return TypedActionResult.pass(farol);
		}
		int ranura = buscarGlowstone(jugador);
		if (ranura < 0 && !jugador.getAbilities().creativeMode) {
			if (!mundo.isClient) {
				jugador.sendMessage(Text.translatable("mensaje.insomnio.farol_sin_glowstone").formatted(Formatting.GRAY), true);
			}
			return TypedActionResult.fail(farol);
		}
		if (!mundo.isClient) {
			if (!jugador.getAbilities().creativeMode) {
				jugador.getInventory().getStack(ranura).decrement(1);
			}
			setCombustible(farol, Math.min(config.combustibleMaximoFarol, getCombustible(farol) + config.combustiblePorGlowstone));
			mundo.playSound(null, jugador.getBlockPos(), SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.PLAYERS, 0.6f, 1.4f);
		}
		return TypedActionResult.success(farol, mundo.isClient);
	}

	private static int buscarGlowstone(PlayerEntity jugador) {
		var inventario = jugador.getInventory();
		for (int i = 0; i < inventario.size(); i++) {
			if (inventario.getStack(i).isOf(Items.GLOWSTONE_DUST)) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public boolean isItemBarVisible(ItemStack stack) {
		return getCombustible(stack) < InsomnioConfig.get().combustibleMaximoFarol;
	}

	@Override
	public int getItemBarStep(ItemStack stack) {
		return Math.round(13f * getCombustible(stack) / InsomnioConfig.get().combustibleMaximoFarol);
	}

	@Override
	public int getItemBarColor(ItemStack stack) {
		return 0xFFD25A;
	}

	@Override
	public boolean allowNbtUpdateAnimation(PlayerEntity jugador, Hand mano, ItemStack anterior, ItemStack nuevo) {
		// El combustible baja cada tick: sin esto el item "rebotaría" en la mano constantemente.
		return anterior.getItem() != nuevo.getItem();
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World mundo, List<Text> tooltip, TooltipContext contexto) {
		int segundos = getCombustible(stack) / 20;
		tooltip.add(Text.translatable("tooltip.insomnio.farol_combustible", segundos / 60, String.format("%02d", segundos % 60))
				.formatted(Formatting.GOLD));
		tooltip.add(Text.translatable("tooltip.insomnio.farol_uso").formatted(Formatting.GRAY));
	}
}
