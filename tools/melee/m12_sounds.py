"""근접무기 12종 소리 (요구 #305 ⑤) — 잠식이 직접 합성 (다른 게임 · 모드 소리 안 씀).
python3 m12_sounds.py [id ...] → tacz_sounds/melee/<id>/{draw, putaway, swing_1, swing_2, heavy, turn (+ tap · ready)}.ogg"""
import os, sys, wave, subprocess
import numpy as np
from scipy.signal import lfilter
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import m12_spec as SP
SR = 44100
BASE = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun/tacz_sounds/melee'
rng = np.random.default_rng(305)


def N(d): return int(SR * d)
def lp(x, a):
    if np.ndim(a) == 0: return lfilter([a], [1, a - 1], x)
    y = np.empty_like(x); s = 0.0
    for i in range(len(x)): s += a[i] * (x[i] - s); y[i] = s
    return y
def hp(x, a): return x - lp(x, a)
def nrm(y, g): return g * y / (np.abs(y).max() + 1e-9)
def env(n, att, dec=2.0):
    t = np.linspace(0, 1, n); return np.minimum(1, t / max(att, 1e-4)) * (1 - t) ** dec
def mix(*parts, dur):
    out = np.zeros(N(dur))
    for off, sig in parts:
        i = N(off); m = min(len(sig), len(out) - i)
        if m > 0: out[i:i + m] += sig[:m]
    return out


def whoosh(dur, peak=0.45, bright=0.5, body=0.0, gain=0.9):
    """휘두름 바람: bright = 날붙이(높음) / 둔기(낮음), body = 무거운 쇠 웅"""
    n = N(dur); t = np.linspace(0, 1, n); k = np.exp(-((t - peak) / 0.2) ** 2)
    y = hp(lp(rng.standard_normal(n), 0.015 + bright * 0.22 * k), 0.003) * (0.06 + k)
    if body: y += body * np.sin(2 * np.pi * np.cumsum(70 + 60 * k) / SR) * k * 0.6
    return nrm(y * env(n, 0.05, 0.9), gain)


def ring(dur, f=(1900, 3100, 4400), gain=0.4, dec=7):
    n = N(dur); t = np.arange(n) / SR; y = np.zeros(n)
    for i, fr in enumerate(f): y += np.sin(2 * np.pi * fr * t) * np.exp(-t * (dec + 4 * i)) / (1 + i)
    return nrm(y, gain)


def scrape(dur, rise=True, gain=0.5, bright=0.6):
    n = N(dur); t = np.linspace(0, 1, n)
    y = hp(lp(rng.standard_normal(n), bright), 0.2) * (t if rise else 1 - t) ** 0.7 * env(n, 0.1, 0.4)
    return nrm(y, gain)


def knock(f=(160, 360, 720), gain=0.6, click=0.5, dur=0.25):
    n = N(dur); t = np.arange(n) / SR; y = np.zeros(n)
    for i, fr in enumerate(f): y += np.sin(2 * np.pi * fr * t) * np.exp(-t * (30 + 14 * i)) / (1 + 0.6 * i)
    y += click * lp(rng.standard_normal(n) * np.exp(-t * 420), 0.35)
    return nrm(y, gain)


def cloth(dur, gain=0.35):
    n = N(dur); y = hp(lp(rng.standard_normal(n), 0.08), 0.01) * env(n, 0.15, 0.8); return nrm(y, gain)


def clicks(times, gain=0.6):
    out = mix(*[(t, knock((2600, 4100), 1.0, 0.9, 0.05)) for t in times], dur=max(times) + 0.1); return nrm(out, gain)


def leather(dur, gain=0.5):                                   # 가죽 끼익 · 툭
    n = N(dur); t = np.arange(n) / SR
    y = lp(rng.standard_normal(n), 0.12) * (0.4 + 0.6 * (np.sin(2 * np.pi * 34 * t) > 0.6)) * env(n, 0.1, 0.7)
    return nrm(y, gain)


def thump(gain=0.7, f=85):
    n = N(0.25); t = np.arange(n) / SR
    y = np.sin(2 * np.pi * f * t * (1 - 0.4 * t)) * np.exp(-t * 26) + 0.4 * lp(rng.standard_normal(n), 0.06) * np.exp(-t * 50)
    return nrm(y, gain)


def bong(gain=0.8):                                           # 프라이팬 맞는 울림
    n = N(0.9); t = np.arange(n) / SR; y = np.zeros(n)
    for fr, a, d in ((420, 1.0, 5), (1130, 0.6, 7), (1870, 0.45, 9), (2690, 0.3, 11)): y += a * np.sin(2 * np.pi * fr * t) * np.exp(-t * d)
    return nrm(y + 0.4 * knock((180, 420), 1.0, 0.6, 0.9), gain)


def wood_rattle(dur, gain=0.4):
    n = N(dur); y = np.zeros(n)
    for k in range(5):
        i = int(rng.uniform(0, n - 3000)); y[i:i + 3000] += knock((240 + 60 * k, 520), 1.0, 0.3, 3000 / SR)[:3000] * rng.uniform(0.3, 1)
    return nrm(y + 0.3 * cloth(dur, 1.0), gain)


def save(wid, name, y):
    out = f'{BASE}/{wid}'; os.makedirs(out, exist_ok=True)
    y = np.clip(y / max(1.0, np.abs(y).max() / 0.95), -1, 1); f = min(len(y), 400); y[-f:] *= np.linspace(1, 0, f)
    w = f'/tmp/m12chk/snd_{wid}_{name}.wav'; os.makedirs('/tmp/m12chk', exist_ok=True)
    with wave.open(w, 'wb') as fh: fh.setnchannels(1); fh.setsampwidth(2); fh.setframerate(SR); fh.writeframes((y * 32767).astype(np.int16).tobytes())
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', w, '-c:a', 'libvorbis', '-q:a', '4', f'{out}/{name}.ogg'], check=True)


BLADE = {'box_cutter', 'sashimi', 'cleaver', 'machete', 'sickle'}
for wid in ([a for a in sys.argv[1:] if a in SP.W] or list(SP.W)):
    s = SP.get(wid); L = s['cd'] / 20; Rr = s['rcd'] / 20
    if wid in BLADE:
        br = {'box_cutter': 0.8, 'sashimi': 0.75, 'cleaver': 0.55, 'machete': 0.6, 'sickle': 0.7}[wid]
        if wid == 'box_cutter': save(wid, 'draw', mix((0, cloth(0.2, 0.3)), (0.12, clicks([0, 0.06, 0.12, 0.18], 0.7)), dur=0.5))
        else: save(wid, 'draw', mix((0, cloth(0.25, 0.3)), (0.1, scrape(0.35, True, 0.55)), (0.38, ring(0.5, gain=0.3)), dur=0.9))
        save(wid, 'putaway', mix((0, scrape(0.3, False, 0.45)), (0.2, cloth(0.3, 0.3)), dur=0.55))
        save(wid, 'swing_1', whoosh(max(0.3, L * 0.8), 0.45, br, gain=0.85))
        save(wid, 'swing_2', whoosh(max(0.3, L * 0.8), 0.4, br * 0.9, gain=0.85))
        save(wid, 'heavy', mix((0, whoosh(max(0.45, Rr * 0.6), 0.5, br * 0.85, body=0.2 if wid in ('cleaver', 'machete') else 0, gain=1.0)), dur=max(0.5, Rr * 0.6)))
        save(wid, 'turn', mix((0, cloth(0.3, 0.3)), (0.1, ring(0.4, (2400, 3800), 0.18, 9)), dur=0.6))
    elif wid in ('claw_hammer', 'pipe_wrench', 'sledgehammer', 'frying_pan'):
        heavy_ = {'claw_hammer': 0.15, 'pipe_wrench': 0.35, 'sledgehammer': 0.8, 'frying_pan': 0.25}[wid]
        clank = (lambda: bong(0.35)) if wid == 'frying_pan' else (lambda: knock((140, 320, 680) if wid != 'claw_hammer' else (300, 720, 1300), 0.5, 0.6))
        save(wid, 'draw', mix((0, cloth(0.3, 0.35)), (0.25, clank()), dur=0.9 if wid == 'frying_pan' else 0.6))
        save(wid, 'putaway', mix((0, cloth(0.35, 0.35)), (0.15, whoosh(0.3, 0.4, 0.2, gain=0.3)), dur=0.55))
        save(wid, 'swing_1', whoosh(max(0.35, L * 0.75), 0.45, 0.3 - 0.15 * heavy_, body=heavy_, gain=0.9))
        save(wid, 'swing_2', whoosh(max(0.35, L * 0.75), 0.42, 0.28 - 0.15 * heavy_, body=heavy_, gain=0.9))
        save(wid, 'heavy', whoosh(max(0.5, Rr * 0.6), 0.55, 0.25 - 0.1 * heavy_, body=heavy_ + 0.2, gain=1.0))
        save(wid, 'turn', mix((0, cloth(0.3, 0.3)), (0.15, clank()), dur=0.9 if wid == 'frying_pan' else 0.6))
        if wid == 'frying_pan': save(wid, 'bong', bong(0.9))
    elif wid == 'boxing_gloves':
        save(wid, 'draw', mix((0, leather(0.3, 0.4)), (0.1, cloth(0.3, 0.3)), dur=0.5))
        save(wid, 'putaway', mix((0, leather(0.3, 0.35)), dur=0.4))
        save(wid, 'swing_1', mix((0, whoosh(0.25, 0.5, 0.25, gain=0.7)), (0.0, leather(0.12, 0.2)), dur=0.3))
        save(wid, 'swing_2', mix((0, whoosh(0.25, 0.5, 0.22, gain=0.75)), (0.0, leather(0.12, 0.2)), dur=0.3))
        save(wid, 'heavy', mix((0, whoosh(0.45, 0.55, 0.22, body=0.15, gain=0.9)), (0.0, leather(0.2, 0.25)), dur=0.5))
        save(wid, 'tap', mix((0, thump(0.8, 110)), (0, leather(0.08, 0.3)), dur=0.3))
        save(wid, 'turn', leather(0.4, 0.4))
    else:   # 쇠스랑 · 나무 창
        save(wid, 'draw', mix((0, wood_rattle(0.6, 0.45)), (0.1, whoosh(0.5, 0.5, 0.15, gain=0.3)), dur=0.8))
        save(wid, 'putaway', mix((0, whoosh(0.5, 0.5, 0.15, gain=0.3)), (0.3, wood_rattle(0.4, 0.4)), dur=0.8))
        save(wid, 'swing_1', whoosh(max(0.35, L * 0.75), 0.5, 0.3, gain=0.85))
        save(wid, 'swing_2', whoosh(max(0.35, L * 0.75), 0.5, 0.28, gain=0.85))
        save(wid, 'heavy', whoosh(max(0.5, Rr * 0.6), 0.55, 0.3, body=0.1, gain=1.0))
        save(wid, 'turn', wood_rattle(0.5, 0.4))
        if wid == 'pitchfork': save(wid, 'turn', mix((0, wood_rattle(0.5, 0.4)), (0.2, ring(0.4, (1500, 2400), 0.15, 10)), dur=0.7))
        if wid == 'wood_spear':
            save(wid, 'ready', mix((0, wood_rattle(0.3, 0.35)), (0.05, cloth(0.4, 0.3)), dur=0.5))
            save(wid, 'throw', whoosh(0.7, 0.35, 0.35, body=0.1, gain=1.0))
            save(wid, 'hit', mix((0, knock((210, 460, 900), 0.9, 0.8, 0.3)), (0.0, thump(0.5, 140)), dur=0.4))
    print(wid, sorted(os.listdir(f'{BASE}/{wid}')))
