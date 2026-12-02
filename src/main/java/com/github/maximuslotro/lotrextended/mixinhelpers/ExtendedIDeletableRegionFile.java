package com.github.maximuslotro.lotrextended.mixinhelpers;

import java.io.IOException;

import net.minecraft.util.math.ChunkPos;

public interface ExtendedIDeletableRegionFile {
	/**
	 * Deletes a chunk's header entry, external .mcc file (if any), and frees its sectors.
	 * @param pos The chunk position to delete
	 * @return size in bytes of the deleted chunk payload/sectors, or 0 if not present
	 * @throws IOException 
	 */
	long deleteChunk$Extended(ChunkPos pos) throws IOException;
}