package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.SanityConfig;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.sound.ModSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * 정신력 클라이언트 (요구 #179, #180 모드에 맞춤). 서버(Sanity)가 보낸 값 · 단계 · 환각 사건으로 화면 · 소리를 만듦 — 모두 내 화면에만.
 *  HUD: (요구 #196) 기본은 심박 모니터 — VitalsHud.heart. 설정으로 끄면 허기 줄 바로 위 바닐라식 아이콘 10칸(칸당 10, 반 칸) — 뇌 아이콘이 평온(상아빛) → 공황 · 착란(진홍 촉수) → 붕괴(감염 진홍 + 발광 눈).
 *       줄어들 때 테두리 번쩍(체력 줄처럼), 공황부터 들썩임(허기 줄처럼), 붕괴엔 빈 칸에서 눈이 떴다 감김.
 *  화면: 약물 연출(DrugOverlay)과 같은 띠 비네트 — 불안부터 가장자리 어두움, 공황부터 심장 박동마다 진홍 맥박, 붕괴는 진홍 가장자리.
 *        시야 협착 · 부정맥 약물이 이미 같은 연출을 하면 겹쳐 그리지 않음. 카메라 흔들림은 1인칭만 (약물 수전증과 같음).
 *  소리: 심장은 부정맥과 같은 워든 심장 소리(부정맥 중엔 안 냄), 속삭임 · 헛소리 · 귀울림 · 달려듦 비명.
 *  손떨림: 공황부터 실제 시선이 조금씩 흔들림 — 정밀 신경(약물) 중엔 없음, 수전증(약물) 중엔 그쪽 떨림만.
 *  환각 몹: 이 클라 세계에만 넣는 가짜 엔티티(음수 id) — 서버 · 다른 사람에게 없음
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class SanityClient {
    private SanityClient() {}
    private static final ResourceLocation ICONS = EncroachMod.id("textures/misc/sanity_icons.png");
    /** 감염 진홍 (2-1절 서명 색) */
    private static final int CRIMSON = 0x831D2B, CRIMSON_D = 0x52121B;

    private static float v = 100, shown = 100;
    private static int tier;
    private static boolean got;
    private static long beatAt = -999, nextBeat, nextWhisper = -1, nextFake = -1, nextFakeHit = -1, flashAt = -999, blinkUntil = -1;
    private static float swayVX, swayVY, swayTX, swayTY;
    private static final Random R = new Random();

    public static void receive(CompoundTag t) {
        float nv = t.getFloat("v");
        var lv = Minecraft.getInstance().level;
        if (got && nv < v - 0.9F && lv != null) blinkUntil = lv.getGameTime() + 12;     // 크게 줄면 아이콘 테두리 번쩍
        v = nv; tier = t.getInt("tier");
        if (!got) shown = v;
        got = true;
        if (t.contains("hal")) spawn(t.getString("hal"), t.getString("ent"), t.getLong("seed"));
    }
    public static float value() { return v; }
    public static int tier() { return tier; }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
        got = false; v = shown = 100; tier = 0; HALS.clear();
        nextWhisper = nextFake = nextFakeHit = -1;
    }

    // ================================================================ 매 틱: 소리 · 손떨림 · 환각
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.isPaused()) return;
        long now = mc.level.getGameTime();
        shown += (v - shown) * 0.15F;
        if (!got) return;
        if (SanityConfig.SOUNDS.get()) sounds(mc, p, now);
        if (tier >= 2 && SanityConfig.AIM_SWAY.get() && mc.screen == null && p.isAlive()
                && !p.hasEffect(ModEffects.STEADY) && !p.hasEffect(ModEffects.TREMOR)) sway(p, now);   // 정밀 신경 = 손떨림 없음, 수전증 = 약물 떨림만
        halTick(mc, p, now);
    }

    private static void sounds(Minecraft mc, LocalPlayer p, long now) {
        // 심장: 불안은 30초마다 5초쯤, 공황부터 계속 (낮을수록 빠르고 큼)
        if (tier >= 1 && now >= nextBeat) {
            boolean run = tier >= 2 || now % 600 < 100;
            int gap = Math.max(6, Math.round(1200F / Vitals.target(p)));                    // 심박수(정신력 연동)에 맞춘 박동 간격 (요구 #196)
            nextBeat = now + gap;
            if (run) {
                if (!p.hasEffect(ModEffects.ARRHYTHMIA)) ui(SoundEvents.WARDEN_HEARTBEAT, 0.9F + 0.08F * tier, 0.35F + 0.12F * tier);   // 부정맥과 같은 소리
                beatAt = now;
            }
        }
        // 속삭임: 공황부터, 뒤 2~3블록
        if (tier >= 2) {
            if (nextWhisper < 0) nextWhisper = now + rnd(tier >= 4 ? 120 : 300, tier >= 4 ? 300 : 800);
            if (now >= nextWhisper) {
                nextWhisper = now + rnd(tier >= 4 ? 120 : 300, tier >= 4 ? 300 : 800);
                Vec3 at = behind(p, 2 + R.nextFloat(), 0.4F);
                mc.level.playLocalSound(at.x, at.y, at.z, ModSounds.SANITY.get("whisper").get(), SoundSource.AMBIENT, 0.5F + 0.1F * tier, 0.85F + R.nextFloat() * 0.3F, false);
            }
            // 헛소리: 6~14블록 뒤에서 감염체 울음 · 발소리 · 문 · 비명
            if (nextFake < 0) nextFake = now + rnd(tier >= 3 ? 240 : 500, tier >= 3 ? 700 : 1200);
            if (now >= nextFake) {
                nextFake = now + rnd(tier >= 3 ? 240 : 500, tier >= 3 ? 700 : 1200);
                fakeSound(mc, p);
            }
        } else { nextWhisper = -1; nextFake = -1; }
        // 붕괴: 가짜 피격 (번쩍임 + 아픈 소리, 피해 없음)
        if (tier >= 4) {
            if (nextFakeHit < 0) nextFakeHit = now + rnd(800, 1800);
            if (now >= nextFakeHit) {
                nextFakeHit = now + rnd(800, 1800);
                flash();
                ui(SoundEvents.PLAYER_HURT, 0.9F + R.nextFloat() * 0.2F, 0.8F);
            }
        } else nextFakeHit = -1;
    }
    private static void fakeSound(Minecraft mc, LocalPlayer p) {
        String[] pool = tier >= 3
                ? new String[]{"minecraft:entity.zombie.ambient", "encroach:screamer_idle", "encroach:glutton.idle", "minecraft:entity.zombie.step", "minecraft:block.wooden_door.close", "encroach:bile.gurgle", "encroach:screamer_scream", "minecraft:entity.player.hurt"}
                : new String[]{"minecraft:entity.zombie.ambient", "minecraft:entity.zombie.step", "minecraft:block.wooden_door.open", "encroach:screamer_idle"};
        SoundEvent s = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse(pool[R.nextInt(pool.length)]));
        if (s == null) return;
        Vec3 at = behind(p, 6 + R.nextFloat() * 8, 1.2F);
        int n = s == SoundEvents.ZOMBIE_STEP ? 4 : 1;
        for (int i = 0; i < n; i++) mc.level.playLocalSound(at.x, at.y, at.z, s, SoundSource.HOSTILE, 0.7F, 0.75F + R.nextFloat() * 0.3F, true);
    }
    private static void ui(SoundEvent s, float pitch, float vol) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol));
    }
    private static long rnd(int lo, int hi) { return lo + R.nextInt(Math.max(1, hi - lo)); }
    /** 플레이어 뒤쪽(±spread 라디안) dist 블록 */
    private static Vec3 behind(LocalPlayer p, float dist, float spread) {
        float yaw = (p.getYRot() + 180 + (R.nextFloat() * 2 - 1) * Mth.RAD_TO_DEG * spread) * Mth.DEG_TO_RAD;
        return p.getEyePosition().add(-Mth.sin(yaw) * dist, -0.2, Mth.cos(yaw) * dist);
    }
    private static void flash() { var lv = Minecraft.getInstance().level; if (lv != null) flashAt = lv.getGameTime(); }

    /** 손떨림: 실제 시선을 부드럽게 흔듦 (조준에도 영향) */
    private static void sway(LocalPlayer p, long now) {
        float amp = (tier >= 4 ? 0.16F : tier >= 3 ? 0.09F : 0.045F) * SanityConfig.SWAY.get().floatValue();
        if (now % 8 == 0) { swayTX = (R.nextFloat() * 2 - 1) * amp; swayTY = (R.nextFloat() * 2 - 1) * amp; }
        swayVX += (swayTX - swayVX) * 0.25F; swayVY += (swayTY - swayVY) * 0.25F;
        p.setYRot(p.getYRot() + swayVY);
        p.setXRot(Mth.clamp(p.getXRot() + swayVX, -90, 90));
    }

    // ================================================================ 카메라 (멀미 완화 켜면 없음)
    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles e) {
        var lv = Minecraft.getInstance().level;
        if (lv == null || !got || tier < 2 || !SanityConfig.CAMERA.get() || Comfort.motion()
                || Minecraft.getInstance().options.getCameraType() != net.minecraft.client.CameraType.FIRST_PERSON) return;     // 약물 수전증처럼 1인칭만
        double t = lv.getGameTime() + e.getPartialTick();
        float amp = tier >= 4 ? 1.8F : tier >= 3 ? 1.0F : 0.4F;
        e.setRoll(e.getRoll() + (float) (Math.sin(t * 0.045) * amp + Math.sin(t * 0.13) * amp * 0.25));
        if (tier >= 3) {
            e.setYaw(e.getYaw() + (float) Math.sin(t * 0.07) * amp * 0.15F);
            e.setPitch(e.getPitch() + (float) Math.cos(t * 0.09) * amp * 0.12F);
        }
    }
    @SubscribeEvent
    public static void fov(ComputeFovModifierEvent e) {
        var lv = Minecraft.getInstance().level;
        if (lv == null || !got || tier < 3 || !SanityConfig.CAMERA.get() || Comfort.motion() || e.getPlayer().hasEffect(ModEffects.TUNNEL)) return;
        float k = 1 + (float) Math.sin(lv.getGameTime() * 0.08) * 0.02F * (tier - 2);
        e.setNewFovModifier(e.getNewFovModifier() * k);
    }

    // ================================================================ 화면: 가장자리 · 붉은 시야 · 번쩍임 / 막대
    @SubscribeEvent
    public static void layers(RegisterGuiLayersEvent e) {
        e.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, EncroachMod.id("sanity_vision"), SanityClient::vision);
        e.registerAbove(VanillaGuiLayers.FOOD_LEVEL, EncroachMod.id("sanity_bar"), SanityClient::bar);
    }

    /** 약물 연출(DrugOverlay.vignette)과 같은 띠 비네트 */
    private static void vision(GuiGraphics g, net.minecraft.client.DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || !got || mc.options.hideGui) return;
        float s = SanityConfig.VIGNETTE.get().floatValue();
        int w = g.guiWidth(), h = g.guiHeight();
        float now = mc.level.getGameTime() + dt.getGameTimeDeltaPartialTick(false);
        float uneasy = SanityConfig.T_UNEASY.get();
        float k = Mth.clamp((uneasy - shown) / Math.max(1, uneasy), 0, 1);
        if (s > 0 && k > 0) {
            if (!p.hasEffect(ModEffects.TUNNEL)) DrugOverlay.vignette(g, w, h, (0.15F + 0.6F * k) * s, 0x000000);          // 어두워지는 가장자리
            float since = now - beatAt;                                                                                  // 심장 박동: 쿵-쿵
            float pulse = Math.max(0, 1 - Math.abs(since - 1) / 3F) + Math.max(0, 1 - Math.abs(since - 6) / 3F) * 0.6F;
            if (tier >= 2 && pulse > 0.01F && !p.hasEffect(ModEffects.ARRHYTHMIA)) DrugOverlay.vignette(g, w, h, (0.12F + 0.08F * tier) * pulse * s, CRIMSON);
            if (tier >= 4) DrugOverlay.vignette(g, w, h, (0.35F + 0.12F * Mth.sin(now * 0.07F)) * s, CRIMSON_D);          // 붕괴: 진홍 가장자리
        }
        float fa = Math.max(0, 1 - (now - flashAt) / 10F);                                                               // 번쩍임 (가짜 피격 · 달려든 환각)
        if (fa > 0) {
            DrugOverlay.vignette(g, w, h, 1.3F * fa, CRIMSON);
            g.fill(0, 0, w, h, ((int) (fa * 0.22F * 255) << 24) | CRIMSON);
        }
    }

    /** 허기 줄 바로 위 아이콘 10칸 (바닐라 허기 줄처럼 오른쪽부터 참) */
    private static void bar(GuiGraphics g, net.minecraft.client.DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || !got || !SanityConfig.HUD.get()) return;
        if (mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;
        if (!SanityConfig.HUD_ALWAYS.get() && shown >= 99.5F) return;
        int w = g.guiWidth(), h = g.guiHeight();
        int right = w / 2 + 91 + SanityConfig.HUD_X.get(), y = h - mc.gui.rightHeight + SanityConfig.HUD_Y.get();
        mc.gui.rightHeight += 10;
        long now = mc.level.getGameTime();
        boolean blink = now < blinkUntil && (now / 3) % 2 == 0;
        if (SanityConfig.VITALS_HUD.get()) { VitalsHud.heart(g, right, y, v, tier, blink); return; }   // 요구 #196: 심박 모니터 (심박수 = 정신력 연동)
        int full = tier >= 4 ? 6 : tier >= 2 ? 4 : 2;                                  // 평온 · 촉수 · 감염
        Random jr = new Random(now * 312871L);
        int val = Math.round(Mth.clamp(v, 0, 100) / 5F);                                  // 반 칸 단위 (0~20)
        RenderSystem.enableBlend();
        for (int i = 0; i < 10; i++) {
            int x = right - i * 8 - 9, yy = y;
            boolean jig = tier >= 3 || tier >= 2 && (now / 6) % 3 == 0;                    // 공황부터 들썩임 (낮을수록 자주)
            if (jig) yy += jr.nextInt(3) - 1;
            icon(g, x, yy, blink ? 1 : 0);
            int n = i * 2 + 1;
            if (n < val) icon(g, x, yy, full);
            else if (n == val) icon(g, x, yy, full + 1);
            else if (tier >= 4 && jr.nextInt(40) == 0) icon(g, x, yy, 8);                   // 붕괴: 빈 칸에서 눈이 떴다 감김
        }
        RenderSystem.disableBlend();
    }
    private static void icon(GuiGraphics g, int x, int y, int cell) { g.blit(ICONS, x, y, cell * 9, 0, 9, 9, 90, 9); }

    // ================================================================ 환각 감염체 (이 클라 세계에만 있는 가짜 엔티티)
    private static final class Hal {
        final LivingEntity e; final String kind; final Random r; final Vec3 dir; final int life; int age, seen; float speed;
        Hal(LivingEntity e, String kind, Random r, Vec3 dir, int life) { this.e = e; this.kind = kind; this.r = r; this.dir = dir; this.life = life; }
    }
    private static final List<Hal> HALS = new ArrayList<>();
    private static int nextId = -2_000_000;

    private static void spawn(String kind, String ent, long seed) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        ClientLevel lv = mc.level;
        if (p == null || lv == null) return;
        Random r = new Random(seed);
        boolean lunge = kind.equals("lunge");
        if (lunge && SanityConfig.SOUNDS.get()) {
            Vec3 at = behind(p, 6, 0.3F);
            lv.playLocalSound(at.x, at.y, at.z, SoundEvents.ZOMBIE_AMBIENT, SoundSource.HOSTILE, 1.0F, 0.55F, false);
        }
        if (!SanityConfig.HAL_VISUAL.get()) { if (lunge) HALS.add(new Hal(null, kind, r, Vec3.ZERO, 30)); return; }
        EntityType<?> type = EntityType.byString(ent).orElse(null);
        if (type == null) return;
        Entity made = type.create(lv);
        if (!(made instanceof LivingEntity le)) { if (made != null) made.discard(); return; }
        for (int tries = 0; tries < 8; tries++) {
            float off = switch (kind) {
                case "lunge" -> 150 + r.nextFloat() * 60;
                case "pass" -> (r.nextBoolean() ? 1 : -1) * (50 + r.nextFloat() * 60);
                default -> (r.nextBoolean() ? 1 : -1) * (60 + r.nextFloat() * 90);
            };
            float dist = switch (kind) { case "lunge" -> 7 + r.nextFloat() * 2; case "pass" -> 14 + r.nextFloat() * 8; default -> 10 + r.nextFloat() * 10; };
            float yaw = (p.getYRot() + off) * Mth.DEG_TO_RAD;
            double x = p.getX() - Mth.sin(yaw) * dist, z = p.getZ() + Mth.cos(yaw) * dist;
            Double y = ground(lv, x, p.getY(), z);
            if (y == null) continue;
            le.setId(nextId--);
            le.moveTo(x, y, z, 0, 0);
            le.setSilent(true);
            face(le, p.position());
            Vec3 dir = Vec3.ZERO;
            if (kind.equals("pass")) {                                                    // 시선과 수직으로 걸어 지나감
                Vec3 to = p.position().subtract(le.position()).normalize();
                dir = new Vec3(-to.z, 0, to.x).scale(r.nextBoolean() ? 1 : -1);
            }
            lv.addEntity(le);
            HALS.add(new Hal(le, kind, r, dir, switch (kind) { case "lunge" -> 32; case "pass" -> 110; default -> 200 + r.nextInt(120); }));
            return;
        }
        le.discard();
        if (lunge) HALS.add(new Hal(null, kind, r, Vec3.ZERO, 30));
    }
    /** 발 디딜 자리 (위아래 6칸 안) */
    private static Double ground(ClientLevel lv, double x, double y0, double z) {
        for (int dy = 4; dy >= -6; dy--) {
            BlockPos b = BlockPos.containing(x, y0 + dy, z);
            if (lv.getBlockState(b).getCollisionShape(lv, b).isEmpty() && lv.getBlockState(b.above()).getCollisionShape(lv, b.above()).isEmpty()
                    && !lv.getBlockState(b.below()).getCollisionShape(lv, b.below()).isEmpty()) return (double) b.getY();
        }
        return null;
    }
    private static void face(LivingEntity e, Vec3 target) {
        Vec3 d = target.subtract(e.position());
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90;
        e.setYRot(yaw); e.setYHeadRot(yaw); e.yBodyRot = yaw; e.yBodyRotO = yaw; e.yHeadRotO = yaw;
    }

    private static void halTick(Minecraft mc, LocalPlayer p, long now) {
        if (HALS.isEmpty()) return;
        HitResult hit = mc.hitResult;
        for (Iterator<Hal> it = HALS.iterator(); it.hasNext(); ) {
            Hal h = it.next();
            h.age++;
            if (h.e == null) {                                                            // 보이지 않는 달려듦: 소리 · 번쩍임만
                if (h.age >= 30) { scare(mc, p, null); it.remove(); }
                continue;
            }
            LivingEntity e = h.e;
            if (e.isRemoved() || e.level() != mc.level) { it.remove(); continue; }
            double dist = e.distanceTo(p);
            boolean gone = false;
            switch (h.kind) {
                case "lunge" -> {
                    face(e, p.position());
                    if (h.age > 8) {                                                      // 비명과 함께 달려듦
                        if (h.age == 9 && SanityConfig.SOUNDS.get()) {
                            SoundEvent sc = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("encroach:screamer_scream"));
                            if (sc != null) mc.level.playLocalSound(e.getX(), e.getEyeY(), e.getZ(), sc, SoundSource.HOSTILE, 1.0F, 1.1F, false);
                        }
                        Vec3 to = p.position().subtract(e.position());
                        double step = Math.max(0.35, to.length() / Math.max(1, 30 - h.age));
                        Vec3 mv = to.normalize().scale(Math.min(step, to.length()));
                        e.setPos(e.getX() + mv.x, e.getY() + mv.y, e.getZ() + mv.z);
                        e.setDeltaMovement(mv);
                    }
                    if (dist < 1.6 || h.age >= 30) { scare(mc, p, e); gone = true; }
                }
                case "pass" -> {
                    Vec3 mv = h.dir.scale(0.11);
                    Double gy = ground(mc.level, e.getX() + mv.x, e.getY(), e.getZ() + mv.z);
                    e.setPos(e.getX() + mv.x, gy != null ? gy : e.getY(), e.getZ() + mv.z);
                    e.setDeltaMovement(mv);
                    face(e, e.position().add(h.dir));
                    if (looked(mc, p, e)) h.seen++;
                    if (h.seen >= 10 || dist < 5 || h.age >= h.life) { vanish(mc, e, h.seen >= 10); gone = true; }
                }
                default -> {                                                              // 멀리 서서 이쪽을 봄
                    face(e, p.position());
                    if (looked(mc, p, e)) h.seen++;
                    if (h.seen >= 6 || dist < 6 || h.age >= h.life) { vanish(mc, e, h.seen >= 6 || dist < 6); gone = true; }
                }
            }
            if (!gone && hit instanceof EntityHitResult eh && eh.getEntity() == e) { vanish(mc, e, true); gone = true; }   // 조준하면 사라짐
            if (!gone && tier >= 4) e.setInvisible(h.r.nextInt(7) == 0);                                                   // 깜빡임
            if (gone) it.remove();
        }
    }
    private static boolean looked(Minecraft mc, LocalPlayer p, LivingEntity e) {
        Vec3 eye = p.getEyePosition(), to = e.getEyePosition().subtract(eye);
        if (to.length() > 48 || p.getViewVector(1).dot(to.normalize()) < Math.cos(Math.toRadians(11))) return false;
        return mc.level.clip(new ClipContext(eye, e.getEyePosition(), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS;
    }
    private static void vanish(Minecraft mc, LivingEntity e, boolean whisper) {
        for (int i = 0; i < 14; i++)
            mc.level.addParticle(ParticleTypes.SMOKE, e.getX() + (R.nextDouble() - 0.5) * 0.8, e.getY() + R.nextDouble() * e.getBbHeight(), e.getZ() + (R.nextDouble() - 0.5) * 0.8, 0, 0.02, 0);
        if (whisper && SanityConfig.SOUNDS.get())
            mc.level.playLocalSound(e.getX(), e.getEyeY(), e.getZ(), ModSounds.SANITY.get("whisper").get(), SoundSource.AMBIENT, 0.7F, 0.7F, false);
        mc.level.removeEntity(e.getId(), Entity.RemovalReason.DISCARDED);
    }
    /** 달려든 환각이 닿음: 비명 · 번쩍임 · 귀울림 (실제 피해는 서버) */
    private static void scare(Minecraft mc, LocalPlayer p, LivingEntity e) {
        flash();
        if (SanityConfig.SOUNDS.get()) {
            ui(ModSounds.SANITY.get("stinger").get(), 1.0F, 1.0F);
            ui(ModSounds.SANITY.get("ringing").get(), 1.0F, 0.6F);
        }
        if (e != null) vanish(mc, e, false);
    }
}
