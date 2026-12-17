package com.example.encroach.horde.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** 신호 플레어를 든 플레이어의 손 끝에서 불꽃·연기·스파크를 피워 '타오르는 플레어' 연출. */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class HordeFlareFx {
    private HordeFlareFx() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        Level l = mc.level;
        if (l == null || mc.isPaused()) return;
        for (Player pl : l.players()) {
            InteractionHand hand = pl.getMainHandItem().is(ModItems.HORDE_FLARE.get()) ? InteractionHand.MAIN_HAND
                    : pl.getOffhandItem().is(ModItems.HORDE_FLARE.get()) ? InteractionHand.OFF_HAND : null;
            if (hand == null) continue;

            Vec3 look = pl.getLookAngle();
            Vec3 right = new Vec3(-look.z, 0, look.x);
            if (right.lengthSqr() < 1.0E-4) continue;
            right = right.normalize();
            boolean onRight = (hand == InteractionHand.MAIN_HAND) == (pl.getMainArm() == HumanoidArm.RIGHT);
            Vec3 tip = pl.getEyePosition()
                    .add(look.scale(0.55))
                    .add(right.scale(onRight ? 0.42 : -0.42))
                    .add(0, -0.2, 0);

            RandomSource r = pl.getRandom();
            l.addParticle(ParticleTypes.SMALL_FLAME, tip.x + (r.nextDouble() - 0.5) * 0.08, tip.y + 0.15, tip.z + (r.nextDouble() - 0.5) * 0.08, 0, 0.01, 0);
            if (r.nextInt(2) == 0)
                l.addParticle(ParticleTypes.FLAME, tip.x, tip.y + 0.18, tip.z, (r.nextDouble() - 0.5) * 0.01, 0.02, (r.nextDouble() - 0.5) * 0.01);
            if (r.nextInt(3) == 0)
                l.addParticle(ParticleTypes.SMOKE, tip.x, tip.y + 0.3, tip.z, 0, 0.03, 0);
            if (r.nextInt(7) == 0)
                l.addParticle(ParticleTypes.LAVA, tip.x, tip.y + 0.1, tip.z, 0, 0, 0);
        }
    }
}
