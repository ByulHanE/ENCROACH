"""치장 데이터 · 제작 프롬프트 문서 만들기 (12/9): 앞부분 = prompt_doc_head.md(공통 규칙), 뒷부분 = cosmetics.py 의 실제 데이터에서 아이템별 프롬프트 자동 생성.
python3 tools/cosmetic/prompt_doc.py → tools/gundocs/잠식_치장_데이터_프롬프트.md"""
import sys, re, inspect, json
sys.path.insert(0, "/home/claude/encroach/tools/cosmetic")
import cosmetics as M
from cosframe import *

ROOT = "/home/claude/encroach"
OUT = f"{ROOT}/tools/gundocs/잠식_치장_데이터_프롬프트.md"
SLOT_KO = {"HEAD": "머리", "FACE": "얼굴", "BODY": "몸", "OUTFIT": "의상"}
ANIM_KO = {"spring": "출렁(spring)", "hang": "늘어짐(hang)", "wiggle": "살랑(wiggle)", "breathe": "숨쉬기(breathe)", "scale": "숨쉬기 축(scale)",
           "twitch": "씰룩(twitch)", "blink": "깜빡(blink)", "lid": "눈꺼풀(lid)"}
LOOT_KO = {"city_house": "도시 집", "city_apartment": "아파트", "city_office": "사무실", "arche_lab": "아르케 연구소", "city_medicine": "약국",
           "acr_supply": "보급 상자", "state_shelter": "대피소", "city_warehouse": "창고"}

def slots():
    src = open(f"{ROOT}/src/main/java/com/example/encroach/cosmetic/Cosmetics.java", encoding="utf-8").read()
    return dict(re.findall(r'\{"(\w+)", "(HEAD|FACE|BODY|OUTFIT)"\}', src))

def fmt(v):
    if isinstance(v, float): return f"{v:g}"
    if isinstance(v, (list, tuple)): return "[" + ", ".join(fmt(x) for x in v) + "]"
    if isinstance(v, dict): return "{" + ", ".join(f"{k}: {fmt(x)}" for k, x in v.items()) + "}"
    return str(v)

def colors_of(fn):
    src = inspect.getsource(fn)
    seen = []
    for h in re.findall(r'C\("([0-9a-fA-F]{6})"', src):
        if h not in seen: seen.append(h)
    return seen

def item(n, slot):
    c = Cos(n); M.D[n](c)
    fn = M.D[n]
    doc = (fn.__doc__ or "").strip()
    L = [f"### {M.KO.get(n, n)} ({M.EN.get(n, n)}) — `{n}`", ""]
    L.append(f"- **칸**: {SLOT_KO.get(slot, slot)} ({slot})")
    L.append(f"- **설명 (그대로 만들 모습)**: {doc}")
    if n in M.RECIPES: L.append(f"- **조합 (모양 없는 조합)**: " + " + ".join(M.RECIPES[n]))
    where = [LOOT_KO.get(t, t) for t, (ch, ids) in M.LOOT.items() if n in ids]
    if where: L.append(f"- **나오는 상자**: " + " · ".join(where))
    L.append(f"- **쓰는 색 (코드 순서)**: " + " ".join(f"`{h}`" for h in colors_of(fn)))
    flags = []
    if c.outfit is not None: flags.append("의상 그림 있음 (스킨 위에 덧입힘, outfit_mat = pixel)")
    if c.translucent: flags.append("비침(translucent)")
    if flags: L.append("- **특징**: " + " · ".join(flags))
    L.append(f"- **그림 칸**: {c.T.w}×{c.T.h} 칸 (HD ×{c.T.sc})")
    solid = [cb for cb in c.cubes if "glow" not in cb]
    glow = [cb for cb in c.cubes if "glow" in cb]
    if solid:
        L += ["", "| # | 뼈 | 시작 좌표 (x, y, z) | 크기 (가로, 세로, 깊이) | inflate | grow | 묶음 | 돌림 |", "|---|---|---|---|---|---|---|---|"]
        for i, cb in enumerate(solid, 1):
            rot = f"중심 {fmt(cb['pivot'])} · {fmt(cb['rot'])}°" if "rot" in cb else ""
            L.append(f"| {i} | {cb['bone']} | {fmt(cb['from'])} | {fmt(cb['size'])} | {fmt(cb.get('inflate', 0))} | {fmt(cb.get('grow', '')) if 'grow' in cb else ''} | {cb.get('group', '')} | {rot} |")
    if c.groups:
        L += ["", "**움직이는 묶음**", ""]
        for g in c.groups:
            an = g.get("anim", {})
            parts = [f"{ANIM_KO.get(k, k)} {fmt(v)}" for k, v in an.items()]
            extra = (f" · 부모 `{g['parent']}`" if "parent" in g else "") + (f" · 기본 회전 {fmt(g['rot'])}°" if "rot" in g else "")
            L.append(f"- `{g['name']}` ({g['bone']} · 중심 {fmt(g['pivot'])}{extra}): " + (" / ".join(parts) if parts else "움직임 없음 (부모를 따라감)"))
    if glow:
        L += ["", "**빛 상자 (어두워도 빛남)**", ""]
        for cb in glow:
            L.append(f"- {cb['bone']} {fmt(cb['from'])} 크기 {fmt(cb['size'])}" + (f" · 묶음 `{cb['group']}`" if "group" in cb else "") + f" · 빛 {fmt(cb['glow'])}")
    L += ["", "<details><summary>만드는 코드 전체 (모양 · 칠 · 움직임 그대로)</summary>", "", "```python", inspect.getsource(fn).rstrip(), "```", "", "</details>", ""]
    return "\n".join(L)

def main():
    S = slots()
    head = open(f"{ROOT}/tools/cosmetic/prompt_doc_head.md", encoding="utf-8").read()
    out = [head]
    order = [n for n in S if n in M.D]
    for slot in ("HEAD", "FACE", "BODY", "OUTFIT"):
        names = [n for n in order if S[n] == slot]
        out.append(f"## 13-{('HEAD', 'FACE', 'BODY', 'OUTFIT').index(slot) + 1}. {SLOT_KO[slot]} ({len(names)}종)\n")
        for n in names: out.append(item(n, slot))
    out.append(f"\n---\n총 {len(order)}종 · 자동 생성: tools/cosmetic/prompt_doc.py\n")
    open(OUT, "w", encoding="utf-8").write("\n".join(out))
    print(OUT, len(order))

if __name__ == "__main__":
    main()
