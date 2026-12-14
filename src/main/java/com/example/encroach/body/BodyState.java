package com.example.encroach.body;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * 한 생물의 부위 상태 (NeoForge 데이터 붙임 — Body.BODY). 플레이어는 죽으면 새로 시작(복사 안 함).
 * 비트 묶음: 부위 번호(BodyPart.ordinal) 비트 하나씩.
 */
public final class BodyState implements INBTSerializable<CompoundTag> {
    public final float[] hp = new float[BodyPart.N], max = new float[BodyPart.N];
    /** 수술로 줄어든 최대 체력 (부위 단위, 천천히 회복) */
    public final float[] maxLoss = new float[BodyPart.N];
    public int lightBleed, heavyBleed, fracture;
    /** 물린 상처 (12/11): 있는 부위 · 붕대 감은 부위 비트, 부위마다 지난 시간(틱, 붕대 감으면 빨리 감) — Bite */
    public int biteMask, bandaged;
    public final int[] biteAge = new int[BodyPart.N];
    /** 마지막으로 남들에게 보낸 상처 모양 (바뀌면 다시 보냄) */
    public transient int bitePackSent = -1;
    /** 처음 값 채웠는지 (플레이어 · 몹 최대 체력이 정해진 뒤) */
    public boolean init;
    /** 상세 창에서 고른 치료 부위 (-1 = 자동) */
    public int selected = -1;
    /** 골절된 다리로 달리기 (요구 #234): 이번 달리기 중인지 · 앓는 소리 타이머 */
    public transient boolean legRunTold;
    public transient int groanT;
    /** 뇌진탕 끝나는 게임 틱 */
    public long contusionUntil;
    /** 바뀜 → 플레이어에게 보냄 */
    public transient boolean dirty = true;
    /** 마지막으로 맞춘 바닐라 체력 (밖에서 바뀐 체력 감지용) */
    public transient float lastHealth = -1;
    /** 피격 직전에 정한 부위 (총알 이벤트 → 피해 이벤트로 넘김) */
    public transient int pendingPart = -1, pendingKind = -1; public transient long pendingTick;

    public boolean blacked(BodyPart p) { return hp[p.ordinal()] <= 0; }
    public boolean has(int mask, BodyPart p) { return (mask & p.bit()) != 0; }
    public float effMax(BodyPart p) { return Math.max(1, max[p.ordinal()] - maxLoss[p.ordinal()]); }
    public float sumHp() { float s = 0; for (float v : hp) s += Math.max(0, v); return s; }
    public float sumMax() { float s = 0; for (float v : max) s += v; return s; }
    public float ratio(BodyPart p) { return Math.max(0, hp[p.ordinal()]) / Math.max(1, max[p.ordinal()]); }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider prov) {
        CompoundTag t = new CompoundTag();
        for (BodyPart p : BodyPart.ALL) {
            int i = p.ordinal();
            t.putFloat("hp" + i, hp[i]); t.putFloat("max" + i, max[i]); t.putFloat("loss" + i, maxLoss[i]);
        }
        t.putInt("lb", lightBleed); t.putInt("hb", heavyBleed); t.putInt("fr", fracture); t.putBoolean("init", init);
        t.putInt("sel", selected); t.putLong("contusion", contusionUntil);
        t.putInt("bite", biteMask); t.putInt("band", bandaged); t.putIntArray("biteAge", biteAge.clone());
        return t;
    }
    @Override
    public void deserializeNBT(HolderLookup.Provider prov, CompoundTag t) {
        for (BodyPart p : BodyPart.ALL) {
            int i = p.ordinal();
            hp[i] = t.getFloat("hp" + i); max[i] = t.getFloat("max" + i); maxLoss[i] = t.getFloat("loss" + i);
        }
        lightBleed = t.getInt("lb"); heavyBleed = t.getInt("hb"); fracture = t.getInt("fr"); init = t.getBoolean("init");
        selected = t.contains("sel") ? t.getInt("sel") : -1; contusionUntil = t.getLong("contusion");
        biteMask = t.getInt("bite"); bandaged = t.getInt("band");
        int[] ba = t.getIntArray("biteAge"); for (int i = 0; i < BodyPart.N; i++) biteAge[i] = i < ba.length ? ba[i] : 0;
        bitePackSent = -1;
        dirty = true;
    }
    /** 통신용 (플레이어 화면) */
    public CompoundTag sync() {
        CompoundTag t = serializeNBT(null);
        return t;
    }
}
