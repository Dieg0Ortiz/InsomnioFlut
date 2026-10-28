package com.insomnio.red;

import com.insomnio.Insomnio;
import com.insomnio.entidad.PesadillaEntity;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** Identificadores y envío de los paquetes del mod. */
public final class InsomnioRed {
	/** S2C: nivel de insomnio actual (varint). */
	public static final Identifier NIVEL = Insomnio.id("nivel");
	/** S2C: progreso del forcejeo (float 0-1; negativo = ocultar la barra). */
	public static final Identifier FORCEJEO = Insomnio.id("forcejeo");
	/** C2S: un pulso de la tecla de forcejeo (sin datos; el servidor valida todo). */
	public static final Identifier PULSO = Insomnio.id("pulso");

	private InsomnioRed() {
	}

	public static void registrar() {
		ServerPlayNetworking.registerGlobalReceiver(PULSO, (server, jugador, handler, buf, sender) ->
				server.execute(() -> {
					if (jugador.getVehicle() instanceof PesadillaEntity pesadilla) {
						pesadilla.recibirPulso(jugador);
					}
				}));
	}

	public static void enviarNivel(ServerPlayerEntity jugador, int nivel) {
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeVarInt(nivel);
		ServerPlayNetworking.send(jugador, NIVEL, buf);
	}

	public static void enviarForcejeo(ServerPlayerEntity jugador, float progreso) {
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeFloat(progreso);
		ServerPlayNetworking.send(jugador, FORCEJEO, buf);
	}
}
