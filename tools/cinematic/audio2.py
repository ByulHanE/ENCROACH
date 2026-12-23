"""인트로 v3 사운드 (203초) — 모드 실제 소리(ACR 음성·감염체), TaCZ 총소리, LR 수류탄 + 합성음."""
import numpy as np, subprocess, os, wave
from scipy.signal import butter, lfilter, fftconvolve

SR = 48000; TOTAL = 203.0; N = int(SR * TOTAL)
rng = np.random.default_rng(7)
L = np.zeros(N); R = np.zeros(N)
MOD = '/home/claude/encroach/src/main/resources/assets/encroach/sounds/'
TZ = '/tmp/tacz/x/assets/tacz/custom/tacz_default_gun/assets/tacz/tacz_sounds/'
LR = '/tmp/lr/assets/lrtactical/sounds/'

_C = {}
def snd(p):
    if p not in _C:
        out = subprocess.run(['ffmpeg', '-v', 'error', '-i', p, '-ac', '1', '-ar', str(SR), '-f', 'f32le', '-'], capture_output=True).stdout
        _C[p] = np.frombuffer(out, np.float32).astype(float)
    return _C[p]
def bp(x, lo, hi, o=2): b, a = butter(o, [lo / (SR / 2), hi / (SR / 2)], 'band'); return lfilter(b, a, x)
def lp(x, f, o=2): b, a = butter(o, f / (SR / 2), 'low'); return lfilter(b, a, x)
def hp(x, f, o=2): b, a = butter(o, f / (SR / 2), 'high'); return lfilter(b, a, x)
def tl(d): return np.arange(int(d * SR)) / SR
def env(n, tau): return np.exp(-np.arange(n) / (tau * SR))
def add(t0, sig, g=1.0, pan=0.0):
    i = int(t0 * SR)
    if i >= N or i < 0: return
    s = np.asarray(sig)[:N - i] * g
    L[i:i + len(s)] += s * np.sqrt((1 - pan) / 2) * 1.41; R[i:i + len(s)] += s * np.sqrt((1 + pan) / 2) * 1.41
def reverb(sig, dur=1.0, wet=0.4, damp=3500):
    n = int(dur * SR); ir = rng.normal(0, 1, n) * env(n, dur / 5); ir = lp(ir, damp); ir /= np.abs(ir).sum() ** 0.5 * 6
    w = fftconvolve(sig, ir)[:len(sig) + n]; out = np.zeros(len(w)); out[:len(sig)] += sig * (1 - wet); out += w * wet; return out
def S_(path, t0, g=1.0, pan=0.0, rev=None, lpf=None, rate=1.0):
    x = snd(path)
    if rate != 1.0: x = np.interp(np.arange(0, len(x), rate), np.arange(len(x)), x)
    if lpf: x = lp(x, lpf)
    if rev: x = reverb(x, *rev)
    add(t0, x, g, pan)
def acr(name, t0, g=0.9, pan=0.0, k=None, radio=False, rev=None):
    k = k if k is not None else int(rng.integers(0, 3))
    x = snd(MOD + f'acr/{name}_{k}.ogg')
    if radio: x = np.tanh(bp(x, 350, 3200) * 2.2) * 0.6
    if rev: x = reverb(x, *rev)
    add(t0, x, g, pan)

# ---------------- 합성음
def step(heavy=1.0):
    n = int(0.18 * SR); nz = rng.normal(0, 1, n)
    s = bp(nz, 250, 2500) * env(n, 0.025) * 0.6 + np.sin(2 * np.pi * 70 * tl(0.18)) * env(n, 0.04) * 0.5 * heavy + hp(nz, 3000) * env(n, 0.008) * 0.15
    return s
def gearrattle():
    n = int(0.12 * SR); return bp(rng.normal(0, 1, n), 2500, 8000) * env(n, 0.02) * 0.12
def breath(dur=1.2, inhale=True, g=1.0, rough=0.0):
    t = tl(dur); e = np.sin(np.pi * t / dur) ** 2
    s = bp(rng.normal(0, 1, len(t)), 500 if inhale else 300, 2500 if inhale else 1600) * e
    if rough: s *= 1 + rough * np.sin(2 * np.pi * 28 * t)
    return s * 0.25 * g
def beep(f=1800, d=0.06):
    t = tl(d); s = np.sign(np.sin(2 * np.pi * f * t)); e = np.minimum(1, t / 0.003) * np.minimum(1, (d - t) / 0.005); return lp(s, 6000) * e * 0.18
def squelch(d=0.22):
    t = tl(d); s = bp(rng.normal(0, 1, len(t)) * np.exp(-t / 0.08), 800, 5000) * 0.5
    return s + np.sin(2 * np.pi * (1200 + 900 * t / d) * t) * np.exp(-t / 0.05) * 0.15
def static(d, g=1.0):
    n = int(d * SR); s = rng.normal(0, 1, n); crack = (rng.random(n) < 0.002) * rng.normal(0, 6, n)
    return (hp(s, 1500) * 0.15 + crack * 0.05) * g
def growl(d=1.0, g=1.0, f=70):
    t = tl(d); n = len(t); f0 = f + 20 * np.sin(2 * np.pi * 1.3 * t); ph = np.cumsum(2 * np.pi * f0 / SR)
    s = np.sign(np.sin(ph)) * (0.6 + 0.4 * rng.random(n)) + bp(rng.normal(0, 1, n), 80, 900) * 1.5
    return np.tanh(lp(s, 1200) * np.sin(np.pi * t / d) ** 0.6 * 1.5) * 0.3 * g
def screech(d=1.3, base=320, g=1.0):
    t = tl(d); n = len(t)
    sw = base * (1 + 1.6 * np.sin(np.pi * t / d) ** 0.7) * (1 + 0.04 * np.sin(2 * np.pi * 9 * t)); ph = np.cumsum(2 * np.pi * sw / SR)
    s = np.sin(ph + np.sin(ph * 1.41) * (3 + 2 * np.sin(2 * np.pi * 3 * t))) + 0.5 * bp(rng.normal(0, 1, n), 500, 4000)
    return bp(np.tanh(s * 2.5) * np.sin(np.pi * np.clip(t / d, 0, 1)) ** 0.5, 120, 7000) * 0.35 * g
def thud():
    t = tl(0.8); n = len(t)
    s = np.sin(2 * np.pi * 45 * t) * np.exp(-t / 0.15) * 1.2 + lp(rng.normal(0, 1, n), 900) * np.exp(-t / 0.05) + bp(rng.normal(0, 1, n), 2000, 7000) * np.exp(-t / 0.02) * 0.4
    return np.tanh(s * 1.4) * 0.8
def heartbeat():
    t = tl(0.5); return (np.sin(2 * np.pi * 52 * t) * np.exp(-t / 0.06) + 0.7 * np.sin(2 * np.pi * 48 * (t - 0.18)) * np.exp(-np.clip(t - 0.18, 0, None) / 0.07) * (t > 0.18)) * 0.6
def boom(d=4.0):
    t = tl(d); s = np.sin(2 * np.pi * (48 - 8 * t / d) * t) * np.exp(-t / 1.0) + lp(rng.normal(0, 1, len(t)), 300) * np.exp(-t / 0.4) * 1.5
    return np.tanh(s * 1.3) * 0.5
def whoosh(d=0.6):
    t = tl(d); return bp(rng.normal(0, 1, len(t)), 300, 2500) * np.sin(np.pi * t / d) ** 2 * 0.35
def synth_chord(d, freqs, g=0.15, att=0.01, rel=0.6):
    t = tl(d); s = sum(np.sign(np.sin(2 * np.pi * f * t)) * 0.3 + np.sin(2 * np.pi * f * 1.003 * t) for f in freqs)
    e = np.minimum(1, t / att) * np.exp(-np.clip(t - 0.05, 0, None) / rel); return lp(s, 3500) * e * g
def pad(d, freqs, g=0.05):
    t = tl(d); s = sum(np.sin(2 * np.pi * f * t + np.sin(2 * np.pi * 0.2 * t)) for f in freqs)
    e = np.minimum(1, t / 1.5) * np.minimum(1, (d - t) / 1.5); return s * e * g
def rotor(d):
    t = tl(d); m = (0.5 + 0.5 * np.sin(2 * np.pi * 5.6 * t)) ** 3
    return lp(rng.normal(0, 1, len(t)), 220) * m * 0.9 + lp(rng.normal(0, 1, len(t)), 900) * 0.08
def siren(d, g=0.04):
    t = tl(d); f = 800 + 350 * np.sin(2 * np.pi * 0.25 * t); return np.sin(np.cumsum(2 * np.pi * f / SR)) * g
def wind(d):
    x = lp(rng.normal(0, 1, int(d * SR)), 380); tt = tl(d); return x * (0.6 + 0.4 * np.sin(2 * np.pi * 0.07 * tt)) * 0.5

# ================================================================== A: 뉴스
for i, (t0, ch) in enumerate(((0.15, [110, 165, 220]), (1.25, [123, 185, 246]), (2.35, [98, 147, 196]))):
    add(t0, synth_chord(1.2, ch, 0.14), 1.0); add(t0, boom(1.2) * 0.4)
add(0.35, whoosh(0.8), 1.2); add(3.25, synth_chord(1.6, [110, 165, 220, 330], 0.18, rel=0.9)); add(3.25, boom(2.0) * 0.8)
add(4.0, pad(21.0, [55, 82.5, 110, 165], 0.035))
for k in range(int(17 / 0.5)): add(4.0 + k * 0.5, beep(880 if k % 4 == 0 else 660, 0.03) * 0.25)
add(4.0, rotor(17.0), 0.35); add(5.0, siren(15.0), 1.0, -0.6)
for tm in (6.3, 9.1, 12.4, 16.2, 19.0): add(tm, screech(1.0, 360, 0.25), 1.0, rng.uniform(-0.7, 0.7))
for tm in np.arange(8.0, 20.0, 0.13):
    if rng.random() < 0.15: add(tm, lp(snd(TZ + 'hk416d/hk416d_shoot_3p.ogg'), 1200) * 0.12, 1.0, 0.7)
add(21.0, static(4.0) * np.linspace(0.1, 2.2, int(4.0 * SR)))
# ================================================================== B: 몽타주
def clip_static(t0, d=0.5): add(t0, static(d, 2.0))
for t0 in (28.5, 32.5, 36.5, 40.5, 44.5): clip_static(t0)
add(25.0, np.sin(2 * np.pi * 60 * tl(3.5)) * 0.03); S_(MOD + 'bile/gurgle0.ogg', 25.4, 0.7, 0.2, (1.2, 0.5)); S_(MOD + 'bile/gurgle1.ogg', 27.0, 0.6, -0.3, (1.2, 0.5))
add(25.2, growl(1.6, 0.5), 1.0)
add(29.0, wind(3.5) * 0.7)
for k in range(5): add(29.1 + k * 0.6, breath(0.5, k % 2 == 0, 1.6, 0.4), 0.9)
S_(MOD + 'glutton/claw0.ogg', 29.6, 0.8); S_(MOD + 'glutton/claw1.ogg', 30.4, 0.8); S_(MOD + 'glutton/rage0.ogg', 31.3, 0.9)
for k in range(60): add(33.0 + rng.uniform(0, 3.4), step(1.3), 0.25, rng.uniform(-0.8, 0.8))
for tm in (33.3, 34.4, 35.5): add(tm, screech(1.0, rng.uniform(280, 420), 0.6), 1.0, rng.uniform(-0.6, 0.6))
add(33.0, growl(3.4, 0.6), 1.0)
t = tl(3.5); add(37.0, (np.sin(2 * np.pi * 230 * t) * 0.5 + np.sin(2 * np.pi * 460 * t) * 0.3) * 0.05 * (1 + 0.1 * np.sin(2 * np.pi * 13 * t)))
S_(MOD + 'screamer_scream.ogg', 37.4, 1.0); S_(MOD + 'bat_screech.ogg', 38.3, 0.6, 0.4); S_(MOD + 'bat_screech.ogg', 39.4, 0.5, -0.4)
t = tl(3.5); add(41.0, lp(rng.normal(0, 1, len(t)), 140) * (0.6 + 0.4 * np.sin(2 * np.pi * 22 * t)) * 0.25)
S_(MOD + 'bile/step0.ogg', 41.6, 0.8, 0.3); S_(MOD + 'bile/step1.ogg', 42.3, 0.8, 0.1); S_(MOD + 'bile/gurgle0.ogg', 42.8, 0.9); add(43.0, growl(1.4, 0.8), 1.0, -0.3)
for k, tm in enumerate((45.7, 46.3, 46.9, 47.5)): add(tm, beep(1200 + 200 * k, 0.07) * 0.6)
add(48.9, synth_chord(1.4, [523, 659, 784], 0.05, rel=0.6))
# ================================================================== C: 바디캠
add(50.0, wind(115.0) * 0.55)
# C1 걷기
for k in range(int(12 / 0.55)): add(50.05 + k * 0.55, step(), 0.5, 0.15 * (-1) ** k); add(50.1 + k * 0.55, gearrattle(), 1.0)
for k in range(int(12 / 0.6)): add(50.3 + k * 0.6, step(0.8), 0.18, 0.4); add(50.5 + k * 0.62, step(0.8), 0.15, -0.4)
add(55.3, squelch(), 0.5); acr('moving', 55.5, 0.9, 0.2, radio=True)
acr('tighten', 62.0, 0.9, 0.4)
for b0 in (51.0, 54.6, 58.5): add(b0, breath(1.1, True), 0.4); add(b0 + 1.2, breath(1.4, False), 0.35)
# C2 측정기
tb = 66.4; iv = 0.9
while tb < 71.2: add(tb, beep(1800 + 400 * (iv < 0.3)), 0.8); iv = max(0.11, iv * 0.88); tb += iv
add(65.3, lp(rng.normal(0, 1, 6000), 900) * env(6000, 0.03) * 0.4)
add(68.4, squelch(), 0.4); add(68.6, np.tanh(bp(rng.normal(0, 1, int(2.4 * SR)), 300, 2800)) * 0, 1.0)
# C3 스크리머
S_(MOD + 'screamer_idle0.ogg', 76.0, 0.6); S_(MOD + 'screamer_idle1.ogg', 77.0, 0.6)
S_(MOD + 'screamer_scream.ogg', 77.8, 1.3, 0.0, (1.6, 0.3))
for s0 in (5.4, 5.55, 5.7, 5.95, 6.1): S_(TZ + 'scar_l/scar_l_shoot_3p.ogg', 75 + s0, 0.8, 0.35); S_(TZ + 'flesh_hit.ogg', 75 + s0 + 0.05, 0.4, -0.1)
S_(MOD + 'screamer_hurt0.ogg', 81.0, 0.8); acr('target_down', 81.8, 0.9, 0.35)
for tm in (84.3, 85.0, 85.9, 86.4): add(tm, screech(1.2, rng.uniform(240, 380), 0.45), 1.0, rng.uniform(-0.8, 0.8))
add(84.0, growl(3.0, 0.5), 1.0)
# C4 교전
acr('contact', 87.3, 1.0, 0.2)
for k in range(140): add(88.0 + rng.uniform(0, 16), step(1.3), 0.12 + 0.002 * k, rng.uniform(-0.8, 0.8))
for tm in np.arange(88.0, 104.0, 1.3): add(tm + rng.uniform(0, 0.6), screech(rng.uniform(0.6, 1.3), rng.uniform(250, 450), rng.uniform(0.3, 0.6)), 1.0, rng.uniform(-0.8, 0.8))
add(88.0, growl(16.0, 0.7), 1.0)
fire = [s for s in np.arange(1.2, 17.5, 0.11) if not (7.5 < s < 8.6 or 12.6 < s < 14.6) and (int(s * 3) % 3 != 2)]
for s0 in fire: S_(TZ + 'hk416d/hk416d_shoot.ogg', 87 + s0, 0.55, 0.15)
for s0 in np.arange(88.5, 104.5, 0.142):
    ph = (s0 * 7) % 1.0
    if ph < 0.18: S_(TZ + 'mk18/mk18_shoot_3p.ogg', s0, 0.4, -0.5)
    if ((s0 * 7 + 5) % 1.0) < 0.18: S_(TZ + 'scar_l/scar_l_shoot_3p.ogg', s0, 0.4, 0.5)
for tm in np.arange(89, 104, 0.45): S_(TZ + 'flesh_hit.ogg', tm + rng.uniform(0, 0.3), 0.25, rng.uniform(-0.6, 0.6))
acr('frag_out', 94.6, 1.0, -0.4); S_(LR + 'entity/grenade_bounce_1.ogg', 96.6, 0.6, 0.1); S_(LR + 'entity/grenade_exp_m67.ogg', 97.0, 1.3, 0.0, (1.4, 0.3))
acr('reload', 99.6, 0.9, 0.3); S_(TZ + 'hk416d/hk416d_reload_empty_xmag_magout.ogg', 99.9, 0.4, 0.3); S_(TZ + 'hk416d/hk416d_reload_empty_xmag_magin.ogg', 100.8, 0.4, 0.3)
add(103.5, growl(3.0, 0.7), 1.0, 0.2)
for tm in (103.8, 104.6): add(tm, screech(0.9, 330, 0.5), 1.0, rng.uniform(-0.5, 0.5))
add(70.0, pad(7.0, [55, 58.3], 0.05))
# C5 지키닌키 · 갈라진 감염체
S_(MOD + 'glutton/rage1.ogg', 106.4, 1.1, -0.5); S_(MOD + 'glutton/rip0.ogg', 107.4, 1.0, -0.4); S_(MOD + 'glutton/bite0.ogg', 107.8, 1.0, -0.4)
acr('help', 107.6, 1.0, -0.5)
for s0 in np.arange(2.4, 5.0, 0.1): S_(TZ + 'hk416d/hk416d_shoot.ogg', 105 + s0, 0.5, 0.1)
add(110.3, screech(1.6, 420, 1.0), 1.0, 0.5); add(111.6, growl(0.8, 1.0), 1.0, 0.3)
add(112.3, thud(), 1.3); S_(MOD + 'bile/slap0.ogg', 112.3, 1.0)
S_(LR + 'player/ring.ogg', 112.4, 0.8)
acr('man_down', 113.3, 1.0, 0.3)
# C6 끌려감 (먹먹)
for k in range(int(17 / 0.75)): add(115.0 + k * 0.75, heartbeat(), 0.9)
for s0 in np.arange(115.1, 116.8, 0.12): S_(TZ + 'hk416d/hk416d_shoot_3p.ogg', s0, 0.5, 0.2, lpf=1600)
acr('moving_casualty', 118.2, 0.9, 0.0); acr('covering', 121.5, 0.9, 0.5)
for tm in np.arange(118.0, 128.0, 0.7): S_(MOD + 'smoke/scrape' + str(int(rng.integers(0, 3))) + '.ogg', tm, 0.6, 0.0, lpf=2500)
for tm in np.arange(116, 131, 2.2): S_(MOD + 'glutton/chew' + str(int(rng.integers(0, 2))) + '.ogg', tm, 0.45, -0.6, lpf=1800)
for s0 in np.arange(117.0, 131.0, 0.125):
    if int(s0 * 8) % 3 == 0: S_(TZ + 'scar_l/scar_l_shoot_3p.ogg', s0, 0.35, 0.5, lpf=2500)
for tm in np.arange(117, 131, 1.6): add(tm, growl(1.2, 0.5), 1.0, rng.uniform(-0.6, 0.6))
# C7 구조
acr('medic', 132.5, 1.0, -0.3); acr('smoke_out', 134.0, 0.9, 0.4)
S_(LR + 'entity/grenade_exp_smoke_start.ogg', 135.4, 0.8, 0.2); S_(LR + 'entity/grenade_exp_smoke_loop.ogg', 136.0, 0.5, 0.2)
acr('healing', 137.0, 0.9, -0.3)
for i, nm in enumerate(('draw0', 'cap0', 'jab0', 'inject0', 'pull0')): S_(MOD + f'injector/{nm}.ogg', 138.2 + i * 0.9, 0.7, -0.2)
for tm in np.arange(141.5, 146.5, 0.8): S_(MOD + 'smoke/rustle' + str(int(rng.integers(0, 2))) + '.ogg', tm, 0.5, -0.2)
tb = 132.0
for k in range(18): add(tb, heartbeat(), 0.6 * (1 - k / 22)); tb += 0.7 + k * 0.03
acr('moving', 147.2, 1.0, -0.2)
for s0 in np.arange(132.5, 150.0, 0.33):
    if rng.random() < 0.25: S_(TZ + 'scar_l/scar_l_shoot_3p.ogg', s0, 0.3, 0.5)
# C8 후퇴
for k in range(int(6 / 0.32)): add(150 + k * 0.32, step(1.4), 0.6, 0.2 * (-1) ** k)
for k in range(int(8 / 0.45)): add(156.4 + k * 0.45, reverb(step(1.0), 0.9, 0.45), 0.55, 0.1 * (-1) ** k)
for k in range(int(15 / 0.62)): add(150 + k * 0.62, breath(0.28, True, 1.6, 0.3), 0.7); add(150.3 + k * 0.62, breath(0.3, False, 1.6, 0.3), 0.7)
S_(MOD + 'glutton/claw0.ogg', 151.0, 0.6, -0.7); S_(MOD + 'glutton/claw1.ogg', 152.5, 0.6, -0.7); S_(MOD + 'glutton/rage0.ogg', 154.0, 0.7, -0.6)
add(152.8, growl(2.0, 0.9), 1.0, -0.2); S_(MOD + 'bile/scream0.ogg', 155.0, 0.6, 0.2)
for tm in np.arange(150, 162, 0.9): add(tm, screech(0.9, rng.uniform(250, 420), 0.35), 1.0, rng.uniform(-0.6, 0.6))
acr('moving', 161.0, 1.0, 0.0, rev=(0.8, 0.3))
# C9 지하 홀
REV = (1.6, 0.45)
acr('contact', 165.4, 1.0, -0.2, rev=REV)
for s0 in np.arange(165.5, 177.2, 0.12):
    if not (169.4 < s0 < 171.2): S_(TZ + 'hk416d/hk416d_shoot.ogg', s0, 0.5, 0.1, rev=(1.2, 0.35))
for s0 in np.arange(165.6, 174.0, 0.111):
    if int(s0 * 9) % 3 == 0: S_(TZ + 'hk416d/hk416d_shoot_3p.ogg', s0, 0.35, -0.4, rev=(1.2, 0.35))
    if int(s0 * 9 + 3) % 3 == 0: S_(TZ + 'scar_l/scar_l_shoot_3p.ogg', s0, 0.35, 0.4, rev=(1.2, 0.35))
for tm in np.arange(165.5, 177, 0.8): add(tm, reverb(screech(0.8, rng.uniform(260, 420), 0.4), 1.2, 0.4), 1.0, rng.uniform(-0.5, 0.5))
acr('flash_out', 167.6, 1.0, 0.4, rev=REV); S_(LR + 'entity/grenade_bounce_2.ogg', 168.6, 0.6); S_(LR + 'entity/grenade_bounce_3.ogg', 169.0, 0.5)
S_(LR + 'entity/grenade_exp_flash.ogg', 169.4, 1.3, 0.0, (1.4, 0.4)); S_(LR + 'player/ring.ogg', 169.5, 1.0)
_sea = [f for f in sorted(os.listdir(MOD + 'sea')) if 'lash' in f or 'grab' in f]
for i, f in enumerate(_sea[:2]): S_(MOD + 'sea/' + f, 172.0 + i * 0.6, 0.8, 0.4)
for nm, tm in (('appear0', 173.8), ('roar0', 175.0), ('roar1', 176.4)): S_(MOD + f'boss/{nm}.ogg', tm, 1.0, 0.0, REV)
S_(MOD + 'boss/slam0.ogg', 177.4, 1.2); add(177.5, thud(), 1.2)
# C10
for k in range(int(8 / 0.85)): add(180 + k * 0.85, heartbeat(), 0.7)
S_(MOD + 'sanity/ringing0.ogg', 180.0, 0.7)
S_(MOD + 'bile/gurgle1.ogg', 181.5, 0.6, -0.3); add(183.6, growl(1.6, 0.9), 1.0); S_(MOD + 'sanity/stinger0.ogg', 185.4, 0.6)
add(181.0, static(5.5) * np.linspace(0.1, 1.0, int(5.5 * SR)))
add(186.5, static(1.5, 2.2))
# D 아웃트로
add(188.0, static(1.6, 1.4) * np.linspace(1, 0, int(1.6 * SR)))
add(189.6, lp(rng.normal(0, 1, int(13 * SR)), 120) * 0.04)
add(195.6, boom(5.0), 1.3); add(195.6, static(0.25, 1.5))

# ---------------- 먹먹함 구간 (쓰러진 뒤 · 섬광 뒤)
def muffle(a, b, f=900):
    i, j = int(a * SR), int(b * SR)
    for ch in (L, R):
        seg = lp(ch[i:j], f); m = np.clip(np.linspace(0, 1, j - i) * 15, 0, 1) * np.clip(np.linspace(1, 0, j - i) * 15, 0, 1)
        ch[i:j] = ch[i:j] * (1 - m) + seg * m * 1.3
muffle(112.4, 117.5, 800); muffle(169.5, 172.0, 700); muffle(177.6, 186.5, 900)

mix = np.stack([L, R], 1)
mix = np.tanh(mix * 1.15) / np.tanh(1.15)
pk = np.abs(mix).max(); mix = mix / pk * 0.92
fade = np.ones(N); fade[-int(SR * 0.6):] = np.linspace(1, 0, int(SR * 0.6)); mix *= fade[:, None]
with wave.open('/tmp/cine/film_audio.wav', 'wb') as w:
    w.setnchannels(2); w.setsampwidth(2); w.setframerate(SR); w.writeframes((mix * 32767).astype(np.int16).tobytes())
print('ok', pk)
