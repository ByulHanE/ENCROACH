"""캐러밴 상인 모델 단계 (12/10) — v2 3면도를 그대로 옮김.
 1) trader_2.png : v2 스킨의 겉옷 · 소매 · 바지 층을 몸 층에 합쳐 구움 (사람 NPC 는 머리 모자 층만 그리므로). 모자 층(후드 · 고글 · 방독면)은 그대로.
 2) caravan_pack.png + CaravanPackLayer.java 의 상자 목록 : 필터 통(머리) · 고무 어깨받이(오른팔) · 배낭(가슴) · 깡통(흔들림 마디).
 3) 모델 렌더 3면도 + 콘셉트와 나란히 비교 이미지."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import merchant_design_v2 as D
from PIL import Image, ImageDraw
ROOT = os.path.abspath(os.path.join(HERE, "../../.."))
TEX_DIR = os.path.join(ROOT, "src/main/resources/assets/encroach/textures/entity/state")
JAVA = os.path.join(ROOT, "src/main/java/com/example/encroach/client/npc/CaravanPackLayer.java")

# ---------------------------------------------------------------- 1) 스킨 굽기
# 12/11: 텍스처 담당이 그린 스킨(skin_src/trader_2.png · trader_2_unmasked.png)이 있으면 그것을 씀 — 없으면 v2 도안
SRC = os.path.join(HERE, "skin_src")
skin = Image.open(os.path.join(SRC, "trader_2.png")).convert("RGBA") if os.path.exists(os.path.join(SRC, "trader_2.png")) else D.img.copy()
FLAT = [((16, 32), (16, 16), (24, 16)),   # 겉옷 → 몸통   (u,v 원점, 크기 w h d 로 영역 24×16)
        ((40, 32), (40, 16), (16, 16)),   # 오른 소매 → 오른팔
        ((48, 48), (32, 48), (16, 16)),   # 왼 소매 → 왼팔
        ((0, 32), (0, 16), (16, 16)),     # 오른 바지 → 오른다리
        ((0, 48), (16, 48), (16, 16))]    # 왼 바지 → 왼다리
for (su, sv), (du, dv), (w, h) in FLAT:
    over = skin.crop((su, sv, su + w, sv + h))
    base = skin.crop((du, dv, du + w, dv + h))
    base.alpha_composite(over)
    skin.paste(base, (du, dv))
    skin.paste(Image.new("RGBA", (w, h), (0, 0, 0, 0)), (su, sv))

# 방독면을 벗은 스킨 (12/11): 텍스처 담당 원본(trader_2_unmasked.png)을 같은 방법으로 구움 — 없으면 모자 층 방독면 자리를 지워 만듦
def _bake(sk):
    sk = sk.copy()
    for (su, sv), (du, dv), (w, h) in FLAT:
        over = sk.crop((su, sv, su + w, sv + h)); base = sk.crop((du, dv, du + w, dv + h))
        base.alpha_composite(over); sk.paste(base, (du, dv)); sk.paste(Image.new("RGBA", (w, h), (0, 0, 0, 0)), (su, sv))
    return sk
if os.path.exists(os.path.join(SRC, "trader_2_unmasked.png")):
    skin_nomask = _bake(Image.open(os.path.join(SRC, "trader_2_unmasked.png")).convert("RGBA"))
else:
    skin_nomask = skin.copy()
    _hx, _hy = 40, 8
    for j in (5, 6, 7):
        for i in range(1, 7): skin_nomask.putpixel((_hx + i, _hy + j), (0, 0, 0, 0))
    for _sx in (32, 48):
        for i in range(8): skin_nomask.putpixel((_sx + i, _hy + 5), skin.getpixel((_sx + i, _hy + 4)))

# 입체 반면 방독면 (12/11 v2) — 새 스킨 색(고무 회색 + 올리브 필터)
RUB, RUB_L, RUB_D = (60, 62, 66), (90, 93, 98), (42, 43, 46)
OLV, OLV_L, OLV_D = (110, 116, 88), (156, 160, 132), (86, 91, 69)
def _px(c, k=4): return D.jit(c, k)
def tex_mask_body(w, h, face):
    im = Image.new("RGBA", (w, h))
    for j in range(h):
        for i in range(w):
            c = RUB_L if (face in ("front", "top") and j == 0) else RUB_D if j == h - 1 else RUB
            im.putpixel((i, j), _px(c, 3))
    if face == "front" and w >= 6:
        for j in range(h): im.putpixel((0, j), _px(RUB_D, 2)); im.putpixel((w - 1, j), _px(RUB_D, 2))   # 테두리 고무
    return im
def tex_mask_snout(w, h, face):
    im = Image.new("RGBA", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), _px(RUB_L if j == 0 else RUB, 3))
    if face == "front":
        for i in range(w):
            for j in range(h): im.putpixel((i, j), _px(RUB_L if j % 2 == 0 else (34, 35, 38), 2))   # 날숨 밸브 (가로 틈)
    return im
def tex_filter(w, h, face):
    im = Image.new("RGBA", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), _px(OLV, 4))
    if face == "front":                                                       # 둥근 필터 앞면: 모서리 투명 + 테두리 + 구멍
        for i in range(w):
            for j in range(h):
                if (i in (0, w - 1)) and (j in (0, h - 1)): im.putpixel((i, j), _px(OLV_D, 2))
                elif i in (0, w - 1) or j in (0, h - 1): im.putpixel((i, j), _px(OLV_L, 3))
                else: im.putpixel((i, j), _px((48, 50, 40), 2))
    elif face == "back": 
        for i in range(w):
            for j in range(h): im.putpixel((i, j), _px(RUB_D, 2))              # 마스크에 끼우는 고무 목
    else:
        for i in range(w): im.putpixel((i, 0), _px(OLV_L, 3))                 # 앞 테 (줄무늬)
        if h > 2:
            for i in range(w): im.putpixel((i, h - 1), _px(OLV_D, 3))
    return im
def tex_port(w, h, face):                                                 # 필터를 끼우는 볼 쪽 고무 연결부 (H 몸통 · 12/11)
    im = Image.new("RGBA", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), _px(RUB_D if j else RUB, 2))
    return im
def tex_mask_shell(w, h, face):
    im = D.tex_plain(D.RESP, 3, D.RESP_L)(w, h, face).convert("RGBA")
    if face == "front" and w >= 4 and h >= 3:
        cx = w // 2
        im.putpixel((cx - 1, 1), D.VALVE); im.putpixel((cx, 1), D.VALVE)
        im.putpixel((cx - 1, 2), D.RESP_L); im.putpixel((cx, 2), D.RESP_L)
        im.putpixel((0, h - 1), D.TAPE)
    return im

# ---------------------------------------------------------------- 2) 상자 (부위 지역 좌표, 정수 크기)
# (이름, 부위, x, y, z, w, h, d, 부풀림, 칠하기)   부위 원점(바닐라): head (0,0,0) · arm 오른팔 (-5,2,0) · body (0,0,0) · dangle 몸통 안 (0,10.5,4.5)
B = [
    # 입체 반면 방독면 (쓸 때 · 12/11 v2): 코 · 입을 덮는 고무 몸통 + 앞 날숨 밸브 + 양 볼 필터(비스듬히 바깥 · 아래로 = mfr · mfl 마디)
    ("mask_body", "head", -3.0, -3.2, -5.2, 6, 3, 1, 0.1, tex_mask_body),
    ("mask_snout", "head", -1.0, -2.6, -5.9, 2, 2, 1, 0.0, tex_mask_snout),              # H 몸통: 좁은 밸브 + 볼 연결부 (사용자 선택 12/11)
    ("mask_port_r", "head", -3.8, -2.4, -5.6, 2, 2, 1, 0.0, tex_port),
    ("mask_port_l", "head", 2.2, -2.4, -5.6, 2, 2, 1, 0.0, tex_port),
    ("filter_r", "mfr", -1.5, -1.5, -1.6, 3, 3, 2, 0.0, tex_filter),
    ("filter_l", "mfl", -1.5, -1.5, -1.6, 3, 3, 2, 0.0, tex_filter),
    # 목에 내려 건 방독면 (방독면을 벗었을 때만 — 12/11)
    ("neck_body", "neck", -3.0, 0.4, -2.9, 6, 3, 1, 0.1, tex_mask_body),
    ("neck_snout", "neck", -1.0, 1.0, -3.6, 2, 2, 1, 0.0, tex_mask_snout),
    ("neck_port_r", "neck", -3.8, 1.2, -3.3, 2, 2, 1, 0.0, tex_port),
    ("neck_port_l", "neck", 2.2, 1.2, -3.3, 2, 2, 1, 0.0, tex_port),
    ("neck_filter_r", "nfr", -1.5, -1.5, -1.6, 3, 3, 2, 0.0, tex_filter),
    ("neck_filter_l", "nfl", -1.5, -1.5, -1.6, 3, 3, 2, 0.0, tex_filter),
    ("pauldron", "arm", -3.5, -2.6, -2.5, 5, 3, 5, 0.15, D.tex_rubber),
    ("pack", "body", -4.5, 0.5, 2.0, 9, 10, 4, 0.0, D.tex_pack),
    ("sign", "body", -4.0, 1.2, 6.0, 8, 6, 1, 0.0, D.tex_sign),
    ("tarp", "body", -6.0, -2.5, 2.5, 12, 3, 3, 0.0, D.tex_tarp),
    ("rebar_r", "body", -4.5, -6.0, 7.0, 1, 17, 1, 0.0, D.tex_plain(D.REBAR, 6, rusty=0.3)),
    ("rebar_l", "body", 3.5, -6.0, 7.0, 1, 17, 1, 0.0, D.tex_plain(D.REBAR, 6, rusty=0.3)),
    ("rebar_top", "body", -3.5, -6.0, 7.0, 7, 1, 1, 0.0, D.tex_plain(D.REBAR, 6, rusty=0.3)),
    ("jerry", "body", 4.5, 4.0, 2.5, 3, 6, 3, 0.0, D.tex_jerry),
    ("jerry_cap", "body", 5.5, 3.0, 3.5, 1, 1, 1, 0.0, D.tex_plain(D.C("2a2a2a"), 2)),
    ("wire", "body", -7.5, 1.5, 3.0, 3, 4, 3, 0.0, D.tex_wire),
    ("crowbar", "body", -5.5, -3.0, 6.0, 1, 13, 1, -0.1, D.tex_plain(D.STEEL, 4)),
    ("crowbar_tip", "body", -6.5, -3.0, 6.0, 1, 1, 1, -0.1, D.tex_plain(D.C("7a2a22"), 4)),
    ("gun_barrel", "body", 5.25, -8.0, 6.5, 1, 9, 1, -0.05, D.tex_plain(D.C("2c2e30"), 3)),
    ("gun_tape", "body", 5.25, -3.0, 6.5, 1, 1, 1, 0.12, D.tex_plain(D.TAPE, 3)),
    ("gun_stock", "body", 5.25, 1.0, 6.5, 1, 8, 1, 0.22, D.tex_plain(D.WOOD, 6)),
    ("can1", "dangle", -2.75, 0.0, -0.5, 1, 2, 1, 0.25, D.tex_plain(D.C("8a8a84"), 6, rusty=0.25)),
    ("can2", "dangle", -0.25, 0.0, -0.5, 1, 1, 1, 0.25, D.tex_plain(D.C("8a8a84"), 6, rusty=0.25)),
    ("can3", "dangle", 2.25, 0.0, -0.5, 1, 2, 1, 0.25, D.tex_plain(D.C("8a8a84"), 6, rusty=0.25)),
]
ORIGIN = {"head": (0, 0, 0), "arm": (-5, 2, 0), "body": (0, 0, 0), "dangle": (0, 10.5, 4.5), "neck": (0, 0, 0)}
# 회전 마디 (12/11): 이름 → (부모, 축 위치(부모 지역), 회전 도 x · y · z). 마크 PartPose.offsetAndRotation 과 같음 (회전 순서 Z·Y·X)
KIDS = {"mfr": ("head", (-3.6, -1.3, -4.5), (15, 42, 0)), "mfl": ("head", (3.6, -1.3, -4.5), (15, -42, 0)),
        "nfr": ("neck", (-3.2, 1.9, -2.6), (40, 35, 0)), "nfl": ("neck", (3.2, 1.9, -2.6), (40, -35, 0))}

# 아틀라스 (선반 쌓기)
atlas = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
uv = {}
x = y = shelf = 0
for name, part, bx, by, bz, w, h, d, g, fn in sorted(B, key=lambda b: -(b[6] + b[7])):
    nw, nh = 2 * (d + w), d + h
    if x + nw > 64: x, y, shelf = 0, y + shelf, 0
    assert y + nh <= 64, "아틀라스 넘침"
    uv[name] = (x, y)
    fr = D.face_rects(x, y, w, h, d)
    for face, (fx, fy, fw, fh) in fr.items():
        t = fn(fw, fh, face).convert("RGBA")
        atlas.paste(t, (fx, fy))
    x += nw; shelf = max(shelf, nh)

# ---------------------------------------------------------------- Java
def f(v): return ("%.2f" % v).rstrip("0").rstrip(".") + "F"
def fr(v): return ("%.4f" % v).rstrip("0").rstrip(".") + "F"
lines = {k: [] for k in list(ORIGIN) + list(KIDS)}
for name, part, bx, by, bz, w, h, d, g, fn in B:
    u, v = uv[name]
    gs = ", new CubeDeformation(%s)" % f(g) if g else ""
    lines[part].append('.texOffs(%d, %d).addBox(%s, %s, %s, %d, %d, %d%s) /* %s */' % (u, v, f(bx), f(by), f(bz), w, h, d, gs, name))
def chain(part):
    return "CubeListBuilder.create()\n                " + "\n                ".join(lines[part])
java = '''package com.example.encroach.client.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.npc.PmcEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 캐러밴 상인(상인 변형 2) 추가 모델 — 방독면 필터 통(머리, 벗으면 목에 내려 검) · 타이어 고무 어깨받이(오른팔) · 철근 틀 배낭(가슴) · 덜그럭 깡통(흔들림 마디).
 * 상자 목록 · UV 는 tools/mobdocs/caravan_merchant/pack_model.py 가 만듦(3면도 v2 를 그대로 옮김) — 손으로 고치지 말고 스크립트를 고칠 것.
 * 각 부분은 사람 NPC 관절(HumanRig 뼈대가 맞춘 head · rightArm · body 부위 자세)을 따름.
 */
public class CaravanPackLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("caravan_pack"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/state/caravan_pack.png");
    /** 상인 변형 번호 (textures/entity/state/trader_2.png) */
    public static final int VARIANT = 2;

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition hd = r.addOrReplaceChild("head", %HEAD%, PartPose.ZERO);
%HEADKIDS%
        r.addOrReplaceChild("arm", %ARM%, PartPose.ZERO);
        PartDefinition b = r.addOrReplaceChild("body", %BODY%, PartPose.ZERO);
        b.addOrReplaceChild("dangle", %DANGLE%, PartPose.offset(0, 10.5F, 4.5F));
        PartDefinition nk = r.addOrReplaceChild("neck", %NECK%, PartPose.ZERO);
%NECKKIDS%
        return LayerDefinition.create(mesh, 64, 64);
    }

    private final ModelPart head, arm, body, dangle, neck;
    public CaravanPackLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p, EntityModelSet set) {
        super(p);
        ModelPart root = set.bakeLayer(LAYER);
        head = root.getChild("head"); arm = root.getChild("arm"); body = root.getChild("body"); dangle = body.getChild("dangle"); neck = root.getChild("neck");
    }

    public static boolean wears(PmcEntity e) {
        return e.role == PmcEntity.Role.TRADER && Math.floorMod(e.variant(), e.role.variants) == VARIANT;
    }
    /** 방독면을 벗은 스킨 (12/11) — PmcRenderer.getTextureLocation 이 씀 */
    public static final ResourceLocation SKIN_NOMASK = EncroachMod.id("textures/entity/state/trader_2_unmasked.png");

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (!wears(e) || e.isInvisible()) return;
        PmcRenderer.PmcModel m = this.getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        int ov = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        // 깡통: 걸음에 맞춰 앞뒤로 덜그럭 (±10°) + 서 있을 때 살짝 흔들림
        dangle.xRot = Mth.cos(ls * 0.6662F * 2.0F) * 0.17F * Math.min(1.0F, la) + Mth.sin(age * 0.08F) * 0.03F;
        dangle.zRot = Mth.sin(ls * 0.6662F) * 0.12F * Math.min(1.0F, la);
        boolean mask = e.masked();                                     // 방독면: 쓰면 머리에 필터 통, 벗으면 목에 내려 검 (12/11)
        if (mask && m.head.visible) { pose.pushPose(); m.head.translateAndRotate(pose); head.render(pose, vc, light, ov); pose.popPose(); }
        if (!mask && m.body.visible) { pose.pushPose(); m.body.translateAndRotate(pose); neck.render(pose, vc, light, ov); pose.popPose(); }
        if (m.rightArm.visible) { pose.pushPose(); m.rightArm.translateAndRotate(pose); arm.render(pose, vc, light, ov); pose.popPose(); }
        float[] st = CaravanAnim.onBody(e, pt);                         // null = 배낭을 땅에 내려놓음 (PmcRenderer.render 가 땅에 그림)
        if (m.body.visible && st != null) {
            float[] ch = m.cached;
            float lean = ch == null ? 0F : (ch[3] + ch[27]) * st[2];        // 앞으로 돌린 동안 허리+가슴 숙임을 되돌려 똑바로
            pose.pushPose(); m.body.translateAndRotate(pose); CaravanAnim.apply(pose, st[0], st[1], lean); body.render(pose, vc, light, ov); pose.popPose();
        }
    }

    /** 땅에 내려놓은 배낭 — 엔티티 렌더 원점(보간 위치) 기준. 놓은 자리 · 방향은 엔티티가 기억(PACK_POS · PACK_YAW) */
    public void renderGround(PmcEntity e, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        if (!wears(e) || e.isInvisible() || CaravanAnim.onBody(e, pt) != null) return;
        org.joml.Vector3f p = e.packPos();
        double ex = Mth.lerp(pt, e.xo, e.getX()), ey = Mth.lerp(pt, e.yo, e.getY()), ez = Mth.lerp(pt, e.zo, e.getZ());
        float yaw = e.packYaw();
        if (!e.packedDown()) { p = new org.joml.Vector3f((float) ex, (float) ey, (float) ez); yaw = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot); }   // 동기화 전 한두 틱
        pose.pushPose();
        pose.translate(p.x - ex, p.y - ey, p.z - ez);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F - yaw));
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        CaravanAnim.ground(pose);
        body.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(TEX)), light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
'''
java = java.replace("%HEAD%", chain("head")).replace("%ARM%", chain("arm")).replace("%BODY%", chain("body")).replace("%DANGLE%", chain("dangle")).replace("%NECK%", chain("neck"))
import math as _m
def kids(parent, var):
    out = []
    for k, (par, (px, py, pz), (rx, ry, rz)) in KIDS.items():
        if par != parent: continue
        out.append('        %s.addOrReplaceChild("%s", %s, PartPose.offsetAndRotation(%s, %s, %s, %s, %s, %s));' % (var, k, chain(k), f(px), f(py), f(pz), fr(_m.radians(rx)), fr(_m.radians(ry)), fr(_m.radians(rz))))
    return "\n".join(out)
java = java.replace("%HEADKIDS%", kids("head", "hd")).replace("%NECKKIDS%", kids("neck", "nk"))

# ---------------------------------------------------------------- 3) 모델 렌더 (구운 스킨 + 상자)
def model_quads(view, mask=True):
    q = []
    def add(f0, t0, imf):
        (x0, y0, z0), (x1, y1, z1) = f0, t0
        if view == "front": q.append((z0, x0, y0, x1, y1, imf("front")))
        elif view == "back": q.append((-z1, -x1, y0, -x0, y1, imf("back")))
        else: q.append((x0, -z1, y0, -z0, y1, imf("right")))
    for f0, t0, (u, v), (w, h, d), inf in D.PARTS:
        if (u, v) in ((16, 32), (40, 32), (48, 48), (0, 32), (0, 48)): continue    # 구운 겉옷 층은 몸 층에 들어감
        f2 = tuple(a - inf for a in f0); t2 = tuple(b + inf for b in t0)
        add(f2, t2, lambda face, u=u, v=v, w=w, h=h, d=d: D.uvface(u, v, w, h, d, face, skin if mask else skin_nomask))
    for name, part, bx, by, bz, w, h, d, g, fn in B:
        if part in KIDS: continue                                               # 회전 마디는 preview_3view.py (원근 렌더)가 그림
        if (part == "neck" and mask) or (part == "head" and not mask): continue
        o = ORIGIN[part]; u, v = uv[name]
        f0 = (o[0] + bx - g, o[1] + by - g, o[2] + bz - g); t0 = (o[0] + bx + w + g, o[1] + by + h + g, o[2] + bz + d + g)
        add(f0, t0, lambda face, u=u, v=v, w=w, h=h, d=d: D.uvface(u, v, w, h, d, face, atlas))
    return sorted(q, key=lambda e: -e[0])
def render(view, S=12, pad=40, mask=True):
    W, H = 26 * S + 2 * pad, 34 * S + 2 * pad
    out = Image.new("RGBA", (W, H), (0, 0, 0, 0)); ox, oy = W // 2, pad + 10 * S
    for _, x0, y0, x1, y1, im in model_quads(view, mask):
        w = max(1, round((x1 - x0) * S)); h = max(1, round((y1 - y0) * S))
        out.alpha_composite(im.resize((w, h), Image.NEAREST), (round(ox + x0 * S), round(oy + y0 * S)))
    return out
def sheet(views, title_left):
    W = sum(v.width for v in views) + 160; H = views[0].height + 90
    s = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(s); x = 120
    for v, name in zip(views, ("정면", "측면(오른쪽)", "후면")):
        d.text((x + v.width // 2, 30), name, font=D.font(22), fill=(230, 230, 235), anchor="mm")
        s.paste(v, (x, 60), v); x += v.width + 20
    d.text((12, 60 + views[0].height // 2), title_left, font=D.font(15), fill=(200, 200, 205))
    return s

if __name__ == "__main__":
    skin.save(os.path.join(TEX_DIR, "trader_2.png"))
    skin_nomask.save(os.path.join(TEX_DIR, "trader_2_unmasked.png"))
    sheet([render(v, mask=False) for v in ("front", "right", "back")], "방독면\n벗음").save(os.path.join(HERE, "caravan_merchant_nomask_3view.png"))
    atlas.save(os.path.join(TEX_DIR, "caravan_pack.png"))
    open(JAVA, "w").write(java)
    model = sheet([render(v) for v in ("front", "right", "back")], "모델\n렌더")
    model.save(os.path.join(HERE, "caravan_merchant_model_3view.png"))
    concept = Image.open(os.path.join(HERE, "caravan_merchant_concept_3view_v2.png"))
    cmp_ = Image.new("RGB", (concept.width, concept.height + model.height), (33, 35, 41))
    cmp_.paste(concept, (0, 0)); cmp_.paste(model, (0, concept.height))
    ImageDraw.Draw(cmp_).text((12, 20), "위: 콘셉트 v2 / 아래: 모델", font=D.font(16), fill=(240, 200, 120))
    cmp_.save(os.path.join(HERE, "caravan_merchant_compare.png"))
    big = Image.new("RGBA", (64 * 8, 64 * 8 * 2 + 20), (33, 35, 41, 255))
    big.paste(skin.resize((512, 512), Image.NEAREST), (0, 0)); big.paste(atlas.resize((512, 512), Image.NEAREST), (0, 532))
    big.save(os.path.join(HERE, "caravan_merchant_textures_x8.png"))
    print("ok", uv)
