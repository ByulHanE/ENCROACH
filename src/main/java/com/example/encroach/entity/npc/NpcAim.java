package com.example.encroach.entity.npc;

import com.example.encroach.EncroachMod;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * NPC 사격 명중률. 총마다 기본 조준 오차·유효 사거리·연사 반동을 두고, 거리·이동·연사·부착물·숙련도로 보정.
 * TaCZ 자체 탄 퍼짐은 NPC 가 '정조준' 상태로 쏘게 해서(총 데이터의 aim 값, 거의 0) 여기 수치가 실제 명중률을 정함.
 * 단, 산탄총 산탄 퍼짐(총 데이터)은 그대로 적용됨.
 *
 *  최종 오차(도) = 기본 × 거리 보정 × 이동 보정 × 표적 이동 보정 × 숙련도 × 부착물 + 연사 반동 누적,
 *                 그리고 분대 전술(위협 사격은 일부러 크게, 정밀 사격은 작게) 배율을 곱함.
 */
public final class NpcAim {
    /** base: 가만히 선 숙련 사수의 기본 오차(도), range: 이 거리까지는 오차가 늘지 않음, recoil: 연사 한 발마다 늘어나는 오차 */
    record Stat(float base, float range, float recoil, boolean precision) {}

    private static final Map<String, Stat> GUNS = new HashMap<>();
    private static void g(String id, float base, float range, float recoil) { GUNS.put("tacz:" + id, new Stat(base, range, recoil, false)); }
    private static void p(String id, float base, float range, float recoil) { GUNS.put("tacz:" + id, new Stat(base, range, recoil, true)); }
    static {
        // 권총: 가깝게는 정확, 멀어지면 급격히 흔들림
        g("glock_17", 1.4F, 16, 0.35F); g("p320", 1.3F, 17, 0.35F); g("m9a4", 1.35F, 16, 0.35F);
        g("m1911", 1.3F, 16, 0.5F); g("cz75", 1.35F, 16, 0.35F); g("rhino357", 1.1F, 22, 0.9F);
        // 기관단총: 반동 작고 사거리 중간
        g("hk_mp5a5", 1.1F, 24, 0.18F); g("hk_mp7a1", 1.0F, 26, 0.18F); g("ump45", 1.15F, 22, 0.22F); g("vector45", 1.1F, 20, 0.15F);
        // 산탄총: 조준 오차는 작게 (산탄 퍼짐은 총 데이터가 따로), 사거리 짧음
        g("m870", 0.8F, 10, 0.6F); g("m1014", 0.9F, 10, 0.5F); g("spas_12", 0.8F, 11, 0.6F); g("aa12", 1.0F, 9, 0.4F);
        // 소총: 중장거리 기준
        g("hk416d", 0.9F, 45, 0.22F); g("mk18", 1.0F, 38, 0.22F); g("scar_l", 0.9F, 45, 0.26F); g("g36k", 0.95F, 42, 0.2F);
        g("mcx_spear_lt", 0.85F, 48, 0.3F); g("m16a4", 0.8F, 50, 0.18F); g("m4a1", 0.95F, 42, 0.22F); g("ak47", 1.1F, 40, 0.32F);
        // 지정사수·저격: 멀리서 정확, 가까이서 급히 쏘면 부정확(정밀 화기)
        p("mk14", 0.4F, 70, 0.6F); p("scar_h", 0.55F, 55, 0.4F); p("ai_awp", 0.12F, 120, 0.0F);
        // 경기관총: 퍼짐은 크지만 연사 반동이 작아 제압용
        g("m249", 1.3F, 40, 0.12F);
        // 모드 총 (12/12): 녹슨 바퀴 저격수의 사제 볼트액션 PR-7 — 멀리서 정확 (이전엔 기본값이라 80칸에서 2m 넘게 빗나감)
        GUNS.put("encroach_gun:pr7", new Stat(0.16F, 110, 0.0F, true));
    }
    private static final Stat DEFAULT = new Stat(1.0F, 30, 0.3F, false);

    /** 역할별 숙련도 (작을수록 정확): ACR 은 정예, 경찰은 사격 훈련이 적음, 무장 시민은 서툶 */
    static float skill(PmcEntity m) {
        return switch (m.role) {
            case SNIPER -> 0.8F;
            case WHEEL_SNIPER -> 1.0F;                                       // 녹슨 바퀴 저격수 (12/12): 사제 저격총이지만 숙련
            case RIFLEMAN, SHOTGUNNER, PURIFIER -> 1.0F;
            case SOLDIER -> 1.1F;
            case SOLDIER_MG -> 1.15F;
            case POLICE_RIOT -> 1.2F;
            case POLICE -> 1.3F;
            default -> 1.8F;                                                  // 시민·상인
        };
    }

    /** tactical: 분대 전술이 바라는 오차 (2.0 = 보통, 9 = 일부러 빗맞힘, 0.8 = 정밀) */
    static float spread(PmcEntity m, LivingEntity t, float tactical) {
        ItemStack gun = m.getMainHandItem();
        String id = gunId(gun);
        Stat s = GUNS.getOrDefault(id, DEFAULT);
        double d = m.distanceTo(t);
        float e = s.base();
        if (d > s.range()) e *= 1.0F + (float) ((d - s.range()) / s.range()) * 1.2F;          // 유효 사거리 밖
        if (s.precision() && d < 10) e *= 6.0F;                                                // 저격총을 코앞에서 급히
        // 부착물
        float recoil = s.recoil();
        String scope = attach(gun, "SCOPE"), grip = attach(gun, "GRIP"), laser = attach(gun, "LASER"), muzzle = attach(gun, "MUZZLE");
        if (!scope.isEmpty()) e *= scope.contains("sight") ? 0.9F : d > 20 ? 0.7F : 1.0F;    // 도트는 조금, 배율 조준경은 멀리서 크게
        if (!laser.isEmpty()) e *= 0.92F;
        if (!grip.isEmpty()) recoil *= 0.7F;
        if (muzzle.contains("brake") || muzzle.contains("compensator")) recoil *= 0.8F;
        // 이동
        double mv = m.getDeltaMovement().horizontalDistance();
        if (mv > 0.05) e *= 1.35F;                                                              // 쏘는 쪽이 움직이는 중
        double tv = Math.sqrt((t.getX() - t.xo) * (t.getX() - t.xo) + (t.getZ() - t.zo) * (t.getZ() - t.zo));
        if (tv > 0.08) e *= 1.0F + (float) Math.min(tv * 3.0, s.precision() ? 1.6 : 1.0);     // 표적이 뛰는 중 (저격총은 앞질러 겨누지만 뛰면 더 어려움)
        e *= skill(m);
        // 연사 누적 반동 (멈추면 0.6초 뒤 회복)
        if (m.tickCount - m.lastShotTick > 12) m.shotsInRow = 0;
        e += Math.min(m.shotsInRow, 8) * recoil;
        // 분대 전술 배율
        return e * Math.max(0.5F, Math.min(5.0F, tactical / 2.0F));
    }

    /** 탄도 보정 (12/12): TaCZ 탄은 중력으로 떨어지므로(PR-7: 80칸에서 1.4칸) 떨어질 만큼 위를 겨눔. 저격수는 뛰는 표적을 앞질러 겨눔.
     *  탄 속도 · 중력 · 공기 저항은 총 데이터 그대로 (없으면 속도 15칸/틱 · 중력 0.05). aim = 맞히려는 곳 → 실제로 겨눌 곳 */
    static net.minecraft.world.phys.Vec3 ballistic(PmcEntity m, LivingEntity t, net.minecraft.world.phys.Vec3 eye, net.minecraft.world.phys.Vec3 aim) {
        float speed = 15F, grav = 0.05F, fric = 0.01F;
        if (EncroachMod.TACZ) try {
            ItemStack s = m.getMainHandItem();
            var g = com.tacz.guns.api.item.IGun.getIGunOrNull(s);
            if (g != null) {
                var idx = com.tacz.guns.api.TimelessAPI.getCommonGunIndex(g.getGunId(s));
                if (idx.isPresent()) { var b = idx.get().getGunData().getBulletData(); speed = Math.max(1F, b.getSpeed() / 20F); grav = b.getGravity(); fric = b.getFriction(); }
            }
        } catch (Throwable ignored) {}
        boolean lead = m.role == PmcEntity.Role.SNIPER || m.role == PmcEntity.Role.WHEEL_SNIPER;
        net.minecraft.world.phys.Vec3 target = aim;
        double raise = 0;
        for (int it = 0; it < 4; it++) {
            net.minecraft.world.phys.Vec3 to = target.subtract(eye);
            double horiz = Math.sqrt(to.x * to.x + to.z * to.z), dy = to.y + raise, len = Math.sqrt(horiz * horiz + dy * dy);
            if (len < 1e-3 || horiz < 1) return aim;
            double vh = speed * horiz / len, vy = speed * dy / len, x = 0, y = 0, px = 0, py = 0; int n = 0;
            do { px = x; py = y; x += vh; y += vy; vh *= 1 - fric; vy = vy * (1 - fric) - grav; n++; } while (x < horiz && n < 200);
            double yAt = py + (y - py) * ((horiz - px) / Math.max(1e-6, x - px));     // 표적 거리에서의 탄 높이 (눈 기준)
            raise += to.y - yAt;                                                      // 떨어진 만큼 더 올림
            if (lead && it == 0) target = aim.add((t.getX() - t.xo) * n, 0, (t.getZ() - t.zo) * n);   // 날아가는 동안 표적이 갈 곳
        }
        return target.add(0, raise, 0);
    }

    static String gunId(ItemStack s) {
        if (!EncroachMod.TACZ) return "";
        try {
            var g = com.tacz.guns.api.item.IGun.getIGunOrNull(s);
            return g == null ? "" : g.getGunId(s).toString();
        } catch (Throwable ex) { return ""; }
    }

    static String attach(ItemStack s, String type) {
        if (!EncroachMod.TACZ) return "";
        try {
            var g = com.tacz.guns.api.item.IGun.getIGunOrNull(s);
            if (g == null) return "";
            var id = g.getAttachmentId(s, com.tacz.guns.api.item.attachment.AttachmentType.valueOf(type));
            return id == null || id.getPath().equals("empty") ? "" : id.getPath();
        } catch (Throwable ex) { return ""; }
    }

    private NpcAim() {}
}
