"""까마귀 단말기 (12/11 모델 단계) — 까마귀 우편 정보상 5명(사용자 스킨 crow_skins/crow_1..5.png)이 지니는 고유 장비.
손바닥만 한 튼튼한 휴대 단말기: 검은 고무 케이스 · 위아래 범퍼 · 짧은 안테나(초록 불빛) · 초록 글줄 화면 · 버튼 · 옆 버튼 ·
줄 고리 · 흰 까마귀 스티커(앞 작게 · 뒤 크게). 가상 디자인 (상표 · 글자 없음). NPC 장비 — 아이템 아님 · 드롭 없음.

4배 해상도: 상자는 '4배 단위'로 만들고 그릴 때 0.25배 → 몸에선 3.25 × 5.5 × 1.25 px, 텍스처는 1px 에 4텍셀.
만드는 것:
  src/main/resources/assets/encroach/textures/entity/gang/crow_post/terminal.png   (64×64 박스 UV 아틀라스)
  src/main/java/com/example/encroach/client/npc/CrowTerminalLayer.java              (모델 + 사람별 다는 자리)
  tools/mobdocs/gangs/crow_terminal/crow_terminal.bbmodel                            (블록벤치에서 열어 보기)
  미리보기: crow_terminal_3view.png · crow_terminal_atlas.png · crow_post_terminal_lineup.png · crow_N_terminal_3view.png
python3 tools/mobdocs/gangs/crow_terminal.py [미리보기 폴더]"""
import os, sys, json, base64, io
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as D
C, sh = D.C, D.sh
ROOT = os.path.abspath(os.path.join(HERE, "..", "..", ".."))
TEX_OUT = os.path.join(ROOT, "src/main/resources/assets/encroach/textures/entity/gang/crow_post/terminal.png")
JAVA_OUT = os.path.join(ROOT, "src/main/java/com/example/encroach/client/npc/CrowTerminalLayer.java")
BB_DIR = os.path.join(HERE, "crow_terminal")

CASE, CASE_D, CASE_L = C("25272b"), C("17181b"), C("3a3d43")
RUB, RUB_L = C("1b1c1f"), C("2c2e33")
BEZEL = C("0c100e")
SCR, SCR_L, SCR_H = C("1f3a2b"), C("6fcf95"), C("a8f0c4")       # 화면 · 글줄 · 밝은 줄
BTN, BTN_L, BTN_D = C("4a4e56"), C("62666e"), C("34373c")
CROW = C("e6e4de")
LED = C("7cf0a0")
CORD = C("1e2024")
METAL = C("8a8e96")

# 상자 (4배 단위, 고리 위 가운데가 원점, y 아래 +, 앞 −z): 이름, 위치(x,y,z), 크기(w,h,d), 텍스처 자리(u,v)
CUBES = [
    ("body",      (-6, 2, -2),        (12, 18, 4), (0, 0)),
    ("bump_top",  (-6.5, 0.5, -2.5),  (13, 3, 5),  (0, 22)),       # 몸 맨 윗줄만 덮음
    ("bump_bot",  (-6.5, 19, -2.5),   (13, 3, 5),  (0, 30)),       # 몸 맨 아랫줄만 덮음
    ("antenna",   (3, -4.5, -1),      (2, 5, 2),   (36, 22)),
    ("ant_tip",   (2.5, -5.5, -1.5),  (3, 1, 3),   (44, 22)),
    ("ring",      (-5, -1, -0.5),     (3, 2, 1),   (36, 30)),
    ("side_btn",  (6, 6, -1),         (1, 3, 2),   (44, 30)),
]
NOTE = ("note", (-4, 0, -10), (8, 1, 10), (0, 40))   # 접은 쪽지 (4배 단위) — 왼손에 쥐고 내밈
NOTE_AT = (1.0, 5.2, -1.0)                              # 왼 아래팔(팔꿈치) 기준 손바닥 앞
CORD_UV = (56, 22)       # 줄 조각 1×2×1
STRAP_UV = (52, 30)      # 손목 끈 조각 1×2×1 (색 다름)

# ── 텍스처 (박스 UV 아틀라스, 64×64)
def paint():
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); px = im.load()
    def put(x, y, c): px[x, y] = c + (255,)
    def fill(rect, c):
        x, y, w, h = rect
        for j in range(h):
            for i in range(w): put(x + i, y + j, c)
    for name, pos, (w, h, d), (u, v) in CUBES:
        F = D.face_rects(u, v, int(w), int(h), int(d))
        if name == "body":
            for k, r in F.items(): fill(r, CASE)
            x, y, ww, hh = F["front"]
            for i in range(ww): put(x + i, y, CASE_L)
            for j in range(1, 9):                                                    # 화면 테
                for i in range(1, 11): put(x + i, y + j, BEZEL)
            for j in range(2, 8):                                                    # 화면
                for i in range(2, 10): put(x + i, y + j, SCR)
            for i in range(2, 10): put(x + i, y + 2, sh(SCR, 1.35))                  # 위 상태줄
            put(x + 2, y + 2, CROW); put(x + 3, y + 2, CROW)                         # 작은 까마귀 아이콘
            put(x + 9, y + 2, SCR_H); put(x + 8, y + 2, SCR_L)                       # 신호 표시
            for (j, ln) in ((4, 6), (5, 4), (7, 5)):                                 # 글줄 (길이 다르게)
                for i in range(2, 2 + ln): put(x + i, y + j, SCR_L)
            put(x + 2 + 6, y + 4, SCR_H)                                             # 깜박이는 커서 자리
            for i in range(3, 9): put(x + i, y + 10, BTN_D)                          # 큰 버튼 (가로)
            for i in range(3, 9): put(x + i, y + 11, BTN)
            for (bx, by) in ((2, 13), (5, 13), (2, 15), (5, 15)):                     # 버튼 2×2
                put(x + bx, y + by, BTN_L); put(x + bx + 1, y + by, BTN)
            for (i, j) in ((7, 13), (8, 13), (8, 14), (9, 14), (10, 14), (9, 15)):   # 오른쪽 아래 작은 까마귀 스티커 (옆모습)
                put(x + i, y + j, CROW)
            for i in range(ww): put(x + i, y + hh - 1, CASE_D)
            x, y, ww, hh = F["back"]                                                 # 뒤: 큰 까마귀 스티커 · 나사
            art = ["............", "...WW.......", "..WWWW......", ".WW.WW......", "...WWWW.....", "...WWWWWW...",
                   "....WWWWWWW.", ".....WWWW.WW", "......W.W...", "......W.W...", "............", "..WWW.WWW.WW"]
            for j, row in enumerate(art):
                for i, ch in enumerate(row):
                    if ch == "W": put(x + i, y + 2 + j, CROW)
            for (i, j) in ((1, 1), (10, 1), (1, 16), (10, 16)): put(x + i, y + j, METAL)
            for k in ("right", "left"):                                              # 옆 미끄럼 방지 홈
                x, y, ww, hh = F[k]
                for j in range(2, hh - 2, 2):
                    for i in range(ww): put(x + i, y + j, CASE_D)
            x, y, ww, hh = F["bottom"]                                               # 아래 스피커 구멍
            for i in range(2, ww - 2, 2): put(x + i, y + 1, (8, 8, 9)); put(x + i, y + 2, (8, 8, 9))
            x, y, ww, hh = F["top"]
            put(x + 8, y + 1, LED)                                                   # 위 초록 불빛
        elif name.startswith("bump"):
            for k, r in F.items(): fill(r, RUB)
            for k in ("front", "back", "right", "left"):
                x, y, ww, hh = F[k]
                for i in range(ww): put(x + i, y, RUB_L) if name == "bump_top" else put(x + i, y + hh - 1, (14, 14, 16))
        elif name == "antenna":
            for k, r in F.items(): fill(r, CASE_D)
            for k in ("front", "back", "right", "left"):
                x, y, ww, hh = F[k]
                for j in range(1, hh, 2):
                    for i in range(ww): put(x + i, y + j, CASE)
        elif name == "ant_tip":
            for k, r in F.items(): fill(r, CASE_L)
            x, y, ww, hh = F["top"]; put(x + 1, y + 1, LED)
        elif name == "ring":
            for k, r in F.items(): fill(r, METAL)
            x, y, ww, hh = F["front"]; put(x + 1, y + 1, (40, 42, 46))
        elif name == "side_btn":
            for k, r in F.items(): fill(r, BTN)
    F = D.face_rects(0, 40, 8, 1, 10)                                              # 쪽지: 바랜 미색 + 접힌 선 + 글줄
    for k, (x, y, w, h) in F.items(): fill((x, y, w, h), C("d6d0bf"))
    x, y, w, h = F["top"]
    for j in range(h):
        put(x + w // 2, y + j, C("b4ad9a"))                                         # 접힌 선
        if j % 2 == 1 and 1 < j < h - 1:
            for i in (1, 2, 5, 6): put(x + i, y + j, C("6a6a72"))                   # 글줄
    x, y, w, h = F["bottom"]
    for j in range(h): put(x + w // 2, y + j, C("b4ad9a"))
    for (u, v), c in ((CORD_UV, CORD), (STRAP_UV, C("2a2c30"))):
        for k, r in D.face_rects(u, v, 1, 2, 1).items(): fill(r, c)
    return im

# ── 사람별로 다는 자리 (사용자 스킨 1~5): 뼈, 뼈 기준 위치(px), 줄
#    뼈 회전 중심: body (0,0,0) · 오른팔 (−5,2,0) · 왼팔 (5,2,0)
PLACES = {
    1: dict(bone="body", at=(0.4, 3.4, -2.9), extra="lanyard", text="목걸이 줄 — 가슴"),
    2: dict(bone="body", at=(2.0, 2.4, -2.9), extra="clip", text="재킷 왼가슴 주머니에 클립"),
    3: dict(bone="body", at=(-0.6, 4.0, -2.9), extra="clip", text="크로스백 끈에 클립"),
    4: dict(bone="rarmlo", at=(-1.0, 3.8, -2.9), extra=None, text="오른손에 들고 다님"),
    5: dict(bone="larmlo", at=(1.0, 6.8, -0.2), extra="wrist", text="왼손목 끈에 매달림"),
}
#    아래팔(rarmlo · larmlo) = 팔꿈치 기준 (어깨에서 4px 아래) — 팔을 굽혀도 손을 따라감
PIVOT = {"body": (0, 0, 0), "rarmlo": (-5, 6, 0), "larmlo": (5, 6, 0)}
HOLD_AT = (-1.0, 7.0, -2.9)          # 거래 중 손에 들 때 (오른 아래팔 기준, 화면이 아래팔 앞(-z) = 팔을 들면 위) — Z 180° 돌려 안테나(위)가 손끝 쪽 = 읽는 방향 (12/11 거꾸로 고침)

def extras(kind):
    """줄 · 클립 조각 (4배 단위, 단말기 원점 기준)"""
    out = []
    if kind == "lanyard":                                                         # 고리에서 목 양쪽으로 올라가는 V 줄 (계단 조각)
        for side, dx in (("l", -1), ("r", 1)):
            x, y = -3.5, -1.0
            n = 0
            while y > -11.5:
                out.append((f"cord_{side}{n}", (x - 0.5, y - 2, -0.5), (1, 2, 1), CORD_UV)); n += 1
                y -= 2; x += dx * (1.4 if side == "l" else 2.4)
    elif kind == "clip":                                                          # 뒤에 달린 금속 클립
        out.append(("clip", (-1, 1, 2), (2, 6, 1), (36, 30)))
    elif kind == "wrist":                                                         # 손목 끈 (고리 → 손목)
        for n in range(4): out.append((f"strap{n}", (-4, -1 - 2 * (n + 1), -0.5), (1, 2, 1), STRAP_UV))
    return out

# ── 미리보기용: 단말기 상자 → 몸 좌표 상자 (0.25배)
def tex_fn(atlas, uv, size):
    w, h, d = (int(round(a)) for a in size)
    def f(_w, _h, face, R):
        x, y, ww, hh = D.face_rects(uv[0], uv[1], max(1, w), max(1, h), max(1, d))[face]
        return atlas.crop((x, y, x + ww, y + hh)).convert("RGB").resize((ww * 8, hh * 8), Image.NEAREST)
    return f

def world_boxes(atlas, n, scale=0.25):
    P = PLACES[n]; bx, by, bz = PIVOT[P["bone"]]; ax, ay, az = P["at"]
    out = []
    for name, (x, y, z), (w, h, d), uv in CUBES + extras(P["extra"]):
        f = (bx + ax + x * scale, by + ay + y * scale, bz + az + z * scale)
        t = (f[0] + w * scale, f[1] + h * scale, f[2] + d * scale)
        out.append((name, f, t, tex_fn(atlas, uv, (w, h, d))))
    return out

def solo_boxes(atlas, scale=1.0):
    return [(n, (x * scale, y * scale, z * scale), ((x + w) * scale, (y + h) * scale, (z + d) * scale), tex_fn(atlas, uv, (w, h, d)))
            for n, (x, y, z), (w, h, d), uv in CUBES]

# ── 자바 (모델 + 사람별 자리)
def java():
    lines = []
    def cube(parent, name, pos, size, uv):
        x, y, z = pos; w, h, d = size
        lines.append(f'        {parent}.addOrReplaceChild("{name}", CubeListBuilder.create().texOffs({uv[0]}, {uv[1]}).addBox({x}F, {y}F, {z}F, {w}F, {h}F, {d}F), PartPose.ZERO);')
    for n, p, s, uv in CUBES: cube("t", n, p, s, uv)
    for kind in ("lanyard", "clip", "wrist"):
        lines.append(f'        PartDefinition x_{kind} = r.addOrReplaceChild("x_{kind}", CubeListBuilder.create(), PartPose.ZERO);')
        for n, p, s, uv in extras(kind): cube(f"x_{kind}", n, p, s, uv)
    place = []
    for n in sorted(PLACES):
        P = PLACES[n]; ax, ay, az = P["at"]
        place.append(f'            {{{ {"body": 0, "rarmlo": 1, "larmlo": 2}[P["bone"]] }, {ax}F, {ay}F, {az}F, {["lanyard", "clip", "wrist", None].index(P["extra"]) if P["extra"] else -1}}},   // {n}: {P["text"]}')
    import gang_anim as GA
    held = " || ".join(f"in(e, PmcAction.{k}, {a}, {b})" for k, (a, b) in GA.CROW_HELD.items()) or "false"
    note = " || ".join(f"in(e, PmcAction.{k}, {a}, {b})" for k, (a, b) in GA.CROW_NOTE.items()) or "false"
    return f'''package com.example.encroach.client.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.npc.PmcAction;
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
 * 까마귀 우편 '까마귀 단말기' (12/11 모델 단계) — 정보상 5명(사용자 스킨 1~5)이 지니는 고유 장비. NPC 장비 · 아이템 아님 · 드롭 없음.
 * 상자 · UV · 다는 자리는 tools/mobdocs/gangs/crow_terminal.py 가 만듦 — 손으로 고치지 말고 스크립트를 고칠 것.
 * 4배 해상도: 상자는 4배 단위, 그릴 때 0.25배 (몸에선 3.25 × 5.5 × 1.25 px).
 * STYLE = 스킨 번호(1~5), HELD = 단말기를 손에 든 구간(그땐 다는 자리 대신 오른손), NOTE = 왼손 쪽지 구간.
 */
public class CrowTerminalLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {{
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("crow_terminal"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/gang/crow_post/terminal.png");
    /** 사람(스킨) 번호 1~5 = 변형 + 1, 까마귀가 아니면 0 */
    public static java.util.function.ToIntFunction<PmcEntity> STYLE = e -> e.crow() ? Math.floorMod(e.variant(), 5) + 1 : 0;
    /** 단말기를 손에 든 구간 (tools/mobdocs/gangs/gang_anim.py CROW_HELD) */
    public static java.util.function.Predicate<PmcEntity> HELD = e -> e.crow() && ({held});
    /** 왼손에 쪽지를 쥔 구간 (gang_anim.py CROW_NOTE) */
    public static java.util.function.Predicate<PmcEntity> NOTE = e -> e.crow() && ({note});
    private static boolean in(PmcEntity e, PmcAction a, int from, int to) {{
        if (e.action() != a) return false;
        float t = e.actionTime(0.0F);
        int i = a.ordinal();
        if (PmcAnimTable.LOOP[i] && PmcAnimTable.LEN[i] > 0) t = t % PmcAnimTable.LEN[i];
        return t >= from && t <= to;
    }}
    /** 사람별 다는 자리: 뼈(0 몸 · 1 오른 아래팔 · 2 왼 아래팔 — 팔꿈치 기준), 뼈 기준 위치 px, 줄(0 목걸이 · 1 클립 · 2 손목 · −1 없음) */
    private static final float[][] PLACE = {{
{chr(10).join(place)}
    }};
    /** 손에 들 때 (오른 아래팔 기준, 화면이 아래팔 앞 = 팔을 들면 얼굴 쪽) */
    private static final float[] HOLD = {{{HOLD_AT[0]}F, {HOLD_AT[1]}F, {HOLD_AT[2]}F}};

    public static LayerDefinition createLayer() {{
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition t = r.addOrReplaceChild("terminal", CubeListBuilder.create(), PartPose.ZERO);
        r.addOrReplaceChild("note", CubeListBuilder.create().texOffs({NOTE[3][0]}, {NOTE[3][1]}).addBox({NOTE[1][0]}F, {NOTE[1][1]}F, {NOTE[1][2]}F, {NOTE[2][0]}F, {NOTE[2][1]}F, {NOTE[2][2]}F), PartPose.ZERO);
{chr(10).join(lines)}
        return LayerDefinition.create(mesh, 64, 64);
    }}

    private final ModelPart terminal, note;
    private final ModelPart[] extra = new ModelPart[3];
    public CrowTerminalLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p, EntityModelSet set) {{
        super(p);
        ModelPart root = set.bakeLayer(LAYER);
        terminal = root.getChild("terminal"); note = root.getChild("note");
        extra[0] = root.getChild("x_lanyard"); extra[1] = root.getChild("x_clip"); extra[2] = root.getChild("x_wrist");
    }}

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {{
        if (e.isInvisible()) return;
        int s = STYLE.applyAsInt(e);
        if (s < 1 || s > PLACE.length) return;
        PmcRenderer.PmcModel m = this.getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        int ov = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        boolean held = HELD.test(e);
        float[] p = held ? HOLD : PLACE[s - 1];
        int bone = held ? 1 : (int) p[0];
        int ex = held ? -1 : (int) p[4];
        float ox = held ? p[0] : p[1], oy = held ? p[1] : p[2], oz = held ? p[2] : p[3];
        ModelPart b = bone == 0 ? m.body : bone == 1 ? m.rightArm : m.leftArm;
        if (!b.visible) return;
        pose.pushPose();
        b.translateAndRotate(pose);
        if (bone == 1) m.rArmLo.translateAndRotate(pose); else if (bone == 2) m.lArmLo.translateAndRotate(pose);
        pose.translate(ox / 16.0F, oy / 16.0F, oz / 16.0F);
        if (held) pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F));   // 손에 들 땐 위(안테나)가 손끝 쪽 — 들고 내려다볼 때 바로 읽힘
        pose.scale(0.25F, 0.25F, 0.25F);
        terminal.render(pose, vc, light, ov);
        if (ex >= 0) extra[ex].render(pose, vc, light, ov);
        pose.popPose();
        if (NOTE.test(e) && m.leftArm.visible) {{                                   // 왼손 쪽지
            pose.pushPose();
            m.leftArm.translateAndRotate(pose); m.lArmLo.translateAndRotate(pose);
            pose.translate({NOTE_AT[0]}F / 16.0F, {NOTE_AT[1]}F / 16.0F, {NOTE_AT[2]}F / 16.0F);
            pose.scale(0.25F, 0.25F, 0.25F);
            note.render(pose, vc, light, ov);
            pose.popPose();
        }}
    }}
}}
'''

# ── 블록벤치 파일 (4배 단위 그대로, 보기용)
def bbmodel(atlas):
    buf = io.BytesIO(); atlas.save(buf, "PNG")
    els, outl = [], []
    import uuid
    groups = [("terminal", CUBES)] + [(f"x_{k}", extras(k)) for k in ("lanyard", "clip", "wrist")]
    for gname, cubes in groups:
        kids = []
        for n, (x, y, z), (w, h, d), uv in cubes:
            u = str(uuid.uuid5(uuid.NAMESPACE_DNS, gname + n))
            # 블록벤치: 위 +y · 앞 −z → y 뒤집음 (원점 위로 24 올려 보기 좋게)
            els.append({"name": n, "box_uv": True, "rescale": False, "locked": False, "render_order": "default", "allow_mirror_modeling": True,
                        "from": [x, 24 - (y + h), z], "to": [x + w, 24 - y, z + d], "autouv": 0, "color": 0, "origin": [0, 24, 0],
                        "uv_offset": [uv[0], uv[1]], "faces": {k: {"uv": [0, 0, 0, 0], "texture": 0} for k in ("north", "east", "south", "west", "up", "down")},
                        "type": "cube", "uuid": u})
            kids.append(u)
        outl.append({"name": gname, "origin": [0, 24, 0], "color": 0, "uuid": str(uuid.uuid5(uuid.NAMESPACE_DNS, "g" + gname)), "export": True,
                     "mirror_uv": False, "isOpen": True, "locked": False, "visibility": gname == "terminal", "autouv": 0, "children": kids})
    return {"meta": {"format_version": "4.10", "model_format": "modded_entity", "box_uv": True}, "name": "crow_terminal", "model_identifier": "crow_terminal",
            "modded_entity_entity_class": "", "modded_entity_version": "1.17", "modded_entity_flip_y": True, "visible_box": [1, 1, 0],
            "variable_placeholders": "", "variable_placeholder_buttons": [], "timeline_setups": [], "unhandled_root_fields": {},
            "resolution": {"width": 64, "height": 64}, "elements": els, "outliner": outl,
            "textures": [{"path": "", "name": "terminal.png", "folder": "", "namespace": "", "id": "0", "width": 64, "height": 64, "uv_width": 64, "uv_height": 64,
                          "particle": False, "use_as_default": True, "layers_enabled": False, "sync_to_project": "", "render_mode": "default", "render_sides": "auto",
                          "frame_time": 1, "frame_order_type": "loop", "frame_order": "", "frame_interpolate": False, "visible": True, "internal": True, "saved": False,
                          "uuid": str(uuid.uuid5(uuid.NAMESPACE_DNS, "tex")), "relative_path": "", "source": "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode()}]}

def label_sheet(imgs, titles, head, out, sub=None):
    W = sum(i.width for i in imgs) + 20 * (len(imgs) + 1); H = max(i.height for i in imgs) + 110
    sh_ = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sh_)
    d.text((20, 16), head, font=D.font(22), fill=(236, 232, 220))
    x = 20
    for im, t in zip(imgs, titles):
        sh_.paste(im, (x, 60), im)
        for j, line in enumerate(t.split("\n")):
            d.text((x + im.width // 2, 60 + im.height + 10 + j * 22), line, font=D.font(15 if j == 0 else 13, j == 0), fill=(230, 230, 235) if j == 0 else (160, 164, 170), anchor="mt")
        x += im.width + 20
    sh_.save(out)

MAIN = __name__ == "__main__"
if MAIN:
    out = sys.argv[1] if len(sys.argv) > 1 else HERE
    os.makedirs(out, exist_ok=True); os.makedirs(os.path.dirname(TEX_OUT), exist_ok=True); os.makedirs(BB_DIR, exist_ok=True)
    atlas = paint(); atlas.save(TEX_OUT); atlas.save(os.path.join(BB_DIR, "terminal.png"))
    open(JAVA_OUT, "w").write(java())
    json.dump(bbmodel(atlas), open(os.path.join(BB_DIR, "crow_terminal.bbmodel"), "w"), ensure_ascii=False)
    # 단말기 3면도 (크게)
    sb = solo_boxes(atlas)
    views = []
    for v in ("front", "right", "back"):
        im = D.render(Image.new("RGBA", (64, 64)), sb, v, 1, S=14, pad=10)
        im = im.crop(im.getchannel("A").getbbox())
        c = Image.new("RGBA", (im.width + 40, im.height + 40), (0, 0, 0, 0)); c.paste(im, (20, 20), im); views.append(c)
    label_sheet(views, ["정면\n초록 글줄 화면 · 버튼 · 스티커", "옆면\n범퍼 · 옆 버튼 · 미끄럼 홈", "뒷면\n큰 까마귀 스티커 · 나사"],
                "까마귀 단말기 — 3면도 (4배 해상도, 몸에선 3.25 × 5.5 × 1.25 px)", os.path.join(out, "crow_terminal_3view.png"))
    at = atlas.resize((512, 512), Image.NEAREST); bg = Image.new("RGBA", at.size, (50, 52, 58, 255)); bg.alpha_composite(at)
    label_sheet([bg], ["텍스처 (64×64 박스 UV)"], "까마귀 단말기 — 텍스처", os.path.join(out, "crow_terminal_atlas.png"))
    # 사람별 3면도 + 정면 줄 세우기
    fronts = []
    for n in range(1, 6):
        skin = Image.open(os.path.join(HERE, "crow_skins", f"crow_{n}.png")).convert("RGBA")
        bx = world_boxes(atlas, n)
        vs = [D.render(skin, bx, v, 3, S=12, pad=30) for v in ("front", "right", "back")]
        label_sheet(vs, ["정면", "측면(오른쪽)", "후면"], f"까마귀 우편 정보상 {n} — 단말기: {PLACES[n]['text']}", os.path.join(out, f"crow_{n}_terminal_3view.png"))
        fronts.append((D.render(skin, bx, "front", 3, S=10, pad=24), n))
    label_sheet([f for f, _ in fronts], [f"정보상 {n}\n{PLACES[n]['text']}" for _, n in fronts], "까마귀 우편 — 정보상 5명 + 까마귀 단말기", os.path.join(out, "crow_post_terminal_lineup.png"))
    print("ok")
