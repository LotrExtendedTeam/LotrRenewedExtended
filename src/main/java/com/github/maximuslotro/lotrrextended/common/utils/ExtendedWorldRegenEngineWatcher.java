package com.github.maximuslotro.lotrrextended.common.utils;

import java.util.UUID;

import javax.annotation.Nullable;

import com.github.maximuslotro.lotrrextended.ExtendedLog;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedPacketHandler;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedSWorldPruneProgress;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Util;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.BossInfo.Color;
import net.minecraft.world.BossInfo.Overlay;
import net.minecraft.world.server.ServerBossInfo;

public class ExtendedWorldRegenEngineWatcher {
	public static ExtendedWorldRegenEngine ACTIVE_ENGINE = null;
	@Nullable
	public static UUID ACTIVE_PLAYER = null;
	public static boolean CONSOLE_INITIATED = false;
	@Nullable
	public static ServerBossInfo ACTIVE_BAR = null;
	public static MinecraftServer server;

	public static boolean startWorldPrune(MinecraftServer pServer, @Nullable ServerPlayerEntity player, boolean isCommand, boolean dryRun) {
		if(ExtendedWorldRegenEngineWatcher.ACTIVE_ENGINE != null && !ExtendedWorldRegenEngineWatcher.ACTIVE_ENGINE.isFinished()) {
			return false;
		}
		// Kick all other players (if started by a player, keep that player online)
		UUID initiatorId = player != null ? player.getUUID() : null;
		for (ServerPlayerEntity other : pServer.getPlayerList().getPlayers()) {
			if (initiatorId == null || !other.getUUID().equals(initiatorId)) {
				other.connection.disconnect(new TranslationTextComponent("multiplayer.disconnect.lotrextended.pruning.start"));
			}
		}
		server = pServer;
		ACTIVE_PLAYER = initiatorId;
		CONSOLE_INITIATED = (player == null);
		ACTIVE_ENGINE = new ExtendedWorldRegenEngine(dryRun);

		if (player != null) {
			ACTIVE_BAR = new ServerBossInfo(new TranslationTextComponent("command.lotrextended.prune.starting"), Color.BLUE, Overlay.PROGRESS);
			ACTIVE_BAR.addPlayer(player);
		} else {
			ACTIVE_BAR = null;
			ExtendedLog.info("Starting world prune from console (dryRun={}).", dryRun);
		}
	
		// Start command progress thread
		startProgressWatcher(server);
		return true;

	}

	public static void stopWorldPrune() {
		if (ExtendedWorldRegenEngineWatcher.ACTIVE_ENGINE == null || ExtendedWorldRegenEngineWatcher.ACTIVE_ENGINE.isFinished()) {
			return;
		}
		ExtendedWorldRegenEngineWatcher.ACTIVE_ENGINE.cancel();
	}
	public static void startProgressWatcher(MinecraftServer server) {
		new Thread(() -> {
			if(ACTIVE_ENGINE==null) {
				return;
			}
			String lastConsoleMessage = null;
			long lastConsoleLogTime = 0L;
			while (ACTIVE_ENGINE!=null && !ACTIVE_ENGINE.isFinished()) {
				ServerPlayerEntity player = ACTIVE_PLAYER != null ? server.getPlayerList().getPlayer(ACTIVE_PLAYER) : null;

				ExtendedWorldRegenEngine.Stage stage = ACTIVE_ENGINE.getStage();
				TranslationTextComponent text;
				float progress = 0f;
				if (stage == ExtendedWorldRegenEngine.Stage.SCANNING_CHUNKS) {
					int chunks = ACTIVE_ENGINE.getTotalChunks();
					int currentRegions = ACTIVE_ENGINE.getCurrentRegions();
					int totalRegions = ACTIVE_ENGINE.getTotalRegions();
					text = new TranslationTextComponent("gui.lotrextended.worldprune.scanning", currentRegions, totalRegions, chunks);
					progress = 1.0f;
				}else if (stage == ExtendedWorldRegenEngine.Stage.DELETING_REGIONS) {
					int regions = ACTIVE_ENGINE.getTotalRegions();
					int done = ACTIVE_ENGINE.getDeletedRegions() + ACTIVE_ENGINE.getProtectedRegions() + ACTIVE_ENGINE.getSkippedLoadedRegions();
					int percent = 0;
					if (regions > 0) {
						progress = (float) done / regions;
						percent = (int)(progress * 100);
					}
					text = new TranslationTextComponent("gui.lotrextended.worldprune.processing", percent, done, regions);

				} else {
					int chunks = ACTIVE_ENGINE.getTotalChunks();
					int done = ACTIVE_ENGINE.getDeletableChunks() + ACTIVE_ENGINE.getBannerProtected() + ACTIVE_ENGINE.getWaypointProtected() + ACTIVE_ENGINE.getSpawnProtected() + ACTIVE_ENGINE.getErrorProtected();
					int percent = 0;
					if (chunks > 0) {
						progress = (float) done / chunks;
						percent = (int)(progress * 100);
					}
					text = new TranslationTextComponent("gui.lotrextended.worldprune.checking", percent, done, chunks);
				}

				if (player != null) {
					if (ACTIVE_BAR != null) {
						if (!ACTIVE_BAR.getPlayers().contains(player)) {
							ACTIVE_BAR.addPlayer(player);
						}
						ACTIVE_BAR.setName(text);
						ACTIVE_BAR.setPercent(progress);
					}
					sendPruneDataPacket(player);
				}else if (CONSOLE_INITIATED) {
					String statusMsg = text.getString();
					long now = System.currentTimeMillis();
					if (!statusMsg.equals(lastConsoleMessage) && (now - lastConsoleLogTime) >= 5000L) {
						ExtendedLog.info("[WorldPrune] {}", statusMsg);
						lastConsoleMessage = statusMsg;
						lastConsoleLogTime = now;
					}
				}

				try {
					Thread.sleep(1000L);
				} catch (InterruptedException ignored) {}
			}
			if (ACTIVE_BAR != null) {
				ACTIVE_BAR.removeAllPlayers();
				ACTIVE_BAR = null;
			}
			ServerPlayerEntity player = ACTIVE_PLAYER != null ? server.getPlayerList().getPlayer(ACTIVE_PLAYER) : null;
			if (player != null) {
				sendPruneDataPacket(player);
				sendSummaryToPlayer(player, ACTIVE_ENGINE);
			}else if (CONSOLE_INITIATED && ACTIVE_ENGINE != null) {
				sendSummaryToConsole(server, ACTIVE_ENGINE);
			}
			ACTIVE_ENGINE = null;
			ACTIVE_PLAYER = null;
		}).start();
	}

	private static void sendSummaryToPlayer(ServerPlayerEntity player, ExtendedWorldRegenEngine engine) {
		if(engine.isDryRun()) {
			player.sendMessage(new StringTextComponent("[Dry Run Mode] Would have pruned [" + engine.getDeletedRegions() + "] region files"), Util.NIL_UUID);
			player.sendMessage(new StringTextComponent("While skipping [" + engine.getProtectedRegions() + "] region files"), Util.NIL_UUID);
		} else {
			player.sendMessage(new StringTextComponent("Pruning complete! Deleted [" + engine.getDeletedRegions() + "] region files"), Util.NIL_UUID);
			player.sendMessage(new StringTextComponent("Skipped [" + engine.getProtectedRegions() + "] protected region files"), Util.NIL_UUID);
			player.sendMessage(new StringTextComponent("Skipped [" + engine.getSkippedLoadedRegions() + "] loaded region files"), Util.NIL_UUID);
		}
	}

	private static void sendSummaryToConsole(MinecraftServer server, ExtendedWorldRegenEngine engine) {
		if (engine.isDryRun()) {
			server.sendMessage(new StringTextComponent("[Dry Run Mode] Would have pruned [" + engine.getDeletedRegions() + "] region files"), Util.NIL_UUID);
			server.sendMessage(new StringTextComponent("While skipping [" + engine.getProtectedRegions() + "] region files"), Util.NIL_UUID);
		} else {
			server.sendMessage(new StringTextComponent("Pruning complete! Deleted [" + engine.getDeletedRegions() + "] region files"), Util.NIL_UUID);
			server.sendMessage(new StringTextComponent("Skipped [" + engine.getProtectedRegions() + "] protected region files"), Util.NIL_UUID);
			server.sendMessage(new StringTextComponent("Skipped [" + engine.getSkippedLoadedRegions() + "] loaded region files"), Util.NIL_UUID);
		}
	}
	public static void sendPruneDataPacket(ServerPlayerEntity player) {
		if(player!=null && !player.hasDisconnected()) {
			ExtendedPacketHandler.sendToClient(new ExtendedSWorldPruneProgress(ACTIVE_ENGINE), player);
		}
	}
}
