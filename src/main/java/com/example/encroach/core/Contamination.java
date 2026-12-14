package com.example.encroach.core;

import com.example.encroach.ContaminationConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.effect.ModEffects;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * 음식 오염 · 식중독.
 *
 *  오염: 아이템 데이터 컴포넌트 encroach:contaminated. 한 번 붙으면 떼는 방법이 없음(정화 불가 — 화로에 태우거나 버릴 것).
 *        컴포넌트가 다르므로 정상 음식과 겹쳐지지 않음. 태그 encroach:sealed_food(밀봉 용기·통조림)는 오염되지 않음.
 *  식중독: 오염된 음식을 먹으면 시작. 치료하지 않으면 시간이 지나며 단계가 오름 (우유로 안 풀림).
 *        1 식중독(즉시)  허기 + 주기적 메스꺼움 + 음식이 절반만 참          → 구급약·해독 주사
 *        2 탈수·쇠약(2분) 나약함 + 채굴 피로 + 배고픔이 빨리 줄어듦          → 구급약·해독 주사
 *        3 고열(5분)    주기적 독 피해 + 느려짐 + 화면 가장자리가 붉게 일렁임 → 해독 주사만
 *        4 감염 진행(10분) 3단계 그대로 + 1분마다 감염 판정                  → 해독 주사만
 *  감염: 결과(변이 등)는 보류. '감염됨' 표시(플레이어 데이터)와 {@link FoodInfectionEvent} 만 만듦.
 *  부식(장비·총): 보류 — {@link #corrode} 자리만 열어 둠.
 */
public final class Contamination {
    private Contamination() {}

    // ================================================================== 등록
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EncroachMod.MOD_ID);
    /** 오염된 음식 (값 없음: 붙어 있으면 오염) */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> CONTAMINATED = COMPONENTS.registerComponentType("contaminated",
            b -> b.persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE)));

    /** 데이터칩(기술서): 어느 분야의 몇 권인지 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.example.encroach.item.SkillChipItem.Chip>> SKILL_CHIP = COMPONENTS.registerComponentType("skill_chip",
            b -> b.persistent(com.example.encroach.item.SkillChipItem.Chip.CODEC).networkSynchronized(com.example.encroach.item.SkillChipItem.Chip.STREAM));

    /** 지역 지도 칩: 어느 도시 지도인지 (요구 #187) */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.example.encroach.item.MapChipItem.MapChip>> MAP_CHIP = COMPONENTS.registerComponentType("map_chip",
            b -> b.persistent(com.example.encroach.item.MapChipItem.MapChip.CODEC).networkSynchronized(com.example.encroach.item.MapChipItem.MapChip.STREAM));

    /** 신선식품의 만든 시각 (food.Foods — 부패) */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.example.encroach.food.Foods.Fresh>> FRESH = COMPONENTS.registerComponentType("fresh",
            b -> b.persistent(com.example.encroach.food.Foods.Fresh.CODEC).networkSynchronized(com.example.encroach.food.Foods.Fresh.STREAM));
    /** 상한 음식이 원래 무엇이었는지 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.resources.ResourceLocation>> SPOILED_FROM = COMPONENTS.registerComponentType("spoiled_from",
            b -> b.persistent(net.minecraft.resources.ResourceLocation.CODEC).networkSynchronized(net.minecraft.resources.ResourceLocation.STREAM_CODEC));

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EncroachMod.MOD_ID);
    /** 플레이어 식중독 상태 (월드에 저장, 죽으면 사라짐) */
    public static final Supplier<AttachmentType<Poison>> POISON = ATTACHMENTS.register("food_poisoning",
            () -> AttachmentType.builder(() -> Poison.NONE).serialize(Poison.CODEC).build());

    /** 밀봉 용기·통조림: 오염되지 않는 음식 */
    public static final TagKey<Item> SEALED = TagKey.create(Registries.ITEM, EncroachMod.id("sealed_food"));

    public static void init(IEventBus modBus) {
        COMPONENTS.register(modBus);
        ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(Contamination::onEat);
        NeoForge.EVENT_BUS.addListener(Contamination::onPlayerTick);
    }

    /**
     * 식중독 상태. t = 오염 음식을 먹은 뒤 지난 틱(-1 = 걸리지 않음), immune = 해독 주사 면역 남은 틱,
     * infected = 4단계 감염 판정에 걸렸는지(결과는 보류), stage = 지금 단계(0~4, 표시·변화 감지용)
     */
    public record Poison(int t, int immune, boolean infected, int stage) {
        public static final Poison NONE = new Poison(-1, 0, false, 0);
        public static final Codec<Poison> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("t").forGetter(Poison::t),
                Codec.INT.optionalFieldOf("immune", 0).forGetter(Poison::immune),
                Codec.BOOL.optionalFieldOf("infected", false).forGetter(Poison::infected),
                Codec.INT.optionalFieldOf("stage", 0).forGetter(Poison::stage)).apply(i, Poison::new));
        public boolean sick() { return t >= 0; }
    }

    /** 4단계 감염 판정에 걸렸을 때 (NeoForge 이벤트 버스). 감염 결과는 나중에 이 이벤트를 받아 만들면 됨 */
    public static class FoodInfectionEvent extends Event {
        private final ServerPlayer player;
        public FoodInfectionEvent(ServerPlayer player) { this.player = player; }
        public ServerPlayer getPlayer() { return player; }
    }

    // ================================================================== 오염
    public static boolean isContaminated(ItemStack s) { return !s.isEmpty() && s.has(CONTAMINATED.get()); }

    /** 오염될 수 있는 음식인지 (음식이고, 밀봉되지 않았고, 아직 오염되지 않음) */
    public static boolean canContaminate(ItemStack s) {
        return !s.isEmpty() && s.has(DataComponents.FOOD) && !s.is(SEALED) && !isContaminated(s);
    }

    /** 오염 감염체의 공격이 맞았을 때 부름: 설정 확률로 음식 오염. 반환: 오염된 칸 수 */
    public static int onContaminatingHit(LivingEntity target, RandomSource r) { return onContaminatingHit(target, r, ContaminationConfig.HIT_CHANCE.get()); }
    public static int onContaminatingHit(LivingEntity target, RandomSource r, double chance) {
        return target instanceof ServerPlayer p && r.nextDouble() < chance ? contaminate(p, r) : 0;
    }
    private static final DustParticleOptions BILE_FX = new DustParticleOptions(new Vector3f(0.624F, 0.682F, 0.290F), 1.4F);   // #9FAE4A
    private static final DustParticleOptions BILE_FX2 = new DustParticleOptions(new Vector3f(0.369F, 0.420F, 0.133F), 1.0F);  // #5E6B22
    /** 땅에 떨어진 음식 아이템을 오염 (담즙 웅덩이에 닿음). 반환: 오염됐는지 */
    public static boolean contaminateItem(net.minecraft.world.entity.item.ItemEntity it) {
        ItemStack s = it.getItem();
        if (!canContaminate(s)) return false;
        ItemStack c = s.copy(); c.set(CONTAMINATED.get(), Unit.INSTANCE); it.setItem(c);
        if (it.level() instanceof ServerLevel sl) sl.sendParticles(BILE_FX, it.getX(), it.getY() + 0.2, it.getZ(), 6, 0.15, 0.1, 0.15, 0.0);
        return true;
    }

    /** 인벤토리(손에 든 것 포함)의 음식 칸 1~3개를 무작위로 골라 묶음째 오염. 반환: 오염된 칸 수 */
    public static int contaminate(ServerPlayer p, RandomSource r) {
        List<ItemStack> foods = new ArrayList<>();
        for (ItemStack s : p.getInventory().items) if (canContaminate(s)) foods.add(s);
        for (ItemStack s : p.getInventory().offhand) if (canContaminate(s)) foods.add(s);
        if (foods.isEmpty()) return 0;
        Collections.shuffle(foods, new java.util.Random(r.nextLong()));
        int lo = ContaminationConfig.SLOTS_MIN.get(), hi = Math.max(lo, ContaminationConfig.SLOTS_MAX.get());
        int n = Math.min(foods.size(), lo + r.nextInt(hi - lo + 1));
        for (int i = 0; i < n; i++) foods.get(i).set(CONTAMINATED.get(), Unit.INSTANCE);
        // 알림: 질척한 소리 + 몸 주변 담즙색 입자(#9FAE4A) + 화면 가장자리가 0.5초 누렇게 번짐
        ServerLevel sl = p.serverLevel();
        sl.playSound(null, p.getX(), p.getY(), p.getZ(), com.example.encroach.sound.ModSounds.BILE_SQUELCH.get(), SoundSource.PLAYERS, 1.0F, 0.9F + r.nextFloat() * 0.2F);
        sl.sendParticles(BILE_FX, p.getX(), p.getY() + 1.0, p.getZ(), 30, 0.35, 0.5, 0.35, 0.0);
        sl.sendParticles(BILE_FX2, p.getX(), p.getY() + 0.8, p.getZ(), 16, 0.3, 0.3, 0.3, 0.0);
        p.addEffect(new MobEffectInstance(com.example.encroach.effect.ModEffects.BILE_SPLASH, 10, 0, false, false, false));
        p.displayClientMessage(Component.translatable("message.encroach.food_contaminated", n).withStyle(ChatFormatting.DARK_PURPLE), true);
        return n;
    }

    /** 장비·총 부식: 보류 (나중에 여기서 내구도·성능 저하를 만들면 됨). 지금은 아무것도 하지 않음 */
    public static int corrode(ServerPlayer p, RandomSource r) { return 0; }

    // ================================================================== 식중독
    public static Poison poison(Player p) { return p.getData(POISON); }

    public static int stageOf(int t) {
        if (t < 0) return 0;
        if (t >= ContaminationConfig.STAGE4_AT.get()) return 4;
        if (t >= ContaminationConfig.STAGE3_AT.get()) return 3;
        if (t >= ContaminationConfig.STAGE2_AT.get()) return 2;
        return 1;
    }

    /** 오염 음식을 먹었을 때 (이미 걸려 있으면 단계는 그대로 이어짐) */
    public static void startPoisoning(ServerPlayer p) {
        Poison s = poison(p);
        if (s.immune() > 0) return;
        if (s.sick()) return;
        if (com.example.encroach.skill.Skills.resistsFood(p)) {                                // 독성학 고레벨: 오염 음식을 알아보고 탈이 나지 않음
            p.displayClientMessage(Component.translatable("message.encroach.food_resisted").withStyle(ChatFormatting.GREEN), true);
            return;
        }
        p.setData(POISON, new Poison(0, s.immune(), s.infected(), 1));
        applyIcon(p, 1);
        p.displayClientMessage(Component.translatable("message.encroach.food_poisoned").withStyle(ChatFormatting.DARK_GREEN), true);
    }

    /**
     * 치료: maxStage 이하 단계면 식중독을 없앰. immuneTicks > 0 이면 그동안 오염 음식 면역.
     * 반환: 고쳤으면 true (단계가 높아 못 고치면 false)
     */
    public static boolean cure(LivingEntity e, int maxStage, int immuneTicks) {
        if (!(e instanceof Player p)) return false;
        Poison s = poison(p);
        int st = stageOf(s.t());
        boolean ok = st <= maxStage;
        if (ok && s.sick()) {
            p.removeEffect(ModEffects.FOOD_POISONING);
            p.removeEffect(MobEffects.HUNGER); p.removeEffect(MobEffects.CONFUSION); p.removeEffect(MobEffects.WEAKNESS);
            p.removeEffect(MobEffects.DIG_SLOWDOWN); p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        }
        p.setData(POISON, new Poison(ok ? -1 : s.t(), Math.max(s.immune(), immuneTicks), s.infected(), ok ? 0 : st));
        return ok;
    }

    private static void onEat(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ItemStack eaten = e.getItem();                                   // 먹기 전 묶음의 복사본
        FoodProperties fp = eaten.getFoodProperties(p);
        if (fp == null) return;
        boolean bad = isContaminated(eaten);
        if (bad) startPoisoning(p);
        // 1단계: 음식이 절반만 참 (방금 먹은 오염 음식 포함)
        if (stageOf(poison(p).t()) == 1) {
            double cut = 1.0 - ContaminationConfig.FOOD_FACTOR.get();
            FoodData fd = p.getFoodData();
            fd.setFoodLevel(Math.max(0, fd.getFoodLevel() - (int) Math.round(fp.nutrition() * cut)));
            fd.setSaturation((float) Math.max(0, fd.getSaturationLevel() - fp.saturation() * cut));
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.isAlive()) return;
        Poison s = poison(p);
        if (!s.sick() && s.immune() <= 0) return;
        int immune = Math.max(0, s.immune() - 1);
        if (!s.sick()) { p.setData(POISON, new Poison(-1, immune, s.infected(), 0)); return; }
        int t = s.t() + (com.example.encroach.skill.Skills.slowsPoison(p) ? 0 : 1), st = stageOf(t);           // 독성학: 진행이 느려짐
        boolean infected = s.infected();
        if (st != s.stage()) {
            applyIcon(p, st);
            if (st > s.stage() && st > 1) com.example.encroach.skill.Skills.xp(p, com.example.encroach.skill.Skill.TOXICOLOGY, com.example.encroach.skill.SkillConfig.XP_TOX_STAGE.get());
            if (st > 1) p.displayClientMessage(Component.translatable("message.encroach.food_poisoning_stage" + st).withStyle(st >= 3 ? ChatFormatting.RED : ChatFormatting.GOLD), true);
        }
        if (t % 20 == 0) {                                                  // 1초마다 증상
            switch (st) {
                case 1 -> {
                    p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 40, 0, false, false, false));
                    int every = ContaminationConfig.NAUSEA_EVERY.get();
                    if (t % every < 20 && ContaminationConfig.NAUSEA_TICKS.get() > 0)
                        p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, ContaminationConfig.NAUSEA_TICKS.get(), 0, false, false, false));
                }
                case 2 -> {
                    p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, false, false));
                    p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 40, 0, false, false, false));
                    p.causeFoodExhaustion(ContaminationConfig.STAGE2_EXHAUSTION.get().floatValue());
                }
                default -> {
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false, false));
                    p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, false, false));
                }
            }
        }
        if (st >= 3) {
            int since = t - ContaminationConfig.STAGE3_AT.get();
            if (since > 0 && since % ContaminationConfig.FEVER_EVERY.get() == 0 && p.getHealth() > 1.0F) {
                float dmg = (float) Math.min(ContaminationConfig.FEVER_DAMAGE.get(), p.getHealth() - 1.0F);
                if (dmg > 0) p.hurt(p.damageSources().magic(), dmg);
            }
        }
        if (st >= 4) {                                                       // 감염 진행: 판정마다 확률로 균사 침투 1단계가 쌓임
            int since = t - ContaminationConfig.STAGE4_AT.get();
            if (since > 0 && since % ContaminationConfig.INFECT_EVERY.get() == 0 && p.getRandom().nextDouble() < ContaminationConfig.INFECT_CHANCE.get()) {
                com.example.encroach.effect.MyceliumEffect.stack(p);
                if (!infected) {
                    infected = true;
                    p.displayClientMessage(Component.translatable("message.encroach.food_infected").withStyle(ChatFormatting.DARK_RED), true);
                    NeoForge.EVENT_BUS.post(new FoodInfectionEvent(p));
                }
            }
        }
        p.setData(POISON, new Poison(t, immune, infected, st));
    }

    /** 상태 표시 아이콘 (단계 = 세기+1). 우유로 지워지지 않음 */
    private static void applyIcon(ServerPlayer p, int stage) {
        p.removeEffect(ModEffects.FOOD_POISONING);
        if (stage > 0) p.addEffect(new MobEffectInstance(ModEffects.FOOD_POISONING, MobEffectInstance.INFINITE_DURATION, stage - 1, false, false, true));
    }

    /** 이 플레이어가 음식 감염 판정에 걸렸는지 (결과는 보류) */
    public static boolean infected(Player p) { return poison(p).infected(); }
}
