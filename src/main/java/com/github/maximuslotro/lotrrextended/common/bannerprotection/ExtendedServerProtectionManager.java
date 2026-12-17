package com.github.maximuslotro.lotrrextended.common.bannerprotection;

import javax.annotation.Nullable;

import com.github.maximuslotro.lotrrextended.common.commands.ExtendedServerProtectionComamnd;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.server.ServerWorld;

public class ExtendedServerProtectionManager {

	public static boolean isProtected(ServerWorld pLevel, BlockPos pPos, @Nullable PlayerEntity pPlayer) {
		if(ExtendedServerProtectionComamnd.protectRadius<=0) {
			return false;
		}
		BlockPos blockpos = ExtendedServerProtectionComamnd.protectCenter;
		int i = MathHelper.abs(pPos.getX() - blockpos.getX());
		int j = MathHelper.abs(pPos.getZ() - blockpos.getZ());
		int k = Math.max(i, j);
		return k <= ExtendedServerProtectionComamnd.protectRadius;
	}
}
