package com.example.encroach.item;

import com.example.encroach.DogConfig;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.entity.pet.CompanionDogEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * 개 호루라기: 손에 들고 우클릭, 또는 Curios 목걸이 칸에 걸고 '휘슬 불기' 키 → 멀리 있는 내 개들이 텔레포트 없이 달려옴.
 * 청크가 로드돼 있는 개만 들음. 날카로운 소리라 가까운 감염체도 조금 반응함(설정 whistleNoise 없음 — 반경 16 고정 1/10 세기).
 */
public class WhistleItem extends Item {
    public WhistleItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (p.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(st);
        if (p instanceof ServerPlayer sp) blow(sp);
        return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
    }

    /** 32칸 시선 끝의 적 (블록에 가리면 없음) — 문서의 '개 휘파람(dog_whistle)' = 이 호루라기 */
    public static net.minecraft.world.entity.LivingEntity aimedEnemy(ServerPlayer p, double range) {
        net.minecraft.world.phys.Vec3 eye = p.getEyePosition(), end = eye.add(p.getViewVector(1.0F).scale(range));
        var bh = p.level().clip(new net.minecraft.world.level.ClipContext(eye, end, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
        if (bh.getType() != net.minecraft.world.phys.HitResult.Type.MISS) end = bh.getLocation();
        var eh = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p, eye, end, p.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0),
                e -> e instanceof net.minecraft.world.entity.LivingEntity le && le.isAlive() && !(e instanceof CompanionDogEntity)
                        && (e instanceof net.minecraft.world.entity.monster.Enemy || com.example.encroach.ai.EncroachAi.infected(e)), range * range);
        return eh != null && eh.getEntity() instanceof net.minecraft.world.entity.LivingEntity le ? le : null;
    }

    /** 불기 (손 우클릭 · J 키 공용). 적을 조준 = 공격 명령(그 대상만 공격, 붉은 표시 3초 — 반려견 단계에서 연결) ·
     *  허공 / 웅크림 = 부르기 (짖기 멈추고 달려옴, 10초 동안 안 짖음) */
    public static void blow(ServerPlayer p) {
        if (!p.isShiftKeyDown()) {
            net.minecraft.world.entity.LivingEntity aim = aimedEnemy(p, 32);
            if (aim != null && CompanionDogEntity.commandAttack(p, aim)) return;
        }
        Item it = ModItems.WHISTLE.get();
        if (p.getCooldowns().isOnCooldown(it)) return;
        p.getCooldowns().addCooldown(it, DogConfig.WHISTLE_CD.get());
        ServerLevel l = p.serverLevel();
        l.playSound(null, p.getX(), p.getEyeY(), p.getZ(), ModSounds.DOG_WHISTLE.get(), SoundSource.PLAYERS, 3.0F, 0.95F + p.getRandom().nextFloat() * 0.1F);
        NoiseEvents.emit(l, p.position(), 16);
        double r = DogConfig.WHISTLE_RANGE.get();
        int n = 0;
        for (CompanionDogEntity d : l.getEntitiesOfClass(CompanionDogEntity.class, new AABB(p.position(), p.position()).inflate(r), d -> d.isAlive() && d.isOwnedBy(p))) { d.call(p); n++; }
        p.displayClientMessage(Component.translatable(n > 0 ? "message.encroach.whistle.called" : "message.encroach.whistle.none", n), true);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("item.encroach.whistle.desc").withStyle(ChatFormatting.GRAY));
    }
}
