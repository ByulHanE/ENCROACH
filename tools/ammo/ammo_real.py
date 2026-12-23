"""실제 탄약 표 (12/7 · 10차) — 4등급은 그대로, 등급마다 실제 탄 이름 · 생김새.
 등급: crude 조잡한 탄 = 손으로 다시 채운 재생탄(RL) / normal 일반탄 = 민수용 연성탄(JHP · SP) 또는 표준 볼탄 / fmj = 군용 볼탄 / ap = 군용 철갑탄
 상표(회사 이름 · 상품명)는 쓰지 않음 — 군 제식 이름(M855 · 7N21 …)이나 일반 이름(JHP · SP · FMJ · AP)만.
 생김새: case = brass 황동 / steel 래커 칠한 강철(녹회색) · tip = hp 할로포인트 · sp 납 끝 · fmj 구리 · ap 검은 끝 · steel 쇠빛(강철심) · 칠 색(군용 표식)
 cal: {등급: (표기, 한글 설명, 탄피, 탄두, 탄두 끝 칠 색 또는 None)}"""
GREEN, BLACK, RED, VIOLET, SILVER, YELLOW = (60, 150, 60), (28, 28, 30), (200, 40, 40), (120, 60, 160), (190, 196, 204), (220, 190, 40)
R = {
    '9mm':       {'normal': ('JHP', '할로포인트', 'brass', 'hp', None), 'fmj': ('PST', '강철심 볼탄', 'steel', 'fmj', None), 'ap': ('7N21', '철갑탄', 'steel', 'ap', None)},
    '45acp':     {'normal': ('JHP', '할로포인트', 'brass', 'hp', None), 'fmj': ('M1911', '군용 볼탄', 'brass', 'fmj', None), 'ap': ('AP', '철갑탄', 'brass', 'ap', None)},
    '762x25':    {'normal': ('JHP', '할로포인트', 'brass', 'hp', None), 'fmj': ('P', '군용 볼탄', 'steel', 'fmj', None), 'ap': ('PST', '강철심탄', 'steel', 'steel', None)},
    '57x28':     {'normal': ('SB193', '아음속탄', 'brass', 'fmj', None), 'fmj': ('SS197', '볼탄', 'brass', 'fmj', (80, 110, 200)), 'ap': ('SS190', '철갑탄', 'brass', 'ap', None)},
    '46x30':     {'normal': ('JHP', '할로포인트', 'brass', 'hp', None), 'fmj': ('FMJ', '볼탄', 'brass', 'fmj', None), 'ap': ('AP', '철갑탄', 'brass', 'ap', None)},
    '22wmr':     {'normal': ('JHP', '할로포인트', 'brass', 'hp', None), 'fmj': ('FMJ', '볼탄', 'brass', 'fmj', None), 'ap': ('AP', '강철심탄', 'brass', 'steel', None)},
    '357mag':    {'normal': ('JHP', '할로포인트', 'brass', 'hp', None), 'fmj': ('FMJ', '볼탄', 'brass', 'fmj', None), 'ap': ('AP', '철갑탄', 'brass', 'ap', None)},
    '50ae':      {'normal': ('JHP', '할로포인트', 'brass', 'hp', None), 'fmj': ('FMJ', '볼탄', 'brass', 'fmj', None), 'ap': ('AP', '철갑탄', 'brass', 'ap', None)},
    '500mag':    {'normal': ('JSP', '반피갑탄', 'brass', 'sp', None), 'fmj': ('FMJ', '볼탄', 'brass', 'fmj', None), 'ap': ('AP', '철갑탄', 'brass', 'ap', None)},
    '45_70':     {'normal': ('JSP', '반피갑탄', 'brass', 'sp', None), 'fmj': ('FMJ', '볼탄', 'brass', 'fmj', None), 'ap': ('AP', '철갑탄', 'brass', 'ap', None)},
    '556x45':    {'normal': ('M193', '볼탄', 'brass', 'fmj', None), 'fmj': ('M855', '강철심 볼탄', 'brass', 'fmj', GREEN), 'ap': ('M995', '철갑탄', 'brass', 'fmj', BLACK)},
    '545x39':    {'normal': ('PS', '볼탄', 'steel', 'fmj', None), 'fmj': ('PP', '강화 관통탄', 'steel', 'fmj', VIOLET), 'ap': ('BS', '철갑탄', 'steel', 'fmj', BLACK)},
    '762x39':    {'normal': ('HP', '할로포인트', 'steel', 'hp', None), 'fmj': ('PS', '볼탄', 'steel', 'fmj', None), 'ap': ('BP', '철갑탄', 'steel', 'fmj', BLACK)},
    '58x42':     {'normal': ('DBP87', '볼탄', 'steel', 'fmj', None), 'fmj': ('DBP10', '강화 볼탄', 'steel', 'fmj', None), 'ap': ('DVC12', '철갑 저격탄', 'steel', 'fmj', BLACK)},
    '300blk':    {'normal': ('SUB', '아음속탄', 'brass', 'hp', None), 'fmj': ('FMJ', '볼탄', 'brass', 'fmj', None), 'ap': ('AP', '철갑탄', 'brass', 'fmj', BLACK)},
    '68x51fury': {'normal': ('SP', '반피갑탄', 'brass', 'sp', None), 'fmj': ('FMJ', '볼탄', 'brass', 'fmj', None), 'ap': ('AP', '철갑탄', 'brass', 'fmj', BLACK)},
    '308':       {'normal': ('SP', '반피갑탄', 'brass', 'sp', None), 'fmj': ('M80', '볼탄', 'brass', 'fmj', None), 'ap': ('M993', '철갑탄', 'brass', 'fmj', BLACK)},
    '30_06':     {'normal': ('SP', '반피갑탄', 'brass', 'sp', None), 'fmj': ('M2', '볼탄', 'brass', 'fmj', None), 'ap': ('M2AP', '철갑탄', 'brass', 'fmj', BLACK)},
    '762x54':    {'normal': ('LPS', '경량 볼탄', 'steel', 'fmj', None), 'fmj': ('7N1', '저격 볼탄', 'steel', 'fmj', None), 'ap': ('BS', '철갑탄', 'steel', 'fmj', BLACK)},
    '792x57':    {'normal': ('JSP', '반피갑탄', 'brass', 'sp', None), 'fmj': ('FMJ', '볼탄', 'brass', 'fmj', None), 'ap': ('SMK', '강철심 철갑탄', 'brass', 'fmj', BLACK)},
    '338':       {'normal': ('JSP', '반피갑탄', 'brass', 'sp', None), 'fmj': ('FMJ', '볼탄', 'brass', 'fmj', None), 'ap': ('AP', '철갑탄', 'brass', 'fmj', BLACK)},
    '50bmg':     {'normal': ('M33', '볼탄', 'brass', 'fmj', None), 'fmj': ('M8', '철갑소이탄', 'brass', 'fmj', SILVER), 'ap': ('M903', '분리 철갑탄', 'brass', 'fmj', YELLOW)},
    '12g':       {'normal': ('00BK', '벅샷', 'shell', 'shell', None), 'fmj': ('SLUG', '슬러그', 'shell', 'shell', None), 'ap': ('AP', '철갑 슬러그', 'shell', 'shell', None)},
}
CRUDE = ('RL', '재생탄')
def code(cal, grade): return CRUDE[0] if grade == 'crude' else R[cal][grade][0]
def desc(cal, grade): return CRUDE[1] if grade == 'crude' else R[cal][grade][1]
