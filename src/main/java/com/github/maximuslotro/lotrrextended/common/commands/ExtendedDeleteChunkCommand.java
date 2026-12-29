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
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;

public class ExtendedDeleteChunkCommand {
	public static void register(CommandDispatcher<CommandSource> dispatcher) {
		dispatcher.register(Commands.literal("lotrExtendedDeleteChunk")
			.requires(context -> context.hasPermission(4))
			.then(Commands.literal("delete_chunk")
					.then(Commands.argument("position", Vec3Argument.vec3())
					.executes(context -> deleteChunk(context.getSource(), context.getSource().getLevel(), Vec3Argument.getVec3(context, "position")))))
			.then(Commands.literal("delete_area")
				.then(Commands.argument("position1", Vec3Argument.vec3())
					.then(Commands.argument("position2", Vec3Argument.vec3())
						.executes(context -> deleteArea(context.getSource(), context.getSource().getLevel(), Vec3Argument.getVec3(context, "position1"), Vec3Argument.getVec3(context, "position2"))))))
			.then(Commands.literal("undelete_chunk")
					.then(Commands.argument("position", Vec3Argument.vec3())
					.executes(context -> undeleteChunk(context.getSource(), context.getSource().getLevel(), Vec3Argument.getVec3(context, "position")))))
			.then(Commands.literal("undelete_area")
				.then(Commands.argument("position1", Vec3Argument.vec3())
					.then(Commands.argument("position2", Vec3Argument.vec3())
						.executes(context -> undeleteArea(context.getSource(), context.getSource().getLevel(), Vec3Argument.getVec3(context, "position1"), Vec3Argument.getVec3(context, "position2"))))))
			.then(Commands.literal("confirm")
					.executes(context -> saveDeleteList(context.getSource())))
			);
	}

	public static int deleteChunk(CommandSource source, ServerWorld pLevel, Vector3d pPos) throws CommandSyntaxException {
		ChunkPos chunkPos = new ChunkPos(new BlockPos(pPos.x, pPos.y, pPos.z));
		ExtendedChunkDeleteManager.addChunkForDeletion(pLevel.dimension().location(), chunkPos);
		source.sendSuccess(new TranslationTextComponent("command.lotrextended.chunk_delete.delete", chunkPos.toString()), true);
		return Command.SINGLE_SUCCESS;
	}

	public static int deleteArea(CommandSource source, ServerWorld pLevel, Vector3d pPos1, Vector3d pPos2) throws CommandSyntaxException {
		ChunkPos chunkPosStart = new ChunkPos(new BlockPos(pPos1.x, pPos1.y, pPos1.z));
		ChunkPos chunkPosEnd = new ChunkPos(new BlockPos(pPos2.x, pPos2.y, pPos2.z));
		int minX = Math.min(chunkPosStart.x, chunkPosEnd.x);
		int maxX = Math.max(chunkPosStart.x, chunkPosEnd.x);
		int minZ = Math.min(chunkPosStart.z, chunkPosEnd.z);
		int maxZ = Math.max(chunkPosStart.z, chunkPosEnd.z);
		int addedCount = 0;
		for(int x = minX; x <= maxX; x++) {
			for(int z = minZ; z <= maxZ; z++) {
				ExtendedChunkDeleteManager.addChunkForDeletion(pLevel.dimension().location(), new ChunkPos(x, z));
				addedCount++;
			}
		}
		source.sendSuccess(new TranslationTextComponent("command.lotrextended.chunk_delete.delete_area", addedCount), true);
		return Command.SINGLE_SUCCESS;
	}
	
	public static int undeleteChunk(CommandSource source, ServerWorld pLevel, Vector3d pPos) throws CommandSyntaxException {
		ChunkPos chunkPos = new ChunkPos(new BlockPos(pPos.x, pPos.y, pPos.z));
		boolean removed = ExtendedChunkDeleteManager.removeChunkFromDeletion(pLevel.dimension().location(), chunkPos);
		if(removed) {
			source.sendSuccess(new TranslationTextComponent("command.lotrextended.chunk_delete.undelete", chunkPos.toString()), true);
		}else {
			source.sendFailure(new TranslationTextComponent("command.lotrextended.chunk_delete.undelete.error", chunkPos.toString()));
		}
		return Command.SINGLE_SUCCESS;
	}

	public static int undeleteArea(CommandSource source, ServerWorld pLevel, Vector3d pPos1, Vector3d pPos2) throws CommandSyntaxException {
		ChunkPos chunkPosStart = new ChunkPos(new BlockPos(pPos1.x, pPos1.y, pPos1.z));
		ChunkPos chunkPosEnd = new ChunkPos(new BlockPos(pPos2.x, pPos2.y, pPos2.z));
		int minX = Math.min(chunkPosStart.x, chunkPosEnd.x);
		int maxX = Math.max(chunkPosStart.x, chunkPosEnd.x);
		int minZ = Math.min(chunkPosStart.z, chunkPosEnd.z);
		int maxZ = Math.max(chunkPosStart.z, chunkPosEnd.z);
		int removedCount = 0;
		for(int x = minX; x <= maxX; x++) {
			for(int z = minZ; z <= maxZ; z++) {
				if(ExtendedChunkDeleteManager.removeChunkFromDeletion(pLevel.dimension().location(), new ChunkPos(x, z))) {
					removedCount++;
				}
			}
		}
		if(removedCount > 0) {
			source.sendSuccess(new TranslationTextComponent("command.lotrextended.chunk_delete.undelete_area", removedCount), true);
		} else {
			source.sendFailure(new TranslationTextComponent("command.lotrextended.chunk_delete.undelete_area.error"));
		}
		return Command.SINGLE_SUCCESS;
	}

	public static int saveDeleteList(CommandSource source) throws CommandSyntaxException {
		ExtendedChunkDeleteManager.saveQueue(source.getServer());
		int chunksToDelete = ExtendedChunkDeleteManager.getTotalQueuedChunks();
		source.sendSuccess(new TranslationTextComponent("command.lotrextended.chunk_delete.save", chunksToDelete), true);
		return Command.SINGLE_SUCCESS;
	}
}
