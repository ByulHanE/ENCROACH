"""잿빛 이빨 모델 단계 (12/11) — 3면도(ash_teeth_design.py)를 그대로 게임 모델로 옮김.
 1) 스킨 14장: 겉옷 · 소매 · 바지 층을 몸 층에 합쳐 구움 (사람 NPC 는 머리 모자 층만 그림) → textures/entity/gang/ash_teeth/<역할>_<번호>.png
 2) 덧붙는 상자 아틀라스(ash_teeth_gear.png) + GangGearLayer.java — 상자마다 켜고 끄는 비트(두건 매듭 색 · 깡통 방독면 · 우두머리 목 방독면 · 어깨받이 · 타이어 보호대)
    뼈 기준점: head · body (0,0,0) · 오른팔 (-5,2,0) · 왼팔 (5,2,0) · 다리 아래 마디 (±1.9,18,0) — PmcRenderer.createLayer 와 같음
 3) 콘셉트 3면도 | 모델 렌더 3면도 나란히 (검수)
python3 tools/mobdocs/gangs/ash_teeth_model.py <미리보기 출력폴더>"""
import os, sys, random
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as D
from PIL import Image, ImageDraw
ROOT = os.path.abspath(os.path.join(HERE, "../../.."))
TEX_DIR = os.path.join(ROOT, "src/main/resources/assets/encroach/textures/entity/gang/ash_teeth")
JAVA = os.path.join(ROOT, "src/main/java/com/example/encroach/client/npc/GangGearLayer.java")
MAIN = __name__ == "__main__"
OUT = sys.argv[1] if MAIN and len(sys.argv) > 1 else "/tmp"
os.makedirs(TEX_DIR, exist_ok=True)

# ---------------------------------------------------------------- 1) 스킨
ROLES = {"leader": ["leader", "leader_b"], "gunner": ["gunner_a", "gunner_b", "gunner_c", "gunner_d", "gunner_e", "gunner_f"],
         "rusher": ["rusher", "rusher_b"], "decoy": ["decoy", "decoy_b"]}
FLAT = [((16, 32), (16, 16), (24, 16)), ((40, 32), (40, 16), (16, 16)), ((48, 48), (32, 48), (16, 16)), ((0, 32), (0, 16), (16, 16)), ((0, 48), (16, 48), (16, 16))]
def bake(sk):
    sk = sk.copy()
    for (su, sv), (du, dv), (w, h) in FLAT:
        over = sk.crop((su, sv, su + w, sv + h)); base = sk.crop((du, dv, du + w, dv + h))
        base.alpha_composite(over); sk.paste(base, (du, dv)); sk.paste(Image.new("RGBA", (w, h), (0, 0, 0, 0)), (su, sv))
    return sk
KNOT = {D.C("6e6e6a"): "knot_ash", D.C("3a3a3c"): "knot_char", D.C("8a7a4a"): "knot_mus"}
concept, baked, skin_list = {}, {}, []                     # skin_list: (역할, 번호, 디자인 키)
for role, keys in ROLES.items():
    for n, k in enumerate(keys):
        img = D.build(D.PEOPLE[k], D.D_seed(k))
        concept[k] = img; baked[k] = bake(img)
        if MAIN: baked[k].save(os.path.join(TEX_DIR, f"{role}_{n}.png"))
        skin_list.append((role, n, k))

# ---------------------------------------------------------------- 2) 상자 (이름, 뼈, 절대 from, to, 칠하기, 비트)
BIT = {"knot_ash": 1, "knot_char": 2, "knot_mus": 4, "canmask": 8, "leader": 16, "elbow_r": 32, "elbow_l": 64, "knee_r": 128, "knee_l": 256, "shoulder_r": 512}
PIVOT = {"head": (0, 0, 0), "body": (0, 0, 0), "rarm": (-5, 2, 0), "larm": (5, 2, 0), "rleg": (-1.9, 18, 0), "lleg": (1.9, 18, 0)}
def knot(c): return [("tail1", (-1.2, -1.8, 4.2), (-0.2, 1.0, 4.7), D.tex_flat(D.sh(c, 0.8))), ("tail2", (0.3, -1.8, 4.2), (1.3, 0.4, 4.7), D.tex_flat(D.sh(c, 0.8))),
                     ("knot", (-1.0, -3.2, 4.0), (1.0, -1.8, 4.8), D.tex_flat(D.sh(c, 0.6)))]
BOXES = []
for c, grp in KNOT.items():
    for nm, f, t, fn in knot(c): BOXES.append((f"{grp}_{nm}", "head", f, t, fn, grp))
BOXES += [("can", "head", (-1.6, -2.9, -6.6), (1.6, 0.1, -4.4), D.tex_tin, "canmask"),
          ("can_rim", "head", (-2.0, -3.1, -4.6), (2.0, 0.3, -4.2), D.tex_flat(D.RUBBER_L, 3), "canmask"),
          ("can_tape", "head", (-1.7, -1.7, -6.0), (1.7, -1.1, -4.3), D.tex_flat(D.TAPE, 3), "canmask"),
          ("neck_rubber", "body", (-2.6, -0.1, -2.9), (2.6, 1.3, -2.2), D.tex_flat(D.RUBBER, 3), "leader"),
          ("neck_can", "body", (-1.4, 0.6, -4.3), (1.4, 3.2, -2.6), D.tex_tin, "leader"),
          ("pauldron_l", "larm", (3.6, -1.0, -2.8), (8.8, 2.4, 2.8), D.tex_tire, "leader"),
          ("elbow_r", "rarm", (-8.7, 4.4, -2.7), (-5.4, 7.0, 2.7), D.tex_tire, "elbow_r"),
          ("elbow_l", "larm", (5.4, 4.4, -2.7), (8.7, 7.0, 2.7), D.tex_tire, "elbow_l"),
          ("knee_r", "rleg", (-4.5, 17.0, -2.9), (0.3, 19.6, -1.6), D.tex_tire, "knee_r"),
          ("knee_l", "lleg", (-0.3, 17.0, -2.9), (4.5, 19.6, -1.6), D.tex_tire, "knee_l"),
          ("shoulder_r", "rarm", (-8.8, -1.0, -2.8), (-3.6, 2.4, 2.8), D.tex_tire, "shoulder_r")]

# 아틀라스: 상자 크기는 정수 칸으로 (마크 상자 UV 는 정수), 남는 소수는 CubeDeformation 대신 위치로 맞춤
R = random.Random(11)
atlas = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
uv, dims = {}, {}
x = y = shelf = 0
for name, bone, f, t, fn, grp in sorted(BOXES, key=lambda b: -((b[3][1] - b[2][1]) + (b[3][2] - b[2][2]))):
    w, h, d = (max(1, round(t[i] - f[i])) for i in range(3))
    dims[name] = (w, h, d)
    nw, nh = 2 * (d + w), d + h
    if x + nw > 64: x, y, shelf = 0, y + shelf, 0
    assert y + nh <= 64, "아틀라스 넘침"
    uv[name] = (x, y)
    for face, (fx, fy, fw, fh) in D.face_rects(x, y, w, h, d).items():
        atlas.paste(fn(fw, fh, face, R).convert("RGBA"), (fx, fy))
    x += nw; shelf = max(shelf, nh)
if MAIN: atlas.save(os.path.join(TEX_DIR, "gear.png"))

def fl(v): return ("%.2f" % v).rstrip("0").rstrip(".") + "F"
lines = {b: [] for b in PIVOT}
for name, bone, f, t, fn, grp in BOXES:
    w, h, d = dims[name]; u, v = uv[name]; p = PIVOT[bone]
    cx, cy, cz = ((f[i] + t[i]) / 2 - p[i] for i in range(3))                  # 가운데를 맞춤 (크기는 정수로)
    lines[bone].append((name, grp, 'CubeListBuilder.create().texOffs(%d, %d).addBox(%s, %s, %s, %d, %d, %d)' % (u, v, fl(cx - w / 2), fl(cy - h / 2), fl(cz - d / 2), w, h, d)))

skins_java = ", ".join('"%s_%d"' % (r, n) for r, n, k in skin_list)
def face_bits(k):
    p = D.PEOPLE[k]; b = 0
    if p.get("face") == "canmask": b |= BIT["canmask"]
    elif p.get("face", "bandana") == "bandana": b |= BIT[KNOT[p["bandana"]]]
    if p.get("leader"): b |= BIT["leader"]
    return b
face_java = ", ".join(str(face_bits(k)) for r, n, k in skin_list)
roles_java = ", ".join('"%s"' % r for r in ROLES)
counts_java = ", ".join(str(len(v)) for v in ROLES.values())
parts_def = []
for bone, ls in lines.items():
    parts_def.append('        PartDefinition %s = r.addOrReplaceChild("%s", CubeListBuilder.create(), PartPose.ZERO);' % (bone, bone))
    for name, grp, cb in ls: parts_def.append('        %s.addOrReplaceChild("%s", %s, PartPose.ZERO);   // %s' % (bone, name, cb, grp))
bits_java = "\n".join('    public static final int %s = %d;' % (k.upper(), v) for k, v in BIT.items())
grp_java = ",\n            ".join('{"%s", "%s", "%d"}' % (bone, name, BIT[grp]) for bone, ls in lines.items() for name, grp, cb in ls)
java = '''package com.example.encroach.client.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.npc.PmcEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * 갱단 '잿빛 이빨' 덧붙는 모델 (12/11 모델 단계) — 두건 매듭(색 3가지) · 사제 깡통 방독면 · 우두머리 목 방독면 + 왼어깨 타이어 · 타이어 팔꿈치 · 무릎 · 어깨 보호대.
 * 상자 목록 · UV · 스킨 표는 tools/mobdocs/gangs/ash_teeth_model.py 가 만듦(3면도를 그대로 옮김) — 손으로 고치지 말고 스크립트를 고칠 것.
 * 어떤 상자를 그릴지는 GEAR(엔티티 → 비트)가 정함: 갱단 엔티티 단계에서 연결 (그전엔 0 = 아무것도 안 그림).
 * 비트 = 스킨 표(FACE: 얼굴 · 우두머리) | 사람마다 무작위(팔꿈치 · 무릎 · 어깨).
 */
public class GangGearLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("gang_gear"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/gang/ash_teeth/gear.png");
    /** 스킨 · 비트 표는 공통 클래스 entity.npc.GangLook (서버도 씀) */
    public static ResourceLocation skin(String role, int n) { return EncroachMod.id("textures/entity/gang/ash_teeth/" + role + "_" + n + ".png"); }
    /** 엔티티 → 그릴 상자 비트 */
    public static java.util.function.ToIntFunction<PmcEntity> GEAR = PmcEntity::gangGear;

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
%PARTS%
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static final String[][] GROUP = {
            %GROUP%};
    private final ModelPart head, body, rarm, larm, rleg, lleg;
    private final ModelPart[] parts = new ModelPart[GROUP.length];
    private final int[] bits = new int[GROUP.length];
    public GangGearLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p, EntityModelSet set) {
        super(p);
        ModelPart root = set.bakeLayer(LAYER);
        head = root.getChild("head"); body = root.getChild("body"); rarm = root.getChild("rarm"); larm = root.getChild("larm"); rleg = root.getChild("rleg"); lleg = root.getChild("lleg");
        for (int i = 0; i < GROUP.length; i++) { parts[i] = root.getChild(GROUP[i][0]).getChild(GROUP[i][1]); bits[i] = Integer.parseInt(GROUP[i][2]); }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible()) return;
        int g = GEAR.applyAsInt(e);
        if (g == 0) return;
        for (int i = 0; i < parts.length; i++) parts[i].visible = (g & bits[i]) != 0;
        PmcRenderer.PmcModel m = this.getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        int ov = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        draw(pose, vc, light, ov, head, m.head, null);
        draw(pose, vc, light, ov, body, m.body, null);
        draw(pose, vc, light, ov, rarm, m.rightArm, null);
        draw(pose, vc, light, ov, larm, m.leftArm, null);
        draw(pose, vc, light, ov, rleg, m.rightLeg, m.rLegLo);
        draw(pose, vc, light, ov, lleg, m.leftLeg, m.lLegLo);
    }
    private static void draw(PoseStack pose, VertexConsumer vc, int light, int ov, ModelPart mine, ModelPart bone, ModelPart lower) {
        if (!bone.visible) return;
        pose.pushPose();
        bone.translateAndRotate(pose);
        if (lower != null) lower.translateAndRotate(pose);
        mine.render(pose, vc, light, ov);
        pose.popPose();
    }
}
'''
java = (java.replace("%BITS%", bits_java).replace("%ROLES%", roles_java).replace("%COUNTS%", counts_java).replace("%SKINS%", skins_java)
        .replace("%FACE%", face_java).replace("%PARTS%", "\n".join(parts_def)).replace("%GROUP%", grp_java))
LOOK = os.path.join(ROOT, "src/main/java/com/example/encroach/entity/npc/GangLook.java")
look = '''package com.example.encroach.entity.npc;

/**
 * 갱단 '잿빛 이빨' 겉모습 표 (서버 · 클라 공통) — tools/mobdocs/gangs/ash_teeth_model.py 가 만듦, 손으로 고치지 말 것.
 * 스킨: textures/entity/gang/ash_teeth/<역할>_<번호>.png · 덧붙는 상자 비트(client.npc.GangGearLayer).
 */
public final class GangLook {
    private GangLook() {}
%BITS%
    /** 무작위로 고르는 보호대 비트 */
    public static final int[] GUARDS = {ELBOW_R, ELBOW_L, KNEE_R, KNEE_L, SHOULDER_R};
    /** 스킨 묶음 이름 → 장수 */
    public static final String[] ROLES = {%ROLES%};
    public static final int[] ROLE_SKINS = {%COUNTS%};
    /** 스킨 순서대로: 이름 · 얼굴/우두머리 비트 */
    public static final String[] SKINS = {%SKINS%};
    public static final int[] FACE = {%FACE%};
    public static int count(String role) { for (int i = 0; i < ROLES.length; i++) if (ROLES[i].equals(role)) return ROLE_SKINS[i]; return 1; }
    public static int face(String role, int n) {
        String k = role + "_" + n;
        for (int i = 0; i < SKINS.length; i++) if (SKINS[i].equals(k)) return FACE[i];
        return 0;
    }
}
'''.replace("%BITS%", bits_java).replace("%ROLES%", roles_java).replace("%COUNTS%", counts_java).replace("%SKINS%", skins_java).replace("%FACE%", face_java)
if MAIN: open(JAVA, "w").write(java); open(LOOK, "w").write(look)

# ---------------------------------------------------------------- 3) 모델 렌더 (구운 스킨 + 아틀라스 상자, 정수 크기 그대로) vs 콘셉트
OUTER = ((16, 32), (40, 32), (48, 48), (0, 32), (0, 48))
def model_view(k, view, S=12, pad=40):
    p = D.PEOPLE[k]; sk = baked[k]
    g = face_bits(k)
    for nm in p.get("guards", ()):
        if nm in BIT: g |= BIT[nm]
    q = []
    def add(f, t, imf):
        (x0, y0, z0), (x1, y1, z1) = f, t
        if view == "front": q.append((z0, x0, y0, x1, y1, imf("front")))
        elif view == "back": q.append((-z1, -x1, y0, -x0, y1, imf("back")))
        else: q.append((x0, -z1, y0, -z0, y1, imf("right")))
    for f, t, (u, v), (w, h, d), inf in D.PARTS:
        if (u, v) in OUTER: continue
        add(tuple(a - inf for a in f), tuple(b + inf for b in t), lambda face, u=u, v=v, w=w, h=h, d=d: D.uvface(sk, u, v, w, h, d, face))
    for name, bone, f, t, fn, grp in BOXES:
        if not g & BIT[grp]: continue
        w, h, d = dims[name]; u, v = uv[name]
        c = [(f[i] + t[i]) / 2 for i in range(3)]
        add((c[0] - w / 2, c[1] - h / 2, c[2] - d / 2), (c[0] + w / 2, c[1] + h / 2, c[2] + d / 2), lambda face, u=u, v=v, w=w, h=h, d=d: D.uvface(atlas, u, v, w, h, d, face))
    W, H = 26 * S + 2 * pad, 34 * S + 2 * pad
    out = Image.new("RGBA", (W, H), (0, 0, 0, 0)); ox, oy = W // 2, pad + 10 * S
    for _, x0, y0, x1, y1, im in sorted(q, key=lambda e: -e[0]):
        w = max(1, round((x1 - x0) * S)); h = max(1, round((y1 - y0) * S))
        out.alpha_composite(im.resize((w, h), Image.NEAREST), (round(ox + x0 * S), round(oy + y0 * S)))
    return out
def compare(k):
    p = D.PEOPLE[k]
    rows = [[D.render(concept[k], D.boxes(p), v, 3, S=9, pad=24) for v in ("front", "right", "back")], [model_view(k, v, S=9, pad=24) for v in ("front", "right", "back")]]
    cw, ch = rows[0][0].width, rows[0][0].height
    W, H = 3 * cw + 200, 2 * ch + 70
    im = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(im)
    for c, name in enumerate(("정면", "측면(오른쪽)", "후면")): d.text((180 + c * cw + cw // 2, 26), name, font=D.font(18), fill=(230, 230, 235), anchor="mm")
    for r_, lab in enumerate(("콘셉트\n3면도", "게임\n모델")):
        d.text((20, 50 + r_ * ch + ch // 2 - 20), lab, font=D.font(17), fill=(236, 232, 220) if r_ else (160, 164, 170))
        for c in range(3): im.paste(rows[r_][c], (180 + c * cw, 50 + r_ * ch), rows[r_][c])
    d.text((20, 50 + 20), p["title"].split(" — ")[0], font=D.font(15), fill=(200, 200, 205))
    im.save(os.path.join(OUT, f"ash_teeth_{k}_model_check.png"))
if MAIN:
    for k in ("leader", "gunner_a", "rusher", "decoy"): compare(k)
if MAIN:
    # 스킨 · 아틀라스 한 장 (8배)
    names = [(f"{r}_{n}", baked[k]) for r, n, k in skin_list] + [("gear", atlas)]
    cols = 5; S = 4
    big = Image.new("RGB", (cols * (64 * S + 16) + 16, ((len(names) + cols - 1) // cols) * (64 * S + 40) + 16), (33, 35, 41)); d = ImageDraw.Draw(big)
    for i, (n, im_) in enumerate(names):
        x = 16 + (i % cols) * (64 * S + 16); y = 16 + (i // cols) * (64 * S + 40)
        d.rectangle([x, y, x + 64 * S, y + 64 * S], fill=(48, 50, 56)); big.paste(im_.resize((64 * S, 64 * S), Image.NEAREST), (x, y), im_.resize((64 * S, 64 * S), Image.NEAREST))
        d.text((x, y + 64 * S + 6), n + ".png", font=D.font(14), fill=(220, 220, 225))
    big.save(os.path.join(OUT, "ash_teeth_textures.png"))
    print("ok", len(skin_list), "skins", len(BOXES), "boxes")
