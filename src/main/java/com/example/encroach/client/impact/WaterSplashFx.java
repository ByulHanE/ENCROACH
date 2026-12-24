package com.example.encroach.client.impact;

import com.example.encroach.impact.WaterSplashTypes;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 물 밖에서 쏜 TaCZ 총알이 물 표면에 들어가는 순간, 그 자리에 물 튐 효과를 냅니다 (택기어, 2026-12-23).
 * - 클라이언트에서만 돕니다. 각 플레이어 화면에서 총알이 날아가는 그대로 계산하므로 서버 · 통신은 바뀌지 않습니다.
 * - 판정: 이번 틀에 총알이 지나간 선(이전 자리 → 지금 자리)이 단단한 블록보다 먼저 물 표면에 닿고,
 *         선이 시작된 곳이 물속이 아닐 때만. (물속에서 쏜 총알 · 물속을 지나가는 총알에는 생기지 않음)
 */
@EventBusSubscriber(modid = "encroach", value = Dist.CLIENT)
public final class WaterSplashFx {
    private static Boolean tacz;

    private WaterSplashFx() {}

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity e = event.getEntity();
        if (!(e.level() instanceof ClientLevel level)) return;
        if (tacz == null) tacz = ModList.get().isLoaded("tacz");
        if (!tacz || !WaterSplashBullet.is(e)) return;

        Vec3 from = new Vec3(e.xo, e.yo, e.zo);
        Vec3 to = e.position();
        if (from.distanceToSqr(to) < 1.0E-6) return;
        if (inWater(level, from)) return; // 물속에서 출발 → 수면 밖에서 쏜 것이 아님

        BlockHitResult water = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.WATER, CollisionContext.empty()));
        if (water.getType() != HitResult.Type.BLOCK) return;
        if (!level.getFluidState(water.getBlockPos()).is(FluidTags.WATER)) return; // 단단한 블록에 먼저 닿음
        BlockHitResult solid = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        if (solid.getType() == HitResult.Type.BLOCK
                && solid.getLocation().distanceToSqr(from) + 1.0E-6 < water.getLocation().distanceToSqr(from)) return;

        Vec3 hit = water.getLocation();
        if (hit.distanceToSqr(from) < 1.0E-6) return; // 출발점이 바로 물 표면 → 물속 출발로 봄
        splash(level, hit, level.getRandom());
    }

    private static boolean inWater(ClientLevel level, Vec3 p) {
        BlockPos pos = BlockPos.containing(p);
        var fluid = level.getFluidState(pos);
        return fluid.is(FluidTags.WATER) && p.y <= pos.getY() + fluid.getHeight(level, pos);
    }

    /** 물에 맞는 소리 (잠식 sounds.json에 이미 있는 이벤트) */
    static final SoundEvent WATER_HIT = SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath("encroach", "ib.fluids.water.rifle.impact"));

    /**
     * 물 튐 한 번 (4판, 사용자 참고 그림처럼 심플하고 정교하게):
     * 가는 흰 물줄기 5~7 (가운데 1은 곧고 가장 높게, 둘레는 조금씩 기울고 높이가 제각각),
     * 뿌리 둘레로 낮게 튀는 작은 물방울 6~10, 하얀 거품, 물결 고리 2겹(두 번째는 6틀 늦게), 물에 맞는 소리.
     * 값은 00_적용안내.md 표 참고.
     */
    static void splash(ClientLevel level, Vec3 p, RandomSource r) {
        double x = p.x, y = p.y, z = p.z;
        // 물에 맞는 소리: 잠식에 이미 들어 있는 소리 이벤트(sounds.json의 ib.fluids.water.rifle.impact, 4개 중 하나).
        // 크기 0.8은 기존 물 규칙(impact/sounds/blocks/water.json)과 같고, 갈래 · 높낮이 0.92~1.08 · 바로 재생은 기존 ImpactFx.play와 같음.
        level.playLocalSound(x, y, z, WATER_HIT, SoundSource.PLAYERS, 0.8F, 0.92F + r.nextFloat() * 0.16F, false);
        level.addAlwaysVisibleParticle(WaterSplashTypes.FOAM, x, y + 0.015, z, 0, 0, 0);
        level.addAlwaysVisibleParticle(WaterSplashTypes.RING, x, y + 0.02, z, 0, 0, 0);   // 첫 고리
        level.addAlwaysVisibleParticle(WaterSplashTypes.RING, x, y + 0.021, z, 6, 0, 0);  // 두 번째 고리(늦게 시작)
        // 가는 물줄기: 가운데 1(곧게, 가장 높게) + 둘레 4~6(3~12도 바깥으로 기울어짐, 높이 제각각)
        level.addAlwaysVisibleParticle(WaterSplashTypes.SPRAY, x, y, z, 0, 0.44 + r.nextDouble() * 0.08, 0);
        int side = 4 + r.nextInt(3);
        for (int i = 0; i < side; i++) {
            double a = r.nextDouble() * Math.PI * 2, off = 0.01 + r.nextDouble() * 0.03;
            double up = 0.26 + r.nextDouble() * 0.16, tilt = Math.toRadians(3 + r.nextDouble() * 9), out = up * Math.tan(tilt);
            level.addAlwaysVisibleParticle(WaterSplashTypes.SPRAY, x + Math.cos(a) * off, y, z + Math.sin(a) * off,
                    Math.cos(a) * out, up, Math.sin(a) * out);
        }
        // 뿌리 둘레로 낮게 튀는 작은 물방울
        int crown = 6 + r.nextInt(5);
        for (int i = 0; i < crown; i++) {
            double a = r.nextDouble() * Math.PI * 2, el = Math.toRadians(50 + r.nextDouble() * 25), sp = 0.08 + r.nextDouble() * 0.08;
            double rad = 0.03 + r.nextDouble() * 0.05;
            level.addParticle(WaterSplashTypes.DROP, x + Math.cos(a) * rad, y + 0.03, z + Math.sin(a) * rad,
                    Math.cos(a) * Math.cos(el) * sp, Math.sin(el) * sp, Math.sin(a) * Math.cos(el) * sp);
        }
        // 바닐라 물방울 (작은 파란 방울)
        for (int i = 0; i < 8; i++) {
            double a = r.nextDouble() * Math.PI * 2, s = 0.04 + r.nextDouble() * 0.08;
            level.addParticle(ParticleTypes.SPLASH, x, y + 0.05, z, Math.cos(a) * s, 0.0, Math.sin(a) * s);
        }
    }
}
