package lotr.common.entity.npc.ai.goal;

import lotr.common.entity.npc.ExtendedIMerchantEntity;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;

public class ExtendedInteractableWaterAvoidingRandomWalkingGoal extends WaterAvoidingRandomWalkingGoal {

    ExtendedIMerchantEntity interactableEntity;

    public ExtendedInteractableWaterAvoidingRandomWalkingGoal(CreatureEntity p_i47301_1_, ExtendedIMerchantEntity interactableEntity, double p_i47301_2_) {
        super(p_i47301_1_, p_i47301_2_);

        this.interactableEntity = interactableEntity;
    }

    @Override
	public boolean canUse() {
        if (!interactableEntity.getPlayerInteractingWith().isPresent()) {
            return super.canUse();
        } else {
            return false;
        }
    }

    @Override
	public boolean canContinueToUse() {
        if (!interactableEntity.getPlayerInteractingWith().isPresent()) {
            return super.canContinueToUse();
        } else {
            return false;
        }
    }
}
