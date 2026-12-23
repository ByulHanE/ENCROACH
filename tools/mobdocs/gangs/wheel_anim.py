"""녹슨 바퀴 애니메이션 미리보기 (12/12) — 동작 키프레임은 gang_anim.py ACTIONS 의 GANG_WHEEL_* (Java 표도 거기서 씀).
게임 모델(rusty_wheel_model.py: 구운 스킨 + 덧붙는 상자)로 그림. python3 wheel_anim.py <출력폴더>"""
import os, sys
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as D
import gang_anim as G
import rusty_wheel_model as W

BONE = {"head": "head", "body": "chest", "rarm": "ra", "larm": "la"}
def gear(k):
    g = W.person_bits[k]; out = []
    for name, bone, f, t, fn, grp in W.BOXES:
        if not g & W.BIT[grp]: continue
        w, h, d = W.dims[name]; u, v = W.uv[name]; pv = W.PIVOT[bone]
        c = [(f[i] + t[i]) / 2 - pv[i] for i in range(3)]
        out.append((BONE[bone], (c[0] - w / 2, c[1] - h / 2, c[2] - d / 2), (c[0] + w / 2, c[1] + h / 2, c[2] + d / 2), G.faces_of(W.atlas, u, v, w, h, d, 0, h)))
    return out
def pic(name, t, k, wpn, S=7, Wd=250, H=270, view=-35):
    return G.render(G.act_frame(name, t), W.baked[k], gear(k), wpn, view_yaw=view, S=S, W=Wd, H=H)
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
    sheet([("막아서기 · 통행료\n손바닥 → 바리케이드 가리킴", "GANG_WHEEL_BLOCK", [0, 7, 12, 26, 30, 42, 56], "leader", "carbine"),
           ("흥정 (반복)\n손가락 셈 → 턱 문지름", "GANG_WHEEL_HAGGLE", [0, 8, 20, 36, 44, 58, 72], "leader", "carbine"),
           ("통과 손짓\n크게 두 번 휘저음", "GANG_WHEEL_WAVE", [0, 5, 11, 16, 22, 34], "leader", "carbine"),
           ("일제 사격 신호\n● = 내리꽂음", "GANG_WHEEL_SIGNAL", [0, 7, 16, 20, 24, 32], "leader", "carbine")],
          "녹슨 바퀴 동작 ① — 검문 (대장)", out, "wheel_anim_1_checkpoint.png")
    sheet([("차 뒤 엄폐 사격\n숨음 → 겨눔(● 부터 쏨) → 숨음", "GANG_WHEEL_COVER", [0, 16, 28, 32, 36, 48, 58, 72], "gunner_a", "carbine"),
           ("저격 (무릎 쏴)\n● 쏨 → 노리쇠 → 다시 겨눔", "GANG_WHEEL_SNIPE", [0, 10, 22, 26, 32, 36, 42, 50], "sniper", "rifle"),
           ("차 손보기 (반복)\n렌치 돌림 · 이마 훔침", "GANG_WHEEL_FIX", [0, 6, 12, 18, 38, 44, 56], "tool_a", "wrench")],
          "녹슨 바퀴 동작 ② — 교전 · 버릇", out, "wheel_anim_2_fight.png")
    fr = []
    seq = [("GANG_WHEEL_BLOCK", "leader", "carbine"), ("GANG_WHEEL_HAGGLE", "leader", "carbine"), ("GANG_WHEEL_WAVE", "leader", "carbine"),
           ("GANG_WHEEL_SIGNAL", "leader", "carbine"), ("GANG_WHEEL_COVER", "gunner_b", "carbine"), ("GANG_WHEEL_SNIPE", "sniper", "rifle"), ("GANG_WHEEL_FIX", "tool_b", "wrench")]
    for n, k, w in seq:
        L = G.ACTIONS[n][0]
        for t in range(0, L + 1, 2):
            p = pic(n, t, k, w, S=8, Wd=300, H=320)
            bg = Image.new("RGB", p.size, (33, 35, 41)); bg.paste(p, (0, 0), p)
            ImageDraw.Draw(bg).text((8, 6), n.replace("GANG_WHEEL_", ""), font=D.font(13), fill=(220, 220, 225)); fr.append(bg.convert("P", palette=Image.ADAPTIVE))
    fr[0].save(os.path.join(out, "wheel_anim.gif"), save_all=True, append_images=fr[1:], duration=100, loop=0)
    print("ok", len(fr))
