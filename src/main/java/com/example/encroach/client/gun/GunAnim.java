package com.example.encroach.client.gun;

import com.example.encroach.PlayerJointConfig;
import com.example.encroach.client.HumanRig;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ReloadState;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 3인칭 총기 동작 (요구 #244 · #249 · #252) — 자세 값 방식(GunPose, tools/gunanim/gunpose.py).
 *
 * 총기 종류(스타일) = TaCZ 총 종류: pistol 권총 · rifle 돌격소총 · smg 기관단총 · mg 기관총 · sniper 저격소총 · dmr 지정사수소총 ·
 *   shotgun → special(산탄총) · rpg → launcher(발사기). 모르면 이름으로 짐작, 그래도 모르면 돌격소총.
 * 상태 (실제 교범 참고): 평소 low(로우레디 · 압축 · 하이레디 등 종류별) → 쏘거나 재장전 · 근접하면 사격 준비 ready 로 올렸다가 3초 뒤 내림
 *   → 조준 aim(조준 진행도만큼) · 달리기 port(받들어총 등) · 웅크림 crouch(더하기). 서 있거나 앉아 멈추면 다리도 자세 다리(stand · kneel 한쪽 무릎).
 * 사건: 발사 반동(더하기) · 노리쇠/펌프(TaCZ 볼팅 중) · 재장전(TaCZ 재장전 시간에 맞춰 재생) · 근접 · 꺼내기.
 * 모든 섞기는 자세 값으로 하고, 매 프레임 팔을 IK 로 풀어 섞는 중간에도 손이 총에서 안 떨어짐.
 * 시선: 총을 올리면 위아래는 가슴(pitchToChest)이 따라가 총구가 시선을 따름.
 */
public final class GunAnim {
    private GunAnim() {}

    /** 한 사람의 재생 상태 */
    static final class State {
        String style; float lastAge = Float.NaN;
        float combat, combatUntil = -1e9F, port, crouch, stand, kneel;
        String ev; float evStart, evRate = 1, evEnd = -1; boolean evHold;
        float shootStart = -1e9F;
        long lastShoot, lastMelee, lastDraw; boolean reloading, bolting;
    }
    private static final Map<LivingEntity, State> STATES = new WeakHashMap<>();
    /** 모델별 이번 프레임 손잡이 회전 (오른 · 왼, 사원수) — 손에 든 총 그리기용 */
    private static final Map<Object, float[][]> TOOL = new WeakHashMap<>();
    /** 다른 동작(의료품 등)이 팔을 잡을 때 지난 총 손잡이 회전을 버림 */
    public static void dropTool(Object model) { TOOL.remove(model); MELEE.remove(model); }
    public static float[] tool(Object model, boolean right) { float[][] t = TOOL.get(model); return t == null ? null : t[right ? 0 : 1]; }
    /** 근접무기 3인칭 관절 동작(MeleeAnim)이 이번 프레임 손잡이 회전을 넣음 — 총 크기 줄임(GUN_SCALE)은 안 씀 */
    private static final Map<Object, Boolean> MELEE = new WeakHashMap<>();
    public static void setTool(Object model, float[][] q) { TOOL.put(model, q); MELEE.put(model, Boolean.TRUE); }
    public static boolean meleeTool(Object model) { return MELEE.containsKey(model); }

    // ---------------------------------------------------------------- 스타일
    /** 종류별 자세 표보다 개머리가 긴 총: 철관 카빈 PK-9 (2차, #282) = 손잡이→개머리 끝 15.13 (geo, 32.2cm × 0.47) × 3인칭 크기 0.75, 소총 표 10.22 */
    static float stockExtra(LivingEntity e) {
        ItemStack main = e.getMainHandItem();
        IGun g = IGun.getIGunOrNull(main);
        if (g == null) return 0;
        ResourceLocation id = g.getGunId(main);
        if ("encroach_gun".equals(id.getNamespace()) && "pk9".equals(id.getPath()))
            return (15.13F * 0.75F - 10.22F) * com.example.encroach.PlayerJointConfig.GUN_SCALE.get().floatValue();
        return 0;
    }

    static String style(LivingEntity e) {
        ItemStack main = e.getMainHandItem();
        IGun g = IGun.getIGunOrNull(main);
        return g == null ? null : of(main, g);
    }
    private static String of(ItemStack st, IGun g) {
        ResourceLocation id = g.getGunId(st);
        String type = TimelessAPI.getCommonGunIndex(id).map(CommonGunIndex::getType).orElse("");
        String name = id.getPath().toLowerCase();
        if ("encroach_gun".equals(id.getNamespace()) && "pk9".equals(name)) return "rifle";   // 철관 카빈: 개머리가 길어 소총 자세(견착 길이)
        if ("encroach_gun".equals(id.getNamespace()) && "javelin".equals(name)) return "javelin";   // 재블린: 두 손이 CLU 양옆 손잡이 (요구 #277)
        if ("encroach_gun".equals(id.getNamespace()) && "pipe_shotgun".equals(name)) return "pistol";   // 사제 파이프 샷건: 권총만 함 → 권총 자세 (요구 #278)
        return switch (type) {
            case "pistol" -> "pistol";
            case "rifle" -> "rifle";
            case "smg" -> "smg";
            case "mg" -> "mg";
            case "sniper" -> "sniper";
            case "dmr" -> "dmr";
            case "shotgun" -> "special";
            case "rpg" -> "launcher";
            default -> {
                if (name.contains("launcher") || name.contains("rocket") || name.contains("rpg")) yield "launcher";
                if (name.contains("shotgun")) yield "special";
                if (name.contains("smg") || name.contains("submachine")) yield "smg";
                if (name.contains("sniper") || name.contains("bolt")) yield "sniper";
                if (name.contains("dmr") || name.contains("marksman")) yield "dmr";
                if (name.contains("lmg") || name.contains("machine_gun") || name.contains("minigun")) yield "mg";
                if (name.contains("pistol") || name.contains("handgun")) yield "pistol";
                yield "rifle";
            }
        };
    }
    // ---------------------------------------------------------------- 자세
    private static float approach(float x, float target, float dt, float ticks) {
        float step = dt / Math.max(0.01F, ticks);
        return x < target ? Math.min(target, x + step) : Math.max(target, x - step);
    }
    private static void start(State st, String ev, float age, boolean hold, float rate) { st.ev = ev; st.evStart = age; st.evHold = hold; st.evEnd = -1; st.evRate = rate; }

    /** PlayerJoints.finish 에서: 총을 들었으면 관절에 자세를 씀. 아니면 아무것도 안 함 */
    public static void pose(LivingEntity e, HumanRig.Skeleton sk, float age, Object model, float headYaw, float headPitch) {
        String style = PlayerJointConfig.GUN_ANIM.get() ? style(e) : null;
        GunPose.Style ps = style == null ? null : GunPose.get(style);
        if (ps == null && style != null) ps = GunPose.get("rifle");
        if (ps == null) { STATES.remove(e); TOOL.remove(model); return; }
        State st = STATES.computeIfAbsent(e, k -> new State());
        float dt = Float.isNaN(st.lastAge) ? 0 : Mth.clamp(age - st.lastAge, 0, 3);
        st.lastAge = age;
        IGunOperator op = IGunOperator.fromLivingEntity(e);
        float blend = Math.max(0.5F, PlayerJointConfig.GUN_BLEND.get().floatValue());

        // ---- 사건 감지: 꺼내기 · 재장전 · 볼팅 · 근접 · 발사
        long sh = op.getSynShootCoolDown(), me = op.getSynMeleeCoolDown(), dr = op.getSynDrawCoolDown();
        boolean newStyle = !style.equals(st.style);
        if (newStyle) {
            st.style = style; st.ev = null; st.lastShoot = sh; st.lastMelee = me; st.lastDraw = dr; st.combat = 0; st.shootStart = -1e9F;
            if (dr > 0) start(st, "draw", age, false, 1);
        }
        ReloadState rs = op.getSynReloadState();
        boolean rel = rs.getStateType() != ReloadState.StateType.NOT_RELOADING;
        if (rel && !st.reloading) {
            GunPose.Event re = ps.events.get("reload");
            float rate = 1;
            if (re != null && !re.loop) {
                long cd = rs.getCountDown();                                     // 남은 시간(ms) → 동작 속도를 TaCZ 재장전 시간에 맞춤
                if (cd > 0 && cd < 20000) rate = Mth.clamp(re.len / Math.max(8F, cd / 50F), 0.6F, 1.8F);
            }
            start(st, "reload", age, true, rate);
        }
        if (!rel && st.reloading && "reload".equals(st.ev) && st.evEnd < 0) st.evEnd = age;
        st.reloading = rel;
        boolean bolt = op.getSynIsBolting();
        if (bolt && !st.bolting && !rel) start(st, "bolt", age, false, 1);
        st.bolting = bolt;
        if (dr > st.lastDraw + 50 && !newStyle) start(st, "draw", age, false, 1);
        if (me > st.lastMelee + 50) { start(st, "melee", age, false, 1); st.combatUntil = age + 60; }
        if (sh > st.lastShoot + 10 && !rel) { st.shootStart = age; st.combatUntil = age + 60; }
        st.lastShoot = sh; st.lastMelee = me; st.lastDraw = dr;
        if (rel || bolt) st.combatUntil = Math.max(st.combatUntil, age + 30);

        // ---- 상태 무게 (부드럽게 다가감)
        float aimW = GunPose.smooth(op.getSynAimingProgress());
        double v = e.getDeltaMovement().horizontalDistanceSqr();
        boolean moving = v > 2.5E-4 || e.walkAnimation.speed() > 0.15F;
        boolean ground = e.onGround() && !e.isInWater() && !e.isPassenger() && !e.isFallFlying() && !e.isSwimming();
        boolean crouch = e.isCrouching(), sprint = e.isSprinting() && !rel && aimW < 0.1F;
        st.combat = approach(st.combat, age < st.combatUntil ? 1 : 0, dt, age < st.combatUntil ? 3 : 12);
        st.port = approach(st.port, sprint ? 1 : 0, dt, sprint ? 4 : 5);
        st.crouch = approach(st.crouch, crouch ? 1 : 0, dt, 4);
        st.stand = approach(st.stand, ground && !moving && !crouch && !sprint ? 1 : 0, dt, 5);
        st.kneel = approach(st.kneel, ground && !moving && crouch ? 1 : 0, dt, 5);

        // ---- 자세 값 섞기
        float[] P = GunPose.lerp(ps.low, ps.ready, GunPose.smooth(st.combat));
        P = GunPose.lerp(P, ps.aim, aimW);
        P = GunPose.lerp(P, ps.port, GunPose.smooth(st.port) * (1 - aimW));
        GunPose.addTo(P, ps.crouch, GunPose.smooth(st.crouch));
        // 숨쉬기 · 걸음 흔들림 · 달릴 때 빈 팔 흔들기
        float br = (float) Math.sin(age * Math.PI * 2 / 80);
        P[3] += 1.0F * br * (1 - 0.7F * aimW); P[10] += 0.15F * br * (1 - aimW);
        float wp = e.walkAnimation.position(), ws = Math.min(1, e.walkAnimation.speed());
        if (moving) { P[10] += 0.3F * (float) Math.sin(wp * 0.6662F * 2) * ws * (1 - 0.6F * aimW); P[0] += 1.5F * ws * (1 - aimW); }
        if (P[15] > 0.5F) { P[18] += -2.6F * (float) Math.cos(wp * 0.6662F) * ws * GunPose.smooth(st.port); P[17] += 0.6F * (float) Math.sin(wp * 0.6662F * 2) * ws; }
        // 사건 (절대 자세: 무게만큼 섞음)
        if (st.ev != null) {
            GunPose.Event ev = ps.events.get(st.ev);
            if (ev == null) st.ev = null;
            else {
                float t = (age - st.evStart) * st.evRate, L = ev.len;
                float w = GunPose.smooth((age - st.evStart) / Math.max(1, blend * 0.75F));
                if ("draw".equals(st.ev)) w = 1 - GunPose.smooth((t - (L - blend)) / blend);
                else if (st.evHold) { if (st.evEnd >= 0) w = Math.min(w, 1 - GunPose.smooth((age - st.evEnd) / blend)); }
                else w = Math.min(w, GunPose.smooth((L - t) / blend));
                boolean done = st.evHold ? (st.evEnd >= 0 && age - st.evEnd > blend) : t > L;
                if (done) st.ev = null;
                else if (w > 0) P = GunPose.lerp(P, ev.at(st.evHold && !ev.loop ? Math.min(t, L) : t), w);
            }
        }
        // 발사 반동 (더하기)
        GunPose.Event se = ps.events.get("shoot");
        if (se != null && age - st.shootStart <= se.len) GunPose.addTo(P, se.at(age - st.shootStart), 1);
        // 다리: 서 있거나 앉아 멈추면 자세 다리 (움직이면 바닐라 걸음)
        float legW = GunPose.smooth(Math.max(st.stand, st.kneel));
        if (legW > 0) {
            float kn = st.kneel / Math.max(1e-4F, st.stand + st.kneel);
            float[] lg = GunPose.lerp(ps.legStand, ps.legKneel, GunPose.smooth(kn));
            System.arraycopy(lg, 19, P, 19, 8);
            for (int i = 27; i < 30; i++) P[i] = lg[i] * legW;
        } else for (int i = 27; i < 30; i++) P[i] = 0;

        GunPose.apply(sk, P, legW, stockExtra(e));

        // ---- 시선: 총을 올리면 가슴이 위아래를 따라감
        float raised = Math.max(aimW, GunPose.smooth(st.combat));
        float kc = raised * PlayerJointConfig.GUN_PITCH_CHEST.get().floatValue();
        if (kc > 0) sk.addWorld(HumanRig.CHEST, headPitch * kc, headYaw * 0.5F * raised, 0);
        sk.addWorld(HumanRig.HEAD, headPitch * (1 - kc), headYaw * (1 - 0.5F * raised), 0);

        TOOL.put(model, new float[][]{sk.quat(HumanRig.TOOL_R), sk.quat(HumanRig.TOOL_L)}); MELEE.remove(model);
    }
}
