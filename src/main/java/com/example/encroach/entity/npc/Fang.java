package com.example.encroach.entity.npc;

import com.example.encroach.core.EncroachEvents;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.ThrownSpearEntity;
import com.example.encroach.fang.FangConfig;
import com.example.encroach.fang.FangData;
import com.example.encroach.fang.FangDialogue;
import com.example.encroach.fang.FangMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 갱단 4 '굶주린 송곳니' 사냥꾼 (12/12 AI 단계). 사냥터 · 덫 · 대화는 fang 패키지, 여기는 몸 쓰는 쪽 (Gang.Brain 이 부름).
 *  숨음(WAIT): 자리에서 웅크려 기다림(LURK).
 *  몰이(HUNT): 우두머리 = 뿔나팔 → 사냥감 뒤 10~12칸에서 창을 겨눔 · 덫 반대로 달아나면 창을 한 번 던짐.
 *             몰이꾼 = 사냥감 둘레, 덫 반대편 반원 10칸에서 깡통을 두드리며(DRIVE) 다가옴 · 5칸 안이면 물러섬.
 *             덫꾼 = 덫 곁에 숨어 있다 닫힌 덫을 다시 놓음(SET_TRAP). 사수 = 덫 너머 자리에서, 사냥감이 덫 반대로 가면 쏨.
 *  걸림(CAUGHT): 3~4칸으로 둘러싸 창을 겨눔(PRESS) · 우두머리가 다가가 '먹을 거 내놔'.
 *  덮침(RUSH): 보통 갱단 싸움 (분대가 사냥감을 적으로).  흩어짐(DONE): 상자에서 멀어져 사라짐.
 *  약점: 불빛 8칸 안이면 움찔(FLINCH)하며 물러섬 · 사기 깎임 (신호탄은 크게).
 */
public final class Fang {
    private Fang() {}

    public record Post(long hunt, int kind, BlockPos pos) {}
    public static final int LEADER = 0, BEATER = 1, TRAPPER = 2, SHOOTER = 3;
    public static final Map<UUID, Post> POSTS = new HashMap<>();
    static final Map<UUID, Long> NEXT = new HashMap<>(), FLINCH = new HashMap<>();
    static final Set<UUID> THROWN = new HashSet<>();

    public static Post post(PmcEntity m) { return POSTS.get(m.getUUID()); }
    public static void act(PmcEntity m, PmcAction a) { m.setAction(a); }
    static FangData.Hunt hunt(PmcEntity m) { Post po = post(m); return po == null ? null : FangMod.hunt(po.hunt()); }

    // ================================================================ 스폰
    public static PmcEntity spawn(ServerLevel l, int kind, BlockPos at, float yaw) {
        var type = switch (kind) {
            case LEADER -> ModEntities.FANG_LEADER.get(); case TRAPPER -> ModEntities.FANG_TRAPPER.get();
            case SHOOTER -> ModEntities.FANG_SHOOTER.get(); default -> ModEntities.FANG_BEATER.get();
        };
        PmcEntity e = type.create(l);
        if (e == null) return null;
        e.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
        e.setYHeadRot(yaw); e.yBodyRot = yaw;
        e.finalizeSpawn(l, l.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
        e.home = at;
        e.setPersistenceRequired();                                              // 사냥이 끝날 때 FangMod 가 치움
        return e;
    }
    public static void form(ServerLevel l, List<PmcEntity> crew, BlockPos home) {
        PmcSquad.form(crew, home);
        for (PmcEntity e : crew) l.addFreshEntity(e);
    }
    public static void markHostile(PmcEntity m, Player p, long now) {
        PmcSquad sq = m.squad();
        if (sq != null) sq.markHostile(p, now, null);
    }
    public static boolean hostile(PmcEntity m, Player p) {
        Post po = post(m);
        return po != null && FangMod.hostile(po.hunt(), p);
    }
    /** 단계가 바뀜: 하던 고리 동작(숨기 · 몰이)을 끊어 바로 새 단계로 */
    public static void wake(PmcEntity m) {
        PmcAction a = m.action();
        if (a == PmcAction.GANG_FANG_LURK || a == PmcAction.GANG_FANG_DRIVE || a == PmcAction.GANG_FANG_PRESS) m.setAction(PmcAction.NONE);
    }
    /** 뿔나팔 (우두머리, 사냥 시작) */
    public static void horn(PmcEntity m) {
        m.getNavigation().stop();
        m.setAction(PmcAction.GANG_FANG_HORN);
        m.voice("hf_horn");
    }
    static boolean retired(PmcEntity m) { return FangMod.consumeRetired(m); }

    // ================================================================ 판단 (Gang.Brain.tick, 흩어짐 검사 뒤)
    /** true = 사냥터 일로 처리함 · false = 보통 갱단 싸움 (덮침 · 감염체 · 사냥터 밖에서 부른 무리) */
    static boolean control(Gang.Brain b, PmcEntity m, long now) {
        if (!(m.level() instanceof ServerLevel sl)) return false;
        if (light(b, m, sl, now)) return true;
        Post po = post(m);
        FangData.Hunt h = po == null ? null : FangMod.hunt(po.hunt());
        if (h == null) return false;
        LivingEntity hb = m.getLastHurtByMob();
        boolean hitByOther = hb != null && hb.isAlive() && !(hb instanceof Player) && m.tickCount - m.getLastHurtByMobTimestamp() < 100;
        if (h.state != FangData.DONE && (hitByOther || infectedNear(m, 7))) return false;   // 감염체가 끼어들면 일단 싸움
        Player prey = FangMod.prey(sl, h);
        switch (h.state) {
            case FangData.WAIT -> { hide(b, m, po, h, now); return true; }
            case FangData.HUNT -> { if (prey == null) { hide(b, m, po, h, now); return true; } hunt(b, m, po, h, prey, now); return true; }
            case FangData.CAUGHT -> { if (prey == null) { hide(b, m, po, h, now); return true; } surround(b, m, po, h, (ServerPlayer) prey, now); return true; }
            case FangData.DONE -> { leave(b, m, h); return true; }
            default -> { return false; }                                        // RUSH
        }
    }
    static boolean infectedNear(PmcEntity m, double r) {
        return !m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(r), x -> x.isAlive() && EncroachEvents.isInfected(x) && m.sees(x)).isEmpty();
    }
    static void walk(Gang.Brain b, PmcEntity m, Vec3 g, double speed, int every) {
        if (--b.repath <= 0) { b.repath = every; m.getNavigation().moveTo(g.x, g.y, g.z, speed); }
    }

    /** 숨음: 자리로 가서 웅크려 기다림 (덫꾼 · 몰이꾼 · 우두머리), 사수는 서서 상자 쪽을 봄 */
    static void hide(Gang.Brain b, PmcEntity m, Post po, FangData.Hunt h, long now) {
        m.setGangPose(0); m.setAimFlag(false);
        Vec3 at = Vec3.atBottomCenterOf(po.pos());
        if (m.position().distanceToSqr(at.x, m.getY(), at.z) > 2.25) { walk(b, m, at, 0.8, 20); return; }
        m.getNavigation().stop();
        Vec3 c = Vec3.atCenterOf(h.crate());
        m.getLookControl().setLookAt(c.x, c.y + 1, c.z);
        if (po.kind() != SHOOTER && m.action() == PmcAction.NONE) m.setAction(PmcAction.GANG_FANG_LURK);
    }

    /** 몰이 */
    static void hunt(Gang.Brain b, PmcEntity m, Post po, FangData.Hunt h, Player prey, long now) {
        Vec3 td = FangMod.trapDir(h), c = Vec3.atCenterOf(h.crate());
        double d = m.distanceTo(prey);
        boolean see = m.sees(prey);
        m.getLookControl().setLookAt(prey, 30, 30);
        switch (po.kind()) {
            case LEADER -> {
                double along = prey.position().subtract(c).dot(td);              // 덫 쪽으로 얼마나 갔나 (음수 = 덫 반대편)
                if (!THROWN.contains(m.getUUID()) && see && d > 7 && d < 16 && along < -4 && now - h.since > 80) {
                    THROWN.add(m.getUUID());
                    m.getNavigation().stop(); m.lookAt(prey, 60, 30); m.yBodyRot = m.getYRot();
                    m.setAction(PmcAction.GANG_FANG_THROW);
                    return;
                }
                follow(b, m, prey, td, 0, 11, d);
            }
            case BEATER -> {
                double off = (m.slot % 3 - 1) * 0.9;                               // 반원: 왼쪽 · 가운데 · 오른쪽
                if (d < 5) { backOff(b, m, prey); return; }
                Vec3 g = driveGoal(prey, td, off, 10);
                if (m.position().distanceToSqr(g) > 4) {
                    m.setGangPose(2);
                    m.setAction(PmcAction.GANG_FANG_DRIVE);                        // 깡통을 두드리며 다가감 (Fang.run 이 걸음을 이어 감)
                    if (m.getRandom().nextFloat() < 0.04F) m.voice("hf_drive");
                } else { m.getNavigation().stop(); press(m, prey); }
            }
            case TRAPPER -> {
                BlockPos sp = FangMod.sprungNear(m, h, 20);
                if (sp != null && prey.distanceToSqr(Vec3.atCenterOf(sp)) > 12 * 12) {   // 닫힌 덫을 다시 놓음 (사냥감이 멀 때)
                    if (m.blockPosition().distSqr(sp) > 2.5) walk(b, m, Vec3.atBottomCenterOf(sp), 1.0, 10);
                    else { m.getNavigation().stop(); m.setAction(PmcAction.GANG_FANG_SET_TRAP); }
                    return;
                }
                hide(b, m, po, h, now);
                m.getLookControl().setLookAt(prey, 30, 30);
            }
            case SHOOTER -> {
                Vec3 at = Vec3.atBottomCenterOf(po.pos());
                if (m.position().distanceToSqr(at.x, m.getY(), at.z) > 4) { walk(b, m, at, 1.0, 15); b.holdAim(false); return; }
                m.getNavigation().stop();
                double along = prey.position().subtract(c).dot(td);
                boolean escaping = along < -3 || prey.position().distanceTo(c) > 24;   // 덫 반대로 가거나 사냥터를 벗어나려 함
                boolean ok = see && d < 28 && escaping;
                b.holdAim(ok);
                if (ok) { m.lookAt(prey, 30, 30); m.yBodyRot = m.getYRot(); shoot(m, prey); }
            }
            default -> {}
        }
    }
    /** 사냥감 뒤(덫 반대편) dist 칸 자리 — off 는 반원 위 각도(라디안) */
    static Vec3 driveGoal(Player prey, Vec3 td, double off, double dist) {
        double a = Math.atan2(-td.z, -td.x) + off;
        return prey.position().add(Math.cos(a) * dist, 0, Math.sin(a) * dist);
    }
    static void follow(Gang.Brain b, PmcEntity m, Player prey, Vec3 td, double off, double dist, double d) {
        Vec3 g = driveGoal(prey, td, off, dist);
        if (d < 6) { backOff(b, m, prey); return; }
        if (m.position().distanceToSqr(g) > 6) { m.setGangPose(2); walk(b, m, g, 1.0, 10); }
        else { m.getNavigation().stop(); press(m, prey); }
    }
    static void backOff(Gang.Brain b, PmcEntity m, LivingEntity t) {
        Vec3 away = m.position().subtract(t.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
        Vec3 g = m.position().add(away.scale(4));
        m.setGangPose(2);
        walk(b, m, g, 1.1, 8);
        m.getLookControl().setLookAt(t, 30, 30);
    }
    static void press(PmcEntity m, LivingEntity t) {
        m.lookAt(t, 30, 30); m.yBodyRot = m.getYRot();
        m.setGangPose(2);
        if (m.action() == PmcAction.NONE) m.setAction(PmcAction.GANG_FANG_PRESS);
    }
    static void shoot(PmcEntity m, LivingEntity t) {
        if (m.reloadT > 0 || m.fireCd > 0) return;
        if (m.fireAt(t, 3.4F)) m.fireCd = 26 + m.getRandom().nextInt(12);
    }

    /** 걸림: 둘러싸고 겨눔 · 우두머리가 '먹을 거 내놔' */
    static void surround(Gang.Brain b, PmcEntity m, Post po, FangData.Hunt h, ServerPlayer prey, long now) {
        double d = m.distanceTo(prey);
        m.getLookControl().setLookAt(prey, 30, 30);
        if (po.kind() == SHOOTER) {                                             // 사수는 조금 떨어져 겨눔
            if (d > 9) walk(b, m, prey.position(), 1.1, 10); else { m.getNavigation().stop(); b.holdAim(m.sees(prey)); m.lookAt(prey, 30, 30); m.yBodyRot = m.getYRot(); }
            return;
        }
        b.holdAim(false);
        double ring = po.kind() == LEADER ? 2.6 : 3.6;
        double a = m.slot * 1.25 + (h.id % 7);
        Vec3 g = prey.position().add(Math.cos(a) * ring, 0, Math.sin(a) * ring);
        if (m.position().distanceToSqr(g) > 1.2 && d > ring - 0.6) { m.setGangPose(2); walk(b, m, g, 1.2, 6); }
        else { m.getNavigation().stop(); press(m, prey); }
        if (po.kind() == LEADER && d < 4.5 && !FangMod.talked(h.id) && !FangDialogue.talking(prey)) {
            m.getNavigation().stop();
            m.voice("hf_demand");
            FangDialogue.start(prey, m, h.id);
        }
    }

    /** 흩어짐: 상자에서 멀어지는 쪽으로 뜀 */
    static void leave(Gang.Brain b, PmcEntity m, FangData.Hunt h) {
        m.setGangPose(4); m.setAimFlag(false);
        Vec3 c = Vec3.atCenterOf(h.crate());
        Vec3 away = m.position().subtract(c).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
        walk(b, m, c.add(away.scale(44)), 1.25, 30);
    }

    // ================================================================ 약점: 불빛
    static boolean lightItem(ItemStack s) {
        if (s.isEmpty()) return false;
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
        return id.contains("torch") || id.contains("lantern") || id.contains("flare") || id.contains("flashlight");
    }
    static boolean flare(ItemStack s) { return !s.isEmpty() && BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().contains("flare"); }
    /** 8칸 안 불빛(손에 든 횃불 · 랜턴 · 신호탄 · 손전등, 둘레 3칸 불)이면 움찔 · 물러섬. true = 처리함 */
    static boolean light(Gang.Brain b, PmcEntity m, ServerLevel sl, long now) {
        int r = FangConfig.LIGHT.get();
        if (r <= 0) return false;
        Vec3 src = null; boolean big = false;
        for (Player p : sl.players()) {
            if (p.isSpectator() || p.distanceToSqr(m) > r * r) continue;
            ItemStack a = p.getMainHandItem(), o = p.getOffhandItem();
            if (lightItem(a) || lightItem(o)) { src = p.position(); big = flare(a) || flare(o); break; }
        }
        if (src == null && m.tickCount % 10 == 3) {
            BlockPos c = m.blockPosition();
            for (BlockPos q : BlockPos.betweenClosed(c.offset(-3, -1, -3), c.offset(3, 2, 3))) {
                BlockState s = sl.getBlockState(q);
                if (s.is(BlockTags.FIRE) || s.getBlock() instanceof CampfireBlock && s.getValue(CampfireBlock.LIT)
                        || BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().equals("airdrop_flare")) {
                    src = Vec3.atCenterOf(q); big = s.getBlock() != net.minecraft.world.level.block.Blocks.FIRE && BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().contains("flare"); break;
                }
            }
        }
        if (src == null) return false;
        long cd = FLINCH.getOrDefault(m.getUUID(), 0L);
        if (now >= cd) {
            FLINCH.put(m.getUUID(), now + (big ? 40 : 70));
            m.mind.drop(big ? 25 : 6, "light");
            m.getNavigation().stop();
            m.setAction(PmcAction.GANG_FANG_FLINCH);
            if (m.getRandom().nextFloat() < 0.5F) m.voice("hf_light");
            return true;
        }
        if (m.position().distanceToSqr(src) < (r - 1.5) * (r - 1.5)) {            // 불빛 밖으로 물러섬 (다가오지 못함)
            Vec3 away = m.position().subtract(src).multiply(1, 0, 1);
            away = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
            Vec3 g = src.add(away.scale(r + 1));
            m.setGangPose(2); m.setAimFlag(false);
            walk(b, m, g, 1.1, 8);
            m.getLookControl().setLookAt(src.x, src.y + 1.2, src.z);
            return true;
        }
        return false;
    }

    /** 총소리 · 폭발 (NpcMind.hear): 사냥꾼은 사기가 크게 깎임 */
    static void heard(PmcEntity m, NoiseEvents.Kind kind, Vec3 pos) {
        if (m.distanceToSqr(pos) > 24 * 24) return;
        if (kind == NoiseEvents.Kind.GUNFIRE) m.mind.drop((float) (double) FangConfig.GUNFIRE.get(), "gunfire");
        else if (kind == NoiseEvents.Kind.EXPLOSION) m.mind.drop((float) (double) FangConfig.EXPLOSION.get(), "explosion");
    }

    // ================================================================ 동작 진행 (Gang.Brain.runAction)
    static boolean run(Gang.Brain b, PmcEntity m, PmcAction a, int t) {
        ServerLevel sl = m.level() instanceof ServerLevel x ? x : null;
        FangData.Hunt h = hunt(m);
        Player prey = sl == null || h == null ? null : FangMod.prey(sl, h);
        switch (a) {
            case GANG_FANG_HORN -> {
                m.getNavigation().stop();
                if (t == a.mark && sl != null) FangMod.hornSound(sl, m.getEyePosition());
            }
            case GANG_FANG_DRIVE -> {
                if (prey == null || h == null || h.state != FangData.HUNT) { m.setAction(PmcAction.NONE); return true; }
                m.getLookControl().setLookAt(prey, 30, 30);
                if (t % 10 == 0) {
                    double off = (m.slot % 3 - 1) * 0.9;
                    Vec3 g = driveGoal(prey, FangMod.trapDir(h), off, 10);
                    m.getNavigation().moveTo(g.x, g.y, g.z, 0.95);
                    if (m.distanceTo(prey) < 5) { m.setAction(PmcAction.NONE); return true; }
                }
                if ((t == 4 || t == 16) && sl != null)                           // 깡통 땡
                    sl.playSound(null, m.getX(), m.getY() + 1, m.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.35F, 1.7F + m.getRandom().nextFloat() * 0.25F);
            }
            case GANG_FANG_PRESS -> {
                m.getNavigation().stop();
                LivingEntity tg = prey != null ? prey : b.target;
                if (tg != null) { m.getLookControl().setLookAt(tg, 30, 30); m.lookAt(tg, 30, 30); m.yBodyRot = m.getYRot(); }
            }
            case GANG_FANG_THROW -> {
                m.getNavigation().stop();
                LivingEntity tg = prey != null ? prey : b.target;
                if (tg != null) { m.getLookControl().setLookAt(tg, 30, 30); if (t <= a.mark) { m.lookAt(tg, 30, 30); m.yBodyRot = m.getYRot(); } }
                if (t == a.mark && tg != null && tg.isAlive()) throwSpear(m, tg);
            }
            case GANG_FANG_SET_TRAP -> { m.getNavigation().stop(); if (t == a.mark) FangMod.resetTrap(m); }
            case GANG_FANG_LURK -> {
                m.getNavigation().stop();
                if (h == null || h.state != FangData.WAIT && !(h.state == FangData.HUNT && post(m) != null && post(m).kind() == TRAPPER)) { m.setAction(PmcAction.NONE); return true; }
            }
            case GANG_FANG_FLINCH -> {
                Vec3 away = m.getLookAngle().multiply(-1, 0, -1);
                if (t % 8 == 0) m.getNavigation().moveTo(m.getX() + away.x * 3, m.getY(), m.getZ() + away.z * 3, 1.0);
            }
            default -> { return false; }
        }
        if (t >= a.len) m.setAction(PmcAction.NONE);
        return true;
    }
    /** 나무 창 던지기: 피해 6, 사람은 못 주움 (NPC 는 아무것도 안 떨굼) */
    static void throwSpear(PmcEntity m, LivingEntity t) {
        if (!(m.level() instanceof ServerLevel sl)) return;
        ItemStack st = m.getMainHandItem().isEmpty() ? Gang.melee("wood_spear") : m.getMainHandItem().copy();
        ThrownSpearEntity e = new ThrownSpearEntity(sl, m, st);
        Vec3 from = m.getEyePosition(), to = t.getEyePosition().add(0, -0.3, 0);
        double dx = to.x - from.x, dz = to.z - from.z, dy = to.y - from.y, hz = Math.sqrt(dx * dx + dz * dz);
        e.setPos(from.x, from.y - 0.1, from.z);
        e.shoot(dx, dy + hz * 0.12, dz, 1.7F, 3.0F);
        e.setDamage(6.0);
        e.pickup = AbstractArrow.Pickup.DISALLOWED;
        sl.addFreshEntity(e);
        sl.playSound(null, m, SoundEvents.TRIDENT_THROW.value(), SoundSource.HOSTILE, 0.9F, 0.75F);
        m.voice("hf_throw");
    }
}
