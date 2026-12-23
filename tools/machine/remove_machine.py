"""Create 기계 하나 빼기 (12/9 · 61): python3 tools/machine/remove_machine.py KIND id [partial_id]
자바(Machines · Recipes · MachineBE · MachineBlock · MachineScreen · MachineClient) · 도구(build.py · models36.py) · 리소스 · 이름표 · 곡괭이 태그에서 지움.
지우기 전 백업은 따로 할 것. 끝나면 남은 흔적을 출력함."""
import re, sys, ast, json, glob, os, subprocess
ROOT = "/home/claude/encroach"
KIND, ID = sys.argv[1], sys.argv[2]
PART = sys.argv[3] if len(sys.argv) > 3 else None
M = f"{ROOT}/src/main/java/com/example/encroach/compat/create/machine/"

def ed(p, fn):
    s = open(p, encoding="utf-8").read(); n = fn(s)
    if n != s: open(p, "w", encoding="utf-8").write(n); print("수정", os.path.basename(p))

def case_block(s, name):
    """'case NAME -> {' 블록 (같은 들여쓰기의 '}' 까지) 지우기 + 한 줄 case 지우기 + 여러 이름 case 에서 이름만 빼기"""
    while True:
        m = re.search(r"\n( +)case %s -> \{" % name, s)
        if not m: break
        ind = m.group(1)
        end = s.index("\n" + ind + "}", m.end()) + len("\n" + ind + "}")
        s = s[:m.start()] + s[end:]
    s = re.sub(r"\n +case %s -> [^{\n][^\n]*" % name, "", s)
    s = re.sub(r"(case [A-Z_, ]*?), %s\b" % name, r"\1", s)
    s = re.sub(r"(case )%s, " % name, r"\1", s)
    return s

def java(s):
    s = re.sub(r'\n +%s\("%s"[^\n]*' % (KIND, ID), "", s)
    s = case_block(s, KIND)
    if PART: s = re.sub(r'\n +MOVING\.put\(Kind\.%s, part\("%s"\)\);' % (KIND, PART), "", s)
    return s
for f in glob.glob(M + "*.java"): ed(f, java)

def build(s):
    s = re.sub(r',?\s*"%s": "%s"' % (ID, PART or "@@"), "", s) if PART else s
    s = re.sub(r' ?"%s": "[^"]*",' % ID, "", s)
    s = re.sub(r'\n\s*"%s": "[^\n]*?",(?=\n)' % ID, "", s)
    s = re.sub(r'\n    "%s": \(\[[^\n]*' % ID, "", s)
    s = re.sub(r', "%s"(?=[,)\]])' % ID, "", s); s = re.sub(r'"%s", ' % ID, "", s)
    ast.parse(s); return s
ed(f"{ROOT}/tools/machine/build.py", build)

def models(s):
    for fn in [ID] + ([PART] if PART else []):
        if "    def %s(" % fn not in s: continue
        k = s.index("    def %s(" % fn); i = s.rfind("\n    @", 0, k) + 1
        nxt = [x for x in (s.find("\n    @", k), s.find("\n    def ", k + 10), s.find("\n    # ═", k)) if x != -1]
        j = min(nxt) + 1 if nxt else len(s)
        s = s[:i] + s[j:]
    ast.parse(s); return s
ed(f"{ROOT}/tools/machine/models36.py", models)

R = f"{ROOT}/src/main/resources"
for f in glob.glob(R + f"/**/*{ID}*", recursive=True):
    if os.path.isfile(f): os.remove(f); print("지움", f[len(R) + 1:])
for f in ("ko_kr", "en_us"):
    q = f"{R}/assets/encroach/lang/{f}.json"; j = json.load(open(q, encoding="utf-8"))
    d = [k for k in j if ID in k]
    for k in d: del j[k]
    json.dump(j, open(q, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
q = f"{R}/data/minecraft/tags/block/mineable/pickaxe.json"; j = json.load(open(q))
j["values"] = [v for v in j["values"] if ID not in (v["id"] if isinstance(v, dict) else v)]; json.dump(j, open(q, "w"), indent=2)
print("남은 흔적:", subprocess.run(["grep", "-rn", f"{KIND}\\|{ID}", f"{ROOT}/src", f"{ROOT}/tools/machine/build.py", f"{ROOT}/tools/machine/models36.py"], capture_output=True, text=True).stdout[:800] or "없음")
