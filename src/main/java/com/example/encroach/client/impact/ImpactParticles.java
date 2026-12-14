package com.example.encroach.client.impact;

import com.example.encroach.EncroachMod;
import com.example.encroach.impact.ImpactParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * 피탄 입자 (요구 #245) — 그림은 Immersive Ballistic 1.4 것(textures/particle/ib), 움직임은 우리 코드.
 * 바닐라 입자 그리기 방식(불투명 · 반투명 시트)만 써서 셰이더 모드(Iris)와 부딪히지 않음 (원래 모드의 전용 정점 형식은 안 씀).
 *   구름(cloud): dust_cloud · dirt_dust · dust_snow · sand_dust_cloud — 크기 · 수명, 블록 지도색
 *   조각(chunk): debris · wood_log · wood_planks · glass_shard · fabric · leaf — 블록 색으로 물들임, 중력 · 회전, 천 · 잎은 하늘하늘
 *   불똥(spark): metal_spark — 밝게, 주황 → 빨강, 빠르게 튐 / 섬광(flash): flash_impact / 연기(smoke): explosion_smoke (그림 넘김)
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class ImpactParticles {
    private ImpactParticles() {}
    static final Map<String, SpriteSet> SPRITES = new HashMap<>();

    @SubscribeEvent
    public static void providers(RegisterParticleProvidersEvent e) {
        ImpactParticleTypes.BY_NAME.forEach((name, holder) ->
                e.registerSpriteSet(holder.get(), sprites -> { SPRITES.put(name, sprites); return (SimpleParticleType o, ClientLevel l, double x, double y, double z, double vx, double vy, double vz) -> null; }));
    }

    static int color(ClientLevel level, BlockState st, BlockPos pos) {
        if (st == null || st.isAir()) return 0xD0CCC4;
        int c = Minecraft.getInstance().getBlockColors().getColor(st, level, pos, 0);
        if (c != -1 && c != 0xFFFFFF) return c;
        MapColor m = st.getMapColor(level, pos);
        return m == null || m == MapColor.NONE ? 0xB0A898 : m.col;
    }

    // ---------------------------------------------------------------- 구름
    static final class Cloud extends TextureSheetParticle {
        private final float size0; private final float a0;
        Cloud(ClientLevel l, double x, double y, double z, double vx, double vy, double vz, SpriteSet s, float size, int life, int rgb, float alpha) {
            super(l, x, y, z, vx, vy, vz);
            this.xd = vx; this.yd = vy; this.zd = vz;
            pickSprite(s);
            this.size0 = 0.16F * size * (0.85F + random.nextFloat() * 0.3F);
            this.quadSize = size0;
            this.lifetime = Math.max(4, (int) (life * (0.8F + random.nextFloat() * 0.4F)));
            float k = 0.86F + random.nextFloat() * 0.1F;
            setColor((rgb >> 16 & 255) / 255F * k, (rgb >> 8 & 255) / 255F * k, (rgb & 255) / 255F * k);
            this.a0 = alpha; this.alpha = alpha;
            this.friction = 0.86F; this.gravity = -0.004F;
            this.roll = this.oRoll = random.nextFloat() * Mth.TWO_PI;
            this.hasPhysics = false;
        }
        @Override public void tick() {
            super.tick();
            float t = (float) age / lifetime;
            quadSize = size0 * (1 + t * 1.6F);
            alpha = a0 * (1 - t) * (1 - t);
        }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }

    // ---------------------------------------------------------------- 조각
    static final class Chunk extends TextureSheetParticle {
        private final float spin; private final boolean light;
        Chunk(ClientLevel l, double x, double y, double z, double vx, double vy, double vz, SpriteSet s, float scale, int rgb, boolean light, boolean tint) {
            super(l, x, y, z, vx, vy, vz);
            this.xd = vx; this.yd = vy; this.zd = vz;
            pickSprite(s);
            this.light = light;
            this.quadSize = 0.06F * scale * (0.6F + random.nextFloat() * 0.8F);
            this.lifetime = 20 + random.nextInt(25);
            this.gravity = light ? 0.06F : 0.9F;
            this.friction = light ? 0.9F : 0.97F;
            this.spin = (random.nextFloat() - 0.5F) * (light ? 0.3F : 0.6F);
            this.roll = this.oRoll = random.nextFloat() * Mth.TWO_PI;
            if (tint) { float k = 0.75F + random.nextFloat() * 0.25F; setColor((rgb >> 16 & 255) / 255F * k, (rgb >> 8 & 255) / 255F * k, (rgb & 255) / 255F * k); }
        }
        @Override public void tick() {
            super.tick();
            oRoll = roll;
            if (!onGround) roll += spin; else { xd *= 0.6; zd *= 0.6; }
            if (light && !onGround) { xd += Mth.sin(age * 0.5F + spin * 20) * 0.004; zd += Mth.cos(age * 0.43F + spin * 20) * 0.004; }
            if (age > lifetime - 8) alpha = (lifetime - age) / 8F;
        }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }

    // ---------------------------------------------------------------- 불똥 · 섬광 · 연기
    static final class Spark extends TextureSheetParticle {
        Spark(ClientLevel l, double x, double y, double z, double vx, double vy, double vz, SpriteSet s) {
            super(l, x, y, z, vx, vy, vz);
            this.xd = vx; this.yd = vy; this.zd = vz;
            pickSprite(s);
            this.quadSize = 0.035F + random.nextFloat() * 0.03F;
            this.lifetime = 5 + random.nextInt(8);
            this.gravity = 0.6F; this.friction = 0.95F;
            setColor(1F, 0.85F, 0.45F);
        }
        @Override public void tick() {
            super.tick();
            float t = (float) age / lifetime;
            setColor(1F, Mth.lerp(t, 0.85F, 0.35F), Mth.lerp(t, 0.45F, 0.1F));
            quadSize *= 0.93F;
        }
        @Override protected int getLightColor(float pt) { return 0xF000F0; }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }
    static final class Flash extends TextureSheetParticle {
        private final float size0;
        Flash(ClientLevel l, double x, double y, double z, SpriteSet s, float size, int life, int rgb) {
            super(l, x, y, z, 0, 0, 0);
            this.xd = this.yd = this.zd = 0;
            pickSprite(s);
            this.size0 = 0.25F * size; this.quadSize = size0;
            this.lifetime = Math.max(2, life);
            this.roll = this.oRoll = random.nextFloat() * Mth.TWO_PI;
            float k = 0.35F;
            setColor(Mth.lerp(k, 1F, (rgb >> 16 & 255) / 255F), Mth.lerp(k, 0.95F, (rgb >> 8 & 255) / 255F), Mth.lerp(k, 0.85F, (rgb & 255) / 255F));
            this.hasPhysics = false; this.gravity = 0;
        }
        @Override public void tick() { super.tick(); float t = (float) age / lifetime; alpha = 1 - t; quadSize = size0 * (1 + t * 0.4F); }
        @Override protected int getLightColor(float pt) { return 0xF000F0; }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }
    static final class Smoke extends TextureSheetParticle {
        private final SpriteSet sprites;
        Smoke(ClientLevel l, double x, double y, double z, double vx, double vy, double vz, SpriteSet s, float size) {
            super(l, x, y, z, vx, vy, vz);
            this.xd = vx; this.yd = vy; this.zd = vz;
            this.sprites = s;
            this.quadSize = 0.3F * size * (0.8F + random.nextFloat() * 0.4F);
            this.lifetime = 30 + random.nextInt(20);
            this.gravity = -0.01F; this.friction = 0.9F;
            float g = 0.35F + random.nextFloat() * 0.15F; setColor(g, g, g);
            setSpriteFromAge(s);
        }
        @Override public void tick() { super.tick(); setSpriteFromAge(sprites); alpha = 0.8F * (1 - (float) age / lifetime); }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }

    /** 입자 하나 넣기 */
    static void add(Particle p) { Minecraft.getInstance().particleEngine.add(p); }
}
