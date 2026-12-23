package com.example.encroach.body;

import com.example.encroach.BodyConfig;
import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * 요구 #206 부위별 피격 — 상태 붙임 · 부위 피해 · 퍼짐 · 회복 · 출혈/골절 굴림 (이벤트 연결은 BodyEvents, 맞은 자리 판정은 BodyHit, 치료는 Medical).
 * 플레이어: 부위 체력이 진짜 체력 — 바닐라 체력 = 최대 체력 × (부위 합 / 부위 최대 합). 머리 · 흉부 0 = 사망.
 * 인간형 몹: 바닐라 체력은 그대로 깎이고, 부위는 따로 (최대 = 바닐라 최대 × 배율): 머리 · 흉부 0 = 즉사, 팔 · 다리 0 = 약해짐.
 */
public final class Body {
    private Body() {}

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EncroachMod.MOD_ID);
    public static final Supplier<AttachmentType<BodyState>> BODY = ATTACHMENTS.register("body", () -> AttachmentType.serializable(BodyState::new).build());
    /** 출혈 피해 (방어구 · 무적 시간 무시) — data/encroach/damage_type/bleeding.json */
    public static final ResourceKey<DamageType> BLEEDING = ResourceKey.create(Registries.DAMAGE_TYPE, EncroachMod.id("bleeding"));
    /** 부위 판정할 몹 태그 (설정 목록과 합침) */
    public static final TagKey<EntityType<?>> TAG = TagKey.create(Registries.ENTITY_TYPE, EncroachMod.id("body_parts"));

    /** 피해 종류 (출혈 · 골절 확률이 다름) */
    public enum Kind { BULLET, MELEE, BLAST, FALL, ENV }

    // ================================================================== 대상
    public static boolean on() { return BodyConfig.ENABLED.get(); }
    private static List<? extends String> lastList; private static Set<String> mobSet = Set.of();
    static Set<String> mobs() {
        List<? extends String> l = BodyConfig.MOB_LIST.get();
        if (l != lastList) { lastList = l; mobSet = new HashSet<>(l); }
        return mobSet;
    }
    /** 이 생물이 부위를 가지는지 */
    public static boolean tracked(LivingEntity e) {
        if (!on()) return false;
        if (e instanceof Player) return true;
        if (!BodyConfig.MOBS.get()) return false;
        return e.getType().is(TAG) || mobs().contains(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString());
    }
    /** 부위 상태 (처음이면 최대 체력 채움) */
    public static BodyState state(LivingEntity e) {
        BodyState s = e.getData(BODY);
        if (!s.init) init(e, s);
        return s;
    }
    static float baseMax(LivingEntity e, BodyPart p) {
        float fixed = com.example.encroach.entity.npc.Vida.partMax(e, p);       // 보스 비다 (12/13): 기획표 부위 체력 그대로
        if (fixed > 0) return fixed;
        if (e instanceof Player) return (float) (double) switch (p) {
            case HEAD -> BodyConfig.HP_HEAD.get(); case THORAX -> BodyConfig.HP_THORAX.get(); case STOMACH -> BodyConfig.HP_STOMACH.get();
            case LEFT_ARM, RIGHT_ARM -> BodyConfig.HP_ARM.get(); default -> BodyConfig.HP_LEG.get();
        };
        double m = switch (p) {
            case HEAD -> BodyConfig.MOB_HEAD.get(); case THORAX -> BodyConfig.MOB_THORAX.get(); case STOMACH -> BodyConfig.MOB_STOMACH.get();
            case LEFT_ARM, RIGHT_ARM -> BodyConfig.MOB_ARM.get(); default -> BodyConfig.MOB_LEG.get();
        };
        return (float) Math.max(1, e.getMaxHealth() * m);
    }
    static void init(LivingEntity e, BodyState s) {
        float ratio = e instanceof Player ? Math.min(1, e.getHealth() / Math.max(1, e.getMaxHealth())) : 1;   // 처음 켰을 때 이미 다친 플레이어는 그 비율로
        for (BodyPart p : BodyPart.ALL) { s.max[p.ordinal()] = baseMax(e, p); s.hp[p.ordinal()] = Math.max(1, s.max[p.ordinal()] * ratio); }
        s.init = true; s.dirty = true;
    }
    /** 설정을 바꿔 최대 체력이 달라졌으면 비율 그대로 맞춤 */
    static void refreshMax(LivingEntity e, BodyState s) {
        for (BodyPart p : BodyPart.ALL) {
            int i = p.ordinal();
            float m = baseMax(e, p);
            if (Math.abs(m - s.max[i]) > 0.01F) { float r = s.max[i] > 0 ? s.hp[i] / s.max[i] : 1; s.max[i] = m; s.hp[i] = s.hp[i] <= 0 ? 0 : Math.max(0.1F, m * r); s.dirty = true; }
        }
    }

    // ================================================================== 피해
    /**
     * 부위에 피해 (부위 단위). 남은 체력을 넘는 몫과 이미 마비된 부위에 온 피해는 배율을 곱해 다른 부위로 고르게 퍼짐.
     * @return 머리나 흉부가 0 이 됨 (죽음)
     */
    public static boolean damagePart(BodyState s, BodyPart p, float d) {
        if (d <= 0) return false;
        int i = p.ordinal();
        s.dirty = true;
        float left = Math.max(0, s.hp[i]);
        if (left >= d) { s.hp[i] -= d; return false; }
        s.hp[i] = 0;
        if (p.vital()) return true;
        float over = (d - left) * (float) (double) (p == BodyPart.STOMACH ? BodyConfig.SPREAD_STOMACH.get() : BodyConfig.SPREAD_LIMB.get());
        return spread(s, p, over);
    }
    /** except 를 뺀 살아 있는 부위에 고르게 */
    static boolean spread(BodyState s, BodyPart except, float d) {
        if (d <= 0) return false;
        int n = 0;
        for (BodyPart q : BodyPart.ALL) if (q != except && !s.blacked(q)) n++;
        if (n == 0) return true;
        boolean dead = false;
        float each = d / n;
        for (BodyPart q : BodyPart.ALL) if (q != except && !s.blacked(q)) {
            int i = q.ordinal();
            s.hp[i] -= each;
            if (s.hp[i] <= 0) { s.hp[i] = 0; if (q.vital()) dead = true; }
        }
        s.dirty = true;
        return dead;
    }
    /** 위치 없는 피해 (폭발 · 불 · 독 · 굶주림 등): 설정 몫대로 나눔 */
    public static boolean distribute(BodyState s, float d) {
        double[] w = new double[BodyPart.N];
        double tot = 0;
        for (BodyPart p : BodyPart.ALL) {
            w[p.ordinal()] = switch (p) {
                case HEAD -> BodyConfig.W_HEAD.get(); case THORAX -> BodyConfig.W_THORAX.get(); case STOMACH -> BodyConfig.W_STOMACH.get();
                case LEFT_ARM, RIGHT_ARM -> BodyConfig.W_ARM.get(); default -> BodyConfig.W_LEG.get();
            };
            tot += w[p.ordinal()];
        }
        if (tot <= 0) return damagePart(s, BodyPart.THORAX, d);
        boolean dead = false;
        for (BodyPart p : BodyPart.ALL) if (w[p.ordinal()] > 0) dead |= damagePart(s, p, (float) (d * w[p.ordinal()] / tot));
        return dead;
    }

    /** 맞음: 부위 피해 + 출혈 · 골절 · 뇌진탕 굴림. part = null 이면 나눔 (낙하는 두 다리) */
    public static boolean hit(LivingEntity e, BodyState s, BodyPart part, float d, Kind kind) {
        RandomSource r = e.getRandom();
        boolean dead;
        if (kind == Kind.FALL) {
            float a = d * (0.4F + 0.2F * r.nextFloat());
            dead = damagePart(s, BodyPart.LEFT_LEG, a) | damagePart(s, BodyPart.RIGHT_LEG, d - a);
            for (BodyPart leg : new BodyPart[]{BodyPart.LEFT_LEG, BodyPart.RIGHT_LEG}) {
                float pd = leg == BodyPart.LEFT_LEG ? a : d - a;
                if (pd >= BodyConfig.FALL_FR_MIN.get() && r.nextDouble() < BodyConfig.FR_FALL.get()) s.fracture |= leg.bit();
            }
            return dead;
        }
        if (part == null) {
            dead = distribute(s, d);
            if (kind == Kind.BLAST) {                                                           // 폭발: 몇 군데 출혈 · 골절
                for (BodyPart p : BodyPart.ALL) roll(s, p, d / BodyPart.N * 2, kind, r);
            }
            return dead;
        }
        dead = damagePart(s, part, d);
        roll(s, part, d, kind, r);
        if (part == BodyPart.HEAD && d >= 10 && BodyConfig.CONTUSION_TICKS.get() > 0)
            s.contusionUntil = e.level().getGameTime() + BodyConfig.CONTUSION_TICKS.get();
        return dead;
    }
    static void roll(BodyState s, BodyPart p, float d, Kind kind, RandomSource r) {
        if (kind == Kind.ENV || kind == Kind.FALL) return;
        double f = Math.min(1, d / 20.0);
        double lb = switch (kind) { case BULLET -> BodyConfig.LB_BULLET.get(); case MELEE -> BodyConfig.LB_MELEE.get(); default -> BodyConfig.LB_BLAST.get(); };
        double hb = switch (kind) { case BULLET -> BodyConfig.HB_BULLET.get(); case MELEE -> BodyConfig.HB_MELEE.get(); default -> BodyConfig.HB_BLAST.get(); };
        double fr = switch (kind) { case BULLET -> BodyConfig.FR_BULLET.get(); case MELEE -> BodyConfig.FR_MELEE.get(); default -> BodyConfig.FR_BLAST.get(); };
        if (r.nextDouble() < hb * f) s.heavyBleed |= p.bit();
        else if (r.nextDouble() < lb * f) s.lightBleed |= p.bit();
        if (p.limb() && r.nextDouble() < fr * f) s.fracture |= p.bit();
        s.dirty = true;
    }

    // ================================================================== 회복
    /** 한 부위 회복 (마비 부위는 allowBlacked 일 때만) — 쓴 양 */
    public static float heal(BodyState s, BodyPart p, float a, boolean allowBlacked) {
        int i = p.ordinal();
        if (a <= 0 || s.hp[i] <= 0 && !allowBlacked) return 0;
        float room = s.effMax(p) - s.hp[i];
        if (room <= 0) return 0;
        float u = Math.min(room, a);
        s.hp[i] += u; s.dirty = true;
        return u;
    }
    /** 잃은 만큼 비례해 나눠 회복 — 쓴 양 */
    public static float healSpread(BodyState s, float a, boolean allowBlacked) {
        float used = 0;
        for (int pass = 0; pass < 3 && a - used > 0.001F; pass++) {
            float miss = 0;
            for (BodyPart p : BodyPart.ALL) if (allowBlacked || !s.blacked(p)) miss += Math.max(0, s.effMax(p) - s.hp[p.ordinal()]);
            if (miss <= 0) break;
            float pool = a - used;
            for (BodyPart p : BodyPart.ALL) if (allowBlacked || !s.blacked(p)) {
                float m = Math.max(0, s.effMax(p) - s.hp[p.ordinal()]);
                if (m > 0) used += heal(s, p, pool * m / miss, allowBlacked);
            }
        }
        return used;
    }

    // ================================================================== 플레이어 체력 ↔ 부위
    /** 부위로 정해진 바닐라 체력 */
    public static float derived(Player p, BodyState s) {
        return Math.max(0.1F, p.getMaxHealth() * s.sumHp() / Math.max(1, s.sumMax()));
    }
    /** 바닐라 1 체력 = 부위 몇 (플레이어 체력 맞출 때) */
    static float perHealth(Player p, BodyState s) { return s.sumMax() / Math.max(1, p.getMaxHealth()); }
    /** 부위를 바꾼 뒤 바닐라 체력 맞춤 (치료 · 출혈 뒤) */
    public static void syncHealth(Player p, BodyState s) {
        float h = derived(p, s);
        p.setHealth(h);
        s.lastHealth = p.getHealth();
    }

    /** 출혈 피해원 */
    public static DamageSource bleeding(ServerLevel sl) {
        return new DamageSource(sl.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BLEEDING));
    }
    /** 아픈지 (진통 · 무통 효과는 따로 확인) */
    public static boolean pain(BodyState s) {
        if (s.fracture != 0) return true;
        double th = BodyConfig.PAIN_BELOW.get();
        for (BodyPart p : BodyPart.ALL) if (s.ratio(p) < th) return true;
        return false;
    }
    /** 총알 이벤트 등에서 미리 정한 부위 (같은 틱 피해 이벤트가 씀) */
    public static void pend(LivingEntity e, BodyPart p, Kind k) {
        if (!tracked(e)) return;
        BodyState s = state(e);
        s.pendingPart = p == null ? -1 : p.ordinal(); s.pendingKind = k.ordinal(); s.pendingTick = e.level().getGameTime();
    }
}
