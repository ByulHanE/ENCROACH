package com.example.encroach.client.gun;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 카타나 · 칼집 3인칭 그리기. LR 의 3인칭 아이템은 움직이지 않는 모형이라 (display 의 thirdperson 크기 0 으로 숨김)
 * 여기서 {@link KatanaAnim} 이 계산한 틀에 1인칭과 같은 총기팩 geo 모델({@link MeleeBoxes} — 뼈 katana(손잡이) · blade · sheath)을 그림.
 * (2026-12-20: 원본 GLB 메시 → 사용자 리소스 상자 모델. 3인칭 틀 기준은 예전 메시와 같은 geo y 9.5)
 */
public class KatanaLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    static final String HANDLE = "katana", BLADE = "blade", SHEATH = "sheath";
    /** 3인칭 틀의 기준 = geo y 9.5 (손잡이 · 날 경계) */
    private static final float PIVOT_Y = -9.5F;

    public KatanaLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    static void clear() {
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (p.isInvisible() || !KatanaAnim.ID.equals(MeleeAnim.weaponId(p.getMainHandItem()))) return;
        if (!MeleeBoxes.has(KatanaAnim.ID)) return;
        KatanaAnim.Frame f = KatanaAnim.frame(p, ageInTicks);
        if (f == null) {                     // 잠식 관절이 꺼져 이번 그리기에 관절 틀이 없음 → 바닐라 몸 · 팔 기준
            fallback(ps, buf, light, p, ageInTicks);
            return;
        }
        part(ps, buf, light, f, false, SHEATH);
        part(ps, buf, light, f, true, HANDLE);
        if (f.blade) part(ps, buf, light, f, true, BLADE);
    }

    // ───── 관절이 꺼졌을 때 (2026-12-20 사용자: "보임") ─────
    /** 바닐라 오른팔 틀 안의 손 자리 (px) · 칼 방향: 칼끝은 앞 · 조금 위, 칼날은 아래 */
    private static final Vector3f HAND = new Vector3f(-1.0F, 10.0F, 0.0F);
    private static final Quaternionf IN_HAND = new Quaternionf().setFromNormalized(new Matrix3f(
            new Vector3f(1.0F, 0.0F, 0.0F), new Vector3f(0.0F, -0.34F, -0.94F).normalize(), new Vector3f(0.0F, 0.94F, -0.34F).normalize()));
    private static final float GRIP = -4.0F;   // 칼 기준 손잡이 쥐는 자리 (px, 1인칭과 같음)

    /** 칼집은 몸통(대기 자세의 허리 자리 그대로), 칼은 뽑았으면 오른손 · 아니면 칼집 안 */
    private void fallback(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p, float age) {
        KatanaAnim.Frame h = KatanaAnim.holdFrame();
        if (h == null) return;
        PlayerModel<AbstractClientPlayer> m = getParentModel();
        float s = h.scale / 16.0F;
        ps.pushPose();
        m.body.translateAndRotate(ps);
        ps.translate(h.sPos.x / 16.0F, h.sPos.y / 16.0F, h.sPos.z / 16.0F);
        ps.mulPose(h.sRot);
        ps.scale(s, s, s);
        MeleeBoxes.draw(ps, buf, light, KatanaAnim.ID, SHEATH, PIVOT_Y);
        boolean drawn = KatanaAnim.blocksRight(p, age);
        if (!drawn) MeleeBoxes.draw(ps, buf, light, KatanaAnim.ID, HANDLE, PIVOT_Y);   // 칼집에 꽂힌 칼: 손잡이만 (칼 틀 = 칼집 틀)
        ps.popPose();
        if (!drawn) return;
        ps.pushPose();
        m.rightArm.translateAndRotate(ps);
        ps.translate(HAND.x / 16.0F, HAND.y / 16.0F, HAND.z / 16.0F);
        ps.mulPose(IN_HAND);
        ps.scale(s, s, s);
        ps.translate(0.0F, -GRIP, 0.0F);
        MeleeBoxes.draw(ps, buf, light, KatanaAnim.ID, HANDLE, PIVOT_Y);
        MeleeBoxes.draw(ps, buf, light, KatanaAnim.ID, BLADE, PIVOT_Y);
        ps.popPose();
    }

    private static void part(PoseStack ps, MultiBufferSource buf, int light, KatanaAnim.Frame f, boolean sword, String bone) {
        ps.pushPose();
        if (sword) {
            ps.translate(f.kPos.x / 16F, f.kPos.y / 16F, f.kPos.z / 16F);
            ps.mulPose(f.kRot);
        } else {
            ps.translate(f.sPos.x / 16F, f.sPos.y / 16F, f.sPos.z / 16F);
            ps.mulPose(f.sRot);
        }
        float s = f.scale / 16F;
        ps.scale(s, s, s);
        MeleeBoxes.draw(ps, buf, light, KatanaAnim.ID, bone, PIVOT_Y);
        ps.popPose();
    }
}
