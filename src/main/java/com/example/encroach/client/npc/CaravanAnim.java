package com.example.encroach.client.npc;

import com.example.encroach.entity.npc.PmcAction;
import com.example.encroach.entity.npc.PmcEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

/**
 * 캐러밴 상인 배낭 연출 — tools/mobdocs/caravan_merchant/caravan_anim.py 가 만듦(미리보기와 같은 계산). 직접 고치지 말 것.
 * 짐 풀기: 16~28틱에 배낭을 등에서 가슴 앞으로 돌리고(θ 0→180) 28~42틱에 땅까지 내림, 42틱(mark)에 땅에 놓음.
 * 짐 싸기: 14틱(mark)에 땅의 배낭을 들고 14~22틱에 들어 올리며, 24~36틱에 등으로 넘김.
 * 앞으로 돌린 동안은 허리+가슴 숙임만큼 되돌려 배낭을 똑바로 세움 — 땅에 놓인 자리(ground)와 손에 든 자리가 mark 틱에 딱 맞음.
 */
public final class CaravanAnim {
    public static final float FRONT_DY = 2F, DROP = 4.222F, GROUND_FWD = 1.452F, PIVOT_Y = 6F;

    static float sm(float x) { x = Math.max(0F, Math.min(1F, x)); return x * x * (3 - 2 * x); }

    /** 배낭이 몸(가슴)에 붙어 있으면 {θ도, dy px, 앞쪽 비율}, 땅에 있으면 null */
    public static float[] onBody(PmcEntity e, float pt) {
        PmcAction a = e.action();
        if (a == PmcAction.CARAVAN_UNPACK) {
            float t = e.actionTime(pt);
            if (t >= 42) return null;
            float u = sm((t - 16) / 12F), low = sm((t - 28) / 14F);
            return new float[]{180F * u, FRONT_DY * u + DROP * low, u};
        }
        if (a == PmcAction.CARAVAN_PACK) {
            float t = e.actionTime(pt);
            if (t < 14) return null;
            float u = sm((t - 24) / 12F), low = 1F - sm((t - 14) / 8F);
            return new float[]{180F * (1 - u), FRONT_DY * (1 - u) + DROP * low, 1 - u};
        }
        return e.packedDown() ? null : ZERO;
    }
    private static final float[] ZERO = {0, 0, 0};

    /** 가슴 지역(px) → 돌린 배낭: about(P, RX(-lean)) · T(0,dy,0) · about(P, RY(θ)) */
    public static void apply(PoseStack pose, float theta, float dy, float lean) {
        if (theta == 0 && dy == 0 && lean == 0) return;
        float py = PIVOT_Y / 16F;
        pose.translate(0, py, 0); pose.mulPose(Axis.XP.rotationDegrees(-lean)); pose.translate(0, -py, 0);
        pose.translate(0, dy / 16F, 0);
        pose.translate(0, py, 0); pose.mulPose(Axis.YP.rotationDegrees(theta)); pose.translate(0, -py, 0);
    }

    /** 땅에 놓인 배낭: 사람 모델 공간(발바닥 y 24px)에서 */
    public static void ground(PoseStack pose) {
        pose.translate(0, (24F - 12.5F - FRONT_DY) / 16F, -GROUND_FWD / 16F);
        apply(pose, 180F, FRONT_DY, 0F);
    }

    private CaravanAnim() {}
}
