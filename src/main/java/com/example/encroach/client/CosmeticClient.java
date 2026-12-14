package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.cosmetic.CosmeticPayloads;
import com.example.encroach.cosmetic.Cosmetics;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 치장 (12/7) 클라: U 키 = 치장 창, 플레이어 그리기에 치장 층(CosmeticLayer), 치장 모델 읽기(assets/encroach/cosmetic/&lt;id&gt;.json).
 * 모델 JSON: {"texture": 그림, "w","h": 그림 크기, "cubes": [{"bone": 부위, "from":[x,y,z], "size":[w,h,d], "uv":[u,v], "inflate": 부풀림,
 *   "mirror": 좌우 반전, "pivot":[x,y,z], "rot":[x,y,z](도)}], "outfit": 의상 그림(플레이어 스킨 배치, 있으면),
 *   "covers": ["HEAD","BODY"…] 의상이 덮어서 안 그리는 칸 (HEAD 면 투구도)}
 * 부위: head · body(가슴) · waist(허리, 가슴 아래 마디) · right_arm · right_forearm · left_arm · left_forearm · right_leg · right_shin · left_leg · left_shin
 * (좌표는 바닐라 플레이어 부위 기준 px — 머리 상자 (-4,-8,-4)~(4,0,4), 가슴 (−4,0,−2)~(4,6,2) …)
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class CosmeticClient {
    private CosmeticClient() {}

    public static final KeyMapping KEY = new KeyMapping("key.encroach.cosmetic", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, "key.categories.encroach");

    @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e) { e.register(KEY); }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        while (KEY.consumeClick()) if (mc.screen == null) PacketDistributor.sendToServer(new CosmeticPayloads.Open());
    }

    @SubscribeEvent
    public static void screens(RegisterMenuScreensEvent e) { e.register(Cosmetics.MENU.get(), com.example.encroach.client.gui.CosmeticScreen::new); }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers e) {
        for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof PlayerRenderer r) { r.addLayer(new CosmeticLayer(r)); r.addLayer(new GasMaskLayer<>(r)); r.addLayer(new BiteLayer(r)); }   // 물린 상처 (12/11)   // 방독면 아이템 (12/11)
    }

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener((ResourceManagerReloadListener) rm -> MODELS.clear());
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { Cosmetics.CLIENT.clear(); }

    // ---------------------------------------------------------------- 모델
    /** 움직이는 묶음 (12/8 · 47): 이 묶음의 상자들은 기준점(pivot)을 중심으로 함께 돌고 · 커지고 · 깜빡임. 부모 묶음 아래에 달면 사슬(꼬리 · 촉수) */
    public static final class Group {
        public final String name, bone, parent; public final PartPose base; public final JsonObject anim;
        public final List<ModelPart> parts = new ArrayList<>();                     // 보통 뿌리 · 발광 뿌리에 있는 같은 묶음
        Group(String name, String bone, String parent, PartPose base, JsonObject anim) { this.name = name; this.bone = bone; this.parent = parent; this.base = base; this.anim = anim; }
    }
    /** 발광 상자 (어두워도 밝게, 더해지는 빛) — 세기는 glow 설정: base · pulse[세기, 빠르기] · flash[주기 초, 길이 초, 늦춤 초] · blink[주기 초, 길이 틱, 늦춤 초] */
    public record Glow(String bone, List<ModelPart> chain, JsonObject spec) {}
    public record Baked(ModelPart root, ResourceLocation texture, ResourceLocation outfit, boolean translucent, Set<String> covers,
                        Map<String, Group> groups, List<Glow> glows) {}
    private static final Map<String, Optional<Baked>> MODELS = new HashMap<>();
    public static final String[] BONES = {"head", "body", "waist", "right_arm", "right_forearm", "left_arm", "left_forearm",
            "right_leg", "right_shin", "left_leg", "left_shin"};

    /** 지금 입은 의상이 그 칸을 덮는지 (3D 의상) */
    public static boolean covered(net.minecraft.world.entity.player.Player p, Cosmetics.Slot s) {
        if (!(Cosmetics.worn(p)[Cosmetics.Slot.OUTFIT.ordinal()].getItem() instanceof com.example.encroach.cosmetic.CosmeticItem ci)) return false;
        Baked b = model(ci.id);
        return b != null && b.covers().contains(s.name());
    }
    public static Baked model(String id) {
        return MODELS.computeIfAbsent(id, CosmeticClient::load).orElse(null);
    }
    private static Optional<Baked> load(String id) {
        try {
            Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(EncroachMod.id("cosmetic/" + id + ".json"));
            if (r.isEmpty()) return Optional.empty();
            JsonObject o;
            try (Reader rd = new InputStreamReader(r.get().open(), StandardCharsets.UTF_8)) { o = JsonParser.parseReader(rd).getAsJsonObject(); }
            // 묶음 정의 (부모가 먼저 오도록 적혀 있음)
            Map<String, JsonObject> gdef = new LinkedHashMap<>();
            if (o.has("groups")) for (JsonElement e : o.getAsJsonArray("groups")) { JsonObject g = e.getAsJsonObject(); gdef.put(g.get("name").getAsString(), g); }
            JsonArray cubes = o.has("cubes") ? o.getAsJsonArray("cubes") : new JsonArray();
            int w = o.has("w") ? o.get("w").getAsInt() : 64, h = o.has("h") ? o.get("h").getAsInt() : 64;
            List<String[]> glowPaths = new ArrayList<>(); List<JsonObject> glowSpecs = new ArrayList<>();
            ModelPart solid = build(cubes, gdef, false, w, h, null, null);
            ModelPart glow = build(cubes, gdef, true, w, h, glowPaths, glowSpecs);
            Map<String, Group> groups = new LinkedHashMap<>();
            for (var en : gdef.entrySet()) {
                JsonObject g = en.getValue();
                float[] pv = f3(g.getAsJsonArray("pivot")), rt = g.has("rot") ? f3(g.getAsJsonArray("rot")) : new float[3];
                Group gr = new Group(en.getKey(), g.get("bone").getAsString(), g.has("parent") ? g.get("parent").getAsString() : null,
                        PartPose.offsetAndRotation(0, 0, 0, (float) Math.toRadians(rt[0]), (float) Math.toRadians(rt[1]), (float) Math.toRadians(rt[2])),
                        g.has("anim") ? g.getAsJsonObject("anim") : new JsonObject());
                for (ModelPart root : new ModelPart[]{solid, glow}) { ModelPart p = find(root, gdef, en.getKey()); if (p != null) gr.parts.add(p); }
                groups.put(en.getKey(), gr);
            }
            List<Glow> glows = new ArrayList<>();
            for (int i = 0; i < glowPaths.size(); i++) {
                String[] path = glowPaths.get(i);
                List<ModelPart> chain = new ArrayList<>();
                ModelPart cur = glow;
                for (String n : path) { cur = cur.getChild(n); chain.add(cur); }
                glows.add(new Glow(path[0], chain, glowSpecs.get(i)));
            }
            ResourceLocation tex = o.has("texture") ? ResourceLocation.parse(o.get("texture").getAsString()) : null;
            ResourceLocation outfit = o.has("outfit") ? ResourceLocation.parse(o.get("outfit").getAsString()) : null;
            Set<String> covers = new HashSet<>();                                  // 3D 의상이 덮는 칸 (HEAD · FACE · BODY)
            if (o.has("covers")) for (JsonElement c : o.getAsJsonArray("covers")) covers.add(c.getAsString());
            return Optional.of(new Baked(solid, tex, outfit, o.has("translucent") && o.get("translucent").getAsBoolean(), covers, groups, glows));
        } catch (Exception ex) {
            com.mojang.logging.LogUtils.getLogger().warn("치장 모델 읽기 실패 " + id + ": " + ex);
            return Optional.empty();
        }
    }
    /** 묶음의 뼈 기준 절대 기준점 */
    private static float[] pivotOf(Map<String, JsonObject> gdef, String g) { return f3(gdef.get(g).getAsJsonArray("pivot")); }
    private static List<String> pathOf(Map<String, JsonObject> gdef, String g) {
        LinkedList<String> l = new LinkedList<>();
        for (String cur = g; cur != null; cur = gdef.get(cur).has("parent") ? gdef.get(cur).get("parent").getAsString() : null) l.addFirst("g_" + cur);
        l.addFirst(gdef.get(g).get("bone").getAsString());
        return l;
    }
    private static ModelPart find(ModelPart root, Map<String, JsonObject> gdef, String g) {
        ModelPart cur = root;
        for (String n : pathOf(gdef, g)) { if (!cur.hasChild(n)) return null; cur = cur.getChild(n); }
        return cur;
    }
    /** 뿌리 하나 만들기: glowPass = 발광 상자만 (잎마다 따로), 아니면 보통 상자 */
    private static ModelPart build(JsonArray cubes, Map<String, JsonObject> gdef, boolean glowPass, int w, int h, List<String[]> glowPaths, List<JsonObject> glowSpecs) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        Map<String, CubeListBuilder> lists = new LinkedHashMap<>();
        Map<String, CubeListBuilder> glists = new LinkedHashMap<>();
        if (!glowPass) for (JsonElement el : cubes) {                              // 돌리지 않은 · 묶음 없는 상자는 부위마다 한 묶음
            JsonObject c = el.getAsJsonObject();
            if (c.has("rot") || c.has("group") || c.has("glow")) continue;
            addBox(lists.computeIfAbsent(c.get("bone").getAsString(), k -> CubeListBuilder.create()), c, 0, 0, 0);
        }
        if (!glowPass) for (JsonElement el : cubes) {                              // 묶음 상자
            JsonObject c = el.getAsJsonObject();
            if (!c.has("group") || c.has("glow")) continue;
            String g = c.get("group").getAsString();
            float[] pv = pivotOf(gdef, g);
            addBox(glists.computeIfAbsent(g, k -> CubeListBuilder.create()), c, pv[0], pv[1], pv[2]);
        }
        Map<String, PartDefinition> bones = new HashMap<>();
        for (String b : BONES) bones.put(b, root.addOrReplaceChild(b, lists.getOrDefault(b, CubeListBuilder.create()), PartPose.ZERO));
        Map<String, PartDefinition> gparts = new HashMap<>();
        for (var en : gdef.entrySet()) {                                           // 묶음 나무 (부모 먼저)
            JsonObject g = en.getValue();
            String parent = g.has("parent") ? g.get("parent").getAsString() : null;
            float[] pv = f3(g.getAsJsonArray("pivot")), rt = g.has("rot") ? f3(g.getAsJsonArray("rot")) : new float[3];
            float[] pp = parent == null ? new float[3] : pivotOf(gdef, parent);
            PartDefinition up = parent == null ? bones.get(g.get("bone").getAsString()) : gparts.get(parent);
            if (up == null) continue;
            gparts.put(en.getKey(), up.addOrReplaceChild("g_" + en.getKey(), glists.getOrDefault(en.getKey(), CubeListBuilder.create()),
                    PartPose.offsetAndRotation(pv[0] - pp[0], pv[1] - pp[1], pv[2] - pp[2], (float) Math.toRadians(rt[0]), (float) Math.toRadians(rt[1]), (float) Math.toRadians(rt[2]))));
        }
        int n = 0;
        for (JsonElement el : cubes) {                                             // 돌린 상자 (예전 방식) · 발광 상자는 하나씩 따로
            JsonObject c = el.getAsJsonObject();
            boolean isGlow = c.has("glow");
            if (glowPass != isGlow) continue;
            if (!isGlow && (!c.has("rot") || c.has("group"))) continue;
            float[] pv = c.has("pivot") ? f3(c.getAsJsonArray("pivot")) : new float[3], rt = c.has("rot") ? f3(c.getAsJsonArray("rot")) : new float[3];
            String g = c.has("group") ? c.get("group").getAsString() : null;
            float[] gp = g == null ? new float[3] : pivotOf(gdef, g);
            PartDefinition up = g == null ? bones.get(c.get("bone").getAsString()) : gparts.get(g);
            if (up == null) continue;
            CubeListBuilder cb = CubeListBuilder.create();
            addBox(cb, c, pv[0], pv[1], pv[2]);
            String name = (isGlow ? "glow" : "r") + (n++);
            up.addOrReplaceChild(name, cb, PartPose.offsetAndRotation(pv[0] - gp[0], pv[1] - gp[1], pv[2] - gp[2],
                    (float) Math.toRadians(rt[0]), (float) Math.toRadians(rt[1]), (float) Math.toRadians(rt[2])));
            if (isGlow) {
                List<String> path = g == null ? new ArrayList<>(List.of(c.get("bone").getAsString())) : new ArrayList<>(pathOf(gdef, g));
                path.add(name);
                glowPaths.add(path.toArray(String[]::new));
                glowSpecs.add(c.get("glow").isJsonObject() ? c.getAsJsonObject("glow") : new JsonObject());
            }
        }
        return LayerDefinition.create(mesh, w, h).bakeRoot();
    }
    private static void addBox(CubeListBuilder b, JsonObject c, float ox, float oy, float oz) {
        float[] f = f3(c.getAsJsonArray("from")), s = f3(c.getAsJsonArray("size"));
        JsonArray uv = c.getAsJsonArray("uv");
        float inf = c.has("inflate") ? c.get("inflate").getAsFloat() : 0;
        float[] g = c.has("grow") ? f3(c.getAsJsonArray("grow")) : new float[3];          // 축마다 줄임 (소수 크기 상자를 정수 그림 칸으로)
        b.texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt()).mirror(c.has("mirror") && c.get("mirror").getAsBoolean())
                .addBox(f[0] - ox, f[1] - oy, f[2] - oz, s[0], s[1], s[2], new CubeDeformation(inf + g[0], inf + g[1], inf + g[2]));
    }
    private static float[] f3(JsonArray a) { return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()}; }
}
