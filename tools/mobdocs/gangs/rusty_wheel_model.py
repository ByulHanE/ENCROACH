"""녹슨 바퀴 모델 단계 (12/12) — 3면도(rusty_wheel_design.py)를 그대로 게임 모델로 옮김.
 1) 스킨 6장: 겉옷 층을 몸 층에 합쳐 구움 → textures/entity/gang/rusty_wheel/<역할>_<번호>.png
 2) 덧붙는 상자 아틀라스(gear.png) + WheelGearLayer.java + WheelLook.java — 사람(스킨)마다 정해진 상자 비트 (3면도의 그 사람 그대로)
    뼈 기준점: head · body (0,0,0) · 오른팔 (-5,2,0) · 왼팔 (5,2,0) — PmcRenderer.createLayer 와 같음
 3) 콘셉트 3면도 | 모델 렌더 3면도 나란히 (검수)
python3 tools/mobdocs/gangs/rusty_wheel_model.py <미리보기 출력폴더>"""
import os, sys, random
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import rusty_wheel_design as D
import ash_teeth_design as A
from ash_teeth_model import bake
from PIL import Image, ImageDraw
ROOT = os.path.abspath(os.path.join(HERE, "../../.."))
TEX_DIR = os.path.join(ROOT, "src/main/resources/assets/encroach/textures/entity/gang/rusty_wheel")
JAVA = os.path.join(ROOT, "src/main/java/com/example/encroach/client/npc/WheelGearLayer.java")
LOOK = os.path.join(ROOT, "src/main/java/com/example/encroach/entity/npc/WheelLook.java")
MAIN = __name__ == "__main__"
OUT = sys.argv[1] if MAIN and len(sys.argv) > 1 else "/tmp"
os.makedirs(TEX_DIR, exist_ok=True)

ROLES = {"leader": ["leader"], "gunner": ["gunner_a", "gunner_b"], "tool": ["tool_a", "tool_b"], "sniper": ["sniper"]}
concept, baked, skin_list = {}, {}, []
for role, keys in ROLES.items():
    for n, k in enumerate(keys):
        img = D.build(D.PEOPLE[k], D.D_seed("rw_" + k))
        concept[k] = img; baked[k] = bake(img)
        if MAIN: baked[k].save(os.path.join(TEX_DIR, f"{role}_{n}.png"))
        skin_list.append((role, n, k))

# ---------------------------------------------------------------- 2) 상자: 사람마다 boxes(p) 를 모아 같은 상자(이름 · 위치 · 칠)는 하나로, 무리(비트)는 이름 앞부분
PIVOT = {"head": (0, 0, 0), "body": (0, 0, 0), "rarm": (-5, 2, 0), "larm": (5, 2, 0)}
def bone_of(name):
    if name.startswith(("goggles", "mask", "cap")): return "head"
    if name in ("pad_r", "net_sh_r"): return "rarm"
    if name == "pad_l": return "larm"
    return "body"
def group_of(name, p):
    if name == "goggles": return "goggles_%s_%s" % p["goggles"]
    if name.startswith("mask"): return "mask"
    if name in ("hubcap", "sleeves", "sleeve_knot", "tow_chain", "tow_hook"): return "leader"
    if name.startswith("net"): return "net"
    if name.startswith(("wrench", "ham", "drv", "pouch")):
        base = "wrench" if name.startswith("wrench") else "ham" if name.startswith("ham") else "drv" if name.startswith("drv") else "pouch"
        return base + "_" + name[len(base):].replace("_h", "").replace("-", "m").replace(".", "")
    return name
BOXES, seen, groups = [], {}, []
person_bits = {}
for role, n, k in skin_list:
    p = D.PEOPLE[k]
    for name, f, t, fn in D.boxes(p):
        grp = group_of(name, p)
        key = (name, grp, f, t)
        if key not in seen:
            uname = "%s_%d" % (name.replace("-", "m").replace(".", "_"), len(BOXES))
            seen[key] = uname; BOXES.append((uname, bone_of(name), f, t, fn, grp))
        if grp not in groups: groups.append(grp)
assert len(groups) <= 30, groups
BIT = {g: 1 << i for i, g in enumerate(groups)}
for role, n, k in skin_list:
    p = D.PEOPLE[k]; b = 0
    for name, f, t, fn in D.boxes(p): b |= BIT[group_of(name, p)]
    person_bits[k] = b

R = random.Random(12)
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
    for face, (fx, fy, fw, fh) in A.face_rects(x, y, w, h, d).items():
        atlas.paste(fn(fw, fh, face, R).convert("RGBA"), (fx, fy))
    x += nw; shelf = max(shelf, nh)
if MAIN: atlas.save(os.path.join(TEX_DIR, "gear.png"))

def fl(v): return ("%.2f" % v).rstrip("0").rstrip(".") + "F"
lines = {b: [] for b in PIVOT}
for name, bone, f, t, fn, grp in BOXES:
    w, h, d = dims[name]; u, v = uv[name]; p = PIVOT[bone]
    cx, cy, cz = ((f[i] + t[i]) / 2 - p[i] for i in range(3))
    lines[bone].append((name, grp, 'CubeListBuilder.create().texOffs(%d, %d).addBox(%s, %s, %s, %d, %d, %d)' % (u, v, fl(cx - w / 2), fl(cy - h / 2), fl(cz - d / 2), w, h, d)))
parts_def = []
for bone, ls in lines.items():
    parts_def.append('        PartDefinition %s = r.addOrReplaceChild("%s", CubeListBuilder.create(), PartPose.ZERO);' % (bone, bone))
    for name, grp, cb in ls: parts_def.append('        %s.addOrReplaceChild("%s", %s, PartPose.ZERO);   // %s' % (bone, name, cb, grp))
grp_java = ",\n            ".join('{"%s", "%s", "%d"}' % (bone, name, BIT[grp]) for bone, ls in lines.items() for name, grp, cb in ls)
skins_java = ", ".join('"%s_%d"' % (r, n) for r, n, k in skin_list)
gear_java = ", ".join(str(person_bits[k]) for r, n, k in skin_list)
roles_java = ", ".join('"%s"' % r for r in ROLES)
counts_java = ", ".join(str(len(v)) for v in ROLES.values())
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
 * 갱단 '녹슨 바퀴' 덧붙는 모델 (12/12 모델 단계) — 고글(이마 · 눈, 렌즈 2색) · 방독면 코 · 필터 · 저격수 챙 · 타이어 어깨받이 ·
 * 허리 공구(렌치 · 드라이버 · 망치 · 파우치) · 대장 휠캡 · 묶은 소매 · 견인 사슬 · 고리 · 저격수 위장망.
 * 상자 목록 · UV · 비트 표는 tools/mobdocs/gangs/rusty_wheel_model.py 가 만듦(3면도를 그대로 옮김) — 손으로 고치지 말고 스크립트를 고칠 것.
 * 그릴 상자는 엔티티 gangGear 비트 (스폰 때 WheelLook.gear(스킨) 로 정함 — 사람마다 3면도 그대로).
 */
public class WheelGearLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("wheel_gear"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/gang/rusty_wheel/gear.png");
    public static ResourceLocation skin(String role, int n) { return EncroachMod.id("textures/entity/gang/rusty_wheel/" + role + "_" + n + ".png"); }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
%PARTS%
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static final String[][] GROUP = {
            %GROUP%};
    private final ModelPart head, body, rarm, larm;
    private final ModelPart[] parts = new ModelPart[GROUP.length];
    private final int[] bits = new int[GROUP.length];
    public WheelGearLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p, EntityModelSet set) {
        super(p);
        ModelPart root = set.bakeLayer(LAYER);
        head = root.getChild("head"); body = root.getChild("body"); rarm = root.getChild("rarm"); larm = root.getChild("larm");
        for (int i = 0; i < GROUP.length; i++) { parts[i] = root.getChild(GROUP[i][0]).getChild(GROUP[i][1]); bits[i] = Integer.parseInt(GROUP[i][2]); }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible() || !e.wheel()) return;
        int g = e.gangGear();
        if (g == 0) return;
        for (int i = 0; i < parts.length; i++) parts[i].visible = (g & bits[i]) != 0;
        PmcRenderer.PmcModel m = this.getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        int ov = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        draw(pose, vc, light, ov, head, m.head);
        draw(pose, vc, light, ov, body, m.body);
        draw(pose, vc, light, ov, rarm, m.rightArm);
        draw(pose, vc, light, ov, larm, m.leftArm);
    }
    private static void draw(PoseStack pose, VertexConsumer vc, int light, int ov, ModelPart mine, ModelPart bone) {
        if (!bone.visible) return;
        pose.pushPose();
        bone.translateAndRotate(pose);
        mine.render(pose, vc, light, ov);
        pose.popPose();
    }
}
'''.replace("%PARTS%", "\n".join(parts_def)).replace("%GROUP%", grp_java)
look = '''package com.example.encroach.entity.npc;

/**
 * 갱단 '녹슨 바퀴' 겉모습 표 (서버 · 클라 공통) — tools/mobdocs/gangs/rusty_wheel_model.py 가 만듦, 손으로 고치지 말 것.
 * 스킨: textures/entity/gang/rusty_wheel/<역할>_<번호>.png · 덧붙는 상자 비트(client.npc.WheelGearLayer) — 사람(스킨)마다 3면도 그대로.
 */
public final class WheelLook {
    private WheelLook() {}
    public static final String[] ROLES = {%ROLES%};
    public static final int[] ROLE_SKINS = {%COUNTS%};
    public static final String[] SKINS = {%SKINS%};
    public static final int[] GEAR = {%GEAR%};
    public static int count(String role) { for (int i = 0; i < ROLES.length; i++) if (ROLES[i].equals(role)) return ROLE_SKINS[i]; return 1; }
    public static int gear(String role, int n) {
        String k = role + "_" + n;
        for (int i = 0; i < SKINS.length; i++) if (SKINS[i].equals(k)) return GEAR[i];
        return 0;
    }
}
'''.replace("%ROLES%", roles_java).replace("%COUNTS%", counts_java).replace("%SKINS%", skins_java).replace("%GEAR%", gear_java)
if MAIN: open(JAVA, "w").write(java); open(LOOK, "w").write(look)

# ---------------------------------------------------------------- 3) 모델 렌더 (구운 스킨 + 아틀라스 상자, 정수 크기) vs 콘셉트
OUTER = ((16, 32), (40, 32), (48, 48), (0, 32), (0, 48))
def model_view(k, view, S=12, pad=40):
    sk = baked[k]; g = person_bits[k]
    q = []
    def add(f, t, imf):
        (x0, y0, z0), (x1, y1, z1) = f, t
        if view == "front": q.append((z0, x0, y0, x1, y1, imf("front")))
        elif view == "back": q.append((-z1, -x1, y0, -x0, y1, imf("back")))
        else: q.append((x0, -z1, y0, -z0, y1, imf("right")))
    for f, t, (u, v), (w, h, d), inf in A.PARTS:
        if (u, v) in OUTER: continue
        add(tuple(a - inf for a in f), tuple(b + inf for b in t), lambda face, u=u, v=v, w=w, h=h, d=d: A.uvface(sk, u, v, w, h, d, face))
    for name, bone, f, t, fn, grp in BOXES:
        if not g & BIT[grp]: continue
        w, h, d = dims[name]; u, v = uv[name]
        c = [(f[i] + t[i]) / 2 for i in range(3)]
        add((c[0] - w / 2, c[1] - h / 2, c[2] - d / 2), (c[0] + w / 2, c[1] + h / 2, c[2] + d / 2), lambda face, u=u, v=v, w=w, h=h, d=d: A.uvface(atlas, u, v, w, h, d, face))
    W, H = 26 * S + 2 * pad, 34 * S + 2 * pad
    out = Image.new("RGBA", (W, H), (0, 0, 0, 0)); ox, oy = W // 2, pad + 10 * S
    for _, x0, y0, x1, y1, im in sorted(q, key=lambda e: -e[0]):
        w = max(1, round((x1 - x0) * S)); h = max(1, round((y1 - y0) * S))
        out.alpha_composite(im.resize((w, h), Image.NEAREST), (round(ox + x0 * S), round(oy + y0 * S)))
    return out
def compare_all():
    keys = [k for r, n, k in skin_list]
    cols = []
    for k in keys:
        p = D.PEOPLE[k]
        cols.append((A.render(concept[k], D.boxes(p), "front", 3, S=7, pad=16), model_view(k, "front", S=7, pad=16), model_view(k, "back", S=7, pad=16), p["title"].split(" — ")[0]))
    cw, ch = cols[0][0].width, cols[0][0].height
    W, H = len(cols) * (cw + 8) + 150, 3 * ch + 110
    im = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(im)
    d.text((16, 12), "녹슨 바퀴 — 콘셉트 3면도 그대로 옮긴 게임 모델 (스킨 구움 + 덧붙는 상자)", font=A.font(20), fill=(236, 232, 220))
    for r_, lab in enumerate(("콘셉트\n정면", "게임 모델\n정면", "게임 모델\n후면")):
        d.text((16, 60 + r_ * ch + ch // 2 - 20), lab, font=A.font(16), fill=(236, 232, 220) if r_ else (160, 164, 170))
    for i, (c0, m0, m1, t) in enumerate(cols):
        x = 140 + i * (cw + 8)
        for r_, im_ in enumerate((c0, m0, m1)): im.paste(im_, (x, 50 + r_ * ch), im_)
        d.text((x + cw // 2, 60 + 3 * ch), t, font=A.font(15), fill=(230, 230, 235), anchor="mm")
    im.save(os.path.join(OUT, "rusty_wheel_model_check.png"))
if MAIN:
    compare_all()
    names = [(f"{r}_{n}", baked[k]) for r, n, k in skin_list] + [("gear", atlas)]
    cols = 4; S = 4
    big = Image.new("RGB", (cols * (64 * S + 16) + 16, ((len(names) + cols - 1) // cols) * (64 * S + 40) + 16), (33, 35, 41)); d = ImageDraw.Draw(big)
    for i, (n, im_) in enumerate(names):
        x = 16 + (i % cols) * (64 * S + 16); y = 16 + (i // cols) * (64 * S + 40)
        d.rectangle([x, y, x + 64 * S, y + 64 * S], fill=(48, 50, 56)); big.paste(im_.resize((64 * S, 64 * S), Image.NEAREST), (x, y), im_.resize((64 * S, 64 * S), Image.NEAREST))
        d.text((x, y + 64 * S + 6), n + ".png", font=A.font(14), fill=(220, 220, 225))
    big.save(os.path.join(OUT, "rusty_wheel_textures.png"))
    print("ok", len(skin_list), "skins", len(BOXES), "boxes", len(groups), "groups", groups)
