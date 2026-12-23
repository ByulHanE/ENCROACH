"""글록 18C 2단계 학습 그림 (요구 #302)."""
import glob
from PIL import Image, ImageDraw, ImageFont
FB = [f for f in glob.glob('/usr/share/fonts/**/*CJK*Bold*', recursive=True)][0]
FR = [f for f in glob.glob('/usr/share/fonts/**/*CJK*', recursive=True) if 'Bold' not in f][0]
FT, F, FS = ImageFont.truetype(FB, 34), ImageFont.truetype(FB, 22), ImageFont.truetype(FR, 18)
img = Image.new('RGB', (1640, 1500), (232, 228, 216)); d = ImageDraw.Draw(img)
d.text((30, 16), '글록 18C — 2단계 학습 (실총 자료 · TaCZ 글록 17 비교 · 수치 초안)', font=FT, fill=(25, 25, 25))
d.text((30, 60), '자료: 제조사 공개 제원 · 사진 검색 35장(옆 · 비스듬 · 위 · 긴 탄창) · TaCZ 기본 팩 tacz:glock_17 (수치 · 비율만 참고, 파일 복사 없음)', font=FS, fill=(70, 70, 70))
g = Image.open(glob.glob('/tmp/claude-tool-results/*/mcp-remote-devices-blob-1796547627435-9ktk6n-*.jpg')[0]).convert('RGB').crop((0, 0, 800, 330))
img.paste(g.resize((800, 330)), (30, 100)); d.text((30, 434), '사진 자료 (검색 35장 중 일부)', font=FS, fill=(40, 40, 40))
p = Image.open('/mnt/user-data/outputs/원거리_참고3면도_pistol.png').convert('RGB')
W, H = p.size; sx = W / 896
c = p.crop((int(12 * sx), int(62 * sx), int(440 * sx), int(278 * sx))); c.thumbnail((760, 400))
img.paste(c, (850, 100)); d.text((850, 100 + c.height + 4), 'TaCZ tacz:glock_17 (같은 축척 참고)', font=FS, fill=(40, 40, 40))
y = 480
d.text((30, y), '실총 글록 18C 제원', font=F, fill=(30, 30, 30))
rows = [('구경', '9×19mm (TaCZ tacz:9mm)'), ('전체 길이 · 총열', '약 186~204mm · 114mm'), ('너비 · 높이', '약 32~34mm · 약 138mm (탄창 포함)'),
        ('무게', '590g (탄창 없음) · 670g (빈 탄창)'), ('장탄', '기본 19 (17) · 선택 24 / 31 / 33'), ('발사 속도', '분당 1,100~1,300 (초당 약 20발)'),
        ('사격 모드', '조정간: 슬라이드 뒤 왼쪽 — 위 = 단발, 아래 = 연발'), ('18C 특징', '총열 위 보정 구멍 4개 + 슬라이드 앞 위 열쇠구멍 모양 창 → 총구 들림 줄임')]
for k, (a, b) in enumerate(rows):
    d.text((40, y + 36 + k * 30), a, font=FS, fill=(60, 60, 60)); d.text((260, y + 36 + k * 30), b, font=FS, fill=(25, 25, 25))
y = 790
d.text((30, y), 'TaCZ 글록 17 수치 (참고)', font=F, fill=(30, 30, 30))
t2 = ['피해 6 (18칸 7 · 45칸 5 · 그 밖 4) · 머리 ×1.5 · 방어 무시 0 · 탄속 150(→300)', '분당 400 · 단발 · 17발 (확장 20/25/30) · 무게 1kg',
      '재장전 탄 남음 1.05 / 1.5 · 빈 탄창 1.63 / 1.88 · 꺼냄 0.32 · 넣음 0.35 · 조준 0.16', '부착물: 권총 조준기 · 권총 총구 · 가벼운 확장 탄창 · 권총 레이저']
for k, s in enumerate(t2): d.text((40, y + 36 + k * 30), s, font=FS, fill=(25, 25, 25))
y = 960
d.text((30, y), '잠식 글록 18C 수치 초안 (질문 답에 따라 조정)', font=F, fill=(30, 30, 30))
t3 = ['탄 tacz:9mm · 연발 분당 1,200 + 단발 · 기본 19발 · 확장 탄창 24 / 31 / 33 · closed_bolt',
      '피해 6 (가까이 7 · 멀리 4) · 머리 ×1.5 → 감염 인간 머리 1~2발 · 흉부 3~4발 (글록 17 과 같은 탄)',
      '반동: 단발은 글록 17 정도, 연발은 위로 크게 튐 (보정 구멍으로 조금 줄임) · 연발 퍼짐 큼',
      '재장전 탄 남음 약 1.5초 · 빈 탄창 약 1.9초 (빈 총은 슬라이드가 뒤로 걸림 → 멈치) · 무게 0.7kg · 격자 2×1',
      '모델: 큐브 200~400 (TaCZ 권총 206~611) · 텍스처 TaCZ 기준 · 상표 · 글자 없음 · 슬라이드 · 조정간 · 방아쇠 · 탄창 멈치 따로 뼈',
      '동작: 꺼내기 · 사격(슬라이드 왕복) · 연발 · 재장전 2종 · 살펴보기 2종 · 조정간 전환 · 넣기 / 소리: TaCZ 글록 17 소리 id 를 가리킴']
for k, s in enumerate(t3): d.text((40, y + 36 + k * 30), s, font=FS, fill=(25, 25, 25))
y = 1180
d.text((30, y), '정할 것 (질문)', font=F, fill=(150, 40, 30))
for k, s in enumerate(['1. 외형 — 새것(깨끗한 검정) / 오래 쓴 것 / 다른 색', '2. 기본 탄창 — 19발 기본 + 확장 / 33발 긴 탄창을 기본으로',
                       '3. 아이템 이름 — "글록 18C" 그대로 / 지어낸 이름 (모델에는 어느 쪽이든 상표 · 글자 없음)', '4. 얻는 법 — 전리품만 (지금까지처럼) / 총기 제작대 제작법도']):
    d.text((40, y + 36 + k * 30), s, font=FS, fill=(25, 25, 25))
img.save('/mnt/user-data/outputs/글록18C_분석.png'); print('ok')
