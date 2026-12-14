"""mods.lock.json 에서 compile=true 인 외부 모드 jar 를 고정 주소에서 받아 libs/ 에 넣고 sha1 을 확인한다.
확인값이 다르면 빌드를 멈춘다 (다른 버전이 섞이지 않게)."""
import hashlib, json, os, sys, urllib.request
lock = json.load(open('mods.lock.json', encoding='utf-8'))
os.makedirs('libs', exist_ok=True)
for m in lock['mods']:
    if not m.get('compile'): continue
    dst = os.path.join('libs', m['file'])
    req = urllib.request.Request(m['url'], headers={'User-Agent': 'ByulHanE/ENCROACH build (github actions)'})
    data = urllib.request.urlopen(req, timeout=300).read()
    got = hashlib.sha1(data).hexdigest()
    if got != m['sha1']:
        sys.exit(f"{m['name']} 확인값 다름: 목록 {m['sha1']} / 받은 파일 {got} — 빌드 중단")
    open(dst, 'wb').write(data)
    print(f"{m['name']} {m['version']} 받음 ({len(data)//1024} KB, sha1 확인)")
