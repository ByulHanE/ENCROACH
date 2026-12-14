"""반려견 효과음 합성 (바닐라 늑대 소리를 쓰지 않음): 짖기 · 으르렁 · 낑낑 · 헥헥 · 깨갱 · 죽음 → sounds/dog/*.ogg + sounds.json
python3 tools/dog_sfx.py"""
import numpy as np, subprocess, json
from scipy.signal import butter, sosfilt
from scipy.io import wavfile
SR = 44100
OUT = "/home/claude/encroach/src/main/resources/assets/encroach/sounds/dog"
SJ = "/home/claude/encroach/src/main/resources/assets/encroach/sounds.json"
def T(d): return np.arange(int(SR * d)) / SR
def flt(x, kind, f, o=2): return sosfilt(butter(o, f, btype=kind, fs=SR, output="sos"), x)
def formant(x, f, q=6):
    bw = f / q
    return sosfilt(butter(2, [max(30, f - bw), f + bw], btype="band", fs=SR, output="sos"), x)
def voice(f0, rng, rough=0.0):
    """성대 울림: 맥동파(배음 많음) + 거칠기(주기 흔들림)"""
    jit = 1 + rough * flt(rng.standard_normal(len(f0)), "low", 60) * 0.08
    ph = np.cumsum(f0 * jit) / SR
    saw = 2 * (ph % 1) - 1
    return np.tanh(3 * saw) * 0.6 + np.sin(2 * np.pi * ph) * 0.4
def mouth(src, F, gains):
    return sum(formant(src, f) * g for f, g in zip(F, gains))
def save(name, x, peak=0.9):
    x = flt(x, "high", 70)
    x = x / (np.max(np.abs(x)) + 1e-9) * peak
    wavfile.write("/tmp/_d.wav", SR, (x * 32767).astype(np.int16))
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", "/tmp/_d.wav", "-c:a", "libvorbis", "-q:a", "6", f"{OUT}/{name}.ogg"], check=True)

def bark(rng, v):       # '웡!': 빠르게 올라갔다 떨어지는 짧은 울림 + 입 벌림(포먼트 이동) + 숨
    d = 0.32; x = T(d); n = len(x)
    f0 = 360 + 260 * np.exp(-((x - 0.03) / 0.035) ** 2) - 120 * np.clip((x - 0.06) / 0.2, 0, 1) + rng.uniform(-30, 30)
    src = voice(f0, rng, rough=1.5)
    e = np.clip(x / 0.008, 0, 1) * np.exp(-np.clip(x - 0.05, 0, None) / 0.06)
    open_ = np.clip(x / 0.04, 0, 1)
    s = mouth(src, [650 + 300 * open_.mean(), 1450, 2600], [1.0, 0.6, 0.25]) * e
    s += flt(rng.standard_normal(n), "band" if False else "high", 1800) * e * 0.12
    return s
def growl(rng, v):      # 낮은 떨림 + 30Hz 그르릉
    d = 1.1; x = T(d); n = len(x)
    f0 = 95 + 10 * np.sin(2 * np.pi * 0.7 * x) + rng.uniform(-8, 8)
    src = voice(f0, rng, rough=4.0)
    am = 0.55 + 0.45 * np.abs(np.sin(2 * np.pi * rng.uniform(26, 34) * x))
    e = np.clip(x / 0.12, 0, 1) * np.clip((d - x) / 0.25, 0, 1)
    s = mouth(src, [420, 1100, 2300], [1.0, 0.5, 0.2]) * am * e
    s += flt(rng.standard_normal(n), "low", 900) * am * e * 0.25
    return s
def whine(rng, v):      # 코로 우는 높은 소리: 올라갔다 내려감
    d = 0.75; x = T(d)
    f0 = 900 + 380 * np.sin(np.pi * x / d) ** 1.5 + 40 * np.sin(2 * np.pi * 7 * x) + rng.uniform(-60, 60)
    s = np.sin(2 * np.pi * np.cumsum(f0) / SR) + 0.25 * np.sin(4 * np.pi * np.cumsum(f0) / SR)
    e = np.sin(np.pi * x / d) ** 1.2
    return flt(s * e, "low", 3500) * 0.8
def pant(rng, v):       # 헥헥 (숨 4번)
    d = 1.0; x = T(d); n = len(x); s = np.zeros(n)
    for k in range(4):
        t0 = 0.05 + k * 0.23; L = 0.13; i = int(t0 * SR); m = int(L * SR)
        tt = np.arange(m) / SR
        br = formant(rng.standard_normal(m), 1300 if k % 2 == 0 else 1000, 3) * np.sin(np.pi * tt / L) ** 2
        s[i:i + m] += br * (1.0 if k % 2 == 0 else 0.7)
    return s
def hurt(rng, v):       # 깨갱: 높은 소리가 확 떨어짐
    d = 0.35; x = T(d)
    f0 = 1300 * np.exp(-x / 0.18) + 500 + rng.uniform(-80, 80)
    src = voice(f0, rng, rough=1.0)
    e = np.clip(x / 0.005, 0, 1) * np.exp(-x / 0.12)
    return mouth(src, [900, 2000, 3100], [1.0, 0.7, 0.3]) * e
def death(rng, v):      # 길게 낑낑거리다 잦아듦
    d = 1.4; x = T(d)
    f0 = 800 * np.exp(-x / 0.9) + 260 + 25 * np.sin(2 * np.pi * 5 * x)
    src = voice(f0, rng, rough=2.0)
    e = np.clip(x / 0.03, 0, 1) * np.exp(-x / 0.6)
    return mouth(src, [700, 1600], [1.0, 0.5]) * e

S = json.load(open(SJ, encoding="utf-8"))
for key, n, fn, dist in (("bark", 4, bark, 32), ("growl", 3, growl, 16), ("whine", 3, whine, 16), ("pant", 2, pant, 10), ("hurt", 3, hurt, 16), ("death", 2, death, 16)):
    names = []
    for v in range(n):
        rng = np.random.default_rng(500 + v * 17 + len(key))
        save(f"{key}{v}", fn(rng, v)); names.append(f"encroach:dog/{key}{v}")
    S[f"dog.{key}"] = {"subtitle": f"subtitles.encroach.dog.{key}", "sounds": [{"name": nm, "attenuation_distance": dist} for nm in names]}
json.dump(S, open(SJ, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("ok")
