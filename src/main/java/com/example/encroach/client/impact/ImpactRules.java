package com.example.encroach.client.impact;

import com.example.encroach.EncroachMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 피탄 규칙 (요구 #245) — assets/encroach/impact/{particles,sounds}/**.json
 * (Immersive Ballistic 1.4 의 TaCZ Tweaks 형식 규칙을 그대로 옮기고 이름만 encroach 로: 재질 태그 #encroach:impact/*, 소리 encroach:ib.*, 입자 encroach:ib_*).
 * 고르는 순서: 총알 종류(ammo)·총 종류(category) 가 맞는 규칙 > 대상 없는 기본 규칙 > 블록 없는 generic. _ignore(40mm 유탄 등)는 소리 · 입자 없음.
 * 재질 태그에 없는 블록(다른 모드 · 잠식 오브젝트)은 블록 소리 종류 · 이름으로 재질을 짐작 (원래 모드의 자동 태그 대신).
 */
public final class ImpactRules {
    private ImpactRules() {}

    static final class Rule {
        String file; boolean whizz, ignore;
        String targetType; Set<String> targets = new HashSet<>(); Set<String> notCats = new HashSet<>();   // notCats: all_of 안 inverted category (12/10)
        List<Object> blocks = new ArrayList<>();          // TagKey<Block> · ResourceLocation · Pattern
        JsonArray hit, brk; JsonArray whizzSounds;
        int rank() { return ignore ? 3 : targetType != null ? 2 : blocks.isEmpty() ? 0 : 1; }
    }
    static List<Rule> particles, sounds;

    static synchronized void load() {
        if (particles != null) return;
        particles = read("impact/particles"); sounds = read("impact/sounds");
    }
    public static synchronized void clear() { particles = null; sounds = null; }

    private static List<Rule> read(String dir) {
        List<Rule> out = new ArrayList<>();
        Map<ResourceLocation, Resource> found = Minecraft.getInstance().getResourceManager()
                .listResources(dir, rl -> rl.getNamespace().equals(EncroachMod.MOD_ID) && rl.getPath().endsWith(".json"));
        found.forEach((rl, res) -> {
            try (Reader rd = new InputStreamReader(res.open(), StandardCharsets.UTF_8)) {
                JsonObject o = JsonParser.parseReader(rd).getAsJsonObject();
                Rule r = new Rule();
                r.file = rl.getPath();
                r.ignore = rl.getPath().endsWith("_ignore.json");
                r.whizz = "whizz".equals(o.has("type") ? o.get("type").getAsString() : "");
                if (o.has("target")) {
                    readTarget(r, o.getAsJsonObject("target"), false);   // 12/10: all_of · inverted 도 읽음 (전엔 values 가 없어서 rifle/sniper 규칙이 통째로 빠짐)
                }
                if (o.has("blocks")) for (JsonElement b : o.getAsJsonArray("blocks")) {
                    if (b.isJsonObject()) { JsonObject bo = b.getAsJsonObject(); if (bo.has("regex")) r.blocks.add(Pattern.compile(bo.get("regex").getAsString())); continue; }
                    String s = b.getAsString();
                    if (s.startsWith("#")) r.blocks.add(TagKey.create(Registries.BLOCK, ResourceLocation.parse(s.substring(1))));
                    else r.blocks.add(ResourceLocation.parse(s));
                }
                r.hit = arr(o, "hit"); r.brk = arr(o, "break"); r.whizzSounds = arr(o, "sounds");
                out.add(r);
            } catch (Exception e) {
                com.mojang.logging.LogUtils.getLogger().warn("피탄 규칙 읽기 실패 " + rl + ": " + e);
            }
        });
        return out;
    }

    /** 목록 또는 하나짜리 객체 → 목록 */
    private static JsonArray arr(JsonObject o, String k) {
        if (!o.has(k)) return null;
        JsonElement e = o.get(k);
        if (e.isJsonArray()) return e.getAsJsonArray();
        JsonArray a = new JsonArray(); a.add(e); return a;
    }
    static void readTarget(Rule r, JsonObject t, boolean not) {
        String type = t.has("type") ? t.get("type").getAsString() : "";
        switch (type) {
            case "all_of", "any_of" -> { if (t.has("terms")) for (JsonElement e : t.getAsJsonArray("terms")) if (e.isJsonObject()) readTarget(r, e.getAsJsonObject(), not); }
            case "inverted" -> { if (t.has("term") && t.get("term").isJsonObject()) readTarget(r, t.getAsJsonObject("term"), !not); }
            case "ammo", "category" -> {
                if (!t.has("values") || !t.get("values").isJsonArray()) return;
                if (not) { if ("category".equals(type)) for (JsonElement v : t.getAsJsonArray("values")) r.notCats.add(v.getAsString()); return; }
                if (r.targetType == null) r.targetType = type;
                if (type.equals(r.targetType)) for (JsonElement v : t.getAsJsonArray("values")) r.targets.add(v.getAsString());
            }
            default -> { }
        }
    }

    static boolean targetOk(Rule r, String ammo, String category) {
        if (category != null && r.notCats.contains(category)) return false;
        if (r.targetType == null) return true;
        return "ammo".equals(r.targetType) ? ammo != null && r.targets.contains(ammo) : category != null && r.targets.contains(category);
    }
    @SuppressWarnings("unchecked")
    static boolean blockOk(Rule r, BlockState st, String guess) {
        if (r.blocks.isEmpty()) return true;
        String id = BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString();
        for (Object b : r.blocks) {
            if (b instanceof TagKey<?> t) {
                TagKey<Block> tk = (TagKey<Block>) t;
                if (st.is(tk)) return true;
                String p = tk.location().getPath();                             // impact/stone · impact/woods/log → 짐작한 재질과 비교
                if (guess != null && (p.equals("impact/" + guess) || p.endsWith("/" + guess))) return true;
            } else if (b instanceof ResourceLocation rl) { if (rl.toString().equals(id)) return true; }
            else if (b instanceof Pattern pt) { if (pt.matcher(id).matches()) return true; }
        }
        return false;
    }
    /** 블록에 맞는 규칙 (없으면 null) */
    static Rule pick(List<Rule> rules, BlockState st, String ammo, String category) {
        String guess = guess(st);
        Rule best = null;
        for (Rule r : rules) {
            if (r.whizz || !targetOk(r, ammo, category)) continue;
            if (!r.ignore && !blockOk(r, st, guess)) continue;
            if (r.ignore && r.targetType == null) continue;
            if (best == null || r.rank() > best.rank() || (r.rank() == best.rank() && specific(r, st) && !specific(best, st))) best = r;
        }
        return best;
    }
    /** 태그로 바로 맞음(짐작 아님) */
    private static boolean specific(Rule r, BlockState st) { return !r.blocks.isEmpty() && blockOk(r, st, null); }
    static Rule pickWhizz(String ammo, String category) {
        Rule best = null;
        for (Rule r : sounds) if (r.whizz && targetOk(r, ammo, category) && (best == null || (r.targetType != null && best.targetType == null))) best = r;
        return best;
    }

    /** 태그에 없을 때 재질 짐작: 블록 소리 종류 · 이름 */
    static String guess(BlockState st) {
        String n = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
        if (n.contains("glass") || n.contains("window")) return "glass";
        if (n.contains("concrete") || n.contains("asphalt") || n.contains("cement")) return "concrete";
        if (n.contains("brick")) return "bricks";
        if (n.contains("vault") || n.contains("safe") || n.contains("container") || n.contains("steel_plate")) return "metal_thick";
        if (n.contains("metal") || n.contains("iron") || n.contains("steel") || n.contains("locker") || n.contains("shutter") || n.contains("vent")) return "metal";
        if (n.contains("sofa") || n.contains("mattress") || n.contains("bed") || n.contains("curtain") || n.contains("carpet") || n.contains("cushion")) return "fabric";
        SoundType s = st.getSoundType();
        if (s == SoundType.GLASS) return "glass";
        if (s == SoundType.METAL || s == SoundType.CHAIN || s == SoundType.ANVIL || s == SoundType.COPPER || s == SoundType.NETHERITE_BLOCK || s == SoundType.LANTERN) return "metal";
        if (s == SoundType.WOOD || s == SoundType.BAMBOO_WOOD || s == SoundType.CHERRY_WOOD || s == SoundType.NETHER_WOOD || s == SoundType.LADDER) return n.contains("log") || n.contains("stem") ? "log" : "wood";
        if (s == SoundType.WOOL) return "fabric";
        if (s == SoundType.SAND || s == SoundType.SUSPICIOUS_SAND) return "sand";
        if (s == SoundType.GRAVEL || s == SoundType.SUSPICIOUS_GRAVEL) return "gravel";
        if (s == SoundType.SNOW || s == SoundType.POWDER_SNOW) return "snow";
        if (s == SoundType.GRASS || s == SoundType.ROOTED_DIRT || s == SoundType.MOSS || s == SoundType.MUD) return s == SoundType.MUD ? "mud" : "grass";
        if (s == SoundType.CROP || s == SoundType.SWEET_BERRY_BUSH || s == SoundType.VINE || s == SoundType.CAVE_VINES || s == SoundType.AZALEA_LEAVES || s == SoundType.CHERRY_LEAVES) return "foliage";
        if (s == SoundType.STONE || s == SoundType.DEEPSLATE || s == SoundType.TUFF || s == SoundType.CALCITE || s == SoundType.BASALT || s == SoundType.POLISHED_DEEPSLATE || s == SoundType.DEEPSLATE_BRICKS || s == SoundType.NETHER_BRICKS || s == SoundType.MUD_BRICKS) return "stone";
        return null;
    }
}
