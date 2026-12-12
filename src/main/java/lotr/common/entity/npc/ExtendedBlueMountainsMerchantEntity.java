package lotr.common.entity.npc;

import com.github.maximuslotro.lotrrextended.common.traders.ExtendedTraderTypes;

import lotr.common.init.LOTREntities;
import lotr.common.init.LOTRItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class ExtendedBlueMountainsMerchantEntity extends ExtendedBlueMountainsTraderEntity implements ExtendedIWanderingTraderEntity {

	public ExtendedBlueMountainsMerchantEntity(EntityType<? extends ExtendedBlueMountainsMerchantEntity> type, World w) {
		super(type, w);
	}

	@Override
	public ILivingEntityData finalizeSpawn(IServerWorld sw, DifficultyInstance diff, SpawnReason reason, ILivingEntityData spawnData, CompoundNBT dataTag) {
		spawnData = super.finalizeSpawn(sw, diff, reason, spawnData, dataTag);
		this.npcItemsInv.setMeleeWeapon(new ItemStack(LOTRItems.BLUE_DWARVEN_DAGGER.get()));
		this.npcItemsInv.clearIdleItem();
		return spawnData;
	}

	@Override
	public String getDepartureLine() {
		return "speechbank.blue_mountains_merchant.departure." + (random.nextInt(10) + 1);
	}

	@Override
	public NPCEntity createEscort() {
		return LOTREntities.BLUE_MOUNTAINS_DWARF.get().create(level);
	}

	@Override
	public ResourceLocation getTraderProfileId() {
		return ExtendedTraderTypes.BLUE_MOUNTAINS_MERCHANT;
	}

	@Override
	public int getFactionColor() {
		return this.getFaction().getColor();
	}
}

