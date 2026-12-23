package com.example.encroach.item;

import com.example.encroach.core.Contamination;
import com.example.encroach.skill.Skill;
import com.example.encroach.skill.SkillConfig;
import com.example.encroach.skill.Skills;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 데이터칩 = 좀보이드 기술서. 분야(10)와 권(Vol.1~5)이 아이템 데이터로 붙음.
 *  단말기(의료 단말기 또는 잠식 측정기)를 가진 채 오른쪽 클릭을 누르고 있으면 칩을 꽂고 업로드 (기본 5~10초). 다 읽으면:
 *   - 그 권의 레벨 구간(Vol.1 = Lv0~1 …)에서 경험치 배율 (설정 chipMult)
 *   - 지식 2×Vol 까지 의료 단말기 정보가 풀림 (의료 분야)
 *  읽어도 사라지지 않음 (다른 사람에게 넘길 수 있음). 한 번 읽은 칩은 다시 읽어도 효과 없음
 */
public class SkillChipItem extends Item {
    public record Chip(String skill, int vol) {
        public static final Codec<Chip> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("skill").forGetter(Chip::skill), Codec.INT.fieldOf("vol").forGetter(Chip::vol)).apply(i, Chip::new));
        public static final StreamCodec<ByteBuf, Chip> STREAM = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Chip::skill, ByteBufCodecs.VAR_INT, Chip::vol, Chip::new);
    }

    public SkillChipItem(Properties p) { super(p); }

    public static ItemStack of(Skill s, int vol) {
        ItemStack st = new ItemStack(ModItems.SKILL_CHIP.get());
        st.set(Contamination.SKILL_CHIP.get(), new Chip(s.id, vol));
        return st;
    }
    public static Skill skill(ItemStack st) { Chip c = st.get(Contamination.SKILL_CHIP.get()); return c == null ? null : Skill.byId(c.skill()); }
    public static int vol(ItemStack st) { Chip c = st.get(Contamination.SKILL_CHIP.get()); return c == null ? 1 : Math.max(1, Math.min(Skill.VOLS, c.vol())); }

    @Override
    public Component getName(ItemStack st) {
        Skill s = skill(st);
        if (s == null) return Component.translatable("item.encroach.skill_chip.blank");
        return Component.translatable("item.encroach.skill_chip", Component.translatable("skill.encroach." + s.id), vol(st));
    }

    /** 칩은 잠식 측정기(옆면 칩 슬롯)로만 읽음 — 의료 단말기(손목시계)에는 슬롯이 없음 */
    private static boolean hasTerminal(Player p) {
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof GaugeItem) return true;
        for (ItemStack s : p.getInventory().offhand) if (s.getItem() instanceof GaugeItem) return true;
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack st = player.getItemInHand(hand);
        Skill s = skill(st);
        if (s == null) return InteractionResultHolder.fail(st);
        if (!hasTerminal(player)) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.encroach.chip_no_terminal").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(st);
        }
        if (Skills.hasRead(Skills.get(player), s, vol(st))) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.encroach.chip_already").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(st);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(st);
    }

    /** 1인칭 동작 단계 0~1: 앞 30틱(들고·꽂기)과 뒤 26틱(빼기·내리기)은 고정, 가운데(버튼 누르며 기다림)만 읽는 시간에 맞춰 늘어남 */
    public static float phase(float el, int dur) {
        if (dur < 60) return Math.max(0, Math.min(1, el / dur));
        if (el <= 30) return el / 100F;
        if (el >= dur - 26) return Math.min(1, 0.74F + (el - (dur - 26)) / 100F);
        return 0.30F + (el - 30) / (dur - 56F) * 0.44F;
    }

    /** 칩을 꽂고 화면이 켜진 뒤(30틱)부터 칩을 빼기 직전(끝 26틱 전)까지가 업로드 */
    public static final int PRE = 30, POST = 26;
    public static int uploadTicks(ItemStack st) { return Math.max(1, SkillConfig.READ_TICKS.get() + SkillConfig.READ_TICKS_PER_VOL.get() * (vol(st) - 1)); }
    /** 업로드 진행률 0~1 (el = 사용 시작 후 지난 틱) */
    public static float upload(float el, int dur) { return Math.max(0, Math.min(1, (el - PRE) / (float) (dur - PRE - POST))); }

    @Override public int getUseDuration(ItemStack st, LivingEntity e) { return uploadTicks(st) + PRE + POST; }
    @Override public UseAnim getUseAnimation(ItemStack st) { return UseAnim.SPYGLASS; }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack st, int remaining) {
        int dur = getUseDuration(st, user), el = dur - remaining;
        Skill s = skill(st);
        if (level.isClientSide) {                                                              // 업로드가 끝나는 순간 알림(토스트)
            if (el == dur - POST && s != null && user instanceof Player pl && pl.isLocalPlayer())
                com.example.encroach.client.ClientHooks.uploadDone(st.copy());
            return;
        }
        if (!(user instanceof ServerPlayer p)) return;
        float u = phase(el, dur), u0 = phase(el - 1, dur);                                 // 동작에 맞춘 소리
        if (u >= 0.24F && u0 < 0.24F) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.5F, 1.9F);
        if (u >= 0.25F && u0 < 0.25F) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.35F, 1.6F);
        for (float tap : new float[]{0.36F, 0.52F, 0.67F})
            if (u >= tap && u0 < tap) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.PLAYERS, 0.25F, 2.0F);
        if (el > PRE && el < dur - POST && (el - PRE) % 12 == 0)                                // 업로드 중 잔잔한 전송음
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.12F, 1.8F + p.getRandom().nextFloat() * 0.2F);
        if (u >= 0.80F && u0 < 0.80F) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.4F, 1.4F);
        if (el == dur - POST && s != null) {                                                  // 업로드 완료 → 바로 반영
            int v = vol(st);
            if (Skills.read(p, s, v)) {
                level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.4F, 2.0F);
                level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.5F, 1.5F);
                p.displayClientMessage(Component.translatable("message.encroach.chip_read", Component.translatable("skill.encroach." + s.id), v,
                        2 * v - 2, 2 * v - 1, Skills.chipMult(v)).withStyle(ChatFormatting.AQUA), false);
            }
        }
    }

    /** 다 끝나기 전에 손을 떼면 업로드 중단 (완료 후 칩을 빼는 동작 중이면 이미 반영됨) */
    @Override
    public void releaseUsing(ItemStack st, Level level, LivingEntity user, int timeLeft) {
        int el = getUseDuration(st, user) - timeLeft;
        if (!level.isClientSide && user instanceof ServerPlayer p && el >= PRE && timeLeft > POST) {
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.5F, 0.6F);
            p.displayClientMessage(Component.translatable("message.encroach.chip_abort").withStyle(ChatFormatting.RED), true);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack st, Level level, LivingEntity user) {
        Skill s = skill(st);                                                                 // 칩을 다 빼고 내리면 (의료용 스마트 워치가 있을 때만) 워치 의료 화면이 새 정보를 보여 줌
        if (!level.isClientSide && user instanceof ServerPlayer p && s != null && s.medical && Skills.hasRead(Skills.get(p), s, vol(st)) && MedTerminalItem.has(p))
            com.example.encroach.core.MedData.send(p, true, 1 << s.ordinal());
        return st;
    }

    @Override
    public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        Skill s = skill(st);
        if (s == null) return;
        int v = vol(st);
        tip.add(Component.translatable("item.encroach.skill_chip.range", 2 * v - 2, 2 * v - 1, Skills.chipMult(v)).withStyle(ChatFormatting.GRAY));
        if (s.medical) tip.add(Component.translatable("item.encroach.skill_chip.knowledge", 2 * v).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.encroach.skill_chip.howto").withStyle(ChatFormatting.DARK_AQUA));
        Player p = com.example.encroach.client.ClientHooks.player();
        if (p != null && Skills.hasRead(Skills.get(p), s, v)) tip.add(Component.translatable("item.encroach.skill_chip.done").withStyle(ChatFormatting.GREEN));
    }

    public int color(ItemStack st) { Skill s = skill(st); return s == null ? 0xFFFFFFFF : 0xFF000000 | s.color; }
}
