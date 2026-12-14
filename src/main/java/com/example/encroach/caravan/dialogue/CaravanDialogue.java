package com.example.encroach.caravan.dialogue;

import com.example.encroach.caravan.CaravanData;
import com.example.encroach.caravan.CaravanEvents;
import com.example.encroach.core.EncroachEvents;
import com.example.encroach.entity.npc.PmcAction;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.rep.Reputation;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 캐러밴 상인 대화 (서버, 12/10 · 77). 대화 갈래 · 대사는 data/encroach/caravan_dialogue/merchant.json (tools/caravan/dialogue.py 가 만듦).
 * 상인이 먼저 말(노드)을 보내면 클라가 3인칭 대각선 카메라로 보여 주고, 플레이어가 대답을 고르면 다음 노드. 끝 노드(close)는 클라가 카메라를
 * 돌려놓은 뒤 End 를 보냄 → 거래 화면 열기(then 1) · 약탈 시작(then 2).
 * 대화가 끊김: 상인이 맞거나 · 플레이어가 맞거나 · 감염체가 8칸 안 · 서로 10칸 넘게 떨어짐.
 */
public final class CaravanDialogue {
    private CaravanDialogue() {}
    private static JsonObject DATA;
    static final class Session {
        final int entity; String node; List<JsonObject> choices = new ArrayList<>(); boolean ending; int lastSent;
        Session(int e) { entity = e; }
    }
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final String[] DIRS = {"north", "northeast", "east", "southeast", "south", "southwest", "west", "northwest"};

    static JsonObject data() {
        if (DATA == null) {
            try (var in = CaravanDialogue.class.getResourceAsStream("/data/encroach/caravan_dialogue/merchant.json")) {
                DATA = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            } catch (Exception e) {
                com.mojang.logging.LogUtils.getLogger().error("caravan dialogue load failed", e);
                DATA = new JsonObject();
            }
        }
        return DATA;
    }

    // ---------------------------------------------------------------- 조건
    static boolean cond(String c, ServerPlayer p, PmcEntity m) {
        if (c == null || c.isEmpty()) return true;
        CaravanData d = CaravanData.get(p.server);
        int visits = d.visits.getOrDefault(p.getUUID(), 0);
        return switch (c) {
            case "hostile" -> Reputation.hostile(p) || CaravanEvents.refused(p) || com.example.encroach.entity.npc.StateLaw.wanted(p, p.serverLevel().getGameTime());
            case "distrust" -> Reputation.level(p) == Reputation.Level.DISTRUST;
            case "trust" -> Reputation.level(p) == Reputation.Level.TRUST;
            case "ally" -> Reputation.level(p) == Reputation.Level.ALLY;
            case "trusted" -> Reputation.value(p) >= 30;
            case "first" -> visits <= 1;
            case "fewvisits" -> visits < 3;
            case "rain" -> p.level().isRaining();
            default -> false;
        };
    }

    // ---------------------------------------------------------------- 시작
    public static void start(ServerPlayer p, PmcEntity m) {
        Session old = SESSIONS.get(p.getUUID());
        if (old != null && old.entity == m.getId() && !old.ending) return;
        CaravanData d = CaravanData.get(p.server);
        if (d.talked.add(p.getUUID())) { d.visits.merge(p.getUUID(), 1, Integer::sum); d.setDirty(); }
        String n = "greet_again";
        for (JsonElement e : data().getAsJsonArray("entry")) {
            JsonObject o = e.getAsJsonObject();
            if (cond(o.has("if") ? o.get("if").getAsString() : null, p, m)) { n = o.get("node").getAsString(); break; }
        }
        Session s = new Session(m.getId());
        SESSIONS.put(p.getUUID(), s);
        m.holdTalk(p, 400);
        send(p, m, s, n, true);
    }

    static void send(ServerPlayer p, PmcEntity m, Session s, String id, boolean first) {
        JsonObject nodes = data().getAsJsonObject("nodes");
        if (!nodes.has(id)) id = "hub";
        JsonObject n = nodes.getAsJsonObject(id);
        s.node = id; s.choices.clear();
        CaravanData d = CaravanData.get(p.server);
        var r = p.getRandom();
        Object[] args = {p.getName().getString(), d.merchantName.isEmpty() ? m.baseName() : d.merchantName,
                d.visits.getOrDefault(p.getUUID(), 1), Component.translatable("dlg.encroach.dir." + DIRS[r.nextInt(DIRS.length)])};
        CompoundTag t = new CompoundTag();
        ListTag lines = new ListTag(), voices = new ListTag();
        for (JsonElement e : n.getAsJsonArray("lines")) {
            String key = e.isJsonArray() ? e.getAsJsonArray().get(r.nextInt(e.getAsJsonArray().size())).getAsString() : e.getAsString();
            lines.add(StringTag.valueOf(Component.Serializer.toJson(Component.translatable(key, args), p.registryAccess())));
            String vid = CaravanVoiceIds.idFor(key);                                      // 녹음된 대사면 음성 이름 (12/11)
            voices.add(StringTag.valueOf(CaravanVoiceIds.has(vid) ? vid : ""));
        }
        t.put("Lines", lines);
        t.put("Voices", voices);
        t.putBoolean("Mask", m.masked());
        t.putString("Shot", n.has("shot") ? n.get("shot").getAsString() : "A");
        JsonArray ch = n.get("choices").isJsonArray() ? n.getAsJsonArray("choices") : data().getAsJsonArray("hub");
        ListTag cl = new ListTag();
        for (JsonElement e : ch) {
            JsonObject c = e.getAsJsonObject();
            if (!cond(c.has("if") ? c.get("if").getAsString() : null, p, m)) continue;
            s.choices.add(c);
            CompoundTag ct = new CompoundTag();
            ct.putString("Text", Component.Serializer.toJson(Component.translatable(c.get("text").getAsString(), args), p.registryAccess()));
            ct.putBoolean("Red", c.has("red") && c.get("red").getAsBoolean());
            cl.add(ct);
        }
        t.put("Choices", cl);
        boolean close = n.has("close") && n.get("close").getAsBoolean();
        String act = n.has("action") ? n.get("action").getAsString() : "";
        t.putBoolean("Close", close);
        t.putInt("Then", act.equals("shop") ? 1 : act.equals("rob") ? 2 : 0);
        if (close) s.ending = true;
        t.putBoolean("First", first);
        int v = Reputation.value(p);
        t.putInt("Rep", v);
        t.putString("RepLevel", Component.Serializer.toJson(Reputation.Level.of(v).label(), p.registryAccess()));
        t.putInt("Tickets", com.example.encroach.econ.Currency.count(p));
        t.putString("Name", Component.Serializer.toJson(Component.literal(args[1].toString()), p.registryAccess()));
        if (m.action() == PmcAction.NONE || m.action() == PmcAction.CARAVAN_WATCH) m.caravanAction(PmcAction.CARAVAN_OFFER);   // 말하며 손짓
        if (id.equals("rob_confirm")) m.getLookControl().setLookAt(p, 60, 60);
        s.lastSent = p.tickCount;
        PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(m.getId(), t));
    }

    // ---------------------------------------------------------------- 대답 · 끝
    public static void choose(ServerPlayer p, int entity, int index) {
        Session s = SESSIONS.get(p.getUUID());
        if (s == null || s.entity != entity || s.ending || index < 0 || index >= s.choices.size()) return;
        if (!(p.level().getEntity(entity) instanceof PmcEntity m) || !m.isAlive()) { SESSIONS.remove(p.getUUID()); return; }
        JsonObject c = s.choices.get(index);
        String next = c.has("next") ? c.get("next").getAsString() : "hub";
        if (next.equals("rumor")) {                                                     // 소문: 무작위 하나 (화살표 이야기는 평판 +30부터)
            JsonArray rs = data().getAsJsonArray("rumors");
            List<String> pool = new ArrayList<>();
            for (JsonElement e : rs) { String r = e.getAsString(); if (!r.equals(s.node) && (!r.equals("rumor_mark") || cond("trusted", p, m))) pool.add(r); }
            next = pool.isEmpty() ? "hub" : pool.get(p.getRandom().nextInt(pool.size()));
        }
        m.holdTalk(p, 400);
        send(p, m, s, next, false);
    }
    public static void end(ServerPlayer p, int entity, int then) {
        Session s = SESSIONS.remove(p.getUUID());
        if (s == null || s.entity != entity) return;
        if (!(p.level().getEntity(entity) instanceof PmcEntity m) || !m.isAlive()) return;
        if (m.action() == PmcAction.CARAVAN_OFFER) m.caravanAction(PmcAction.NONE);
        if (then == 1 && m.distanceTo(p) < 8) com.example.encroach.econ.Trades.open(p, m);
        else if (then == 2) CaravanEvents.robStart(p, m);
    }

    // ---------------------------------------------------------------- 끊김 검사 (5틱마다)
    public static void serverTick(ServerTickEvent.Post e) {
        if (SESSIONS.isEmpty() || e.getServer().getTickCount() % 5 != 0) return;
        SESSIONS.entrySet().removeIf(en -> {
            ServerPlayer p = e.getServer().getPlayerList().getPlayer(en.getKey());
            Session s = en.getValue();
            if (p == null) return true;
            if (!(p.level().getEntity(s.entity) instanceof PmcEntity m) || !m.isAlive() || m.distanceTo(p) > 10) {
                PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(s.entity, closeTag()));
                return true;
            }
            if (s.ending) return p.tickCount - s.lastSent > 600;                     // 끝 노드를 보냈는데 End 가 안 옴 (30초)
            m.holdTalk(p, 40);
            boolean danger = p.hurtTime > 0 || m.hurtTime > 0;
            if (!danger) for (LivingEntity x : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(m.blockPosition()).inflate(8), x -> x.isAlive() && EncroachEvents.isInfected(x))) { danger = true; break; }
            if (danger) { send(p, m, s, "interrupt", false); }
            return false;
        });
    }
    /** 상인이 사라짐: 바로 닫기 */
    static CompoundTag closeTag() {
        CompoundTag t = new CompoundTag();
        t.put("Lines", new ListTag()); t.put("Choices", new ListTag()); t.putBoolean("Close", true); t.putInt("Then", 0); t.putBoolean("Abort", true);
        return t;
    }
    public static boolean talking(ServerPlayer p) { return SESSIONS.containsKey(p.getUUID()); }
}
