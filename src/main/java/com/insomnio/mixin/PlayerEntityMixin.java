package com.insomnio.mixin;

import com.insomnio.entidad.PesadillaEntity;
import com.insomnio.sueno.InsomnioJugador;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements InsomnioJugador {
	@Unique
	private static final String NBT_TICKS = "InsomnioTicksSinDormir";

	@Unique
	private long insomnio$ticksSinDormir;

	@Override
	public long insomnio$getTicksSinDormir() {
		return insomnio$ticksSinDormir;
	}

	@Override
	public void insomnio$setTicksSinDormir(long ticks) {
		insomnio$ticksSinDormir = Math.max(0, ticks);
	}

	/** Mientras una pesadilla te carga, Shift no te baja (como en Phantasmic Flight). */
	@Inject(method = "shouldDismount", at = @At("HEAD"), cancellable = true)
	private void insomnio$noBajarseDeLaPesadilla(CallbackInfoReturnable<Boolean> cir) {
		if (((PlayerEntity) (Object) this).getVehicle() instanceof PesadillaEntity) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
	private void insomnio$guardar(NbtCompound nbt, CallbackInfo ci) {
		nbt.putLong(NBT_TICKS, insomnio$ticksSinDormir);
	}

	@Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
	private void insomnio$cargar(NbtCompound nbt, CallbackInfo ci) {
		insomnio$ticksSinDormir = nbt.getLong(NBT_TICKS);
	}
}
