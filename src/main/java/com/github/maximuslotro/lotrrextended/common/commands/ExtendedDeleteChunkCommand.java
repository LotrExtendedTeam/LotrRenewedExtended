package com.github.maximuslotro.lotrrextended.common.commands;

import com.github.maximuslotro.lotrrextended.common.utils.world.ExtendedChunkDeleteManager;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.Vec3Argument;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

public class ExtendedDeleteChunkCommand {
	public static void register(CommandDispatcher<CommandSource> dispatcher) {
		dispatcher.register(Commands.literal("lotrExtendedDeleteChunk")
			.requires(context -> context.hasPermission(4))
			.then(Commands.literal("delete")
					.then(Commands.argument("position", Vec3Argument.vec3())
					.executes(context -> deleteChunk(context.getSource(), context.getSource().getLevel() ,Vec3Argument.getVec3(context, "position")))))
			.then(Commands.literal("undelete")
					.then(Commands.argument("position", Vec3Argument.vec3())
					.executes(context -> undeleteChunk(context.getSource(), context.getSource().getLevel() ,Vec3Argument.getVec3(context, "position")))))
			.then(Commands.literal("saveList")
					.executes(context -> saveDeleteList(context.getSource())))
			);
	}

	public static int deleteChunk(CommandSource source, ServerWorld pLevel, Vector3d pPos) throws CommandSyntaxException {
		ChunkPos chunkPos = new ChunkPos(new BlockPos(pPos.x, pPos.y, pPos.z));
		ExtendedChunkDeleteManager.addChunkForDeletion(pLevel.dimension().location(), chunkPos);
		source.sendSuccess(new StringTextComponent("Chunk "+ chunkPos.toString()+  " queued for deletion"), true);
		return Command.SINGLE_SUCCESS;
	}

	public static int undeleteChunk(CommandSource source, ServerWorld pLevel, Vector3d pPos) throws CommandSyntaxException {
		ChunkPos chunkPos = new ChunkPos(new BlockPos(pPos.x, pPos.y, pPos.z));
		boolean removed = ExtendedChunkDeleteManager.removeChunkFromDeletion(pLevel.dimension().location(), chunkPos);
		if(removed) {
			source.sendSuccess(new StringTextComponent("Chunk "+ chunkPos.toString()+  " saved from deletion"), true);
		}else {
			source.sendSuccess(new StringTextComponent("No chunk exists for deletion"), true);
		}
		return Command.SINGLE_SUCCESS;
	}

	public static int saveDeleteList(CommandSource source) throws CommandSyntaxException {
		ExtendedChunkDeleteManager.saveQueue(source.getServer());
		source.sendSuccess(new StringTextComponent("Saved chunk deletion list!"), true);
		return Command.SINGLE_SUCCESS;
	}
}
