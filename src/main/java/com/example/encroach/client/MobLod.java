package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.PlayerJointConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.joml.Vector3f;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/**
 * 잠식 몹 세부 줄이기 (요구 #251).
 * 몹이 여럿 모이면 프레임이 떨어지던 원인: 잠식 몹 모델은 큐브가 100~400개(바닐라 좀비 ~6개)이고,
 * 셰이더(Iris) 를 쓰면 그림자용으로 한 번 더 그려서 몹 하나가 좀비 수십 마리 몫.
 * 1) 모델 정의를 만들 때(split) 부위마다 작은 큐브(큰 두 변의 넓이 1 · 4 · 9px² 이하 — 이빨 · 상처 조각 · 촉수 마디 등)를
 *    같은 자리의 자식 부위 encroach_lod1 · lod4 · lod9 로 옮김 — 모양 · 애니메이션은 그대로(자식은 위치 · 회전 0).
 *    화면에서 약 3×3 픽셀보다 작아지는 거리부터 건너뜀: 넓이 1 → 가까운 거리 ×1, 4 → ×2, 9 → ×3.
 * 2) 그릴 때 거리 · 그림자 여부 · 몰린 수로 단계를 정해 그 자식 부위만 skipDraw (Sodium 빠른 경로도 존중함).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class MobLod {
    private MobLod() {}
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    static final String PREFIX = "encroach_lod";
    static final int[] LEVELS = {1, 4, 9};

    // ---------------------------------------------------------------- 1) 정의 나누기
    private static Field F_MESH, F_PCUBES, F_PCHILD, F_DIM, F_MCHILD;
    private static boolean reflectOk = true;
    static {
        try {
            F_MESH = LayerDefinition.class.getDeclaredField("mesh"); F_MESH.setAccessible(true);
            F_PCUBES = PartDefinition.class.getDeclaredField("cubes"); F_PCUBES.setAccessible(true);
            F_PCHILD = PartDefinition.class.getDeclaredField("children"); F_PCHILD.setAccessible(true);
            F_DIM = CubeDefinition.class.getDeclaredField("dimensions"); F_DIM.setAccessible(true);
            F_MCHILD = ModelPart.class.getDeclaredField("children"); F_MCHILD.setAccessible(true);
        } catch (Throwable t) { reflectOk = false; LOG.warn("[잠식] 몹 세부 줄이기 끔 (필드 못 찾음): {}", t.toString()); }
    }

    public static Supplier<LayerDefinition> split(Supplier<LayerDefinition> s) {
        return () -> {
            LayerDefinition def = s.get();
            if (!reflectOk) return def;
            try {
                MeshDefinition mesh = (MeshDefinition) F_MESH.get(def);
                splitPart(mesh.getRoot());
            } catch (Throwable t) { LOG.warn("[잠식] 몹 세부 나누기 실패: {}", t.toString()); }
            return def;
        };
    }

    @SuppressWarnings("unchecked")
    private static void splitPart(PartDefinition p) throws Exception {
        Map<String, PartDefinition> ch = (Map<String, PartDefinition>) F_PCHILD.get(p);
        for (Map.Entry<String, PartDefinition> e : new ArrayList<>(ch.entrySet()))
            if (!e.getKey().startsWith(PREFIX)) splitPart(e.getValue());
        List<CubeDefinition> cubes = (List<CubeDefinition>) F_PCUBES.get(p);
        if (cubes.isEmpty()) return;
        List<CubeDefinition> keep = new ArrayList<>();
        List<List<CubeDefinition>> bins = new ArrayList<>();
        for (int i = 0; i < LEVELS.length; i++) bins.add(new ArrayList<>());
        for (CubeDefinition c : cubes) {
            Vector3f d = (Vector3f) F_DIM.get(c);
            float x = Math.abs(d.x), y = Math.abs(d.y), z = Math.abs(d.z);
            float m = Math.max(x * y, Math.max(y * z, x * z));      // 가장 큰 면 넓이
            int b = -1;
            for (int i = 0; i < LEVELS.length; i++) if (m <= LEVELS[i] + 0.01f) { b = i; break; }
            if (b < 0) keep.add(c); else bins.get(b).add(c);
        }
        if (keep.size() == cubes.size()) return;
        F_PCUBES.set(p, List.copyOf(keep));
        for (int i = 0; i < LEVELS.length; i++) {
            if (bins.get(i).isEmpty()) continue;
            PartDefinition c = p.addOrReplaceChild(PREFIX + LEVELS[i], CubeListBuilder.create(), PartPose.ZERO);
            F_PCUBES.set(c, List.copyOf(bins.get(i)));
        }
    }

    // ---------------------------------------------------------------- 2) 그릴 때 단계
    private record Lod(ModelPart part, int size) {}
    private static final Map<ModelPart, Lod[]> INFO = new WeakHashMap<>();
    private static final Map<Class<?>, Field> ROOT_FIELD = new IdentityHashMap<>();
    private static Lod[] active;
    private static int seen, lastSeen;

    private static Method irisGet, irisShadow; private static boolean irisTried;
    static boolean shadowPass() {
        if (!irisTried) {
            irisTried = true;
            try {
                Class<?> c = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                irisGet = c.getMethod("getInstance"); irisShadow = c.getMethod("isRenderingShadowPass");
            } catch (Throwable ignored) { irisGet = null; }
        }
        if (irisGet == null) return false;
        try { return (boolean) irisShadow.invoke(irisGet.invoke(null)); } catch (Throwable t) { return false; }
    }

    private static ModelPart root(EntityModel<?> m) {
        if (m instanceof HierarchicalModel<?> h) return h.root();
        Field f = ROOT_FIELD.computeIfAbsent(m.getClass(), k -> {
            for (Class<?> c = k; c != null && c != Object.class; c = c.getSuperclass()) {
                try { Field r = c.getDeclaredField("root"); if (r.getType() == ModelPart.class) { r.setAccessible(true); return r; } } catch (NoSuchFieldException ignored) {}
            }
            return null;
        });
        try { return f == null ? null : (ModelPart) f.get(m); } catch (Throwable t) { return null; }
    }

    @SuppressWarnings("unchecked")
    private static void collect(ModelPart p, List<Lod> out) throws Exception {
        for (Map.Entry<String, ModelPart> e : ((Map<String, ModelPart>) F_MCHILD.get(p)).entrySet()) {
            String k = e.getKey();
            if (k.startsWith(PREFIX)) {
                try { out.add(new Lod(e.getValue(), Integer.parseInt(k.substring(PREFIX.length())))); } catch (NumberFormatException ignored) {}
            } else collect(e.getValue(), out);
        }
    }

    private static Lod[] info(ModelPart root) {
        return INFO.computeIfAbsent(root, r -> {
            List<Lod> l = new ArrayList<>();
            try { collect(r, l); } catch (Throwable ignored) {}
            return l.toArray(new Lod[0]);
        });
    }

    @SubscribeEvent
    public static void frame(RenderFrameEvent.Pre e) { lastSeen = seen; seen = 0; }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void pre(RenderLivingEvent.Pre<?, ?> e) {
        restore();
        if (e.isCanceled() || !PlayerJointConfig.MOB_LOD.get()) return;
        LivingEntity en = e.getEntity();
        if (en instanceof net.minecraft.world.entity.player.Player) return;
        boolean shadow = shadowPass();
        Minecraft mc = Minecraft.getInstance();
        if (!shadow && mc.screen != null && en.level().getEntity(en.getId()) != en) return;   // 화면(GUI) 속 미리보기 몹은 그대로
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        double d = Math.sqrt(en.distanceToSqr(cam));
        // 셰이더 그림자: 먼 몹(바닐라 포함)은 그림자 생략 — 그림자 패스가 몹을 한 번 더 그려서 가장 무거움
        if (shadow && d > PlayerJointConfig.MOB_LOD_SHADOW_MAX.get()) { e.setCanceled(true); return; }
        if (!reflectOk || !EncroachMod.MOD_ID.equals(BuiltInRegistries.ENTITY_TYPE.getKey(en.getType()).getNamespace())) return;
        if (!shadow) seen++;
        ModelPart r = root(e.getRenderer().getModel());
        if (r == null) return;
        Lod[] l = info(r);
        if (l.length == 0) return;
        int crowd = PlayerJointConfig.MOB_LOD_CROWD.get();
        if (lastSeen > crowd) d *= 1.0 + Math.min(1.0, (lastSeen - crowd) / 12.0);
        double near = shadow ? PlayerJointConfig.MOB_LOD_SHADOW.get() : PlayerJointConfig.MOB_LOD_NEAR.get();
        int t = d < near ? 0 : d < near * 2 ? 1 : d < near * 3 ? 4 : 9;
        if (t == 0) return;
        for (Lod x : l) x.part.skipDraw = x.size <= t;
        active = l;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void post(RenderLivingEvent.Post<?, ?> e) { restore(); }

    private static void restore() {
        if (active == null) return;
        for (Lod x : active) x.part.skipDraw = false;
        active = null;
    }
}
