package com.insomnio.item;

import com.insomnio.config.InsomnioConfig;
import com.insomnio.sueno.Insomnios;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Té de Valeriana: se bebe como una poción y baja el insomnio un nivel. Tiene enfriamiento. */
public class TeValerianaItem extends Item {
	private static final int DURACION_BEBER = 32;

	public TeValerianaItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World mundo, PlayerEntity jugador, Hand mano) {
		return ItemUsage.consumeHeldItem(mundo, jugador, mano);
	}

	@Override
	public ItemStack finishUsing(ItemStack stack, World mundo, LivingEntity usuario) {
		if (usuario instanceof ServerPlayerEntity jugador) {
			int nivel = Insomnios.getNivel(jugador);
			if (nivel > 0) {
				Insomnios.setNivel(jugador, nivel - 1);
				jugador.sendMessage(Text.translatable("mensaje.insomnio.te_calma", Text.translatable("nivel.insomnio." + (nivel - 1)))
						.formatted(Formatting.GREEN), true);
			}
			jugador.getItemCooldownManager().set(this, InsomnioConfig.get().cooldownTe);
		}
		if (usuario instanceof PlayerEntity jugador && !jugador.getAbilities().creativeMode) {
			stack.decrement(1);
			ItemStack botella = new ItemStack(Items.GLASS_BOTTLE);
			if (stack.isEmpty()) {
				return botella;
			}
			if (!jugador.getInventory().insertStack(botella)) {
				jugador.dropItem(botella, false);
			}
		}
		return stack;
	}

	@Override
	public int getMaxUseTime(ItemStack stack) {
		return DURACION_BEBER;
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.DRINK;
	}

	@Override
	public SoundEvent getDrinkSound() {
		return SoundEvents.ENTITY_GENERIC_DRINK;
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World mundo, List<Text> tooltip, TooltipContext contexto) {
		tooltip.add(Text.translatable("tooltip.insomnio.te_valeriana").formatted(Formatting.GRAY));
	}
}
