"""도로 표지판 소리 — 소방도끼 소리 도구 그대로 — 잠식이 직접 합성 (다른 게임 · 모드 소리 안 씀). 휘두름(바람 소리) · 테이프 · 나무 두드림.
결과: 총기 팩 tacz_sounds/melee/wood_plank/*.ogg → 동작에서 'encroach_gun:melee/wood_plank/<이름>' 으로 부름."""
import os, sys, subprocess, wave
import numpy as np
SR = 44100
OUT = sys.argv[1] if len(sys.argv) > 1 else '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun/tacz_sounds/melee/road_sign'
os.makedirs(OUT, exist_ok=True); rng = np.random.default_rng(305)
def lp(x, a):     # 한 극 저역 통과 (a 가 시간에 따라 바뀔 수 있음)
    y = np.zeros_like(x); s = 0.0; a = np.broadcast_to(a, x.shape)
    for i in range(len(x)): s += a[i] * (x[i] - s); y[i] = s
    return y
def hp(x, a): return x - lp(x, a)
def env(n, att, dec_shape=2.0):
    t = np.linspace(0, 1, n); e = np.minimum(1, t / max(att, 1e-4)); e *= (1 - t) ** dec_shape; return e
def whoosh(dur, peak, bright=0.5, gain=0.9):
    n = int(SR * dur); t = np.arange(n) / SR; x = rng.standard_normal(n)
    # 바람 소리: 지나가는 순간(peak)에 밝고 크게, 앞뒤는 어둡고 작게
    k = np.exp(-((t - peak) / (dur * 0.18)) ** 2)
    y = lp(x, 0.02 + bright * 0.25 * k); y = hp(y, 0.004)
    y *= (0.08 + k) * env(n, 0.05, 1.2); return gain * y / (np.abs(y).max() + 1e-9)
def knock(dur=0.25, f=(190, 420, 760), gain=0.8, click=0.5):
    n = int(SR * dur); t = np.arange(n) / SR; y = np.zeros(n)
    for i, fr in enumerate(f): y += np.sin(2 * np.pi * fr * t * (1 + rng.uniform(-0.01, 0.01))) * np.exp(-t * (28 + 14 * i)) / (1 + i * 0.6)
    c = rng.standard_normal(n) * np.exp(-t * 400); y += click * lp(c, 0.35)
    return gain * y / (np.abs(y).max() + 1e-9)
def rustle(dur, gain=0.35, n_bursts=7):
    n = int(SR * dur); y = np.zeros(n)
    for _ in range(n_bursts):
        s = rng.integers(0, max(1, n - 3000)); L = rng.integers(800, 3000); b = rng.standard_normal(L) * np.hanning(L) * rng.uniform(0.3, 1)
        y[s:s + L] += hp(lp(b, 0.5), 0.08)
    return gain * y / (np.abs(y).max() + 1e-9)
def mix(*parts, dur):
    out = np.zeros(int(SR * dur))
    for off, sig in parts:
        i = int(SR * off); m = min(len(sig), len(out) - i); out[i:i + m] += sig[:m]
    return out
def save(name, y):
    y = np.clip(y / max(1.0, np.abs(y).max() / 0.95), -1, 1); w = f'/tmp/{name}.wav'
    with wave.open(w, 'wb') as f: f.setnchannels(1); f.setsampwidth(2); f.setframerate(SR); f.writeframes((y * 32767).astype(np.int16).tobytes())
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', w, '-c:a', 'libvorbis', '-q:a', '4', f'{OUT}/{name}.ogg'], check=True)
def ring(dur, f=(1320, 2210, 3100), gain=0.4, decay=9):        # 쇠 울림 (짧게)
    n = int(SR * dur); t = np.arange(n) / SR; y = np.zeros(n)
    for i, fr in enumerate(f): y += np.sin(2 * np.pi * fr * t) * np.exp(-t * (decay + 4 * i)) / (1 + i)
    return gain * y / (np.abs(y).max() + 1e-9)
def scrape(dur, gain=0.35):                                   # 쇠 긁힘
    n = int(SR * dur); x = rng.standard_normal(n); y = hp(lp(x, 0.6), 0.25) * np.hanning(n); return gain * y / (np.abs(y).max() + 1e-9)
def wobble(dur, f0=180.0, gain=0.6, rate=7.0, depth=0.18, decay=3.0):
    """얇은 알루미늄 판 떨림 '웅~웅' — 낮은 울림 + 진폭이 출렁이는 떨림 + 위 배음."""
    n = int(SR * dur); t = np.arange(n) / SR
    ph = 2 * np.pi * np.cumsum(f0 * (1 + 0.04 * np.sin(2 * np.pi * rate * 0.5 * t))) / SR
    am = (1 + depth * 4 * np.sin(2 * np.pi * rate * t)) * np.exp(-decay * t)
    y = (np.sin(ph) + 0.45 * np.sin(2.76 * ph) + 0.25 * np.sin(5.4 * ph + 1)) * am
    y[:int(0.004 * SR)] *= np.linspace(0, 1, int(0.004 * SR))
    return gain * y / (np.abs(y).max() + 1e-9)
save('sign_swing_1', mix((0, whoosh(0.7, 0.18, 0.22, 1.0)), (0.1, wobble(0.6, 150, 0.25, 9, 0.2, 4)), dur=0.75))    # 넓은 판이 공기를 미는 낮은 바람 + 판 떨림
save('sign_swing_2', mix((0, whoosh(0.68, 0.17, 0.2, 1.0)), (0.1, wobble(0.6, 140, 0.22, 9, 0.2, 4)), dur=0.72))
save('sign_swing_heavy', mix((0, whoosh(0.55, 0.14, 0.2, 1.0)), (0.0, rustle(0.25, 0.2, 3)), dur=0.6))
save('sign_wobble', mix((0, knock(0.15, (260, 610, 1150), 0.5, 0.5)), (0.0, wobble(1.1, 170, 0.7, 7, 0.22, 2.6)), dur=1.15))   # 튕김 / 쾅 뒤 떨림
save('sign_draw', mix((0, scrape(0.5, 0.35)), (0.35, whoosh(0.45, 0.14, 0.22, 0.45)), (0.7, wobble(0.6, 160, 0.3, 8, 0.2, 4)), dur=1.3))
save('sign_grip', mix((0, knock(0.15, (220, 520, 960), 0.45, 0.4)), (0.02, rustle(0.15, 0.25, 3)), dur=0.25))
save('sign_putaway', mix((0, rustle(0.4, 0.45)), (0.3, wobble(0.5, 150, 0.3, 8, 0.2, 5)), dur=0.85))
save('sign_turn', mix((0, rustle(0.35, 0.35, 4)), (0.12, wobble(0.45, 190, 0.18, 9, 0.2, 5)), dur=0.6))
print('ok', sorted(os.listdir(OUT)))
