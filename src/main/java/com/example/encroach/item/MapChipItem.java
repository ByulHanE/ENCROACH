package com.example.encroach.item;

import com.example.encroach.SpawnMapConfig;
import com.example.encroach.core.Contamination;
import com.example.encroach.core.GaugeData;
import com.example.encroach.world.city.RegionMap;
import com.example.encroach.world.geo.Places;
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
 * 지역 지도 칩 (요구 #187): 도시 하나의 지역 지도 데이터. 데이터칩처럼 잠식 측정기 옆 슬롯에 꽂아 업로드 →
 * 측정기 [F3] 지역 지도에 그 도시가 추가됨 (길 · 고속도로 · 물 · 지형 + 병원 · 경찰 · 소방 · 주유소 · 편의점 등 표시, 공항 · 산업단지 방향).
 * 동작: 꽂기(앞 30틱) → 단말기를 얼굴 쪽으로 기울이고 화면을 손가락으로 밀며 지도가 그려지는 것을 봄 → 빼기(뒤 26틱). 칩은 사라지지 않음.
 */
public class MapChipItem extends Item {
    /** 도시 id + 이름 · 반경 · 인구 (클라가 도시 목록을 불러오지 않고도 이름 · 범위를 보이게) */
    public record MapChip(int city, String ko, String en, int r, float pop) {
        public static final Codec<MapChip> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("city").forGetter(MapChip::city),
                Codec.STRING.optionalFieldOf("ko", "").forGetter(MapChip::ko), Codec.STRING.optionalFieldOf("en", "").forGetter(MapChip::en),
                Codec.INT.optionalFieldOf("r", 3000).forGetter(MapChip::r), Codec.FLOAT.optionalFieldOf("pop", 1F).forGetter(MapChip::pop)).apply(i, MapChip::new));
        public static final StreamCodec<ByteBuf, MapChip> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_INT, MapChip::city, ByteBufCodecs.STRING_UTF8, MapChip::ko,
                ByteBufCodecs.STRING_UTF8, MapChip::en, ByteBufCodecs.VAR_INT, MapChip::r, ByteBufCodecs.FLOAT, MapChip::pop, MapChip::new);
        public static MapChip of(Places.City c) { return new MapChip(c.id, c.name, c.en, c.radius, (float) c.pop); }
    }
    public static final int PRE = SkillChipItem.PRE, POST = SkillChipItem.POST;

    public MapChipItem(Properties p) { super(p); }

    public static ItemStack of(Places.City c) {
        ItemStack st = new ItemStack(ModItems.MAP_CHIP.get());
        st.set(Contamination.MAP_CHIP.get(), MapChip.of(c));
        return st;
    }
    public static MapChip data(ItemStack st) { return st.get(Contamination.MAP_CHIP.get()); }
    public static int cityId(ItemStack st) { MapChip c = st.get(Contamination.MAP_CHIP.get()); return c == null ? -1 : c.city(); }
    public static Places.City city(ItemStack st) { int id = cityId(st); return id < 0 ? null : RegionMap.city(id); }
    public static String mapId(int city) { return "city_" + city; }

    @Override
    public Component getName(ItemStack st) {
        MapChip c = data(st);
        if (c == null) return Component.translatable("item.encroach.map_chip.blank");
        return Component.translatable("item.encroach.map_chip", c.ko().isEmpty() ? "#" + c.city() : c.ko());
    }

    static boolean hasTerminal(Player p) {
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof GaugeItem) return true;
        for (ItemStack s : p.getInventory().offhand) if (s.getItem() instanceof GaugeItem) return true;
        return false;
    }
    /** 이미 받은 지도인지 (클라: 단말기에 받은 목록이 없으니 서버만 확인) */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack st = player.getItemInHand(hand);
        if (data(st) == null) return InteractionResultHolder.fail(st);
        if (!hasTerminal(player)) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.encroach.chip_no_terminal").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(st);
        }
        if (!level.isClientSide && player instanceof ServerPlayer sp && GaugeData.hasMap(sp, mapId(cityId(st)))) {
            player.displayClientMessage(Component.translatable("message.encroach.map_chip.already").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(st);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(st);
    }

    public static int uploadTicks(ItemStack st) {
        MapChip c = data(st);
        int base = SpawnMapConfig.MAP_UPLOAD_TICKS.get();
        return Math.max(20, c == null ? base : (int) (base * (0.75 + Math.min(0.75, c.pop() / 8))));   // 큰 도시일수록 데이터가 많아 오래 걸림
    }
    /** 동작 단계 0~1 (데이터칩과 같은 틀: 앞 30틱 · 뒤 26틱 고정) */
    public static float phase(float el, int dur) { return SkillChipItem.phase(el, dur); }
    public static float upload(float el, int dur) { return SkillChipItem.upload(el, dur); }

    @Override public int getUseDuration(ItemStack st, LivingEntity e) { return uploadTicks(st) + PRE + POST; }
    @Override public UseAnim getUseAnimation(ItemStack st) { return UseAnim.SPYGLASS; }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack st, int remaining) {
        int dur = getUseDuration(st, user), el = dur - remaining;
        if (level.isClientSide) {
            if (el == dur - POST && user instanceof Player pl && pl.isLocalPlayer()) com.example.encroach.client.ClientHooks.mapUploadDone(st.copy());
            return;
        }
        if (!(user instanceof ServerPlayer p)) return;
        float u = phase(el, dur), u0 = phase(el - 1, dur);
        if (u >= 0.24F && u0 < 0.24F) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.5F, 1.9F);
        if (u >= 0.25F && u0 < 0.25F) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.35F, 1.3F);
        for (float sw : new float[]{0.38F, 0.55F})                                                 // 화면 밀기 (스와이프)
            if (u >= sw && u0 < sw) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.25F, 1.8F);
        if (u >= 0.66F && u0 < 0.66F) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.PLAYERS, 0.25F, 2.0F);
        if (el > PRE && el < dur - POST && (el - PRE) % 8 == 0)                                    // 타일 내려받는 소리
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.10F, 1.5F + p.getRandom().nextFloat() * 0.5F);
        if (u >= 0.80F && u0 < 0.80F) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.4F, 1.4F);
        if (el == dur - POST) {
            Places.City c = city(st);
            if (c != null && !GaugeData.hasMap(p, mapId(c.id))) {
                GaugeData.grantCity(p, c);
                level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.4F, 1.8F);
                level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.8F, 1.0F);
                p.displayClientMessage(Component.translatable("message.encroach.map_chip.read", c.name).withStyle(ChatFormatting.AQUA), false);
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack st, Level level, LivingEntity user, int timeLeft) {
        int el = getUseDuration(st, user) - timeLeft;
        if (!level.isClientSide && user instanceof ServerPlayer p && el >= PRE && timeLeft > POST) {
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.5F, 0.6F);
            p.displayClientMessage(Component.translatable("message.encroach.chip_abort").withStyle(ChatFormatting.RED), true);
        }
    }

    /** 다 빼고 내리면 단말기 [F3] 지역 지도를 그 도시로 열어 줌 */
    @Override
    public ItemStack finishUsingItem(ItemStack st, Level level, LivingEntity user) {
        if (!level.isClientSide && user instanceof ServerPlayer p && data(st) != null && GaugeData.hasMap(p, mapId(cityId(st))) && SpawnMapConfig.MAP_OPEN_AFTER.get())
            GaugeData.sendMap(p, mapId(cityId(st)));
        return st;
    }

    @Override
    public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        MapChip c = data(st);
        if (c == null) return;
        if (!c.en().isEmpty()) tip.add(Component.literal(c.en()).withStyle(ChatFormatting.DARK_GRAY));
        tip.add(Component.translatable("item.encroach.map_chip.covers", Math.round((c.r() * 1.15 + 300) * 2 / 100.0) / 10.0).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.encroach.map_chip.howto").withStyle(ChatFormatting.DARK_AQUA));
    }
}
