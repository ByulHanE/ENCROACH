package com.example.encroach.client;

import com.example.encroach.effect.ModEffects;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/**
 * 심박수 (요구 #196) — 정신력과 연동: 정신력이 낮을수록 빨라짐 (100 → +0, 0 → +60 bpm) + 달리기 · 아드레날린 · 부정맥 · 금단 · 식중독 · 큰 부상 · 무통.
 * HUD 심박 모니터 · 의료용 스마트 워치 심전도 · 측정기 [F2] 정신력 줄이 모두 이 값을 씀. 화면에선 부드럽게 따라가고, 박동 위상을 이어 붙여 파형이 끊기지 않음.
 */
public final class Vitals {
    private Vitals() {}
    static float bpmS = 72;
    static double phase;
    static long last;
    public static int poisonStage;                                                    // 의료 화면이 받은 식중독 단계 (HUD 도 씀)

    /** 목표 심박수 */
    public static float target(Player p) {
        float b = 70;
        if (p.isSprinting()) b += 35;
        var ad = p.getEffect(ModEffects.ADRENALINE);
        if (ad != null) b += 45 * (1 + ad.getAmplifier());
        if (p.hasEffect(ModEffects.ARRHYTHMIA)) b += 25;
        if (p.hasEffect(ModEffects.WITHDRAWAL)) b += 15;
        if (poisonStage >= 3) b += 20;
        if (p.getHealth() < p.getMaxHealth() * 0.3F) b += 25;
        if (p.hasEffect(ModEffects.PAINLESS)) b -= 10;
        b += (100 - Mth.clamp(SanityClient.value(), 0, 100)) * 0.6F;                  // 정신력 연동
        return Mth.clamp(b, 40, 210);
    }
    /** 화면용 심박수 (매 프레임 부르면 목표를 부드럽게 따라감 · 박동 위상 진행) */
    public static int bpm(Player p) {
        long now = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(0.25F, (now - last) / 1e9F);
        last = now;
        bpmS += (target(p) - bpmS) * Math.min(1, dt * 1.2F);
        float wob = p.hasEffect(ModEffects.ARRHYTHMIA) ? (float) Math.sin(now / 1e9 * 1.7) * 0.35F : 0;
        phase += dt * bpmS / 60F * (1 + wob);
        return Math.round(bpmS + (float) Math.sin(now / 1e9 * 0.8) * 1.5F);
    }
    /** 지금 박동 위상 (0~1, 0 = 박동 순간) */
    public static double phase() { return phase - Math.floor(phase); }
    /** 지난 시간 back(박 단위)에서의 심전도 높이 (-0.35 ~ 1) */
    public static double wave(double back) {
        double b = phase - back, ph = b - Math.floor(b);
        return ph < 0.08 ? Math.sin(ph / 0.08 * Math.PI) * 0.15 : ph < 0.13 ? -0.2 : ph < 0.17 ? 1.0 - (ph - 0.13) * 20 : ph < 0.2 ? -0.35 : ph < 0.4 ? Math.sin((ph - 0.2) / 0.2 * Math.PI) * 0.22 : 0;
    }
}
