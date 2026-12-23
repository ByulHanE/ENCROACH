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
 * {@link JointMelee} 무기를 3인칭으로 그림 — LR 의 3인칭 모형은 움직이지 않아 display 에서 숨기고(크기 0), 관절 틀(오른손 기준)에
 * 1인칭과 같은 총기팩 geo 모델({@link MeleeBoxes}, 뼈 weapon)을 그림 (2026-12-20 리소스 방식). 잠식 관절이 꺼져 관절 틀이 없으면 바닐라 오른팔에 쥔 모양으로 (카타나와 같은 규칙).
 */
public class JointMeleeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public JointMeleeLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    static void clear() {
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (p.isInvisible()) return;
        String id = MeleeAnim.weaponId(p.getMainHandItem());
        if (id == null || !JointMelee.has(id) || !MeleeBoxes.has(id)) return;
        JointMelee.Motion m = JointMelee.motion(id);
        JointMelee.Frame f = JointMelee.frame(p, id, ageInTicks);
        ps.pushPose();
        if (f != null) {
            ps.translate(f.pos.x / 16F, f.pos.y / 16F, f.pos.z / 16F);
            ps.mulPose(f.rot);
            float s = f.scale / 16F;
            ps.scale(s, s, s);
        } else {                              // 잠식 관절이 꺼짐 → 바닐라 오른팔에 쥔 모양
            getParentModel().rightArm.translateAndRotate(ps);
            ps.translate(HAND.x / 16F, HAND.y / 16F, HAND.z / 16F);
            ps.mulPose(IN_HAND);
            float s = m.scale / 16F;
            ps.scale(s, s, s);
            ps.translate(0F, -m.grip, 0F);
        }
        MeleeBoxes.draw(ps, buf, light, id, "weapon", 0F);
        ps.popPose();
    }

    /** 바닐라 오른팔 틀 안의 손 자리 (px) · 무기 방향: 자루는 앞 · 조금 위, 날은 아래 앞 */
    private static final Vector3f HAND = new Vector3f(-1.0F, 10.0F, 0.0F);
    private static final Quaternionf IN_HAND;
    static {
        Vector3f y = new Vector3f(0.0F, -0.34F, -0.94F).normalize();
        Vector3f z = new Vector3f(0.0F, -0.94F, 0.34F).normalize();   // 무기 +z = 날 반대 (날 = 앞 아래)
        Vector3f x = new Vector3f(y).cross(z);
        IN_HAND = new Quaternionf().setFromNormalized(new Matrix3f(x, y, z));
    }
}
