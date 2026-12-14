"""개 호루라기 소리 (짧게 두 번 + 길게 한 번, 날카로운 고음 + 숨소리) → sounds/dog/whistle.ogg · sounds.json dog.whistle"""
import numpy as np, json, subprocess
from scipy.signal import butter, sosfilt
from scipy.io import wavfile
SR = 44100
OUT = "/home/claude/encroach/src/main/resources/assets/encroach/sounds/dog"
SJ = "/home/claude/encroach/src/main/resources/assets/encroach/sounds.json"
def tone(d, f0, f1, rng):
    t = np.arange(int(SR * d)) / SR
    f = f0 + (f1 - f0) * t / d + 40 * np.sin(2 * np.pi * 7 * t)
    ph = np.cumsum(f) / SR
    e = np.clip(t / 0.02, 0, 1) * np.clip((d - t) / 0.05, 0, 1)
    breath = sosfilt(butter(2, [2000, 6000], btype="band", fs=SR, output="sos"), rng.standard_normal(len(t))) * 0.12
    return (np.sin(2 * np.pi * ph) + 0.25 * np.sin(4 * np.pi * ph) + breath) * e
rng = np.random.default_rng(7)
gap = np.zeros(int(SR * 0.07))
x = np.concatenate([tone(0.13, 2900, 3100, rng), gap, tone(0.13, 2900, 3100, rng), gap, tone(0.6, 2700, 3300, rng)])
x = x / np.max(np.abs(x)) * 0.85
wavfile.write("/tmp/_w.wav", SR, (x * 32767).astype(np.int16))
subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", "/tmp/_w.wav", "-c:a", "libvorbis", "-q:a", "6", f"{OUT}/whistle.ogg"], check=True)
S = json.load(open(SJ, encoding="utf-8"))
S["dog.whistle"] = {"subtitle": "subtitles.encroach.dog.whistle", "sounds": [{"name": "encroach:dog/whistle", "attenuation_distance": 96}]}
json.dump(S, open(SJ, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("ok")
