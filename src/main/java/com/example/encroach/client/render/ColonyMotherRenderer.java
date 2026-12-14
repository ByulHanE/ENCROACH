package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.ColonyMotherModel;
import com.example.encroach.entity.infected.ColonyMotherEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** 군체의 어머니 v4: 받은 모델 그대로, 그림자 1.8, 옆으로 쓰러지지 않음(자기 사망 동작), 4페이즈엔 발광 부위(#E0C46A → #D8423A) 텍스처 */
public class ColonyMotherRenderer extends SeaRenderer<ColonyMotherEntity, ColonyMotherModel<ColonyMotherEntity>> {
    private static final ResourceLocation P4 = EncroachMod.id("textures/entity/colony_mother_p4.png");

    public ColonyMotherRenderer(EntityRendererProvider.Context c, ColonyMotherModel<ColonyMotherEntity> model) { super(c, model, "colony_mother", 1.8F); }

    @Override
    public ResourceLocation getTextureLocation(ColonyMotherEntity e) {
        return e.getPhase() >= 4 ? P4 : super.getTextureLocation(e);
    }
}
