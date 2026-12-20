package lotr.client.render.entity.model.armor;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.entity.LivingEntity;

public class ExtendedModelBlackNumenoreanHelmet<E extends LivingEntity> extends ExtendedModelGalvornHelmet<E> {

	public ExtendedModelBlackNumenoreanHelmet(BipedModel<E> referenceBipedModel) {
		this(referenceBipedModel, 1.0F);
	}

	public ExtendedModelBlackNumenoreanHelmet(BipedModel<E> referenceBipedModel, float f) {
		super(referenceBipedModel, f);
	}
}
