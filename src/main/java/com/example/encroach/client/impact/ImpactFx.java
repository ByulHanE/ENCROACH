package com.example.encroach.client.impact;

import com.example.encroach.EncroachMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 피탄 효과 · 소리 (요구 #245, 클라) — 서버가 보낸 "총알이 블록에 맞음"(ImpactPayloads.Hit)을 받아 규칙(ImpactRules)대로
 * 재질별 입자(ImpactParticles) · 소리(encroach:ib.*)를 냄. 근처를 스쳐 가는 남의 총알은 휙 · 딱 소리(whizz).
 * 총 종류(category)는 TaCZ 총 색인 종류(pistol · rifle · sniper · mg …).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class ImpactFx {
    private ImpactFx() {}

    /** 최근 서버가 알려 준 피탄 자리 (클라 대체 감지와 겹치지 않게) */
    private static final java.util.ArrayDeque<double[]> RECENT = new java.util.ArrayDeque<>();
    public static void receive(CompoundTag t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) { RECENT.addLast(new double[]{t.getDouble("x"), t.getDouble("y"), t.getDouble("z"), mc.level.getGameTime()}); while (RECENT.size() > 64) RECENT.removeFirst(); }
        ClientLevel level = mc.level;
        if (level == null) return;
        ImpactRules.load();
        Vec3 p = new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z"));
        Direction face = Direction.from3DDataValue(t.getByte("face"));
        BlockState st = Block.stateById(t.getInt("state"));
        String ammo = t.contains("ammo") ? t.getString("ammo") : null;
        String cat = category(t.contains("gun") ? t.getString("gun") : null);
        BlockPos bp = BlockPos.containing(p.subtract(face.getStepX() * 0.01, face.getStepY() * 0.01, face.getStepZ() * 0.01));
        ImpactRules.Rule pr = ImpactRules.pick(ImpactRules.particles, st, ammo, cat);
        if (pr != null && !pr.ignore) particles(level, p, face, st, bp, pr.hit != null ? pr.hit : pr.brk);
        ImpactRules.Rule sr = ImpactRules.pick(ImpactRules.sounds, st, ammo, cat);
        if (sr != null && !sr.ignore) sounds(level, p, sr.hit != null ? sr.hit : sr.brk);
    }

    static String category(String gun) {
        if (gun == null || !EncroachMod.TACZ) return null;
        try { return com.tacz.guns.api.TimelessAPI.getCommonGunIndex(ResourceLocation.parse(gun)).map(i -> i.getType()).orElse(null); }
        catch (Throwable e) { return null; }
    }

    // ---------------------------------------------------------------- 소리
    static void sounds(ClientLevel level, Vec3 p, JsonArray list) {
        if (list == null) return;
        for (JsonElement el : list) play(level, p, el.getAsJsonObject(), 1);
    }
    static void play(ClientLevel level, Vec3 p, JsonObject s, float gain) {
        ResourceLocation id = ResourceLocation.parse(s.get("sound").getAsString());
        float vol = (s.has("volume") ? s.get("volume").getAsFloat() : 1) * gain;
        SoundEvent ev = s.has("range") ? SoundEvent.createFixedRangeEvent(id, s.get("range").getAsFloat()) : SoundEvent.createVariableRangeEvent(id);
        level.playLocalSound(p.x, p.y, p.z, ev, SoundSource.PLAYERS, vol, 0.92F + level.random.nextFloat() * 0.16F, false);
    }

    // ---------------------------------------------------------------- 입자
    static void particles(ClientLevel level, Vec3 p, Direction face, BlockState hit, BlockPos bp, JsonArray list) {
        if (list == null) return;
        RandomSource r = level.random;
        Vec3 n = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
        Vec3 at = p.add(n.scale(0.02));
        for (JsonElement el : list) {
            JsonObject o = el.getAsJsonObject();
            String[] a = o.get("particle").getAsString().trim().split("\\s+");
            int count = o.has("count") ? o.get("count").getAsInt() : 1;
            float speed = o.has("speed") ? o.get("speed").getAsFloat() : 1;
            String kind = a[0];
            BlockState st = hit;
            int ai = 1;
            if (a.length > 1 && (a[1].equals("%s") || a[1].contains(":"))) {
                if (!a[1].equals("%s")) st = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(a[1])).defaultBlockState();
                ai = 2;
            }
            float f1 = num(a, ai, 1), f2 = num(a, ai + 1, 25);
            int rgb = ImpactParticles.color(level, st, bp);
            for (int i = 0; i < count; i++) {
                Vec3 v = spread(n, r, kind);
                if (kind.equals("minecraft:block")) {
                    Vec3 vv = v.scale(0.18 * speed);
                    level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), at.x, at.y, at.z, vv.x, vv.y + 0.05, vv.z);
                    continue;
                }
                String name = kind.startsWith("encroach:ib_") ? kind.substring("encroach:ib_".length()) : null;
                SpriteSet s = name == null ? null : ImpactParticles.SPRITES.get(name);
                if (s == null) continue;
                switch (name) {
                    case "dust_cloud", "dirt_dust", "dust_snow", "sand_dust_cloud" -> {
                        Vec3 vv = v.scale(0.035 * speed);
                        int c = name.equals("dust_cloud") || name.equals("sand_dust_cloud") ? rgb : 0xFFFFFF;
                        ImpactParticles.add(new ImpactParticles.Cloud(level, at.x, at.y, at.z, vv.x, vv.y, vv.z, s, f1, (int) f2, c, name.equals("dust_snow") ? 0.85F : 0.7F));
                    }
                    case "debris", "wood_log", "wood_planks", "glass_shard", "fabric", "leaf" -> {
                        Vec3 vv = v.scale(0.16 * speed);
                        boolean light = name.equals("fabric") || name.equals("leaf");
                        float sc = name.equals("glass_shard") ? f1 * 0.35F : (a.length > ai ? f1 : 1) * 1.6F;
                        ImpactParticles.add(new ImpactParticles.Chunk(level, at.x, at.y, at.z, vv.x, vv.y + 0.08, vv.z, s, sc, rgb, light, !name.equals("glass_shard")));
                    }
                    case "metal_spark" -> {
                        Vec3 vv = v.scale(0.3 * speed);
                        ImpactParticles.add(new ImpactParticles.Spark(level, at.x, at.y, at.z, vv.x, vv.y + 0.05, vv.z, s));
                    }
                    case "flash_impact" -> ImpactParticles.add(new ImpactParticles.Flash(level, at.x, at.y, at.z, s, f1, (int) f2, rgb));
                    case "explosion_smoke" -> {
                        Vec3 vv = v.scale(0.03 * speed);
                        ImpactParticles.add(new ImpactParticles.Smoke(level, at.x, at.y, at.z, vv.x, vv.y, vv.z, s, a.length > 1 ? num(a, 1, 1) : 1));
                    }
                    default -> { }
                }
            }
        }
    }
    private static float num(String[] a, int i, float def) {
        if (i >= a.length) return def;
        try { return Float.parseFloat(a[i]); } catch (NumberFormatException e) { return def; }
    }
    /** 맞은 면에서 튀어나오는 방향 (면 방향 + 반구 흩어짐) */
    private static Vec3 spread(Vec3 n, RandomSource r, String kind) {
        double k = kind.contains("spark") ? 1.1 : kind.contains("cloud") || kind.contains("dust") ? 0.9 : 0.8;
        Vec3 v = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).normalize().scale(k);
        if (v.dot(n) < 0) v = v.subtract(n.scale(2 * v.dot(n)));
        return n.add(v).normalize();
    }

    // ---------------------------------------------------------------- 클라 대체 감지: 총알이 사라진 자리에 블록이 있으면 피탄
    // (서버 알림이 안 오는 경우 — 다른 모드가 총알 충돌을 가로챌 때 · 서버에 잠식이 없을 때)
    private static final Map<Integer, double[]> LAST = new java.util.HashMap<>();
    private static void fallback(Minecraft mc) {
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (Entity en : mc.level.entitiesForRendering()) {
            if (!(en instanceof com.tacz.guns.entity.EntityKineticBullet b)) continue;
            seen.add(en.getId());
            Vec3 v = en.getDeltaMovement();
            LAST.put(en.getId(), new double[]{en.getX(), en.getY(), en.getZ(), v.x, v.y, v.z,
                    b.getAmmoId() == null ? 0 : 1});
            AMMO.put(en.getId(), new String[]{b.getAmmoId() == null ? null : b.getAmmoId().toString(), b.getGunId() == null ? null : b.getGunId().toString()});
        }
        long now = mc.level.getGameTime();
        var it = LAST.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            if (seen.contains(en.getKey())) continue;
            double[] d = en.getValue();
            String[] am = AMMO.remove(en.getKey());
            it.remove();
            Vec3 from = new Vec3(d[0], d[1], d[2]), vel = new Vec3(d[3], d[4], d[5]);
            if (vel.lengthSqr() < 1e-4 || from.distanceToSqr(mc.player.position()) > 96 * 96) continue;
            Vec3 to = from.add(vel.scale(1.5));
            var hit = mc.level.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) continue;
            Vec3 p = hit.getLocation();
            boolean dup = false;
            for (double[] r : RECENT) if (now - r[3] < 10 && (r[0] - p.x) * (r[0] - p.x) + (r[1] - p.y) * (r[1] - p.y) + (r[2] - p.z) * (r[2] - p.z) < 2.25) { dup = true; break; }
            if (dup) continue;
            CompoundTag t = new CompoundTag();
            t.putDouble("x", p.x); t.putDouble("y", p.y); t.putDouble("z", p.z);
            t.putByte("face", (byte) hit.getDirection().get3DDataValue());
            t.putInt("state", Block.getId(mc.level.getBlockState(hit.getBlockPos())));
            if (am != null && am[0] != null) t.putString("ammo", am[0]);
            if (am != null && am[1] != null) t.putString("gun", am[1]);
            receive(t);
        }
    }
    private static final Map<Integer, String[]> AMMO = new java.util.HashMap<>();

    // ---------------------------------------------------------------- 스쳐 가는 총알 (휙 · 딱)
    private static final Map<Entity, Boolean> PASSED = new WeakHashMap<>();
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !EncroachMod.TACZ) { LAST.clear(); AMMO.clear(); return; }
        if (mc.isPaused()) return;
        ImpactRules.load();
        fallback(mc);
        Vec3 ear = mc.gameRenderer.getMainCamera().getPosition();
        for (Entity en : mc.level.entitiesForRendering()) {
            if (!(en instanceof com.tacz.guns.entity.EntityKineticBullet b) || PASSED.containsKey(en)) continue;
            if (b.getOwner() == mc.player) { PASSED.put(en, true); continue; }
            Vec3 a = new Vec3(b.xo, b.yo, b.zo), c = b.position();
            if (a.distanceToSqr(ear) > 64 * 64 && c.distanceToSqr(ear) > 64 * 64) continue;
            Vec3 ab = c.subtract(a);
            double L = ab.lengthSqr();
            double t = L < 1e-6 ? 1 : Math.max(0, Math.min(1, ear.subtract(a).dot(ab) / L));
            if (t <= 0 || t >= 1) continue;                                    // 아직 안 지나감 / 이미 멀어짐 → 지나가는 틱에만
            Vec3 q = a.add(ab.scale(t));
            double d = q.distanceTo(ear);
            ImpactRules.Rule w = ImpactRules.pickWhizz(b.getAmmoId() == null ? null : b.getAmmoId().toString(), category(b.getGunId() == null ? null : b.getGunId().toString()));
            if (w == null || w.whizzSounds == null) { PASSED.put(en, true); continue; }
            for (JsonElement g : w.whizzSounds) {
                JsonObject go = g.getAsJsonObject();
                float th = go.has("threshold") ? go.get("threshold").getAsFloat() : 8;
                if (d > th * 0.5F) continue;                                    // 문턱의 절반 안쪽을 스쳐야 들림
                float gain = (float) Math.max(0.25, 1 - d / (th * 0.5));
                JsonElement sd = go.get("sound");
                if (sd.isJsonArray()) for (JsonElement s : sd.getAsJsonArray()) play(mc.level, q, s.getAsJsonObject(), gain);
                else play(mc.level, q, sd.getAsJsonObject(), gain);
                break;
            }
            PASSED.put(en, true);
        }
    }
}
