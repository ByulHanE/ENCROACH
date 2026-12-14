# 녹슨 바퀴 견인차 디젤 공회전 — 직접 합성 (12/12). 2.4초에 딱 맞아떨어지는 되풀이 (모든 주기가 2.4초의 약수)
#  4기통 디젤 800rpm ≈ 폭발 26.67Hz → 2.4초에 64번. 폭발마다: 낮은 쿵 + 짧은 '딱딱' 노크(디젤 특유) + 배기 바람, 실린더마다 세기가 조금씩 다름(낡은 엔진).
#  밑에 깔리는 것: 차체 떨림(낮은 웅), 느슨한 부품 달그락(6번에 한 번), 팬벨트 끽(아주 작게).
import numpy as np, subprocess, sys
SR = 44100; T = 2.4; N = int(SR * T)
t = np.arange(N) / SR
rng = np.random.default_rng(7)
out = np.zeros(N)
FIRES = 64; per = N / FIRES
cyl = np.array([1.0, 0.82, 0.95, 0.74])                  # 실린더마다 세기
def env(n, a, d):
    x = np.arange(n) / SR
    return (1 - np.exp(-x / a)) * np.exp(-x / d)
noise_base = rng.standard_normal(N)
for k in range(FIRES):
    s0 = int(k * per + rng.integers(-40, 40)) % N
    g = cyl[k % 4] * (0.9 + 0.2 * rng.random())
    n = int(0.06 * SR)
    idx = (s0 + np.arange(n)) % N
    x = np.arange(n) / SR
    thump = np.sin(2 * np.pi * (52 + 8 * rng.random()) * x) * env(n, 0.002, 0.018) * 0.9
    knock_n = rng.standard_normal(n)
    knock = np.convolve(knock_n, [1, -0.6], "same") * env(n, 0.0004, 0.0045) * 0.55
    knock += np.sin(2 * np.pi * 1850 * x) * env(n, 0.0003, 0.003) * 0.18
    puff = np.convolve(rng.standard_normal(n), np.ones(30) / 30, "same") * env(n, 0.004, 0.02) * 0.9
    out[idx] += g * (thump + knock + puff)
# 차체 떨림 · 낮은 웅 (모두 2.4초 안에 정수 바퀴)
for f, a in [(26.6667, 0.35), (13.3333, 0.18), (53.3333, 0.22), (80.0, 0.08), (106.6667, 0.05)]:
    out += a * np.sin(2 * np.pi * f * t + rng.random() * 6.28)
# 달그락: 6번 폭발마다 느슨한 금속판
for k in range(0, FIRES, 6):
    s0 = int(k * per + per * 0.5) % N; n = int(0.03 * SR)
    idx = (s0 + np.arange(n)) % N; x = np.arange(n) / SR
    out[idx] += (np.sin(2 * np.pi * 620 * x) + 0.6 * np.sin(2 * np.pi * 977 * x)) * env(n, 0.0005, 0.006) * 0.07
# 배기 쉬익 (아주 낮게, 폭발 주기로 출렁)
hiss = np.convolve(noise_base, np.ones(8) / 8, "same")
out += hiss * 0.05 * (0.6 + 0.4 * np.sin(2 * np.pi * 26.6667 * t) ** 2)
# 팬벨트 끽 (작게)
out += 0.012 * np.sin(2 * np.pi * 2400 * t + 0.4 * np.sin(2 * np.pi * 5 / T * t))
# 고르게: 원형 저역통과 (FFT) — 되풀이 이음매 없음
F = np.fft.rfft(out); fr = np.fft.rfftfreq(N, 1 / SR)
F *= 1 / (1 + (fr / 2600) ** 4); F[fr < 18] = 0
out = np.fft.irfft(F, N)
out = np.tanh(out / np.max(np.abs(out)) * 1.6) * 0.82
pcm = (out * 32767).astype("<i2").tobytes()
dst = sys.argv[1]
subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "s16le", "-ar", str(SR), "-ac", "1", "-i", "-", "-c:a", "libvorbis", "-q:a", "4", dst], input=pcm, check=True)
print(dst, len(pcm) // 2 / SR, "s")
