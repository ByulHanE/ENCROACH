r"""캐러밴 상인 음성 넣기 (12/11)
raw/<파일이름>.mp3|wav (ElevenLabs 에서 받은 파일, 이름 = 음성대본의 파일 이름) 를
  · 앞뒤 빈 곳 자르기 · 소리 크기 맞춤(-16 LUFS)
  · 맨얼굴용(<id>.ogg) + 방독면용(<id>_mask.ogg: 고음 줄이고 가운데 음 살림 + 마스크 안 짧은 울림) 두 벌
로 만들어 assets/encroach/sounds/voice/caravan/ 에 넣고, sounds.json (voice.<id> · voice.<id>.mask) 과
caravan/dialogue/CaravanVoiceIds.java (있는 음성 목록) 를 다시 씀.
상인이 방독면을 썼는지(PmcEntity.masked)에 따라 게임이 둘 중 하나를 틂.
python3 tools/caravan/voice/install.py
작업 방식(12/11 사용자 지정): 사용자가 PC 의 encroach-build\음성_파일\캐러밴_상인\ 에 파일 이름대로 넣음 → '음성 넣었어'
  → device_list_dir 로 목록 · device_stage_files 로 가져와 raw/ 에 복사 → 이 스크립트 → pack → bat 커밋. PC 폴더 파일은 지우지 않음"""
import os, sys, json, glob, subprocess, tempfile
import numpy as np, scipy.io.wavfile as wf
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../.."))
RAW = os.path.join(ROOT, "tools/caravan/voice/raw")
OUT = os.path.join(ROOT, "src/main/resources/assets/encroach/sounds/voice/caravan")
SJ = os.path.join(ROOT, "src/main/resources/assets/encroach/sounds.json")
JAVA = os.path.join(ROOT, "src/main/java/com/example/encroach/caravan/dialogue/CaravanVoiceIds.java")
MASK_FX = "highpass=f=200,lowpass=f=2900,equalizer=f=1100:t=q:w=1.3:g=5,equalizer=f=450:t=q:w=1:g=-3,aecho=0.85:0.5:5|9:0.22|0.12"
NORM = "loudnorm=I=-16:TP=-1.5:LRA=7"

def ff(*a): subprocess.run(["ffmpeg", "-v", "error", "-y", *a], check=True)

def bounds(wav):
    sr, x = wf.read(wav); x = x.astype(np.float32) / 32768
    fr = int(0.01 * sr)
    e = 20 * np.log10(np.array([np.sqrt((x[i:i + fr] ** 2).mean()) for i in range(0, len(x) - fr, fr)]) + 1e-9)
    on = np.where(e > -50)[0]
    if len(on) == 0: return 0.0, len(x) / sr
    # 소리 덩어리(0.15초 이상 조용하면 끊음)로 나눔 → 맨 앞 덩어리가 작고(말보다 15dB↓) 쉿 소리처럼 고르면(숨소리) 버림
    runs, st = [], on[0]
    for a, b in zip(on, on[1:]):
        if b - a > 15: runs.append((st, a)); st = b
    runs.append((st, on[-1]))
    peak = e.max()
    if len(runs) > 1:
        r0 = runs[0]; seg = x[r0[0] * fr:(r0[1] + 1) * fr]
        P = np.abs(np.fft.rfft(seg * np.hanning(len(seg)))) ** 2 + 1e-15
        flat = np.exp(np.log(P).mean()) / P.mean()
        if e[r0[0]:r0[1] + 1].max() < peak - 15 and flat > 0.003: runs = runs[1:]; print("  앞 숨소리 잘라냄 (%.2f~%.2fs)" % (r0[0] * 0.01, r0[1] * 0.01))
    return max(0.0, runs[0][0] * 0.01 - 0.02), min(len(x) / sr, runs[-1][1] * 0.01 + 0.12)

ids = []
os.makedirs(OUT, exist_ok=True)
for f in sorted(glob.glob(os.path.join(RAW, "*"))):
    vid, ext = os.path.splitext(os.path.basename(f))
    if ext.lower() not in (".mp3", ".wav", ".ogg", ".flac", ".m4a") or not vid.startswith("caravan_"): continue
    with tempfile.TemporaryDirectory() as td:
        w0 = os.path.join(td, "a.wav"); ff("-i", f, "-ac", "1", "-ar", "44100", w0)
        s, e = bounds(w0); d = e - s
        base = f"atrim=start={s:.3f}:end={e:.3f},asetpts=N/SR/TB,afade=t=in:d=0.01,afade=t=out:st={max(0, d - 0.08):.3f}:d=0.08"
        ff("-i", w0, "-af", base + "," + NORM, "-ar", "44100", "-c:a", "libvorbis", "-q:a", "6", "-ac", "1", os.path.join(OUT, vid + ".ogg"))
        ff("-i", w0, "-af", base + "," + MASK_FX + "," + NORM, "-ar", "44100", "-c:a", "libvorbis", "-q:a", "6", "-ac", "1", os.path.join(OUT, vid + "_mask.ogg"))
    ids.append(vid); print(f"{vid}: {s:.2f}~{e:.2f}s")

sj = json.load(open(SJ, encoding="utf-8"))
for k in [k for k in sj if k.startswith("voice.caravan_")]: del sj[k]
for vid in ids:
    sj["voice." + vid] = {"sounds": [{"name": f"encroach:voice/caravan/{vid}", "attenuation_distance": 20}]}
    sj["voice." + vid + ".mask"] = {"sounds": [{"name": f"encroach:voice/caravan/{vid}_mask", "attenuation_distance": 20}]}
json.dump(sj, open(SJ, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

arr = ", ".join('"%s"' % v for v in ids)
open(JAVA, "w", encoding="utf-8").write(f'''package com.example.encroach.caravan.dialogue;

/** 캐러밴 상인 음성 목록 — tools/caravan/voice/install.py 가 만듦 (손으로 고치지 말 것). 녹음이 있는 대사만 들어감 */
public final class CaravanVoiceIds {{
    private CaravanVoiceIds() {{}}
    public static final String[] IDS = {{{arr}}};
    private static final java.util.Set<String> SET = java.util.Set.of(IDS);
    public static boolean has(String id) {{ return id != null && SET.contains(id); }}
    /** lang 키 → 음성 파일 이름 (음성대본 make_script.py 와 같은 규칙). dlg.caravan.greet.hostile → caravan_greet_hostile, caravan.encroach.line.poor → caravan_bark_poor */
    public static String idFor(String key) {{
        if (key.startsWith("dlg.caravan.")) return "caravan_" + key.substring(12).replace('.', '_');
        if (key.equals("caravan.encroach.line.bye")) return "caravan_bye_1";
        if (key.startsWith("caravan.encroach.line.")) return "caravan_bark_" + key.substring(22).replace('.', '_');
        return null;
    }}
}}
''')
print("음성", len(ids), "개 →", OUT)
