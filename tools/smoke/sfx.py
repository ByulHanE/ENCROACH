"""담배 효과음 합성 → sounds/smoke/*.ogg + sounds.json (smoke.*)
갑 바스락 · 한 개비 뽑기 · 라이터 뚜껑 열기/닫기 · 부싯돌 켜기 · 성냥 긋기 · 성냥 털기 · 들이마심 · 내뿜음 · 튕기기 · 꽁초 떨어짐
python3 tools/smoke/sfx.py"""
import numpy as np, subprocess, json, os
from scipy.signal import butter, sosfilt
from scipy.io import wavfile
SR = 44100
OUT = "/home/claude/encroach/src/main/resources/assets/encroach/sounds/smoke"
SJ = "/home/claude/encroach/src/main/resources/assets/encroach/sounds.json"
os.makedirs(OUT, exist_ok=True)
def T(d): return np.arange(int(SR * d)) / SR
def flt(x, kind, f, o=2): return sosfilt(butter(o, f, btype=kind, fs=SR, output="sos"), x)
def env(x, a, d): return np.clip(x / max(a, 1e-4), 0, 1) * np.exp(-np.clip(x - a, 0, None) / d)
def save(name, x, peak=0.85):
    x = flt(x, "high", 60)
    x = x / (np.max(np.abs(x)) + 1e-9) * peak
    wavfile.write("/tmp/_s.wav", SR, (x * 32767).astype(np.int16))
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", "/tmp/_s.wav", "-c:a", "libvorbis", "-q:a", "6", f"{OUT}/{name}.ogg"], check=True)

def crinkle(rng, d, n):        # 셀로판 · 종이 바스락: 짧은 딸깍 잡음 알갱이 여러 개
    x = T(d); s = np.zeros(len(x))
    for _ in range(n):
        t0 = rng.uniform(0, d - 0.03); i = int(t0 * SR); L = int(rng.uniform(0.004, 0.02) * SR)
        g = rng.standard_normal(L) * np.exp(-np.arange(L) / (L / 3)) * rng.uniform(0.3, 1)
        s[i:i + L] += g
    return flt(flt(s, "high", 2200), "low", 11000) * env(x, 0.02, d / 2)

def rustle(rng, v): return crinkle(rng, 0.35, 40)
def pull(rng, v):            # 종이끼리 스치며 쓱 빠지는 소리
    x = T(0.3); n = rng.standard_normal(len(x))
    sweep = flt(n, "band", [1500, 4500]) * np.sin(np.pi * np.clip(x / 0.25, 0, 1)) ** 2
    return sweep + crinkle(rng, 0.3, 8) * 0.3
def click(rng, f, d=0.05):  # 금속 딸깍 (짧은 공명 두 개)
    x = T(d)
    return (np.sin(2 * np.pi * f * x) + 0.6 * np.sin(2 * np.pi * f * 1.73 * x)) * np.exp(-x / 0.008) + flt(rng.standard_normal(len(x)), "high", 3000) * np.exp(-x / 0.003)
def lid_open(rng, v):        # 경첩이 딸깍 열리며 울리는 금속음
    x = T(0.35); s = np.zeros(len(x)); c = click(rng, 3200 + v * 150, 0.3); s[:len(c)] += c
    s += np.sin(2 * np.pi * 5200 * x) * np.exp(-x / 0.12) * 0.25
    return s
def lid_close(rng, v):
    x = T(0.2); s = np.zeros(len(x)); c = click(rng, 2400, 0.15); s[int(0.01 * SR):int(0.01 * SR) + len(c)] += c * 1.2
    return s
def strike(rng, v):          # 부싯돌 바퀴 드르륵 → 불꽃 '화'
    x = T(0.7); s = np.zeros(len(x))
    for k in range(7):
        i = int((0.01 + k * 0.012) * SR); c = click(rng, 6000 + rng.uniform(-800, 800), 0.01); s[i:i + len(c)] += c * 0.5
    fl = flt(rng.standard_normal(len(x)), "band", [300, 1800]) * env(np.clip(x - 0.1, 0, None), 0.03, 0.5) * (x > 0.1)
    return s + fl * 0.6
def match(rng, v):           # 성냥 긁기 → 확 타오름 → 잔불
    x = T(0.9); n = rng.standard_normal(len(x))
    scr = flt(n, "band", [2500, 8000]) * env(x, 0.02, 0.06)
    flare = flt(n, "band", [200, 2500]) * env(np.clip(x - 0.08, 0, None), 0.02, 0.18) * (x > 0.08)
    burn = flt(n, "low", 900) * 0.25 * np.exp(-x / 0.5)
    pops = crinkle(rng, 0.9, 5) * 0.3
    return scr * 1.2 + flare + burn + pops
def scrape(rng, v):          # 헛긋기: 긁기만 하고 불이 안 붙음 (작은 불똥 딱)
    x = T(0.35); n = rng.standard_normal(len(x))
    scr = flt(n, "band", [2200, 7500]) * env(x, 0.015, 0.07) * 1.2
    spark = flt(n, "high", 5000) * np.exp(-np.clip(x - 0.06, 0, None) / 0.01) * (x > 0.06) * 0.6
    return scr + spark + crinkle(rng, 0.35, 3) * 0.2
def shake(rng, v):           # 성냥을 털어 끄는 휙휙
    x = T(0.4); n = rng.standard_normal(len(x))
    w = np.sin(np.pi * np.clip(x / 0.15, 0, 1)) ** 2 + np.sin(np.pi * np.clip((x - 0.18) / 0.15, 0, 1)) ** 2
    return flt(n, "band", [300, 1500]) * w
def inhale(rng, v):          # 숨 들이마심 + 종이 타들어가는 지직
    d = 1.0; x = T(d); n = rng.standard_normal(len(x))
    br = flt(n, "band", [500, 3500]) * np.sin(np.pi * np.clip(x / d, 0, 1)) ** 1.5 * 0.7
    sizzle = crinkle(rng, d, 60) * 0.5 * np.sin(np.pi * x / d)
    return br + sizzle
def exhale(rng, v):          # 천천히 후~ 내뿜음
    d = 1.5 + v * 0.2; x = T(d); n = rng.standard_normal(len(x))
    return flt(n, "band", [250, 2200]) * env(x, 0.12, 0.6) * (1 + 0.15 * np.sin(2 * np.pi * 3 * x))
def flick(rng, v):           # 손가락 튕김 딱 + 휙
    x = T(0.3); n = rng.standard_normal(len(x))
    return flt(n, "high", 1500) * np.exp(-x / 0.006) * 1.5 + flt(n, "band", [400, 2000]) * np.sin(np.pi * np.clip((x - 0.02) / 0.2, 0, 1)) ** 2 * 0.4
def land(rng, v):            # 꽁초가 바닥에 톡 + 작은 치익
    x = T(0.35); n = rng.standard_normal(len(x))
    tap = flt(n, "band", [800, 4000]) * np.exp(-x / 0.008)
    hiss = flt(n, "high", 3500) * env(np.clip(x - 0.01, 0, None), 0.01, 0.1) * 0.35
    return tap + hiss

S = json.load(open(SJ, encoding="utf-8"))
for key, n, fn, dist in (("rustle", 2, rustle, 6), ("pull", 2, pull, 6), ("lid_open", 2, lid_open, 8), ("lid_close", 1, lid_close, 8),
                         ("strike", 2, strike, 8), ("match", 2, match, 8), ("scrape", 3, scrape, 6), ("shake", 1, shake, 6), ("inhale", 2, inhale, 6),
                         ("exhale", 3, exhale, 8), ("flick", 1, flick, 8), ("land", 2, land, 6)):
    names = []
    for v in range(n):
        rng = np.random.default_rng(900 + v * 13 + len(key))
        save(f"{key}{v}", fn(rng, v)); names.append(f"encroach:smoke/{key}{v}")
    S[f"smoke.{key}"] = {"subtitle": f"subtitles.encroach.smoke.{key}", "sounds": [{"name": nm, "attenuation_distance": dist} for nm in names]}
json.dump(S, open(SJ, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("ok")
