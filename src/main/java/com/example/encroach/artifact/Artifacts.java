package com.example.encroach.artifact;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.lang.reflect.Method;
import java.util.*;

/**
 * 아티팩트 (12/7) — Curios '아티팩트' 칸(3칸, data/encroach/curios/slots/artifact.json)에 넣으면 능력이 붙음.
 * Curios 가 없으면 왼손에 들었을 때 적용. 같은 아티팩트를 여러 개 넣어도 한 번만 적용.
 *  ANOMALY 변이 유물(감염체에서 나옴, 강하지만 부작용) / REAL 현실 장비(약하지만 부작용 없음) / BOSS 보스 전용(확정 드롭)
 * 능력치는 일시 수정치(transient)로 10틱마다 맞춤 → 빼면 바로 사라지고 세이브에 남지 않음.
 */
public final class Artifacts {
    private Artifacts() {}

    public enum Kind { ANOMALY, REAL, BOSS }
    /** 능력치 한 줄: 속성, 값, 방식(ADD_VALUE 더하기 · ADD_MULTIPLIED_BASE 기본값의 몇 배 더하기) */
    public record Mod(Holder<Attribute> attr, double amount, AttributeModifier.Operation op) {}
    public record Def(String id, Kind kind, List<Mod> mods) {}

    private static Mod add(Holder<Attribute> a, double v) { return new Mod(a, v, AttributeModifier.Operation.ADD_VALUE); }
    private static Mod mul(Holder<Attribute> a, double v) { return new Mod(a, v, AttributeModifier.Operation.ADD_MULTIPLIED_BASE); }
    private static Def def(String id, Kind k, Mod... m) { return new Def(id, k, List.of(m)); }

    public static final List<Def> ALL = List.of(
            // ── 변이 유물 (부작용 있음)
            def("pulsing_heartstone", Kind.ANOMALY, add(Attributes.MAX_HEALTH, 6)),                                    // + 배가 빨리 고픔
            def("spore_crystal", Kind.ANOMALY, add(Attributes.MAX_HEALTH, -2)),                                        // 독·허기 효과 무효
            def("tendril_knot", Kind.ANOMALY, mul(Attributes.ATTACK_DAMAGE, 0.2), add(Attributes.ARMOR, -2)),
            def("watcher_eye", Kind.ANOMALY),                                                                          // 야간 투시 + 주변 감염체 빛남, 정신력 감소
            def("blood_amber", Kind.ANOMALY, add(Attributes.MAX_HEALTH, -2)),                                          // 출혈 절반 + 위기 때 저항 II (12/8 흡혈 → 변경)
            def("bone_quill", Kind.ANOMALY, add(Attributes.FALL_DAMAGE_MULTIPLIER, -0.6), add(Attributes.SAFE_FALL_DISTANCE, 3),
                    add(Attributes.JUMP_STRENGTH, 0.08), add(Attributes.ARMOR, -1)),
            def("resonant_shard", Kind.ANOMALY, mul(Attributes.MOVEMENT_SPEED, 0.12)),                                  // 정신력 감소
            // ── 현실 장비 (부작용 없음)
            def("lucky_charm", Kind.REAL, add(Attributes.LUCK, 1.5)),
            def("dog_tags", Kind.REAL, add(Attributes.ARMOR, 1)),                                                       // 정신력 천천히 회복
            def("tactical_gloves", Kind.REAL, mul(Attributes.ATTACK_SPEED, 0.08), mul(Attributes.BLOCK_BREAK_SPEED, 0.15)),
            def("knee_pads", Kind.REAL, add(Attributes.SAFE_FALL_DISTANCE, 2), add(Attributes.SNEAKING_SPEED, 0.15)),
            def("running_insoles", Kind.REAL, mul(Attributes.MOVEMENT_SPEED, 0.05)),
            // ── 보스 전용 (확정 드롭)
            def("grafvitnir_fang", Kind.BOSS, add(Attributes.ATTACK_DAMAGE, 3), mul(Attributes.ATTACK_SPEED, 0.1)),
            def("elder_scale", Kind.BOSS, add(Attributes.OXYGEN_BONUS, 4), add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.5),
                    add(Attributes.SUBMERGED_MINING_SPEED, 0.6), add(Attributes.ARMOR, 2)),
            def("mother_sac", Kind.BOSS, add(Attributes.MAX_HEALTH, 4)));                                             // 계속 재생, 정신력 감소

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EncroachMod.MOD_ID);
    public static final Map<String, DeferredItem<ArtifactItem>> BY_ID = new LinkedHashMap<>();
    static {
        for (Def d : ALL) {
            Rarity r = d.kind() == Kind.BOSS ? Rarity.EPIC : d.kind() == Kind.ANOMALY ? Rarity.RARE : Rarity.UNCOMMON;
            BY_ID.put(d.id(), ITEMS.register(d.id(), () -> new ArtifactItem(d, new Item.Properties().stacksTo(1).rarity(r))));
        }
    }
    public static List<ItemStack> creative() {
        List<ItemStack> l = new ArrayList<>();
        for (var h : BY_ID.values()) l.add(new ItemStack(h.get()));
        return l;
    }

    public static void init(IEventBus modBus) {
        ITEMS.register(modBus);
        NeoForge.EVENT_BUS.addListener(Artifacts::onTick);
        NeoForge.EVENT_BUS.addListener(Artifacts::onDrops);
    }

    // ---------------------------------------------------------------- 몸에 지닌 아티팩트
    private static Boolean curios;
    private static Method getInv, getStacksHandler, getStacks;

    /** 아티팩트 칸(Curios) 또는 왼손(Curios 없을 때)에 있는 아티팩트 id */
    public static Set<String> worn(Player p) {
        Set<String> out = new HashSet<>();
        if (curios == null) curios = net.neoforged.fml.ModList.get().isLoaded("curios");
        if (curios) {
            try {
                if (getInv == null) getInv = Class.forName("top.theillusivec4.curios.api.CuriosApi").getMethod("getCuriosInventory", LivingEntity.class);
                Object o = getInv.invoke(null, p);
                Object h = o instanceof Optional<?> op ? op.orElse(null) : null;
                if (h != null) {
                    if (getStacksHandler == null) getStacksHandler = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler").getMethod("getStacksHandler", String.class);
                    Object sh = getStacksHandler.invoke(h, "artifact");
                    Object s = sh instanceof Optional<?> op2 ? op2.orElse(null) : null;
                    if (s != null) {
                        if (getStacks == null) getStacks = Class.forName("top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler").getMethod("getStacks");
                        if (getStacks.invoke(s) instanceof IItemHandler ih)
                            for (int i = 0; i < ih.getSlots(); i++) if (ih.getStackInSlot(i).getItem() instanceof ArtifactItem a) out.add(a.def.id());
                    }
                }
            } catch (Throwable t) {
                curios = false;                                                    // Curios API 가 달라졌으면 왼손 방식으로
            }
            return out;
        }
        if (p.getOffhandItem().getItem() instanceof ArtifactItem a) out.add(a.def.id());
        return out;
    }
    public static boolean has(Player p, String id) { return p instanceof ServerPlayer sp && WORN.getOrDefault(sp, Set.of()).contains(id); }

    private static ResourceLocation modId(String art, int i) { return EncroachMod.id("artifact/" + art + "/" + i); }

    private static final Map<ServerPlayer, Set<String>> WORN = new WeakHashMap<>();

    private static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 0) return;
        Set<String> now = p.isSpectator() ? Set.of() : worn(p);
        WORN.put(p, now);
        for (Def d : ALL) {                                                        // 능력치 맞추기
            boolean on = now.contains(d.id());
            for (int i = 0; i < d.mods().size(); i++) {
                Mod m = d.mods().get(i);
                AttributeInstance ai = p.getAttribute(m.attr());
                if (ai == null) continue;
                ResourceLocation id = modId(d.id(), i);
                if (on) { if (!ai.hasModifier(id)) ai.addOrUpdateTransientModifier(new AttributeModifier(id, m.amount(), m.op())); }
                else if (ai.hasModifier(id)) ai.removeModifier(id);
            }
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        if (now.isEmpty()) return;
        boolean sec = p.tickCount % 20 == 0;
        if (now.contains("pulsing_heartstone") && sec) p.causeFoodExhaustion(0.08F);                     // 심장이 너무 뜀 → 빨리 배고픔
        if (now.contains("spore_crystal")) { p.removeEffect(MobEffects.POISON); p.removeEffect(MobEffects.HUNGER); }
        if (now.contains("watcher_eye")) {
            MobEffectInstance nv = p.getEffect(MobEffects.NIGHT_VISION);
            if (nv == null || nv.getDuration() < 220) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false, true));
            if (sec) {
                for (LivingEntity m : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(20), x -> x.getType().is(ModTags.INFECTED)))
                    m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, true, false));
                if (p.tickCount % 40 == 0) sanity(p, -0.15);
            }
        }
        if (now.contains("resonant_shard") && p.tickCount % 40 == 0) sanity(p, -0.1);
        if (now.contains("mother_sac")) {
            MobEffectInstance r = p.getEffect(MobEffects.REGENERATION);
            if (r == null || r.getDuration() < 20) p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, false, true));
            if (p.tickCount % 40 == 0) sanity(p, -0.2);
        }
        if (now.contains("dog_tags") && p.tickCount % 60 == 0) sanity(p, 0.1);
        if (now.contains("blood_amber") && p.getHealth() <= p.getMaxHealth() * 0.3F) {          // 위기: 피가 굳어 버팀 — 저항 II 5초, 60초에 한 번
            long gt = p.level().getGameTime();
            if (gt >= AMBER_CD.getOrDefault(p, 0L)) {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
                AMBER_CD.put(p, gt + 1200);
                p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE, net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 0.6F);
            }
        }
    }
    private static void sanity(Player p, double d) {
        try { com.example.encroach.core.Sanity.add(p, d); } catch (Throwable ignored) {}
    }

    /** 핏빛 호박: 출혈로 잃는 부위 체력 배율 (body.BodyEvents.bleed 에서 씀) */
    public static float bleedMul(LivingEntity e) { return e instanceof Player p && has(p, "blood_amber") ? 0.5F : 1F; }
    private static final Map<ServerPlayer, Long> AMBER_CD = new WeakHashMap<>();

    // ---------------------------------------------------------------- 드롭
    /** 보스 → 전용 아티팩트(확정), 강한 감염체 → 변이 유물 가끔 */
    private static final Map<String, String> BOSS = Map.of(
            "encroach:giant_parasite", "grafvitnir_fang", "encroach:abyssal_elder", "elder_scale", "encroach:colony_mother", "mother_sac");
    private static final Map<String, Float> STRONG = Map.ofEntries(
            Map.entry("encroach:flesh_amalgam", 0.10F), Map.entry("encroach:ropen", 0.08F), Map.entry("encroach:tsuchikorobi", 0.08F),
            Map.entry("encroach:nachzehrer", 0.08F), Map.entry("encroach:corpse_glutton", 0.06F), Map.entry("encroach:tidemaw", 0.08F),
            Map.entry("encroach:infected_golem", 0.06F), Map.entry("encroach:screamer", 0.05F), Map.entry("encroach:tentacle_binder", 0.05F),
            Map.entry("encroach:bile_porter", 0.04F), Map.entry("encroach:resonance_core", 0.5F), Map.entry("encroach:brood_carrier", 0.04F));

    private static void onDrops(LivingDropsEvent e) {
        LivingEntity v = e.getEntity();
        if (v.level().isClientSide || !(e.getSource().getEntity() instanceof Player)) return;
        String type = BuiltInRegistries.ENTITY_TYPE.getKey(v.getType()).toString();
        String art = BOSS.get(type);
        if (art == null) {
            Float ch = STRONG.get(type);
            if (ch == null || v.getRandom().nextFloat() >= ch) return;
            art = "encroach:resonance_core".equals(type) ? "resonant_shard" : randomAnomaly(v.getRandom());
        }
        var h = BY_ID.get(art);
        if (h == null) return;
        ItemEntity it = new ItemEntity(v.level(), v.getX(), v.getY() + 0.5, v.getZ(), new ItemStack(h.get()));
        it.setDefaultPickUpDelay();
        e.getDrops().add(it);
    }
    public static String randomAnomaly(net.minecraft.util.RandomSource r) {
        List<String> l = new ArrayList<>();
        for (Def d : ALL) if (d.kind() == Kind.ANOMALY && !d.id().equals("resonant_shard")) l.add(d.id());
        return l.get(r.nextInt(l.size()));
    }
    public static String randomReal(net.minecraft.util.RandomSource r) {
        List<String> l = new ArrayList<>();
        for (Def d : ALL) if (d.kind() == Kind.REAL) l.add(d.id());
        return l.get(r.nextInt(l.size()));
    }
}
