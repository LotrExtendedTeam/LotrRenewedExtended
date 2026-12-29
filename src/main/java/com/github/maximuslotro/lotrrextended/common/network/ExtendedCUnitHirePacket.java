package com.github.maximuslotro.lotrrextended.common.network;

import com.github.maximuslotro.lotrextended.api.events.player.ExtendedUnitHireEvent;
import com.github.maximuslotro.lotrrextended.ExtendedLog;
import com.github.maximuslotro.lotrrextended.common.advancements.ExtendedCriteriaTriggers;
import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedHiredUnitProfile;
import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedHiredUnitProfileManager;
import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedUnitCombatTypes;
import com.github.maximuslotro.lotrrextended.common.utils.ExtendedCoinUtils;

import lotr.common.data.LOTRLevelData;
import lotr.common.data.LOTRPlayerData;
import lotr.common.entity.npc.*;
import lotr.common.entity.npc.data.ExtendedNpcHiredUnitInfoHolder.UnitHiredInformation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.Objects;
import java.util.function.Supplier;

public class ExtendedCUnitHirePacket {

    private int captainId;
    private ResourceLocation unitProfileID;
    private String squad;

    public ExtendedCUnitHirePacket(int captainId, ResourceLocation unitID, String squad) {
       this.captainId = captainId;
       this.unitProfileID = unitID;
       this.squad = squad;
    }

    public static void encode(ExtendedCUnitHirePacket packet, PacketBuffer buf) {
        buf.writeInt(packet.captainId);
        buf.writeResourceLocation(packet.unitProfileID);
        if(packet.squad!=null && !packet.squad.isEmpty()) {
        	buf.writeBoolean(true);
        	buf.writeUtf(packet.squad);
        }else {
        	buf.writeBoolean(false);
        }
    }

    public static ExtendedCUnitHirePacket decode(PacketBuffer buf) {
        return new ExtendedCUnitHirePacket(buf.readInt(), buf.readResourceLocation(), buf.readBoolean() ? buf.readUtf() : "");
    }

    public static void handle(ExtendedCUnitHirePacket packet, Supplier<NetworkEvent.Context> context) {
    	context.get().setPacketHandled(true);
        Entity entityCaptain = context.get().getSender().level.getEntity(packet.captainId);
        if (!(entityCaptain instanceof ExtendedICaptainEntity)) {
            ExtendedLog.error("Received a captain entity not of type ExtendedCaptainEntity from {}", Objects.requireNonNull(context.get().getSender()).getName().getString());
            return;
        }

        NPCEntity captainNpc = (NPCEntity)entityCaptain;
        ServerPlayerEntity player = context.get().getSender();

        ExtendedHiredUnitProfile unitProfile = ExtendedHiredUnitProfileManager.INSTANCE.get(packet.unitProfileID);
        LOTRPlayerData playerData = LOTRLevelData.getSidedData(player);

        if(unitProfile.isEmptyUnitType()) {
        	player.sendMessage(new TranslationTextComponent("ERROR: TRIED HIRING UNKNOWN UNIT TYPE"), Util.NIL_UUID);
        	return;
        }

        int alignmentRequired = unitProfile.getHiringAlignmentRequired();
        // verify the player has enough alignment
        if(alignmentRequired > playerData.getAlignmentData().getAlignment(captainNpc.getFaction())) {
        	player.sendMessage(new TranslationTextComponent("gui.lotrextended.hiring.not_alignment", unitProfile.getHiringAlignmentRequired()), Util.NIL_UUID);
            return;
        }
        
        boolean pledgedToCaptain = playerData.getAlignmentData().isPledgedTo(captainNpc.getFaction());
        // verify the player has pledge if needed
        if(unitProfile.isHiringRequiresPledge() && !pledgedToCaptain) {
        	player.sendMessage(new TranslationTextComponent("gui.lotrextended.hiring.not_pledged"), Util.NIL_UUID);
            return;
        }
 
        int coinCost = unitProfile.getHiringCostCalculated(pledgedToCaptain, alignmentRequired);
        // verify the player has enough coins
        if (!player.isCreative() && coinCost > ExtendedCoinUtils.totalValueInInventory(player.inventory)) {
            player.sendMessage(new TranslationTextComponent("gui.lotrextended.hiring.not_enough_money", coinCost), Util.NIL_UUID);
            return;
        }

        // spawn the actual NPC
        Entity newEntity = unitProfile.getUnitEntityType().spawn((ServerWorld) entityCaptain.level, null, player, new BlockPos(entityCaptain.getX(), entityCaptain.getY(), entityCaptain.getZ()), SpawnReason.TRIGGERED, true, false);

        if(unitProfile.getUnitType()==ExtendedUnitCombatTypes.FARMHAND && !(newEntity instanceof ExtendedIFarmhand)) {
        	ExtendedLog.error("Unit {} is farmand type, but does not implement ExtendedIFarmhand! DEVELOPMENT BUG, pls report!");
        }
        if (newEntity != null && newEntity instanceof NPCEntity) {
        	UnitHiredInformation hireInfo = new UnitHiredInformation(alignmentRequired, pledgedToCaptain);
        	((ExtendedINPCEntity)newEntity).getUnitInfo().setNpcAsHired(player, unitProfile.getId(), hireInfo);
        	if(packet.squad!=null && !packet.squad.isEmpty()) {
        		((ExtendedINPCEntity)newEntity).getUnitInfo().setSquad(packet.squad);
        	}
        	if(!player.isCreative()) {
        		ExtendedCoinUtils.removeCoins(player, player.inventory, coinCost);
        	}
            player.sendMessage(new TranslationTextComponent("gui.lotrextended.hiring.unit_has_been_hired", new TranslationTextComponent(unitProfile.getEntityUnitTypeName()), coinCost), Util.NIL_UUID);
            LOTRLevelData.getSidedData(player).getFactionStatsData().getFactionStats(captainNpc.getFaction()).addHire();
            ExtendedCriteriaTriggers.UNIT_HIRED_TRIGGER.trigger(player, entityCaptain.getType(), newEntity.getType(), coinCost);
			MinecraftForge.EVENT_BUS.post(new ExtendedUnitHireEvent(player, captainNpc, newEntity, pledgedToCaptain, coinCost, alignmentRequired));
        }
    }
}
