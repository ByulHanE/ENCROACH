"""대화 카메라(폴아웃 4식) + 대화 UI 를 섞은 움직이는 미리보기 (12/10 6안).
UI 규칙: 시작할 때 위 · 아래 검은 띠가 카메라와 함께 들어오고 자막 상자는 살짝 늦게 나타남 · 상인이 말하는 동안엔 자막만(한 글자씩, '…'에서 멈춤)
 · 말이 끝나면 대답이 아래에서 하나씩 올라옴 · 고르면 나머지는 사라지고 고른 줄이 반짝 → 내 자막이 되며 B 컷 · 약탈 같은 큰 순간엔 붉은 테두리 + E 컷
 · 컷이 바뀌어도 자막 상자는 그 자리(눈이 따라가지 않아도 되게), 말하는 사람 이름표 색만 바뀜(상인 = 종이, 나 = 초록)."""
import os, sys, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import scene3d as S, dialog_scene3d as D3, dialog_camera as CAM
FB = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"; FR = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
_F = {}
def F(sz, b=False):
    k = (sz, b)
    if k not in _F: _F[k] = ImageFont.truetype(FB if b else FR, sz, index=1)
    return _F[k]
W, H = 1600, 900
FPS = 10
CPS_M, CPS_P = 22, 45           # 상인 · 나 글자 속도 (글자/초)

# ---------------------------------------------------------------- 대본: (말하는 사람, 샷, 대사 줄들, 다음 대답 [(글, 빨강)], 고르는 번호)
SCRIPT = [
    ("m", "A", ["또 왔군, 스티브. 저번에 짐 찾아 준 거 잘 썼어.", "오늘은 해독제가 좀 들어왔는데."],
     [("물건 좀 보자.", 0), ("혹시 내가 도울 일 있어?", 0), ("요즘 길은 어때?", 0), ("몸조심해. 간다.", 0)], 1),
    ("p", "B", ["혹시 내가 도울 일 있어?"], None, None),
    ("m", "A", ["…있긴 하지. 남쪽 다리 건너다 수레 하나를 털렸어."], None, None),
    ("m", "C", ["화물 꾸러미 세 개만 찾아다 주면 34장 쳐줄게.", "놈들이 아직 근처에 있을 거야. 조심하고."],
     [("맡을게. 다리 남쪽 어디쯤이야?", 0), ("다른 일은 없어?", 0), ("그 꾸러미 안엔 뭐가 들었는데?", 0), ("가진 거 전부 내려놔.", 1)], 3),
    ("p", "B", ["가진 거 전부 내려놔."], None, None),
    ("m", "E", ["…농담이지? 뒤에 저 친구들 안 보여?", "지금 돌아서면 못 들은 걸로 할게."],
     [("농담 아니야. 수레 열어.", 1), ("…그래, 농담이었어.", 0)], 1),
    ("p", "D", ["…그래, 농담이었어."], None, None),
    ("m", "A", ["재미없는 농담이네. 볼일 봤으면 가 봐."], None, None),
]

def typed_len(lines, t, cps):
    """t 초 동안 보인 글자 수 ('…' · 마침표 뒤 잠깐 멈춤)"""
    full = "\n".join(lines); n = 0; acc = 0.0
    for ch in full:
        dt = 1.0 / cps * (6 if ch == "…" else 4 if ch in ".?!" else 1)
        if acc + dt > t: break
        acc += dt; n += 1
    return n, acc
def type_time(lines, cps):
    return typed_len(lines, 1e9, cps)[1]

def build_timeline():
    """프레임마다 상태 목록"""
    ev = []
    t = 0.0
    GLIDE = 0.7
    ev.append(("glide_in", t, t + GLIDE)); t += GLIDE
    for i, (who, shot, lines, choices, pick) in enumerate(SCRIPT):
        cps = CPS_M if who == "m" else CPS_P
        tt = type_time(lines, cps)
        hold = 0.7 if who == "m" else 0.9
        seg = {"who": who, "shot": shot, "lines": lines, "t0": t, "type": tt, "hold": hold, "seed": i}
        dur = tt + hold
        if choices:
            seg["choices"] = choices; seg["pick"] = pick
            seg["c0"] = t + tt + 0.25                                  # 대답이 올라오기 시작
            seg["hover"] = [(seg["c0"] + 0.6 + 0.35 * k, min(k, pick)) for k in range(pick + 1)]
            seg["press"] = seg["c0"] + 0.6 + 0.35 * pick + 0.5
            dur = seg["press"] + 0.35 - t
        seg["t1"] = t + dur
        ev.append(("seg", seg)); t += dur
    ev.append(("glide_out", t, t + GLIDE)); t += GLIDE
    return ev, t

# ---------------------------------------------------------------- UI 그리기
def ui(img, st):
    over = Image.new("RGBA", img.size, (0, 0, 0, 0)); d = ImageDraw.Draw(over)
    a = st["ui_a"]; lb = st["letter"]
    bar = int(70 * lb)
    if bar > 0: d.rectangle([0, 0, W, bar], fill=(0, 0, 0, 255)); d.rectangle([0, H - bar, W, H], fill=(0, 0, 0, 255))
    if st.get("red", 0) > 0:                                            # 큰 순간: 붉은 테두리
        r = st["red"]
        for k in range(40):
            al = int(120 * r * (1 - k / 40))
            d.rectangle([k, bar + k, W - k, H - bar - k], outline=(170, 30, 20, al), width=1)
    if a <= 0.01:
        return Image.alpha_composite(img.convert("RGBA"), over).convert("RGB")
    A = lambda v: int(v * a)
    d.text((30, 18 - (1 - lb) * 60), "평판 +18 중립   ·   배급표 37장", font=F(22), fill=(200, 192, 170, A(255)))
    d.text((W - 260, 18 - (1 - lb) * 60), "H 대화 기록  ·  ESC 끝내기", font=F(20), fill=(150, 144, 130, A(255)))
    # 자막 상자 (아래 왼쪽, 컷이 바뀌어도 같은 자리)
    x0, y0, x1, y1 = 110, H - 300 + int((1 - a) * 30), 1000, H - 96 + int((1 - a) * 30)
    d.rectangle([x0 - 4, y0 - 4, x1 + 4, y1 + 4], fill=(26, 22, 18, A(225))); d.rectangle([x0, y0, x1, y1], fill=(46, 40, 34, A(205)))
    for y in range(y0, y1, 10): d.rectangle([x0, y, x1, y + 4], fill=(53, 46, 39, A(110)))
    d.rectangle([x0, y0, x1, y0 + 10], fill=(224, 176, 32, A(255)))
    for x in range(x0 - 20, x1, 20): d.polygon([(max(x0, x), y0), (max(x0, x + 10), y0), (max(x0, min(x1, x + 20)), y0 + 10), (max(x0, min(x1, x + 10)), y0 + 10)], fill=(20, 20, 20, A(255)))
    spk = st.get("speaker")
    if spk:
        name = "박도현" if spk == "m" else "나"
        tape = (201, 185, 140) if spk == "m" else (120, 160, 96)
        tw = int(d.textlength(name, font=F(24, True))) + 24
        d.rectangle([x0 + 18, y0 + 24, x0 + 18 + tw, y0 + 56], fill=tape + (A(255),))
        d.text((x0 + 30, y0 + 26), name, font=F(24, True), fill=(42, 32, 24, A(255)))
        shown = st["text"].split("\n")
        for i, line in enumerate(shown): d.text((x0 + 28, y0 + 74 + i * 38), line, font=F(28), fill=(240, 230, 200, A(255)))
        if st.get("cursor"):
            tx = x0 + 32 + int(d.textlength(shown[-1], font=F(28)))
            d.rectangle([tx, y0 + 80 + (len(shown) - 1) * 38, tx + 12, y0 + 106 + (len(shown) - 1) * 38], fill=(240, 230, 200, A(255)))
        if st.get("done"): d.text((x1 - 150, y1 - 34), "Space ▶ 넘기기", font=F(18), fill=(176, 166, 140, A(255)))
    # 대답 (오른쪽, 아래에서 하나씩 올라옴)
    ch = st.get("choices")
    if ch:
        cy0 = H - 300
        n = len(ch)
        for i, (s, red) in enumerate(ch):
            k = st["cvis"] - i * 0.12
            k = max(0.0, min(1.0, k / 0.4))
            if st.get("pressed") is not None and i != st["sel"]: k *= max(0.0, 1 - st["pressed"] * 2.5)   # 고르면 나머지는 사라짐
            if k <= 0.01: continue
            yy = cy0 + i * 50 + int((1 - k) * 40)
            al = int(235 * k * a)
            hov = i == st.get("sel")
            bg = (128, 40, 30) if red and hov else (106, 42, 34) if red else (160, 128, 90) if hov else (139, 107, 69)
            if hov and st.get("pressed") is not None and int(st["pressed"] * 12) % 2 == 0: bg = (230, 200, 140) if not red else (220, 80, 60)
            d.rectangle([1040, yy, 1500, yy + 44], fill=bg + (al,)); d.rectangle([1040, yy + 42, 1500, yy + 44], fill=(94, 70, 40, al))
            d.text((1054, yy + 6), f"{i + 1}.", font=F(24, True), fill=((232, 176, 160) if red else (106, 74, 44)) + (al,))
            d.text((1090, yy + 6), s, font=F(24, True), fill=((240, 208, 192) if red else (30, 22, 16)) + (al,))
            if hov: d.text((1466, yy + 6), "◀", font=F(24), fill=(30, 22, 16, al))
    return Image.alpha_composite(img.convert("RGBA"), over).convert("RGB")

# ---------------------------------------------------------------- 만들기
if __name__ == "__main__":
    sc = D3.build()
    Pm = (D3.MX, D3.EYE, D3.MZ); Pp = (D3.PX, D3.EYE, D3.PZ)
    ev, total = build_timeline()
    segs = [e[1] for e in ev if e[0] == "seg"]
    first = CAM.moving(segs[0]["shot"], Pm, Pp, 0, 3, 1.0, 0)
    uu = np.array(Pm, float) - np.array(Pp, float); uu[1] = 0; uu /= np.linalg.norm(uu)
    fp = (np.array(Pp, float) + uu * 5, np.array(Pm, float))                 # 1인칭 눈 (내 머리 앞)
    last_seg = segs[-1]
    last = CAM.moving(last_seg["shot"], Pm, Pp, last_seg["t1"] - last_seg["t0"], last_seg["t1"] - last_seg["t0"], 1.0, last_seg["seed"])
    os.makedirs("out/film", exist_ok=True)
    nfr = int(total * FPS)
    for fi in range(nfr):
        t = fi / FPS
        st = {"ui_a": 1.0, "letter": 1.0}
        g_in, g_out = ev[0], ev[-1]
        if t < g_in[2]:
            k = (t - g_in[1]) / (g_in[2] - g_in[1]); cam, tgt = CAM.glide(fp, first, k); fov = 70 - 8 * k
            st["letter"] = k * k * (3 - 2 * k); st["ui_a"] = max(0.0, (k - 0.5) * 2)
            seg = None
        elif t >= g_out[1]:
            k = min(1.0, (t - g_out[1]) / (g_out[2] - g_out[1])); cam, tgt = CAM.glide(last, fp, k); fov = 62 + 8 * k
            st["letter"] = 1 - k * k * (3 - 2 * k); st["ui_a"] = max(0.0, 1 - k * 2)
            seg = None
        else:
            seg = next(s for s in segs if s["t0"] <= t < s["t1"])
            ts = t - seg["t0"]
            cam, tgt = CAM.moving(seg["shot"], Pm, Pp, ts, seg["t1"] - seg["t0"], 1.0, seg["seed"]); fov = 62
        if seg:
            cps = CPS_M if seg["who"] == "m" else CPS_P
            n, _ = typed_len(seg["lines"], ts, cps)
            full = "\n".join(seg["lines"])
            st["speaker"] = seg["who"]; st["text"] = full[:n] if n > 0 else ""
            st["cursor"] = n < len(full) and int(t * 4) % 2 == 0; st["done"] = n >= len(full)
            if st["text"] == "": st["text"] = " "
            if "choices" in seg and t >= seg["c0"]:
                st["choices"] = seg["choices"]; st["cvis"] = (t - seg["c0"]) / 0.4 * 1.0 + 0.0
                sel = 0
                for (th, k) in seg["hover"]:
                    if t >= th: sel = k
                st["sel"] = sel
                if t >= seg["press"]: st["pressed"] = (t - seg["press"]) / 0.35
            if seg["shot"] == "E": st["red"] = 0.5 + 0.5 * math.sin(ts * 4)
        else:
            s0 = segs[0] if t < g_in[2] else segs[-1]
            st["speaker"] = s0["who"]; st["text"] = "\n".join(s0["lines"]) if t >= g_out[1] else " "
        img = S.render(sc, cam, tgt, 800, 450, fov=fov).resize((W, H), Image.BILINEAR)
        ui(img, st).resize((960, 540), Image.LANCZOS).save(f"out/film/{fi:04d}.png")
    print("frames", nfr, "sec", round(total, 1))
