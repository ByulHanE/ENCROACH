"""프레임 렌더: python3 film_render.py <part> <nparts> [shot,shot..] | test <shot> <t> ..."""
import sys, os, numpy as np
from PIL import Image, ImageDraw, ImageFilter
import film as F
from film_shots import TL, FN, TOTAL
import scenes as S
from eng import render
from post import post, font, MONO, MONOB

W = S.get_world()
FPS = F.FPS

def shot_at(gt):
    for nm, a, b in TL:
        if a <= gt < b: return nm, gt - a
    return 'D', gt - 188

def tc(gt):
    s = int(max(0, gt - 50)); return f'00:{s // 60:02d}:{s % 60:02d}'
def date(gt):
    s = 48 * 60 + 12 + int(max(0, gt - 50)); return f'2031-04-17  05:{s // 60:02d}:{s % 60:02d}'

PREV = {}
def finish(spec, gt, fi):
    sc = spec['sc']; sc.resolve()
    env = dict(spec['env']); env['points'] = list(env.get('points', [])) + sc.lights
    cam, yaw, pitch, roll, fov = spec['cam'], spec['yaw'], spec['pitch'], spec['roll'], spec['fov']
    raw, dep = render(W, sc.boxes, cam, yaw, pitch, roll, fov, F.SZ, env, ret_depth=True)
    raw = F.draw_sprites(raw, sc.sprites, (cam, yaw, pitch, roll, fov), dep)
    po = spec['po']; kind = spec['kind']
    # 움직임 흐림: 같은 작업자가 바로 전에 그린 프레임과의 각도 차
    mb = None
    if kind == 'body' and 'yaw' in PREV and abs(PREV['gt'] - gt) < 0.2:
        dt = (gt - PREV['gt']) * FPS
        if dt > 0:
            dy = (yaw - PREV['yaw']) / dt; dp = (pitch - PREV['pitch']) / dt
            if abs(dy) + abs(dp) > 0.004: mb = (dy * 600, -dp * 600)
    PREV.update(yaw=yaw, pitch=pitch, gt=gt)
    if kind == 'body':
        o = dict(S.POST); o['tc'] = tc(gt)
        info = po.get('info', 0)
        o['date'] = '' if info > 0 else date(gt)
        if mb: o['mblur'] = mb
        if po.get('crack'): o['crack'] = True
        if po.get('glitch'): o['glitch'] = po['glitch']
        if po.get('flash'): o['flash'] = (640, 300, po['flash'])
        if po.get('dark'): o['exp'] = o.get('exp', 1) * (1 - po['dark'])
        o['sub'] = None
        img = post(raw, o, seed=fi)
        a = np.asarray(img).astype(float)
        if po.get('blur', 0) > 0.02:
            b = np.asarray(img.filter(ImageFilter.GaussianBlur(6 * po['blur']))).astype(float); a = a * (1 - po['blur']) + b * po['blur']
        if po.get('red', 0) > 0:
            yy, xx = np.mgrid[0:720, 0:1280]; r = np.sqrt(((xx - 640) / 640) ** 2 + ((yy - 360) / 360) ** 2)
            m = np.clip((r - 0.45) / 0.7, 0, 1)[..., None] * po['red']
            a = a * (1 - m) + np.array([120, 0, 0]) * m
        if po.get('white', 0) > 0: a = a * (1 - po['white']) + 255 * po['white']
        img = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
        if info > 0: F.draw_info(img, info)
        if po.get('med', 0) > 0.01:
            lay = img.copy(); F.medterm(lay, po.get('medk', 0), gt)
            img = Image.blend(img, lay, po['med'])
        F.subtitle(img, po.get('sub'), 470 if info > 0 else 580)
        if po.get('lost', 0) > 0:
            img = F.static_frame(fi, po['lost'], img)
            if po['lost'] > 0.9:
                d = ImageDraw.Draw(img); f = font(MONOB, 34); txt = 'SIGNAL LOST'
                w = d.textlength(txt, font=f); d.rectangle((640 - w / 2 - 20, 330, 640 + w / 2 + 20, 386), fill=(0, 0, 0)); d.text((640 - w / 2, 336), txt, font=f, fill=(240, 240, 240))
        return img
    up = Image.fromarray(raw).resize((1280, 720), Image.NEAREST)
    a = np.asarray(up).astype(float); rng = np.random.default_rng(fi)
    if kind == 'news':
        a = a * 0.96 + 5 + rng.normal(0, 4, (720, 1280, 1))
        img = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
        F.news_overlay(img, gt, **{k: po[k] for k in ('head', 'loc', 'clock', 'k') if k in po})
        it = po.get('interf', 0)
        if it > 0:
            img = F.glitch_img(img, it * 1.4, fi)
            if it > 0.5 and rng.random() < it: img = F.static_frame(fi, (it - 0.5) * 2, img)
        return img
    if kind == 'cctv':
        g = a.mean(2, keepdims=True); a = a * 0.25 + g * 0.75; a *= np.array([0.92, 1.0, 0.95])
        a += rng.normal(0, 12, (720, 1280, 1)); a[::3] *= 0.85
        img = F.glitch_img(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)), 0.3, fi)
        d = ImageDraw.Draw(img); f = font(MONOB, 24)
        d.text((40, 30), po['label'], font=f, fill=(240, 240, 240)); d.text((40, 664), po['date'], font=f, fill=(240, 240, 240))
        if int(gt * 2) % 2: d.text((1060, 30), '● REC', font=f, fill=(240, 60, 60))
        return img
    if kind == 'phone':
        img = Image.fromarray(np.clip(a * 1.05 + rng.normal(0, 5, (720, 1280, 1)), 0, 255).astype(np.uint8))
        w = 405; x0 = (1280 - w) // 2
        bg = img.resize((128, 72)).filter(ImageFilter.GaussianBlur(6)).resize((1280, 720))
        bg = Image.blend(bg, Image.new('RGB', bg.size, (0, 0, 0)), 0.45)
        bg.paste(img.crop((x0, 0, x0 + w, 720)), (x0, 0))
        d = ImageDraw.Draw(bg); f = font(F.SANS, 20)
        d.ellipse((x0 + w / 2 - 50, 24, x0 + w / 2 - 38, 36), fill=(240, 40, 40)); d.text((x0 + w / 2 - 30, 18), f'00:{int(gt - 29 + 12):02d}', font=f, fill=(255, 255, 255))
        return bg
    if kind == 'drone':
        a = a * np.array([1.0, 1.02, 1.06]) * 0.97 + rng.normal(0, 4, (720, 1280, 1))
        img = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)); d = ImageDraw.Draw(img); f = font(MONO, 20)
        d.line((620, 360, 660, 360), fill=(255, 255, 255), width=2); d.line((640, 340, 640, 380), fill=(255, 255, 255), width=2)
        for (x, y) in ((440, 220), (840, 220), (440, 500), (840, 500)):
            d.line((x, y, x + (30 if x < 640 else -30), y), fill=(255, 255, 255), width=2); d.line((x, y, x, y + (30 if y < 360 else -30)), fill=(255, 255, 255), width=2)
        d.text((40, 30), f'ALT {po.get("alt", 40)}m   SPD 3.2m/s   DIST 214m', font=f, fill=(255, 255, 255))
        d.text((40, 664), 'GIMBAL -38°   ISO 400   1/120', font=f, fill=(255, 255, 255)); d.text((1080, 30), 'BAT 31%', font=f, fill=(255, 210, 80))
        d.text((1060, 664), '● REC 4K', font=f, fill=(255, 80, 80))
        return img
    if kind == 'dash':
        o = dict(S.POST); o['nohud'] = True; o['sat'] = 0.8; o['grade'] = (1.0, 0.98, 0.94)
        img = post(raw, o, seed=fi); d = ImageDraw.Draw(img); f = font(MONOB, 24)
        d.text((40, 664), f'2031/04/17  05:44:{int(gt - 41) + 7:02d}', font=f, fill=(255, 255, 255))
        d.text((1040, 664), f'{po.get("kmh", 10)} km/h', font=f, fill=(255, 255, 255)); d.text((40, 30), 'DASHCAM  FRONT', font=f, fill=(255, 255, 255))
        return img
    return up

def frame(fi):
    gt = fi / FPS
    nm, t = shot_at(gt)
    if nm == 'SX': return F.static_frame(fi, 1.0)
    out = FN[nm](t, gt)
    if isinstance(out, Image.Image): return out
    return finish(out, gt, fi)

if __name__ == '__main__':
    OUT = F.OUT
    if sys.argv[1] == 'test':
        args = sys.argv[2:]; ims = []
        for i in range(0, len(args), 2):
            nm, t = args[i], float(args[i + 1])
            st = [a for n, a, b in TL if n == nm][0]
            fi = int(round((st + t) * FPS))
            img = frame(fi); ims.append(img.resize((640, 360)))
        n = len(ims); sh = Image.new('RGB', (1280, 360 * ((n + 1) // 2)))
        for i, im in enumerate(ims): sh.paste(im, ((i % 2) * 640, (i // 2) * 360))
        sh.save('/tmp/cine/film_test.jpg', quality=88)
        sys.exit()
    part, nparts = int(sys.argv[1]), int(sys.argv[2])
    only = sys.argv[3].split(',') if len(sys.argv) > 3 else None
    N = int(TOTAL * FPS)
    for fi in range(N):
        if fi % nparts != part: continue
        if only and shot_at(fi / FPS)[0] not in only: continue
        fp = f'{OUT}/f_{fi:05d}.jpg'
        if os.path.exists(fp): continue
        frame(fi).save(fp, quality=90)
        print(fi, flush=True)
