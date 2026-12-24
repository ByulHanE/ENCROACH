package com.example.encroach.client.impact;

import com.example.encroach.impact.WaterSplashTypes;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * 물 튐 입자 그리기 (택기어, 2026-12-23).
 * 움직임: 1틀(1/20초)마다 세로 속도 -= 0.05(중력), 속도 × 0.94(물줄기) / 0.98(물방울).
 */
@EventBusSubscriber(modid = "encroach", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class WaterSplashParticles {
    static final float G = 0.05F;

    private WaterSplashParticles() {}

    @SubscribeEvent
    public static void providers(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(WaterSplashTypes.SPRAY, s -> (t, l, x, y, z, dx, dy, dz) -> new Spray(l, x, y, z, dx, dy, dz, s));
        event.registerSpriteSet(WaterSplashTypes.DROP, s -> (t, l, x, y, z, dx, dy, dz) -> new Drop(l, x, y, z, dx, dy, dz, s));
        event.registerSpriteSet(WaterSplashTypes.RING, s -> (t, l, x, y, z, dx, dy, dz) -> new Ring(l, x, y, z, (int) dx, s));
        event.registerSpriteSet(WaterSplashTypes.FOAM, s -> (t, l, x, y, z, dx, dy, dz) -> new Foam(l, x, y, z, s));
    }

    /** 그 자리 물 색을 amount 만큼 흰색 쪽으로 밝힌 색 */
    static float[] waterTint(ClientLevel level, double x, double y, double z, float amount) {
        int c = BiomeColors.getAverageWaterColor(level, BlockPos.containing(x, y, z));
        return new float[]{Mth.lerp(amount, ((c >> 16) & 255) / 255F, 1F), Mth.lerp(amount, ((c >> 8) & 255) / 255F, 1F), Mth.lerp(amount, (c & 255) / 255F, 1F)};
    }

    /** 점 p 가 물속인가 (물 블록 안, 물 높이 아래) */
    static boolean inWater(ClientLevel level, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        FluidState f = level.getFluidState(pos);
        return f.is(FluidTags.WATER) && y <= pos.getY() + f.getHeight(level, pos);
    }

    /** 두 면(앞 · 뒤) 사각형 */
    static void quad(VertexConsumer b, float[][] v, float u0, float u1, float v0, float v1, float r, float g, float bl, float a, int light) {
        float[][] uv = {{u0, v1}, {u1, v1}, {u1, v0}, {u0, v0}};
        for (int i = 0; i < 4; i++) b.addVertex(v[i][0], v[i][1], v[i][2]).setUv(uv[i][0], uv[i][1]).setColor(r, g, bl, a).setLight(light);
        for (int i = 3; i >= 0; i--) b.addVertex(v[i][0], v[i][1], v[i][2]).setUv(uv[i][0], uv[i][1]).setColor(r, g, bl, a).setLight(light);
    }

    /**
     * 물줄기(4판, 사용자 참고 그림처럼 심플하고 정교하게): 가늘고 또렷한 흰 줄 하나.
     * - 수면의 맞은 자리(뿌리)는 그대로 있고, 끝만 솟았다가 다시 내려옵니다. 기울기는 처음 정한 각도 그대로입니다
     *   (받은 가로 속도 ÷ 세로 속도 = 높이 1블록당 옆으로 가는 거리, 끝이 오르내려도 각도가 바뀌지 않음).
     * - 뿌리 쪽이 가장 굵고(굵기 = width) 끝은 0.2배로 뾰족합니다. 뿌리 → 끝 방향을 축으로 카메라를 봅니다.
     * - 거의 멈추면 끝에서 작은 물방울 1~2개가 떨어지고, 내려올 때 옅어지다가 끝이 수면에 닿으면 사라집니다.
     * 가운데 줄(가로 속도 0): 굵기 0.06~0.075, 맞고 2틀(0.1초) 뒤에 솟음. 둘레 줄: 굵기 0.03~0.045, 0~1틀 뒤에 솟음.
     */
    static final class Spray extends TextureSheetParticle {
        private final float width;
        private final double x0, y0, z0, v0, kx, kz;
        private final int delay;
        private boolean broke;

        Spray(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
            super(level, x, y, z);
            boolean center = dx == 0 && dz == 0;
            this.width = center ? 0.06F + this.random.nextFloat() * 0.015F : 0.03F + this.random.nextFloat() * 0.015F;
            this.delay = center ? 2 : this.random.nextInt(2);
            this.xd = 0; this.zd = 0; this.v0 = dy;
            this.kx = dy > 0 ? dx / dy : 0; this.kz = dy > 0 ? dz / dy : 0;   // 높이 1블록당 옆으로 가는 거리
            this.yd = this.delay == 0 ? dy : 0;
            this.gravity = G / 0.04F;
            this.friction = 0.94F;
            this.lifetime = 45;
            float[] c = waterTint(level, x, y, z, 0.9F);
            this.rCol = c[0]; this.gCol = c[1]; this.bCol = c[2];
            this.alpha = 0.95F;
            this.hasPhysics = false;
            this.x0 = x; this.y0 = y; this.z0 = z;
            this.pickSprite(sprites);
        }

        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

        @Override public void tick() {
            if (this.age < this.delay) {            // 아직 솟기 전
                this.xo = this.x; this.yo = this.y; this.zo = this.z;
                if (++this.age == this.delay) this.yd = this.v0;
                return;
            }
            super.tick();
            if (!this.isAlive()) return;
            if (this.age > this.delay + 2 && this.y <= this.y0) { this.remove(); return; }
            // 끝은 처음 각도의 선 위에 둠
            double h = this.y - this.y0;
            this.setPos(this.x0 + this.kx * h, this.y, this.z0 + this.kz * h);
            // 거의 멈추면 끝에서 작은 물방울이 떨어짐
            if (!this.broke && this.yd < 0.06) {
                this.broke = true;
                int n = 1 + this.random.nextInt(2);
                for (int i = 0; i < n; i++) {
                    this.level.addParticle(WaterSplashTypes.DROP, this.x, this.y, this.z,
                            this.kx * 0.05 + (this.random.nextDouble() - 0.5) * 0.04, this.random.nextDouble() * 0.03, this.kz * 0.05 + (this.random.nextDouble() - 0.5) * 0.04);
                }
            }
            // 내려올 때 점점 옅어짐
            this.alpha = this.yd >= 0 ? 0.95F : Mth.clamp(0.95F * (float) (h / 0.5), 0.2F, 0.95F);
        }

        @Override public void render(VertexConsumer buf, Camera cam, float pt) {
            if (this.age < this.delay) return;
            Vec3 c = cam.getPosition();
            float tx = (float) (Mth.lerp(pt, this.xo, this.x) - c.x);
            float ty = (float) (Mth.lerp(pt, this.yo, this.y) - c.y);
            float tz = (float) (Mth.lerp(pt, this.zo, this.z) - c.z);
            float bx = (float) (this.x0 - c.x), by = (float) (this.y0 - c.y), bz = (float) (this.z0 - c.z);
            float ax = tx - bx, ay = ty - by, az = tz - bz;
            if (ay < 0.02F) return;
            // 옆 방향 = 줄 방향 × 카메라에서 줄 가운데로 가는 방향 (줄을 축으로 카메라를 봄)
            float mx = (bx + tx) * 0.5F, my = (by + ty) * 0.5F, mz = (bz + tz) * 0.5F;
            float sx = ay * mz - az * my, sy = az * mx - ax * mz, sz = ax * my - ay * mx;
            float sl = Mth.sqrt(sx * sx + sy * sy + sz * sz);
            if (sl < 1.0E-5F) { sx = 1; sy = 0; sz = 0; sl = 1; }
            float hb = this.width * 0.5F / sl, ht = hb * 0.2F;   // 뿌리 반폭, 끝 반폭
            float[][] v = {{bx - sx * hb, by - sy * hb, bz - sz * hb}, {bx + sx * hb, by + sy * hb, bz + sz * hb},
                           {tx + sx * ht, ty + sy * ht, tz + sz * ht}, {tx - sx * ht, ty - sy * ht, tz - sz * ht}};
            quad(buf, v, getU0(), getU1(), getV0(), getV1(), rCol, gCol, bCol, alpha, this.getLightColor(pt));
        }
    }

    /** 물방울: 날아가는 방향으로 늘어난 작은 방울. 물속에 들어가면 작은 물 튐을 남기고 사라짐. */
    static final class Drop extends TextureSheetParticle {
        private final float size;

        Drop(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
            super(level, x, y, z);
            this.xd = dx; this.yd = dy; this.zd = dz;
            this.size = 0.03F + this.random.nextFloat() * 0.025F;
            this.gravity = G / 0.04F;
            this.friction = 0.98F;
            this.lifetime = 60;
            float[] c = waterTint(level, x, y, z, 0.8F);
            this.rCol = c[0]; this.gCol = c[1]; this.bCol = c[2];
            this.alpha = 0.9F;
            this.hasPhysics = false;
            this.pickSprite(sprites);
        }

        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

        @Override public void tick() {
            super.tick();
            if (!this.isAlive()) return;
            if (this.yd < 0 && inWater((ClientLevel) this.level, this.x, this.y, this.z)) {
                this.level.addParticle(ParticleTypes.SPLASH, this.x, this.y + 0.05, this.z, 0, 0, 0);
                this.remove();
            }
        }

        @Override public void render(VertexConsumer buf, Camera cam, float pt) {
            Vec3 c = cam.getPosition();
            float x = (float) (Mth.lerp(pt, this.xo, this.x) - c.x);
            float y = (float) (Mth.lerp(pt, this.yo, this.y) - c.y);
            float z = (float) (Mth.lerp(pt, this.zo, this.z) - c.z);
            Vec3 d = new Vec3(this.xd, this.yd, this.zd);
            double sp = d.length();
            Vec3 dir = sp < 1.0E-4 ? new Vec3(0, -1, 0) : d.scale(1 / sp);
            float len = (float) (sp * 1.2) + this.size;          // 빠를수록 길게
            Vec3 side = dir.cross(new Vec3(x, y, z));
            if (side.lengthSqr() < 1.0E-8) side = new Vec3(1, 0, 0);
            side = side.normalize().scale(this.size * 0.5);
            float hx = x, hy = y, hz = z;                         // 머리(지금 자리)
            float tx = (float) (x - dir.x * len), ty = (float) (y - dir.y * len), tz = (float) (z - dir.z * len); // 꼬리
            float sx = (float) side.x, sy = (float) side.y, sz = (float) side.z;
            float[][] v = {{tx - sx, ty - sy, tz - sz}, {tx + sx, ty + sy, tz + sz}, {hx + sx, hy + sy, hz + sz}, {hx - sx, hy - sy, hz - sz}};
            quad(buf, v, getU0(), getU1(), getV0(), getV1(), rCol, gCol, bCol, alpha, this.getLightColor(pt));
        }
    }

    /** 수면에 누워 퍼지는 물결 고리. delay 틀 뒤에 보이기 시작. */
    static final class Ring extends Flat {
        private final int delay;
        private final float r0, r1;

        Ring(ClientLevel level, double x, double y, double z, int delay, SpriteSet sprites) {
            super(level, x, y, z);
            this.xd = this.yd = this.zd = 0;
            this.gravity = 0;
            this.hasPhysics = false;
            this.delay = Math.max(0, delay);
            this.lifetime = 18 + this.delay;
            this.r0 = this.delay == 0 ? 0.10F : 0.05F;
            this.r1 = this.delay == 0 ? 0.80F : 0.50F;
            float[] c = waterTint(level, x, y, z, 0.6F);
            this.rCol = c[0]; this.gCol = c[1]; this.bCol = c[2];
            this.pickSprite(sprites);
        }

        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

        @Override public void render(VertexConsumer b, Camera cam, float pt) {
            float t = (this.age + pt - this.delay) / (this.lifetime - this.delay);
            if (t < 0) return;
            t = Mth.clamp(t, 0, 1);
            float s = this.r0 + (this.r1 - this.r0) * (1 - (1 - t) * (1 - t));   // 처음 빠르게 퍼짐
            flat(b, cam, pt, s, 0.85F * (1 - t));
        }
    }

    /** 맞은 자리 하얀 거품: 반지름 0.15 → 0.45, 24틀 동안 옅어짐 */
    static final class Foam extends Flat {
        Foam(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
            super(level, x, y, z);
            this.xd = this.yd = this.zd = 0;
            this.gravity = 0;
            this.hasPhysics = false;
            this.lifetime = 24;
            this.rCol = this.gCol = this.bCol = 1F;
            this.roll = this.random.nextFloat() * Mth.TWO_PI;
            this.pickSprite(sprites);
        }

        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

        @Override public void render(VertexConsumer b, Camera cam, float pt) {
            float t = Mth.clamp((this.age + pt) / this.lifetime, 0, 1);
            flat(b, cam, pt, 0.15F + 0.30F * (1 - (1 - t) * (1 - t)), 0.8F * (1 - t) * (1 - t));
        }
    }

    /** 수면에 납작하게 눕는 입자의 바탕: roll 만큼 돌린 가로 사각형을 그림 */
    abstract static class Flat extends TextureSheetParticle {
        Flat(ClientLevel level, double x, double y, double z) { super(level, x, y, z); }

        void flat(VertexConsumer b, Camera cam, float pt, float s, float a) {
            Vec3 c = cam.getPosition();
            float x = (float) (Mth.lerp(pt, this.xo, this.x) - c.x);
            float y = (float) (Mth.lerp(pt, this.yo, this.y) - c.y);
            float z = (float) (Mth.lerp(pt, this.zo, this.z) - c.z);
            float cs = Mth.cos(this.roll) * s, sn = Mth.sin(this.roll) * s;
            float[][] v = {{x - cs + sn, y, z - sn - cs}, {x + cs + sn, y, z + sn - cs}, {x + cs - sn, y, z + sn + cs}, {x - cs - sn, y, z - sn + cs}};
            quad(b, v, getU0(), getU1(), getV0(), getV1(), rCol, gCol, bCol, a, getLightColor(pt));
        }
    }
}
