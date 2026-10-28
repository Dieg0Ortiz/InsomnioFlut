package com.insomnio.red;

import com.insomnio.Insomnio;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** Identificadores y envío de los paquetes del mod. */
public final class InsomnioRed {
	/** S2C: nivel de insomnio actual (varint). */
	public static final Identifier NIVEL = Insomnio.id("nivel");

	private InsomnioRed() {
	}

	public static void enviarNivel(ServerPlayerEntity jugador, int nivel) {
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeVarInt(nivel);
		ServerPlayNetworking.send(jugador, NIVEL, buf);
	}
}
