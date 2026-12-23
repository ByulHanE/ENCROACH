package com.example.encroach.client.gun;

import com.example.encroach.EncroachMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 근접무기 3인칭 상자 그리기 (2026-12-20, 리소스 방식) — 1인칭과 같은 총기팩 geo 모델
 * (custom/encroach_gun/.../geo_models/melee/&lt;무기&gt;_geo.json) 의 뼈 하나에 든 상자를 TaCZ 와 같은 면 · uv 규칙으로 그림.
 * 그림 = textures/melee/&lt;무기&gt;_uv.png. 좌표는 geo 그대로 (1 = 1px, y 위).
 * 예전 원본 메시 방식(WeaponMesh · meleemesh/*.bin)을 대신함.
 */
public final class MeleeBoxes {
    private static final String PACK = "custom/encroach_gun/assets/encroach_gun/";
    private static final Map<String, Optional<Model>> CACHE = new HashMap<>();

    private MeleeBoxes() {}

    /** 뼈 이름 → 사각형들 [면][x y z u v ×4 + nx ny nz] */
    record Model(ResourceLocation tex, Map<String, float[][]> bones) {}

    static void clear() {
        CACHE.clear();
    }

    static boolean has(String id) {
        return id != null && get(id) != null;
    }

    private static Model get(String id) {
        return CACHE.computeIfAbsent(id, MeleeBoxes::load).orElse(null);
    }

    private static Optional<Model> load(String id) {
        Optional<Resource> r = Minecraft.getInstance().getResourceManager()
                .getResource(EncroachMod.id(PACK + "geo_models/melee/" + id + "_geo.json"));
        if (r.isEmpty()) return Optional.empty();
        try (Reader rd = r.get().openAsReader()) {
            JsonObject geo = JsonParser.parseReader(rd).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            JsonObject desc = geo.getAsJsonObject("description");
            float tw = desc.get("texture_width").getAsFloat(), th = desc.get("texture_height").getAsFloat();
            Map<String, float[][]> bones = new HashMap<>();
            for (JsonElement be : geo.getAsJsonArray("bones")) {
                JsonObject b = be.getAsJsonObject();
                if (!b.has("cubes")) continue;
                List<float[]> quads = new ArrayList<>();
                for (JsonElement ce : b.getAsJsonArray("cubes")) {
                    JsonObject c = ce.getAsJsonObject();
                    if (!c.has("uv") || !c.get("uv").isJsonObject()) continue;     // 손 자리 표시 상자 등 (면 uv 없는 것) 은 안 그림
                    cube(quads, floats(c.getAsJsonArray("origin")), floats(c.getAsJsonArray("size")), c.getAsJsonObject("uv"), tw, th);
                }
                if (!quads.isEmpty()) bones.put(b.get("name").getAsString(), quads.toArray(new float[0][]));
            }
            return Optional.of(new Model(EncroachMod.id(PACK + "textures/melee/" + id + "_uv.png"), bones));
        } catch (Throwable t) {
            LogUtils.getLogger().warn("[잠식] 근접 모델 {} 읽기 실패: {}", id, t.toString());
            return Optional.empty();
        }
    }

    /** TaCZ BedrockCubePerFace 와 같은 꼭짓점 순서 · uv (geo 좌표, y 위) */
    private static void cube(List<float[]> out, float[] o, float[] s, JsonObject uv, float tw, float th) {
        float x0 = o[0], x1 = o[0] + s[0], yb = o[1], yt = o[1] + s[1], z0 = o[2], z1 = o[2] + s[2];
        float[][] v = {
                {x0, yt, z0}, {x1, yt, z0}, {x1, yb, z0}, {x0, yb, z0},
                {x0, yt, z1}, {x1, yt, z1}, {x1, yb, z1}, {x0, yb, z1}};
        face(out, uv, "up", v, new int[]{5, 4, 0, 1}, 0, 1, 0, tw, th);
        face(out, uv, "down", v, new int[]{2, 3, 7, 6}, 0, -1, 0, tw, th);
        face(out, uv, "east", v, new int[]{0, 4, 7, 3}, -1, 0, 0, tw, th);
        face(out, uv, "north", v, new int[]{1, 0, 3, 2}, 0, 0, -1, tw, th);
        face(out, uv, "west", v, new int[]{5, 1, 2, 6}, 1, 0, 0, tw, th);
        face(out, uv, "south", v, new int[]{4, 5, 6, 7}, 0, 0, 1, tw, th);
    }

    private static final float[][] UVW = {{1, 0}, {0, 0}, {0, 1}, {1, 1}};

    private static void face(List<float[]> out, JsonObject uv, String key, float[][] v, int[] idx,
                             float nx, float ny, float nz, float tw, float th) {
        if (!uv.has(key)) return;
        JsonObject f = uv.getAsJsonObject(key);
        float[] p = floats(f.getAsJsonArray("uv")), sz = floats(f.getAsJsonArray("uv_size"));
        float[] q = new float[23];
        for (int k = 0; k < 4; k++) {
            float[] c = v[idx[k]];
            q[k * 5] = c[0];
            q[k * 5 + 1] = c[1];
            q[k * 5 + 2] = c[2];
            q[k * 5 + 3] = (p[0] + UVW[k][0] * sz[0]) / tw;
            q[k * 5 + 4] = (p[1] + UVW[k][1] * sz[1]) / th;
        }
        q[20] = nx;
        q[21] = ny;
        q[22] = nz;
        out.add(q);
    }

    private static float[] floats(JsonArray a) {
        float[] r = new float[a.size()];
        for (int i = 0; i < r.length; i++) r[i] = a.get(i).getAsFloat();
        return r;
    }

    /** 지금 틀(geo 좌표)에 뼈 하나를 그림. dy: 뼈 기준을 옮김 (카타나 3인칭 틀은 geo y 9.5 가 기준) */
    static void draw(PoseStack ps, MultiBufferSource buf, int light, String id, String bone, float dy) {
        Model m = get(id);
        if (m == null) return;
        float[][] qs = m.bones().get(bone);
        if (qs == null) return;
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(m.tex()));
        PoseStack.Pose pose = ps.last();
        for (float[] q : qs) {
            for (int k = 0; k < 4; k++) {
                vc.addVertex(pose, q[k * 5], q[k * 5 + 1] + dy, q[k * 5 + 2]).setColor(255, 255, 255, 255)
                        .setUv(q[k * 5 + 3], q[k * 5 + 4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                        .setNormal(pose, q[20], q[21], q[22]);
            }
        }
    }
}
