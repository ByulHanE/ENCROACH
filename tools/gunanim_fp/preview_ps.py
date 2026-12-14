"""사제 파이프 샷건 1인칭 미리보기 (팔 자리 큐브에 소매 · 손 색)."""
import sys, json, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel'); sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp')
from render import render_cam, load, render, V_persp
import glob
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); F = ImageFont.truetype(FP[0], 18)
D = '/tmp/ps'; PK = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
G0 = f'{PK}/geo_models/gun/pipe_shotgun_geo.json'; T0 = f'{PK}/textures/gun/uv/pipe_shotgun.png'
def _prep():
    """팔 자리 큐브에 소매 · 손 색 (텍스처 실제 크기 / 선언 크기 = f 배)."""
    d = json.load(open(G0)); geo = d['minecraft:geometry'][0]
    tw = geo['description']['texture_width']; th = geo['description']['texture_height']
    t = Image.open(T0).convert('RGBA'); f = t.width // tw
    geo['description']['texture_height'] = th + 48
    for b in geo['bones']:
        if b['name'] in ('lefthand_pos', 'righthand_pos'):
            for c in b.get('cubes', []):
                c['uv'] = {k: {'uv': [8, th + 4], 'uv_size': [8, 36]} for k in ('north', 'south', 'east', 'west')}
                c['uv']['up'] = {'uv': [20, th + 4], 'uv_size': [4, 4]}; c['uv']['down'] = {'uv': [28, th + 30], 'uv_size': [4, 4]}
    json.dump(d, open(f'{D}/jav_geo_pv.json', 'w'))
    n = Image.new('RGBA', (tw * f, (th + 48) * f), (0, 0, 0, 0)); n.paste(t, (0, 0))
    dr = ImageDraw.Draw(n)
    def R(x0, y0, x1, y1, c): dr.rectangle([x0 * f, (th + y0) * f, (x1 + 1) * f - 1, (th + y1 + 1) * f - 1], fill=c)
    R(8, 4, 15, 13, (214, 170, 136, 255)); R(8, 14, 15, 15, (60, 64, 44, 255)); R(8, 16, 15, 39, (92, 98, 64, 255))
    R(20, 4, 23, 7, (214, 170, 136, 255)); R(28, 30, 31, 33, (92, 98, 64, 255))
    n.save(f'{D}/jav_tex_pv.png')
_prep()
G = f'{D}/jav_geo_pv.json'; T = f'{D}/jav_tex_pv.png'
HIDE = ('camera', 'view', 'positioning', 'additional_magazine')
BGC = (118, 140, 160, 255)
def cam_of(view='idle_view'):
    g, bones = load(G); return np.array(bones[view]['pivot'], float)
def frame(a, t, W=640, H=360, cam=None, fov=60):
    pose = a.pose_at(t) if a else {}
    cr = pose.get('camera', {}).get('rot')
    return render_cam(G, T, cam if cam is not None else cam_of(), fov=fov, W=W, H=H, pose=pose, hide=HIDE, bg=BGC, cam_rot=cr)
def sheet(a, ts, out, cols=4, W=560, H=315, labels=None):
    rows = math.ceil(len(ts) / cols)
    img = Image.new('RGB', (cols * W, rows * (H + 26)), (30, 30, 34)); d = ImageDraw.Draw(img)
    for i, t in enumerate(ts):
        fr = frame(a, t, W, H).convert('RGB'); x = (i % cols) * W; y = (i // cols) * (H + 26)
        img.paste(fr, (x, y + 26)); d.text((x + 8, y + 3), f'{t:.2f}초' + (f'  {labels[i]}' if labels else ''), font=F, fill=(230, 230, 230))
    img.save(out)
