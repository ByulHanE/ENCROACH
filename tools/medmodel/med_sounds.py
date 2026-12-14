"""잠식 의료품 6종 소리 (요구 #304 ⑤) — 잠식이 직접 합성 (다른 게임 · 모드 소리 안 씀).
재료별 소리: 비닐 포장(바스락 · 찢김) · 거즈/붕대 천(스침 · 감김) · 나일론 띠(당김 · 미끄럼) · 플라스틱(딸깍 · 뚜껑) ·
지혈 과립(밀대 마찰 + 사르르 흐름) · 찍찍이(찌익) · 폼+알루미늄 부목(사각 · 휘는 소리) · 천 위 두드림(툭).
결과: 총기 팩 tacz_sounds/consumable/<id>/<이름>.ogg → 동작에서 'encroach_gun:consumable/<id>/<이름>'."""
import os, sys, subprocess, wave
import numpy as np
from scipy.signal import lfilter
SR = 44100
BASE = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun/tacz_sounds/consumable'
rng = np.random.default_rng(304)


def lp(x, a):                                              # 한 극 저역 통과 (a 가 시간에 따라 바뀌면 고리)
    if np.ndim(a) == 0: return lfilter([a], [1, a - 1], x)
    y = np.empty_like(x); s = 0.0
    for i in range(len(x)): s += a[i] * (x[i] - s); y[i] = s
    return y
def hp(x, a): return x - lp(x, a)
def bp(x, lo, hi): return hp(lp(x, hi), lo)
def nrm(y, g): return g * y / (np.abs(y).max() + 1e-9)
def N(d): return int(SR * d)
def env(n, att, dec=2.0):
    t = np.linspace(0, 1, n); return np.minimum(1, t / max(att, 1e-4)) * (1 - t) ** dec


def mix(*parts, dur):
    out = np.zeros(N(dur))
    for off, sig in parts:
        i = N(off); m = min(len(sig), len(out) - i)
        if m > 0: out[i:i + m] += sig[:m]
    return out


def crinkle(dur, dens=180, gain=0.5, bright=0.55):          # 비닐 바스락: 짧은 딸깍들이 몰렸다 흩어짐
    n = N(dur); y = np.zeros(n); k = int(dens * dur)
    w = np.hanning(n) ** 0.6
    for _ in range(k):
        s = int(rng.uniform(0, 1) * (n - 400)); L = rng.integers(40, 400)
        if rng.uniform() > w[s] + 0.15: continue
        y[s:s + L] += rng.standard_normal(L) * np.exp(-np.arange(L) / (L * 0.25)) * rng.uniform(0.2, 1)
    return nrm(bp(y, 0.12, bright + 0.3), gain)


def rip(dur, gain=0.7):                                    # 찢김: 점점 빨라지는 거친 끊김 + 밝은 잡음
    n = N(dur); t = np.arange(n) / SR
    rate = 60 + 500 * (t / dur); ph = np.cumsum(rate / SR)
    am = (np.sin(2 * np.pi * ph) > 0.2).astype(float) * rng.uniform(0.5, 1, n)
    y = bp(rng.standard_normal(n), 0.08, 0.7) * lp(am, 0.3) * env(n, 0.1, 1.0)
    return nrm(y, gain)


def cloth(dur, gain=0.45, bright=0.12, swell=0.5):        # 천 스침: 어두운 잡음, 가운데서 커짐
    n = N(dur); t = np.linspace(0, 1, n)
    e = np.exp(-((t - swell) / 0.28) ** 2)
    y = bp(rng.standard_normal(n), 0.01, bright) * (0.15 + e) * env(n, 0.05, 0.8)
    y += 0.25 * crinkle(dur, 60, 1.0, 0.25)
    return nrm(y, gain)


def nylon(dur, gain=0.55, up=True):                        # 나일론 띠 당김: 지익 — 마찰 결이 있는 중역
    n = N(dur); t = np.arange(n) / SR
    f = np.linspace(90, 220, n) if up else np.full(n, 140.0)
    grain = (np.sin(2 * np.pi * np.cumsum(f) / SR) > 0.6).astype(float)
    y = bp(rng.standard_normal(n), 0.04, 0.4) * (0.35 + lp(grain, 0.2)) * env(n, 0.12, 0.7)
    return nrm(y, gain)


def click(gain=0.6, f=(2400, 3700, 5200), dec=90, body=(650,)):     # 플라스틱 딸깍
    n = N(0.12); t = np.arange(n) / SR; y = np.zeros(n)
    for i, fr in enumerate(f): y += np.sin(2 * np.pi * fr * t) * np.exp(-t * (dec + 30 * i)) / (1 + i)
    for fr in body: y += 0.6 * np.sin(2 * np.pi * fr * t) * np.exp(-t * 60)
    y += 0.8 * hp(rng.standard_normal(n), 0.3) * np.exp(-t * 900)
    return nrm(y, gain)


def thud(gain=0.55, f=95, dec=30, soft=0.3):              # 천 위 툭 (손바닥)
    n = N(0.22); t = np.arange(n) / SR
    y = np.sin(2 * np.pi * f * t * (1 - 0.3 * t)) * np.exp(-t * dec) + soft * lp(rng.standard_normal(n), 0.08) * np.exp(-t * 60)
    return nrm(y, gain)


def creak(dur, gain=0.4, f0=180, f1=120, rough=0.6):      # 휘어지는 삐걱 (막대 비틀기 · 부목 굽힘)
    n = N(dur); f = np.linspace(f0, f1, n) * (1 + 0.04 * rng.standard_normal(n).cumsum() / np.sqrt(n))
    ph = np.cumsum(f) / SR; pulses = (np.mod(ph, 1) < 0.08).astype(float)
    y = lp(pulses * rng.uniform(0.5, 1, n), 0.25) + rough * bp(rng.standard_normal(n), 0.05, 0.3) * 0.3
    return nrm(y * env(n, 0.15, 0.6), gain)


def grains(dur, gain=0.35):                                # 지혈 과립이 밀려 나옴: 고운 사르르
    n = N(dur); y = np.zeros(n)
    for _ in range(int(900 * dur)):
        s = rng.integers(0, n - 60); y[s:s + 30] += rng.standard_normal(30) * rng.uniform(0.1, 1)
    return nrm(bp(y, 0.2, 0.8) * env(n, 0.2, 0.8), gain)


def velcro(dur, gain=0.75):                                # 찍찍이 뜯기: 촘촘한 거친 딸깍
    n = N(dur); y = np.zeros(n); t = np.arange(n) / SR
    rate = 900 * (1 - 0.4 * t / dur)
    k = 0.0
    while k < n - 80:
        L = rng.integers(20, 80); y[int(k):int(k) + L] += rng.standard_normal(L) * rng.uniform(0.3, 1) * np.exp(-np.arange(L) / 15)
        k += SR / rate[int(k)] * rng.uniform(0.5, 1.5)
    return nrm(bp(y, 0.05, 0.85) * env(n, 0.04, 0.5), gain)


def foam(dur, gain=0.4):                                   # 폼 패드 스침 (말랑하고 어두움)
    n = N(dur); y = bp(rng.standard_normal(n), 0.006, 0.06) * env(n, 0.2, 0.9)
    return nrm(y + 0.2 * crinkle(dur, 40, 1, 0.2), gain)


def metal_bend(dur, gain=0.45):                            # 얇은 알루미늄 판 휘는 소리 (둔한 울림 + 결)
    n = N(dur); t = np.arange(n) / SR
    y = creak(dur, 1.0, 260, 200, 0.3) + 0.5 * np.sin(2 * np.pi * 410 * t) * np.exp(-t * 7) * (rng.standard_normal(n) * 0.2 + 1)
    y += 0.3 * np.sin(2 * np.pi * 1130 * t) * np.exp(-t * 11)
    return nrm(y * env(n, 0.1, 0.8) + 0.4 * foam(dur, 0.5), gain)


def swish(dur, gain=0.3):                                  # 손 움직임 바람
    n = N(dur); t = np.linspace(0, 1, n); k = np.exp(-((t - 0.45) / 0.22) ** 2)
    return nrm(lp(rng.standard_normal(n), 0.03 + 0.12 * k) * (0.1 + k), gain)


def save(item, name, y):
    out = f'{BASE}/{item}'; os.makedirs(out, exist_ok=True)
    y = np.clip(y / max(1.0, np.abs(y).max() / 0.95), -1, 1)
    fade = min(len(y), 300); y[-fade:] *= np.linspace(1, 0, fade)
    w = f'/tmp/med6/snd_{item}_{name}.wav'
    with wave.open(w, 'wb') as f: f.setnchannels(1); f.setsampwidth(2); f.setframerate(SR); f.writeframes((y * 32767).astype(np.int16).tobytes())
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', w, '-c:a', 'libvorbis', '-q:a', '4', f'{out}/{name}.ogg'], check=True)


def bandage(item, army):
    pkg = 0.55 if not army else 0.45                                       # 군용은 두꺼운 포장 → 더 어두움
    save(item, 'draw', mix((0, swish(0.35, 0.3)), (0.05, crinkle(0.45, 160, 0.5, pkg)), dur=0.55))
    save(item, 'putaway', mix((0, crinkle(0.4, 140, 0.45, pkg)), (0.1, swish(0.3, 0.3)), dur=0.5))
    save(item, 'grab', crinkle(0.3, 220, 0.55, pkg))
    save(item, 'tear', mix((0, crinkle(0.25, 260, 0.4, pkg)), (0.12, rip(0.38 if not army else 0.5, 0.8)), dur=0.7))
    save(item, 'pull', mix((0, cloth(0.35, 0.45, 0.15)), (0.0, crinkle(0.3, 120, 0.3, pkg)), dur=0.4))
    for k in (1, 2, 3):
        save(item, f'wrap{k}', mix((0, cloth(0.42 + 0.04 * k, 0.5, 0.1 + 0.02 * k, 0.4 + 0.1 * k)), (0.05, swish(0.3, 0.2)), dur=0.5))
    if army:
        save(item, 'pad', mix((0, thud(0.45, 110, 35)), (0.0, cloth(0.25, 0.35, 0.1)), dur=0.3))
        save(item, 'hook', mix((0, cloth(0.2, 0.35, 0.12)), (0.12, click(0.5, (1800, 2900), 120, (420,))), dur=0.3))
    else:
        save(item, 'tuck', mix((0, cloth(0.3, 0.45, 0.08)), (0.18, thud(0.35, 120, 40)), dur=0.4))


def tourniquet():
    i = 'tourniquet'
    save(i, 'draw', mix((0, swish(0.35, 0.3)), (0.05, nylon(0.3, 0.3, False)), (0.25, click(0.3, (1500, 2600), 140, (380,))), dur=0.5))
    save(i, 'putaway', mix((0, nylon(0.35, 0.35, False)), (0.1, swish(0.3, 0.3)), dur=0.5))
    save(i, 'grab', mix((0, nylon(0.18, 0.35, False)), (0.05, click(0.25, (1400, 2300), 150, (350,))), dur=0.25))
    save(i, 'slide', nylon(0.5, 0.5, False))
    save(i, 'strap_pull', mix((0, nylon(0.55, 0.8, True)), (0.45, thud(0.25, 140, 45)), dur=0.65))
    for k, (a, b) in enumerate(((190, 150), (175, 135), (160, 120)), 1):
        save(i, f'twist{k}', mix((0, creak(0.4, 0.55, a, b)), (0.0, nylon(0.35, 0.25, True)), dur=0.45))
    save(i, 'clip', mix((0, nylon(0.12, 0.2, False)), (0.08, click(0.75, (2200, 3400, 4800), 110, (520,))), dur=0.25))
    save(i, 'pat', mix((0, thud(0.5, 100, 32)), (0.0, nylon(0.1, 0.15, False)), dur=0.25))


def hemostatic():
    i = 'hemostatic'
    save(i, 'draw', mix((0, swish(0.35, 0.3)), (0.12, click(0.25, (1700, 2900), 160, (480,))), dur=0.45))
    save(i, 'putaway', mix((0, swish(0.35, 0.3)), (0.22, click(0.25, (1600, 2700), 160, (450,))), dur=0.45))
    save(i, 'cap_off', mix((0, click(0.35, (2600, 4000), 140, (300,))), (0.06, thud(0.4, 260, 55, 0.6)), dur=0.3))   # 뽁
    save(i, 'cap_on', click(0.6, (2300, 3600, 5000), 100, (560,)))
    for k in (1, 2):
        save(i, f'push{k}', mix((0, creak(0.32, 0.3, 420, 380, 0.2)), (0.04, grains(0.45, 0.45)), (0.36, click(0.2, (1500,), 200, (300,))), dur=0.55))


def splint():
    i = 'splint'
    save(i, 'draw', mix((0, swish(0.35, 0.3)), (0.08, foam(0.3, 0.35)), dur=0.45))
    save(i, 'putaway', mix((0, foam(0.35, 0.35)), (0.1, swish(0.3, 0.3)), dur=0.45))
    save(i, 'grab', mix((0, foam(0.2, 0.35)), (0.05, thud(0.3, 160, 50)), dur=0.25))
    save(i, 'unfold', mix((0, creak(0.4, 0.35, 140, 110, 0.4)), (0.05, foam(0.4, 0.3)), (0.36, thud(0.4, 130, 40)), dur=0.55))
    save(i, 'place', mix((0, thud(0.55, 90, 28)), (0.0, foam(0.25, 0.3)), dur=0.3))
    save(i, 'fold', mix((0, creak(0.35, 0.3, 120, 150, 0.4)), (0.3, thud(0.35, 120, 40)), dur=0.45))
    save(i, 'strap', mix((0, cloth(0.45, 0.45, 0.12)), (0.05, swish(0.3, 0.2)), dur=0.5))
    save(i, 'velcro', mix((0, velcro(0.5, 0.75)), (0.48, thud(0.3, 120, 45)), dur=0.65))
    save(i, 'pat', thud(0.5, 95, 30))


def alu():
    i = 'alu_splint'
    save(i, 'draw', mix((0, swish(0.35, 0.3)), (0.08, foam(0.35, 0.35)), dur=0.45))
    save(i, 'putaway', mix((0, foam(0.35, 0.35)), (0.1, swish(0.3, 0.3)), dur=0.45))
    save(i, 'grab', mix((0, foam(0.2, 0.3)), (0.04, metal_bend(0.18, 0.2)), dur=0.25))
    save(i, 'unroll', mix((0, metal_bend(0.7, 0.45)), (0.0, foam(0.7, 0.35)), dur=0.75))
    save(i, 'bend', metal_bend(0.5, 0.55))
    save(i, 'press', mix((0, thud(0.4, 110, 35)), (0.02, metal_bend(0.25, 0.2)), dur=0.3))


if __name__ == '__main__':
    os.makedirs('/tmp/med6', exist_ok=True)
    bandage('aseptic_bandage', False); bandage('army_bandage', True); tourniquet(); hemostatic(); splint(); alu()
    for d in sorted(os.listdir(BASE)): print(d, sorted(os.listdir(f'{BASE}/{d}')))
