package com.example.encroach.compat;

import com.tacz.guns.api.client.other.IThirdPersonAnimation;
import com.tacz.guns.api.client.other.ThirdPersonManager;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

/**
 * 재블린 3인칭 자세 — 잠식 3인칭 총기 동작을 끈 경우(player-joints gunAnim.enabled = false)에만 쓰임.
 * 켜져 있으면 잠식 동작의 'javelin' 자세(tools/gunanim/gunpose.py, 요구 #277)가 두 손을 CLU 양옆 손잡이에 붙임.
 * thirdperson_hand 점 = CLU 오른쪽 손잡이 (회전 없음) → 오른팔을 TaCZ 기본보다 조금 들어 CLU 를 얼굴 앞 쪽으로.
 * 표시 파일 javelin_display.json 의 third_person_animation = "encroach_javelin".
 */
public final class JavelinThirdPerson implements IThirdPersonAnimation {
    public static final String NAME = "encroach_javelin";
    public static void register() { ThirdPersonManager.register(NAME, new JavelinThirdPerson()); }

    private static void pose(ModelPart right, ModelPart left, ModelPart head) {
        right.xRot = -1.6F + head.xRot; right.yRot = -0.3F + head.yRot;     // 오른손: 방아쇠 손잡이 (얼굴 오른쪽 아래)
        left.xRot = -1.6F + head.xRot; left.yRot = 0.55F + head.yRot;       // 왼손: 왼쪽 손잡이 (안쪽으로 모음)
    }
    @Override public void animateGunHold(LivingEntity e, ModelPart right, ModelPart left, ModelPart body, ModelPart head) { pose(right, left, head); }
    @Override public void animateGunAim(LivingEntity e, ModelPart right, ModelPart left, ModelPart body, ModelPart head, float aim) { pose(right, left, head); }
}
