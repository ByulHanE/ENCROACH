"""배포 묶기 → /mnt/user-data/outputs/잠식_업데이트.bat 하나.
 bat 안에 런처(tools/deliver/launcher.ps1, 창 UI)·업데이트 내역(tools/deliver/history.txt, 맨 위 ## 항목 = 이번 업데이트)·새 소스 zip(base64)이 들어 있음.
 더블클릭하면 런처 창이 떠서 백업 → 적용 → 빌드까지. 배포할 때마다 history.txt 맨 위에 새 ## 항목을 추가할 것.
 오브젝트 텍스처(textures/block/prop, 큼)는 바뀌었을 때만 encroach_tex_N.zip 으로 따로 만들고(조각마다 23MB 이하),
 바뀌지 않았으면 bat 이 이전 소스의 텍스처를 그대로 옮김.  python3 tools/pack.py --tex 로 텍스처를 강제로 포함."""
import os, sys, zipfile, glob, hashlib, base64, io
ROOT = "/home/claude/encroach"; OUT = "/mnt/user-data/outputs"
TEX = "src/main/resources/assets/encroach/textures/block/prop"
LIMIT = 23 * 1024 * 1024
STAMP = "/home/claude/.encroach_tex_delivered"
# 12/12: GeckoLib 은 assets/*/geo/ 의 .json 을 전부 모델로, animations/ 의 .json 을 전부 애니메이션으로 읽음 → 다른 형식 json 이 섞이면
#  리소스 로드가 깨지고 (모든 리소스팩을 빼고 다시 읽음) 모드 준비가 두 번 돌아 'duplicate' 로 게임이 안 켜짐. 묶기 전에 막음.
_bad = [f for f in glob.glob(f"{ROOT}/src/main/resources/assets/*/geo/**/*.json", recursive=True) if not f.endswith(".geo.json")]
_bad += [f for f in glob.glob(f"{ROOT}/src/main/resources/assets/*/animations/**/*.json", recursive=True) if not f.endswith(".animation.json")]
if _bad: sys.exit("GeckoLib 폴더에 다른 형식 json: " + ", ".join(os.path.relpath(f, ROOT) for f in _bad))          # 마지막으로 보낸 텍스처 해시
BAT = f"{OUT}/잠식_업데이트.bat"
for f in glob.glob(f"{OUT}/encroach_tex_*.zip") + [f"{OUT}/encroach_src_full.zip", f"{OUT}/apply_update.bat", BAT]:
    if os.path.exists(f): os.remove(f)

tex = sorted(glob.glob(f"{ROOT}/{TEX}/*"))
h = hashlib.sha1()
for f in tex: h.update(os.path.basename(f).encode()); h.update(open(f, "rb").read())
th = h.hexdigest()
send_tex = "--tex" in sys.argv or not os.path.exists(STAMP) or open(STAMP).read().strip() != th
names = []
if send_tex:
    parts, cur, size = [], [], 0
    for f in tex:
        s = os.path.getsize(f)
        if cur and size + s > LIMIT: parts.append(cur); cur, size = [], 0
        cur.append(f); size += s
    if cur: parts.append(cur)
    for i, p in enumerate(parts, 1):
        n = f"encroach_tex_{i}.zip"; names.append(n)
        with zipfile.ZipFile(f"{OUT}/{n}", "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
            for f in p: z.write(f, os.path.relpath(f, ROOT))
    open(STAMP, "w").write(th)

PARTS = "/home/claude/.encroach_tex_parts"                  # 마지막으로 만든 텍스처 묶음 이름들
if send_tex: open(PARTS, "w").write("\n".join(names))
parts_all = [l for l in open(PARTS).read().split("\n") if l.strip()] if os.path.exists(PARTS) else []
buf = io.BytesIO()
with zipfile.ZipFile(buf, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
    for top in ("src", "tools", "README.md", "build.gradle"):        # build.gradle: Create 연동 (12/7)
        base = f"{ROOT}/{top}"
        files = [base] if os.path.isfile(base) else [os.path.join(d, f) for d, _, fs in os.walk(base) for f in fs]
        for f in files:
            r = os.path.relpath(f, ROOT)
            if r.startswith(TEX + "/") or "__pycache__" in r or r.startswith("tools/reference/") or r.startswith("tools/caravan/out/") or r.startswith(("tools/mobdocs/interchange/baked/", "tools/mobdocs/interchange/results/", "tools/mobdocs/interchange/도면_v6/", "tools/mobdocs/interchange/도면_v7/", "tools/mobdocs/interchange/도면_v8/", "tools/mobdocs/interchange/도면_v9/", "tools/mobdocs/interchange/도면_v10/", "tools/mobdocs/interchange/도면_v13/")): continue   # 인터체인지 굽기 · 결과지 · 도면(크고 PC 미리보기에 따로)   # 캐러밴 미리보기 영상(110MB)은 PC 미리보기 폴더에 따로 있음   # 참고 이미지는 PC 의 reference 폴더에 따로 있음
            z.write(f, r)
    z.writestr("tex_needed.txt", "\r\n".join(names) + "\r\n")
    # 텍스처 확인용 (요구 #170): 지금 오브젝트 텍스처 전체 목록 + 마지막으로 만든 텍스처 묶음 이름 — 런처가 빠진 텍스처를 찾으면 묶음에서 다시 채움
    # 요구 #182: 이름 + SHA1 — 건너뛴 업데이트에서 '내용만 바뀐' 텍스처(모델 UV 가 바뀐 아틀라스)도 찾아 다시 채움
    z.writestr("tex_manifest.txt", "\r\n".join(os.path.basename(f) + "|" + hashlib.sha1(open(f, "rb").read()).hexdigest().upper() for f in tex) + "\r\n")
    z.writestr("tex_parts.txt", "\r\n".join(parts_all) + "\r\n")
b64 = base64.encodebytes(buf.getvalue()).decode().replace("\n", "\r\n")
head = open(f"{ROOT}/tools/deliver/header.bat", encoding="utf-8").read().replace("\r\n", "\n").replace("\n", "\r\n")
ps = open(f"{ROOT}/tools/deliver/launcher.ps1", encoding="utf-8").read().replace("\r\n", "\n").replace("\n", "\r\n")
import datetime
notes = open(f"{ROOT}/tools/deliver/history.txt", encoding="utf-8").read().strip().replace("\r\n", "\n").replace("\n", "\r\n")
# 내역 보호: 항목 수가 지난번보다 줄면 멈춤 (예전에 파일을 덮어써 내역이 지워진 적 있음) + 마지막 내역 사본 보관
HCOUNT = "/home/claude/.encroach_history_count"
n_now = notes.count("## ")
n_last = int(open(HCOUNT).read().strip()) if os.path.exists(HCOUNT) else 0
if n_now < n_last and "--allow-shrink" not in sys.argv:
    sys.exit(f"history.txt 항목이 줄었음 ({n_last} → {n_now}). 내역이 지워졌는지 확인 (/home/claude/.encroach_history_last.txt). 일부러면 --allow-shrink")
open(HCOUNT, "w").write(str(n_now))
open("/home/claude/.encroach_history_last.txt", "w", encoding="utf-8").write(notes)
stamp = (datetime.datetime.now(datetime.timezone.utc) + datetime.timedelta(hours=9)).strftime("%Y-%m-%d %H:%M")
txt = "STAMP=" + stamp + "\r\n" + notes + "\r\n"
for m in ("::ZIP", "::PS1", "::TXT"): assert m not in ps and m not in txt
with open(BAT, "wb") as o:                                  # UTF-8 (BOM 없음 — 있으면 첫 줄이 깨짐)
    o.write((head + "::PS1\r\n" + ps + "::TXT\r\n" + txt + "::ZIP\r\n" + b64).encode("utf-8"))
for n in [BAT] + [f"{OUT}/{n}" for n in names]: print(os.path.basename(n), os.path.getsize(n))
print("textures:", "포함 (" + ", ".join(names) + ")" if send_tex else "안 바뀜 → bat 하나만")
