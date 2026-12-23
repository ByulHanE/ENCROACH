"""잠식 근접무기를 총기 팩에 LR Tactical 근접무기로 넣는 공용 설치 (요구 #294~). 각목(plank_pack.py)과 같은 방식.
install(spec): 모델 스크립트 실행 → geo · uv 복사 → 동작 내보내기 → 슬롯 아이콘 → display · index · (recipe) · lang."""
import sys, os, json, math, shutil, subprocess
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render
ROOT = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun'
A = f'{ROOT}/assets/encroach_gun'; DT = f'{ROOT}/data/encroach_gun'; HERE = os.path.dirname(os.path.abspath(__file__))
def W(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False); open(p, 'a').write('\n')
def rz(a): a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def rx(a): a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
VS = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float)     # 옆면: 손잡이 왼쪽 → 끝 오른쪽, 앞(−z)이 아래
VF = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)    # 앞면: 손잡이 왼쪽 → 끝 오른쪽, 앞(−z)이 이쪽
def install(s):
    ID = s['id']; TMP = f'/tmp/{ID}'; os.makedirs(TMP, exist_ok=True)
    subprocess.run([sys.executable, f'{HERE}/{s["model"]}'] + s.get('model_args', []) + [TMP], check=True)
    for d in ('geo_models/melee', 'textures/melee/slot', 'animations/melee'): os.makedirs(f'{A}/{d}', exist_ok=True)
    shutil.copy(f'{TMP}/{ID}_geo.json', f'{A}/geo_models/melee/{ID}_geo.json'); shutil.copy(f'{TMP}/{ID}_uv.png', f'{A}/textures/melee/{ID}_uv.png')
    subprocess.run([sys.executable, f'{HERE}/{s["anim"]}'] + s.get('anim_args', []) + [f'{A}/animations/melee/{ID}.animation.json'], check=True)
    subprocess.run([sys.executable, '/home/claude/encroach/tools/anim_euler_fix.py', f'{A}/animations/melee/{ID}.animation.json'], check=True)   # 360도 돎 방지 (12/7)
    if s.get('sounds'): subprocess.run([sys.executable, f'{HERE}/{s["sounds"]}'] + s.get('sound_args', []) + [f'{A}/tacz_sounds/melee/{ID}'], check=True)
    # 슬롯 아이콘 64×64 — 손잡이 왼쪽 아래 → 끝 오른쪽 위 대각선
    V = rz(s.get('icon_tilt', 45)) @ rx(s.get('icon_pitch', 20)) @ (VF if s.get('icon_front') else VS)   # icon_front: 날 넓은 면이 보이게 (삽)
    gpath, hide = f'{TMP}/{ID}_geo.json', ('camera', 'views', 'positioning', 'lefthand', 'righthand')
    if s.get('icon_glove'):                                                                       # 손 뼈에 붙인 글러브: 팔 자리 큐브 빼고 오른손만
        g = json.load(open(gpath))
        for b in g['minecraft:geometry'][0]['bones']:
            if b['name'] == 'righthand_pos': b['cubes'] = []
        gpath = f'{TMP}/{ID}_icon_geo.json'; json.dump(g, open(gpath, 'w')); hide = ('camera', 'views', 'positioning', 'lefthand', 'righthand_pos')
    im, _, _ = render(gpath, f'{TMP}/{ID}_uv.png', V, W=1400, H=1400, hide=hide,
                      outline=True, light=(-0.25, 0.85, 0.6))
    a = np.asarray(im).astype(float); a[..., :3] = np.clip(a[..., :3] * 1.15 + 6, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA').crop(im.getbbox())
    k = min(62 / im.width, 62 / im.height); im = im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.LANCZOS)
    sl = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); sl.paste(im, ((64 - im.width) // 2, (64 - im.height) // 2), im); sl.save(f'{A}/textures/melee/slot/{ID}.png')
    W(f'{A}/display/melee/{ID}.json', {
        "model": f"encroach_gun:melee/{ID}_geo", "animation": f"encroach_gun:melee/{ID}", "state_machine": "lrtactical:default_melee_state_machine",
        "texture": f"encroach_gun:melee/{ID}_uv", "slot_texture": f"encroach_gun:melee/slot/{ID}", "sounds": s['display_sounds'], "transforms": s['transforms']})
    W(f'{DT}/index/melee/{ID}.json', {"sort": s['sort'], "name": f"encroach_gun.melee.{ID}.name", "tooltip": f"encroach_gun.melee.{ID}.desc",
        "type": "lrtactical:normal", "base_item": "lrtactical:melee", "data": s['data']})
    if s.get('recipe'): W(f'{DT}/recipe/melee/{ID}.json', s['recipe'])
    for lang, (name, desc) in s['lang'].items():
        p = f'{A}/lang/{lang}.json'; d = json.load(open(p)); d[f'encroach_gun.melee.{ID}.name'] = name; d[f'encroach_gun.melee.{ID}.desc'] = desc; W(p, d)
    print('installed', ID)
