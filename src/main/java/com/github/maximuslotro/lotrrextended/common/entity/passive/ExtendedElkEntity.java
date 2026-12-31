package com.github.maximuslotro.lotrrextended.common.entity.passive;

import javax.annotation.Nullable;

import com.github.maximuslotro.lotrrextended.common.entity.ai.goal.ExtendedTamingGoal;
import com.github.maximuslotro.lotrrextended.common.init.ExtendedSounds;
import com.github.maximuslotro.lotrrextended.common.init.ExtendedTags;

import lotr.common.init.ExtendedEntities;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * A rideable animal that fights back when attacked, and defends the young of its herd
 */
public class ExtendedElkEntity extends ExtendedAbstractGenderedHorseEntity {
	private static final double HERD_DEFENCE_RANGE = 12.0D;

	public ExtendedElkEntity(EntityType<? extends ExtendedElkEntity> entityType, World world) {
		super(entityType, world);
	}

	public static AttributeModifierMap.MutableAttribute createElkAttributes() {
		return createBaseHorseAttributes().add(Attributes.ATTACK_DAMAGE, 3.0D);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.2D) {
			@Override
			public boolean canUse() {
				return isBaby() && super.canUse();
			}
		});
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, true) {
			@Override
			public boolean canUse() {
				return !isBaby() && super.canUse();
			}
		});
		this.goalSelector.addGoal(2, new ExtendedTamingGoal(this, 1.2D));
		this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D, ExtendedElkEntity.class));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.0D));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.7D));
		this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 6.0F));
		this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	protected void randomizeAttributes() {
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.generateRandomMaxHealth());
		this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.generateRandomSpeed());
		this.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(this.generateRandomJumpStrength());
	}

	/**
	 * @return the max health of a random horse, increased by up to half
	 */
	@Override
	protected float generateRandomMaxHealth() {
		return super.generateRandomMaxHealth() * (1.0F + this.random.nextFloat() * 0.5F);
	}

	@Override
	public boolean hurt(DamageSource pSource, float pAmount) {
		boolean hurt = super.hurt(pSource, pAmount);
		Entity attacker = pSource.getEntity();
		if (hurt && this.isBaby() && attacker instanceof LivingEntity) {
			for (ExtendedElkEntity elk : this.level.getEntitiesOfClass(ExtendedElkEntity.class, this.getBoundingBox().inflate(HERD_DEFENCE_RANGE), elk -> !elk.isBaby() && !elk.isTamed())) {
				elk.setLastHurtByMob((LivingEntity) attacker);
			}
		}
		return hurt;
	}

	/**
	 * Grazing elk cannot move, so they have to stop before they can fight
	 */
	@Override
	public void setTarget(@Nullable LivingEntity pTarget) {
		super.setTarget(pTarget);
		if (pTarget != null) {
			this.setEating(false);
		}
	}

	@Override
	public boolean canEatGrass() {
		return this.getTarget() == null;
	}

	@Override
	public ActionResultType mobInteract(PlayerEntity pPlayer, Hand pHand) {
		if (this.isAggressive()) {
			return ActionResultType.PASS;
		}
		ItemStack itemstack = pPlayer.getItemInHand(pHand);
		if (!this.isBaby()) {
			if (this.isTamed() && pPlayer.isSecondaryUseActive()) {
				this.openInventory(pPlayer);
				return ActionResultType.sidedSuccess(this.level.isClientSide);
			}
			if (this.isVehicle()) {
				return ActionResultType.PASS;
			}
		}

		if (!itemstack.isEmpty()) {
			if (this.isPossableFood(itemstack)) {
				if (!this.level.isClientSide && this.isTamed() && this.isBreedableFood(itemstack) && this.getAge() == 0 && this.canFallInLove()) {
					this.usePlayerItem(pPlayer, itemstack);
					this.eating();
					this.setInLove(pPlayer);
					return ActionResultType.SUCCESS;
				}
				return this.fedFood(pPlayer, itemstack);
			}

			ActionResultType itemResult = itemstack.interactLivingEntity(pPlayer, this, pHand);
			if (itemResult.consumesAction()) {
				return itemResult;
			}

			if (!this.isTamed()) {
				this.makeMad();
				return ActionResultType.sidedSuccess(this.level.isClientSide);
			}
		}

		if (this.isBaby()) {
			return ActionResultType.PASS;
		}
		this.doPlayerRide(pPlayer);
		return ActionResultType.sidedSuccess(this.level.isClientSide);
	}

	@Override
	public boolean isEdibleFood(ItemStack stack) {
		return stack.getItem().is(ExtendedTags.Items.ELK_FOOD);
	}

	@Override
	public boolean isBreedableFood(ItemStack stack) {
		return stack.getItem().is(ExtendedTags.Items.ELK_BREEDING);
	}

	@Override
	public boolean isGendered() {
		return false;
	}

	@Override
	public boolean canFoodHealAnimal() {
		return true;
	}

	@Override
	public ExtendedElkEntity getBreedingOffspring(ServerWorld pServerLevel, AgeableEntity pMate) {
		ExtendedElkEntity baby = ExtendedEntities.ELK.get().create(pServerLevel);
		baby.setGenderRandomly(isGendered());
		this.setOffspringAttributes(pMate, baby);
		if (this.isTamed() && ((ExtendedElkEntity) pMate).isTamed()) {
			baby.setTamed(true);
			baby.setOwnerUUID(this.getOwnerUUID());
		}
		return baby;
	}

	@Override
	public SoundEvent getSaddleSound() {
		return SoundEvents.HORSE_SADDLE;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		super.getAmbientSound();
		return ExtendedSounds.ELK_AMBIENT.get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource pDamageSource) {
		super.getHurtSound(pDamageSource);
		return ExtendedSounds.ELK_HURT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		super.getDeathSound();
		return ExtendedSounds.ELK_DEATH.get();
	}

	@Override
	protected SoundEvent getAngrySound() {
		super.getAngrySound();
		return SoundEvents.HORSE_ANGRY;
	}

	@Override
	protected SoundEvent getEatingSound() {
		return SoundEvents.HORSE_EAT;
	}
}
