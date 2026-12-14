"""PC build.ps1 의 TacGear 단계와 같게: TacGear/tacgear_src.zip 을 src/main 에 풀고,
build.gradle · neoforge.mods.toml 에 [TacGear] 덧붙임 파일을 (아직 없으면) 붙인다."""
import os, zipfile
z = 'TacGear/tacgear_src.zip'
if not os.path.exists(z):
    print('TacGear 없음 — 건너뜀'); raise SystemExit
zipfile.ZipFile(z).extractall('src/main')
for target, add in (('build.gradle', 'TacGear/build_gradle_add.txt'), ('src/main/templates/META-INF/neoforge.mods.toml', 'TacGear/mods_toml_add.txt')):
    txt = open(target, encoding='utf-8').read()
    if '[TacGear]' not in txt:
        open(target, 'w', encoding='utf-8').write(txt.rstrip() + '\n' + open(add, encoding='utf-8-sig').read())
print('TacGear 넣음')
