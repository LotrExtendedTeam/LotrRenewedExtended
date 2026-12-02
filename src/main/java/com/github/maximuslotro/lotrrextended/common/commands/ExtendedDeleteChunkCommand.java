package com.github.maximuslotro.lotrrextended.common.commands;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

import com.github.maximuslotro.lotrextended.mixinhelpers.ExtendedIDeletableRegionFile;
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
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunk;
import net.minecraft.world.chunk.storage.RegionFile;
import net.minecraft.world.server.ChunkHolder;
import net.minecraft.world.server.ChunkManager;
import net.minecraft.world.server.ServerChunkProvider;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.ChunkEvent;

public class ExtendedDeleteChunkCommand {
	public static void register(CommandDispatcher<CommandSource> dispatcher) {
		dispatcher.register(Commands.literal("lotrExtendedDeleteChunk")
				.requires(context -> context.hasPermission(4))
				.then(Commands.argument("pos", Vec3Argument.vec3())
						.executes(context -> deleteChunk(context.getSource(), Vec3Argument.getVec3(context, "pos")))));
	}

	public static int deleteChunk(CommandSource source, Vector3d pPos) throws CommandSyntaxException {
		ServerWorld world = source.getLevel();
		if(world.tickingEntities) {
			world.getServer().execute(() -> {
				try {
					deleteChunk(source, pPos);
				} catch (CommandSyntaxException e) {
					source.sendFailure(new StringTextComponent(e.getMessage()));
				}
			});
			return Command.SINGLE_SUCCESS;
		}

		BlockPos blockPos = new BlockPos(pPos.x, pPos.y, pPos.z);
		ChunkPos chunkPos = new ChunkPos(blockPos);

		ServerChunkProvider chunkProvider = world.getChunkSource();
		ChunkManager chunkManager = chunkProvider.chunkMap;
		long packedPos = chunkPos.toLong();

		chunkProvider.save(true);
		chunkManager.flushWorker();

		boolean wasLoaded = chunkProvider.hasChunk(chunkPos.x, chunkPos.z);
		unloadChunkWithoutSaving(chunkManager, world, chunkPos, packedPos);

		RegionFile regionFile;
		try {
			regionFile = getCachedRegionFile(chunkManager, chunkPos);
		} catch (IOException e) {
			source.sendFailure(new StringTextComponent("Cannot access region file for chunk " + chunkPos + ": " + e.getMessage()));
			e.printStackTrace();
			return 0;
		}

		if(regionFile == null) {
			source.sendFailure(new StringTextComponent("Region file for chunk " + chunkPos + " is not available."));
			return 0;
		}

		if(!regionFile.hasChunk(chunkPos)) {
			source.sendFailure(new StringTextComponent("Chunk " + chunkPos + " does not exist in region storage."));
			return 0;
		}

		if(!(regionFile instanceof ExtendedIDeletableRegionFile)) {
			source.sendFailure(new StringTextComponent("Region file does not support chunk deletion."));
			return 0;
		}

		ExtendedIDeletableRegionFile deletable = (ExtendedIDeletableRegionFile) regionFile;
		long bytesFreed;
		try {
			bytesFreed = deletable.deleteChunk$Extended(chunkPos);
			chunkManager.flushWorker();
		} catch (IOException e) {
			source.sendFailure(new StringTextComponent("Failed to delete chunk: " + e.getMessage()));
			e.printStackTrace();
			return 0;
		}

		String freedFormatted = String.format("%.2f KB", bytesFreed / 1024.0);
		source.sendSuccess(new StringTextComponent("Deleted chunk [" + chunkPos.x + ", " + chunkPos.z + "] (" + freedFormatted + "). It will regenerate on next load" + (wasLoaded ? " (was loaded in memory)." : ".")), true);
		return Command.SINGLE_SUCCESS;
	}

	private static void unloadChunkWithoutSaving(ChunkManager chunkManager, ServerWorld world, ChunkPos chunkPos, long packedPos) {
		chunkManager.toDrop.remove(packedPos);
		chunkManager.chunkTypeCache.remove(packedPos);

		ChunkHolder holder = chunkManager.updatingChunkMap.remove(packedPos);
		if(holder == null) {
			holder = chunkManager.visibleChunkMap.get(packedPos);
		}
		chunkManager.pendingUnloads.remove(packedPos);

		IChunk chunk = null;
		if(holder != null) {
			CompletableFuture<IChunk> future = holder.getChunkToSave();
			chunk = future.getNow(null);
			if (chunk == null) {
				chunk = holder.getLastAvailable();
			}
		}

		if(chunk instanceof Chunk) {
			Chunk fullChunk = (Chunk) chunk;
			fullChunk.setLoaded(false);
			MinecraftForge.EVENT_BUS.post(new ChunkEvent.Unload(fullChunk));
		}

		if(chunkManager.entitiesInLevel.remove(packedPos) && chunk instanceof Chunk) {
			world.unload((Chunk) chunk);
		}

		chunkManager.getLightEngine().updateChunkStatus(chunkPos);
		chunkManager.getLightEngine().tryScheduleUpdate();
		chunkManager.progressListener.onStatusChange(chunkPos, null);

		chunkManager.modified = true;
		chunkManager.promoteChunkMap();
	}

	private static RegionFile getCachedRegionFile(ChunkManager chunkManager, ChunkPos chunkPos) throws IOException {
		chunkManager.flushWorker();
		return chunkManager.worker.storage.getRegionFile(chunkPos);
	}
}
