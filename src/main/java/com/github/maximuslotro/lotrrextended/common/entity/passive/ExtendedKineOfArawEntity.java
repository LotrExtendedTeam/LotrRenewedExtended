package com.github.maximuslotro.lotrrextended.common.entity.passive;

import lotr.common.init.ExtendedEntities;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * A larger, tougher and faster charging breed of aurochs.
 */
public class ExtendedKineOfArawEntity extends ExtendedAurochsEntity {
	/** Size relative to a regular aurochs */
	public static final float SCALE = 1.15F;

	public ExtendedKineOfArawEntity(EntityType<? extends ExtendedKineOfArawEntity> type, World world) {
		super(type, world);
	}

	public static AttributeModifierMap.MutableAttribute createKineOfArawAttributes() {
		return createAurochsAttributes().add(Attributes.MAX_HEALTH, 40.0D).add(Attributes.ATTACK_DAMAGE, 5.0D);
	}

	@Override
	protected double getChargeSpeed() {
		return 1.9D;
	}

	@Override
	public ExtendedKineOfArawEntity getBreedOffspring(ServerWorld world, AgeableEntity mate) {
		return ExtendedEntities.KINE_OF_ARAW.get().create(world);
	}
}
