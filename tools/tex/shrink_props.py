"""오브젝트 그림 줄이기 (12/9 · 59): 블록 그림판(blocks 아틀라스 최대 16384×8192)이 꽉 차서 큰 오브젝트 그림이 보라·검정으로 빠지던 문제.
규칙: textures/block/prop 의 512px 그림 중 모델 조각(_pN)이 30개 미만인 것 = 256px 로 (짝 _n · _s 도 같이).
     조각 30개 이상(간판 · 대형 차량 · 에스컬레이터 등 큰 것)은 512 그대로.
오브젝트 만드는 도구가 512 로 다시 그리면 이 파일을 다시 돌릴 것:  python3 tools/tex/shrink_props.py"""
import glob, os, re, collections
from PIL import Image
R = "/home/claude/encroach/src/main/resources/assets/encroach"
KEEP_PARTS = 30
parts = collections.Counter()
for f in glob.glob(f"{R}/models/block/prop/*.json"):
    m = re.match(r"(.+)_p\d+$", os.path.basename(f)[:-5])
    if m: parts[m.group(1)] += 1
done = 0
for f in sorted(glob.glob(f"{R}/textures/block/prop/*.png")):
    n = os.path.basename(f)[:-4]
    if n.endswith(("_n", "_s")): continue
    im = Image.open(f)
    if im.width < 512 or parts.get(n, 0) >= KEEP_PARTS: continue
    for suf in ("", "_n", "_s"):
        p = f"{R}/textures/block/prop/{n}{suf}.png"
        if not os.path.exists(p): continue
        a = Image.open(p); a.load()
        if a.width < 512: continue
        mode = a.mode
        b = a.convert("RGBA").resize((a.width // 2, a.height // 2), Image.LANCZOS if suf == "" else Image.BOX)
        if mode != "RGBA": b = b.convert(mode)
        b.save(p, optimize=True)
        mc = p[:-4] + ".png.mcmeta"                                              # 움직이는 그림이면 프레임 크기는 비율이라 그대로
    done += 1
print("줄인 오브젝트", done)
