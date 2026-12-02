package com.github.maximuslotro.lotrextended.mixins.net.minecraft.world.chunk.storage;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.github.maximuslotro.lotrextended.mixinhelpers.ExtendedIDeletableRegionFile;

import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.storage.RegionBitmap;
import net.minecraft.world.chunk.storage.RegionFile;

@Mixin(RegionFile.class)
public class MixinRegionFile implements ExtendedIDeletableRegionFile{
	@Shadow 
	@Final 
	private IntBuffer offsets;
	@Shadow 
	@Final 
	private IntBuffer timestamps;
	@Shadow 
	@Final 
	protected RegionBitmap usedSectors;
	@Shadow 
	@Final 
	private FileChannel file;

	@Shadow 
	private void writeHeader() throws IOException {}
	@Shadow 
	private Path getExternalChunkPath(ChunkPos pos) { return null; }
	@Shadow 
	private static int getSectorNumber(int packed) { return 0; }
	@Shadow 
	private static int getNumSectors(int packed) { return 0; }
	@Shadow 
	private int getOffset(ChunkPos pChunkPos) { return 0; }

	@Override
	public long deleteChunk$Extended(ChunkPos pos) throws IOException {
		int i = getOffset(pos);
		if(i == 0) return 0L;

		int sectorNumber = getSectorNumber(i);
		int numSectors = getNumSectors(i);
		long freedBytes = (long) numSectors * 4096L;

		if(sectorNumber != 0) {
			ByteBuffer headerBuf = ByteBuffer.allocate(5);
			this.file.read(headerBuf, (long) sectorNumber * 4096L);
			headerBuf.flip();
			if(headerBuf.remaining() >= 5) {
				int length = headerBuf.getInt();
				byte version = headerBuf.get();
				Path externalPath = this.getExternalChunkPath(pos);
				if((version & 128) != 0 && Files.isRegularFile(externalPath)) {
					freedBytes = 4096L + Files.size(externalPath);
					Files.deleteIfExists(externalPath);
				} else if (length > 0) {
					freedBytes = (long) length + 4L;
				}
			}
		}
		this.offsets.put(i, 0);
		this.timestamps.put(i, 0);
		this.writeHeader();

		if(sectorNumber != 0 && numSectors > 0) {
			this.usedSectors.free(sectorNumber, numSectors);
		}
		this.file.force(false);
		return freedBytes;
	}
}
