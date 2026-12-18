package com.example.encroach.effect;

import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, EncroachMod.MOD_ID);

    /** 균사 침투: 감염체에게 맞을수록 단계가 쌓이고, 최대 단계에서 죽으면 감염체로 되살아난다. */
    public static final DeferredHolder<MobEffect, MyceliumEffect> MYCELIUM = EFFECTS.register("mycelium", MyceliumEffect::new);

    /** 음파 표식: 비명자의 집중 음파에 맞으면 붙음 — 주변 감염체가 끝까지 추적하며 강해지고, 맞은 대상은 빛나고 느려짐 */
    public static final DeferredHolder<MobEffect, SonicMarkEffect> SONIC_MARK = EFFECTS.register("sonic_mark", SonicMarkEffect::new);

    /** 접종: 고농축 해독제를 맞으면 60초 동안 새로 감염되지 않음 */
    /** 식중독 (오염된 음식): 1~4단계 표시. 우유로 안 풀림 (core.Contamination) */
    public static final DeferredHolder<MobEffect, FoodPoisoningEffect> FOOD_POISONING = EFFECTS.register("food_poisoning", FoodPoisoningEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> INOCULATED = EFFECTS.register("inoculated",
            () -> new MobEffect(net.minecraft.world.effect.MobEffectCategory.BENEFICIAL, 0x58C8E0) {});
    /** 담즙 튐: 음식이 오염되는 순간 0.5초 동안 화면 가장자리가 누렇게 번짐 (아이콘·입자 없음, DrugOverlay 가 그림) */
    public static final DeferredHolder<MobEffect, MobEffect> BILE_SPLASH = EFFECTS.register("bile_splash",
            () -> new MobEffect(net.minecraft.world.effect.MobEffectCategory.HARMFUL, 0x9FAE4A) {});
    /** 감염된 피 병에 맞음 (비질리아, 12/12): 5초 동안 화면이 붉게 번짐 (DrugOverlay 가 그림) */
    public static final DeferredHolder<MobEffect, MobEffect> BLOOD_SPLASH = EFFECTS.register("blood_splash",
            () -> new MobEffect(net.minecraft.world.effect.MobEffectCategory.HARMFUL, 0x8A1010) {});

    // ---------------------------------------------------------------- 인젝터(마약성) 전용 효과
    private static net.minecraft.resources.ResourceLocation id(String n) { return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(EncroachMod.MOD_ID, "drug." + n); }
    private static final net.minecraft.world.effect.MobEffectCategory GOOD = net.minecraft.world.effect.MobEffectCategory.BENEFICIAL, BAD = net.minecraft.world.effect.MobEffectCategory.HARMFUL;
    private static final net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation ADD = net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE,
            MUL = net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;

    /** 아드레날린 과다: 공격 속도 +20%/단계, 턱을 단숨에 넘음(오르기 높이 +0.4) */
    public static final DeferredHolder<MobEffect, DrugEffect> ADRENALINE = EFFECTS.register("adrenaline", () -> (DrugEffect) new DrugEffect(GOOD, 0xFFB020)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED, id("adrenaline_speed"), 0.2, MUL)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT, id("adrenaline_step"), 0.4, ADD));
    /** 통증 차단: 넉백 저항 +50%, 폭발 넉백 저항 +50% */
    public static final DeferredHolder<MobEffect, DrugEffect> PAINLESS = EFFECTS.register("painless", () -> (DrugEffect) new DrugEffect(GOOD, 0x8AA0B8)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, id("painless_kb"), 0.5, ADD)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, id("painless_boom"), 0.5, ADD));
    /** 정밀 신경: 손 닿는 거리 +1.5, 채굴 효율 +4, 웅크려 걷기 속도 +20% */
    public static final DeferredHolder<MobEffect, DrugEffect> STEADY = EFFECTS.register("steady", () -> (DrugEffect) new DrugEffect(GOOD, 0xE8A050)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE, id("steady_reach"), 1.5, ADD)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.MINING_EFFICIENCY, id("steady_mine"), 4.0, ADD)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.SNEAKING_SPEED, id("steady_sneak"), 0.2, ADD));
    /** 폐포 확장: 산소 보너스 +2/단계(숨이 훨씬 오래감), 물속 이동 +33%, 물속 채굴 +50% */
    public static final DeferredHolder<MobEffect, DrugEffect> LUNGS = EFFECTS.register("lungs", () -> (DrugEffect) new DrugEffect(GOOD, 0x30B8D8)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.OXYGEN_BONUS, id("lungs_air"), 2.0, ADD)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.WATER_MOVEMENT_EFFICIENCY, id("lungs_swim"), 0.33, ADD)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.SUBMERGED_MINING_SPEED, id("lungs_mine"), 0.5, ADD));
    /** 골격 경량화: 점프 +0.08/단계, 안전 낙하 높이 +4/단계, 낙하 피해 -30%/단계 */
    public static final DeferredHolder<MobEffect, DrugEffect> FEATHERBONE = EFFECTS.register("featherbone", () -> (DrugEffect) new DrugEffect(GOOD, 0xA8E0FF)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH, id("feather_jump"), 0.08, ADD)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE, id("feather_safe"), 4.0, ADD)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.FALL_DAMAGE_MULTIPLIER, id("feather_fall"), -0.3, MUL));
    /** 열 차단: 불붙는 시간 -60% */
    public static final DeferredHolder<MobEffect, DrugEffect> HEATSHIELD = EFFECTS.register("heatshield", () -> (DrugEffect) new DrugEffect(GOOD, 0xFF7A30)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.BURNING_TIME, id("heat_burn"), -0.6, MUL));

    /** 금단 증상: 공격력 -15%/단계, 이동 -8%/단계, 2초마다 허기 소모 */
    public static final DeferredHolder<MobEffect, DrugEffect> WITHDRAWAL = EFFECTS.register("withdrawal", () -> (DrugEffect) new DrugEffect(BAD, 0x6A5A48, DrugEffect.Kind.WITHDRAWAL)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, id("withdrawal_dmg"), -0.15, MUL)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, id("withdrawal_move"), -0.08, MUL));
    /** 부정맥: 심장 박동음, 달리면 가슴이 조여 피해 1 + 잠깐 구속 (II 단계는 가만히 있어도 가끔) */
    public static final DeferredHolder<MobEffect, DrugEffect> ARRHYTHMIA = EFFECTS.register("arrhythmia", () -> new DrugEffect(BAD, 0xB01830, DrugEffect.Kind.ARRHYTHMIA));
    /** 수전증: 공격 속도 -15%/단계, 블록 부수는 속도 -20%/단계, 손 닿는 거리 -0.75 (화면도 미세하게 떨림) */
    public static final DeferredHolder<MobEffect, DrugEffect> TREMOR = EFFECTS.register("tremor", () -> (DrugEffect) new DrugEffect(BAD, 0x9C8C70)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED, id("tremor_atk"), -0.15, MUL)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_BREAK_SPEED, id("tremor_break"), -0.2, MUL)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE, id("tremor_reach"), -0.75, ADD));
    /** 환각: 나에게만 들리는 가짜 소리 */
    public static final DeferredHolder<MobEffect, DrugEffect> HALLUCINATION = EFFECTS.register("hallucination", () -> new DrugEffect(BAD, 0x9A40C8, DrugEffect.Kind.HALLUCINATION));
    /** 시야 협착: 시야각이 좁아지고 가장자리가 어두워짐 */
    public static final DeferredHolder<MobEffect, DrugEffect> TUNNEL = EFFECTS.register("tunnel", () -> new DrugEffect(BAD, 0x202028));

    /** 가시털 박힘 (그라프비트니르의 털): 이동 −15%, 회복 절반, 달리면 피해 */
    public static final DeferredHolder<MobEffect, MobEffect> BRISTLED = EFFECTS.register("bristled", () -> new WormEffect(WormEffect.Kind.BRISTLED, 0x6A5434)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, id("bristled_move"), -0.15, MUL));
    /** 산성 화상 (그라프비트니르의 산성 웅덩이): 방어력 −4, 1.5초마다 피해 1 */
    public static final DeferredHolder<MobEffect, MobEffect> ACID_BURN = EFFECTS.register("acid_burn", () -> new WormEffect(WormEffect.Kind.ACID_BURN, 0x9CC020)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, id("acid_armor"), -4.0, ADD));

    /** 알프 기생 (세기 0~3 = 1~4단계) · 알프의 흔적 (떼어 낸 뒤): 표시용 — 실제 증상은 core.AlpParasite */
    public static final DeferredHolder<MobEffect, MobEffect> ALP_RIDE = EFFECTS.register("alp_ride", () -> new MobEffect(net.minecraft.world.effect.MobEffectCategory.HARMFUL, 0x7A2A20) {
        @Override public void fillEffectCures(java.util.Set<net.neoforged.neoforge.common.EffectCure> c, net.minecraft.world.effect.MobEffectInstance i) {} });
    public static final DeferredHolder<MobEffect, MobEffect> ALP_TRACE = EFFECTS.register("alp_trace", () -> new MobEffect(net.minecraft.world.effect.MobEffectCategory.HARMFUL, 0xA0605A) {
        @Override public void fillEffectCures(java.util.Set<net.neoforged.neoforge.common.EffectCure> c, net.minecraft.world.effect.MobEffectInstance i) {} });
    /** 개밥 체기: 사람이 개 사료를 먹으면 10초 */
    public static final DeferredHolder<MobEffect, MobEffect> KIBBLE_GUT = EFFECTS.register("kibble_gut", () -> new KibbleGutEffect()
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, id("kibble_gut_move"), -0.15, MUL));

    /** 낙하산 전개 중 (넝마 낙하산) — 상태 표시용. 저속 낙하·조향은 core.Parachute, 캐노피·자세는 client 쪽. 아이콘·입자 없음, 우유로 안 풀림 */
    public static final DeferredHolder<MobEffect, MobEffect> PARACHUTING = EFFECTS.register("parachuting",
            () -> new MobEffect(net.minecraft.world.effect.MobEffectCategory.BENEFICIAL, 0xCFC8B0) {
                @Override public void fillEffectCures(java.util.Set<net.neoforged.neoforge.common.EffectCure> c, net.minecraft.world.effect.MobEffectInstance i) {} });

    private ModEffects() {}
}
