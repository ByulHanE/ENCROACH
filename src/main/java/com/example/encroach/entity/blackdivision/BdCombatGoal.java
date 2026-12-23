package com.example.encroach.entity.blackdivision;

import com.encroach.tacgear.entity.BdGrenade;
import com.encroach.tacgear.registry.ModItems;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ShootResult;
import com.tacz.guns.api.item.IGun;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * 블랙 디비전 전투 AI (원문 BOSS Wedge 기획의 AI 문구 → 동작):
 * <ol>
 *   <li><b>초인적 반응 · 머리 조준</b> — 보이는 그 틱에 조준 · 사격 시작(반응 지연 없음), 겨누는 점 = 머리. 거리 · 달리기에 따라 조금 흔들림.</li>
 *   <li><b>공격적 피킹</b> — 표적이 안 보이고 엄폐물 앞이면 좌우 엄폐 규칙대로 열린 쪽으로 기울며 옆걸음 → 보이면 연사 → 다시 숨음.</li>
 *   <li><b>빠르게 이동하며 선제공격(달리며 사격)</b> — 돌격 · 추격 중에도 보이면 쏨(다리 층 달리기 + 상체 층 사격).</li>
 *   <li><b>섬광 · 최루탄 먼저 → 분대 러시</b> — 6~20블록 · 분대 투척 간격이 차면 던지고(12틱 RELEASE), 터질 때 분대 전체 돌격.</li>
 *   <li><b>연막에 약함</b> — CS 연기 너머는 못 봄(BdVision). 표적을 잃으면 마지막 위치로 수색.</li>
 * </ol>
 * 그 밖: 재장전(40틱 · 26틱에 탄 채움, 몹 자체 예비탄) · 근접(2.4블록 안 · 토마호크 · 8틱 판정) · 치료(체력 40% 아래 · 안 보일 때) · 드문 총 고장 · 오인 사격 막기(사격선에 아군이면 안 쏨) · 대사.
 */
public class BdCombatGoal extends Goal {
    private enum Act { NONE, RELOAD, THROW, MELEE, HEAL, JAM }

    private final BlackDivisionNpc mob;
    private LivingEntity target;
    private Vec3 lastSeen;
    private int seeTicks, unseenTicks;
    private boolean spotted, lostSaid;

    private Act act = Act.NONE;
    private int actT;
    private BdGrenade.Kind kind;
    private Vec3 throwAt;
    private long rushAt = -1;
    private ItemStack heldGun = ItemStack.EMPTY;

    private int burstLeft = 6, burstPause, fireAnimCd;
    private int strafeDir, strafeT;
    private int peekSide, peekT, peekCd, leanHold;
    private int meleeCd, healCd;

    public BdCombatGoal(BlackDivisionNpc mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = mob.getTarget();
        return !mob.isCorpse() && t != null && t.isAlive() && !(t instanceof BlackDivisionNpc);
    }

    @Override
    public boolean canContinueToUse() {
        if (act != Act.NONE) return !mob.isCorpse();
        return canUse() && unseenTicks < 600;
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void start() {
        target = mob.getTarget();
        seeTicks = unseenTicks = 0;
        spotted = lostSaid = false;
        lastSeen = target.getEyePosition();
        mob.setAiming(true);
        op().aim(true);
    }

    @Override
    public void stop() {
        if (act == Act.MELEE) restoreGun();
        act = Act.NONE;
        mob.setAiming(false);
        mob.setRunning(false);
        mob.setLean(0);
        op().aim(false);
        mob.getNavigation().stop();
        if (target != null && (!target.isAlive() || target.isDeadOrDying())) {
            mob.say("kill_confirm");
            mob.combatEndAt = mob.level().getGameTime() + 60;
        }
        if (mob.getTarget() == target && (target == null || !target.isAlive())) mob.setTarget(null);
        target = null;
    }

    @Override
    public void tick() {
        LivingEntity t = mob.getTarget();
        if (t != null) target = t;
        if (target == null) return;
        long now = mob.level().getGameTime();
        if (meleeCd > 0) meleeCd--;
        if (healCd > 0) healCd--;
        if (peekCd > 0) peekCd--;
        if (fireAnimCd > 0) fireAnimCd--;

        boolean see = BdVision.canSee(mob, target);
        if (see) {
            lastSeen = target.getEyePosition();
            seeTicks++; unseenTicks = 0; lostSaid = false;
            if (!spotted) { spotted = true; mob.say("enemy_spotted"); BdSquad.alert(mob, target); }
        } else {
            seeTicks = 0; unseenTicks++;
            if (unseenTicks == 40 && !lostSaid) { lostSaid = true; mob.say("no_line_of_sight"); }
        }
        mob.getLookControl().setLookAt(lastSeen.x, lastSeen.y, lastSeen.z, 60.0F, 60.0F);

        if (rushAt >= 0 && now >= rushAt) {                     // 투척물이 터질 때 분대 돌격
            rushAt = -1;
            BdSquad.rush(mob, target, 100);
            if (mob instanceof BlackDivisionWedge) mob.say("flank_charge");
        }

        if (act != Act.NONE) { tickAct(see); return; }

        double dist = mob.distanceTo(target);
        if (gunAmmo() <= 0) { startReload(); return; }
        if (mob.getHealth() < mob.getMaxHealth() * 0.4F && unseenTicks > 40 && healCd == 0) { begin(Act.HEAL); return; }
        if (see && dist < 2.4 && meleeCd == 0) { begin(Act.MELEE); return; }
        if (dist > 6 && dist < 20 && (see || unseenTicks < 60) && BdSquad.grenadeReady(mob) && mob.getRandom().nextFloat() < 0.02F) {
            kind = see ? BdGrenade.Kind.FLASH : BdGrenade.Kind.CS;
            throwAt = see ? target.position() : lastSeen.subtract(0, 1.4, 0);
            begin(Act.THROW);
            return;
        }

        boolean rushing = now < mob.rushUntil;
        boolean moving;
        if (rushing) {
            mob.setLean(0);
            moving = mob.getNavigation().moveTo(target, 1.45);
        } else if (see) {
            if (peekT > 0) { leanHold = 16; peekT = 0; }                    // 피킹하다 보임 → 기운 채로 한 번 연사
            if (leanHold > 0) leanHold--;
            mob.setLean(leanHold > 0 ? peekSide : 0);
            if (dist > 18) moving = mob.getNavigation().moveTo(target, 1.15);
            else {
                mob.getNavigation().stop(); moving = false;
                if (--strafeT <= 0) { strafeDir = mob.getRandom().nextInt(3) - 1; strafeT = 20 + mob.getRandom().nextInt(20); }
                float fwd = dist < 5 ? -0.6F : 0F;
                mob.getMoveControl().strafe(fwd, strafeDir * 0.5F);
            }
        } else {
            moving = !peek();
            if (moving) {
                if (unseenTicks > 15) moving = mob.getNavigation().moveTo(lastSeen.x, lastSeen.y - 1.5, lastSeen.z, 1.25);
                if (unseenTicks == 120) mob.say("alert_search");
            }
        }
        mob.setRunning(moving && (rushing || !see) && !mob.getNavigation().isDone());
        if (see) shoot(rushing || moving);
    }

    /** 피킹 한 바퀴: 열린 쪽으로 기울며 옆걸음(12틱) → 안 보이면 되돌아와 숨음(10틱). true = 피킹 중이라 이동하지 않음 */
    private boolean peek() {
        if (peekT == 0) {
            if (peekCd > 0 || unseenTicks > 200) { mob.setLean(0); return false; }
            int side = BdVision.leanSide(mob, lastSeen);
            if (side == 0) { mob.setLean(0); return false; }
            peekSide = side; peekT = 22;
            mob.getNavigation().stop();
        }
        peekT--;
        // 옆걸음 부호: strafe + = 몹의 왼쪽, 린 부호: - = 왼쪽 → 서로 반대
        if (peekT >= 10) { mob.setLean(peekSide); mob.getMoveControl().strafe(0F, -peekSide * 0.45F); }
        else { mob.setLean(0); mob.getMoveControl().strafe(0F, peekSide * 0.45F); }
        if (peekT == 0) peekCd = 20;
        return true;
    }

    private void shoot(boolean running) {
        Vec3 eye = mob.getEyePosition();
        Vec3 head = new Vec3(target.getX(), target.getEyeY() - 0.05, target.getZ());
        if (BdVision.allyInLine(mob, eye, head)) { mob.getMoveControl().strafe(0F, (strafeDir == 0 ? 1 : strafeDir) * 0.6F); return; }
        if (burstPause > 0) { burstPause--; return; }
        double dist = eye.distanceTo(head);
        float err = (float) (0.4 + dist * 0.03 + (running ? 1.2 : 0.0));       // 초인적 조준 — 흔들림 아주 작음
        float[] a = BdVision.angles(eye, head);
        float pitch = a[0] + (float) mob.getRandom().triangle(0, err), yaw = a[1] + (float) mob.getRandom().triangle(0, err);
        mob.setYRot(yaw); mob.yHeadRot = yaw; mob.yBodyRot = Mth.rotLerp(0.5F, mob.yBodyRot, yaw); mob.setXRot(pitch);
        IGunOperator op = op();
        ShootResult r = op.shoot(() -> pitch, () -> yaw);
        switch (r) {
            case SUCCESS -> {
                if (fireAnimCd == 0) { mob.playMotion("fire"); fireAnimCd = 2; }
                if (--burstLeft <= 0) { burstLeft = 5 + mob.getRandom().nextInt(6); burstPause = 4 + mob.getRandom().nextInt(7); }
                if (mob.getRandom().nextInt(400) == 0) begin(Act.JAM);
                if (seeTicks > 0 && mob.getRandom().nextInt(60) == 0) mob.say("hit_confirm");
            }
            case NO_AMMO -> startReload();
            case NOT_DRAW -> op.draw(mob::getMainHandItem);
            default -> { }
        }
    }

    private void startReload() {
        if (mob.reserveRounds <= 0 && !mob.infiniteAmmo()) {                 // 예비탄 없음(플레이어 발견 뒤) → 토마호크로 돌격
            mob.say("out_of_ammo");
            mob.rushUntil = mob.level().getGameTime() + 200;
            meleeCd = 0;
            return;
        }
        begin(Act.RELOAD);
    }

    private void begin(Act a) {
        act = a; actT = 0;
        mob.setLean(0);
        tickAct(false);
    }

    private void tickAct(boolean see) {
        int t = actT++;
        switch (act) {
            case RELOAD -> {                                                   // 40틱 · MAG_IN 26
                if (t == 0) { mob.say("reload"); mob.playMotion("reload"); }
                mob.getMoveControl().strafe(-0.35F, 0F);
                if (t == 26) refill();
                if (t >= 40) act = Act.NONE;
            }
            case THROW -> {                                                    // 22틱 · RELEASE 12
                if (t == 0) { mob.say(kind == BdGrenade.Kind.CS ? "gas_throw_callout" : "throw_callout"); mob.playMotion("throw"); }
                mob.getNavigation().stop();
                if (t == 12) {
                    BdGrenade.throwAt(mob, throwAt, kind);
                    mob.lastGrenade = mob.level().getGameTime();
                    rushAt = mob.lastGrenade + (kind == BdGrenade.Kind.FLASH ? 30 : 45);
                }
                if (t >= 22) act = Act.NONE;
            }
            case MELEE -> {                                                    // 16틱 · HIT 8
                if (t == 0) {
                    heldGun = mob.getMainHandItem().copy();
                    mob.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TOMAHAWK_VH.get()));
                    mob.playMotion("melee");
                }
                mob.getNavigation().moveTo(target, 1.3);
                if (t == 8 && mob.distanceTo(target) < 3.0) mob.doHurtTarget(target);
                if (t >= 16) { restoreGun(); meleeCd = 30; act = Act.NONE; }
            }
            case HEAL -> {                                                     // 60틱 · HEALED 48
                if (t == 0) { mob.say("healing"); mob.playMotion("heal"); mob.getNavigation().stop(); }
                if (see && t < 40) { act = Act.NONE; healCd = 100; return; }    // 들키면 치료 중단
                if (t == 48) mob.heal(mob.getMaxHealth() * 0.25F);
                if (t >= 60) { healCd = 600; act = Act.NONE; }
            }
            case JAM -> {                                                      // 30틱 · RACK 15
                if (t == 0) { mob.say("weapon_malfunction"); mob.playMotion("jam_clear"); }
                if (t >= 30) act = Act.NONE;
            }
            default -> act = Act.NONE;
        }
    }

    private void restoreGun() {
        if (!heldGun.isEmpty()) mob.setItemInHand(InteractionHand.MAIN_HAND, heldGun);
        heldGun = ItemStack.EMPTY;
        op().draw(mob::getMainHandItem);
    }

    private IGunOperator op() { return IGunOperator.fromLivingEntity(mob); }

    /** 탄창 + 약실 */
    private int gunAmmo() {
        ItemStack s = mob.getMainHandItem();
        IGun g = IGun.getIGunOrNull(s);
        if (g == null) return 1;   // 총이 아님(근접 중 등) — 재장전하지 않음
        return g.getCurrentAmmoCount(s) + (g.hasBulletInBarrel(s) ? 1 : 0);
    }

    private void refill() {
        ItemStack s = mob.getMainHandItem();
        IGun g = IGun.getIGunOrNull(s);
        if (g == null) return;
        int have = g.getCurrentAmmoCount(s);
        boolean free = mob.infiniteAmmo();                                    // 플레이어 발견 전 — 예비탄을 줄이지 않음
        int take = free ? BlackDivisionLoadout.MAG_SIZE - have : Math.min(BlackDivisionLoadout.MAG_SIZE - have, mob.reserveRounds);
        g.setCurrentAmmoCount(s, have + take);
        if (!g.hasBulletInBarrel(s) && have + take > 0) { g.setCurrentAmmoCount(s, have + take - 1); g.setBulletInBarrel(s, true); }
        if (!free) mob.reserveRounds -= take;
    }
}
