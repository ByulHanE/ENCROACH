import sys, json, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel'); sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp')
from render import render_cam, load, render, V_right, V_persp
import anim_rpk16 as AP
import glob
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); F = ImageFont.truetype(FP[0], 18)
PK = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
G0 = f'{PK}/geo_models/gun/rpk16_geo.json'; T0 = f'{PK}/textures/gun/uv/rpk16.png'
import os; os.makedirs('/tmp/rpk16a', exist_ok=True)
# 미리보기 전용: 팔 자리 큐브에 소매 · 손 색
def _prep():
    import json as _j
    d = _j.load(open(G0)); geo = d['minecraft:geometry'][0]
    tw = geo['description']['texture_width']; th = geo['description']['texture_height']
    geo['description']['texture_height'] = th + 48
    for b in geo['bones']:
        if b['name'] in ('lefthand_pos', 'righthand_pos'):
            for c in b.get('cubes', []):
                c['uv'] = {f: {'uv': [8, th + 4], 'uv_size': [8, 36]} for f in ('north', 'south', 'east', 'west')}
                c['uv']['up'] = {'uv': [20, th + 4], 'uv_size': [4, 4]}; c['uv']['down'] = {'uv': [28, th + 30], 'uv_size': [4, 4]}
    _j.dump(d, open('/tmp/rpk16a/geo_pv.json', 'w'))
    t = Image.open(T0).convert('RGBA'); n = Image.new('RGBA', (tw, th + 48), (0, 0, 0, 0)); n.paste(t, (0, 0))
    dr = ImageDraw.Draw(n)
    dr.rectangle([8, th + 4, 15, th + 13], fill=(214, 170, 136, 255))      # 손 (위쪽 = 손 끝)
    dr.rectangle([8, th + 14, 15, th + 15], fill=(60, 64, 44, 255))         # 장갑 손목 띠
    dr.rectangle([8, th + 16, 15, th + 39], fill=(92, 98, 64, 255))         # 소매
    dr.rectangle([20, th + 4, 23, th + 7], fill=(214, 170, 136, 255)); dr.rectangle([28, th + 30, 31, th + 33], fill=(92, 98, 64, 255))
    n.save('/tmp/rpk16a/tex_pv.png')
_prep()
G = '/tmp/rpk16a/geo_pv.json'; T = '/tmp/rpk16a/tex_pv.png'
g, bones = load(G)
CAM = np.array(bones['idle_view']['pivot'], float)
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'sight_folded')
def frame(a, t, W=640, H=360, view='cam'):
    pose = a.pose_at(t)
    cr = pose.get('camera', {}).get('rot')
    if view == 'cam':
        return render_cam(G, T, CAM, fov=60, W=W, H=H, pose=pose, hide=HIDE, bg=(118, 140, 160, 255), cam_rot=cr)
    im, _, _ = render(G, T, V_persp(-35, 18), W=W, H=H, pose=pose, hide=HIDE, bg=(118, 140, 160, 255), scale=13)
    return im
def sheet(a, ts, out, cols=4, W=560, H=315, labels=None):
    rows = math.ceil(len(ts) / cols)
    img = Image.new('RGB', (cols * W, rows * (H + 26)), (30, 30, 34)); d = ImageDraw.Draw(img)
    for i, t in enumerate(ts):
        fr = frame(a, t, W, H).convert('RGB'); x = (i % cols) * W; y = (i // cols) * (H + 26)
        img.paste(fr, (x, y + 26)); d.text((x + 8, y + 3), f'{t:.2f}초' + (f'  {labels[i]}' if labels else ''), font=F, fill=(230, 230, 230))
    img.save(out)
def gif(a, out, W=480, H=270, step=1 / 15):
    n = int(a.length / step) + 1
    frs = [frame(a, min(a.length, i * step), W, H).convert('RGB').quantize(128) for i in range(n)]
    frs[0].save(out, save_all=True, append_images=frs[1:], duration=int(step * 1000), loop=0)
if __name__ == '__main__':
    name = sys.argv[1]
    a = {f().name: f for f in AP.ALL}[name]()
    ts = [float(x) for x in sys.argv[2].split(',')]
    sheet(a, ts, f'/tmp/rpk16a/pv_{name}.png')
