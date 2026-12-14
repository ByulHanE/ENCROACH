package com.example.encroach.ai;

import com.example.encroach.AiConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** 2-4 J debug_ai: 머리 위 '상태 · 대상 · 위협 점수 · 남은 고정' (클라이언트가 그림 — 이름표 아님), 시야 원뿔 · 경로 입자, 켠 동안만 디스폰 안 함 / /encroach ai 기록 */
public final class AiDebug {
    private AiDebug() {}

    static final String ORIG = "encroach_dbg_persist";                                      // 켜기 전 '디스폰 안 함' 원래 값 (저장돼도 되돌릴 수 있게)
    static java.lang.reflect.Field persistField;

    /** Mob.persistenceRequired 를 그대로 바꿈 (이름표 · setPersistenceRequired 는 되돌릴 수 없어서) */
    static void setPersist(Mob m, boolean v) {
        try {
            if (persistField == null) { persistField = Mob.class.getDeclaredField("persistenceRequired"); persistField.setAccessible(true); }
            persistField.setBoolean(m, v);
        } catch (ReflectiveOperationException | RuntimeException ignored) {}
    }
    /** debug_ai 를 끈 뒤 (또는 끈 채로 다시 불러온 몹): 원래 값으로 */
    static void restore(Mob m, AiMind d) {
        var pd = m.getPersistentData();
        if (pd.contains(ORIG)) { setPersist(m, pd.getBoolean(ORIG)); pd.remove(ORIG); }
        if (d != null) d.debugNamed = false;
    }

    static void tick(Mob m, AiMind d, long now) {
        if (!AiConfig.DEBUG_AI.get()) { if (d.debugNamed || m.getPersistentData().contains(ORIG)) restore(m, d); return; }
        if (!d.debugNamed) {                                                                 // 켜 둔 동안만 디스폰 안 함 (이름표는 붙이지 않음)
            if (!m.getPersistentData().contains(ORIG)) m.getPersistentData().putBoolean(ORIG, m.isPersistenceRequired());
            setPersist(m, true);
            d.debugNamed = true;
        }
        if ((m.tickCount + m.getId()) % 10 != 0) return;
        LivingEntity t = m.getTarget();
        long cd = Math.max(0, d.lockUntil - now);
        String s = d.state.name() + " · " + (t == null ? "-" : t.getName().getString()) + " · " + (t == null ? "0" : String.format("%.1f", EncroachAi.threat(m, t)))
                + " · 고정 " + cd + "t" + (now < d.stunUntil ? " · 경직" : "") + (now < d.legUntil ? " · 절뚝" : "") + (now < d.armUntil ? " · 팔" : "") + (d.debugExtra == null ? "" : " · " + d.debugExtra);
        if (m.level() instanceof ServerLevel sl0) {                                          // 머리 위 글자: 32칸 안 관리자(권한 2)에게만 보냄 (클라가 그림)
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            tag.putString("k", "ai"); tag.putInt("id", m.getId()); tag.putString("txt", s); tag.putInt("ticks", 25);
            for (var p : sl0.players()) if (p.distanceToSqr(m) < 32 * 32 && p.hasPermissions(2))
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, new com.example.encroach.network.MobPayloads.Data(tag));
        }
        if (!(m.level() instanceof ServerLevel sl) || (m.tickCount + m.getId()) % 20 != 0) return;
        // 시야 원뿔 (±시야각, 4칸)
        double half = Math.toRadians(AiConfig.SIGHT_HALF_ANGLE.get());
        float yaw = m.getYHeadRot() * Mth.DEG_TO_RAD;
        for (int side = -1; side <= 1; side += 2) {
            double a = yaw + side * half;
            for (int k = 1; k <= 8; k++) {
                double r = k * 0.5;
                sl.sendParticles(ParticleTypes.END_ROD, m.getX() - Math.sin(a) * r, m.getEyeY(), m.getZ() + Math.cos(a) * r, 1, 0, 0, 0, 0);
            }
        }
        // 경로 선
        Path p = m.getNavigation().getPath();
        if (p != null) for (int i = p.getNextNodeIndex(); i < Math.min(p.getNodeCount(), p.getNextNodeIndex() + 20); i++) {
            Node n = p.getNode(i);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, n.x + 0.5, n.y + 0.2, n.z + 0.5, 1, 0, 0, 0, 0);
        }
    }

    /** /encroach ai — 바라보는(또는 가장 가까운) 감염체의 최근 20번 상태 전환과 이유 */
    public static List<Component> report(Entity e) {
        List<Component> out = new java.util.ArrayList<>();
        if (!(e instanceof Mob m) || !EncroachAi.infected(m)) { out.add(Component.literal("감염체가 아님")); return out; }
        AiMind d = EncroachAi.mind(m);
        LivingEntity t = m.getTarget();
        out.add(Component.literal("§6[" + EncroachAi.id(m) + " #" + m.getId() + "] §f상태 " + d.state.name() + " (" + d.state.ko + ") · 대상 " + (t == null ? "-" : t.getName().getString())
                + " · 잠식 단계 " + EncroachAi.stage() + " · 기억 " + d.memory.size()));
        if (d.history.isEmpty()) out.add(Component.literal("  (기록 없음)"));
        for (String h : d.history) out.add(Component.literal("  " + h));
        return out;
    }
}
