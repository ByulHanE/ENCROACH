"""릴리스에 올릴 manifest.json · history.txt · notes.md 를 dist/release/ 에 만든다.
런처는 releases/latest/download/manifest.json 을 읽어 무엇을 받을지 정함."""
import glob, hashlib, json, os, re, shutil, sys
repo = os.environ.get('GITHUB_REPOSITORY', 'ByulHanE/ENCROACH')
ver = sys.argv[1]
out = 'dist/release'; os.makedirs(out, exist_ok=True)
def sha1(p): return hashlib.sha1(open(p, 'rb').read()).hexdigest()

jars = [j for j in glob.glob('dist/mod/encroach-*.jar') if not j.endswith('-sources.jar')]
if len(jars) != 1: sys.exit(f'모드 jar 를 하나로 정하지 못함: {jars}')
jar = jars[0]; jar_name = f'encroach-{ver}.jar'
shutil.copy(jar, os.path.join(out, jar_name))
exe = 'dist/launcher/EncroachLauncher.exe'
shutil.copy(exe, os.path.join(out, 'EncroachLauncher.exe'))

lock = json.load(open('mods.lock.json', encoding='utf-8'))
cfg = json.load(open('launcher/config.json', encoding='utf-8'))
base = f'https://github.com/{repo}/releases/download/v{ver}/'
mods = []
for m in lock['mods']:
    if not m.get('url') or not m.get('sha1'):
        print(f"주의: {m['name']} 받는 주소가 없어 런처 목록에서 빠짐"); continue
    mods.append({'name': m['name'], 'file': m['file'], 'url': m['url'], 'sha1': m['sha1']})
manifest = {
    'version': ver,
    'minecraft': lock['minecraft'],
    'neoforge': lock['neoforge'],
    'reportUrl': cfg.get('reportUrl', ''),
    'mod': {'name': '잠식', 'file': jar_name, 'url': base + jar_name, 'sha1': sha1(jar)},
    'mods': mods,
    'launcher': {'version': open('launcher/version.txt').read().strip(), 'file': 'EncroachLauncher.exe',
                 'url': base + 'EncroachLauncher.exe', 'sha1': sha1(exe)},
}
json.dump(manifest, open(os.path.join(out, 'manifest.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)

hist = [l for l in open('tools/deliver/history.txt', encoding='utf-8').read().splitlines() if not l.startswith('!')]
open(os.path.join(out, 'history.txt'), 'w', encoding='utf-8').write('\n'.join(hist).strip() + '\n')
# 릴리스 설명 = 맨 위 버전 한 칸
sec, started = [], False
for l in hist:
    if l.startswith('## '):
        if started: break
        started = True; continue
    if started: sec.append(l)
open('dist/notes.md', 'w', encoding='utf-8').write('\n'.join(sec).strip() + '\n')
print(json.dumps({k: v for k, v in manifest.items() if k != 'mods'}, ensure_ascii=False, indent=1), f'외부 모드 {len(mods)}개')
