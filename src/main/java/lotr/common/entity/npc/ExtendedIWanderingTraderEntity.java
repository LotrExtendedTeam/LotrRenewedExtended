package lotr.common.entity.npc;

public interface ExtendedIWanderingTraderEntity extends ExtendedIMerchantEntity {

	String getDepartureLine();

	NPCEntity createEscort();

    int getFactionColor();

}
