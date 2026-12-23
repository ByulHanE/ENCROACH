package com.example.encroach.client.renderer;

import com.encroach.tacgear.client.mob.BdGearLayer;
import com.example.encroach.client.model.BlackDivisionGuardModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;


/**
 * 블랙 디비전 Guard 렌더러 — 몹 모델 + 손 아이템(TaCZ 총 · 토마호크 · 수류탄) + TacGear 장비 층(BdGearLayer, 안 A).
 * 등록(클라이언트): event.registerEntityRenderer(ModEntities.BLACK_DIVISION_GUARD.get(), BlackDivisionGuardRenderer::new);
 *                   event.registerLayerDefinition(BlackDivisionGuardModel.LAYER_LOCATION, BlackDivisionGuardModel::createBodyLayer);
 */
public class BlackDivisionGuardRenderer<T extends Mob & BlackDivisionGuardModel.Animated & BdGearWearer> extends MobRenderer<T, BlackDivisionGuardModel<T>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("encroach", "textures/entity/black_division_guard.png");

    public BlackDivisionGuardRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BlackDivisionGuardModel<>(ctx.bakeLayer(BlackDivisionGuardModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
        this.addLayer(new BdGearLayer<>(this, (model, bone) -> model.path(bone), BdGearWearer::bdPieces));
    }

    @Override
    public void render(T entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
		super.render(entity, yaw, partialTicks, pose, buffers, light);
    }

    /** 사망: 애니메이션이 스스로 뒤로 누움 — 바닐라 '옆으로 넘어짐' 회전은 끔. */
    @Override
    protected float getFlipDegrees(T entity) { return 0.0F; }

    @Override
    public ResourceLocation getTextureLocation(T entity) { return TEXTURE; }
}
