package com.example.encroach.entity.npc;

import com.example.encroach.core.EncroachEvents;
import com.example.encroach.core.NoiseEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Map;

/**
 * 단독 보스 '비다' (Vida) — 대형몰의 주인. 기획표 tools/mobdocs/boss_mall/몰보스_기획표.md · 프롬프트 비다_프롬프트.md
 *  모델 (12/13 · 132): 원본 스킨 · 보스 헬멧 B · RPK-16 + OKP-7 · 체력 890 · 이동 0.34 · 안 사라짐 · 아무것도 안 떨굼
 *  애니메이션 (133): 자세 0 대기 · 1 달리며 사격 · 2 달려듦 · 3 견착 / 동작 어깨 풀기 · 재장전 · 쓰러짐 (gang_anim.py)
 *  AI (134):
 *   - 적 = 자기 둘레의 모두 (플레이어(서바이벌) · 다른 사람 NPC · 감염체). 까마귀 우편만 빼고. 도망 · 엄폐 · 항복 없음
 *   - 시야: 평소 100칸 · 경계 300칸 · 어두우면 40 % (40 · 120) · 헬멧 눈 틈 = 고개 기준 좌우 30° 안 그대로 · 30~60° 절반 · 60° 밖 못 봄
 *           위아래로는 줄이지 않음 (고개 85°까지) · 블록에 가리면 못 봄 (유리 · 철창 너머는 봄)
 *   - 경계: 적을 봄 · 맞음 · 총소리 / 폭발을 들음 → 60초 (계속 보면 이어짐). 맞거나 들으면 그쪽으로 고개를 돌림
 *   - 싸움 (12/13 사용자 수정): 주 사격 = 앉아 쏴 — 사격 거리 40칸 안에서 보이면 앉아 정조준 8~15발씩 (끊는 틈 0.3~0.6초) · 앉은 뒤엔 45칸 · 1.5초까지 버팀
 *     사격 거리 밖이면 일어나 곧장 달려오며 고함 (달리는 동안은 안 쏨)
 *   - 데스슬라이딩 (12/13 사용자): 50칸 밖에서 뛰어와 사격 거리 40칸 안에 들면 앉으며 표적 쪽으로 ≈3.5칸 미끄러지며 정조준 사격 → 그대로 앉아 쏴 · 10~14초에 한 번
 *     미끄러지는 동안 몸이 낮아짐 (키 1.1 · 눈 0.95) · 자세 4 vida_slide + 동작 GANG_VIDA_SLIDE
 *   - 길 찾기 (12/13 사용자): 문을 열고 지나감 · 불 · 용암 · 위험 블록 피함 · 길은 1초마다 / 목표가 2칸 넘게 움직이면 다시 짬 · 막히면 좌우 4~6칸으로 돌아 들어감
 *     데스슬라이딩은 미끄러질 4칸이 비고(사물 · 낭떠러지 · 물 · 다른 몸 없음) 바닥이 이어질 때만 · 닿으면 그 자리에서 멈춤
 *   - 수류탄 각폭 (12/13 사용자 · 업데이트 138): 총을 등에 메고 → 꺼내 핀을 뽑고 잡고 기다렸다(1.2초) 던져 → 총을 다시 듦 · 상대 머리 바로 앞 공중 / 발밑 땅에서 터짐 — VidaGrenadeEntity · 동작 GANG_VIDA_NADE
 *     숨은 상대(1~10초 못 봄)에겐 그 위 공중 폭발 · 보이면 1초마다 12 % · 8~30칸 · 15~22초에 한 번 · 포물선이 천장 · 벽에 걸리면 낮게 / 안 던짐
 *   - 발소리: 고개만 그쪽으로 (웅크려 다가가면 안 들림)
 *           60발을 다 쏘면 그 자리에서 재장전 4.2초 (숨지 않음) · 놓치면 마지막 본 곳으로 가서 둘러봄
 *   - 부위 체력: 머리 70 · 흉부 210 · 복부 170 · 팔 100 · 다리 100 → 120 (Body.baseMax 가 partMax 를 씀) — 팔 · 다리 0 의 효과는 잠식 부위 시스템 그대로
 */
public final class Vida {
    private Vida() {}

    static final double SIGHT = 100, SIGHT_ALERT = 300, DARK = 0.4, FIRE = 40, SLIDE_FROM = 50, SLIDE_AT = 40;   // 사격 거리 40칸 (12/13 사용자) — 그 밖은 달려오기만
    static final int ALERT_TICKS = 1200, MAG = 60;

    static void setup(PmcEntity m) {
        m.setCustomName(null);                                         // 이름표 없음 (12/13 사용자: 머리 위 이름표 안 보임) — 이름은 엔티티 이름 '비다'
        m.setCustomNameVisible(false);
        m.setPersistenceRequired();                                    // 보스: 멀어져도 안 사라짐
    }

    /** RPK-16 (업데이트 131) + 기본 조준경 OKP-7 · 60발 */
    static void equip(PmcEntity m) {
        ItemStack hand = ItemStack.EMPTY;
        m.mag = MAG;
        if (com.example.encroach.EncroachMod.TACZ) {
            try { hand = com.example.encroach.compat.TaczPmc.makeGun("encroach_gun:rpk16", MAG, Map.of("scope", "tacz:sight_okp7"), m.registryAccess()); }
            catch (Throwable t) { hand = ItemStack.EMPTY; }
        }
        m.setItemSlot(EquipmentSlot.MAINHAND, hand);
        m.gunReady = false;
        m.nades = new int[4];
        m.meds = new int[10];
    }

    /** 부위 최대 체력 (기획표 확정 값) — 비다가 아니면 0 (Body 가 원래 비율을 씀) */
    public static float partMax(LivingEntity e, com.example.encroach.body.BodyPart p) {
        if (!(e instanceof PmcEntity m) || m.role != PmcEntity.Role.BOSS_VIDA) return 0;
        return switch (p) { case HEAD -> 70; case THORAX -> 210; case STOMACH -> 170; case LEFT_ARM, RIGHT_ARM -> 100; default -> 120; };
    }

    /** 적: 플레이어(서바이벌) · 다른 사람 NPC (까마귀 우편 빼고) · 감염체 */
    static boolean foe(PmcEntity m, LivingEntity e) {
        if (e == null || e == m || !e.isAlive()) return false;
        if (e.getType() != m.getType() && com.example.encroach.entity.blackdivision.BlackDivisionNpc.isBossUnit(e)) return true;   // 다른 종류 보스 부대만 적대(같은 비다끼리는 아군)
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        if (e instanceof PmcEntity o) return !o.boss() && !o.crow();
        return EncroachEvents.isInfected(e);
    }

    /** 헬멧 눈 틈 시야 (평소 / 경계 · 어두움 · 좌우 시야각 · 가림) */
    static boolean sees(PmcEntity m, LivingEntity t, boolean alert) {
        if (t == null || t.level() != m.level()) return false;
        double range = alert ? SIGHT_ALERT : SIGHT;
        BlockPos at = BlockPos.containing(t.getEyePosition());
        if (m.level().getMaxLocalRawBrightness(at) < 8) range *= DARK;            // 어두운 곳 (밤 바깥 · 불 꺼진 실내)
        Vec3 eye = m.getEyePosition(), te = t.getEyePosition();
        double dx = te.x - eye.x, dz = te.z - eye.z, dist = eye.distanceTo(te);
        float to = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float off = Math.abs(Mth.wrapDegrees(to - m.yHeadRot));                  // 좌우로만 (위아래는 줄이지 않음)
        if (dist > 2.0) {                                                         // 바로 곁은 시야각과 상관없이 느낌
            if (off > 60) return false;
            if (off > 30) range *= 0.5;
        }
        if (dist > range) return false;
        return NpcSight.clear(m.level(), eye, te) || NpcSight.clear(m.level(), eye, t.position().add(0, t.getBbHeight() * 0.5, 0));
    }

    /** 맞음: 경계 + 때린 쪽으로 고개 · 그 상대를 노림 (PmcEntity.hurt 에서) */
    static void onHurt(PmcEntity m, DamageSource src) {
        if (!(m.brain2 instanceof Brain b)) return;
        long now = m.level().getGameTime();
        b.alertUntil = now + ALERT_TICKS;
        Vec3 from = src.getEntity() != null ? src.getEntity().position() : src.getSourcePosition();
        if (from != null) b.lookTo = from;
        if (src.getEntity() instanceof LivingEntity le && foe(m, le)) { b.target = le; b.lastSeen = le.position(); b.lostT = 0; }
    }

    /** 쓰러짐: 둘레 128칸 플레이어에게 보스 처치 알림 (액션바) */
    static void onDie(PmcEntity m) {
        if (!m.getItemBySlot(EquipmentSlot.BODY).isEmpty()) m.unslingGun();      // 던지다 죽으면 수류탄은 사라지고 총을 쥔 채 쓰러짐 (아무것도 안 떨굼)
        if (!(m.level() instanceof ServerLevel sl)) return;
        for (ServerPlayer p : sl.players())
            if (p.distanceToSqr(m) < 128 * 128) p.displayClientMessage(Component.translatable("msg.encroach.boss_down", m.getName()), true);
    }

    /** 시험 (/encroach vida pose · act): 자세 번호 — PmcEntity.stance() 와 같음 (0 대기 · 1 달리며 사격 · 2 달려듦 · 3 견착). 시험 자세를 고르면 싸움 AI 는 쉼 (low = 다시 AI) */
    public static void testPose(PmcEntity m, int pose) { m.setGangPose(pose); if (m.brain2 instanceof Brain b) b.test = pose; }

    static final class Brain extends Goal {
        private final PmcEntity mob;
        int test = 0;
        LivingEntity target; Vec3 lastSeen, lookTo; long alertUntil; int lostT;
        private int shrugCd = 200, scanCd, burst, gapT, repath, shoutCd = 40, shots = MAG, searchT, slideCd, nadeCd = 160;
        private boolean nadeAir; private Vec3 nadePt;                              // 수류탄 각폭 (12/13 사용자)
        private boolean farRun;                                                   // 30칸 밖에서부터 달려오는 중 (데스슬라이딩 조건)
        private Vec3 runTo, slideDir; private double slideV;
        // 길 찾기 (12/13 사용자: 사물을 잘 알아보고 피하며 쫓음 — 엉뚱한 행동 막기)
        private boolean navInit; private Vec3 goal, lastPos, detour; private int stuckT, detourT, pathT;
        Brain(PmcEntity m) { this.mob = m; m.brain2 = this; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return mob.role != null && mob.boss() && mob.isAlive(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        boolean alert(long now) { return now < alertUntil; }

        @Override public void tick() {
            long now = mob.level().getGameTime();
            PmcAction a = mob.action();
            if (!navInit) initNav();
            if (slideCd > 0) slideCd--;
            if (nadeCd > 0) nadeCd--;
            if (a == PmcAction.GANG_VIDA_SLIDE) { slideTick(a); return; }
            if (a.gang()) {                                                       // 비다 동작 중: 제자리 · 끝나면 풀어 줌
                mob.getNavigation().stop();
                if (target != null) mob.getLookControl().setLookAt(target, 20.0F, 85.0F);
                if (a == PmcAction.GANG_VIDA_RELOAD && mob.actionT == a.mark) shots = MAG;   // 장전 손잡이를 놓는 순간 탄이 찬다
                if (a == PmcAction.GANG_VIDA_NADE) nadeTick(a);
                if (mob.actionT >= a.len) mob.setAction(PmcAction.NONE);
                return;
            }
            if (a != PmcAction.GANG_VIDA_NADE && !mob.getItemBySlot(EquipmentSlot.BODY).isEmpty()) mob.unslingGun();   // 던지다 끊겼으면 (저장 · 불러오기 등) 총을 다시 손에
            if (a != PmcAction.NONE) return;                                      // 섬광 · 기침 등은 PmcEntity.tick
            if (test != 0) { testTick(); return; }

            // ---- 적 찾기 (0.5초마다) · 보고 있는 적 유지
            boolean al = alert(now);
            if (target != null && !foe(mob, target)) target = null;
            boolean see = target != null && Vida.sees(mob, target, al);
            if (--scanCd <= 0) {
                scanCd = 10;
                LivingEntity best = see ? target : null; double bd = see ? target.distanceToSqr(mob) : Double.MAX_VALUE;
                double r = al ? SIGHT_ALERT : SIGHT;
                for (LivingEntity e : mob.level().getEntitiesOfClass(LivingEntity.class, new AABB(mob.blockPosition()).inflate(r, 48, r), x -> foe(mob, x))) {
                    double d = e.distanceToSqr(mob);
                    if (d < bd * 0.6 && Vida.sees(mob, e, al)) { best = e; bd = d; }   // 훨씬 가까운 적이 보이면 바꿈
                }
                if (best != null && best != target) { target = best; see = true; }
            }
            if (see) { lastSeen = target.position(); lostT = 0; alertUntil = Math.max(alertUntil, now + ALERT_TICKS); }
            else if (target != null && ++lostT > 400) target = null;               // 20초 동안 못 보면 잊음 (경계는 남음)

            // ---- 들은 소리 (총소리 · 폭발): 경계 + 그쪽을 봄 · 적이 없으면 그리로 감
            Vec3 heard = mob.mind.attention(now);
            if (heard != null && target == null && mob.mind.heardKind == NoiseEvents.Kind.STEP) lookTo = heard;   // 발소리: 그쪽으로 고개만 (경계는 안 함 — 웅크려 다가가면 못 들음)
            if (heard != null && (mob.mind.heardKind == NoiseEvents.Kind.GUNFIRE || mob.mind.heardKind == NoiseEvents.Kind.EXPLOSION)) {
                alertUntil = Math.max(alertUntil, now + ALERT_TICKS);
                if (target == null) { lookTo = heard; if (lastSeen == null || lastSeen.distanceToSqr(heard) > 16) { lastSeen = heard; searchT = 0; } }
            }

            if (target != null && (see || lostT < 400)) { fight(now, see); return; }
            mob.setAimFlag(false); burst = 0;
            if (lastSeen != null) { search(); return; }                          // 마지막 본 · 들은 곳으로
            idle(now);
        }

        /** 싸움: 멀면 달려오며 허리 사격 · 12칸 안이면 서서 견착 · 탄이 비면 그 자리 재장전 */
        private void fight(long now, boolean see) {
            double d = mob.distanceTo(target);
            boolean kneeling = mob.gangPose() == 5;
            mob.getLookControl().setLookAt(target, 30.0F, 85.0F);
            if (shots <= 0) { if (!kneeling) mob.setGangPose(0); mob.setAimFlag(false); halt(); mob.setAction(PmcAction.GANG_VIDA_RELOAD); return; }   // 말 없이 그 자리에서 (앉아 있으면 앉은 채)
            if (!see || d > SLIDE_FROM) farRun = true;                              // 50칸 밖에서 뛰어오기 시작
            if (see && farRun && d <= SLIDE_AT && d > 4 && slideCd <= 0 && mob.onGround() && laneClear(target)) { startSlide(); return; }   // 사격 거리(40칸)에 들어옴 → 데스슬라이딩 (미끄러질 길에 사물 · 낭떠러지가 있으면 안 함)
            if (tryNade(see, d)) return;                                          // 수류탄 각폭 (12/13 사용자)
            // 앉아 쏴 (주 사격 · 12/13 사용자): 사격 거리 40칸 안에서 보이면 앉아 정조준 — 앉은 뒤엔 45칸 · 안 보인 지 1.5초까지 버팀
            if (see) lostT = 0;
            boolean stay = kneeling && (see ? d <= FIRE + 5 : lostT < 30);
            if (see && d <= FIRE || stay) {
                halt(); mob.yBodyRot = mob.yHeadRot;
                mob.setGangPose(5); mob.setAimFlag(true);                          // 정조준 (TaCZ 허리 퍼짐 없음)
                if (!see) { if (lastSeen != null) mob.getLookControl().setLookAt(lastSeen.x, lastSeen.y + 1.2, lastSeen.z, 20.0F, 85.0F); burst = 0; return; }
                if (gapT > 0) { gapT--; return; }
                if (burst <= 0) burst = 8 + mob.getRandom().nextInt(8);           // 한 번에 8~15발 · 끊는 틈 0.3~0.6초
                if ((mob.tickCount & 1) == 0 && mob.fireAt(target, target instanceof Player ? 1.6F : 1.2F)) {   // 2틱에 한 발 ≈ 600발/분
                    shots--;
                    if (--burst <= 0) gapT = 6 + mob.getRandom().nextInt(7);
                }
                return;
            }
            // 사격 거리 밖 (또는 안 보임): 일어나 곧장 달려옴 + 고함 — 달리는 동안은 쏘지 않음
            mob.setAimFlag(false); burst = 0;
            mob.setGangPose(2);
            if (see) go(target.position(), 1.0); else if (lastSeen != null) go(lastSeen, 1.0);
            if (--shoutCd <= 0) { shoutCd = 80 + mob.getRandom().nextInt(60); shout(); }   // 달리면서 고함 (멈춰서 포효하지 않음)
        }

        // ---------------------------------------------------------------- 수류탄 각폭 (12/13 사용자)
        // 핀을 뽑고 잡고 기다렸다 던져, 날아가는 시간 = 남은 신관 → 상대 머리 바로 앞 공중에서 터지거나 (AIR) 발밑 땅에 닿자마자 터짐 (GROUND)
        //  - 상대가 엄폐물 뒤로 숨음 (못 본 지 1~10초 · 마지막 본 곳 8~30칸): 그 위 머리 높이 공중 폭발 — 엄폐물 위에서 터져 넘어 들어감
        //  - 보이는 상대 8~30칸: 1초마다 12 % → 공중 55 % / 땅 45 %
        //  - 15~22초에 한 번 · 8칸보다 가까우면 안 던짐 (자기도 휘말림) · 던질 길(포물선)이 천장 · 벽에 걸리면 낮게, 그래도 걸리면 안 던짐
        private boolean tryNade(boolean see, double d) {
            if (nadeCd > 0 || !mob.onGround() || target == null) return false;
            boolean air;
            if (!see && lastSeen != null && lostT >= 20 && lostT <= 200) air = true;
            else if (see && mob.tickCount % 20 == 0 && mob.getRandom().nextFloat() < 0.12F) air = mob.getRandom().nextFloat() < 0.55F;
            else return false;
            Vec3 tp = see ? target.position() : lastSeen;
            double h = Math.sqrt(tp.subtract(mob.position()).horizontalDistanceSqr());
            if (h < 8 || h > 30) return false;
            Vec3 pt = nadePoint(tp, air, see ? target.getEyeHeight() : 1.5);
            if (plan(pt) < 0) { nadeCd = 20; return false; }                       // 던질 길이 막힘 → 1초 뒤 다시
            nadeAir = air; nadePt = pt;
            halt(); burst = 0; gapT = 0;
            mob.setAimFlag(false);
            if (mob.gangPose() != 5) mob.setGangPose(0);                          // 앉아 있으면 앉은 채 · 아니면 서서
            mob.setAction(PmcAction.GANG_VIDA_NADE);
            nadeCd = 300 + mob.getRandom().nextInt(140);
            return true;
        }
        /** 터질 곳: AIR = 상대 머리 바로 앞 (비다 쪽으로 1칸 · 눈높이) / GROUND = 상대 발밑 */
        private Vec3 nadePoint(Vec3 feet, boolean air, double eye) {
            if (!air) return feet.add(0, 0.05, 0);
            Vec3 back = mob.position().subtract(feet).multiply(1, 0, 1);
            back = back.lengthSqr() > 1.0E-4 ? back.normalize() : Vec3.ZERO;
            return feet.add(back).add(0, eye, 0);
        }
        private Vec3 handPos() {
            float yawR = mob.yBodyRot * Mth.DEG_TO_RAD;
            Vec3 left = new Vec3(Math.cos(yawR), 0, Math.sin(yawR));
            return mob.getEyePosition().add(left.scale(0.35)).add(0, 0.25, 0);
        }
        /** 포물선 날아갈 틱 수: 높게 → 낮게 차례로 길이 비는 것 (초속 1.6 이하) · 없으면 -1 */
        private int plan(Vec3 pt) {
            Vec3 from = handPos();
            double h = Math.sqrt(pt.subtract(from).horizontalDistanceSqr());
            for (double f : new double[]{2.2, 1.9, 1.6, 1.35, 1.15, 1.0}) {
                int n = Mth.clamp((int) Math.round(h * f), 10, 60);
                Vec3 v = VidaGrenadeEntity.launch(from, pt, n);
                if (v.length() > 1.6) continue;
                if (VidaGrenadeEntity.clear(mob.level(), mob, from, v, n, pt)) return n;
            }
            return -1;
        }
        private void nadeTick(PmcAction a) {
            int t = mob.actionT;
            if (target != null && target.isAlive()) mob.getLookControl().setLookAt(target, 20.0F, 85.0F);
            else if (nadePt != null) mob.getLookControl().setLookAt(nadePt.x, nadePt.y, nadePt.z, 20.0F, 85.0F);
            // 12/13 사용자: 총을 집어넣고 → 수류탄을 꺼내 → 핀을 뽑고 → 던진 뒤 → 총을 다시 듦
            if (t == 9) { mob.slingGun(); mob.playSound(net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_GENERIC.value(), 0.7F, 0.8F); }   // 오른 어깨 너머 등으로
            if (t == 18) mob.setItemSlot(EquipmentSlot.MAINHAND, grenadeLook());                   // 왼가슴 주머니에서 오른손으로
            if (t == 26) mob.playSound(net.minecraft.sounds.SoundEvents.TRIPWIRE_CLICK_OFF, 0.9F, 1.6F);   // 왼손가락으로 핀
            if (t == 30) mob.playSound(net.minecraft.sounds.SoundEvents.TRIPWIRE_DETACH, 0.8F, 1.9F);      // 안전손잡이 튐 — 신관 시작 (쿠킹 1.2초)
            if (t == a.mark) release();
            if (t == 64) { mob.unslingGun(); mob.playSound(net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_GENERIC.value(), 0.7F, 1.0F); }   // 어깨 너머 총을 다시 손에
            if (t >= a.len - 1 && mob.gangPose() == 5) mob.setAimFlag(true);
        }
        static ItemStack grenadeLook() {
            ItemStack st = com.example.encroach.compat.LrPmc.throwable(com.example.encroach.compat.LrPmc.M67);
            return st.isEmpty() ? new ItemStack(net.minecraft.world.item.Items.FIREWORK_STAR) : st;
        }
        private void release() {
            mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);            // 손을 떠남 (총은 아직 등에)
            if (!(mob.level() instanceof ServerLevel sl)) return;
            boolean manual = nadePt == null;                                      // 시험 (/encroach vida act nade): 가까운 플레이어에게 · 공중 / 땅 반반
            if (manual) { if (target == null) target = sl.getNearestPlayer(mob, 40.0); nadeAir = mob.getRandom().nextBoolean(); }
            Vec3 pt = nadePt;
            if (target != null && target.isAlive() && (manual || Vida.sees(mob, target, true)))
                pt = nadePoint(target.position(), nadeAir, target.getEyeHeight());   // 던지는 순간 상대 위치로 다시 맞춤
            if (pt == null) pt = mob.position().add(mob.getLookAngle().multiply(1, 0, 1).normalize().scale(10));
            int n = plan(pt);
            if (n < 0 && nadePt != null && pt != nadePt) { pt = nadePt; n = plan(pt); }
            Vec3 from = handPos();
            if (n < 0) n = Mth.clamp((int) Math.round(Math.sqrt(pt.subtract(from).horizontalDistanceSqr()) * 1.15), 10, 60);
            VidaGrenadeEntity g = new VidaGrenadeEntity(sl, mob);
            g.setItem(grenadeLook());
            g.setPos(from.x, from.y, from.z);
            g.setDeltaMovement(VidaGrenadeEntity.launch(from, pt, n));
            g.air = nadeAir;
            g.fuse = g.air ? n : n + 8;                                           // 공중: 닿는 그 틱에 · 땅: 닿으면 (늦어도 8틱 뒤)
            g.targetId = target != null ? target.getId() : -1;
            sl.addFreshEntity(g);
            mob.playSound(net.minecraft.sounds.SoundEvents.WITCH_THROW, 0.8F, 0.7F);
            nadePt = null;
        }

        /** 데스슬라이딩 (12/13 사용자): 50칸 밖에서 뛰어와 사격 거리 40칸 안에 들면 앉으며 표적 쪽으로 미끄러지며 (≈3.5칸) 조준 사격 — 몸이 낮아져 맞히기 어려움 */
        private void startSlide() {
            Vec3 to = target != null ? target.position().subtract(mob.position()) : mob.getLookAngle();
            to = new Vec3(to.x, 0, to.z);
            slideDir = to.lengthSqr() > 1.0E-4 ? to.normalize() : Vec3.directionFromRotation(0, mob.getYRot());
            slideV = 0.62; farRun = false; slideCd = 200 + mob.getRandom().nextInt(80); burst = 0; gapT = 0;
            mob.getNavigation().stop();
            mob.setGangPose(4); mob.setAimFlag(true);
            mob.setAction(PmcAction.GANG_VIDA_SLIDE);
            mob.playSound(net.minecraft.sounds.SoundEvents.GRAVEL_HIT, 1.2F, 0.6F);
        }
        private void slideTick(PmcAction a) {
            int t = mob.actionT;
            mob.getNavigation().stop();
            if (slideDir == null || slideV <= 0) { slideDir = Vec3.directionFromRotation(0, mob.getYRot()); slideV = 0.62; }   // 시험 명령으로 바로 시작한 때
            if (mob.horizontalCollision) slideV = 0;                               // 미끄러지다 무언가에 닿으면 그 자리에 멈춤
            if (t >= 2 && t <= 16 && mob.onGround()) {                              // 미끄러짐: 처음 0.62 → 틱마다 0.86 배
                Vec3 v = mob.getDeltaMovement();
                mob.setDeltaMovement(slideDir.x * slideV, v.y, slideDir.z * slideV);
                slideV *= 0.86;
                if (t % 3 == 0 && mob.level() instanceof ServerLevel sl)
                    sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, mob.getBlockStateOn()), mob.getX(), mob.getY() + 0.05, mob.getZ(), 4, 0.25, 0.02, 0.25, 0.05);
            }
            if (target != null && foe(mob, target)) {
                mob.getLookControl().setLookAt(target, 40.0F, 85.0F); mob.yBodyRot = mob.yHeadRot;
                mob.setAimFlag(true);                                               // 미끄러지면서도 정조준 (12/13 사용자)
                if (t >= a.mark && t <= 20 && (t & 1) == 0 && shots > 0 && Vida.sees(mob, target, true) && mob.fireAt(target, target instanceof Player ? 2.0F : 1.6F)) shots--;
            }
            if (t >= 22 && mob.gangPose() != 5) mob.setGangPose(5);                 // 미끄러짐 끝 → 그대로 앉아 쏴 (자세 바꿈이 동작 끝 섞임과 이어짐)
            if (t >= a.len) { mob.setAction(PmcAction.NONE); slideV = 0; slideDir = null; lostT = 0; }
        }

        /** 길 찾기 설정: 문을 열고 지나감 · 불 · 용암 · 가루눈 · 선인장 같은 위험은 피함 · 물은 되도록 돌아감 */
        private void initNav() {
            navInit = true;
            if (mob.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation g) { g.setCanOpenDoors(true); g.setCanPassDoors(true); }
            mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.DAMAGE_FIRE, -1.0F);
            mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.DANGER_FIRE, 16.0F);
            mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.LAVA, -1.0F);
            mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.POWDER_SNOW, -1.0F);
            mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.DAMAGE_OTHER, -1.0F);
            mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.DANGER_OTHER, 8.0F);
            mob.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER, 8.0F);
        }

        /** 목표로 감: 목표가 2칸 넘게 움직였거나 1초마다 · 길이 끝나면 길을 다시 짬 (매 틱 다시 짜서 덜덜거리지 않게).
         *  막힘 (1.5초 동안 거의 안 움직임) → 목표 방향의 왼쪽 · 오른쪽 4~6칸 중 갈 수 있는 쪽으로 돌아 들어감 (2초) */
        private void go(Vec3 to, double speed) {
            var nav = mob.getNavigation();
            Vec3 here = mob.position();
            if (detourT > 0) {                                                    // 돌아가는 중
                detourT--;
                if (detour == null || here.distanceToSqr(detour) < 2.25 || nav.isDone()) { detourT = 0; detour = null; goal = null; }
                else { trackStuck(here, to); return; }
            }
            if (goal == null || nav.isDone() || to.distanceToSqr(goal) > 4 || --pathT <= 0) {
                pathT = 20; goal = to;
                var p = nav.createPath(BlockPos.containing(to), 1);
                if (p != null) nav.moveTo(p, speed);
                else { Vec3 d = to.subtract(here); nav.moveTo(here.x + d.x * 0.5, here.y, here.z + d.z * 0.5, speed); }   // 길이 없으면 그쪽으로 조금씩
            }
            trackStuck(here, to);
        }
        private void trackStuck(Vec3 here, Vec3 to) {
            if (lastPos != null && here.distanceToSqr(lastPos) < 0.0025 && !mob.getNavigation().isDone()) stuckT++; else stuckT = 0;
            lastPos = here;
            if (stuckT < 30) return;
            stuckT = 0;
            Vec3 dir = to.subtract(here); dir = new Vec3(dir.x, 0, dir.z);
            if (dir.lengthSqr() < 1.0E-4) return;
            dir = dir.normalize();
            Vec3 side = new Vec3(-dir.z, 0, dir.x);
            for (int k = 0; k < 4; k++) {                                         // 왼쪽 4 · 오른쪽 4 · 왼쪽 6 · 오른쪽 6 (조금 앞으로)
                double s = (k % 2 == 0 ? 1 : -1) * (k < 2 ? 4 : 6);
                Vec3 c = here.add(side.scale(s)).add(dir.scale(1.5));
                var p = mob.getNavigation().createPath(BlockPos.containing(c), 0);
                if (p != null && p.canReach()) { detour = c; detourT = 40; mob.getNavigation().moveTo(p, 1.0); return; }
            }
            mob.getJumpControl().jump();                                          // 갈 곳이 없으면 넘어 보려 함
        }
        private void halt() { mob.getNavigation().stop(); goal = null; detour = null; detourT = 0; stuckT = 0; }

        /** 미끄러질 길(표적 쪽 4칸)이 비었는지: 발 · 허리 높이에 막는 블록 · 사물이 없고, 바닥이 이어지고(낭떠러지 · 계단 없음), 다른 몸이 없음 */
        private boolean laneClear(LivingEntity t) {
            Vec3 dir = t.position().subtract(mob.position()); dir = new Vec3(dir.x, 0, dir.z);
            if (dir.lengthSqr() < 1.0E-4) return false;
            dir = dir.normalize();
            var lv = mob.level();
            for (double k = 0.6; k <= 4.2; k += 0.4) {
                Vec3 p = mob.position().add(dir.scale(k));
                BlockPos feet = BlockPos.containing(p.x, mob.getY() + 0.2, p.z), waist = feet.above();
                if (!lv.getBlockState(feet).getCollisionShape(lv, feet).isEmpty()) return false;
                if (!lv.getBlockState(waist).getCollisionShape(lv, waist).isEmpty()) return false;
                BlockPos below = BlockPos.containing(p.x, mob.getY() - 0.2, p.z);
                if (lv.getBlockState(below).getCollisionShape(lv, below).isEmpty()) return false;   // 바닥이 없음
                if (!lv.getFluidState(feet).isEmpty()) return false;
            }
            AABB lane = mob.getBoundingBox().expandTowards(dir.scale(4.2)).inflate(0.2, 0, 0.2);
            return lv.getEntities(mob, lane, e -> e != t && e.isPickable() && !(e instanceof net.minecraft.world.entity.projectile.Projectile)).isEmpty();
        }

        /** 마지막으로 본 · 들은 곳에 가서 둘러봄 (경계 중) */
        private void search() {
            mob.setGangPose(0);
            if (mob.distanceToSqr(lastSeen) > 4) {
                go(lastSeen, 0.9);
                mob.getLookControl().setLookAt(lastSeen.x, lastSeen.y + 1.5, lastSeen.z, 20.0F, 85.0F);
                return;
            }
            mob.getNavigation().stop();
            float yaw = mob.yBodyRot + Mth.sin(searchT * 0.05F) * 80;                // 좌우로 둘러봄 (헬멧 시야가 좁아 고개를 크게 돌림)
            double rad = Math.toRadians(yaw + 90);
            mob.getLookControl().setLookAt(mob.getX() + Math.cos(rad) * 8, mob.getEyeY(), mob.getZ() + Math.sin(rad) * 8, 10.0F, 85.0F);
            if (++searchT > 200) { lastSeen = null; searchT = 0; }
        }

        /** 평소: 서서 둘러보고 가끔 어깨를 풂 (몰 안을 거니는 길은 몰 건물 단계에서) */
        private void idle(long now) {
            mob.getNavigation().stop(); mob.setGangPose(0);
            if (lookTo != null) { mob.getLookControl().setLookAt(lookTo.x, lookTo.y + 1.5, lookTo.z, 20.0F, 85.0F); if (mob.tickCount % 60 == 0) lookTo = null; return; }
            if (--shrugCd <= 0) { shrugCd = 240 + mob.getRandom().nextInt(160); mob.setAction(PmcAction.GANG_VIDA_SHRUG); }   // 12~20초마다 어깨를 풂
        }

        private void shout() {
            var s = com.example.encroach.sound.ModSounds.voice("vida_shout");    // 음성 파일은 사용자가 나중에 줌 (음성_파일\보스_비다) — 없으면 조용히
            if (s != null) mob.playSound(s, 2.2F, 0.95F + mob.getRandom().nextFloat() * 0.1F);
        }

        /** 시험 자세 (/encroach vida pose): 뛰는 자세는 사람 둘레를 돌며 달림 · 견착은 바라보고 섬 */
        private void testTick() {
            Player p = mob.level().getNearestPlayer(mob, 32.0);
            if (test == 1 || test == 2) {
                if (p == null) return;
                if (runTo == null || mob.getNavigation().isDone() || mob.distanceToSqr(runTo) < 2.5) {
                    double ang = mob.getRandom().nextDouble() * Math.PI * 2, r = 6 + mob.getRandom().nextDouble() * 4;
                    runTo = p.position().add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
                    mob.getNavigation().moveTo(runTo.x, runTo.y, runTo.z, 1.6);
                }
                mob.getLookControl().setLookAt(p, 30.0F, 85.0F);
                return;
            }
            mob.getNavigation().stop(); runTo = null;
            if (p != null) mob.getLookControl().setLookAt(p, 30.0F, 85.0F);
        }
    }
}
