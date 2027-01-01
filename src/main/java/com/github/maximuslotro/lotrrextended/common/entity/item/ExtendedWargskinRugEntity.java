package com.github.maximuslotro.lotrrextended.common.entity.item;

import com.github.maximuslotro.lotrrextended.ExtendedVanillaProtectionHandlers;
import com.github.maximuslotro.lotrrextended.common.bannerprotection.ExtendedBannerProtectionManager;
import com.github.maximuslotro.lotrrextended.common.bannerprotection.ExtendedBannerProtectionManager.ProtectionInstance;
import com.github.maximuslotro.lotrrextended.common.item.ExtendedWargskinRugItem;

import lotr.common.entity.npc.WargType;
import lotr.common.init.ExtendedEntities;
import lotr.common.init.LOTRSoundEvents;
import net.minecraft.block.SoundType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;

public class ExtendedWargskinRugEntity extends Entity {
	private static final DataParameter<Integer> WARG_TYPE = EntityDataManager.defineId(ExtendedWargskinRugEntity.class, DataSerializers.INT);
	private int timeUntilGrowl = this.getRandomGrowlDelay();

	public ExtendedWargskinRugEntity(EntityType<? extends ExtendedWargskinRugEntity> pType, World pLevel) {
		super(pType, pLevel);
	}

	public ExtendedWargskinRugEntity(World pLevel, WargType wargType) {
		this(ExtendedEntities.WARGSKIN_RUG.get(), pLevel);
		this.setWargType(wargType);
	}

	@Override
	protected void defineSynchedData() {
		this.entityData.define(WARG_TYPE, WargType.BROWN.getId());
	}

	public WargType getWargType() {
		return WargType.forId(this.entityData.get(WARG_TYPE));
	}

	public void setWargType(WargType wargType) {
		this.entityData.set(WARG_TYPE, wargType.getId());
	}

	@Override
	protected void addAdditionalSaveData(CompoundNBT pCompound) {
		pCompound.putInt("WargType", this.getWargType().getId());
	}

	@Override
	protected void readAdditionalSaveData(CompoundNBT pCompound) {
		this.setWargType(WargType.forId(pCompound.getInt("WargType")));
	}

	@Override
	public void tick() {
		super.tick();
		this.tickMovement();
		if (!this.level.isClientSide) {
			this.tickGrowl();
		}
	}

	private void tickMovement() {
		if (!this.isNoGravity()) {
			this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.04D, 0.0D));
		}
		// Slide out if a block has been placed on top of the rug
		double centerY = (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0D;
		BlockPos centerPos = new BlockPos(this.getX(), centerY, this.getZ());
		if (this.level.getBlockState(centerPos).isCollisionShapeFullBlock(this.level, centerPos)) {
			this.moveTowardsClosestSpace(this.getX(), centerY, this.getZ());
		}
		this.move(MoverType.SELF, this.getDeltaMovement());

		float friction = 0.98F;
		if (this.onGround) {
			BlockPos groundPos = new BlockPos(this.getX(), this.getY() - 1.0D, this.getZ());
			friction *= this.level.getBlockState(groundPos).getSlipperiness(this.level, groundPos, this);
		}
		Vector3d motion = this.getDeltaMovement().multiply(friction, 0.98D, friction);
		if (this.onGround) {
			motion = motion.multiply(1.0D, -0.5D, 1.0D);
		}
		this.setDeltaMovement(motion);
	}

	private void tickGrowl() {
		if (this.timeUntilGrowl > 0) {
			--this.timeUntilGrowl;
		} else if (this.random.nextInt(5000) == 0) {
			this.playSound(LOTRSoundEvents.WARG_AMBIENT, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
			this.timeUntilGrowl = this.getRandomGrowlDelay();
		}
	}

	private int getRandomGrowlDelay() {
		return (60 + this.random.nextInt(150)) * 20;
	}

	@Override
	public boolean hurt(DamageSource pSource, float pAmount) {
		if (this.isInvulnerableTo(pSource)) {
			return false;
		}
		if (this.level.isClientSide || this.removed) {
			return true;
		}
		PlayerEntity player = pSource.getEntity() instanceof PlayerEntity ? (PlayerEntity)pSource.getEntity() : null;
		if (this.isProtectedFrom(pSource, player)) {
			return false;
		}
		SoundType sound = SoundType.WOOL;
		this.level.playSound(null, this.getX(), this.getY(), this.getZ(), sound.getBreakSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
		boolean isCreative = player != null && player.abilities.instabuild;
		if (!isCreative && this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
			this.spawnAtLocation(this.getRugItem());
		}
		this.remove();
		return true;
	}

	private boolean isProtectedFrom(DamageSource source, PlayerEntity player) {
		return ExtendedVanillaProtectionHandlers.isUnderSpawnProtection((ServerWorld)this.level, this.blockPosition(), player, true, true, false)
			|| ExtendedBannerProtectionManager.getProtectionStatus(this.level, this.blockPosition(), new ProtectionInstance.DamageSourceProtection(source)).isNotAllowed();
	}

	private ItemStack getRugItem() {
		return new ItemStack(ExtendedWargskinRugItem.getRugForType(this.getWargType()));
	}

	@Override
	public ItemStack getPickedResult(RayTraceResult target) {
		return this.getRugItem();
	}

	@Override
	public boolean isPickable() {
		return !this.removed;
	}

	/**
	 * Lets other entities stand on the rug
	 */
	@Override
	public boolean canBeCollidedWith() {
		return !this.removed;
	}

	/**
	 * The head, tail and legs stick out past the bounding box
	 */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getBoundingBoxForCulling() {
		return this.getBoundingBox().inflate(1.0D);
	}

	@Override
	public IPacket<?> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}
