import numpy as np
from scipy.signal import butter, lfilter, fftconvolve
import wave

SR = 48000
TOTAL = 80.0
N = int(SR * TOTAL)
rng = np.random.default_rng(42)
L = np.zeros(N); Rr = np.zeros(N)
OFF = dict(s0=0, s1=4, s2=14, s3=22, s4=34, s5=46, s6=60, s7=70)

def bp(x, lo, hi, o=2):
    b, a = butter(o, [lo / (SR / 2), hi / (SR / 2)], 'band'); return lfilter(b, a, x)
def lp(x, f, o=2):
    b, a = butter(o, f / (SR / 2), 'low'); return lfilter(b, a, x)
def hp(x, f, o=2):
    b, a = butter(o, f / (SR / 2), 'high'); return lfilter(b, a, x)
def env_exp(n, tau): return np.exp(-np.arange(n) / (tau * SR))
def tl(d): return np.arange(int(d * SR)) / SR
def add(t0, sig, g=1.0, pan=0.0):
    i = int(t0 * SR)
    if i >= N: return
    s = sig[:N - i] * g
    L[i:i + len(s)] += s * np.sqrt((1 - pan) / 2) * 1.41
    Rr[i:i + len(s)] += s * np.sqrt((1 + pan) / 2) * 1.41
def reverb(sig, dur=0.9, wet=0.35, damp=3000):
    ir = rng.normal(0, 1, int(dur * SR)) * env_exp(int(dur * SR), dur / 5)
    ir = lp(ir, damp); ir /= np.abs(ir).sum() ** 0.5 * 6
    w = fftconvolve(sig, ir)[:len(sig) + int(dur * SR)]
    out = np.zeros(len(w)); out[:len(sig)] += sig * (1 - wet); out += w * wet
    return out

# ---------------- sound makers
def step(kind='concrete', heavy=1.0):
    n = int(0.18 * SR)
    nz = rng.normal(0, 1, n)
    s = bp(nz, 250, 2500) * env_exp(n, 0.025 / heavy ** 0.3) * 0.6
    s += np.sin(2 * np.pi * 70 * tl(0.18)) * env_exp(n, 0.04) * 0.5 * heavy
    s += hp(nz, 3000) * env_exp(n, 0.008) * 0.15  # grit
    return s
def breath(dur=1.2, inhale=True, g=1.0, rough=0.0):
    t = tl(dur); n = len(t)
    e = np.sin(np.pi * t / dur) ** 2
    s = bp(rng.normal(0, 1, n), 500 if inhale else 300, 2500 if inhale else 1600) * e
    if rough: s *= 1 + rough * np.sin(2 * np.pi * 28 * t)
    return s * 0.25 * g
def beep(f=1800, d=0.06, sq=True):
    t = tl(d); s = np.sign(np.sin(2 * np.pi * f * t)) if sq else np.sin(2 * np.pi * f * t)
    e = np.minimum(1, t / 0.003) * np.minimum(1, (d - t) / 0.005)
    return lp(s, 6000) * e * 0.18
def squelch(d=0.25):
    t = tl(d); s = rng.normal(0, 1, len(t)) * np.exp(-t / 0.08)
    s = bp(s, 800, 5000) * 0.5
    s += np.sin(2 * np.pi * (1200 + 900 * t / d) * t) * np.exp(-t / 0.05) * 0.15
    return s
def radio_babble(d):
    t = tl(d); n = len(t)
    syl = np.zeros(n); pos = 0.0
    while pos < d:
        ln = rng.uniform(0.08, 0.22); a = rng.uniform(0.5, 1.0)
        i0, i1 = int(pos * SR), int(min(pos + ln, d) * SR)
        syl[i0:i1] = a * np.sin(np.linspace(0, np.pi, i1 - i0))
        pos += ln + rng.uniform(0.02, 0.12)
        if rng.random() < 0.12: pos += 0.25
    vo = np.zeros(n); f0 = 135 + 15 * np.sin(2 * np.pi * 0.7 * t)
    ph = np.cumsum(2 * np.pi * f0 / SR)
    for h in range(1, 18): vo += np.sin(ph * h) / h * (1.0 if h in (3, 4, 5, 9, 10) else 0.4)
    vo = bp(vo, 400, 2800, 3) * syl
    vo = np.tanh(vo * 4) * 0.12
    st = bp(rng.normal(0, 1, n), 1000, 6000) * 0.035
    return vo + st
def drip():
    t = tl(0.4); f = 1400 * np.exp(-t * 6) + 900
    s = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t / 0.03) * 0.2
    return reverb(s, 1.4, 0.6, 5000)
def drone(d, f=55):
    t = tl(d)
    s = np.sin(2 * np.pi * f * t) + 0.6 * np.sin(2 * np.pi * f * 1.498 * t + 1) + 0.3 * np.sin(2 * np.pi * (f * 2.01) * t)
    s *= 0.6 + 0.4 * np.sin(2 * np.pi * 0.23 * t)
    s += lp(rng.normal(0, 1, len(t)), 180) * 2
    return s * 0.05
def squish(g=1.0):
    t = tl(0.35); n = len(t)
    s = bp(rng.normal(0, 1, n), 120, 900) * np.exp(-t / 0.08)
    s *= 1 + 0.8 * np.sin(2 * np.pi * 30 * t)
    return s * 0.7 * g
def screech(d=1.3, base=320, g=1.0):
    t = tl(d); n = len(t)
    sweep = base * (1 + 1.6 * np.sin(np.pi * t / d) ** 0.7) * (1 + 0.04 * np.sin(2 * np.pi * 9 * t))
    ph = np.cumsum(2 * np.pi * sweep / SR)
    mod = np.sin(ph * 1.41) * (3 + 2 * np.sin(2 * np.pi * 3 * t))
    s = np.sin(ph + mod) + 0.5 * bp(rng.normal(0, 1, n), 500, 4000)
    s = np.tanh(s * 2.5) * np.sin(np.pi * np.clip(t / d, 0, 1)) ** 0.5
    s += lp(rng.normal(0, 1, n), 200) * 0.6 * np.exp(-t / 0.4)
    return bp(s, 120, 7000) * 0.35 * g
def growl(d=1.0, g=1.0):
    t = tl(d); n = len(t)
    f0 = 70 + 20 * np.sin(2 * np.pi * 1.3 * t)
    ph = np.cumsum(2 * np.pi * f0 / SR)
    s = np.sign(np.sin(ph)) * (0.6 + 0.4 * rng.random(n)) + bp(rng.normal(0, 1, n), 80, 900) * 1.5
    s = lp(s, 1200) * np.sin(np.pi * t / d) ** 0.6
    return np.tanh(s * 1.5) * 0.3 * g
def gunshot():
    n = int(0.5 * SR); t = tl(0.5); nz = rng.normal(0, 1, n)
    s = hp(nz, 2000) * np.exp(-t / 0.006) * 1.2
    s += lp(nz, 1500) * np.exp(-t / 0.04) * 1.5
    s += np.sin(2 * np.pi * 55 * t * (1 - t)) * np.exp(-t / 0.09) * 1.2
    s = np.tanh(s * 1.8) * 0.6
    return reverb(s, 1.6, 0.4, 4000)
def thud():
    t = tl(0.8); n = len(t)
    s = np.sin(2 * np.pi * 45 * t) * np.exp(-t / 0.15) * 1.2 + lp(rng.normal(0, 1, n), 900) * np.exp(-t / 0.05)
    s += bp(rng.normal(0, 1, n), 2000, 7000) * np.exp(-t / 0.02) * 0.4  # plastic clatter
    return np.tanh(s * 1.4) * 0.8
def static(d, g=1.0):
    n = int(d * SR); s = rng.normal(0, 1, n)
    crack = (rng.random(n) < 0.002) * rng.normal(0, 6, n)
    return (hp(s, 1500) * 0.15 + crack * 0.05) * g
def whoosh(d=0.6):
    t = tl(d); s = bp(rng.normal(0, 1, len(t)), 300, 2500) * np.sin(np.pi * t / d) ** 2
    return s * 0.35
def boom(d=4.0):
    t = tl(d); s = np.sin(2 * np.pi * (48 - 8 * t / d) * t) * np.exp(-t / 1.0)
    s += lp(rng.normal(0, 1, len(t)), 300) * np.exp(-t / 0.4) * 1.5
    s += np.sin(2 * np.pi * 96 * t) * np.exp(-t / 0.6) * 0.3
    return np.tanh(s * 1.3) * 0.5

# ---------------- ambience
wind = lp(rng.normal(0, 1, N), 380, 2)
wind *= (0.6 + 0.4 * np.sin(2 * np.pi * 0.07 * np.arange(N) / SR)) * (0.8 + 0.2 * np.sin(2 * np.pi * 0.31 * np.arange(N) / SR + 1))
tt = np.arange(N) / SR
wg = np.interp(tt, [0, 1.0, 4, 26, 28, 33, 34.5, 60.6, 61, 69, 70], [0, 0, 1, 1, 0.25, 0.25, 1, 1, 0.6, 0.6, 0])
L += wind * wg * 0.55; Rr += np.roll(wind, 900) * wg * 0.55

# ---------------- shot 0
add(0.0, static(1.2, 0.8)); add(0.9, beep(1000, 0.08)); add(1.0, beep(1500, 0.1))
for tm in (1.5, 2.15): add(tm, lp(rng.normal(0, 1, 4000), 300) * env_exp(4000, 0.02) * 0.9)

# ---------------- shot 1 (walk)
o = OFF['s1']
for k in range(18): add(o + 0.05 + k * 0.55, step(), 0.55, (-0.15 if k % 2 else 0.15))
for k in range(14):
    tm = o + 0.3 + k * 0.72 if True else 0
    if not (5.0 <= k * 0.72 + 0.3 < 8.6): add(tm, step(heavy=0.8), 0.22, 0.4)
for b0 in (o + 0.8, o + 4.6, o + 8.0): add(b0, breath(1.1, True), 0.5); add(b0 + 1.2, breath(1.4, False), 0.45)
add(o + 2.0, squelch(), 0.6, -0.1); add(o + 2.15, radio_babble(3.25), 1.0, -0.1); add(o + 5.45, squelch(0.18), 0.5, -0.1)
add(o + 9.0, lp(rng.normal(0, 1, int(0.6 * SR)), 1500) * env_exp(int(0.6 * SR), 0.12) * 0.15, 1.0, -0.8)  # distant clank

# ---------------- shot 2 (gauge)
o = OFF['s2']
add(o + 0.05, step(), 0.5, 0.1); add(o + 0.6, step(heavy=0.7), 0.35, -0.1)
add(o + 1.2, lp(rng.normal(0, 1, 6000), 900) * env_exp(6000, 0.03) * 0.4)  # device handling
tb = o + 1.9; iv = 0.9
while tb < o + 8.0:
    add(tb, beep(1800 + 400 * (iv < 0.3)), 0.9); iv = max(0.11, iv * 0.88); tb += iv
add(o + 2.5, breath(1.2, True), 0.5); add(o + 3.8, breath(1.6, False), 0.45)

# ---------------- shot 3 (subway)
o = OFF['s3']
for k in range(7): add(o + 0.1 + k * 0.6, reverb(step(), 1.0, 0.45), 0.55, 0.1 * (-1) ** k)
for k in range(14): add(o + 0.6 + k * 0.62, reverb(step(heavy=0.7), 1.2, 0.55), 0.25, 0.3)
dr = drone(12.0, 52) * np.interp(tl(12.0), [0, 4, 8, 12], [0.3, 0.8, 1.3, 1.0])
add(o, dr, 1.0)
for tm in (1.3, 3.7, 5.2, 7.9, 10.4): add(o + tm, drip(), 0.7, rng.uniform(-0.5, 0.5))
add(o + 8.0, squish(), 1.0, 0.05); add(o + 9.1, squish(0.8), 1.0, 0.05)
add(o + 8.05, growl(0.7, 0.35), 1.0, 0.05)
add(o + 2.0, breath(1.0, True, 0.8), 0.5); add(o + 3.1, breath(1.3, False, 0.8), 0.45)
add(o + 8.4, breath(0.5, True, 1.2), 0.55); add(o + 9.6, breath(0.9, False, 1.2), 0.5)

# ---------------- shot 4 (attack)
o = OFF['s4']
for k in range(6): add(o + 0.05 + k * 0.55, step(), 0.55, 0.15 * (-1) ** k)
add(o + 2.85, lp(rng.normal(0, 1, int(0.4 * SR)), 2000) * env_exp(int(0.4 * SR), 0.1) * 0.5, 1.0, -0.5)  # trash knocked
add(o + 3.0, screech(1.4, 330, 1.2), 1.0, -0.35)
add(o + 3.35, squish(1.3), 1.0, -0.3); add(o + 3.4, thud() * 0.5, 1.0, -0.3)
for s0 in [4.2, 4.45, 4.7, 5.5, 5.75, 6.3, 6.55, 7.4, 7.65, 8.1]:
    add(o + s0, gunshot(), 0.9, 0.2)
    add(o + s0 + 0.05, lp(rng.normal(0, 1, 3000), 3000) * env_exp(3000, 0.01) * 0.3, 1.0, 0.5)  # casing
    add(o + s0 + 0.08, squish(0.5), 1.0, -0.3)
add(o + 5.0, growl(1.6, 0.9), 1.0, -0.3); add(o + 7.0, screech(1.0, 260, 0.8), 1.0, -0.3)
for k in range(8): add(o + 3.6 + k * 0.4, squish(0.5), 1.0, -0.25)
add(o + 9.2, whoosh(0.6), 1.0)
for k in range(5): add(o + 9.8 + k * 0.4, step(heavy=1.3), 0.7, 0.15 * (-1) ** k)
add(o + 3.0, breath(0.4, True, 1.5), 0.6)

# ---------------- shot 5 (run)
o = OFF['s5']
for k in range(int(14 / 0.32)): add(o + k * 0.32, step(heavy=1.4), 0.7, 0.2 * (-1) ** k)
for k in range(int(14 / 0.62)):
    add(o + k * 0.62, breath(0.28, True, 1.6, 0.3), 0.75); add(o + k * 0.62 + 0.3, breath(0.3, False, 1.6, 0.3), 0.75)
for k in range(int(14 / 0.38)): add(o + 0.2 + k * 0.38, step(heavy=1.1), 0.18 + 0.01 * k, -0.2)
add(o + 2.0, growl(1.2, 0.7), 1.0, -0.2); add(o + 4.5, screech(0.9, 400, 0.5), 1.0, 0.6)
add(o + 6.2, growl(1.8, 0.8), 1.0, 0.1); add(o + 7.6, screech(1.2, 300, 0.7), 1.0, 0.0)
add(o + 9.8, squelch(), 0.6); add(o + 9.95, radio_babble(2.85) + static(2.85, 0.6), 1.0); add(o + 12.8, squelch(0.18), 0.5)

# ---------------- shot 6 (fall)
o = OFF['s6']
add(o + 0.0, step(heavy=1.4), 0.7); add(o + 0.1, whoosh(0.6), 1.2); add(o + 0.75, thud(), 1.2)
tn = tl(6.0); add(o + 0.8, np.sin(2 * np.pi * 4100 * tn) * np.exp(-tn / 2.2) * 0.07, 1.0)
for k in range(10): add(o + 1.5 + k * 0.6, reverb(step(heavy=0.9), 0.6, 0.3), 0.15 + 0.06 * k, -0.1)
add(o + 4.0, growl(1.6, 0.6), 1.0); add(o + 7.4, growl(1.4, 1.0), 1.0, -0.05)
for k in range(int(7.5 / 0.15)): add(o + 0.9 + k * 0.15, beep(1800, 0.05), 0.25, 0.4)
add(o + 1.2, breath(1.2, True, 1.0, 0.6), 0.5); add(o + 2.6, breath(1.8, False, 1.0, 0.6), 0.45)
add(o + 4.6, breath(1.0, True, 1.0, 0.8), 0.5)
gl = static(8.0, 1.0) * np.interp(tl(8.0), [0, 2, 7.5, 8], [0, 0.2, 0.9, 1.3])
add(o + 1.0, gl, 1.0)
add(o + 8.5, static(1.6, 2.2), 1.0)


# ---- 실제 몹 소리 보강: 지키닌키 벽 타는 소리, 갈라진 감염체 숨소리
def click():
    n = int(0.02 * SR); return bp(rng.normal(0, 1, n), 1500, 6000) * env_exp(n, 0.004) * 0.5
o = OFF['s5']; tk = o + 0.5
while tk < o + 13.5:
    add(tk, click(), 0.5 + 0.3 * rng.random(), -0.7); tk += rng.uniform(0.06, 0.14)
    if rng.random() < 0.08: tk += 0.3
add(o + 3.2, screech(0.6, 520, 0.35), 1.0, -0.7)
o = OFF['s6']
add(o + 6.3, growl(1.4, 0.9), 1.0); add(o + 6.6, squish(1.2), 1.0)
add(OFF['s3'] + 8.0, growl(0.9, 0.45), 1.0, 0.1)

# muffle after fall (60.8 ~ 68.5)
a, b = int((OFF['s6'] + 0.8) * SR), int((OFF['s6'] + 8.5) * SR)
for ch in (L, Rr):
    seg = lp(ch[a:b], 900, 2)
    x = np.linspace(0, 1, b - a); m = np.clip(x * 20, 0, 1)
    ch[a:b] = ch[a:b] * (1 - m) + seg * m * 1.4
a, b = int((OFF['s6'] + 8.5) * SR), int((OFF['s6'] + 10.0) * SR)
L[a:b] = 0; Rr[a:b] = 0
add(OFF['s6'] + 8.5, static(1.5, 2.0), 1.0)

# ---------------- shot 7 (end)
o = OFF['s7']
add(o, static(1.5, 1.4) * np.linspace(1, 0, int(1.5 * SR)), 1.0)
add(o + 1.5, lp(rng.normal(0, 1, int(8.4 * SR)), 120) * 0.04, 1.0); add(o + 5.0, boom(), 1.2); add(o + 5.0, static(0.25, 1.5), 1.0)

# ---------------- master
mix = np.stack([L, Rr], 1)
mix = np.tanh(mix * 1.1) / np.tanh(1.1)
pk = np.abs(mix).max(); mix = mix / pk * 0.9
fade = np.ones(N); fade[-int(SR * 0.5):] = np.linspace(1, 0, int(SR * 0.5)); mix *= fade[:, None]
pcm = (mix * 32767).astype(np.int16)
with wave.open('/tmp/cine/intro_audio.wav', 'wb') as w:
    w.setnchannels(2); w.setsampwidth(2); w.setframerate(SR); w.writeframes(pcm.tobytes())
print('ok', pk)
