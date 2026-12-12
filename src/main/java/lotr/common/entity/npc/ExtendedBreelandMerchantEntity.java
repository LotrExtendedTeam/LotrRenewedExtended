package lotr.common.entity.npc;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.github.maximuslotro.lotrrextended.common.init.ExtendedItems;
import com.github.maximuslotro.lotrrextended.common.traders.ExtendedTraderTypes;

import lotr.common.entity.npc.data.NPCGenderProvider;
import lotr.common.init.LOTREntities;
import lotr.common.init.LOTRItems;
import lotr.common.util.ExtendedTraderHelper;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
public class ExtendedBreelandMerchantEntity extends ExtendedBreelandTraderEntity implements ExtendedIWanderingTraderEntity {

	private static final SpawnEquipmentTable WEAPONS = SpawnEquipmentTable.of(LOTRItems.IRON_DAGGER, LOTRItems.BRONZE_DAGGER);

	private List<UUID> escorts = new ArrayList<>();

	public ExtendedBreelandMerchantEntity(EntityType<? extends ExtendedBreelandMerchantEntity> type, World w) {
		super(type, w);
	}

	public static AttributeModifierMap.MutableAttribute createAttributes() {
		return ExtendedBreelandTraderEntity.regAttrs().add(Attributes.MAX_HEALTH, 25.0D);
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
		this.npcItemsInv.setMeleeWeapon(WEAPONS.getRandomItem(this.random));
		this.setItemSlot(EquipmentSlotType.HEAD, new ItemStack(ExtendedItems.LEATHER_HAT.get()));
		return spawnData;
	}

	@Override
	public String getDepartureLine() {
		return "speechbank.breeland_merchant.departure." + (random.nextInt(5) + 1);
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
		return LOTREntities.BREE_GUARD.get().create(level);
	}

	@Override
	public ResourceLocation getTraderProfileId() {
		return ExtendedTraderTypes.BREE_MERCHANT;
	}

	@Override
	public int getFactionColor() {
		return this.getFaction().getColor();
	}
}