package com.example.encroach.core;

import com.example.encroach.EncroachMod;
import com.example.encroach.SanityConfig;
import com.example.encroach.cooking.CampStoveBlock;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.network.MobPayloads;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.function.Supplier;

/**
 * 정신력 (요구 #179). 플레이어마다 0~100 (저장됨). 서버가 1초마다 계산하고 클라(SanityClient)에 값 · 단계 · 환각 사건을 보냄.
 *  떨어짐: 보이는 감염체(보스급은 크게) · 어둠 · 굶주림 · 알프 악몽 · 뇌우 · 맞음 · 사람/반려동물의 죽음을 봄
 *  오름: 담배(첫 모금 · 모금마다 · 끝까지) · 밤을 넘긴 잠 · 음식 · 안전한 곳(70까지) · 불 곁(90까지) · 사람 곁(85까지)
 *  단계: 0 평온 · 1 불안(≤70) · 2 공황(≤50) · 3 착란(≤30) · 4 붕괴(≤10)
 *   - 공황: 채굴 −10% / 착란: 채굴 −25% · 공격 속도 −10% · 환각 / 붕괴: 채굴 −40% · 공격 속도 −20% · 달려드는 환각(닿으면 실제 피해)
 *  모드 연결(#180): 아드레날린 = 감염체 두려움 절반, 통증 차단 = 맞을 때 절반, 환각 약물 · 금단 · 균사 침투 = 계속 떨어짐(환각 약물 중엔 환각 몹도),
 *                 붉은 달 = 감염체 · 어둠 1.5배 + 하늘 아래 떨어짐, 비명꾼 광역 비명 = −8
 *  모든 값은 SanityConfig (encroach-sanity.toml)
 */
public final class Sanity {
    private Sanity() {}

    public static final class State implements INBTSerializable<CompoundTag> {
        public float v = -1;                                   // -1 = 아직 처음 값 안 정함
        int tier = -1, syncT; float sent = -999; long nextHal = -1, lungeAt = -1; boolean warned;
        @Override public CompoundTag serializeNBT(HolderLookup.Provider p) { CompoundTag t = new CompoundTag(); t.putFloat("V", v); return t; }
        @Override public void deserializeNBT(HolderLookup.Provider p, CompoundTag t) { v = t.contains("V") ? t.getFloat("V") : -1; }
    }

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EncroachMod.MOD_ID);
    public static final Supplier<AttachmentType<State>> DATA = ATTACHMENTS.register("sanity", () -> AttachmentType.serializable(State::new).build());
    /** 환각에 닿은 피해 (방어구 무시) — data/encroach/damage_type/hallucination.json */
    public static final ResourceKey<DamageType> HALLUCINATION = ResourceKey.create(Registries.DAMAGE_TYPE, EncroachMod.id("hallucination"));
    private static final ResourceLocation MOD_BREAK = EncroachMod.id("sanity_break"), MOD_ATTACK = EncroachMod.id("sanity_attack");

    public static void init(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(Sanity::tick);
        NeoForge.EVENT_BUS.addListener(Sanity::hurt);
        NeoForge.EVENT_BUS.addListener(Sanity::death);
        NeoForge.EVENT_BUS.addListener(Sanity::wake);
        NeoForge.EVENT_BUS.addListener(Sanity::eat);
        NeoForge.EVENT_BUS.addListener(Sanity::onClone);
        NeoForge.EVENT_BUS.addListener(Sanity::login);
        NeoForge.EVENT_BUS.addListener(Sanity::respawn);
        NeoForge.EVENT_BUS.addListener(Sanity::dim);
    }

    // ================================================================ 값
    private static boolean on(Player p) { return SanityConfig.ENABLED.get() && !p.isCreative() && !p.isSpectator(); }
    public static State state(Player p) {
        State s = p.getData(DATA);
        if (s.v < 0) s.v = SanityConfig.START.get().floatValue();
        return s;
    }
    public static float get(Player p) { return SanityConfig.ENABLED.get() ? state(p).v : 100; }
    public static int tierOf(float v) {
        return v <= SanityConfig.T_BREAKDOWN.get() ? 4 : v <= SanityConfig.T_DELIRIUM.get() ? 3 : v <= SanityConfig.T_PANIC.get() ? 2 : v <= SanityConfig.T_UNEASY.get() ? 1 : 0;
    }

    /** 정신력 더하기(음수 = 빼기). 담배 등 다른 곳에서도 부름 */
    public static void add(Player pl, double d) {
        if (!(pl instanceof ServerPlayer p) || !on(p) || d == 0) return;
        State s = state(p);
        s.v = (float) Math.max(0, Math.min(100, s.v + d));
        update(p, s, false);
    }
    /** 한도(cap)까지만 오르게 더하기 */
    private static void addCapped(ServerPlayer p, State s, double d, double cap) {
        if (d <= 0 || s.v >= cap) return;
        s.v = (float) Math.min(cap, s.v + d);
    }
    public static void set(ServerPlayer p, float v) {
        State s = state(p);
        s.v = Math.max(0, Math.min(100, v));
        update(p, s, true);
    }

    /** 단계가 바뀌면 알림 · 불이익 다시 걸기, 값이 바뀌면 클라에 보냄 */
    private static void update(ServerPlayer p, State s, boolean force) {
        int t = on(p) ? tierOf(s.v) : 0;
        if (t != s.tier) {
            if (s.tier >= 0 && on(p))
                p.displayClientMessage(Component.translatable(t > s.tier ? "message.encroach.sanity.worse." + t : "message.encroach.sanity.better." + t), true);
            if (t < 3) s.lungeAt = -1;
            s.tier = t;
            penalties(p, t);
            force = true;
        }
        if (force || Math.abs(s.v - s.sent) >= 0.5F || ++s.syncT >= 10) sync(p, s, null);
    }
    private static void sync(ServerPlayer p, State s, CompoundTag extra) {
        CompoundTag t = extra != null ? extra : new CompoundTag();
        t.putString("k", "sanity");
        t.putFloat("v", on(p) ? s.v : 100); t.putInt("tier", on(p) ? Math.max(0, s.tier) : 0);
        s.sent = s.v; s.syncT = 0;
        PacketDistributor.sendToPlayer(p, new MobPayloads.Data(t));
    }

    private static void penalties(ServerPlayer p, int t) {
        double br = t >= 4 ? SanityConfig.BREAK_BREAKDOWN.get() : t >= 3 ? SanityConfig.BREAK_DELIRIUM.get() : t >= 2 ? SanityConfig.BREAK_PANIC.get() : 0;
        double at = t >= 4 ? SanityConfig.ATTACK_BREAKDOWN.get() : t >= 3 ? SanityConfig.ATTACK_DELIRIUM.get() : 0;
        modifier(p, Attributes.BLOCK_BREAK_SPEED, MOD_BREAK, -br);
        modifier(p, Attributes.ATTACK_SPEED, MOD_ATTACK, -at);
    }
    private static void modifier(ServerPlayer p, Holder<Attribute> a, ResourceLocation id, double v) {
        AttributeInstance ai = p.getAttribute(a);
        if (ai == null) return;
        ai.removeModifier(id);
        if (v != 0) ai.addTransientModifier(new AttributeModifier(id, v, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    // ================================================================ 1초마다
    private static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel sl)) return;
        State s = state(p);
        long now = sl.getGameTime();
        if (!on(p) || !p.isAlive()) {
            if (s.tier != 0 && s.tier != -1) { s.tier = -1; update(p, s, true); }
            return;
        }
        if (s.lungeAt >= 0 && now >= s.lungeAt) {                                         // 달려든 환각이 닿음
            s.lungeAt = -1;
            double dmg = SanityConfig.HAL_LUNGE_DAMAGE.get();
            if (dmg > 0 && s.tier >= 4) p.hurt(new DamageSource(sl.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(HALLUCINATION)), (float) dmg);
        }
        if ((now + p.getId()) % 20 != 0) return;

        double d = 0;
        // ---- 감염체
        int r = SanityConfig.INFECTED_RADIUS.get();
        boolean sight = SanityConfig.INFECTED_SIGHT.get();
        List<Mob> inf = sl.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(r),
                m -> m.isAlive() && InfectedHumanEntity.isInfected(m) && m.distanceToSqr(p) <= r * r && (!sight || p.hasLineOfSight(m)));
        int n = 0;
        double fear = 0;
        for (Mob m : inf) {
            if (m.getMaxHealth() >= SanityConfig.BOSS_HEALTH.get()) fear += SanityConfig.BOSS_PER.get();
            else if (n++ < SanityConfig.INFECTED_MAX.get()) fear += SanityConfig.INFECTED_PER.get();
        }
        boolean red = RedMoon.active();
        if (p.hasEffect(ModEffects.ADRENALINE)) fear *= SanityConfig.ADRENALINE_FEAR.get();          // 아드레날린: 두려움이 무뎌짐
        if (red) fear *= SanityConfig.REDMOON_MULT.get();
        d -= fear;
        // ---- 어둠 · 굶주림 · 알프 · 뇌우
        BlockPos eye = BlockPos.containing(p.getEyePosition());
        int light = sl.getMaxLocalRawBrightness(eye);
        boolean torch = lightItem(p.getMainHandItem()) || lightItem(p.getOffhandItem());
        boolean dark = light <= SanityConfig.DARK_LIGHT.get() && !torch && !p.hasEffect(MobEffects.NIGHT_VISION);
        if (dark) d -= SanityConfig.DARK_PER.get() * (red ? SanityConfig.REDMOON_MULT.get() : 1);
        int food = p.getFoodData().getFoodLevel();
        if (food <= SanityConfig.HUNGRY_FOOD.get()) d -= SanityConfig.HUNGRY_PER.get();
        if (AlpParasite.has(p) && AlpParasite.get(p).stage() >= 3) d -= SanityConfig.ALP_PER.get();
        if (sl.isThundering() && sl.canSeeSky(eye)) d -= SanityConfig.THUNDER_PER.get();
        if (red && sl.canSeeSky(eye)) d -= SanityConfig.REDMOON_PER.get();                            // 붉은 달 아래
        if (p.hasEffect(ModEffects.HALLUCINATION)) d -= SanityConfig.DRUG_HAL_PER.get();               // 약물 환각
        if (p.hasEffect(ModEffects.WITHDRAWAL)) d -= SanityConfig.WITHDRAWAL_PER.get();                // 금단
        var my = p.getEffect(ModEffects.MYCELIUM);
        if (my != null) d -= SanityConfig.MYCELIUM_PER.get() * (my.getAmplifier() + 1);                  // 균사 침투
        s.v = (float) Math.max(0, Math.min(100, s.v + d));
        // ---- 회복 (한도까지)
        if (inf.isEmpty()) {
            if ((light >= SanityConfig.SAFE_LIGHT.get() || torch) && food >= SanityConfig.SAFE_FOOD.get())
                addCapped(p, s, SanityConfig.SAFE_PER.get(), SanityConfig.SAFE_CAP.get());
            if (nearFire(sl, p.blockPosition(), SanityConfig.FIRE_RADIUS.get())) addCapped(p, s, SanityConfig.FIRE_PER.get(), SanityConfig.FIRE_CAP.get());
        }
        if (company(sl, p)) addCapped(p, s, SanityConfig.COMPANY_PER.get(), SanityConfig.COMPANY_CAP.get());
        update(p, s, false);
        hallucinations(sl, p, s, now);
    }

    private static boolean lightItem(ItemStack st) {
        return st.getItem() instanceof BlockItem bi && bi.getBlock().defaultBlockState().getLightEmission() >= 10;
    }
    private static boolean nearFire(ServerLevel l, BlockPos c, int r) {
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-r, -2, -r), c.offset(r, 2, r))) {
            BlockState b = l.getBlockState(q);
            if (b.is(BlockTags.CAMPFIRES) && b.getValue(BlockStateProperties.LIT)) return true;
            if (b.getBlock() instanceof CampStoveBlock && b.getValue(CampStoveBlock.LIT)) return true;
        }
        return false;
    }
    private static boolean company(ServerLevel l, ServerPlayer p) {
        int r = SanityConfig.COMPANY_RADIUS.get();
        for (ServerPlayer o : l.players()) if (o != p && !o.isSpectator() && o.isAlive() && o.distanceToSqr(p) <= r * r) return true;
        return !l.getEntitiesOfClass(TamableAnimal.class, p.getBoundingBox().inflate(r), t -> t.isAlive() && t.isOwnedBy(p)).isEmpty();
    }

    // ================================================================ 환각 (착란 이하): 서버가 때를 정해 클라에 알림, 달려듦은 30틱 뒤 피해
    private static void hallucinations(ServerLevel l, ServerPlayer p, State s, long now) {
        boolean drug = p.hasEffect(ModEffects.HALLUCINATION);                                         // 환각 약물 · 과다 복용: 정신력이 높아도 보임 (달려듦은 없음)
        if (!SanityConfig.HAL_ENABLED.get() || s.tier < 3 && !drug) { if (s.tier < 3) s.nextHal = -1; return; }
        var rnd = p.getRandom();
        boolean br = s.tier >= 4;
        int lo, hi;
        if (s.tier >= 3) { lo = (br ? SanityConfig.HAL_BREAKDOWN_MIN : SanityConfig.HAL_DELIRIUM_MIN).get(); hi = (br ? SanityConfig.HAL_BREAKDOWN_MAX : SanityConfig.HAL_DELIRIUM_MAX).get(); }
        else { lo = SanityConfig.DRUG_HAL_MIN.get(); hi = SanityConfig.DRUG_HAL_MAX.get(); }
        hi = Math.max(lo, hi);
        if (s.nextHal < 0) { s.nextHal = now + 20L * (lo + rnd.nextInt(hi - lo + 1)); return; }
        if (now < s.nextHal) return;
        s.nextHal = now + 20L * (lo + rnd.nextInt(hi - lo + 1));
        List<? extends String> ids = SanityConfig.HAL_ENTITIES.get();
        if (ids.isEmpty()) return;
        String kind = br && rnd.nextDouble() < SanityConfig.HAL_LUNGE_CHANCE.get() ? "lunge" : rnd.nextInt(3) == 0 ? "pass" : "stare";
        CompoundTag t = new CompoundTag();
        t.putString("hal", kind);
        t.putString("ent", ids.get(rnd.nextInt(ids.size())));
        t.putLong("seed", rnd.nextLong());
        if (kind.equals("lunge")) s.lungeAt = now + 30;
        sync(p, s, t);
    }

    // ================================================================ 사건
    private static void hurt(LivingDamageEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getNewDamage() <= 0) return;
        double k = p.hasEffect(ModEffects.PAINLESS) ? SanityConfig.PAINLESS_HURT.get() : 1;               // 통증 차단: 덜 흔들림
        add(p, -Math.min(SanityConfig.HURT_MAX.get(), e.getNewDamage() * SanityConfig.HURT_PER_HP.get()) * k);
    }
    /** 사람(플레이어 · PMC · 주민)이나 내 반려동물이 죽는 걸 봄 */
    private static void death(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel l) || InfectedHumanEntity.isInfected(dead)) return;
        boolean human = dead instanceof Player || dead instanceof PmcEntity || dead instanceof AbstractVillager;
        boolean pet = dead instanceof TamableAnimal;
        if (!human && !pet) return;
        int r = SanityConfig.WITNESS_RADIUS.get();
        for (ServerPlayer p : l.players()) {
            if (p == dead || p.distanceToSqr(dead) > r * r || !p.hasLineOfSight(dead)) continue;
            if (pet && ((TamableAnimal) dead).isOwnedBy(p)) add(p, -SanityConfig.WITNESS_PET.get());
            else if (human) add(p, -SanityConfig.WITNESS_HUMAN.get());
        }
    }
    private static void wake(PlayerWakeUpEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && !e.wakeImmediately() && !e.updateLevel()) add(p, SanityConfig.SLEEP.get());   // 밤을 넘기고 일어남
    }
    private static void eat(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        FoodProperties f = e.getItem().getFoodProperties(p);
        if (f != null && f.nutrition() > 0) add(p, f.nutrition() * SanityConfig.EAT_PER_FOOD.get());
    }
    private static void onClone(PlayerEvent.Clone e) {
        State old = e.getOriginal().getData(DATA), now = e.getEntity().getData(DATA);
        now.v = e.isWasDeath() ? SanityConfig.RESPAWN.get().floatValue() : old.v;
    }
    private static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) { State s = state(p); s.tier = -1; update(p, s, true); } }
    private static void respawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) { State s = state(p); s.tier = -1; update(p, s, true); } }
    private static void dim(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer p) { State s = state(p); s.lungeAt = -1; update(p, s, true); } }
}
