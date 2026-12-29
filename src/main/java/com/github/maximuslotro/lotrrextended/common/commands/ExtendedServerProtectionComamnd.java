package com.github.maximuslotro.lotrrextended.common.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.BlockPosArgument;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;

public class ExtendedServerProtectionComamnd {
	public static BlockPos protectCenter = BlockPos.ZERO;
	public static int protectRadius = 0;

	public static void register(CommandDispatcher<CommandSource> dispatcher) {
		dispatcher.register(Commands.literal("lotrExtendedServerProtection")
			.requires(context -> context.hasPermission(2))
			.then(Commands.argument("pos", BlockPosArgument.blockPos())
					.then(Commands.argument("radius", IntegerArgumentType.integer(0))
							.executes(context -> execute(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "pos"), IntegerArgumentType.getInteger(context, "radius")))
							)
					)
			);
	}

	public static int execute(CommandSource source, BlockPos pos, int radius) {
		protectCenter = pos;
		protectRadius = radius;
		source.sendSuccess(new StringTextComponent("Set temporary protection radius"), false);
		return Command.SINGLE_SUCCESS;
	}

}
