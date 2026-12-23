"""굶주린 송곳니 애니메이션 미리보기 (12/12) — 동작 키프레임은 gang_anim.py ACTIONS 의 GANG_FANG_* (Java 표도 거기서 씀).
게임 모델(fang_model.py: 구운 스킨 + 덧붙는 상자)로 그림. 뿔나팔 동작 6~50틱엔 배 앞 뿔 대신 왼손에 (FangGearLayer 와 같음).
python3 fang_anim.py <출력폴더>"""
import os, sys
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as D
import gang_anim as G
import fang_model as W

BONE = {"head": "head", "body": "chest", "rarm": "ra", "larm": "la", "lhand": "lal"}
def gear(k, held=False):
    g = W.person_bits[k]; out = []
    for name, bone, f, t, fn, grp in W.BOXES:
        if grp == "horn_held":
            if not (held and g & W.BIT["horn"]): continue
        elif not g & W.BIT[grp] or (held and grp == "horn"): continue
        w, h, d = W.dims[name]; u, v = W.uv[name]; pv = W.PIVOT[bone]
        c = [(f[i] + t[i]) / 2 - pv[i] for i in range(3)]
        if bone == "lhand": c[1] -= 0                                           # 아래팔 지역 그대로
        out.append((BONE[bone], (c[0] - w / 2, c[1] - h / 2, c[2] - d / 2), (c[0] + w / 2, c[1] + h / 2, c[2] + d / 2), G.faces_of(W.atlas, u, v, w, h, d, 0, h)))
    return out
def pic(name, t, k, wpn, S=7, Wd=250, H=270, view=-35):
    held = name == "GANG_FANG_HORN" and G.FANG_HORN_HELD[0] <= t <= G.FANG_HORN_HELD[1]
    return G.render(G.act_frame(name, t), W.baked[k], gear(k, held), wpn, view_yaw=view, S=S, W=Wd, H=H)
def sheet(rows_, label, out, fname, view=-35):
    cw, chh = 250, 270
    cols = max(len(r[2]) for r in rows_)
    im = Image.new("RGB", (cw * cols + 170, (chh + 26) * len(rows_) + 50), (33, 35, 41)); dr = ImageDraw.Draw(im)
    dr.text((12, 10), label, font=D.font(20), fill=(240, 220, 160))
    for r, (title, n, ticks, k, wpn) in enumerate(rows_):
        y = 46 + r * (chh + 26); mk = G.ACTIONS[n][2]
        for j, line in enumerate(title.split("\n")): dr.text((12, y + chh // 2 - 20 + j * 22), line, font=D.font(15 if j == 0 else 12, j == 0), fill=(230, 230, 235) if j == 0 else (160, 164, 170))
        for c, t in enumerate(ticks):
            x = 170 + c * cw; p = pic(n, t, k, wpn, view=view)
            im.paste(p, (x, y + 18), p); dr.text((x + 8, y), "%d틱%s" % (t, " ●" if t == mk else ""), font=D.font(13), fill=(200, 200, 205))
    im.save(os.path.join(out, fname))
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
    sheet([("뿔나팔 (우두머리)\n왼손 뿔 → 젖히며 붊(● 소리)", "GANG_FANG_HORN", [0, 8, 14, 28, 40, 48, 60], "leader", "spear"),
           ("몰이 걸음 (반복)\n깡통을 두드림 (4 · 16틱 땡)", "GANG_FANG_DRIVE", [0, 4, 9, 16, 21, 24], "beater_a", "pitchfork"),
           ("창 겨누기 압박 (반복)\n낮게 겨누고 두 번 들썩", "GANG_FANG_PRESS", [0, 8, 13, 22, 27, 32], "beater_b", "pitchfork"),
           ("창 던지기\n● = 창이 손을 떠남", "GANG_FANG_THROW", [0, 8, 14, 16, 20, 30], "leader", "spear")],
          "굶주린 송곳니 동작 ① — 사냥 시작 · 몰이 · 압박 · 던지기", out, "fang_anim_1_hunt.png")
    sheet([("덫 놓기 (덫꾼)\n집게 벌림 → 풀 덮음(● 놓임)", "GANG_FANG_SET_TRAP", [0, 10, 20, 28, 40, 46, 50, 70], "trapper_a", "sickle"),
           ("숨어 기다리기 (반복)\n웅크려 두리번 · 귀 기울임", "GANG_FANG_LURK", [0, 20, 40, 50, 64, 80], "trapper_b", "sickle"),
           ("불빛에 움찔\n눈 가리고 뒷걸음", "GANG_FANG_FLINCH", [0, 4, 12, 18, 26], "beater_a", "pitchfork")],
          "굶주린 송곳니 동작 ② — 덫 · 매복 · 약점", out, "fang_anim_2_trap.png")
    fr = []
    seq = [("GANG_FANG_HORN", "leader", "spear"), ("GANG_FANG_DRIVE", "beater_a", "pitchfork"), ("GANG_FANG_DRIVE", "beater_a", "pitchfork"),
           ("GANG_FANG_PRESS", "beater_b", "pitchfork"), ("GANG_FANG_THROW", "leader", "spear"), ("GANG_FANG_SET_TRAP", "trapper_a", "sickle"),
           ("GANG_FANG_LURK", "trapper_b", "sickle"), ("GANG_FANG_FLINCH", "shooter", "carbine")]
    for n, k, w in seq:
        L = G.ACTIONS[n][0]
        for t in range(0, L + 1, 2):
            p = pic(n, t, k, w, S=8, Wd=300, H=320)
            bg = Image.new("RGB", p.size, (33, 35, 41)); bg.paste(p, (0, 0), p)
            ImageDraw.Draw(bg).text((8, 6), n.replace("GANG_FANG_", ""), font=D.font(13), fill=(220, 220, 225)); fr.append(bg.convert("P", palette=Image.ADAPTIVE))
    fr[0].save(os.path.join(out, "fang_anim.gif"), save_all=True, append_images=fr[1:], duration=100, loop=0)
    print("ok", len(fr))
