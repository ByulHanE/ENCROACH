"""mods.lock.json 에서 받는 주소가 없는 모드를 공식 배포처(Modrinth → CurseForge)에서 파일 이름으로 찾아 주소 · sha1 을 출력한다.
버전은 바꾸지 않음 — 파일 이름이 정확히 같은 것만."""
import hashlib, json, re, sys, urllib.parse, urllib.request
UA = {'User-Agent': 'ByulHanE/ENCROACH mod resolver (github actions)'}
def get(url, raw=False):
    r = urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=120).read()
    return r if raw else json.loads(r)
lock = json.load(open('mods.lock.json', encoding='utf-8'))
out = {}
for m in lock['mods']:
    if m.get('url'): continue
    found = None
    q = urllib.parse.quote(m['name'])
    facets = urllib.parse.quote('[["versions:1.21.1"]]')
    try:
        hits = get(f"https://api.modrinth.com/v2/search?query={q}&facets={facets}&limit=8")['hits']
    except Exception as e:
        hits = []; print('search fail', m['name'], e)
    hits = [{'project_id': x, 'slug': x} for x in m.get('mr_slugs', [])] + hits
    q2 = urllib.parse.quote(m['file'].split('-')[0].replace('_', ' '))
    try: hits += get(f"https://api.modrinth.com/v2/search?query={q2}&limit=8")['hits']
    except Exception: pass
    for h in hits:
        try: vers = get(f"https://api.modrinth.com/v2/project/{h['project_id']}/version")
        except Exception: continue
        for v in vers:
            for f in v['files']:
                if f['filename'] == m['file']:
                    found = dict(source='modrinth', project=h['slug'], version_id=v['id'], url=f['url'], sha1=f['hashes']['sha1']); break
            if found: break
        if found: break
    if not found:
        slugs = [re.sub(r'[^a-z0-9]+', '-', m['name'].lower()).strip('-')] + m.get('cf_slugs', [])
        for s in slugs:
            try: d = get(f"https://api.cfwidget.com/{s}" if s.isdigit() else f"https://api.cfwidget.com/minecraft/mc-mods/{s}")
            except Exception as e: print('cf fail', s, e); continue
            for f in d.get('files', []):
                if f.get('name') == m['file']:
                    fid = f['id']; url = f"https://mediafilez.forgecdn.net/files/{fid//1000}/{fid%1000}/{urllib.parse.quote(m['file'])}"
                    data = get(url, raw=True)
                    found = dict(source='curseforge', project=s, file_id=fid, url=url, sha1=hashlib.sha1(data).hexdigest()); break
            if found: break
    print(('OK  ' if found else 'MISS'), m['name'], m['file'])
    if found: out[m['file']] = found
print('RESULT_JSON=' + json.dumps(out, ensure_ascii=False))
# rerun
