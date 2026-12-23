"""LR Tactical 의료 소모품 9종 → 잠식 회복도구 데이터 · 프롬프트 문서 생성.

입력: /tmp/lrc/lr_consumable_data.json, /tmp/lrc/sizes.json (lrtactical jar 를 /tmp/lr 에 풀고 collect.py · sizes.py 로 뽑은 것)
출력: tools/gundocs/잠식_회복도구_데이터_프롬프트.md
원작 팩은 All Rights Reserved — 이 문서는 수치 · 이름 · 구성 설명만 적고 원작 파일은 복사하지 않음.
"""
import json, os, sys

D = json.load(open('/tmp/lrc/lr_consumable_data.json'))
S = json.load(open('/tmp/lrc/sizes.json'))
SND = D['_sounds']
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '잠식_회복도구_데이터_프롬프트.md')
CM = 2.2  # 1 geo 단위 ≈ 2.2cm (1인칭 팔 굵기 4단위 = 실제 아래팔 약 9cm)

ORDER = ['blood_pack', 'ai2', 'carfak', 'amoxycillin', 'ibuprofen', 'goldenstar', 'vaseline', 'cms', 'surv12']
EN = {'blood_pack': ('Blood Pack', 'Emergency transfusion, quickly restores health and hunger.'),
      'ai2': ('AI-2 Medkit', 'Soviet standard medkit, stops bleeding quickly.'),
      'amoxycillin': ('Amoxicillin', 'Antibiotic for treating infections.'),
      'carfak': ('CAR First Aid Kit', 'Combat first aid kit for moderate injuries.'),
      'cms': ('CMS Surgical Kit', 'Surgical kit, removes all negative effects.'),
      'goldenstar': ('Golden Star Balm', 'Relieves a variety of discomforts.'),
      'ibuprofen': ('Ibuprofen', 'Relieves pain and cures negative effects.'),
      'surv12': ('Surv12 Field Surgical Kit', 'Field surgical kit for severe injuries.'),
      'vaseline': ('Vaseline', 'Grants resistance when applied.')}
ZH = {'blood_pack': ('血包', '紧急输血，快速恢复生命与饥饿。'), 'ai2': ('AI-2 急救包', '苏军标准急救包，快速止血。'),
      'amoxycillin': ('阿莫西林', '阿莫西林，抗生素消炎。'), 'carfak': ('CAR 急救包', '战斗急救包，处理中度伤势。'),
      'cms': ('CMS 手术包', '手术包，清除一切负面效果。'), 'goldenstar': ('金星万金油', '万金油，缓解多种不适。'),
      'ibuprofen': ('布洛芬', '布洛芬，镇痛并缓解负面状态。'), 'surv12': ('Surv12 野战手术包', '野战手术包，重伤急救。'),
      'vaseline': ('凡士林', '凡士林，涂抹后获得抗性。')}

# ---------------------------------------------------------------- 손으로 쓴 항목별 내용
I = {}

I['blood_pack'] = dict(
    ko='혈액팩', ko_new='혈액팩', ko_desc='응급 수혈. 체력과 배고픔을 빠르게 채운다.',
    name_note='상표 아님 — 그대로 씀',
    real='병원 · 군 응급용 전혈/적혈구 백. PVC 납작 주머니에 피가 차 있고, 위쪽에 걸이 구멍 · 아래쪽에 수혈 포트 2~3개(고무 마개 · 비닐 꼬리), 옆에 채혈관 꼬리가 감겨 있음. 앞면에 흰색/베이지 정보 라벨(바코드 칸 · 혈액형 칸).',
    real_cm=(1.5, 13.0, 23.0), real_note='450mL 백 기준: 가로 13 · 세로 23 · 찬 상태 두께 1.5~2.5cm, 포트 길이 2~3cm',
    look='납작한 투명 주머니(회청색 테두리) 안에 검붉은 피, 앞면 베이지 라벨, 양 끝에 포트(빨간 끝), 옆에 작은 탭. 오른손 하나로 듦.',
    move='`bone` = 위쪽 포트(튜브 입구) — 사용 동작에서 따로 움직임(포트를 입/몸 쪽으로 꺾음). 나머지는 주머니 통째(`blood_pack`).',
    model=[
        '주머니 몸통: 두께 0.7 × 높이 5.9 × 길이 10.5 단위(=1.5 × 13 × 23cm). 가장자리 0.25단위 테두리 띠(열접착 부분)는 몸통보다 0.1 얇게 · 투명 회청색.',
        '피 부분: 테두리 안쪽 0.3단위 들어간 볼록 상자 2단(가운데 0.8 두께 → 가장자리 0.55) — 납작한 베개처럼 가운데가 불룩하게.',
        '라벨: 앞면(+x)에 0.02 띄운 얇은 판 3.8 × 5.0, 베이지. 글자 없이 칸 나눔 줄(어두운 줄 3개)과 혈액형 칸(빈 네모)만.',
        '위쪽 걸이: 길이 방향 끝 가운데에 구멍 뚫린 탭(0.15 두께 · 1.4 × 0.8, 구멍 0.5 × 0.3).',
        '아래쪽 포트 2개: 지름 0.35 · 길이 1.2 원기둥(8각 근사) + 끝 빨간 고무 마개 0.45 × 0.3. 포트 1개는 `bone` 뼈에 넣어 따로 움직이게.',
        '채혈관 꼬리: 지름 0.18 비닐관이 옆면을 따라 접혀 붙음(직선 3토막, 붉은 속).',
        '뼈: `root` → `R`(오른손 묶음) → `righthand` · `blood_pack`(몸통 · 라벨 · 걸이 · 포트1 · 관) → `bone`(포트2, 회전 중심 = 포트 뿌리). `lefthand`(쓰지 않지만 뼈는 둠). `camera`, `views/idle_view`.',
        '텍스처 64×64 (1단위 = 4px). 큐브 목표 30 이하.'],
    palette='투명 비닐 #9fb6bf(반투명 느낌은 밝은 테두리 + 안쪽 어두운 피로 표현) · 피 #4c0707 / #6d220f / 하이라이트 #8a2a1c · 라벨 #c8bc9c · 줄 #5f5040 · 고무 마개 #b02a20',
    views='정면(라벨 면) · 오른쪽 옆(두께 · 포트) · 위(걸이 탭) + 사용 중 포트 꺾인 모습 작은 그림',
    anim=dict(
        draw=[('0.00', '화면 아래에서 오른손이 주머니를 쥐고 올라옴(세로로 세운 상태)'), ('0.27', '가슴 앞 오른쪽 아래에 멈춤 — idle 자세')],
        idle='주머니를 세워 들고 숨쉬기 정도로 아주 작게 흔들림(오른손만). 왼손은 화면 밖.',
        use=[('0.00', 'idle 자세'), ('0.42', '주머니를 들어 올려 앞을 보게 세움(라벨이 보임)'),
             ('0.84', '오른팔을 크게 들어 주머니를 얼굴 앞으로 — 팔이 화면을 가림(포트를 입에 대거나 몸에 꽂는 장면)'),
             ('1.26', '다시 내려 세운 채 확인'), ('1.69', '주머니를 눕혀 앞으로 내밀고 포트(`bone`)를 아래로 꺾음 — 수혈 시작'),
             ('2.11~2.53', '눕힌 채 유지, 아주 조금씩 짜는 흔들림'), ('2.95', '주머니를 가까이 당겨 손바닥으로 꾹 짬(크게 보임)'),
             ('3.37', '비스듬히 들어 남은 피를 짜 내림'), ('3.79', '팔을 다시 얼굴 앞으로 크게 올림(마무리)'),
             ('4.21~4.63', '화면 아래로 내려감 — 끝(스택이 남으면 다시 draw)')],
        inspect=[('0.00~2.93', '주머니를 들어 앞뒤로 돌려 라벨 · 피 양 확인 후 원위치 (원작 소리 없음)')],
        put_away=[('0.00~0.40', '오른손이 주머니를 쥔 채 화면 아래로 내려감')]),
    sounds_new=[('0.42', '비닐 주머니 집어 드는 소리 — 두꺼운 PVC 바스락 + 안의 액체 출렁임', 0.5),
                ('1.69', '포트 마개 뽑는 소리 — 고무 "뽁" 짧게', 0.25),
                ('2.11', '액체가 관으로 흐르는 낮은 꿀렁임 (반복 가능 길이)', 0.9),
                ('2.95', '주머니를 꽉 짜는 비닐 구김 + 꿀렁', 0.7),
                ('3.79', '비닐 접는 소리 마무리', 0.4)],
    sound_note='원작은 사용 · 꺼내기 · 살펴보기 · 넣기 모두 소리 없음. 잠식은 위 5개를 새로 넣는다.',
    body='`HP:120` (부위 체력 크게) · 바닐라 heal 6 은 부위에 고르게 나뉨 — 출혈 자체는 못 막음', npc='쓰러진 동료 살리기(PmcEntity 혈액팩 구조, `Medical.applyKey(대상, "lrtactical:blood_pack")`)')

I['ai2'] = dict(
    ko='AI-2 구급함', ko_new='AI-2 개인 구급함', ko_desc='소련 표준 구급함. 출혈을 빠르게 멎게 한다.',
    name_note='AI-2(АИ-2)는 군 보급품 형식 이름(상표 아님) — 그대로 써도 됨. 상자에 글자 · 별 마크 없이.',
    real='소련/러시아 군 개인 구급함 АИ-2. 주황색 플라스틱 납작 상자(뚜껑 경첩 없이 끼우는 방식), 안에 칸막이 · 주사관(시레타, 짜는 튜브 주사기) 1개 · 알약 통(원통 · 사각) 여러 개. 뚜껑에 볼록 십자 · 마름모 무늬 · 가로 줄.',
    real_cm=(10.0, 2.2, 9.0), real_note='약 10 × 9 × 2.2cm, 주사관 길이 6cm · 지름 0.8cm, 바늘 캡 2cm',
    look='납작한 주황/황토색 사각 상자, 뚜껑 가운데 마름모 + 십자, 위아래 줄무늬. 열면 안에 알록달록한 약통 칸.',
    move='`cap` = 뚜껑(왼쪽 경첩처럼 열림), `injector`/`injector_cap` = 상자 안 주사관과 캡, `injector2`·`injector_cap2`·`injector_cap3` = 오른손에 든 주사관 복제본(꺼낸 뒤 보이는 것). `mag_and_lefthand` = 상자 + 왼손 묶음, `gun_and_righthand` = 오른손 묶음.',
    model=[
        '상자 몸통(`medic`): 4.5 × 1.0 × 4.1 단위(=10 × 2.2 × 9cm). 모서리 0.15 깎은 듯 2단 상자(가장자리 0.85 두께 + 가운데 1.0).',
        '뚜껑(`cap`): 4.5 × 0.3 × 4.1, 회전 중심 = 긴 변 한쪽 끝(경첩 가정, 열림 −110°). 위면 볼록 무늬: 가운데 마름모(1.6 × 1.6, 45° 돌린 판 0.08) 안에 십자(0.4 × 1.2 두 개) · 위아래 가로 띠 2줄(0.25 폭, 0.05 돋음). 글자 없음.',
        '안쪽 칸막이: 높이 0.6 벽 3개(가로 1 · 세로 2)로 칸 4개. 칸마다 약통: 원통형 2개(지름 0.5 · 길이 1.6, 뚜껑색 다르게 빨강/파랑), 사각 통 2개(1.4 × 0.5 × 0.9, 흰색/연두).',
        '주사관(`injector`): 몸통 지름 0.35 · 길이 2.0(말랑한 튜브, 흰/회색) + 목 0.2 + 캡(`injector_cap`) 지름 0.15 · 길이 0.9(빨강). 상자 안 긴 칸에 누움.',
        '오른손 복제본(`injector2`, `injector_cap2`, `injector_cap3`): 같은 모양, `righthand` 아래 — 꺼낸 뒤 손에 보이게, 상자 안 것은 그때 숨김(scale 0).',
        '뼈: `root` → `mag_and_lefthand`(→ `lefthand` · `medic` → `cap` · `injector` → `injector_cap`) / `gun_and_righthand`(→ `righthand` → `injector2` → `injector_cap2` · `injector_cap3`). `camera`, `views/idle_view`(0, 10.575, 14).',
        '텍스처 128×128 (1단위 = 8px). 큐브 목표 60 이하.'],
    palette='상자 주황 #c8782a / 그늘 #9b5a24 / 밝은 면 #e09a48 · 무늬 돋음 #b8641f · 안쪽 #3a2a1c · 약통 흰 #d8d2c0 / 빨강 #a82a22 / 파랑 #2d4f8a / 연두 #8fb04a · 주사관 #c4bca9 · 캡 #b03028',
    views='정면(뚜껑 위면) · 오른쪽 옆(두께) · 뒤(바닥) + 뚜껑 연 위면(칸 · 약통 · 주사관 배치) 1장',
    anim=dict(
        draw=[('0.00', '왼손이 상자를 쥐고 화면 왼쪽 아래에서 올라옴, 오른손은 옆에서 따라 올라옴'), ('0.70', '상자를 가슴 앞 왼쪽에 세워 듦(뚜껑이 보임) — idle')],
        idle='왼손 상자 · 오른손 빈손을 화면 양쪽에 두고 작게 흔들림.',
        use=[('0.00', 'idle'), ('0.42', '오른손이 상자 쪽으로 옴'), ('0.47', '뚜껑(`cap`)을 엄지로 젖혀 엶 — 상자 안 칸이 보임'),
             ('0.84', '오른손을 상자 안에 넣음'), ('1.02', '주사관을 집어 꺼냄(상자 안 주사관 숨기고 `injector2` 보이기)'),
             ('1.26', '오른손을 앞으로 내밀어 캡을 비틂'), ('1.47', '캡(`injector_cap2`)을 뽑음 — 바늘 보임'),
             ('1.68~2.10', '주사관을 화면 오른쪽 아래(허벅지 쪽)로 크게 내림 — 손이 화면 밖으로 거의 나감'),
             ('2.52', '찌르기 직전 손이 다시 보임'), ('2.58', '찌르고 튜브를 짬(짧게 앞뒤로 누르는 반동 2번)'),
             ('2.94~3.36', '주사관을 빼서 손에 든 채 화면 안으로 돌아옴'), ('3.72', '빈 주사관을 상자에 다시 넣음(넣는 순간 `injector2` 숨김)'),
             ('3.78', '오른손이 뚜껑으로 감'), ('4.15~4.20', '뚜껑을 닫음(딸깍)'), ('4.62', '원래 자세로 — 끝')],
        inspect=[('0.00', '상자를 들어 앞뒤로 돌려봄'), ('0.95', '뒤집어서 바닥 확인'), ('3.90', '뚜껑을 살짝 엶'), ('4.67', '뚜껑 닫음'), ('5.25', '원위치')],
        put_away=[('0.00~0.30', '양손이 화면 아래로 빠르게 내려감')]),
    body='`LIGHT_BLEED, HP:60` (출혈 1곳 + 부위 체력 조금)', npc='체력 65% 아래일 때 (PmcEntity.thinkHeal)')

I['carfak'] = dict(
    ko='CAR 구급 가방', ko_new='차량용 구급 가방', ko_desc='전투용 구급 가방. 중간 정도 부상을 치료한다.',
    name_note='"CAR" 는 원작에서 차량용(car) 구급 가방 뜻으로 보이는 이름. 상표 문제는 적지만 잠식 이름은 "차량용 구급 가방" 권장.',
    real='차에 싣는 지퍼식 구급 파우치. 질긴 나일론 천 사각 가방, 위 · 옆을 도는 큰 지퍼 + 당김 고리, 앞면에 흰 십자 패치 · 반사 띠 2줄. 안에 붕대 · 거즈 · 테이프.',
    real_cm=(22.0, 7.0, 15.0), real_note='약 22 × 15 × 7cm, 붕대 롤 지름 2.5 · 폭 6cm',
    look='검붉은(와인색) 천 가방, 위면 흰 십자 + 가로 줄무늬, 둘레 지퍼와 당김 고리. 오른손에 붕대 롤 하나.',
    move='`bag_front` = 앞쪽 반(지퍼 열면 젖혀짐) → `zipper` → `chain`(당김 고리), `bag_back` = 뒤쪽 반, `bandage` → `bone` = 오른손에 든 붕대와 풀린 끝. `mag_and_lefthand`(가방 + 왼손), `gun_and_righthand`(오른손).',
    model=[
        '가방(`medic`): 10.0 × 3.2 × 6.8 단위(=22 × 7 × 15cm). 앞뒤 반(`bag_front`, `bag_back`) 각 1.6 두께로 나눠 지퍼선에서 열리게. 모서리는 0.2 둥근 느낌(가장자리 띠 상자 한 겹 덧댐, 0.1 작게).',
        '지퍼: 둘레를 도는 0.12 × 0.12 이빨 띠(어두운 회색) + 지퍼 머리(`zipper`) 0.8 × 0.25 × 0.4 + 당김 고리(`chain`) 0.6 × 0.12 × 0.25(끈 고리 모양 2큐브).',
        '앞면 패치: 가운데 십자(흰색 2.4 × 0.7 두 개 겹침, 0.03 돋음). 빨간 십자-흰 바탕 조합(적십자 표장)은 쓰지 않음 — 천 색 바탕에 흰 십자 또는 초록 바탕 흰 십자(응급 표준 표시).',
        '반사 띠: 십자 위아래 회색 띠 2줄(0.3 폭).',
        '옆 손잡이 끈: 짧은 고리 0.15 두께 1개(위쪽).',
        '붕대(`bandage`): 롤 지름 1.1 · 폭 2.7 (8각 근사 원기둥) 흰색, 풀린 끝(`bone`) 2.5 × 0.5 × 0.8 얇은 판 — 감는 동작에서 길게 펴짐.',
        '안쪽(열렸을 때 보이는 면): 어두운 안감 + 고무줄 고리 2개.',
        '뼈: `root` → `mag_and_lefthand`(→ `lefthand` · `medic` → `bag_front` → `zipper` → `chain` / `bag_back`) / `gun_and_righthand`(→ `righthand` → `bandage` → `bone`). `camera`, `views/idle_view`.',
        '텍스처 128×128. 큐브 목표 40 이하.'],
    palette='천 와인색 #68271c / 그늘 #4e1b12 / 밝은 면 #7e392d · 지퍼 #271815 · 십자 #e6e0d8 · 반사 띠 #b19a94 · 안감 #2a1c18 · 붕대 #e8e2d6 / 그늘 #b8ae9e',
    views='정면(십자 면) · 오른쪽 옆(지퍼 · 두께) · 위(손잡이) + 지퍼 열고 젖힌 모습 1장 · 붕대 롤 단품',
    anim=dict(
        draw=[('0.00', '왼손이 가방을 들고 올라옴, 오른손 따라옴'), ('0.57', '가방 세워 든 idle')],
        idle='가방 왼손, 오른손 빈손. `inspect` 는 원작에서 loop(대기 흔들림과 같은 용도).',
        use=[('0.00', 'idle'), ('0.43', '오른손이 지퍼 당김 고리를 잡고 지퍼를 둘러 엶(`zipper` 이동 · `bag_front` 젖힘)'),
             ('0.57', '가방을 기울여 안을 보임'), ('0.97', '안에서 붕대 롤을 꺼냄'), ('1.15~1.72', '붕대를 오른손에 들고 가방은 왼쪽으로 치움'),
             ('2.29', '양손이 화면 아래 가운데로 모임 — 붕대를 왼팔/몸에 댐'), ('2.40', '붕대 감기 시작(롤이 원을 그리며 3바퀴, 풀린 끝 `bone` 길어짐)'),
             ('2.86~3.44', '계속 감음 — 팔이 화면 아래쪽에서 크게 원 운동'), ('3.88', '두 번째 감기(빠르게 2바퀴) + 당겨 조임'),
             ('4.01~5.16', '끝을 눌러 붙이고 손바닥으로 문지름'), ('5.65', '손을 떼고 화면 아래로 내림'), ('5.73~6.30', '원위치로 돌아옴 — 끝')],
        inspect=[('loop', '원작 inspect 는 길이 없는 반복(대기 흔들림) — 잠식은 가방을 돌려보는 2.5초 동작을 새로 만들어도 됨')],
        put_away=[('0.00~0.30', '양손 내려감')]),
    body='`LIGHT_BLEED:2, HP:60` (지금 기본 표: `LIGHT_BLEED`)', npc='체력 35% 아래일 때')

I['amoxycillin'] = dict(
    ko='아목시실린', ko_new='아목시실린(항생제)', ko_desc='감염을 치료하는 항생제.',
    name_note='일반 약 성분 이름(상표 아님) — 그대로 씀. 상자에 제약사 글자 · 로고 없이.',
    real='항생제 캡슐 상자. 얇은 종이 상자(뚜껑 날개를 접어 끼움) 안에 알루미늄 블리스터(캡슐 10알, 2줄×5) 1~2장.',
    real_cm=(6.0, 2.0, 11.0), real_note='상자 약 11 × 6 × 2cm, 블리스터 10 × 4.5 × 0.6cm, 캡슐 길이 2.1 · 지름 0.75cm',
    look='흰 상자에 파란 인쇄, 옆면 진회색. 열면 블리스터(은색 판에 캡슐 줄).',
    move='`box` = 상자, `lid_part1`·`lid_sideL`·`lid_sideR` = 뚜껑 날개 3장(따로 접힘), `pills1` · `pills2`(→`group7`) = 상자 안 블리스터 2장, `pill1~8` = 낱알, `pills_loose_hand` = 손에 쏟은 알, `pills_with_righthand` → `pills_hand` = 오른손이 뺀 블리스터. `box+pill_and_lefthand` = 왼손 묶음.',
    model=[
        '상자(`box`): 2.7 × 0.9 × 5.0 단위(=6 × 2 × 11cm). 종이 상자라 모서리 각지게, 면마다 0.02 띄운 인쇄 판 없이 텍스처로.',
        '뚜껑 날개: 큰 날개(`lid_part1`) 2.65 × 0.85 × 0.05 — 짧은 변 끝에 회전 중심, 옆 작은 날개 2장(`lid_sideL/R`) 0.02 × 0.85 × 0.5.',
        '블리스터(`pills1`, `pills2`): 판 2.0 × 0.05 × 4.5(은색) + 캡슐 볼록 10개(0.35 × 0.25 × 0.95, 2줄 5칸, 투명 플라스틱 돔 느낌). 뒷면 은박 칸 줄.',
        '낱알 캡슐(`pill1~8`): 0.35 × 0.35 × 0.95 두 색 반반(흰 + 연분홍/빨강, 캡슐 반 나눔 줄).',
        '손 복제본: `pills_with_righthand` → `pills_hand`(블리스터 한 장), `pills_loose_hand`(손바닥 위 2알).',
        '뼈: `root` → `amoxycillin` → `box+pill_and_lefthand`(→ `lefthand` · `box` → 날개 3 · `pills1` · `pills2` → `group7`) / `righthand` → `pills_with_righthand` → `pills_hand` · `pills_loose_hand`. `camera`, `views/idle_view`.',
        '텍스처 128×128. 큐브 목표 60 이하.'],
    palette='상자 흰 #dfe3e4 / 그늘 #c3c8c9 · 파란 띠 #2d4f8a · 옆면 진회 #2e2f30 · 은박 #a9adb0 / 어두운 칸 #6e7275 · 캡슐 흰 #eceae2 + 빨강 #a83232',
    views='정면(큰 면) · 오른쪽 옆(두께 · 날개) · 위(뚜껑 끝) + 뚜껑 열고 블리스터 반쯤 뺀 모습 · 블리스터 앞/뒤',
    anim=dict(
        draw=[('0.00', '왼손이 상자를 들고 올라옴(movement1)'), ('1.00', '상자 세워 든 idle')],
        idle='static_idle 0.458초 반복 — 상자 미세 흔들림.',
        use=[('0.00', 'idle'), ('0.52~0.57', '오른손이 뚜껑 날개를 엶 · 블리스터를 집음(천/종이 집는 소리)'), ('0.66', '블리스터를 반쯤 뺌'),
             ('1.27~1.32', '상자를 흔들어 블리스터를 빼냄(흔드는 소리)'), ('1.97', '블리스터를 오른손에 들고 화면 가운데로 — 뒤집어 은박 면'),
             ('2.62', '양손으로 블리스터를 쥐고 엄지로 누름'), ('2.82~2.87', '캡슐 톡 터트려 손바닥에 받음'), ('3.28', '손을 모음'),
             ('3.78~3.83', '손을 입으로 가져감(삼킴) — 손이 화면 아래 가운데에서 위로'), ('3.94~4.59', '블리스터를 다시 상자에 넣음'),
             ('5.03~5.08', '뚜껑 날개를 접어 닫음'), ('5.25~5.91', '상자 원위치로'), ('6.56~7.22', 'idle 로 돌아옴 — 끝')],
        inspect=[('없음', '원작에 inspect 없음 — 잠식은 상자 돌려보기 2초 새로 만들기 선택')],
        put_away=[('0.00~0.67', '상자 든 왼손 내려감(movement2)')]),
    body='부위 효과 없음 (원작 remove: 독 · 시듦 · 멀미 · 나약함). 잠식 감염(균사) 수치가 생기면 "감염 진행 늦춤" 연결 후보', npc='독 · 시듦 · 균사 상태일 때')

I['ibuprofen'] = dict(
    ko='이부프로펜', ko_new='이부프로펜(진통제)', ko_desc='통증을 줄이고 나쁜 효과를 없앤다.',
    name_note='일반 약 성분 이름 — 그대로 씀. 병에 상표 · 글자 없이 색 띠만.',
    real='진통제 플라스틱 약병. 원통 병 + 돌려 여는 뚜껑(아동 보호 캡: 옆에 톱니 홈), 몸통에 라벨 띠.',
    real_cm=(4.0, 8.0, 4.0), real_note='병 지름 4 · 높이 8cm(뚜껑 1.5cm 포함), 알약 지름 1.1 · 두께 0.45cm',
    look='회색 원통형 병(각진 근사), 6각 뚜껑, 몸통에 주황 · 초록 라벨 띠.',
    move='`cap` = 병 뚜껑(병에 붙은 것), `cap2` = 오른손에 든 뚜껑(열린 뒤), `pill` = 오른손에 든 알약. `mag_and_lefthand`(병 + 왼손), `gun_and_righthand`(오른손).',
    model=[
        '병 몸통(`medic`): 지름 1.8 · 높이 3.0 단위(=4 × 6.5cm) — 8각 근사(큐브 4장 45° 돌려 겹침) + 어깨 단(지름 1.6 · 0.2) + 목(지름 1.3 · 0.3).',
        '뚜껑(`cap`): 지름 1.4 · 높이 0.6 — 옆면 톱니 홈 12줄(0.05 깊이 줄을 텍스처 + 얇은 돋음 큐브 6), 윗면 가운데 화살표 홈 없이 매끈.',
        '라벨 띠: 몸통 가운데 높이 1.6 띠(0.02 띄움), 위쪽 주황 띠 0.35 · 아래 초록 띠 0.25, 가운데 흰 칸(글자 없음).',
        '손 복제본: `cap2`(같은 뚜껑), `pill`(0.5 × 0.2 × 0.5 납작 원판 근사, 흰색 · 가운데 나눔 줄).',
        '뼈: `root` → `mag_and_lefthand`(→ `lefthand` · `medic` → `cap`) / `gun_and_righthand`(→ `righthand` → `cap2` · `pill`). `camera`, `views/idle_view`.',
        '텍스처 128×128. 큐브 목표 50 이하.'],
    palette='병 회색 #a4a7af / 그늘 #7d8088 / 밝은 #c7c9d0 · 뚜껑 #f0f0ec 또는 병색 진하게 #91949b · 라벨 주황 #d0782a · 초록 #4f8a3a · 흰 칸 #e8e8e4 · 알약 #f2f0ea',
    views='정면 · 오른쪽 옆 · 위(뚜껑 톱니) + 뚜껑 연 모습 · 알약 확대',
    anim=dict(
        draw=[('0.00', '왼손이 병을 들고 올라옴'), ('0.63', '병 세운 idle')],
        idle='병 왼손, 오른손 빈손.',
        use=[('0.00', 'idle'), ('0.22~0.45', '오른손이 뚜껑을 잡음'), ('0.67~0.89', '뚜껑을 2번 돌림(손목 비틀기 ±60°)'),
             ('1.11~1.34', '뚜껑을 들어 뗌(`cap` 숨기고 `cap2` 보이기) — 병 입구 보임'), ('1.56', '병을 기울여 오른손에 알약 1알 받음(`pill` 보이기)'),
             ('1.78', '알약 든 손을 앞으로'), ('2.00', '손을 입으로(화면 위로 올렸다 내림 — 삼킴)'), ('2.23~2.45', '화면 아래로 내려 끝')],
        inspect=[('없음', '원작에 inspect 없음')],
        put_away=[('0.00~0.30', '양손 내려감')]),
    sounds_new=[('0.45', '플라스틱 뚜껑 잡는 소리 — 손끝 톡', 0.15),
                ('0.67', '아동 보호 캡 누르며 돌리는 소리 — 플라스틱 드르륵 2번', 0.45),
                ('1.11', '뚜껑 뗌 "딱" + 병 안 알약 달그락', 0.3),
                ('1.56', '알약 병 기울여 한 알 굴러 나오는 소리 — 알약 달그락 짧게', 0.35),
                ('2.00', '삼키는 소리(목 꿀꺽) — 작게', 0.3)],
    sound_note='원작은 모든 동작에 소리 없음. 잠식은 위 5개를 새로 넣는다.',
    body='`PAIN:280` (지금 기본 표 그대로)', npc='느려짐 · 피로 · 실명일 때')

I['goldenstar'] = dict(
    ko='금성 연고', ko_new='별표 연고 (만능 연고)', ko_desc='여러 가지 불편함을 덜어준다.',
    name_note='"Golden Star(금성표)" 는 실제 베트남 연고 상표 — 잠식 이름은 "별표 연고/만능 연고" 같은 일반 이름 권장, 뚜껑에 별 · 글자 그림 없이 기하 무늬만.',
    real='작은 금속 연고 통. 납작한 8각(또는 둥근) 양철 통, 비틀어 여는 뚜껑, 안에 진한 갈색 고체 연고. 뚜껑 위는 화려한 인쇄.',
    real_cm=(3.6, 1.3, 3.6), real_note='4g 통 기준: 지름(맞모서리) 3.6 · 높이 1.3cm(뚜껑 0.55cm)',
    look='짙은 빨강 8각 통, 뚜껑 윗면 초록 · 금색 · 빨강 무늬. 통 속은 회갈색 연고.',
    move='`lid2` = 뚜껑(→ `group1` 테두리 · `group2` 윗면), `body` = 통(→ `floor` 바닥 · `nib` 연고 면), `star_and_lefthand` = 왼손 + 통 묶음, `golden_star` = 전체.',
    model=[
        '통 몸통(`body`): 8각 근사 지름 1.65 · 높이 0.35 단위(=3.6 × 0.8cm) — 같은 크기 상자 2장 45° 겹침 = 8각. 바닥(`floor`) 0.1.',
        '연고 면(`nib`): 통 안쪽 지름 1.5 · 0.1 아래로 들어간 면 — 사용 중 손가락 자국(가운데 0.05 오목, 텍스처 + 작은 큐브 1).',
        '뚜껑(`lid2`): 8각 지름 1.75 · 높이 0.25(테두리 `group1`) + 윗면 판(`group2`) 0.05 돋음. 무늬: 가운데 원(8각) 초록 · 둘레 금색 띠 · 바깥 빨강, 별 · 글자 · 인물 없음.',
        '뚜껑 돌림 홈: 옆면 세로 줄 16줄(텍스처).',
        '뼈: `root` → `golden_star` → `star_and_lefthand`(→ `lefthand` · `body` → `floor` · `nib`) / `lid2` → `group1` · `group2` (뚜껑은 오른손이 집으면 오른손 따라감 — 원작은 lid2 를 애니로 옮김). `righthand`. `camera`, `views/idle_view`(0, 24, 0).',
        '텍스처 64×64. 큐브 목표 30 이하.'],
    palette='통 빨강 #85282a / 그늘 #401315 · 금색 #c9a24a / 밝은 #faeab4 · 초록 #3a9a7c / #50d5bc · 연고 회갈 #595959 / #6d5a4a · 금속 테두리 #c3ccd3',
    views='위(뚜껑 무늬) · 오른쪽 옆(높이) · 아래(바닥) + 뚜껑 연 통 위면(연고 면)',
    anim=dict(
        draw=[('0.00', '왼손이 통을 손바닥에 올려 올라옴(movement3)'), ('0.95', '왼손 통 idle — 화면 왼쪽 아래 작게')],
        idle='static_idle 0.958초 반복.',
        use=[('0.00', 'idle'), ('0.51', '오른손이 뚜껑을 잡음'), ('0.65~0.70', '뚜껑을 돌려 엶(손목 크게 비틂)'), ('1.01', '뚜껑을 오른손에 든 채 옆으로 치움'),
             ('1.52', '뚜껑을 화면 오른쪽 밖에 둠(사라짐), 오른손 돌아옴'), ('1.98~2.03', '손가락으로 연고를 문질러 찍음(1)'),
             ('2.54', '찍은 손가락을 목 · 관자놀이 쪽(화면 밖 위)으로'), ('2.87~2.92', '다시 찍음(2)'), ('3.04~3.55', '문지름'),
             ('4.00~4.05', '세 번째 찍음'), ('4.57', '바름'), ('4.77~4.82', '뚜껑 다시 덮어 돌려 닫음'), ('5.08~5.58', 'idle 로 — 끝')],
        inspect=[('없음', '원작에 inspect 없음')],
        put_away=[('0.00~0.82', '왼손 내려감(movement2)')]),
    body='`PAIN:350` (지금 기본 표 그대로)', npc='폭발 피해 뒤')

I['vaseline'] = dict(
    ko='바셀린', ko_new='보습 젤리 연고', ko_desc='바르면 저항(흡수 체력)을 얻는다.',
    name_note='"Vaseline" 은 상표 — 잠식 이름은 "보습 젤리 연고 / 석유 젤리" 같은 일반 이름 권장, 병에 글자 없이.',
    real='석유 젤리 작은 통. 넓적한 플라스틱 통(둥근 사각) + 돌려 여는 파란 뚜껑, 몸통 흰/반투명, 앞에 라벨 창.',
    real_cm=(5.0, 4.0, 5.0), real_note='50mL 통 기준: 지름 5 · 높이 4cm(뚜껑 1.3cm)',
    look='작은 네모 통(4큐브), 파란 뚜껑, 흰/회 몸통, 파란 라벨 창.',
    move='`vaseline` = 통 몸통, `lid` = 뚜껑, `item_wit_lefthand` = 왼손 + 통 묶음.',
    model=[
        '몸통(`vaseline`): 2.3 × 1.2 × 2.3 단위(=5 × 2.7 × 5cm). 원작은 큐브 1개 — 잠식은 모서리를 둥글게 2단(가운데 2.3 · 바깥 2.1) + 바닥 단 0.1.',
        '뚜껑(`lid`): 2.35 × 0.6 × 2.35, 옆면 홈 줄 텍스처, 윗면 가운데 살짝 오목.',
        '연고 면: 통 안 0.1 아래 반투명 노란 흰 면(열었을 때만 보임).',
        '라벨 창: 앞면 1.6 × 0.7 파란 띠(글자 없음, 물방울 모양 하나 정도는 기하 무늬로).',
        '뼈: `root` → `item_wit_lefthand`(→ `lefthand` · `vaseline` → `lid`) / `righthand`. `camera`, `views/idle_view`(3.26, 12.13, 13.36).',
        '텍스처 64×64. 큐브 목표 15 이하.'],
    palette='몸통 #eae7d9 / 그늘 #ccc9b8 · 뚜껑 파랑 #174794 / 그늘 #112f63 / 아주 어두운 #091e3d · 라벨 #445c81 · 연고 #f4ecc8',
    views='정면(라벨) · 오른쪽 옆 · 위(뚜껑) + 뚜껑 연 위면',
    anim=dict(
        draw=[('0.00', '왼손이 통을 들고 올라옴(movement3)'), ('0.66', '통 idle')],
        idle='static_idle 1.417초 반복.',
        use=[('0.00', 'idle'), ('0.26~0.32', '오른손이 뚜껑을 돌려 엶'), ('0.51~0.77', '뚜껑을 옆으로 치우고 손가락을 통에 넣음'),
             ('0.90~0.95', '연고를 찍음(1)'), ('1.02~1.28', '손을 들어 몸에 바름'), ('1.43~1.48', '다시 찍어 바름(2)'), ('1.54~1.79', '문지름'),
             ('2.05', '뚜껑을 다시 덮음'), ('2.18~2.23', '돌려 닫음(딸깍)'), ('2.31~2.82', 'idle 로 — 끝')],
        inspect=[('없음', '원작에 inspect 없음')],
        put_away=[('0.00~0.61', '왼손 내려감(movement2)')]),
    body='`PAIN:350` (지금 기본 표 그대로) — 원작 효과 흡수 400틱', npc='불붙음')

I['cms'] = dict(
    ko='CMS 수술 키트', ko_new='말아 쓰는 수술 키트', ko_desc='수술 키트. 나쁜 효과를 모두 없앤다.',
    name_note='"CMS" 는 원작(타르코프식) 이름 — 잠식은 "말아 쓰는 수술 키트(롤업 수술 키트)" 권장.',
    real='접이식(롤업) 수술 도구 케이스. 질긴 천 케이스를 단추 · 찍찍이로 닫고, 펼치면 안쪽 고무 고리에 붕대 가위 · 외상 가위(끝 둥근 가위) · 피부 스테이플러 · 핀셋이 꽂혀 있음.',
    real_cm=(4.0, 10.0, 18.0), real_note='닫힌 케이스 약 18 × 10 × 4cm, 붕대 가위 길이 14 · 외상 가위 14 · 스테이플러 10 × 5 × 2cm',
    look='빨간 직사각 케이스, 검은 가장자리 띠. 열면 안쪽 판에 가위 2자루 + 스테이플러.',
    move='`cms` = 케이스 몸통, `lid` → `lid2` = 두 겹 덮개(차례로 펼쳐짐), 케이스 안 도구 묶음(`props2`: `scissor_bandage_big/small`, `scissors_damage_big/small`, `stitcher_main` → `stitcher_trigger`), 오른손 복제본 묶음 `righthand_with_tools`(`prop_scissors_bandage2/3`, `prop_scissors_damage/2`, `prop_stitcher/2`, `bullet`, `bullet2` — 가위 날 두 쪽이 벌어졌다 닫힘), `lefthand_with_cmskit` = 왼손 + 케이스.',
    model=[
        '케이스(`cms`): 1.8 × 4.5 × 8.2 단위(=4 × 10 × 18cm). 천 케이스라 가장자리 0.15 검은 띠(테이프 바인딩) 둘레 한 겹, 앞면 빨강.',
        '덮개(`lid`, `lid2`): 두 겹 — 바깥 덮개 1.8 × 0.35 × 8.2(위 모서리 경첩), 안쪽 덮개 0.35 × 3.4 × 8.2(옆 경첩). 닫음 단추 2개(0.25 × 0.25 × 0.1, 검정) + 찍찍이 띠.',
        '안쪽 판: 어두운 회색 + 고무 고리 띠 3줄(0.2 폭, 도구를 끼우는 자리).',
        '붕대 가위(`scissor_bandage_big/small`): 날 두 쪽 각 길이 4.0(아래 날 끝 뭉툭한 발 모양) · 손잡이 고리 2개(큰 고리 1.4 · 작은 고리 1.0, 검정 플라스틱) · 축 나사(`prop_scissors_bandage2/3`, 0.3).',
        '외상 가위(`scissors_damage_big/small`): 날 길이 4.5 · 두께 0.25, 끝 둥글게, 손잡이 고리 검정 · 축(`prop_scissors_damage`).',
        '피부 스테이플러(`stitcher_main` → `stitcher_trigger`): 몸통 0.8 × 2.3 × 1.9(흰/회 플라스틱 권총 모양), 방아쇠 0.6 × 0.9 × 1.6(누르면 축 회전 −25°), 앞 끝 금속 머리 0.3.',
        '핀셋(선택): 길이 3.0 · 폭 0.2 두 갈래 — 원작 소리 picker_draw · picker_use 에 맞는 도구.',
        '뼈: `root` → `lefthand_with_cmskit`(→ `lefthand` · `cms` → `lid` → `lid2` · `props2`(도구 6종)) / `righthand_with_tools`(→ `righthand` · 도구 복제본 · `bullet`(스테이플 심), `bullet2`). `camera`, `views/idle_view`(2.75, 13.49, 8.6).',
        '텍스처 128×128. 큐브 목표 140 이하(가위 고리가 큐브를 많이 씀 — 고리는 4각 테두리 4큐브로).'],
    palette='케이스 빨강 #9d2424 / 그늘 #7b2828 / 밝은 #bb3131 · 바인딩 검정 #1d1e1e · 안쪽 #313131 · 고무 고리 #4a4a4a · 가위 날 #c8ccd0 / 그늘 #8a8e92 · 손잡이 #202020 · 스테이플러 #d8d6d0 / 방아쇠 #2f5a9a',
    views='닫힌 정면 · 오른쪽 옆 · 위 + 덮개 두 겹 다 연 안쪽 정면(도구 배치) · 도구 4종 단품(가위 2 · 스테이플러 · 핀셋)',
    anim=dict(
        draw=[('0.00', '왼손이 닫힌 케이스를 세워 들고 올라옴(movement1)'), ('0.73', 'idle')],
        idle='static_idle 1.25초 반복 — 케이스 세워 든 왼손 + 오른손.',
        use=[('0.00', 'idle'), ('0.34~0.39', '오른손이 단추를 똑 땜'), ('0.42~0.47', '바깥 덮개(`lid`) 펼침 — 천 펄럭'), ('1.17', '안쪽 덮개(`lid2`) 펼침, 케이스를 눕혀 안쪽이 화면을 보게'),
             ('1.92~1.97', '붕대 가위를 뽑아 오른손에 듦 → 옷을 자르는 동작(날 벌렸다 닫기 2번)'), ('2.35', '가위질 계속'),
             ('3.45~3.50', '가위를 고무 고리에 다시 꽂음'), ('3.52', '오른손이 핀셋 자리로'), ('4.06~4.11', '핀셋을 뽑음'),
             ('4.69', '핀셋을 화면 아래(상처)로'), ('5.07~5.12', '파편 집어내기(핀셋 오므렸다 폄 2번)'), ('5.86', '집어낸 것 털기'),
             ('7.04', '핀셋 다시 꽂으러 감'), ('7.26~7.31', '핀셋 꽂음'), ('7.90~7.95', '스테이플러를 뽑음'), ('8.21', '상처로'),
             ('8.59~8.64', '봉합 — 방아쇠 2번 딸깍(`stitcher_trigger` 회전, 스테이플 `bullet` 튀어나감)'), ('9.38', '한 번 더 위치 옮겨 봉합'),
             ('10.03~10.08', '스테이플러 다시 꽂음'), ('10.56', '오른손이 덮개로'), ('10.82~10.87', '안쪽 덮개 접음'),
             ('11.46~11.51', '바깥 덮개 덮고 단추 1'), ('11.73', '케이스 세움'), ('12.16~12.21', '단추 2 — 닫힘'), ('12.90', 'idle — 끝')],
        inspect=[('없음', '원작에 inspect 없음')],
        put_away=[('0.00~0.47', '왼손 내려감(movement2)')]),
    body='`BLACKED:1, LIMBS` (마비된 팔 · 다리 1곳 살림, 수명 5회)', npc='(없음 — 지금 NPC 목록에 없음. 다리 마비 때 쓰게 추가 후보)')

I['surv12'] = dict(
    ko='Surv12 야전 수술 키트', ko_new='야전 수술 가방', ko_desc='큰 부상용 야전 수술 키트.',
    name_note='"Surv12" 는 원작(타르코프식) 이름 — 잠식은 "야전 수술 가방" 권장. 라벨 칸에 글자 없이.',
    real='단단한 검은 야전 수술 가방(하드 셸 느낌의 천 케이스). 위에 손잡이, 앞 덮개를 옆 버클 2개(빠른 탈착 버클)로 잠금, 앞면 라벨 창, 안쪽에 가위 · 스테이플러 · 핀셋 고정판.',
    real_cm=(26.0, 14.0, 6.0), real_note='약 26 × 14 × 6cm, 버클 3 × 4cm',
    look='검은 직사각 가방, 위 손잡이, 옆 버클 2, 앞 라벨, 열면 안에 도구들.',
    move='`bag_back2` = 뒤판(안에 도구 `props` 고정), `bag_top` → `bag_front2` = 위 덮개와 앞판(위로 젖혀 열림) → `bone4`·`bone5` = 버클 2개(먼저 풀림), `bag_down` → `bag_inside` → `bone2`·`bone3` = 아래 덮개 안쪽 고정띠. 오른손 복제 도구 `prop_*2`, `scissor_*2`, `stitcher_trigger2`. `mag_and_lefthand`(가방 + 왼손).',
    model=[
        '가방 전체: 11.8 × 6.4 × 2.7 단위(=26 × 14 × 6cm).',
        '뒤판(`bag_back2`): 11.8 × 5.6 × 1.0, 둘레 0.2 둥근 테두리 띠(박음질 줄 텍스처).',
        '위 덮개(`bag_top`): 11.8 × 1.5 × 1.6, 가운데 손잡이(가로 3.5 · 높이 0.8 · 두께 0.4 고리 3큐브, 고무 손잡이 감음).',
        '앞판(`bag_front2`): 11.8 × 4.1 × 0.6, 가운데 라벨 창 4.5 × 1.4(투명 비닐 창 + 빈 흰 카드, 글자 없음) · 양옆 몰리 띠 3줄.',
        '버클(`bone4`, `bone5`): 1.25 × 1.75 × 0.3, 수 · 암 두 쪽 + 띠 — 풀릴 때 앞으로 튕겨 열림.',
        '아래 덮개(`bag_down` → `bag_inside`): 11.8 × 0.6 × 0.5 + 안쪽 판 11.8 × 4.0 × 0.5, 고정 띠 고리(`bone2`, `bone3`) 1.0 × 1.1 × 0.6.',
        '안쪽 도구(뒤판 고정): 붕대 가위 큰/작은(2.5 × 4.4 / 3.3 × 3.4, 0.5 두께), 외상 가위 큰/작은(4.4 × 3.2 / 3.5 × 4.1, 0.25), 스테이플러(1.9 × 2.3 × 0.75) + 방아쇠 — CMS 와 같은 도구 모델을 공용 부품으로 재사용.',
        '뼈: `root` → `mag_and_lefthand`(→ `lefthand` · `medic` → `bag_back2` → `props`(도구) · `bag_top` → `bag_front2` → `bone4` · `bone5` · `bag_down` → `bag_inside` → `bone2` · `bone3`) / `gun_and_righthand`(→ `righthand` · 도구 복제본). `camera`, `views/idle_view`.',
        '텍스처 256×256 (가방이 커서). 큐브 목표 170 이하.'],
    palette='천 검정 #2e2d32 / #232226 / 아주 어두운 #181819 · 테두리 · 박음질 #494847 / #3d3b3b · 금속 · 가위 날 #7c8585 / #c8ccd0 · 라벨 카드 #d8d8d0 · 버클 #1a1a1a',
    views='닫힌 정면(라벨) · 오른쪽 옆(버클) · 위(손잡이) + 연 안쪽 정면(도구 배치) · 버클 확대',
    anim=dict(
        draw=[('0.00', '왼손이 가방을 눕혀 들고 올라옴(movement1)'), ('0.57', 'idle — 가방이 화면 왼쪽 아래를 크게 차지')],
        idle='가방 왼손, 오른손 빈손. inspect 0.733초는 짧은 흔들기.',
        use=[('0.00', 'idle'), ('0.33~0.38', '첫 버클(`bone4`) 풀림 — 딸깍 + 띠 당김'), ('0.62~0.67', '두 번째 버클(`bone5`) 풀림'), ('0.73', '오른손이 앞판 위쪽을 잡음'),
             ('1.46', '위 덮개 + 앞판을 위로 크게 젖혀 엶 — 안쪽 도구 보임'), ('2.07~2.12', '붕대 가위 꺼내 자르기(날 2번)'), ('2.18~2.91', '가위질 계속, 손이 화면 아래로'),
             ('3.35~3.40', '가위 다시 고정'), ('3.64', '핀셋 자리로'), ('3.98~4.03', '핀셋으로 파편 집기'), ('4.36~5.09', '계속 집어내고 털기'),
             ('5.82', '스테이플러 꺼냄'), ('5.88~5.93', '봉합 딸깍 2번'), ('6.54~7.27', '스테이플러 다시 고정'), ('7.35~7.40', '덮개를 내려 닫음(천 + 버클)'), ('8.00', '끝')],
        inspect=[('0.00~0.73', '가방을 살짝 들었다 놓음')],
        put_away=[('0.00~0.30', '왼손 내려감(movement2)')]),
    body='`BLACKED:1, HEAVY_BLEED:1, LIMBS` (마비 팔 · 다리 1곳 + 심한 출혈 1곳, 수명 15회)', npc='(없음 — 추가 후보: 다리 마비 + 심한 출혈)')

# 원작 소리 → 잠식 새 소리 설명
SNEW = {
    'item_medkit_ai_00_draw': '플라스틱 상자를 주머니에서 꺼내는 소리 — 천 스침 + 딱딱한 플라스틱 톡',
    'item_medkit_ai_01_open': '끼움식 플라스틱 뚜껑 "딱" 열림 — 짧고 높은 플라스틱 소리',
    'ai_close': '플라스틱 뚜껑 닫힘 "똑" — 아주 짧게',
    'item_injector_00_draw': '상자 칸에서 튜브 주사관을 뽑는 소리 — 작은 플라스틱 마찰',
    'item_injector_01_kolpachok': '주사관 캡을 비틀어 뽑는 소리 — 플라스틱 뚝 + 짧은 비닐 소리',
    'item_injector_02_injection': '찌르고 튜브를 짜는 소리 — 둔탁한 톡 + 짧은 말랑 튜브 쥐는 소리',
    'item_injector_03_putaway': '빈 주사관을 칸에 다시 넣는 소리',
    'movement1': '손 · 소매 움직임 천 스침(꺼낼 때) — 부드러운 옷감 쓸림',
    'movement2': '손 · 소매 움직임 천 스침(넣을 때) — movement1 보다 짧고 낮게',
    'movement3': '작은 물건을 손에 쥐는 천 스침 + 손바닥 톡',
    'item_cloth_generic_pickup': '종이 상자 날개 열고 블리스터 집는 소리 — 종이 사각 + 은박 바스락',
    'item_chemlight_shake': '상자를 흔들어 블리스터가 미끄러져 나오는 소리 — 종이 상자 안 달그락 3~4번',
    'item_chemlight_on': '블리스터 은박을 엄지로 눌러 캡슐 톡 터트리는 소리 — 플라스틱 돔 "뽁" + 은박 찢김',
    'item_pillsbottle_03_use': '캡슐을 입에 털어 넣고 삼키는 소리 — 손바닥 톡 + 꿀꺽',
    'item_hemostatic_injection_off': '블리스터를 상자에 넣고 날개 접어 끼우는 소리 — 종이 접힘',
    'item_medkit_grizzly_01_open': '천 가방 지퍼를 둘러 여는 소리 — 지퍼 지익 길게(약 0.8초)',
    'item_medkit_grizzly_02_medtake': '가방 안에서 붕대 롤을 꺼내는 소리 — 천 · 포장 바스락',
    'item_medkit_salewa_03_use': '붕대를 팔에 감는 소리 — 거즈 풀리는 사각사각 + 천 스침 2초',
    'bandage_use2': '붕대를 빠르게 두 바퀴 더 감고 당겨 조이는 소리 — 사각 + 쭉 당김',
    'item_medkit_salewa_04_end': '붕대 끝을 눌러 붙이고 손바닥으로 문지르는 소리 — 탁탁',
    'item_surgicalkit_12_close_button': '케이스 똑딱단추(스냅) 똑 — 금속 스냅 짧게',
    'item_rollupkit_04_close': '천 롤업 덮개를 펼치거나 접는 소리 — 두꺼운 천 펄럭 + 찍찍이 띠 떼는 소리',
    'scissor_use': '붕대 가위로 옷 자르기 — 가위 날 삭둑 2번 + 천 찢김',
    'item_surgicalkit_03_scissors_putaway': '가위를 고무 고리에 다시 꽂는 금속 · 고무 마찰',
    'picker_draw': '핀셋을 고리에서 뽑는 가벼운 금속 소리',
    'item_surgicalkit_05_picker_use': '핀셋으로 파편 집어내기 — 금속 끝 딸깍 2번 + 작은 젖은 소리(작게, 잔인하지 않게)',
    'item_surgicalkit_06_picker_putaway': '핀셋 꽂는 가벼운 금속 소리',
    'item_surgicalkit_07_stapler_draw': '플라스틱 스테이플러를 고리에서 뽑는 소리',
    'stapler_use': '피부 스테이플러 봉합 — 방아쇠 "칙-딸깍" 2번(스프링 · 금속 심 박힘)',
    'item_surgicalkit_09_stapler_putaway': '스테이플러를 다시 꽂는 플라스틱 소리 + 고무 띠',
    'item_rollupkit_01_fastex1': '첫 번째 빠른 탈착 버클 풀기 — 플라스틱 "착" + 웨빙 띠 당김',
    'item_rollupkit_02_fastex2': '두 번째 버클 풀기 — fastex1 과 다른 음높이로',
    'gs_cap_rotate_open': '양철 연고 통 뚜껑 비틀어 여는 소리 — 금속 끼익 짧게 + 뚜껑 떨어짐',
    'gs_use1': '손가락으로 고체 연고 찍기 — 작은 끈적 소리',
    'gs_use2': '피부에 연고 문지르기 — 손가락 마찰 쓱쓱',
    'gs_use3': '양철 뚜껑 닫기 — 금속 톡 + 짧게 돌림',
    'item_vaseline_01_open': '플라스틱 통 뚜껑 돌려 엶 — 플라스틱 나사 드르륵 짧게',
    'vaseline_close': '플라스틱 뚜껑 닫힘 — 아주 짧은 톡',
}
# 바닐라 소리로 임시 대체할 때 후보 (새 소리 만들기 전 자리 채움용)
VAN = {
    'movement1': 'item.armor.equip_leather (피치 1.4, 볼륨 0.4)', 'movement2': 'item.armor.equip_leather (피치 1.6, 볼륨 0.3)',
    'movement3': 'item.armor.equip_generic (피치 1.5, 볼륨 0.3)', 'item_medkit_grizzly_01_open': 'item.bundle.drop_contents (피치 1.2)',
    'scissor_use': 'entity.sheep.shear (피치 1.3)', 'item_surgicalkit_12_close_button': 'block.stone_button.click_on (피치 1.6, 볼륨 0.4)',
    'item_rollupkit_04_close': 'item.armor.equip_leather (피치 0.9)', 'item_rollupkit_01_fastex1': 'block.wooden_button.click_on (피치 1.4)',
    'item_rollupkit_02_fastex2': 'block.wooden_button.click_on (피치 1.2)', 'stapler_use': 'block.tripwire.click_on (피치 1.5) ×2',
    'item_chemlight_shake': 'item.bundle.insert (피치 1.6) ×3', 'item_pillsbottle_03_use': 'entity.generic.drink (피치 1.4, 짧게)',
    'gs_use2': 'block.honey_block.slide (피치 1.6, 볼륨 0.3)', 'gs_use1': 'block.slime_block.step (피치 1.8, 볼륨 0.3)',
    'item_medkit_salewa_03_use': 'block.wool.place 여러 번 (피치 1.3)', 'bandage_use2': 'block.wool.break (피치 1.4)',
    'item_medkit_ai_01_open': 'block.iron_trapdoor.open (피치 1.9, 볼륨 0.3)', 'ai_close': 'block.iron_trapdoor.close (피치 1.9, 볼륨 0.3)',
    'gs_cap_rotate_open': 'block.chain.place (피치 1.8, 볼륨 0.4)', 'item_vaseline_01_open': 'block.bamboo_wood_button.click_on (피치 1.6)',
}


def t2s(t): return '%.2f초' % (t / 20)


def tab(rows, head):
    o = ['| ' + ' | '.join(head) + ' |', '|' + '---|' * len(head)]
    for r in rows: o.append('| ' + ' | '.join(str(x) for x in r) + ' |')
    return '\n'.join(o)


L = []
w = L.append
w('# 잠식 회복도구 — 원작 데이터 수집 · 모델링 / 3면도 / 데이터 / 사운드 프롬프트 (LesRaisins - Consumable 의료품 9종)')
w('')
w('- 작성: 2026-12-06 (요구 #303)')
w('- 목적: 나중에 회복도구(의료품)를 만들 때 이 문서 하나만 보고 모델링 → 3면도 → 데이터 → 동작 → 소리를 진행할 수 있게, 원작 수치를 **줄이지 않고 그대로** 적고 항목마다 제작 프롬프트를 붙임.')
w('- 같이 보는 그림 (encroach-build 폴더 · 참고용, 팩에 넣지 않음): `회복도구_참고3면도_전체.png`, `회복도구_참고3면도_<id>.png` 9장, `회복도구_사용동작_<id>.png` 9장')
w('- 다시 뽑을 때: lrtactical jar 를 /tmp/lr 에 풀고 `/tmp/lrc/collect.py` → `sizes.py` → `sheets.py`, 문서는 `python3 tools/gundocs/lr_consumable_doc.py`')
w('')
w('---\n\n## 0. 출처 · 라이선스 판단 (먼저 읽을 것)\n')
w(tab([
    ('원작', '**[TACZ] LesRaisins Tactical Equipements** (모드 id `lrtactical`, NeoForge 1.21.1). 창작 탭 **"LesRaisins - Consumable"** (`item_group.lrtactical.consumable`)'),
    ('수집 범위', '의료품 9종 전부: blood_pack · ai2 · amoxycillin · carfak · cms · goldenstar · ibuprofen · surv12 · vaseline. **condensed_milk(연유)는 음식**(cooldown_category `lrtactical:food`)이라 본문에서 빼고 부록에만 적음'),
    ('모드 코드', 'GPL-3.0-only — 데이터 형식 · 상태 기계 이름은 그대로 지정해 써도 됨'),
    ('내장 팩', '**All Rights Reserved** → geo 큐브 좌표 · 텍스처 · 애니메이션 키프레임 · 소리 파일 · lua 를 잠식에 복사 · 변환해 넣지 않음. 참고 3면도 · 동작 그림도 팩 밖(encroach-build)에만 둠'),
    ('참고만 하는 것', '① 크기 · 비율 · 부위 구성(일반 의료품 모양) ② 게임 수치(사용 시간 · 쿨다운 · 회복량 · 효과) ③ 뼈 이름 · 동작 순서(어느 때 무엇을 하는지) ④ 데이터 형식'),
    ('소리', '원작 소리 이름이 `item_medkit_ai_00_draw`, `item_injector_01_kolpachok`, `item_surgicalkit_…` 처럼 **다른 게임(타르코프) 소리 이름 규칙** → 출처 불분명, **쓰지 않음**. 길이 · 타이밍만 참고해 잠식 자체 소리로 새로 만듦(§3 각 항목 소리 프롬프트)'),
    ('상표 · 표장', '실제 상표 이름(Golden Star, Vaseline 등)은 잠식 이름에 쓰지 않고 일반 이름 권장(항목별 "이름" 칸). 모델에 글자 · 로고 없음. **흰 바탕 빨간 십자(적십자 표장)는 쓰지 않음** — 응급 표시는 초록 바탕 흰 십자 또는 물건 색 바탕 흰 십자'),
], ('항목', '내용')))
w('')
w('---\n\n## 1. 공통 — LR Tactical 소모품 시스템 (잠식 회복도구도 이 형식으로 넣음)\n')
w('### 1-1. 아이템 구조\n')
w('- 바탕 아이템 하나: **`lrtactical:consumable`**. 종류는 `minecraft:custom_data` → `{"ConsumableId": "<네임스페이스>:<id>"}` 로 구분(총의 `GunId`, 근접무기의 `MeleeWeaponId` 와 같은 방식).')
w('- 잠식 자체 회복도구는 `"ConsumableId": "encroach_gun:<id>"` 로 잠식 팩(encroach_gun) 안에 정의하는 것이 기본안. 잠식 코드(`LrPmc.consumableId`)는 id 에 `:` 가 있으면 그대로 돌려주므로 부위 치료 표 키는 `encroach_gun:<id>` 가 됨 → `BodyConfig.MED_MAP` 에 그 키로 줄 추가.')
w('- 잠식이 이미 쓰는 원작 의료품(NPC 사용 · 부위 치료 표): `LrPmc` 상수 AI2=`ai2`, CAR=`carfak`, BLOOD=`blood_pack`, AMOX=`amoxycillin`, IBU=`ibuprofen`, BALM=`goldenstar`, VASELINE=`vaseline` (cms · surv12 는 아직 안 씀).')
w('')
w('### 1-2. 파일 위치 (원작 → 잠식 팩에 같은 구조로)\n')
w(tab([
    ('데이터(수치)', '`data/lrtactical/index/consumable/<id>.json`', '`data/encroach_gun/index/consumable/<id>.json`'),
    ('제작법', '`data/lrtactical/recipe/consumable/<id>.json` (`tacz:gun_smith_table_crafting`)', '사용자 결정 — 전리품 위주면 레시피 없음'),
    ('표시(모델 연결)', '`assets/lrtactical/display/consumable/<id>.json`', '`assets/encroach_gun/display/consumable/<id>.json`'),
    ('모델', '`assets/lrtactical/geo_models/consumable/<id>_geo.json`', '`assets/encroach_gun/geo_models/consumable/<id>_geo.json`'),
    ('1인칭 동작', '`assets/lrtactical/animations/consumable/<id>.animation.json`', '`assets/encroach_gun/animations/consumable/<id>.animation.json`'),
    ('상태 기계', '`lrtactical:consumable_state_machine` (+ 선택 `consumable_movement_state_machine`)', '원작 이름 그대로 지정 (코드 · GPL)'),
    ('텍스처', '`assets/lrtactical/textures/consumable/<id>_uv.png`', '`assets/encroach_gun/textures/consumable/<id>_uv.png`'),
    ('슬롯 아이콘', '`assets/lrtactical/textures/consumable/slot/<id>.png`', '`assets/encroach_gun/textures/consumable/slot/<id>.png`'),
    ('소리', '`assets/lrtactical/tacz_sounds/consumable/<이름>.ogg` → 애니메이션 `sound_effects` 에서 `lrtactical:consumable/<이름>`', '`assets/encroach_gun/tacz_sounds/consumable/<id>/<이름>.ogg` (잠식 자체 소리)'),
    ('이름 · 설명', '`lang`: `item.lrtactical.<id>` / `item.lrtactical.<id>.desc`', '`item.encroach_gun.<id>` / `.desc` (ko_kr · en_us · zh_cn)'),
], ('역할', '원작 경로', '잠식 경로 (custom/encroach_gun/…)')))
w('')
w('### 1-3. index `data` 항목 (단위: 틱, 20틱 = 1초)\n')
w(tab([
    ('`use_duration`', '사용 시간(틱). 이 시간 동안 쓰기를 끝내야 효과. **원작 규칙: use 애니메이션 길이 + 0~1틱** (carfak 만 예외: 121틱 6.05초 < 애니 6.30초)'),
    ('`cooldown`', '쓴 뒤 같은 분류 전체 쿨다운(틱)'),
    ('`cooldown_category`', '쿨다운 묶음. 의료품 전부 `lrtactical:medical`, 연유만 `lrtactical:food`'),
    ('`stack_size`', '한 칸 최대 개수'),
    ('`max_durability`', '여러 번 쓰는 물건의 사용 횟수(0 = 한 번 쓰면 1개 줄어듦). 툴팁 "Uses"'),
    ('`durability_damage`', '한 번 쓸 때 줄어드는 횟수'),
    ('`draw_time` / `put_away_time`', '꺼내기 · 넣기(틱). draw 애니 길이와 거의 같게. put_away 애니는 `put_away_time × 0.75` 로 재생'),
    ('`heal`', '바닐라 체력 회복(반 하트 단위 아님, 체력 수치). 잠식에선 부위에 고르게 나뉨'),
    ('`food` / `saturation`', '배고픔 · 포만도'),
    ('`effects`', '`[{id, duration(틱), amplifier, chance}]` 주는 효과'),
    ('`remove_effects`', '없앨 효과 id 목록 또는 `@harmful` · `@beneficial` · `@neutral` (분류 전체)'),
    ('`use_mode`', '`hold`(누르고 있어야 함) / `toggle`(한 번 누르면 계속, 다시 우클릭하면 취소 — 화면에 "Right-click to cancel")'),
], ('항목', '뜻')))
w('')
w('- 아이템 쓰기 애니메이션 종류 = DRINK, 바닐라 마시는 소리 = 없음(EMPTY) → **애니메이션에 sound_effects 가 없으면 완전히 조용함**(원작 blood_pack · ibuprofen 이 그렇다).')
w('- 툴팁 줄: Heal / Food·Saturation / 효과(시간 · 확률) / Removes / Use Duration / Uses / Cooldown.')
w('')
w('### 1-4. display 항목\n')
w('`model`, `animation`, `state_machine: "lrtactical:consumable_state_machine"`, `texture`, `slot_texture`, `display_offset` (원작 전부 `[0, 0.5, 0]`), `transforms` → `thirdperson_righthand` · `thirdperson_lefthand` · `ground` · `head` · `fixed` 각각 `translation` / `rotation` / `scale`.')
w('')
w('### 1-5. 상태 기계 흐름 (consumable_state_machine.lua)\n')
w('```')
w('기본 트랙(BASE): static_idle 반복 재생 (애니에 static_idle 이 없으면 정지)')
w('주 트랙(MAIN):')
w('  start  ── 자동 INPUT_DRAW ──▶ draw (PLAY_ONCE_STOP) ──▶ idle')
w('  idle   ── isUsing() ──▶ "start_use" ─▶ use (PLAY_ONCE_HOLD, 마지막 프레임 유지) ──▶ using')
w('         ── INPUT_INSPECT ─▶ inspect (PLAY_ONCE_STOP, 0.2초 섞기)')
w('         ── INPUT_PUT_AWAY ─▶ put_away (put_away_time×0.75 로 끝에서 거꾸로 맞춤) ──▶ final')
w('  using  ── 쓰기 끝/취소 ── 스택 남음 ─▶ "re_draw": use 멈추고 draw 다시 ──▶ idle')
w('                          └ 스택 0  ─▶ "stop_use": use 멈춤 ──▶ idle')
w('```')
w('- 애니메이션 이름은 반드시 `draw` · `static_idle` · `use` · `inspect`(선택) · `put_away`.')
w('- 쓰다가 끊으면(toggle 다시 우클릭 · 맞아서 취소) use 가 그 자리에서 멈추고 draw 로 돌아감 → **use 애니는 어느 순간에 끊겨도 어색하지 않게**(도구가 손에 남아도 draw 가 덮음).')
w('- 뼈 규칙(원작 공통): `lefthand`/`righthand` 는 피벗 (±6, 19, 0) 또는 (±6, 11, 8), 손 위치 큐브 `*_pos` 는 (0, 8, 0) 또는 (0, 0, 8). `camera` 뼈 = 화면 흔들림, `views/idle_view` = 1인칭 기준점. 물건은 `mag_and_lefthand`(왼손 묶음) / `gun_and_righthand`(오른손 묶음) 아래에 두는 구성이 많음(TaCZ 손 구조 재사용).')
w('- 손에서 손으로 옮겨가는 물건(주사관 · 뚜껑 · 알약 · 가위)은 **복제본을 반대 손 뼈 아래 하나 더** 만들고 scale 0/1 로 바꿔 보이게 하는 방식.')
w('')
w('### 1-6. 크기 기준 (잠식 회복도구 모델)\n')
w('- 원작 모델은 1인칭 팔(굵기 4단위)에 맞춘 크기: **1 geo 단위 ≈ 2.2cm** (원작 9종 평균 2.3cm). 잠식 총(1단위 ≈ 1cm)과 다름 — 회복도구는 팔과 비율이 맞아야 하므로 **실물 cm ÷ 2.2 = 모델 단위** 로 만든다.')
w('- 작은 부품(알약 · 캡)은 0.1단위 아래 큐브 허용(베드록 소수 크기). 텍스처는 1단위 = 4~8px(64~256 텍스처).')
w('- 원작 큐브 수: blood_pack 20 · ai2 38 · amoxycillin 47 · carfak 17 · cms 135 · goldenstar 22 · ibuprofen 54 · surv12 157 · vaseline 4. 잠식 목표는 항목별 프롬프트에 적음(총처럼 수천 개 금지 — 손에 드는 작은 물건).')
w('')
w('### 1-7. 9종 한눈에 (원작 수치)\n')
rows = []
for i in ORDER:
    x = D[i]['index']['data']
    eff = ', '.join('%s %d틱 amp%d %.0f%%' % (e['id'].split(':')[1], e['duration'], e['amplifier'], e['chance'] * 100) for e in x.get('effects', [])) or '—'
    rem = ', '.join(r.replace('minecraft:', '') for r in x.get('remove_effects', [])) or '—'
    rows.append((i, I[i]['ko'], '%d (%s)' % (x['use_duration'], t2s(x['use_duration'])), '%d (%s)' % (x['cooldown'], t2s(x['cooldown'])),
                 x['stack_size'], x.get('max_durability', 0), x.get('heal', 0), x.get('food', 0), x.get('saturation', 0), eff, rem, x.get('use_mode', 'hold')))
w(tab(rows, ('id', '이름', '사용', '쿨다운', '묶음', '횟수', 'heal', 'food', 'sat', '효과', '없앰', '방식')))
w('')
w('### 1-8. 잠식 부위 치료 연결 (Medical.Need)\n')
w('효과: `LIGHT_BLEED[:n]` 가벼운 출혈 · `HEAVY_BLEED[:n]` 심한 출혈 · `FRACTURE[:n]` 골절 · `HP:양` 부위 체력 · `BLACKED[:n]` 마비 부위 살림 · `PAIN:초` 무통 · `LIMBS` 팔다리만. 설정 `config/encroach-body.toml [medical] items` (기본값 `BodyConfig.MED_MAP`).')
w('')
w(tab([(i, I[i]['ko'], {'carfak': '`LIGHT_BLEED`', 'ibuprofen': '`PAIN:280`', 'goldenstar': '`PAIN:350`', 'vaseline': '`PAIN:350`'}.get(i, '없음'), I[i]['body'], I[i]['npc']) for i in ORDER],
      ('id', '이름', '지금 기본 표', '제안 (사용자 확정 필요)', 'NPC 쓰임 (의료품_용도_NPC.md)')))
w('')
w('- 빈 곳: 9종 중 **골절(FRACTURE)을 고치는 물건이 없음**, 심한 출혈은 surv12 제안뿐 → 잠식 자체 신규(부목 · 지혈대 · 압박 붕대)가 필요하면 이 문서 형식으로 추가.')
w('')
w('---\n\n## 2. 공통 프롬프트 틀 (항목별 프롬프트 앞에 붙여 씀)\n')
w('```')
w('[모델링 공통]')
w('- 블록벤치/베드록 geo, 좌표: 위 +y, 1인칭 기준 앞 −z. 1단위 ≈ 2.2cm (실물 cm ÷ 2.2).')
w('- 원작 LR 모델 · 텍스처를 열거나 베끼지 말 것. 실물 의료품 사진 10장 이상(앞 · 뒤 · 옆 · 위 · 연 모습 · 부품 확대)을 모아 비율을 잡는다.')
w('- 글자 · 숫자 · 로고 · 상표 · 적십자 표장 금지. 라벨은 색 띠 · 빈 칸 · 기하 무늬로만.')
w('- 움직이는 부품(뚜껑 · 지퍼 · 버클 · 도구)은 따로 뼈. 회전 중심 = 실제 경첩/축 위치.')
w('- 손에서 손으로 옮기는 물건은 반대 손 뼈 아래 복제본(scale 0/1 전환).')
w('- 손 뼈: lefthand/righthand 피벗 (±6, 19, 0), lefthand_pos/righthand_pos 큐브. camera, views/idle_view 뼈 포함.')
w('- 텍스처: 픽셀 노이즈 명암(±6 정도), 면마다 밝기 차(위 > 옆 > 아래), 모서리 1px 밝은 선, 같은 무늬 복사 금지.')
w('[3면도 공통]')
w('- 배경 연한 회색 + 1cm 격자, 정면 · 오른쪽 옆 · 위(+필요 시 뒤/아래) 같은 축척으로 나란히, 각 그림 아래 실제 cm 치수선.')
w('- 추가로 "연 모습/사용 중 모습" 1장, 움직이는 부품 확대 1장. 부위 이름표는 한국어, 그림 안 물건에는 글자 없음.')
w('[데이터 공통]')
w('- 시간은 틱. use_duration = use 애니 길이(초)×20 + 1, draw_time = draw 애니 길이×20, put_away_time = put_away 애니 길이×20 (원작 방식).')
w('- cooldown_category: "lrtactical:medical". 쓰기 방식: 긴 것(4초 이상) toggle, 짧은 것 hold 도 가능(원작은 전부 toggle).')
w('- 부위 치료 표 줄 추가: "encroach_gun:<id> = <효과>".')
w('[소리 공통]')
w('- 원작 소리 파일은 쓰지 않음. 직접 녹음(폴리) 또는 자유 라이선스(CC0) 재료를 조합해 새로 만든다.')
w('- 형식: ogg 모노 44.1kHz, 앞 무음 0.01초 이하, 끝 페이드 0.02초, 최고 음량 −3dBFS. 1인칭 손 소리라 가깝고 건조하게(잔향 거의 없음).')
w('- 파일 이름: encroach_gun:consumable/<id>/<동작>_<순번> 처럼 잠식 규칙. 애니 sound_effects 시간은 원작 타이밍을 참고하되 잠식 동작 키프레임에 맞춤.')
w('- 바닐라 소리로 임시 자리 채움도 가능(각 표 "임시 바닐라" 칸) — 새 소리 완성 전까지.')
w('```')
w('')
w('---\n\n## 3. 항목별 (원작 데이터 전부 + 모델링 · 3면도 · 데이터 · 동작 · 소리 프롬프트)\n')

for n, i in enumerate(ORDER, 1):
    d = D[i]; it = I[i]; x = d['index']['data']; disp = d['display']; sz = S[i]
    w('### 3-%d. %s — %s (`lrtactical:%s`)\n' % (n, it['ko'], EN[i][0], i))
    w('#### ① 이름 · 설명\n')
    w(tab([('영어(원작)', EN[i][0], EN[i][1]), ('중국어(원작)', ZH[i][0], ZH[i][1]), ('한국어(원작 번역)', it['ko'], it['ko_desc']),
           ('잠식 이름 제안', it['ko_new'], it['name_note'])], ('언어', '이름', '설명')))
    w('')
    w('#### ② 원작 index 데이터 (전 항목)\n')
    rows = [('sort', d['index']['sort']), ('name / tooltip', '`%s` / `%s`' % (d['index']['name'], d['index']['tooltip'])), ('base_item', d['index']['base_item'])]
    for k, v in x.items():
        if k in ('use_duration', 'cooldown', 'draw_time', 'put_away_time'): v = '%d틱 (%s)' % (v, t2s(v))
        elif k == 'effects': v = '<br>'.join('`%s` %d틱(%s) amplifier %d chance %s' % (e['id'], e['duration'], t2s(e['duration']), e['amplifier'], e['chance']) for e in v) or '없음'
        elif k == 'remove_effects': v = ', '.join('`%s`' % r for r in v) or '없음'
        rows.append((k, v))
    for k in ('max_durability', 'durability_damage', 'effects', 'remove_effects', 'food', 'saturation'):
        if k not in x: rows.append((k, '(파일에 없음 → 코드 기본값: 효과 · 없앰은 빈 목록, 수치는 0/1)'))
    w(tab(rows, ('항목', '값')))
    w('')
    r = d['recipe']
    w('- 제작법(원작): `%s` — ' % r['type'] + ', '.join('%s ×%d' % (m['item'].get('item') or ('#' + m['item'].get('tag', '?')), m.get('count', 1)) for m in r['materials']) + ' → 1개')
    w('')
    w('#### ③ 원작 display\n')
    w('- model `%s` · animation `%s` · state_machine `%s` · texture `%s` · slot `%s` · display_offset %s\n' % (disp['model'], disp['animation'], disp['state_machine'], disp['texture'], disp['slot_texture'], disp.get('display_offset')))
    w(tab([(k, v.get('translation', '—'), v.get('rotation', '—'), v.get('scale', '—')) for k, v in disp['transforms'].items()], ('transform', 'translation', 'rotation', 'scale')))
    w('')
    w('#### ④ 원작 모델 구조 (참고 수치)\n')
    g = d['geo_desc']; tex = ', '.join('%s %d×%d' % (k.split('/')[-1], *v) for k, v in d['textures'].items())
    w('- 큐브 %d개 · geo texture_width/height %d (UV 단위) · 실제 그림 %s · visible_bounds %s×%s 중심 %s' % (d['cubes'], g['texture_width'], tex, g['visible_bounds_width'], g['visible_bounds_height'], g['visible_bounds_offset']))
    su = sz['size_units']
    w('- 물건 크기(손 제외, 단위 x · y · z): **%.2f × %.2f × %.2f** → 1단위 2.2cm 로 환산 %.1f × %.1f × %.1f cm' % (su[0], su[1], su[2], su[0] * CM, su[1] * CM, su[2] * CM))
    w('')
    w(tab([(b['name'], b['parent'] or '—', b['pivot'], b['rotation'] or '—', b['cubes'], '%.2f × %.2f × %.2f' % tuple(sz['parts'][b['name']][0]) if b['name'] in sz['parts'] else '—') for b in d['bones']],
          ('뼈', '부모', '피벗', '회전', '큐브', '부위 크기(단위)')))
    w('')
    w('- 움직이는 부품: ' + it['move'])
    w('- 원작 외형(참고 3면도에서): ' + it['look'])
    w('')
    w('#### ⑤ 원작 애니메이션 · 소리 타임라인\n')
    rows = []
    for a, v in d['anims'].items():
        sd = '<br>'.join('%ss `%s` (%.3f초)' % (t, s.split('/')[-1], SND.get(s.split('/')[-1] + '.ogg', 0)) for t, s in sorted(v['sounds'].items(), key=lambda q: float(q[0]))) or '소리 없음'
        rows.append((a, '%s초' % v['length'] if v['length'] else '(반복)', v['loop'] or '한 번', ', '.join('`%s`' % b for b in v['bones']), sd))
    w(tab(rows, ('애니', '길이', 'loop', '움직이는 뼈', '소리(시각 · 파일 · 길이)')))
    w('')
    ud = x['use_duration'] / 20; ul = d['anims'].get('use', {}).get('length') or 0
    w('- 사용 시간 %.2f초 vs use 애니 %.3f초 → 차이 %+.3f초. 꺼내기 %.2f초 vs draw 애니 %s초. 넣기 %.2f초 vs put_away 애니 %s초.' % (
        ud, ul, ud - ul, x['draw_time'] / 20, d['anims'].get('draw', {}).get('length'), x['put_away_time'] / 20, d['anims'].get('put_away', {}).get('length')))
    w('')
    w('#### ⑥ 실물 기준\n')
    rc = it['real_cm']
    w('- ' + it['real'])
    w('- 치수: %s' % it['real_note'])
    w('- 모델 목표 (x · y · z — 모델링 프롬프트와 같은 축): 실물 %.1f × %.1f × %.1f cm → **%.2f × %.2f × %.2f 단위** (÷ 2.2). 원작 LR 은 %.2f × %.2f × %.2f 단위.' % (rc[0], rc[1], rc[2], rc[0] / CM, rc[1] / CM, rc[2] / CM, *sz['size_units']))
    w('')
    w('#### ⑦ 모델링 프롬프트\n')
    w('```')
    w('[%s / %s] 잠식 회복도구 모델 — 잠식 자체 제작 (원작 LR 모델 복사 금지)' % (it['ko_new'], i))
    w('실물: ' + it['real'])
    w('크기: ' + it['real_note'] + ' — 1단위 = 2.2cm 로 환산해 만든다.')
    for k, m in enumerate(it['model'], 1): w('%d. %s' % (k, m))
    w('색(팔레트): ' + it['palette'])
    w('금지: 글자 · 숫자 · 로고 · 상표 · 적십자 표장. 확인: 1인칭 idle_view 에서 손 크기와 비율이 실물과 맞는지 렌더로 비교.')
    w('```')
    w('')
    w('#### ⑧ 3면도 프롬프트\n')
    w('```')
    w('[%s 3면도] %s' % (it['ko_new'], it['views']))
    w('- 실물 치수선: ' + it['real_note'])
    w('- 같은 축척(1cm 격자), 정면 · 오른쪽 옆 · 위 나란히, 아래 줄에 연 모습/부품 확대.')
    w('- 색: ' + it['palette'])
    w('- 부위 이름표(한국어)를 선으로 연결: ' + '; '.join(m.split(':')[0] for m in it['model'] if ':' in m and not m.startswith('뼈') and not m.startswith('텍스처')))
    w('- 그림 속 물건에 글자 · 로고 없음. 픽셀 스타일(잠식 3면도와 같은 배경 · 배치).')
    w('```')
    w('')
    w('#### ⑨ 데이터 프롬프트 (잠식 index · display · 부위 치료)\n')
    w('```')
    w('파일: data/encroach_gun/index/consumable/%s.json  (원작 수치를 기준으로, 바꿀 값은 사용자 확정)' % i)
    w('{')
    w('  "sort": <잠식 정렬>, "name": "item.encroach_gun.%s", "tooltip": "item.encroach_gun.%s.desc",' % (i, i))
    w('  "base_item": "lrtactical:consumable",')
    dd = {k: v for k, v in x.items()}
    w('  "data": ' + json.dumps(dd, ensure_ascii=False))
    w('}')
    w('use_duration = 잠식 use 애니 길이×20+1 로 다시 맞출 것 (원작 %d틱 = %.2f초).' % (x['use_duration'], ud))
    w('display: model "encroach_gun:consumable/%s_geo", animation "encroach_gun:consumable/%s", state_machine "lrtactical:consumable_state_machine",' % (i, i))
    w('         texture "encroach_gun:consumable/%s_uv", slot_texture "encroach_gun:consumable/slot/%s", display_offset [0, 0.5, 0],' % (i, i))
    w('         transforms 는 원작 값에서 시작해 잠식 모델 크기에 맞게 조정 (위 ③ 표).')
    w('부위 치료 표 줄: "encroach_gun:%s = %s"' % (i, it['body'].split('(')[0].replace('`', '').strip()))
    w('NPC: ' + it['npc'])
    w('lang: ko_kr "%s" / "%s", en_us "%s" / "%s", zh_cn "%s" / "%s"' % (it['ko_new'], it['ko_desc'], EN[i][0], EN[i][1], ZH[i][0], ZH[i][1]))
    w('```')
    w('')
    w('#### ⑩ 동작(1인칭 애니메이션) 프롬프트\n')
    a = it['anim']
    w('- **draw** (꺼내기, 원작 %s초):' % d['anims'].get('draw', {}).get('length'))
    for t, s in a['draw']: w('  - %s — %s' % (t, s))
    w('- **static_idle**: ' + a['idle'])
    w('- **use** (원작 %.3f초):' % ul)
    w(tab([(t, s) for t, s in a['use']], ('시각(초)', '동작')))
    w('- **inspect**:')
    for t, s in a['inspect']: w('  - %s — %s' % (t, s))
    w('- **put_away** (원작 %s초):' % d['anims'].get('put_away', {}).get('length'))
    for t, s in a['put_away']: w('  - %s — %s' % (t, s))
    w('- 공통: 손은 물건과 함께 움직이고(물건만 움직이지 않게), 끊겨도 어색하지 않은 자세, 카메라(`camera`) 흔들림은 아주 작게(±1°).')
    w('')
    w('#### ⑪ 소리 프롬프트\n')
    rows = []
    for a2, v in d['anims'].items():
        for t, s in sorted(v['sounds'].items(), key=lambda q: float(q[0])):
            nm = s.split('/')[-1]
            rows.append((a2, t, '`%s`' % nm, '%.3f' % SND.get(nm + '.ogg', 0), SNEW.get(nm, '(새로 정의)'), VAN.get(nm, '—')))
    if rows:
        w(tab(rows, ('애니', '시각(초)', '원작 파일(쓰지 않음)', '길이(초)', '잠식 새 소리 — 성격', '임시 바닐라')))
        w('')
        w('- 새 소리 길이는 원작 길이 ±20% 안. 같은 이름이 여러 번 나오면(예: 닫기 단추 2번) 음높이 · 세기가 조금 다른 변형 2개를 번갈아 씀.')
    if it.get('sounds_new'):
        w('- ' + it['sound_note'])
        w(tab([(t, s, '%.2f' % l) for t, s, l in it['sounds_new']], ('use 시각(초)', '잠식 새 소리 — 성격', '길이(초)')))
        w('- draw/put_away 에는 movement1 · movement2 성격(천 스침)의 소리를 새로 넣음.')
    w('')
    w('---\n')

# 부록
cm = D['condensed_milk']; x = cm['index']['data']
w('## 부록 A. 연유(condensed_milk) — 음식이라 의료품에서 뺌\n')
w('- use %d틱(%s) · cooldown %d틱 · 분류 `%s` · stack %d · food %s · saturation %s · effects %s · use_mode %s · 큐브 %d · 애니 draw %s / use %s / put_away %s초' % (
    x['use_duration'], t2s(x['use_duration']), x['cooldown'], x['cooldown_category'], x['stack_size'], x.get('food'), x.get('saturation'),
    ', '.join('%s %d틱' % (e['id'], e['duration']) for e in x.get('effects', [])), x.get('use_mode'), cm['cubes'],
    cm['anims']['draw']['length'], cm['anims']['use']['length'], cm['anims']['put_away']['length']))
w('')
w('## 부록 B. 원작 소리 파일 길이 전체 (타이밍 참고용, 파일은 쓰지 않음)\n')
ks = sorted(SND)
w(tab([(k[:-4], '%.3f' % SND[k]) for k in ks], ('이름', '길이(초)')))
w('')
w('## 부록 C. 결정 필요 (사용자)\n')
w('1. 잠식 회복도구를 **원작 LR 의료품을 그대로 쓰고 부위 표만 조정**할지, **잠식 자체 모델로 새로 만들지**(이 문서 프롬프트), 만든다면 몇 종 · 어느 것부터.')
w('2. 이름: 원작 이름 유지 vs 일반 이름(별표 연고 · 보습 젤리 연고 · 말아 쓰는 수술 키트 · 야전 수술 가방 · 차량용 구급 가방).')
w('3. 얻는 방법: 원작처럼 총기 제작대 레시피 vs 무기처럼 전리품만.')
w('4. §1-8 부위 치료 제안 값 확정, 골절 · 심한 출혈용 신규 물건(부목 · 지혈대) 추가 여부.')

open(OUT, 'w').write('\n'.join(L) + '\n')
print(OUT, len('\n'.join(L)), 'chars')
