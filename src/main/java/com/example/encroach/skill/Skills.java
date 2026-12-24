package com.example.encroach.skill;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 분야별 지식·기술 (좀보이드식). 플레이어마다 분야별 경험치 + 읽은 데이터칩(Vol.1~5).
 *  레벨: 경험치표(설정)로 0~10. 지식 = max(레벨, 읽은 가장 높은 Vol × 2) — 의료 단말기 정보는 지식으로 풀림
 *  경험치 배율: 지금 레벨 구간의 데이터칩(Vol)을 읽었으면 그 배율 (좀보이드 기술서처럼)
 *  실제 효과·경험치 얻는 행동은 SkillConfig 참고. 데이터는 플레이어에 붙어 저장되고 본인 클라이언트로 자동 동기화
 */
public final class Skills {
    private Skills() {}

    // ================================================================ 데이터
    public record Data(List<Float> xp, List<Integer> read) {
        public static final Data EMPTY = new Data(List.of(), List.of());
        public static final Codec<Data> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.FLOAT.listOf().optionalFieldOf("xp", List.of()).forGetter(Data::xp),
                Codec.INT.listOf().optionalFieldOf("read", List.of()).forGetter(Data::read)).apply(i, Data::new));
        public static final StreamCodec<ByteBuf, Data> STREAM = StreamCodec.composite(
                ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list()), Data::xp, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Data::read, Data::new);
        public float xp(Skill s) { return s.ordinal() < xp.size() ? xp.get(s.ordinal()) : 0; }
        public int read(Skill s) { return s.ordinal() < read.size() ? read.get(s.ordinal()) : 0; }
        Data withXp(Skill s, float v) { List<Float> l = pad(xp, 0F); l.set(s.ordinal(), v); return new Data(List.copyOf(l), read); }
        Data withRead(Skill s, int mask) { List<Integer> l = pad(read, 0); l.set(s.ordinal(), mask); return new Data(xp, List.copyOf(l)); }
        private static <T> List<T> pad(List<T> src, T def) { List<T> l = new ArrayList<>(src); while (l.size() < Skill.values().length) l.add(def); return l; }
    }

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EncroachMod.MOD_ID);
    public static final Supplier<AttachmentType<Data>> DATA = ATTACHMENTS.register("skills", () -> AttachmentType.builder(() -> Data.EMPTY)
            .serialize(Data.CODEC)
            .sync((holder, to) -> holder == to, Data.STREAM)
            .copyOnDeath()
            .copyHandler((d, holder, prov) -> SkillConfig.KEEP_ON_DEATH.get() ? d : Data.EMPTY)
            .build());

    public static Data get(Player p) { return p.getData(DATA); }

    // ================================================================ 레벨 · 지식 · 배율
    public static int[] table() { return SkillConfig.ints(SkillConfig.XP_TABLE.get(), 10, 100); }
    public static int level(float xp) {
        int[] t = table(); int l = 0;
        while (l < Skill.MAX && xp >= t[l]) { xp -= t[l]; l++; }
        return l;
    }
    /** 지금 레벨 안에서 다음 레벨까지 진행 0~1 */
    public static float progress(float xp) {
        int[] t = table(); int l = 0;
        while (l < Skill.MAX && xp >= t[l]) { xp -= t[l]; l++; }
        return l >= Skill.MAX ? 1 : xp / t[l];
    }
    public static int level(Player p, Skill s) { return level(get(p).xp(s)); }
    /** 가장 높이 읽은 데이터칩 Vol (0 = 없음) */
    public static int topVol(Data d, Skill s) { int m = d.read(s), v = 0; for (int i = 1; i <= Skill.VOLS; i++) if ((m & (1 << i)) != 0) v = i; return v; }
    /** 지식 = 레벨과 읽은 데이터칩 중 높은 쪽 (Vol.v 를 읽으면 지식 2v) */
    public static int knowledge(Data d, Skill s) { return Math.min(Skill.MAX, Math.max(level(d.xp(s)), topVol(d, s) * 2)); }
    public static int knowledge(Player p, Skill s) { return knowledge(get(p), s); }
    public static boolean hasRead(Data d, Skill s, int vol) { return (d.read(s) & (1 << vol)) != 0; }
    public static int chipMult(int vol) { return SkillConfig.ints(SkillConfig.CHIP_MULT.get(), 5, 1)[Math.max(1, Math.min(5, vol)) - 1]; }
    /** 지금 레벨에서 경험치 배율 (그 구간 데이터칩을 읽었으면 칩 배율) */
    public static double mult(Data d, Skill s) {
        int lv = level(d.xp(s)), v = Skill.volFor(lv);
        return SkillConfig.XP_MULT.get() * (hasRead(d, s, v) ? chipMult(v) : 1);
    }

    // ================================================================ 경험치 · 읽기
    public static void xp(Player pl, Skill s, double base) {
        if (!(pl instanceof ServerPlayer p) || base <= 0 || p.isSpectator()) return;
        Data d = get(p);
        float cur = d.xp(s);
        int before = level(cur);
        if (before >= Skill.MAX) return;
        float next = (float) (cur + base * mult(d, s));
        p.setData(DATA, d.withXp(s, next));
        int after = level(next);
        if (after > before) {
            p.displayClientMessage(Component.translatable("message.encroach.skill_up", Component.translatable("skill.encroach." + s.id), after)
                    .withStyle(s.medical ? ChatFormatting.AQUA : ChatFormatting.GOLD), true);
            p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.4F + after * 0.04F);
            if (s == Skill.FITNESS) refreshFitness(p);
        }
    }

    /** 데이터칩을 다 읽었을 때. 이미 읽었으면 false */
    public static boolean read(ServerPlayer p, Skill s, int vol) {
        Data d = get(p);
        if (hasRead(d, s, vol)) return false;
        p.setData(DATA, d.withRead(s, d.read(s) | (1 << vol)));
        return true;
    }

    // ================================================================ 의료 효과 (다른 코드에서 부름)
    /** 감염학: 균사 침투가 쌓이는 것을 막았는가 (막지 못하면 감염학 경험치) */
    public static boolean blocksInfection(LivingEntity e) {
        if (!(e instanceof ServerPlayer p)) return false;
        if (p.getRandom().nextDouble() < level(p, Skill.INFECTION) * SkillConfig.INF_RESIST.get()) return true;
        xp(p, Skill.INFECTION, SkillConfig.XP_INF_HIT.get());
        return false;
    }
    public static int antidoteExtra(LivingEntity e) {
        int at = SkillConfig.INF_EXTRA_AT.get();
        return e instanceof Player p && at > 0 && level(p, Skill.INFECTION) >= at ? 1 : 0;
    }
    /** 독성학: 이번 틱 식중독 진행을 건너뛰는가 */
    public static boolean slowsPoison(Player p) { return p.getRandom().nextDouble() < level(p, Skill.TOXICOLOGY) * SkillConfig.TOX_SLOW.get(); }
    public static int firstAidMax(Player p, int base) {
        int at = SkillConfig.TOX_FIRSTAID_AT.get();
        return base + (at > 0 && level(p, Skill.TOXICOLOGY) >= at ? 1 : 0);
    }
    public static boolean resistsFood(Player p) {
        int at = SkillConfig.TOX_IMMUNE_AT.get();
        return at > 0 && level(p, Skill.TOXICOLOGY) >= at && p.getRandom().nextDouble() < SkillConfig.TOX_IMMUNE.get();
    }
    /** 약리학: 약물 효과 시간 (부작용은 줄고 좋은 효과는 늘어남) */
    public static int drugTicks(Player p, int ticks, boolean good) {
        int lv = level(p, Skill.PHARMA);
        double k = good ? 1 + lv * SkillConfig.PHARMA_GOOD.get() : Math.max(0.1, 1 - lv * SkillConfig.PHARMA_BAD.get());
        return Math.max(1, (int) Math.round(ticks * k));
    }

    // ================================================================ 이벤트
    private static final ResourceLocation FIT_SPEED = EncroachMod.id("skill_fitness_speed"), FIT_HP = EncroachMod.id("skill_fitness_health");

    public static void init(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(Skills::onDamage);
        NeoForge.EVENT_BUS.addListener(Skills::onDeath);
        NeoForge.EVENT_BUS.addListener(Skills::onHeal);
        NeoForge.EVENT_BUS.addListener(Skills::onTarget);
        NeoForge.EVENT_BUS.addListener(Skills::onTick);
        NeoForge.EVENT_BUS.addListener(Skills::onCraft);
        NeoForge.EVENT_BUS.addListener(Skills::onSmelt);
        NeoForge.EVENT_BUS.addListener(Skills::onEat);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) refreshFitness(p); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) refreshFitness(p); });
    }

    /** 근접 전투 · 사격: 피해 보너스 + 경험치 */
    private static void onDamage(LivingIncomingDamageEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || e.getEntity() == p || e.getEntity() instanceof ArmorStand) return;
        if (e.getSource().getDirectEntity() == p) {
            e.setAmount(e.getAmount() * (float) (1 + level(p, Skill.MELEE) * SkillConfig.MELEE_DMG.get()));
            if (e.getAmount() > 0) xp(p, Skill.MELEE, SkillConfig.XP_MELEE.get());
        } else if (e.getSource().getDirectEntity() instanceof Projectile) {
            e.setAmount(e.getAmount() * (float) (1 + level(p, Skill.FIREARMS) * SkillConfig.GUN_DMG.get()));
            if (e.getAmount() > 0) xp(p, Skill.FIREARMS, SkillConfig.XP_GUN.get());
        }
    }

    private static void onDeath(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !InfectedHumanEntity.isInfected(e.getEntity())) return;
        xp(p, e.getSource().getDirectEntity() == p ? Skill.MELEE : Skill.FIREARMS, SkillConfig.XP_KILL.get());
    }

    /** 진단: 회복량 + */
    private static void onHeal(LivingHealEvent e) {
        if (e.getEntity() instanceof Player p) e.setAmount(e.getAmount() * (float) (1 + level(p, Skill.DIAGNOSIS) * SkillConfig.DIAG_HEAL.get()));
    }

    /** 은신: 감염체가 멀리서 나를 알아채지 못함 (웅크리면 더 가까이 와야 알아챔). 먼저 때린 상대는 숨을 수 없음 */
    private static void onTarget(LivingChangeTargetEvent e) {
        if (!(e.getNewAboutToBeSetTarget() instanceof ServerPlayer p) || !InfectedHumanEntity.isInfected(e.getEntity())) return;
        if (com.example.encroach.AiConfig.ENABLED.get()) return;                       // 2-4 B: 은신은 공통 AI 감지(시야 −4%/레벨 · 발소리 −5%/레벨)가 맡음
        LivingEntity m = e.getEntity();
        if (m.getLastHurtByMob() == p || (m instanceof Mob mob && mob.getTarget() == p)) return;
        int lv = level(p, Skill.STEALTH);
        if (lv <= 0) return;
        double range = m.getAttribute(Attributes.FOLLOW_RANGE) != null ? m.getAttributeValue(Attributes.FOLLOW_RANGE) : 16;
        double k = 1 - lv * (p.isCrouching() ? SkillConfig.STEALTH_SNEAK.get() : SkillConfig.STEALTH_WALK.get());
        if (m.distanceTo(p) > range * Math.max(0.1, k)) e.setCanceled(true);
    }

    /** 1초마다: 체력 단련(달리기) · 은신(웅크려 들키지 않음) 경험치. 10초마다 체력 단련 능력치 갱신 */
    private static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.isAlive() || p.tickCount % 20 != 0) return;
        if (p.isSprinting()) xp(p, Skill.FITNESS, SkillConfig.XP_FIT.get());
        if (p.isCrouching()) {
            boolean near = false, seen = false;
            for (Mob m : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(16), x -> x.isAlive() && InfectedHumanEntity.isInfected(x))) {
                near = true;
                if (m.getTarget() == p) { seen = true; break; }
            }
            if (near && !seen) xp(p, Skill.STEALTH, SkillConfig.XP_STEALTH.get());
        }
        if (p.tickCount % 200 == 0) refreshFitness(p);
    }

    public static void refreshFitness(ServerPlayer p) {
        int lv = level(p, Skill.FITNESS);
        AttributeInstance sp = p.getAttribute(Attributes.MOVEMENT_SPEED), hp = p.getAttribute(Attributes.MAX_HEALTH);
        if (sp != null) {
            sp.removeModifier(FIT_SPEED);
            if (lv > 0) sp.addTransientModifier(new AttributeModifier(FIT_SPEED, lv * SkillConfig.FIT_SPEED.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        if (hp != null) {
            hp.removeModifier(FIT_HP);
            if (lv > 0) hp.addTransientModifier(new AttributeModifier(FIT_HP, lv * SkillConfig.FIT_HEALTH.get(), AttributeModifier.Operation.ADD_VALUE));
            if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        }
    }

    /** 제작: 경험치 + 확률로 결과물 하나 더 */
    private static void onCraft(PlayerEvent.ItemCraftedEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ItemStack r = e.getCrafting();
        if (r.isEmpty()) return;
        boolean mod = EncroachMod.MOD_ID.equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(r.getItem()).getNamespace());
        xp(p, Skill.CRAFTING, SkillConfig.XP_CRAFT.get() * (mod ? 3 : 1));
        if (r.getMaxStackSize() > 1 && p.getRandom().nextDouble() < level(p, Skill.CRAFTING) * SkillConfig.CRAFT_BONUS.get()) {
            ItemStack extra = r.copyWithCount(1);
            if (!p.getInventory().add(extra)) p.drop(extra, false);
            p.displayClientMessage(Component.translatable("message.encroach.craft_bonus").withStyle(ChatFormatting.GOLD), true);
        }
    }

    /** 요리 스킬은 평소 비활성 — kitchen_diary 모드가 있을 때만 활성 */
    private static boolean cookingActive() { return net.neoforged.fml.ModList.get().isLoaded("kitchen_diary"); }

    /** 요리: 음식을 구워 꺼낼 때 경험치 (kitchen_diary 있을 때만) */
    private static void onSmelt(PlayerEvent.ItemSmeltedEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getSmelting().has(DataComponents.FOOD) && cookingActive())
            xp(p, Skill.COOKING, SkillConfig.XP_COOK.get() * Math.max(1, e.getSmelting().getCount()));
    }

    /** 요리: 먹은 음식이 더 많이 참 (kitchen_diary 있을 때만) */
    private static void onEat(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !cookingActive()) return;
        FoodProperties fp = e.getItem().getFoodProperties(p);
        int lv = level(p, Skill.COOKING);
        if (fp == null || lv <= 0) return;
        double k = lv * SkillConfig.COOK_FOOD.get();
        FoodData fd = p.getFoodData();
        fd.setFoodLevel(Math.min(20, fd.getFoodLevel() + (int) Math.round(fp.nutrition() * k)));
        fd.setSaturation((float) Math.min(fd.getFoodLevel(), fd.getSaturationLevel() + fp.saturation() * k));
    }
}
