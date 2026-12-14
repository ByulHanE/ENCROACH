package com.example.encroach.entity.npc;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 갱단 방탄복이 막는 피해 (12/12) — 표는 GangArmor (gang_armor.py 가 만듦).
 *  총알 · 화살 · 던진 것: 맞은 높이가 몸통(키의 42~80%)일 때만. 근접: 10번 중 6번은 몸통에 맞은 것으로 봄.
 *  앞판만 있으면 뒤(등 쪽 110도 밖)에서 맞은 건 그대로. 폭발 · 불 · 낙하 · 방어 무시 피해는 못 막음.
 *  막으면 재질 소리 (철판 쨍 · 고무 · 가죽 · 나무 · 종이 퍽) + 철판은 불꽃 튐.
 */
public final class GangArmorHit {
    private GangArmorHit() {}

    public static float reduce(PmcEntity m, DamageSource src, float amount) {
        int a = GangArmor.of(m.role);
        if (a < 0 || amount <= 0) return amount;
        if (src.is(DamageTypeTags.IS_EXPLOSION) || src.is(DamageTypeTags.IS_FIRE) || src.is(DamageTypeTags.IS_FALL) || src.is(DamageTypeTags.BYPASSES_ARMOR)) return amount;
        Entity direct = src.getDirectEntity(), owner = src.getEntity();
        Vec3 from = src.getSourcePosition();
        if (from == null || direct == null) return amount;
        Vec3 hit;
        if (direct != owner) {                                                   // 날아온 것: 맞은 높이로 몸통인지 봄
            double rel = (direct.getY() - m.getY()) / Math.max(0.1, m.getBbHeight());
            if (rel < 0.42 || rel > 0.80) return amount;
            hit = direct.position();
        } else {
            if (m.getRandom().nextFloat() < 0.4F) return amount;                // 근접: 팔 · 다리 · 머리에 맞음
            hit = m.position().add(0, m.getBbHeight() * 0.6, 0);
        }
        Vec3 look = Vec3.directionFromRotation(0, m.yBodyRot);
        Vec3 to = from.subtract(m.position()).multiply(1, 0, 1);
        boolean front = to.lengthSqr() < 1e-4 || look.dot(to.normalize()) > -0.34;
        if (!front && !GangArmor.BACK[a]) return amount;
        if (m.level() instanceof ServerLevel sl) {
            String mat = GangArmor.MATERIAL[a];
            SoundEvent s = switch (mat) {
                case "steel" -> SoundEvents.ANVIL_LAND;
                case "rubber" -> SoundEvents.SLIME_BLOCK_HIT;
                case "wood" -> SoundEvents.WOOD_HIT;
                case "paper" -> SoundEvents.BOOK_PAGE_TURN;
                default -> SoundEvents.ARMOR_EQUIP_LEATHER.value();
            };
            sl.playSound(null, hit.x, hit.y, hit.z, s, SoundSource.HOSTILE, mat.equals("steel") ? 0.35F : 0.8F, mat.equals("steel") ? 1.8F + m.getRandom().nextFloat() * 0.2F : 0.8F);
            if (mat.equals("steel")) sl.sendParticles(ParticleTypes.CRIT, hit.x, hit.y, hit.z, 5, 0.1, 0.1, 0.1, 0.25);
        }
        float prot = GangArmor.PROTECT[a];
        if (owner instanceof PmcEntity sh && sh.vigil() && direct != owner) prot *= 0.5F;   // 비질리아 강한 탄: 방탄을 절반만 인정 (12/12)
        return amount * (1.0F - prot);
    }
}
