package com.example.encroach.client;

import com.example.encroach.cosmetic.CosmeticItem;
import com.example.encroach.cosmetic.Cosmetics;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.LightTexture;
import java.util.List;

/**
 * 치장 층 (12/7) — 플레이어 몸 위에 치장을 그림.
 *  의상: 살 메시(SkinnedBody)를 쓰는 중이면 같은 뼈대로 부풀려 다시 그림(관절에서 같이 휘어짐), 아니면 부풀린 플레이어 상자 모델에 자세를 복사해서.
 *  모자 · 안경 · 목도리 등: 부위(머리 · 가슴 · 허리 · 팔 · 다리)에 붙은 상자 모델 (CosmeticClient.model).
 */
public class CosmeticLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    /** 의상 부풀림: 몸 층 · 겉옷 층 (px) — 플레이어 스킨 겉옷 층(0.25)보다 바깥 */
    private static final float BASE = 0.32F, OUTER = 0.62F;
    private PlayerModel<AbstractClientPlayer> wide, slim;

    public CosmeticLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p, float limb, float limbAmt, float pt, float age, float yaw, float pitch) {
        if (p.isInvisible()) return;
        ItemStack[] w = Cosmetics.worn(p);
        boolean any = false;
        for (ItemStack s : w) if (!s.isEmpty()) { any = true; break; }
        PlayerModel<AbstractClientPlayer> m = getParentModel();
        for (int i = 3; i >= 0; i--) {                                                    // 벗는 중: 줄어들며 사라짐
            CosmeticClient.Baked g = CosmeticAnim.ghost(p, i);
            float gs = CosmeticAnim.ghostScale(p, i, pt);
            if (g != null && g.texture() != null && gs > 0.02F) { CosmeticAnim.pose(p, "ghost", g, m, pt); parts(ps, buf, light, m, g, p, pt, gs); }
        }
        if (!any) return;
        // 의상 먼저 (몸에 붙는 층), 그 위에 소품
        for (int i = 3; i >= 0; i--) {
            if (!(w[i].getItem() instanceof CosmeticItem ci)) continue;
            if (i < 3 && CosmeticClient.covered(p, Cosmetics.Slot.values()[i])) continue;      // 3D 의상이 덮는 칸
            CosmeticClient.Baked b = CosmeticClient.model(ci.id);
            if (b == null) continue;
            if (b.outfit() != null) outfit(ps, buf, light, p, m, b);
            if (b.texture() != null) { CosmeticAnim.pose(p, ci.id, b, m, pt); parts(ps, buf, light, m, b, p, pt, b.outfit() != null ? 1F : CosmeticAnim.popScale(p, i, pt)); }
        }
    }

    private void outfit(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p, PlayerModel<AbstractClientPlayer> m, CosmeticClient.Baked b) {
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(b.outfit()));
        if (SkinnedBody.drawOutfit(m, ps, vc, light, OverlayTexture.NO_OVERLAY, -1, BASE, OUTER)) return;
        boolean isSlim = p.getSkin().model() == PlayerSkin.Model.SLIM;
        PlayerModel<AbstractClientPlayer> om = isSlim ? (slim != null ? slim : (slim = make(true))) : (wide != null ? wide : (wide = make(false)));
        copy(m.head, om.head); copy(m.hat, om.hat); copy(m.body, om.body); copy(m.jacket, om.jacket);
        copy(m.rightArm, om.rightArm); copy(m.leftArm, om.leftArm); copy(m.rightSleeve, om.rightSleeve); copy(m.leftSleeve, om.leftSleeve);
        copy(m.rightLeg, om.rightLeg); copy(m.leftLeg, om.leftLeg); copy(m.rightPants, om.rightPants); copy(m.leftPants, om.leftPants);
        om.setAllVisible(true);
        om.head.visible = false; om.hat.visible = false;                               // 의상은 머리를 덮지 않음 (머리는 모자 칸)
        om.crouching = m.crouching; om.young = false;
        om.renderToBuffer(ps, vc, light, OverlayTexture.NO_OVERLAY, -1);
    }
    private static PlayerModel<AbstractClientPlayer> make(boolean slim) {
        return new PlayerModel<>(LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(BASE), slim), 64, 64).bakeRoot(), slim);
    }
    /** 자세 복사 (관절 아래 마디까지) */
    private static void copy(ModelPart from, ModelPart to) {
        to.loadPose(from.storePose());
        ModelPart a = PlayerJoints.lower(from), c = PlayerJoints.lower(to);
        if (a != null && c != null) c.loadPose(a.storePose());
    }

    private void parts(PoseStack ps, MultiBufferSource buf, int light, PlayerModel<AbstractClientPlayer> m, CosmeticClient.Baked b, AbstractClientPlayer p, float pt, float scale) {
        VertexConsumer vc = buf.getBuffer(b.translucent() ? RenderType.entityTranslucent(b.texture()) : RenderType.entityCutoutNoCull(b.texture()));
        for (String bone : CosmeticClient.BONES) {
            ModelPart part = b.root().getChild(bone);
            if (part.isEmpty() && part.getAllParts().count() <= 1) continue;
            ps.pushPose();
            attach(ps, m, bone);
            pop(ps, bone, scale);
            part.render(ps, vc, light, OverlayTexture.NO_OVERLAY);
            ps.popPose();
        }
        if (b.glows().isEmpty()) return;
        VertexConsumer gv = buf.getBuffer(RenderType.eyes(b.texture()));                // 발광: 어두워도 밝고 빛이 더해짐
        for (CosmeticClient.Glow gl : b.glows()) {
            float k = CosmeticAnim.glow(p, gl.spec(), pt);
            if (k <= 0.01F) continue;
            boolean vis = true;
            for (ModelPart c : gl.chain()) vis &= c.visible;
            if (!vis) continue;
            ps.pushPose();
            attach(ps, m, gl.bone());
            pop(ps, gl.bone(), scale);
            List<ModelPart> ch = gl.chain();
            for (int i = 0; i < ch.size() - 1; i++) ch.get(i).translateAndRotate(ps);
            int c = (int) (k * 255);
            ch.get(ch.size() - 1).render(ps, gv, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFF000000 | c << 16 | c << 8 | c);
            ps.popPose();
        }
    }
    /** 입을 때 톡 튀어나오는 크기 — 부위 가운데를 중심으로 */
    private static void pop(PoseStack ps, String bone, float s) {
        if (Math.abs(s - 1F) < 0.001F) return;
        float cy = bone.equals("head") ? -4 / 16F : 3 / 16F;
        ps.translate(0, cy, 0); ps.scale(s, s, s); ps.translate(0, -cy, 0);
    }
    /** 부위 자세 따라가기 (팔꿈치 · 무릎 · 허리 아래 마디가 없으면 그 자리로 옮기기만) */
    static void attach(PoseStack ps, PlayerModel<?> m, String bone) {
        switch (bone) {
            case "head" -> m.head.translateAndRotate(ps);
            case "body" -> m.body.translateAndRotate(ps);
            case "waist" -> lower(ps, m.body, 6);
            case "right_arm" -> m.rightArm.translateAndRotate(ps);
            case "right_forearm" -> lower(ps, m.rightArm, 4);
            case "left_arm" -> m.leftArm.translateAndRotate(ps);
            case "left_forearm" -> lower(ps, m.leftArm, 4);
            case "right_leg" -> m.rightLeg.translateAndRotate(ps);
            case "right_shin" -> lower(ps, m.rightLeg, 6);
            case "left_leg" -> m.leftLeg.translateAndRotate(ps);
            case "left_shin" -> lower(ps, m.leftLeg, 6);
            default -> {}
        }
    }
    private static void lower(PoseStack ps, ModelPart up, float dy) {
        up.translateAndRotate(ps);
        ModelPart lo = PlayerJoints.lower(up);
        if (lo != null) lo.translateAndRotate(ps); else ps.translate(0, dy / 16F, 0);
    }
}
