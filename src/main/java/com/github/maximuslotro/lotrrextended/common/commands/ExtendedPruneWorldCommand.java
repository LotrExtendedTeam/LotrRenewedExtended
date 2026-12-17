package com.github.maximuslotro.lotrrextended.common.commands;

import com.github.maximuslotro.lotrrextended.common.utils.ExtendedWorldRegenEngineWatcher;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TranslationTextComponent;

public class ExtendedPruneWorldCommand {

	public static void register(CommandDispatcher<CommandSource> dispatcher) {
		dispatcher.register(Commands.literal("lotrExtendedPrune")
			.requires(cs -> cs.hasPermission(4))
			.then((Commands.literal("prune_live")
				.executes(ctx -> pruneWorld(ctx.getSource(), true))))
			.then((Commands.literal("prune_dryrun")
				.executes(ctx -> pruneWorld(ctx.getSource(), false))))
			.then((Commands.literal("cancel")
				.executes(ctx -> cancelPrune(ctx.getSource()))))
			);
	}

	private static int pruneWorld(CommandSource source, boolean dryRun) {
		MinecraftServer server = source.getServer();
		ServerPlayerEntity player = source.getEntity() instanceof ServerPlayerEntity ? (ServerPlayerEntity) source.getEntity() : null;
		if(ExtendedWorldRegenEngineWatcher.startWorldPrune(server, player, true, dryRun)) {
			source.sendFailure(new TranslationTextComponent("command.lotrextended.prune.running"));
			return 0;
		}
		source.sendSuccess(new TranslationTextComponent("command.lotrextended.prune.starting"), true);
		return Command.SINGLE_SUCCESS;
	}

	private static int cancelPrune(CommandSource source) {
		ExtendedWorldRegenEngineWatcher.stopWorldPrune();
		source.sendSuccess(new TranslationTextComponent("command.lotrextended.prune.canceled"), true);
		return Command.SINGLE_SUCCESS;
	}
}