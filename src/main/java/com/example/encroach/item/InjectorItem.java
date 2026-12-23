package com.example.encroach.item;

import com.example.encroach.effect.ModEffects;
import com.example.encroach.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Supplier;

/**
 * 전투용 자동 주사기(인젝터). 길게 눌러 왼팔에 놓음 — 약 2.8초 (1인칭 동작: client.InjectorAnim).
 * 모두 마약성 약물: 효과(+)와 대가(−)가 함께 오고, 일부 대가는 효과가 끝난 뒤 '후유증'으로 옴.
 * 짧은 시간에 여러 개를 맞으면 '약물 부하'가 쌓여 메스꺼움·중독, 심하면 시듦.
 * (균사 해독·억제는 주사기 약의 몫이라 인젝터에는 없음)
 */
public class InjectorItem extends Item {
    public static final int USE_TICKS = 56;

    /** 효과 하나: 바로(delay 0) 또는 delay 틱 뒤 */
    public record Fx(Holder<MobEffect> effect, int ticks, int amp, int delay) {
        boolean good() { return effect.value().isBeneficial(); }
    }

    public enum Kind {
        // 코드명      약물 색     효과(+) ...  대가(−) ...  (delay > 0 = 효과가 끝난 뒤 오는 후유증)
        RUSH("rush", 0xF0C428,
                new Fx(MobEffects.MOVEMENT_SPEED, 900, 1, 0), new Fx(ModEffects.ADRENALINE, 900, 0, 0),
                new Fx(ModEffects.ARRHYTHMIA, 900, 0, 0), new Fx(ModEffects.WITHDRAWAL, 600, 0, 900)),
        IRONHIDE("ironhide", 0x7C9CC0,
                new Fx(MobEffects.DAMAGE_RESISTANCE, 900, 0, 0), new Fx(ModEffects.PAINLESS, 1200, 0, 0),
                new Fx(MobEffects.MOVEMENT_SLOWDOWN, 900, 0, 0), new Fx(ModEffects.TREMOR, 600, 0, 900)),
        NIGHTEYE("nighteye", 0x58E878,
                new Fx(MobEffects.NIGHT_VISION, 3000, 0, 0),
                new Fx(MobEffects.CONFUSION, 80, 0, 0), new Fx(ModEffects.HALLUCINATION, 3000, 0, 0), new Fx(MobEffects.DARKNESS, 200, 0, 3000)),
        SAPPER("sapper", 0xE88A30,
                new Fx(MobEffects.DIG_SPEED, 2400, 1, 0), new Fx(ModEffects.STEADY, 2400, 0, 0),
                new Fx(MobEffects.WEAKNESS, 2400, 0, 0), new Fx(ModEffects.TREMOR, 400, 0, 2400)),
        VESSEL("vessel", 0xC82840,
                new Fx(MobEffects.HEALTH_BOOST, 1800, 1, 0),
                new Fx(MobEffects.HUNGER, 600, 1, 0), new Fx(ModEffects.WITHDRAWAL, 600, 0, 1800)),
        HEATSINK("heatsink", 0xFF5A1E,
                new Fx(MobEffects.FIRE_RESISTANCE, 1200, 0, 0), new Fx(ModEffects.HEATSHIELD, 2400, 0, 0),
                new Fx(MobEffects.DIG_SLOWDOWN, 1200, 0, 0), new Fx(ModEffects.TUNNEL, 1200, 0, 0)),
        ABYSS("abyss", 0x22B0D0,
                new Fx(ModEffects.LUNGS, 2400, 1, 0), new Fx(MobEffects.DOLPHINS_GRACE, 600, 0, 0),
                new Fx(MobEffects.HUNGER, 1200, 0, 0), new Fx(MobEffects.CONFUSION, 160, 0, 2400), new Fx(MobEffects.MOVEMENT_SLOWDOWN, 300, 0, 2400)),
        BERSERK("berserk", 0xB0205A,
                new Fx(MobEffects.DAMAGE_BOOST, 500, 1, 0), new Fx(ModEffects.ADRENALINE, 500, 1, 0), new Fx(ModEffects.PAINLESS, 500, 0, 0),
                new Fx(ModEffects.ARRHYTHMIA, 500, 1, 0), new Fx(ModEffects.WITHDRAWAL, 1200, 1, 500), new Fx(ModEffects.TUNNEL, 300, 0, 500)),
        WRAITH("wraith", 0xC0B8F0,
                new Fx(MobEffects.INVISIBILITY, 900, 0, 0),
                new Fx(MobEffects.WEAKNESS, 900, 0, 0), new Fx(ModEffects.HALLUCINATION, 900, 0, 0), new Fx(MobEffects.GLOWING, 300, 0, 900)),
        LEAP("leap", 0x98DCFF,
                new Fx(ModEffects.FEATHERBONE, 1200, 1, 0), new Fx(MobEffects.MOVEMENT_SPEED, 1200, 0, 0),
                new Fx(MobEffects.HUNGER, 1200, 0, 0), new Fx(ModEffects.TREMOR, 300, 0, 1200), new Fx(MobEffects.MOVEMENT_SLOWDOWN, 200, 1, 1200));

        public final String id; public final int color; public final Fx[] fx;
        Kind(String id, int color, Fx... fx) { this.id = id; this.color = color; this.fx = fx; }
    }

    public final Kind kind;

    public InjectorItem(Kind kind, Properties p) { super(p); this.kind = kind; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(player.getItemInHand(hand));   // 오른손으로 왼팔에 놓음
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override public int getUseDuration(ItemStack stack, LivingEntity e) { return USE_TICKS; }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.NONE; }

    /** 1인칭 동작(client.InjectorAnim)과 맞춘 틱: 꺼내기 → 뚜껑 → 찌름 → 주입 → 주입 끝(효과 확정) → 뽑기 → 던짐 */
    public static final int T_DRAW = 1, T_CAP = 11, T_JAB = 23, T_INJECT = 25, T_DONE = 40, T_PULL = 42, T_TOSS = 48;

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (level.isClientSide) return;
        int el = USE_TICKS - remaining;
        if (el == T_DRAW) play(user, ModSounds.INJECTOR_DRAW.get(), 0.6F, 1.0F);
        if (el == T_CAP) play(user, ModSounds.INJECTOR_CAP.get(), 0.8F, 0.95F + user.getRandom().nextFloat() * 0.1F);
        if (el == T_JAB) play(user, ModSounds.INJECTOR_JAB.get(), 0.9F, 1.0F);
        if (el == T_INJECT) play(user, ModSounds.INJECTOR_INJECT.get(), 0.85F, 1.0F);
        if (el == T_PULL) play(user, ModSounds.INJECTOR_PULL.get(), 0.7F, 1.0F);
        if (el == T_TOSS && user instanceof ServerPlayer p) { play(user, ModSounds.INJECTOR_TOSS.get(), 0.6F, 1.0F); tossSpent(p); }
    }

    private static void play(LivingEntity e, SoundEvent s, float v, float p) {
        e.level().playSound(null, e.getX(), e.getEyeY(), e.getZ(), s, SoundSource.PLAYERS, v, p);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide && user instanceof ServerPlayer p) apply(p);
        if (!(user instanceof Player p && p.getAbilities().instabuild)) stack.shrink(1);
        return stack;
    }

    /** 도중에 손을 뗐을 때: 약물이 이미 다 들어갔으면(T_DONE 이후) 맞은 것으로 치고 버림, 그 전이면 취소 */
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
        int el = USE_TICKS - timeLeft;
        if (el < T_DONE || !(user instanceof ServerPlayer p) || level.isClientSide) return;
        apply(p);
        if (el < T_TOSS) tossSpent(p);
        if (!p.getAbilities().instabuild) stack.shrink(1);
    }

    private void apply(ServerPlayer p) {
        long now = p.level().getGameTime();
        for (Fx f : kind.fx) {
            if (f.delay() <= 0) p.addEffect(new MobEffectInstance(f.effect(), com.example.encroach.skill.Skills.drugTicks(p, f.ticks(), f.effect().value().isBeneficial()), f.amp()));
            else later(p, f, now);
        }
        if (kind == Kind.BERSERK && p.getHealth() > 4.0F)                                   // 광폭: 심장이 터질 듯 — 체력 3 깎임 (죽지는 않음)
            p.hurt(p.damageSources().magic(), Math.min(3.0F, p.getHealth() - 4.0F));
        if (kind == Kind.VESSEL) p.heal(4.0F);                                               // 혈관: 늘어난 칸을 조금 채움
        overdose(p, now);
        com.example.encroach.skill.Skills.xp(p, com.example.encroach.skill.Skill.PHARMA, com.example.encroach.skill.SkillConfig.XP_PHARMA.get());
    }

    // ---------------------------------------------------------------- 후유증 (지연 효과) · 약물 부하
    static final String LATER = "encroach_inj_later", LOAD = "encroach_inj_load", LOAD_T = "encroach_inj_load_t";
    public static final int LOAD_DECAY = 3600;                                              // 3분마다 부하 1 줄어듦

    private static void later(ServerPlayer p, Fx f, long now) {
        CompoundTag pd = p.getPersistentData();
        ListTag l = pd.getList(LATER, 10);
        CompoundTag t = new CompoundTag();
        t.putLong("At", now + f.delay());
        t.putString("E", String.valueOf(BuiltInRegistries.MOB_EFFECT.getKey(f.effect().value())));
        t.putInt("D", com.example.encroach.skill.Skills.drugTicks(p, f.ticks(), f.effect().value().isBeneficial())); t.putInt("A", f.amp());
        l.add(t);
        pd.put(LATER, l);
    }

    /** 서버 플레이어 틱(10틱마다): 때가 된 후유증을 걸어 줌 */
    public static void tickLater(ServerPlayer p) {
        CompoundTag pd = p.getPersistentData();
        if (!pd.contains(LATER)) return;
        ListTag l = pd.getList(LATER, 10);
        long now = p.level().getGameTime();
        for (int i = l.size() - 1; i >= 0; i--) {
            CompoundTag t = l.getCompound(i);
            if (t.getLong("At") > now) continue;
            net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(t.getString("E"));
            if (id != null) BuiltInRegistries.MOB_EFFECT.getHolder(id).ifPresent(h -> p.addEffect(new MobEffectInstance(h, t.getInt("D"), t.getInt("A"))));
            l.remove(i);
        }
        if (l.isEmpty()) pd.remove(LATER); else pd.put(LATER, l);
    }

    public static void clearLater(ServerPlayer p) { p.getPersistentData().remove(LATER); }

    /** 지금 약물 부하 (시간이 지난 만큼 줄여서) */
    public static int load(ServerPlayer p, long now) {
        CompoundTag pd = p.getPersistentData();
        int load = pd.getInt(LOAD);
        long t = pd.getLong(LOAD_T);
        if (load > 0 && now > t) {
            int dec = (int) ((now - t) / LOAD_DECAY);
            if (dec > 0) { load = Math.max(0, load - dec); t += (long) dec * LOAD_DECAY; }
        }
        if (load == 0) t = now;
        pd.putInt(LOAD, load); pd.putLong(LOAD_T, t);
        return load;
    }

    private static void overdose(ServerPlayer p, long now) {
        int load = load(p, now) + 1;
        p.getPersistentData().putInt(LOAD, load);
        ChatFormatting c = load >= 5 ? ChatFormatting.DARK_RED : load >= 3 ? ChatFormatting.RED : load >= 2 ? ChatFormatting.GOLD : ChatFormatting.GRAY;
        p.displayClientMessage(Component.translatable("message.encroach.injector_load", Math.min(load, 5)).withStyle(c), true);
        if (load >= 3) {                                                                     // 과다 복용: 환각·메스꺼움·중독
            p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
            p.addEffect(new MobEffectInstance(ModEffects.HALLUCINATION, 600, load >= 4 ? 1 : 0));
            p.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
        }
        if (load >= 5) {                                                                     // 심하면 심장이 날뜀
            p.addEffect(new MobEffectInstance(ModEffects.ARRHYTHMIA, 400, 1));
            p.addEffect(new MobEffectInstance(ModEffects.TUNNEL, 400, 1));
            p.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 0));
        }
    }

    /** 다 쓴 인젝터를 오른쪽 앞으로 휙 버림 → 빙글빙글 날아가 바닥에 튕기며 떨어짐 (SpentInjectorEntity) */
    private static void tossSpent(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel sl)) return;
        float yr = p.getYRot() * Mth.DEG_TO_RAD;
        int s = p.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
        Vec3 fwd = new Vec3(-Mth.sin(yr), 0, Mth.cos(yr)), right = new Vec3(-Mth.cos(yr), 0, -Mth.sin(yr)).scale(s);
        Vec3 at = p.getEyePosition().add(fwd.scale(0.45)).add(right.scale(0.4)).add(0, -0.3, 0);
        Vec3 v = right.scale(0.14).add(fwd.scale(0.08)).add(0, 0.17, 0).add(p.getDeltaMovement().multiply(1, 0, 1));
        sl.addFreshEntity(new com.example.encroach.entity.SpentInjectorEntity(sl, p, at, v));
    }

    // ---------------------------------------------------------------- 설명
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.encroach.injector_" + kind.id + ".desc").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        for (Fx f : kind.fx) {
            Component name = f.effect().value().getDisplayName();
            Component lvl = f.amp() > 0 ? Component.literal(" " + toRoman(f.amp() + 1)) : Component.empty();
            String time = (f.ticks() / 20 / 60) + ":" + String.format("%02d", f.ticks() / 20 % 60);
            String key = f.delay() > 0 ? "item.encroach.injector.after" : f.good() ? "item.encroach.injector.plus" : "item.encroach.injector.minus";
            tip.add(Component.translatable(key, Component.empty().append(name).append(lvl), time)
                    .withStyle(f.delay() > 0 ? ChatFormatting.DARK_RED : f.good() ? ChatFormatting.BLUE : ChatFormatting.RED));
        }
        if (kind == Kind.BERSERK) tip.add(Component.translatable("item.encroach.injector_berserk.cost").withStyle(ChatFormatting.RED));
        if (kind == Kind.VESSEL) tip.add(Component.translatable("item.encroach.injector_vessel.heal").withStyle(ChatFormatting.BLUE));
        tip.add(Component.translatable("item.encroach.injector.drug").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static String toRoman(int n) { return switch (n) { case 2 -> "II"; case 3 -> "III"; case 4 -> "IV"; default -> String.valueOf(n); }; }

    public static Supplier<InjectorItem> make(Kind k) {
        return () -> new InjectorItem(k, new Properties().stacksTo(4).rarity(k == Kind.BERSERK || k == Kind.WRAITH ? net.minecraft.world.item.Rarity.RARE : net.minecraft.world.item.Rarity.UNCOMMON));
    }
}
