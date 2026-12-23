package com.example.encroach.melee;

import com.example.encroach.EncroachMod;
import com.example.encroach.body.Body;
import com.example.encroach.body.BodyEvents;
import com.example.encroach.body.BodyHit;
import com.example.encroach.body.BodyPart;
import com.example.encroach.body.BodyState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 야구 방망이 고유 특성 (2026-12-20, 택기어). 인챈트가 아니라 무기 자체 효과 — LR 근접 공격이 맞았을 때 무기 ID · 좌/우를 보고 붙임.
 * <ul>
 *   <li>나무 야구 방망이: 우클릭 풀스윙 강한 밀치기 — LR 인덱스의 밀치기 값으로 (여기서는 할 일 없음)</li>
 *   <li>못 박은 방망이: 잠식 부위별 출혈 — 맞은 부위(잠식 몸 시스템이 고르는 부위와 같은 계산)에 가벼운 출혈, 우클릭은 심한 출혈 20%.
 *       몸 시스템이 꺼져 있거나 추적하지 않는 대상에게는 없음</li>
 *   <li>쇠띠 감은 방망이: 구속 — 좌클릭 구속 I 1초, 우클릭 구속 II 2초 (밀치기는 LR 인덱스 값)</li>
 * </ul>
 * 공격 종류는 {@code LrMeleeAttackMixin} 이 LR {@code MeleeItem.attack} 동안만 알려 줌 (같은 서버 스레드, 피해는 그 안에서 들어감).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID)
public final class BatTraits {
    public static final String NAILED = "encroach_gun:baseball_bat_nailed";
    public static final String BANDED = "encroach_gun:baseball_bat_banded";

    private record Ctx(String weapon, boolean right) {}

    private static final ThreadLocal<Ctx> CTX = new ThreadLocal<>();

    private BatTraits() {}

    public static void begin(ItemStack stack, String action) {
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        String id = cd == null ? null : cd.copyTag().getString("MeleeWeaponId");
        CTX.set(id == null || id.isEmpty() ? null : new Ctx(id, "right".equalsIgnoreCase(action)));
    }

    public static void end() {
        CTX.remove();
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post e) {
        Ctx c = CTX.get();
        if (c == null || e.getNewDamage() <= 0F) return;
        if (!(e.getSource().getEntity() instanceof Player)) return;
        LivingEntity target = e.getEntity();
        if (target.level().isClientSide()) return;
        if (NAILED.equals(c.weapon())) bleed(target, e, c.right());
        else if (BANDED.equals(c.weapon()))
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, c.right() ? 40 : 20, c.right() ? 1 : 0));
    }

    private static void bleed(LivingEntity target, LivingDamageEvent.Post e, boolean right) {
        if (!Body.on() || !Body.tracked(target)) return;
        BodyState st = Body.state(target);
        if (st == null) return;
        BodyPart part = BodyHit.part(target, e.getSource(), Body.Kind.MELEE);
        if (part == null) return;
        st.lightBleed |= part.bit();
        if (right && target.getRandom().nextFloat() < 0.2F) st.heavyBleed |= part.bit();
        st.dirty = true;
        if (target instanceof ServerPlayer sp) BodyEvents.send(sp, st);
    }
}
