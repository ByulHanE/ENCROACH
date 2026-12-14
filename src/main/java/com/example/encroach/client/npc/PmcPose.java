package com.example.encroach.client.npc;

import com.example.encroach.entity.npc.PmcAction;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.client.HumanRig;
import net.minecraft.util.Mth;

/**
 * ACR 대원 자세 계산 — tools/pmc_preview.py(base_pose) · tools/pmc_anim.py(sample) 와 같은 규칙.
 * 채널 27개(도): 머리 0-2, 상체 3-5, 오른팔 6-8, 왼팔 9-11, 오른다리 12-14, 왼다리 15-17, 루트 18-22(넘어짐, 기울기, 위 px, 앞 px, 돎),
 *   팔꿈치 23-24, 무릎 25-26 (굽힘 각도), 가슴 27-29(굽힘 · 비틀기 · 기울기), 어깨 30-33(오른 위 px · 앞 px, 왼 위 · 앞) — 요구 #242 HumanRig
 */
public final class PmcPose {
    public static float[] base(String state, float ls, float la, float age, float hy, float hp) {
        float[] b = new float[HumanRig.CH];
        float rl = (float) Math.toDegrees(Mth.cos(ls * 0.6662F) * 1.4F * la);
        float bob = Mth.sin(age * 0.067F) * 2.5F;
        b[0] = hp; b[1] = hy;
        b[12] = rl; b[15] = -rl;
        b[25] = la * 50 * Math.max(0, Mth.sin(ls * 0.6662F));          // 무릎: 다리가 앞으로 나올 때 접힘
        b[26] = la * 50 * Math.max(0, -Mth.sin(ls * 0.6662F));
        switch (state) {
            case "aim" -> {                                              // 개머리판 어깨에, 아래팔이 수평
                b[4] = hy * 0.3F; b[1] = hy * 0.7F;
                b[6] = -62 + hp; b[7] = -14 + hy * 0.7F; b[23] = 32;
                b[9] = -78 + hp; b[10] = 38 + hy * 0.7F; b[24] = 18;
            }
            case "lowready" -> {                                         // 총구를 45° 아래로
                b[4] = hy * 0.35F; b[1] = hy * 0.65F;
                b[6] = -22 + rl * 0.1F; b[7] = -14; b[8] = 6 + bob; b[23] = 28;
                b[9] = -34 - rl * 0.1F; b[10] = 34; b[11] = -bob; b[24] = 34;
            }
            case "flame" -> {
                b[4] = hy * 0.3F; b[1] = hy * 0.7F;
                b[6] = -55 + hp; b[7] = -10 + hy * 0.7F; b[23] = 25;
                b[9] = -58 + hp; b[10] = 34 + hy * 0.7F; b[24] = 30;
            }
            case "pistol" -> {                                           // 권총 두 손 조준
                b[4] = hy * 0.3F; b[1] = hy * 0.7F;
                b[6] = -88 + hp; b[7] = -8 + hy * 0.7F; b[23] = 4;
                b[9] = -84 + hp; b[10] = 28 + hy * 0.7F; b[24] = 14;
            }
            case "pistol_low" -> {                                       // 권총을 아래로 (경계)
                b[4] = hy * 0.3F; b[1] = hy * 0.7F;
                b[6] = -30 + rl * 0.1F; b[7] = -10; b[8] = 6 + bob; b[23] = 10;
                b[9] = -28 - rl * 0.1F; b[10] = 28; b[11] = -bob; b[24] = 30;
            }
            case "panic" -> {                                            // 겁에 질려 달림: 팔을 휘저으며 뒤를 돌아봄
                b[3] = 16; b[0] = -6; b[1] = 40 * Mth.sin(age * 0.11F);
                b[6] = -rl * 1.3F - 20; b[8] = 18 + bob * 3; b[23] = 70;
                b[9] = rl * 1.3F - 20; b[11] = -18 - bob * 3; b[24] = 70;
            }
            // ---- 갱단 자세 (12/11, tools/mobdocs/gangs/gang_anim.py stance 와 같은 식) ----
            case "spray" -> {                                            // 난사: 허리 높이로 총을 들고 천천히 흔들림 (12/12: 예전엔 초당 8번 떨려 손이 덜덜 — 느린 흔들림으로)
                float k = Mth.sin(age * 0.21F) * 2.5F + Mth.sin(age * 0.53F) * 1.2F;
                b[4] = hy * 0.3F; b[1] = hy * 0.7F; b[3] = 6;
                b[6] = -34 + k + hp * 0.7F; b[7] = -16 + hy * 0.6F + k * 0.6F; b[23] = 64;     // 총구가 위 · 아래 표적을 따라감
                b[9] = -46 + k * 0.8F + hp * 0.7F; b[10] = 30 + hy * 0.6F; b[24] = 58;
                b[27] = 4 + k * 0.4F; b[29] = Mth.sin(age * 0.17F) * 2;
            }
            case "melee" -> {                                            // 근접 대기: 무기를 어깨 위로, 왼팔 앞으로 막음
                b[4] = hy * 0.3F; b[1] = hy * 0.7F;
                b[6] = -58 + bob; b[7] = -14; b[8] = 12; b[23] = 104;
                b[9] = -36 - rl * 0.1F; b[10] = 18; b[24] = 44; b[3] = 8;
            }
            case "charge" -> {                                           // 달려들기: 무기를 머리 위로 치켜들고 숙여 뜀
                b[3] = 18; b[0] = -8;
                b[6] = -150 + bob * 2; b[7] = -10; b[8] = 10; b[23] = 46;
                b[9] = rl * 1.2F - 10; b[11] = -12; b[24] = 60;
            }
            case "prone" -> {                                            // 비질리아 매복 (12/12): 땅에 엎드려 고개만 듦 · 두 손에 칼 · 숨 쉬듯 · 움직이면 낮게 기어감
                float cr = rl * 0.25F;
                b[18] = 86; b[20] = 4.4F; b[1] = hy * 0.6F; b[0] = -62 + hp * 0.3F;
                b[12] = cr; b[15] = -cr; b[14] = 7; b[17] = -7; b[25] = Math.max(0, cr) * 1.2F; b[26] = Math.max(0, -cr) * 1.2F;
                b[6] = -158 + cr * 0.8F; b[7] = -12; b[23] = 70; b[9] = -160 - cr * 0.8F; b[10] = 14; b[24] = 78;
                b[27] = -6 + Mth.sin(age * 0.08F) * 1.5F;
            }
            case "slink" -> {                                            // 비질리아 우회 질주 (12/12): 낮게 숙여 소리 없이 빠르게 · 칼은 오른손에 거꾸로 쥐어 허리 뒤
                float st = rl * 1.15F;
                b[12] = st - 14; b[15] = -st - 14; b[25] += 26; b[26] += 26; b[20] = -1.1F;
                b[3] = 22; b[27] = 6; b[0] = -20 + hp * 0.4F; b[1] = hy * 0.8F;
                b[6] = 14 - st * 0.2F; b[8] = 10; b[23] = 50;
                b[9] = st * 0.7F - 20; b[11] = -6; b[24] = 70;
            }
            // ---- 단독 보스 비다 (12/13, tools/mobdocs/gangs/gang_anim.py stance 와 같은 식): RPK-16 을 든 자세 4가지 ----
            case "vida_low" -> {                                         // 대기 · 걷기: 총을 허리 아래 45° (어깨 풀기 동작이 위에 얹힘)
                float st = rl; b[12] = st; b[15] = -st;
                b[4] = hy * 0.35F; b[1] = hy * 0.65F;
                b[6] = -30 + rl * 0.08F; b[7] = -14; b[8] = 6 + bob; b[23] = 40;
                b[9] = -40 - rl * 0.08F; b[10] = 32; b[11] = -bob; b[24] = 40;
            }
            case "vida_rush", "vida_rushfire" -> {                       // 달려듦: 상체를 숙이고 총을 허리에 붙여 성큼 뜀 · 사격 = 느린 흔들림 + 총구 들림
                float st = rl * 1.05F; b[12] = st - 4; b[15] = -st - 4;
                float sw = Mth.sin(ls * 0.6662F);
                b[25] = la * 70 * Math.max(0, sw) + 8; b[26] = la * 70 * Math.max(0, -sw) + 8;
                b[20] = -Math.abs(sw) * la * 0.8F;
                b[3] = 14; b[27] = 6; b[0] = -16 + hp * 0.5F; b[1] = hy * 0.7F; b[4] = hy * 0.3F;
                boolean fire = state.equals("vida_rushfire");
                float k = fire ? Mth.sin(age * 0.21F) * 2.5F + Mth.sin(age * 0.53F) * 1.2F : 0, up = fire ? 4 : 0;
                b[6] = -40 - up + k + rl * 0.06F + hp * 0.6F; b[7] = -14 + hy * 0.5F + k * 0.6F; b[23] = 66;
                b[9] = -50 - up + k * 0.8F - rl * 0.06F + hp * 0.6F; b[10] = 30 + hy * 0.5F; b[24] = 58;
                b[29] = sw * 3 * la;
            }
            case "vida_kneel" -> {                                       // 앉아 쏴 (주 사격 · 12/13 사용자): 오른 무릎을 꿇고 왼다리를 세워 버팀 · 견착 정조준
                float k = Mth.sin(age * 0.21F) * 0.8F + Mth.sin(age * 0.53F) * 0.4F;
                b[12] = -4; b[25] = 92; b[15] = -78; b[26] = 92; b[14] = 4; b[17] = -6;
                b[20] = -5.4F; b[3] = 6; b[27] = 3 + k * 0.3F; b[4] = hy * 0.3F; b[1] = hy * 0.7F;
                b[6] = -62 + hp + k; b[7] = -14 + hy * 0.7F; b[23] = 32;
                b[9] = -78 + hp + k; b[10] = 38 + hy * 0.7F; b[24] = 18;
            }
            case "vida_slide" -> {                                       // 데스슬라이딩 중 팔 · 고개: 견착 + 표적 따라감 (다리 · 몸 높이는 GANG_VIDA_SLIDE 키)
                b[4] = hy * 0.3F; b[1] = hy * 0.7F;
                b[6] = -62 + hp; b[7] = -14 + hy * 0.7F; b[23] = 32;
                b[9] = -78 + hp; b[10] = 38 + hy * 0.7F; b[24] = 18;
            }
            case "vida_aim" -> {                                         // 서서 견착: 다리를 벌려 버티고 상체를 앞으로 기대 반동을 받음
                float k = Mth.sin(age * 0.21F) * 1.2F + Mth.sin(age * 0.53F) * 0.6F;
                b[14] = 6; b[17] = -6; b[25] += 10; b[26] += 10; b[20] = -0.4F;
                b[3] = 8; b[27] = 4 + k * 0.3F; b[4] = hy * 0.3F; b[1] = hy * 0.7F;
                b[6] = -62 + hp + k; b[7] = -14 + hy * 0.7F; b[23] = 32;
                b[9] = -78 + hp + k; b[10] = 38 + hy * 0.7F; b[24] = 18;
            }
            case "flee" -> {                                             // 흩어짐: 뒤돌아 전력 질주, 어깨너머로 돌아봄
                b[3] = 20; b[0] = -4; b[1] = 34 * Mth.sin(age * 0.09F);
                b[6] = -rl * 1.5F; b[8] = 8; b[23] = 84;
                b[9] = rl * 1.5F; b[11] = -8; b[24] = 84;
            }
            default -> { b[6] = -rl * 0.7F; b[8] = 3 + bob; b[9] = rl * 0.7F; b[11] = -3 - bob; b[23] = 12; b[24] = 12; }
        }
        return b;
    }

    public static float[] channels(PmcEntity e, float pt, float ls, float la, float age, float hy, float hp) {
        String state = e.stance();
        float[] b = base(state, ls, la, age, hy, hp);
        PmcAction a = e.action();
        if (a == PmcAction.NONE) return b;
        return sample(a.ordinal(), e.actionTime(pt), b);
    }

    static float smooth(float x) { return x * x * (3 - 2 * x); }

    /** 키프레임 보간 (1e9 = 기본 자세 값) + 시작·끝 4틱 섞기 */
    public static float[] sample(int act, float t, float[] base) {
        float[][] rows = PmcAnimTable.KEYS[act];
        int L = PmcAnimTable.LEN[act]; boolean loop = PmcAnimTable.LOOP[act];
        if (rows.length == 0) return base;
        float raw = Math.max(0, t);                                     // 시작 뒤 흐른 시간: 반복 주기마다 다시 섞지 않도록 섞기는 이걸로
        float tt = t;
        if (loop) tt = tt % L;
        tt = Math.max(0, Math.min(L, tt));
        int i = 0;
        while (i + 1 < rows.length && rows[i + 1][0] <= tt) i++;
        float[] a = rows[i], b = rows[Math.min(i + 1, rows.length - 1)];
        float f = b[0] == a[0] ? 0 : smooth((tt - a[0]) / (b[0] - a[0]));
        float w = 1;
        if (raw < 4 && !PmcAnimTable.SNAP[act]) w = smooth(raw / 4);
        if (!loop && L - tt < 4) w = Math.min(w, smooth(Math.max(0, L - tt) / 4));
        float[] out = new float[HumanRig.CH];
        for (int k = 0; k < HumanRig.CH; k++) {
            float bv = base[k];
            if (k + 1 >= a.length || k + 1 >= b.length) { out[k] = bv; continue; }   // 예전 27채널 표: 가슴 · 어깨는 기본 자세 그대로
            float va = a[k + 1] >= 1e8F ? bv : a[k + 1];
            float vb = b[k + 1] >= 1e8F ? bv : b[k + 1];
            float v = va + (vb - va) * f;
            out[k] = bv + (v - bv) * w;
        }
        return out;
    }

    private PmcPose() {}
}
