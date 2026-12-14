"""정신력 효과음 합성 (요구 #179) → sounds/sanity/*.ogg + sounds.json (sanity.*)
(심장은 #180 부터 부정맥과 같은 바닐라 워든 심장 소리) 속삭임(알아들을 수 없는 숨소리 말) · 귀울림(높은 삐-) · 비명 효과(환각이 닿을 때: 긁는 현 + 낮은 쿵)
python3 tools/sanity/sfx.py"""
import numpy as np, subprocess, json, os
from scipy.signal import butter, sosfilt
from scipy.io import wavfile
SR = 44100
OUT = "/home/claude/encroach/src/main/resources/assets/encroach/sounds/sanity"
SJ = "/home/claude/encroach/src/main/resources/assets/encroach/sounds.json"
os.makedirs(OUT, exist_ok=True)
def T(d): return np.arange(int(SR * d)) / SR
def flt(x, kind, f, o=2): return sosfilt(butter(o, f, btype=kind, fs=SR, output="sos"), x)
def env(x, a, d): return np.clip(x / max(a, 1e-4), 0, 1) * np.exp(-np.clip(x - a, 0, None) / d)
def save(name, x, peak=0.85):
    x = flt(x, "high", 30)
    x = x / (np.max(np.abs(x)) + 1e-9) * peak
    wavfile.write("/tmp/_s.wav", SR, (x * 32767).astype(np.int16))
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", "/tmp/_s.wav", "-c:a", "libvorbis", "-q:a", "6", f"{OUT}/{name}.ogg"], check=True)

def thump(t0, d, f0, amp):
    x = T(d)
    f = f0 * (1 + 0.6 * np.exp(-x / 0.02))
    s = np.sin(2 * np.pi * np.cumsum(f) / SR) * env(x, 0.006, 0.07) * amp
    return t0, s

def heartbeat(rng, v):
    out = np.zeros(int(SR * 0.62))
    for t0, s in (thump(0.0, 0.25, 52 + v * 3, 1.0), thump(0.19, 0.25, 46 + v * 3, 0.7)):
        i = int(t0 * SR); out[i:i + len(s)] += s[:len(out) - i]
    out += flt(rng.standard_normal(len(out)), "low", 120) * 0.04 * env(T(0.62), 0.01, 0.2)
    return np.tanh(out * 1.6)

def whisper(rng, v):
    d = 1.6 + rng.uniform(0, 0.6); x = T(d); s = np.zeros(len(x))
    t = 0.05
    while t < d - 0.2:                                              # 음절: 바람 소리 + 움직이는 공명 (모음 비슷)
        L = rng.uniform(0.08, 0.22); i = int(t * SR); n = int(L * SR)
        if i + n >= len(s): break
        nz = rng.standard_normal(n)
        f1, f2 = rng.uniform(500, 900), rng.uniform(1300, 2600)
        band = flt(nz, "band", [f1 * 0.8, f1 * 1.25], 2) + 0.7 * flt(nz, "band", [f2 * 0.85, f2 * 1.2], 2) + 0.25 * flt(nz, "high", 4500)
        if rng.random() < 0.35: band += 1.2 * flt(rng.standard_normal(n), "band", [3800, 7000], 2) * np.exp(-np.arange(n) / (n / 4))   # 's' 소리
        s[i:i + n] += band * np.sin(np.pi * np.arange(n) / n) ** 1.5 * rng.uniform(0.5, 1)
        t += L + rng.uniform(0.02, 0.12)
    s = s[::-1] if v % 2 else s                                     # 거꾸로 말하는 것처럼 (절반)
    return s * env(x, 0.08, d * 0.7)

def ringing(rng, v):
    d = 3.2; x = T(d)
    f = 7200 + v * 400
    s = np.sin(2 * np.pi * f * x) * (1 + 0.1 * np.sin(2 * np.pi * 3.1 * x)) + 0.3 * np.sin(2 * np.pi * f * 1.003 * x)
    return s * np.clip(x / 0.05, 0, 1) * np.exp(-x / 1.4) * 0.6

def stinger(rng, v):
    d = 1.4; x = T(d)
    s = np.zeros(len(x))
    for f in (523, 554, 740, 1046, 1108):                           # 어긋난 현 여러 줄 + 활 긁는 잡음
        vib = 1 + 0.012 * np.sin(2 * np.pi * (6 + rng.uniform(-1, 1)) * x)
        ph = 2 * np.pi * np.cumsum(f * vib * (1 + 0.04 * x)) / SR
        saw = 2 * ((ph / (2 * np.pi)) % 1) - 1
        s += saw * rng.uniform(0.5, 1)
    s = flt(s, "low", 6000) * env(x, 0.004, 0.5)
    s += flt(rng.standard_normal(len(x)), "band", [1500, 5000], 2) * env(x, 0.002, 0.15) * 2.5
    boom = np.sin(2 * np.pi * np.cumsum(40 * (1 + 2 * np.exp(-x / 0.05))) / SR) * env(x, 0.003, 0.4) * 2.2
    return np.tanh((s * 0.5 + boom) * 1.3)

SOUNDS = {"whisper": (whisper, 4, 0, 10), "ringing": (ringing, 1, 0, 16), "stinger": (stinger, 2, 0, 16)}
if __name__ == "__main__":
    sj = json.load(open(SJ, encoding="utf-8"))
    for name, (fn, n, _, dist) in SOUNDS.items():
        files = []
        for v in range(n):
            rng = np.random.default_rng(1000 + v * 17 + len(name))
            save(f"{name}{v}", fn(rng, v))
            files.append({"name": f"encroach:sanity/{name}{v}", "attenuation_distance": dist})
        sj[f"sanity.{name}"] = {"subtitle": f"subtitles.encroach.sanity.{name}", "sounds": files}
    json.dump(sj, open(SJ, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    print("ok", sorted(os.listdir(OUT)))
