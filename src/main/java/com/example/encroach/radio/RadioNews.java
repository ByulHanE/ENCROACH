package com.example.encroach.radio;

import com.example.encroach.compat.create.electric.DeviceBE;
import com.example.encroach.core.RedMoon;
import com.example.encroach.water.FiniteWater;
import com.example.encroach.world.city.CityPlan;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 라디오 소식 (12/10 · 75) — 켜진 라디오가 2~4분마다 소식을 하나 내보냄 (12칸 안 사람의 채팅에 '📻 [라디오] …').
 *  정보 소식(조건이 맞을 때 더 자주): 날씨 예보 · 해 질 녘 경고 · 아침(생존 N일째) · 이 근방 위험도 · 붉은 달 · 식수 안내(유한한 물이 켜졌을 때).
 *  사연 · 생존 수칙 · 잡음 섞인 무전(지어낸 이야기, 실제 기관 · 상표 없음) · 가끔 음악 한 소절.
 *  보급 방송은 supply.SupplyEvents 가 따로 (보급이 생길 때만). 라디오 우클릭 = 켜기/끄기, 보급 시간 같은 상태 글은 없음.
 *  라디오 여러 대가 붙어 있어도 한 사람은 30초에 한 번만 들음.
 */
public final class RadioNews {
    private RadioNews() {}
    private static final Map<UUID, Long> HEARD = new HashMap<>();
    /** 사연 · 수칙 (news.encroach.story.N) */
    private static final int STORIES = 18;
    private static final int MUSIC = 17;                       // 이 번호는 음악 한 소절 (소리 같이)

    /** 라디오가 켜져 돌아가는 동안 매 틱 (LifeDevices.radio) */
    public static void tick(DeviceBE be, ServerLevel l, BlockPos c) {
        long t = l.getGameTime();
        if (be.newsAt <= 0) { be.newsAt = t + 200 + l.random.nextInt(400); return; }   // 켜고 10~30초 뒤 첫 소식
        if (t < be.newsAt) return;
        be.newsAt = t + 2400 + l.random.nextInt(2400);
        List<Player> to = new ArrayList<>();
        for (Player p : l.getEntitiesOfClass(Player.class, new AABB(c).inflate(12))) {
            Long h = HEARD.get(p.getUUID());
            if (h == null || t - h > 600) to.add(p);
        }
        if (to.isEmpty()) return;
        int[] pick = new int[1];
        MutableComponent vg = be.lastNews == 999 ? null : com.example.encroach.vigil.VigilMod.radioLine(l, c);   // 비질리아 '쉼터' 방송: 소식 사이사이 같은 말 (12/12)
        MutableComponent m = vg != null ? vg : pick(l, c, be.lastNews, pick);
        if (vg != null) pick[0] = 999;
        be.lastNews = pick[0];
        MutableComponent line = Component.literal("♪ ").append(Component.translatable("news.encroach.prefix").withStyle(ChatFormatting.DARK_AQUA)).append(" ").append(m);
        for (Player p : to) { p.sendSystemMessage(line); HEARD.put(p.getUUID(), t); }
        l.playSound(null, c, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.25F, 0.6F);
        if (pick[0] == 100 + MUSIC) for (int i = 0; i < 4; i++)
            l.playSound(null, c, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.RECORDS, 0.35F, (float) Math.pow(2, (new int[]{0, 4, 7, 12}[i] - 12) / 12.0));
    }

    /** 소식 고르기: 조건 맞는 정보 소식은 무게 3, 사연은 무게 1, 바로 전 소식은 빼고 */
    static MutableComponent pick(ServerLevel l, BlockPos c, int last, int[] id) {
        List<Integer> ids = new ArrayList<>(); List<MutableComponent> msgs = new ArrayList<>(); List<Integer> w = new ArrayList<>();
        long day = l.getDayTime() % 24000L;
        // ---- 날씨
        if (l.getLevelData() instanceof ServerLevelData d && d.getClearWeatherTime() <= 0) {
            if (!d.isRaining() && d.getRainTime() < 12000) add(ids, msgs, w, 1, Component.translatable("news.encroach.rain_soon", Math.max(1, d.getRainTime() / 1200)).withStyle(ChatFormatting.AQUA), 3);
            if (d.isRaining() && d.getRainTime() < 3600) add(ids, msgs, w, 2, Component.translatable("news.encroach.rain_end").withStyle(ChatFormatting.AQUA), 3);
            if (!d.isThundering() && d.getThunderTime() < 12000 && (d.isRaining() || d.getRainTime() < d.getThunderTime())) add(ids, msgs, w, 3, Component.translatable("news.encroach.thunder_soon").withStyle(ChatFormatting.AQUA), 3);
        }
        // ---- 때
        if (day >= 11000 && day < 13000) add(ids, msgs, w, 4, Component.translatable("news.encroach.dusk").withStyle(ChatFormatting.GOLD), 6);
        if (day >= 23000 || day < 1500) add(ids, msgs, w, 5, Component.translatable("news.encroach.dawn", l.getDayTime() / 24000L + 1).withStyle(ChatFormatting.YELLOW), 6);
        // ---- 붉은 달
        if (RedMoon.active()) add(ids, msgs, w, 6, Component.translatable("news.encroach.red_moon").withStyle(ChatFormatting.RED), 8);
        // ---- 이 근방 위험도
        try {
            CityPlan.District dz = CityPlan.district(c.getX(), c.getZ());
            if (dz.danger >= 4) add(ids, msgs, w, 7, Component.translatable("news.encroach.danger_high", dz.danger).withStyle(ChatFormatting.RED), 2);
            else if (dz.danger <= 1) add(ids, msgs, w, 8, Component.translatable("news.encroach.danger_low", dz.danger).withStyle(ChatFormatting.GREEN), 2);
            else add(ids, msgs, w, 9, Component.translatable("news.encroach.danger_mid", dz.danger).withStyle(ChatFormatting.YELLOW), 1);
        } catch (RuntimeException ignored) { }
        // ---- 까마귀 우편 암호 방송 (12/11): 하루 안에 생긴 까마귀 표식 방향
        try {
            BlockPos cm = com.example.encroach.crow.CrowMod.freshMark(l.getServer(), c);
            if (cm != null) add(ids, msgs, w, 11, Component.translatable("news.encroach.crow", Component.translatable("dlg.encroach.dir." + com.example.encroach.crow.CrowMod.dir(cm.getX() - c.getX(), cm.getZ() - c.getZ()))).withStyle(ChatFormatting.DARK_GRAY), 4);
        } catch (RuntimeException ignored) { }
        // ---- 식수
        if (FiniteWater.on()) add(ids, msgs, w, 10, Component.translatable("news.encroach.water").withStyle(ChatFormatting.AQUA), 1);
        // ---- 사연 · 수칙 · 음악
        for (int i = 1; i <= STORIES; i++) add(ids, msgs, w, 100 + i, Component.translatable("news.encroach.story." + i).withStyle(ChatFormatting.GRAY), 1);
        int total = 0;
        for (int i = 0; i < ids.size(); i++) if (ids.get(i) != last) total += w.get(i);
        int r = l.random.nextInt(Math.max(1, total));
        for (int i = 0; i < ids.size(); i++) {
            if (ids.get(i) == last) continue;
            r -= w.get(i);
            if (r < 0) { id[0] = ids.get(i); return msgs.get(i); }
        }
        id[0] = ids.get(0); return msgs.get(0);
    }
    private static void add(List<Integer> ids, List<MutableComponent> msgs, List<Integer> w, int id, MutableComponent m, int weight) { ids.add(id); msgs.add(m); w.add(weight); }
}
