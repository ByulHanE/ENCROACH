package com.example.encroach.client.renderer;

import com.encroach.tacgear.client.mob.BdGearLayer;
import com.encroach.tacgear.client.mob.BdPiece;
import com.example.encroach.client.model.BlackDivisionWedgeModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

import java.util.Set;

/**
 * 블랙 디비전 Wedge 렌더러 — 몹 모델 + 손 아이템(TaCZ 총 · 토마호크 · 수류탄) + TacGear 장비 층(BdGearLayer, 안 A).
 * 등록(클라이언트): event.registerEntityRenderer(ModEntities.BLACK_DIVISION_WEDGE.get(), BlackDivisionWedgeRenderer::new);
 *                   event.registerLayerDefinition(BlackDivisionWedgeModel.LAYER_LOCATION, BlackDivisionWedgeModel::createBodyLayer);
 */
public class BlackDivisionWedgeRenderer<T extends Mob & BlackDivisionWedgeModel.Animated & BdGearWearer> extends MobRenderer<T, BlackDivisionWedgeModel<T>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("encroach", "textures/entity/black_division_wedge.png");

    public BlackDivisionWedgeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BlackDivisionWedgeModel<>(ctx.bakeLayer(BlackDivisionWedgeModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
        this.addLayer(new BdGearLayer<>(this, (model, bone) -> model.path(bone), BdGearWearer::bdPieces));
    }

    @Override
    public void render(T entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
		Set<BdPiece> s = entity.bdPieces();
		this.model.setHeadGearWorn(s != null && (s.contains(BdPiece.HELMET) || s.contains(BdPiece.GAS_MASK)));   // 얼굴 큐브 숨김(방식 A)
		super.render(entity, yaw, partialTicks, pose, buffers, light);
    }

    /** 사망: 애니메이션이 스스로 뒤로 누움 — 바닐라 '옆으로 넘어짐' 회전은 끔. */
    @Override
    protected float getFlipDegrees(T entity) { return 0.0F; }

    @Override
    public ResourceLocation getTextureLocation(T entity) { return TEXTURE; }
}
