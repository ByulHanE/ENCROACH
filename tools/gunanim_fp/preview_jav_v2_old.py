"""재블린 1인칭 미리보기 (팔 자리 큐브에 소매 · 손 색)."""
import sys, json, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel'); sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp')
from render import render_cam, load, render, V_persp
import glob
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); F = ImageFont.truetype(FP[0], 18)
D = '/tmp/jv'; G0 = f'{D}/jav_geo.json'; T0 = f'{D}/jav_geo_tex.png'
def _prep():
    d = json.load(open(G0)); geo = d['minecraft:geometry'][0]
    tw = geo['description']['texture_width']; th = geo['description']['texture_height']
    geo['description']['texture_height'] = th + 48
    for b in geo['bones']:
        if b['name'] in ('lefthand_pos', 'righthand_pos'):
            for c in b.get('cubes', []):
                c['uv'] = {f: {'uv': [8, th + 4], 'uv_size': [8, 36]} for f in ('north', 'south', 'east', 'west')}
                c['uv']['up'] = {'uv': [20, th + 4], 'uv_size': [4, 4]}; c['uv']['down'] = {'uv': [28, th + 30], 'uv_size': [4, 4]}
    json.dump(d, open(f'{D}/jav_geo_pv.json', 'w'))
    t = Image.open(T0).convert('RGBA'); n = Image.new('RGBA', (tw, th + 48), (0, 0, 0, 0)); n.paste(t, (0, 0))
    dr = ImageDraw.Draw(n)
    dr.rectangle([8, th + 4, 15, th + 13], fill=(214, 170, 136, 255)); dr.rectangle([8, th + 14, 15, th + 15], fill=(60, 64, 44, 255))
    dr.rectangle([8, th + 16, 15, th + 39], fill=(92, 98, 64, 255))
    dr.rectangle([20, th + 4, 23, th + 7], fill=(214, 170, 136, 255)); dr.rectangle([28, th + 30, 31, th + 33], fill=(92, 98, 64, 255))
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
