package lotr.common.entity.npc;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.github.maximuslotro.lotrrextended.common.traders.ExtendedTraderTypes;

import lotr.common.entity.npc.data.NPCGenderProvider;
import lotr.common.init.LOTREntities;
import lotr.common.init.LOTRItems;
import lotr.common.util.ExtendedTraderHelper;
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
	private List<UUID> escorts = new ArrayList<>();

	public ExtendedBlueMountainsMerchantEntity(EntityType<? extends ExtendedBlueMountainsMerchantEntity> type, World w) {
		super(type, w);
	}

	@Override
	public void addAdditionalSaveData(CompoundNBT tag) {
		super.addAdditionalSaveData(tag);
		ExtendedTraderHelper.saveWanderingTraderEscortUUIDs(this, escorts, tag);
	}

	@Override
	public void readAdditionalSaveData(CompoundNBT tag) {
		super.readAdditionalSaveData(tag);
		escorts = ExtendedTraderHelper.loadEscortUUIDs(tag);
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
	protected NPCGenderProvider getGenderProvider() {
		return NPCGenderProvider.MALE;
	}

	@Override
	public List<UUID> getEscortUUIDs() {
		return escorts;
	}

	@Override
	public void addEscort(UUID uuid) {
		escorts.add(uuid);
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

