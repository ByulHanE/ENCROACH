package com.example.encroach.survival;

import com.example.encroach.EncroachMod;
import com.example.encroach.network.SurvivalPayloads;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** 요구 #220 지구력 · 수분 · 에너지 — 데이터 붙임 · 값 읽기 · 아이템 표 · 동기화 · 탈수 피해 */
public final class Survival {
    private Survival() {}
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EncroachMod.MOD_ID);
    public static final Supplier<AttachmentType<SurvivalState>> STATE = ATTACHMENTS.register("survival", () -> AttachmentType.serializable(SurvivalState::new).build());
    public static final ResourceKey<DamageType> DEHYDRATION = ResourceKey.create(Registries.DAMAGE_TYPE, EncroachMod.id("dehydration"));

    /** 클라 쪽 거울 (서버가 보낸 값 — 공용 코드에서도 읽을 수 있게 여기 둠) */
    public static float clientStamina = 100, clientStaminaMax = 100, clientHydration = 100, clientHydrationMax = 100;
    public static boolean clientExhausted, clientHas, clientBoosting, clientStaminaOn = true;
    /** 서버 설정 값 (멀티에서는 서버 값 — 클라가 점프 판정에 씀) */
    public static float clientJumpCost = 6, clientJumpMul = 0.6F;
    public static final net.minecraft.resources.ResourceLocation FAST_RUN = EncroachMod.id("fast_run");

    /** 서버: 지금 빠른 달리기 중인가 (발소리 · 다리 부상 판정에 씀) */
    public static boolean fastRunning(Player p) {
        if (p.level().isClientSide) return clientBoosting;
        SurvivalState s = p.hasData(STATE) ? p.getData(STATE) : null;
        return s != null && s.boosting;
    }

    public static SurvivalState state(Player p) {
        SurvivalState s = p.getData(STATE);
        s.init();
        return s;
    }
    public static float maxStamina() { return (float) (double) SurvivalConfig.ST_MAX.get(); }
    public static float maxHydration() { return (float) (double) SurvivalConfig.HY_MAX.get(); }
    /** 에너지 0~100 (바닐라 허기 × 5) */
    public static float energy(Player p) { return p.getFoodData().getFoodLevel() * 5F; }

    /** 지구력 쓰기 (지쳤으면 0 에서 멈춤) */
    public static void spend(Player p, SurvivalState s, float amount) {
        if (!SurvivalConfig.STAMINA.get() || amount <= 0 || p.getAbilities().instabuild || p.isSpectator()) return;
        s.stamina = Math.max(0, s.stamina - amount);
        s.regenWait = (int) Math.round(SurvivalConfig.ST_DELAY.get() * 20);
        if (s.stamina <= 0) s.exhausted = true;
    }
    public static void addHydration(SurvivalState s, float v) { s.hydration = Math.max(0, Math.min(maxHydration(), s.hydration + v)); }
    public static void addStamina(SurvivalState s, float v) {
        s.stamina = Math.max(0, Math.min(maxStamina(), s.stamina + v));
        if (s.exhausted && s.stamina >= SurvivalConfig.ST_RESUME.get()) s.exhausted = false;
    }

    // ---------------------------------------------------------------- 아이템 표 ("id=양")
    private static List<? extends String> drinkSrc, stSrc;
    private static Map<String, Float> drinks = Map.of(), stItems = Map.of();
    static Map<String, Float> parse(List<? extends String> l) {
        Map<String, Float> m = new HashMap<>();
        for (String e : l) {
            int i = e.indexOf('=');
            if (i <= 0) continue;
            try { m.put(e.substring(0, i).trim(), Float.parseFloat(e.substring(i + 1).trim())); } catch (NumberFormatException ignored) {}
        }
        return m;
    }
    /** 12/7 에 추가한 음식의 수분·지구력 기본값 (설정 drinks / items 에 같은 id 를 적으면 그 값이 우선) */
    static final java.util.Map<String, Float> EXTRA_DRINKS = java.util.Map.ofEntries(
            java.util.Map.entry("encroach:canned_green_tea", 40F), java.util.Map.entry("encroach:hot_rod", 15F), java.util.Map.entry("encroach:cola", 22F),
            java.util.Map.entry("encroach:milk_carton", 30F), java.util.Map.entry("encroach:vodka", -12F), java.util.Map.entry("encroach:whiskey", -10F),
            java.util.Map.entry("encroach:canned_beer", 10F), java.util.Map.entry("encroach:canned_tomato_soup", 12F), java.util.Map.entry("encroach:canned_beef_stew", 6F),
            java.util.Map.entry("encroach:canned_herring", -3F), java.util.Map.entry("encroach:canned_duck_pate", -2F), java.util.Map.entry("encroach:beef_jerky", -8F),
            java.util.Map.entry("encroach:braised_fish", 6F), java.util.Map.entry("encroach:baguette", -3F));
    static final java.util.Map<String, Float> EXTRA_STAMINA = java.util.Map.of(
            "encroach:hot_rod", 80F, "encroach:cola", 15F, "encroach:beef_jerky", 15F, "encroach:canned_green_tea", 10F);
    public static float drinkValue(ItemStack st) {
        var src = SurvivalConfig.HY_DRINKS.get();
        if (src != drinkSrc) { drinks = parse(src); drinkSrc = src; }
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
        Float v = drinks.get(id);
        if (v == null) v = EXTRA_DRINKS.get(id);                                  // 12/7 새 음식 — 예전 설정 파일에 없어도 기본값
        if (v != null) return v;
        if (st.is(net.minecraft.world.item.Items.POTION)) {
            var pc = st.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
            boolean water = pc == null || pc.is(net.minecraft.world.item.alchemy.Potions.WATER);
            return (float) (double) (water ? SurvivalConfig.HY_WATER_BOTTLE.get() : SurvivalConfig.HY_POTION.get());
        }
        return 0;
    }
    public static float staminaValue(ItemStack st) {
        var src = SurvivalConfig.ST_ITEMS.get();
        if (src != stSrc) { stItems = parse(src); stSrc = src; }
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
        Float v = stItems.get(id);
        if (v == null && !stItems.containsKey(id)) v = EXTRA_STAMINA.get(id);
        return v == null ? 0 : v;
    }

    // ---------------------------------------------------------------- 동기화 · 피해
    public static void sync(ServerPlayer p, SurvivalState s, boolean force) {
        boolean legs = Parkour.legsOk(p), arms = Parkour.armsOk(p);
        float pm = Parkour.costMul(p, s);
        boolean ch = Math.abs(s.stamina - s.sentStamina) >= 0.5F || Math.abs(s.hydration - s.sentHydration) >= 0.1F || s.exhausted != s.sentExhausted || s.boosting != s.sentBoosting
                || legs != s.sentLegsOk || arms != s.sentArmsOk || Math.abs(pm - s.sentPkMul) > 0.01F;
        if (!force && !ch && ++s.syncTimer < 40) return;
        s.syncTimer = 0;
        s.sentStamina = s.stamina; s.sentHydration = s.hydration; s.sentExhausted = s.exhausted; s.sentBoosting = s.boosting;
        s.sentLegsOk = legs; s.sentArmsOk = arms; s.sentPkMul = pm;
        CompoundTag t = new CompoundTag();
        t.putFloat("S", s.stamina); t.putFloat("SM", maxStamina());
        t.putFloat("H", s.hydration); t.putFloat("HM", maxHydration());
        t.putBoolean("X", s.exhausted);
        t.putBoolean("B", s.boosting);
        t.putFloat("J", (float) (double) SurvivalConfig.ST_JUMP.get()); t.putFloat("JM", (float) (double) SurvivalConfig.ST_JUMP_MUL.get());
        t.putBoolean("SE", SurvivalConfig.STAMINA.get()); t.putBoolean("HE", SurvivalConfig.HYDRATION.get());
        t.put("PK", Parkour.syncTag(legs, arms, pm));                                        // 파쿠르 (요구 #237): 서버 설정 값 · 팔다리 상태 · 비용 배율
        PacketDistributor.sendToPlayer(p, new SurvivalPayloads.State(t));
    }
    public static DamageSource dehydration(ServerLevel sl) {
        return new DamageSource(sl.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DEHYDRATION));
    }
}
