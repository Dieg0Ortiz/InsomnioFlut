package com.insomnio.comando;

import com.insomnio.sueno.Insomnios;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * Comando de depuración:
 * /insomnio set|dias|get|reset &lt;jugador&gt; [nivel|dias]
 */
public final class InsomnioComando {
	private InsomnioComando() {
	}

	public static void registrar(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(CommandManager.literal("insomnio")
				.requires(source -> source.hasPermissionLevel(2))
				.then(CommandManager.literal("set")
						.then(CommandManager.argument("jugador", EntityArgumentType.player())
								.then(CommandManager.argument("nivel", IntegerArgumentType.integer(0, Insomnios.NIVEL_MAX))
										.executes(ctx -> {
											ServerPlayerEntity jugador = EntityArgumentType.getPlayer(ctx, "jugador");
											Insomnios.setNivel(jugador, IntegerArgumentType.getInteger(ctx, "nivel"));
											return informar(ctx.getSource(), jugador);
										}))))
				.then(CommandManager.literal("dias")
						.then(CommandManager.argument("jugador", EntityArgumentType.player())
								.then(CommandManager.argument("dias", DoubleArgumentType.doubleArg(0))
										.executes(ctx -> {
											ServerPlayerEntity jugador = EntityArgumentType.getPlayer(ctx, "jugador");
											Insomnios.setTicks(jugador, Math.round(DoubleArgumentType.getDouble(ctx, "dias") * 24000));
											Insomnios.actualizarEfecto(jugador);
											return informar(ctx.getSource(), jugador);
										}))))
				.then(CommandManager.literal("get")
						.then(CommandManager.argument("jugador", EntityArgumentType.player())
								.executes(ctx -> informar(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "jugador")))))
				.then(CommandManager.literal("reset")
						.then(CommandManager.argument("jugador", EntityArgumentType.player())
								.executes(ctx -> {
									ServerPlayerEntity jugador = EntityArgumentType.getPlayer(ctx, "jugador");
									Insomnios.resetear(jugador);
									return informar(ctx.getSource(), jugador);
								}))));
	}

	private static int informar(ServerCommandSource source, ServerPlayerEntity jugador) {
		int nivel = Insomnios.getNivel(jugador);
		String dias = String.format("%.2f", Insomnios.getTicks(jugador) / 24000.0);
		source.sendFeedback(() -> Text.translatable("comando.insomnio.estado", jugador.getDisplayName(), dias,
				Text.translatable("nivel.insomnio." + nivel)), true);
		return nivel;
	}
}
