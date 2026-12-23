# 반려견 (`companion_dog`) — 애니메이션 상세

> 표·그림(`anim/*.png`)·Java·`.bbmodel` 애니메이션은 같은 원본 데이터에서 자동으로 만든 것이라 서로 똑같다.
> 값은 모델 기본 자세에 더하는 값(회전 도, 위치 px) = Blockbench 키프레임 값 = Java `degreeVec`/`posVec` 인수. 보간 표시는 그 키프레임으로 들어오는 구간에 적용.

## 재생 규칙

앉기·엎드리기·배·먹기·마시기 중이 아니면 걷기/질주(달리는 중이면 GALLOP) → 나머지 상태 겹쳐 재생. 견종별 귀 표시·꼬리 기본 각도는 코드에 들어 있음.

## 대기 (`IDLE`) — 40틱 반복

그림: `anim/idle.png`

대기(반복): 숨 쉬며 가슴이 오르내리고 입을 살짝 벌려 헥헥, 꼬리를 느긋하게 흔듦, 16~28틱 고개를 갸웃, 32틱 오른귀가 쫑긋.

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `jaw` (-6, 0, 0) · `tail_2` (-0, 11.6, 0) · `tail_3` (-0, 24.8, 0) |
| 4 | catmullrom | `body` (-0.9, 0, 0) · `jaw` (-8.4, 0, 0) · `tail_1` (-0, -10.3, 0) · `tail_2` (-0, -9.5, 0) · `tail_3` (-0, 3.6, 0) |
| 8 | catmullrom | `body` (-1.4, 0, 0) · `jaw` (-9.8, 0, 0) · `tail_1` (-0, -6.3, 0) · `tail_2` (-0, -17.5, 0) · `tail_3` (-0, -22.6, 0) |
| 12 | catmullrom | `body` (-1.4, 0, 0) · `jaw` (-9.8, 0, 0) · `tail_1` (-0, 6.3, 0) · `tail_2` (-0, -1.3, 0) · `tail_3` (-0, -17.6, 0) |
| 16 | catmullrom | `body` (-0.9, 0, 0) · `head` (0, -12, 0) · `jaw` (-8.4, 0, 0) · `tail_1` (-0, 10.3, 0) · `tail_2` (-0, 16.7, 0) · `tail_3` (-0, 11.7, 0) |
| 20 | catmullrom | `head` (0, -12, 8) · `jaw` (-6, 0, 0) · `tail_2` (-0, 11.6, 0) · `tail_3` (-0, 24.8, 0) |
| 24 | catmullrom | `body` (0.9, 0, 0) · `head` (0, -12, 8) · `jaw` (-3.6, 0, 0) · `tail_1` (-0, -10.3, 0) · `tail_2` (-0, -9.5, 0) · `tail_3` (-0, 3.6, 0) |
| 28 | catmullrom | `body` (1.4, 0, 0) · `head` (0, -12, 0) · `jaw` (-2.2, 0, 0) · `tail_1` (-0, -6.3, 0) · `tail_2` (-0, -17.5, 0) · `tail_3` (-0, -22.6, 0) |
| 32 | catmullrom | `body` (1.4, 0, 0) · `ear_r_flop` (12, 0, 0) · `ear_r_up` (15, 0, 0) · `jaw` (-2.2, 0, 0) · `tail_1` (-0, 6.3, 0) · `tail_2` (-0, -1.3, 0) · `tail_3` (-0, -17.6, 0) |
| 36 | catmullrom | `body` (0.9, 0, 0) · `jaw` (-3.6, 0, 0) · `tail_1` (-0, 10.3, 0) · `tail_2` (-0, 16.7, 0) · `tail_3` (-0, 11.7, 0) |
| 40 | catmullrom | `jaw` (-6, 0, 0) · `tail_2` (-0, 11.6, 0) · `tail_3` (-0, 24.8, 0) |

## 걷기 (`WALK`) — 16틱 반복

그림: `anim/walk.png`

걷기(걸음 기준): 대각선 다리가 같이 움직이는 자연스러운 걸음, 발을 들 때 무릎·발목이 접힘, 머리가 걸음마다 살짝 끄덕, 꼬리 흔듦.

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `front_r_lower` (20, 0, 0) · `hind_l_lower` (-25, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_r_paw` (10, 0, 0) · `jaw` (-8, 0, 0) · `tail_2` (-0, 16.1, 0) · `tail_3` (-0, 34.5, 0) |
| 2 | catmullrom | `body` (0, -2.1, 0) · `front_l_upper` (17.7, 0, 0) · `front_r_lower` (14.1, 0, 0) · `front_r_upper` (-17.7, 0, 0) · `head` (-3, 0, 0) · `hind_l_lower` (-17.7, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (-15.6, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (15.6, 0, 0) · `jaw` (-8, 0, 0) · `tail_1` (-0, -15, 0) · `tail_2` (-0, -19.1, 0) · `tail_3` (-0, -5.9, 0) |
| 4 | catmullrom | `body` (0, -3, 0) · `body` [0, -0.3, 0] · `front_l_upper` (25, 0, 0) · `front_r_upper` (-25, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (-22, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (22, 0, 0) · `jaw` (-8, 0, 0) · `tail_2` (-0, -16.1, 0) · `tail_3` (-0, -34.5, 0) |
| 6 | catmullrom | `body` (0, -2.1, 0) · `front_l_lower` (14.1, 0, 0) · `front_l_upper` (17.7, 0, 0) · `front_r_upper` (-17.7, 0, 0) · `head` (3, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (-15.6, 0, 0) · `hind_r_lower` (-17.7, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (15.6, 0, 0) · `jaw` (-8, 0, 0) · `tail_1` (-0, 15, 0) · `tail_2` (-0, 19.1, 0) · `tail_3` (-0, 5.9, 0) |
| 8 | catmullrom | `front_l_lower` (20, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_r_lower` (-25, 0, 0) · `hind_r_paw` (10, 0, 0) · `jaw` (-8, 0, 0) · `tail_2` (-0, 16.1, 0) · `tail_3` (-0, 34.5, 0) |
| 10 | catmullrom | `body` (0, 2.1, 0) · `front_l_lower` (14.1, 0, 0) · `front_l_upper` (-17.7, 0, 0) · `front_r_upper` (17.7, 0, 0) · `head` (-3, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (15.6, 0, 0) · `hind_r_lower` (-17.7, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (-15.6, 0, 0) · `jaw` (-8, 0, 0) · `tail_1` (-0, -15, 0) · `tail_2` (-0, -19.1, 0) · `tail_3` (-0, -5.9, 0) |
| 12 | catmullrom | `body` (0, 3, 0) · `body` [0, -0.3, 0] · `front_l_upper` (-25, 0, 0) · `front_r_upper` (25, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (22, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (-22, 0, 0) · `jaw` (-8, 0, 0) · `tail_2` (-0, -16.1, 0) · `tail_3` (-0, -34.5, 0) |
| 14 | catmullrom | `body` (0, 2.1, 0) · `front_l_upper` (-17.7, 0, 0) · `front_r_lower` (14.1, 0, 0) · `front_r_upper` (17.7, 0, 0) · `head` (3, 0, 0) · `hind_l_lower` (-17.7, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (15.6, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (-15.6, 0, 0) · `jaw` (-8, 0, 0) · `tail_1` (-0, 15, 0) · `tail_2` (-0, 19.1, 0) · `tail_3` (-0, 5.9, 0) |
| 16 | catmullrom | `front_r_lower` (20, 0, 0) · `hind_l_lower` (-25, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_r_paw` (10, 0, 0) · `jaw` (-8, 0, 0) · `tail_2` (-0, 16.1, 0) · `tail_3` (-0, 34.5, 0) |

## 질주 (`GALLOP`) — 8틱 반복

그림: `anim/gallop.png`

질주(걸음 기준, 날렵하게): 네 발을 배 밑으로 모았다(4틱) 앞뒤로 쭉 펴며 날아오름(0틱), 허리가 접혔다 펴짐, 귀를 뒤로 젖히고 꼬리를 일직선으로 뻗음, 혀를 내밈.

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `body` [0, 0, -1] · `ear_l_flop` (-25, 0, 0) · `ear_l_up` (-25, 0, 0) · `ear_r_flop` (-25, 0, 0) · `ear_r_up` (-25, 0, 0) · `front_l_paw` (-15, 0, 0) · `front_l_upper` (35, 0, 0) · `front_r_paw` (-20, 0, 0) · `front_r_upper` (45, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (-50, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (-40, 0, 0) · `jaw` (-18, 0, 0) · `loin` (12, 0, 0) · `tail_1` (-25, 0, 0) · `tail_2` (-15, 0, 0) · `tail_3` (-5, 0, 0) |
| 1 | catmullrom | `body` (5.7, 0, 0) · `body` [0, 1.1, -0.7] · `ear_l_flop` (-25, 0, 0) · `ear_l_up` (-25, 0, 0) · `ear_r_flop` (-25, 0, 0) · `ear_r_up` (-25, 0, 0) · `front_l_paw` (-10.6, 0, 0) · `front_l_upper` (24.7, 0, 0) · `front_r_paw` (-14.1, 0, 0) · `front_r_upper` (31.8, 0, 0) · `head` (7.1, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (-35.4, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (-28.3, 0, 0) · `jaw` (-18, 0, 0) · `loin` (8.5, 0, 0) · `neck` (-7.1, 0, 0) · `tail_1` (-35.6, 0, 0) · `tail_2` (-25.6, 0, 0) · `tail_3` (-15.6, 0, 0) |
| 2 | catmullrom | `body` (8, 0, 0) · `body` [0, 1.5, -0] · `ear_l_flop` (-25, 0, 0) · `ear_l_up` (-25, 0, 0) · `ear_r_flop` (-25, 0, 0) · `ear_r_up` (-25, 0, 0) · `head` (10, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_r_paw` (10, 0, 0) · `jaw` (-18, 0, 0) · `neck` (-10, 0, 0) · `tail_1` (-40, 0, 0) · `tail_2` (-30, 0, 0) · `tail_3` (-20, 0, 0) |
| 3 | catmullrom | `body` (5.7, 0, 0) · `body` [0, 1.1, 0.7] · `ear_l_flop` (-25, 0, 0) · `ear_l_up` (-25, 0, 0) · `ear_r_flop` (-25, 0, 0) · `ear_r_up` (-25, 0, 0) · `front_l_lower` (17.7, 0, 0) · `front_l_upper` (-28.3, 0, 0) · `front_r_lower` (21.2, 0, 0) · `front_r_upper` (-24.7, 0, 0) · `head` (7.1, 0, 0) · `hind_l_lower` (-24.7, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (24.7, 0, 0) · `hind_r_lower` (-21.2, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (28.3, 0, 0) · `jaw` (-18, 0, 0) · `loin` (-7.1, 0, 0) · `neck` (-7.1, 0, 0) · `tail_1` (-35.6, 0, 0) · `tail_2` (-25.6, 0, 0) · `tail_3` (-15.6, 0, 0) |
| 4 | catmullrom | `body` [0, 0.2, 1] · `ear_l_flop` (-25, 0, 0) · `ear_l_up` (-25, 0, 0) · `ear_r_flop` (-25, 0, 0) · `ear_r_up` (-25, 0, 0) · `front_l_lower` (25, 0, 0) · `front_l_upper` (-40, 0, 0) · `front_r_lower` (30, 0, 0) · `front_r_upper` (-35, 0, 0) · `hind_l_lower` (-35, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (35, 0, 0) · `hind_r_lower` (-30, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (40, 0, 0) · `jaw` (-18, 0, 0) · `loin` (-10, 0, 0) · `tail_1` (-25, 0, 0) · `tail_2` (-15, 0, 0) · `tail_3` (-5, 0, 0) |
| 5 | catmullrom | `body` (-5.7, 0, 0) · `body` [0, 0.9, 0.7] · `ear_l_flop` (-25, 0, 0) · `ear_l_up` (-25, 0, 0) · `ear_r_flop` (-25, 0, 0) · `ear_r_up` (-25, 0, 0) · `front_l_lower` (17.7, 0, 0) · `front_l_upper` (-28.3, 0, 0) · `front_r_lower` (21.2, 0, 0) · `front_r_upper` (-24.7, 0, 0) · `head` (-7.1, 0, 0) · `hind_l_lower` (-24.7, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (24.7, 0, 0) · `hind_r_lower` (-21.2, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (28.3, 0, 0) · `jaw` (-18, 0, 0) · `loin` (-7.1, 0, 0) · `neck` (7.1, 0, 0) · `tail_1` (-14.4, 0, 0) · `tail_2` (-4.4, 0, 0) · `tail_3` (5.6, 0, 0) |
| 6 | catmullrom | `body` (-8, 0, 0) · `body` [0, 0.7, 0] · `ear_l_flop` (-25, 0, 0) · `ear_l_up` (-25, 0, 0) · `ear_r_flop` (-25, 0, 0) · `ear_r_up` (-25, 0, 0) · `head` (-10, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_r_paw` (10, 0, 0) · `jaw` (-18, 0, 0) · `neck` (10, 0, 0) · `tail_1` (-10, 0, 0) · `tail_3` (10, 0, 0) |
| 7 | catmullrom | `body` (-5.7, 0, 0) · `body` [0, 0, -0.7] · `ear_l_flop` (-25, 0, 0) · `ear_l_up` (-25, 0, 0) · `ear_r_flop` (-25, 0, 0) · `ear_r_up` (-25, 0, 0) · `front_l_paw` (-10.6, 0, 0) · `front_l_upper` (24.7, 0, 0) · `front_r_paw` (-14.1, 0, 0) · `front_r_upper` (31.8, 0, 0) · `head` (-7.1, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (-35.4, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (-28.3, 0, 0) · `jaw` (-18, 0, 0) · `loin` (8.5, 0, 0) · `neck` (7.1, 0, 0) · `tail_1` (-14.4, 0, 0) · `tail_2` (-4.4, 0, 0) · `tail_3` (5.6, 0, 0) |
| 8 | catmullrom | `body` [0, 0, -1] · `ear_l_flop` (-25, 0, 0) · `ear_l_up` (-25, 0, 0) · `ear_r_flop` (-25, 0, 0) · `ear_r_up` (-25, 0, 0) · `front_l_paw` (-15, 0, 0) · `front_l_upper` (35, 0, 0) · `front_r_paw` (-20, 0, 0) · `front_r_upper` (45, 0, 0) · `hind_l_paw` (10, 0, 0) · `hind_l_thigh` (-50, 0, 0) · `hind_r_paw` (10, 0, 0) · `hind_r_thigh` (-40, 0, 0) · `jaw` (-18, 0, 0) · `loin` (12, 0, 0) · `tail_1` (-25, 0, 0) · `tail_2` (-15, 0, 0) · `tail_3` (-5, 0, 0) |

## 앉기 (`SIT`) — 12틱, 마지막 자세 유지

그림: `anim/sit.png`

앉기: 엉덩이를 내리며 뒷다리를 접고 앞다리를 곧게 세움, 고개를 들어 주인을 봄. 유지(꼬리는 바닥을 쓸 듯 흔듦 — IDLE 의 꼬리가 겹쳐 재생).

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | 기본 자세 |
| 12 | catmullrom | `body` (-20, 0, 0) · `body` [0, -1.8, 0] · `front_l_upper` (20, 0, 0) · `front_r_upper` (20, 0, 0) · `head` (18, 0, 0) · `hind_l_lower` (100, 0, 0) · `hind_l_paw` (-40, 0, 0) · `hind_l_thigh` (-60, 0, 0) · `hind_r_lower` (100, 0, 0) · `hind_r_paw` (-40, 0, 0) · `hind_r_thigh` (-60, 0, 0) · `jaw` (-10, 0, 0) · `loin` (-30, 0, 0) · `neck` (10, 0, 0) |

## 엎드리기 (`LIE`) — 16틱, 마지막 자세 유지

그림: `anim/lie.png`

엎드리기: 앞다리를 앞으로 뻗고 뒷다리를 접으며 배를 바닥에 댐, 턱을 앞발 쪽으로 내림. 유지.

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | 기본 자세 |
| 16 | catmullrom | `body` [0, -6.4, 0] · `front_l_lower` (5, 0, 0) · `front_l_upper` (-80, 0, 0) · `front_r_lower` (10, 0, 0) · `front_r_upper` (-85, 0, 0) · `head` (-20, -15, 0) · `hind_l_lower` (-140, 0, 0) · `hind_l_paw` (30, 0, 0) · `hind_l_thigh` (85, 0, 0) · `hind_r_lower` (-140, 0, 0) · `hind_r_paw` (30, 0, 0) · `hind_r_thigh` (85, 0, 0) · `neck` (25, 0, 0) · `tail_1` (-40, -20, 0) · `tail_2` (-30, -20, 0) · `tail_3` (-20, -20, 0) |

## 배 만지기 (`BELLY`) — 60틱 한 번

그림: `anim/belly.png`

배 만지기: 엎드린 자세에서 옆으로 굴러(10틱) 발라당 뒤집혀 배를 보임(18틱) → 앞발을 가슴에 모으고 뒷다리를 번갈아 버둥, 몸을 좌우로 비비며 꼬리 흔듦, 입 벌려 헥헥 → 60틱 다시 엎드림.

| 틱 | 함께 일어나는 일 |
|---|---|
| 18 | 하트 입자 |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `body` [0, -6.4, 0] · `front_l_lower` (5, 0, 0) · `front_l_upper` (-80, 0, 0) · `front_r_lower` (10, 0, 0) · `front_r_upper` (-85, 0, 0) · `head` (-20, -15, 0) · `hind_l_lower` (-140, 0, 0) · `hind_l_paw` (30, 0, 0) · `hind_l_thigh` (85, 0, 0) · `hind_r_lower` (-140, 0, 0) · `hind_r_paw` (30, 0, 0) · `hind_r_thigh` (85, 0, 0) · `neck` (25, 0, 0) · `tail_1` (-40, -20, 0) · `tail_2` (-30, -20, 0) · `tail_3` (-20, -20, 0) |
| 10 | catmullrom | `body` (0, 0, 80) · `body` [0, -8.1, 0] · `front_l_lower` (5, 0, 0) · `front_l_upper` (-80, 0, 0) · `front_r_lower` (10, 0, 0) · `front_r_upper` (-85, 0, 0) · `head` (-20, -15, 0) · `hind_l_lower` (-140, 0, 0) · `hind_l_paw` (30, 0, 0) · `hind_l_thigh` (85, 0, 0) · `hind_r_lower` (-140, 0, 0) · `hind_r_paw` (30, 0, 0) · `hind_r_thigh` (85, 0, 0) · `neck` (25, 0, 0) · `tail_1` (-40, -20, 0) · `tail_2` (-30, -20, 0) · `tail_3` (-20, -20, 0) |
| 18 | catmullrom | `body` (0, 0, 165) · `body` [0, -0.4, 0] · `ear_l_flop` (-40, 0, 0) · `ear_l_up` (-40, 0, 0) · `ear_r_flop` (-40, 0, 0) · `ear_r_up` (-40, 0, 0) · `front_l_lower` (70, 0, 0) · `front_l_upper` (-40, 0, 0) · `front_r_lower` (80, 0, 0) · `front_r_upper` (-50, 0, 0) · `head` (20, 0, 15) · `hind_l_lower` (-50, 0, 0) · `hind_l_thigh` (30, 0, 0) · `hind_r_lower` (-60, 0, 0) · `hind_r_thigh` (40, 0, 0) · `jaw` (-25, 0, 0) · `neck` (10, 0, 0) · `tail_1` (0, -30, 0) · `tail_2` (0, -20, 0) · `tail_3` (0, -10, 0) |
| 22 | catmullrom | `body` (0, 0, 159) · `body` [0, -0.6, 0] · `ear_l_flop` (-40, 0, 0) · `ear_l_up` (-40, 0, 0) · `ear_r_flop` (-40, 0, 0) · `ear_r_up` (-40, 0, 0) · `front_l_lower` (140, 0, 0) · `front_l_upper` (-90, 0, 0) · `front_r_lower` (160, 0, 0) · `front_r_upper` (-90, 0, 0) · `head` (20, 0, 15) · `hind_l_lower` (-80, 0, 0) · `hind_l_thigh` (35, 0, 0) · `hind_r_lower` (-140, 0, 0) · `hind_r_thigh` (105, 0, 0) · `jaw` (-25, 0, 0) · `neck` (10, 0, 0) · `tail_1` (-0, -12, 0) · `tail_2` (-0, 2.9, 0) · `tail_3` (-0, -2.9, 0) |
| 26 | catmullrom | `body` (0, 0, 171) · `body` [0, -0.4, 0] · `ear_l_flop` (-40, 0, 0) · `ear_l_up` (-40, 0, 0) · `ear_r_flop` (-40, 0, 0) · `ear_r_up` (-40, 0, 0) · `front_l_lower` (140, 0, 0) · `front_l_upper` (-70, 0, 0) · `front_r_lower` (160, 0, 0) · `front_r_upper` (-110, 0, 0) · `head` (20, 0, 15) · `hind_l_lower` (-120, 0, 0) · `hind_l_thigh` (85, 0, 0) · `hind_r_lower` (-100, 0, 0) · `hind_r_thigh` (55, 0, 0) · `jaw` (-25, 0, 0) · `neck` (10, 0, 0) · `tail_1` (-0, -48, 0) · `tail_2` (-0, -42.9, 0) · `tail_3` (-0, -17.1, 0) |
| 30 | catmullrom | `body` (0, 0, 159) · `body` [0, -0.6, 0] · `ear_l_flop` (-40, 0, 0) · `ear_l_up` (-40, 0, 0) · `ear_r_flop` (-40, 0, 0) · `ear_r_up` (-40, 0, 0) · `front_l_lower` (140, 0, 0) · `front_l_upper` (-90, 0, 0) · `front_r_lower` (160, 0, 0) · `front_r_upper` (-90, 0, 0) · `head` (20, 0, 15) · `hind_l_lower` (-80, 0, 0) · `hind_l_thigh` (35, 0, 0) · `hind_r_lower` (-140, 0, 0) · `hind_r_thigh` (105, 0, 0) · `jaw` (-25, 0, 0) · `neck` (10, 0, 0) · `tail_1` (-0, -12, 0) · `tail_2` (-0, 2.9, 0) · `tail_3` (-0, -2.9, 0) |
| 34 | catmullrom | `body` (0, 0, 171) · `body` [0, -0.4, 0] · `ear_l_flop` (-40, 0, 0) · `ear_l_up` (-40, 0, 0) · `ear_r_flop` (-40, 0, 0) · `ear_r_up` (-40, 0, 0) · `front_l_lower` (140, 0, 0) · `front_l_upper` (-70, 0, 0) · `front_r_lower` (160, 0, 0) · `front_r_upper` (-110, 0, 0) · `head` (20, 0, 15) · `hind_l_lower` (-120, 0, 0) · `hind_l_thigh` (85, 0, 0) · `hind_r_lower` (-100, 0, 0) · `hind_r_thigh` (55, 0, 0) · `jaw` (-25, 0, 0) · `neck` (10, 0, 0) · `tail_1` (-0, -48, 0) · `tail_2` (-0, -42.9, 0) · `tail_3` (-0, -17.1, 0) |
| 38 | catmullrom | `body` (0, 0, 159) · `body` [0, -0.6, 0] · `ear_l_flop` (-40, 0, 0) · `ear_l_up` (-40, 0, 0) · `ear_r_flop` (-40, 0, 0) · `ear_r_up` (-40, 0, 0) · `front_l_lower` (140, 0, 0) · `front_l_upper` (-90, 0, 0) · `front_r_lower` (160, 0, 0) · `front_r_upper` (-90, 0, 0) · `head` (20, 0, 15) · `hind_l_lower` (-80, 0, 0) · `hind_l_thigh` (35, 0, 0) · `hind_r_lower` (-140, 0, 0) · `hind_r_thigh` (105, 0, 0) · `jaw` (-25, 0, 0) · `neck` (10, 0, 0) · `tail_1` (-0, -12, 0) · `tail_2` (-0, 2.9, 0) · `tail_3` (-0, -2.9, 0) |
| 42 | catmullrom | `body` (0, 0, 171) · `body` [0, -0.4, 0] · `ear_l_flop` (-40, 0, 0) · `ear_l_up` (-40, 0, 0) · `ear_r_flop` (-40, 0, 0) · `ear_r_up` (-40, 0, 0) · `front_l_lower` (140, 0, 0) · `front_l_upper` (-70, 0, 0) · `front_r_lower` (160, 0, 0) · `front_r_upper` (-110, 0, 0) · `head` (20, 0, 15) · `hind_l_lower` (-120, 0, 0) · `hind_l_thigh` (85, 0, 0) · `hind_r_lower` (-100, 0, 0) · `hind_r_thigh` (55, 0, 0) · `jaw` (-25, 0, 0) · `neck` (10, 0, 0) · `tail_1` (-0, -48, 0) · `tail_2` (-0, -42.9, 0) · `tail_3` (-0, -17.1, 0) |
| 46 | catmullrom | `body` (0, 0, 159) · `body` [0, -0.6, 0] · `ear_l_flop` (-40, 0, 0) · `ear_l_up` (-40, 0, 0) · `ear_r_flop` (-40, 0, 0) · `ear_r_up` (-40, 0, 0) · `front_l_lower` (140, 0, 0) · `front_l_upper` (-90, 0, 0) · `front_r_lower` (160, 0, 0) · `front_r_upper` (-90, 0, 0) · `head` (20, 0, 15) · `hind_l_lower` (-80, 0, 0) · `hind_l_thigh` (35, 0, 0) · `hind_r_lower` (-140, 0, 0) · `hind_r_thigh` (105, 0, 0) · `jaw` (-25, 0, 0) · `neck` (10, 0, 0) · `tail_1` (-0, -12, 0) · `tail_2` (-0, 2.9, 0) · `tail_3` (-0, -2.9, 0) |
| 50 | catmullrom | `body` (0, 0, 171) · `body` [0, -0.4, 0] · `ear_l_flop` (-40, 0, 0) · `ear_l_up` (-40, 0, 0) · `ear_r_flop` (-40, 0, 0) · `ear_r_up` (-40, 0, 0) · `front_l_lower` (140, 0, 0) · `front_l_upper` (-70, 0, 0) · `front_r_lower` (160, 0, 0) · `front_r_upper` (-110, 0, 0) · `head` (20, 0, 15) · `hind_l_lower` (-120, 0, 0) · `hind_l_thigh` (85, 0, 0) · `hind_r_lower` (-100, 0, 0) · `hind_r_thigh` (55, 0, 0) · `jaw` (-25, 0, 0) · `neck` (10, 0, 0) · `tail_1` (-0, -48, 0) · `tail_2` (-0, -42.9, 0) · `tail_3` (-0, -17.1, 0) |
| 54 | catmullrom | `body` (0, 0, 159) · `body` [0, -0.6, 0] · `ear_l_flop` (-40, 0, 0) · `ear_l_up` (-40, 0, 0) · `ear_r_flop` (-40, 0, 0) · `ear_r_up` (-40, 0, 0) · `front_l_lower` (140, 0, 0) · `front_l_upper` (-90, 0, 0) · `front_r_lower` (160, 0, 0) · `front_r_upper` (-90, 0, 0) · `head` (20, 0, 15) · `hind_l_lower` (-80, 0, 0) · `hind_l_thigh` (35, 0, 0) · `hind_r_lower` (-140, 0, 0) · `hind_r_thigh` (105, 0, 0) · `jaw` (-25, 0, 0) · `neck` (10, 0, 0) · `tail_1` (-0, -12, 0) · `tail_2` (-0, 2.9, 0) · `tail_3` (-0, -2.9, 0) |
| 60 | catmullrom | `body` [0, -6.4, 0] · `front_l_lower` (5, 0, 0) · `front_l_upper` (-80, 0, 0) · `front_r_lower` (10, 0, 0) · `front_r_upper` (-85, 0, 0) · `head` (-20, -15, 0) · `hind_l_lower` (-140, 0, 0) · `hind_l_paw` (30, 0, 0) · `hind_l_thigh` (85, 0, 0) · `hind_r_lower` (-140, 0, 0) · `hind_r_paw` (30, 0, 0) · `hind_r_thigh` (85, 0, 0) · `neck` (25, 0, 0) · `tail_1` (-40, -20, 0) · `tail_2` (-30, -20, 0) · `tail_3` (-20, -20, 0) |

## 머리 쓰다듬기 (`PET`) — 40틱 한 번

그림: `anim/pet.png`

머리 쓰다듬기: 4~12틱 고개를 숙여 손 쪽으로 기울이고 귀를 뒤로 눕힘 → 12~32틱 머리를 손에 비비듯 좌우로 문지름, 꼬리를 아주 빠르게 흔듦, 엉덩이까지 흔들림 → 40틱.

| 틱 | 함께 일어나는 일 |
|---|---|
| 12 | 하트 입자 |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `jaw` (-12, 0, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |
| 2 | catmullrom | `jaw` (-12, 0, 0) · `loin` (0, -6.9, 0) · `tail_2` (-0, -32.2, 0) · `tail_3` (-0, -69, 0) |
| 4 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, 0) · `jaw` (-12, 0, 0) · `loin` (0, 6.9, 0) · `neck` (10, 0, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |
| 6 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, 0) · `jaw` (-12, 0, 0) · `neck` (10, 0, 0) · `tail_2` (-0, -32.2, 0) · `tail_3` (-0, -69, 0) |
| 8 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, 0) · `jaw` (-12, 0, 0) · `loin` (0, -6.9, 0) · `neck` (10, 0, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |
| 10 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, 0) · `jaw` (-12, 0, 0) · `loin` (0, 6.9, 0) · `neck` (10, 0, 0) · `tail_2` (-0, -32.2, 0) · `tail_3` (-0, -69, 0) |
| 12 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, 17.1) · `jaw` (-12, 0, 0) · `neck` (10, 0, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |
| 14 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, 10.6) · `jaw` (-12, 0, 0) · `loin` (0, -6.9, 0) · `neck` (10, 0, 0) · `tail_2` (-0, -32.2, 0) · `tail_3` (-0, -69, 0) |
| 16 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, -10.6) · `jaw` (-12, 0, 0) · `loin` (0, 6.9, 0) · `neck` (10, 0, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |
| 18 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, -17.1) · `jaw` (-12, 0, 0) · `neck` (10, 0, 0) · `tail_2` (-0, -32.2, 0) · `tail_3` (-0, -69, 0) |
| 20 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, -0) · `jaw` (-12, 0, 0) · `loin` (0, -6.9, 0) · `neck` (10, 0, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |
| 22 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, 17.1) · `jaw` (-12, 0, 0) · `loin` (0, 6.9, 0) · `neck` (10, 0, 0) · `tail_2` (-0, -32.2, 0) · `tail_3` (-0, -69, 0) |
| 24 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, 10.6) · `jaw` (-12, 0, 0) · `neck` (10, 0, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |
| 26 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, -10.6) · `jaw` (-12, 0, 0) · `loin` (0, -6.9, 0) · `neck` (10, 0, 0) · `tail_2` (-0, -32.2, 0) · `tail_3` (-0, -69, 0) |
| 28 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, -17.1) · `jaw` (-12, 0, 0) · `loin` (0, 6.9, 0) · `neck` (10, 0, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |
| 30 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, -0) · `jaw` (-12, 0, 0) · `neck` (10, 0, 0) · `tail_2` (-0, -32.2, 0) · `tail_3` (-0, -69, 0) |
| 32 | catmullrom | `ear_l_flop` (-45, 0, 0) · `ear_l_up` (-45, 0, 0) · `ear_r_flop` (-45, 0, 0) · `ear_r_up` (-45, 0, 0) · `head` (18, 0, 17.1) · `jaw` (-12, 0, 0) · `loin` (0, -6.9, 0) · `neck` (10, 0, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |
| 34 | catmullrom | `jaw` (-12, 0, 0) · `loin` (0, 6.9, 0) · `tail_2` (-0, -32.2, 0) · `tail_3` (-0, -69, 0) |
| 36 | catmullrom | `jaw` (-12, 0, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |
| 38 | catmullrom | `jaw` (-12, 0, 0) · `loin` (0, -6.9, 0) · `tail_2` (-0, -32.2, 0) · `tail_3` (-0, -69, 0) |
| 40 | catmullrom | `jaw` (-12, 0, 0) · `loin` (0, 6.9, 0) · `tail_2` (-0, 32.2, 0) · `tail_3` (-0, 69, 0) |

## 짖기 (`BARK`) — 20틱 반복

그림: `anim/bark.png`

짖기(반복, 적을 바라보며): 앞다리를 버티고 서서 3·8·13·18틱마다 머리를 치켜들며 입을 쩍 벌려 짖음(소리), 귀 쫑긋, 꼬리 빳빳이 세움.

**이벤트 틱**: `BARK_1` 3틱, `BARK_2` 8틱, `BARK_3` 13틱, `BARK_4` 18틱

| 틱 | 함께 일어나는 일 |
|---|---|
| 3 | 짖는 소리 + 소음(반경 12) |
| 8 | 짖는 소리 |
| 13 | 짖는 소리 |
| 18 | 짖는 소리 |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | 기본 자세 |
| 3 | linear | `body` (-6, 0, 0) · `body` [0, 0.6, 0] · `ear_l_flop` (10, 0, 0) · `ear_l_up` (10, 0, 0) · `ear_r_flop` (10, 0, 0) · `ear_r_up` (10, 0, 0) · `front_l_upper` (15, 0, 0) · `front_r_upper` (15, 0, 0) · `head` (-12, 0, 0) · `hind_l_thigh` (-12, 0, 0) · `hind_r_thigh` (-12, 0, 0) · `jaw` (-40, 0, 0) · `neck` (-10, 0, 0) · `tail_1` (20, 6, 0) · `tail_2` (14, 7.6, 0) · `tail_3` (8, 2.4, 0) |
| 5 | linear | `body` (2, 0, 0) · `ear_l_flop` (10, 0, 0) · `ear_l_up` (10, 0, 0) · `ear_r_flop` (10, 0, 0) · `ear_r_up` (10, 0, 0) · `front_l_upper` (15, 0, 0) · `front_r_upper` (15, 0, 0) · `head` (6, 0, 0) · `hind_l_thigh` (-12, 0, 0) · `hind_r_thigh` (-12, 0, 0) · `tail_1` (20, -6, 0) · `tail_2` (14, -7.6, 0) · `tail_3` (8, -2.4, 0) |
| 8 | linear | `body` (-6, 0, 0) · `body` [0, 0.6, 0] · `ear_l_flop` (10, 0, 0) · `ear_l_up` (10, 0, 0) · `ear_r_flop` (10, 0, 0) · `ear_r_up` (10, 0, 0) · `front_l_upper` (15, 0, 0) · `front_r_upper` (15, 0, 0) · `head` (-12, 0, 0) · `hind_l_thigh` (-12, 0, 0) · `hind_r_thigh` (-12, 0, 0) · `jaw` (-40, 0, 0) · `neck` (-10, 0, 0) · `tail_1` (20, 0, 0) · `tail_2` (14, 6.4, 0) · `tail_3` (8, 13.8, 0) |
| 10 | linear | `body` (2, 0, 0) · `ear_l_flop` (10, 0, 0) · `ear_l_up` (10, 0, 0) · `ear_r_flop` (10, 0, 0) · `ear_r_up` (10, 0, 0) · `front_l_upper` (15, 0, 0) · `front_r_upper` (15, 0, 0) · `head` (6, 0, 0) · `hind_l_thigh` (-12, 0, 0) · `hind_r_thigh` (-12, 0, 0) · `tail_1` (20, -0, 0) · `tail_2` (14, -6.4, 0) · `tail_3` (8, -13.8, 0) |
| 13 | linear | `body` (-6, 0, 0) · `body` [0, 0.6, 0] · `ear_l_flop` (10, 0, 0) · `ear_l_up` (10, 0, 0) · `ear_r_flop` (10, 0, 0) · `ear_r_up` (10, 0, 0) · `front_l_upper` (15, 0, 0) · `front_r_upper` (15, 0, 0) · `head` (-12, 0, 0) · `hind_l_thigh` (-12, 0, 0) · `hind_r_thigh` (-12, 0, 0) · `jaw` (-40, 0, 0) · `neck` (-10, 0, 0) · `tail_1` (20, -6, 0) · `tail_2` (14, -7.6, 0) · `tail_3` (8, -2.4, 0) |
| 15 | linear | `body` (2, 0, 0) · `ear_l_flop` (10, 0, 0) · `ear_l_up` (10, 0, 0) · `ear_r_flop` (10, 0, 0) · `ear_r_up` (10, 0, 0) · `front_l_upper` (15, 0, 0) · `front_r_upper` (15, 0, 0) · `head` (6, 0, 0) · `hind_l_thigh` (-12, 0, 0) · `hind_r_thigh` (-12, 0, 0) · `tail_1` (20, 6, 0) · `tail_2` (14, 7.6, 0) · `tail_3` (8, 2.4, 0) |
| 18 | linear | `body` (-6, 0, 0) · `body` [0, 0.6, 0] · `ear_l_flop` (10, 0, 0) · `ear_l_up` (10, 0, 0) · `ear_r_flop` (10, 0, 0) · `ear_r_up` (10, 0, 0) · `front_l_upper` (15, 0, 0) · `front_r_upper` (15, 0, 0) · `head` (-12, 0, 0) · `hind_l_thigh` (-12, 0, 0) · `hind_r_thigh` (-12, 0, 0) · `jaw` (-40, 0, 0) · `neck` (-10, 0, 0) · `tail_1` (20, -0, 0) · `tail_2` (14, -6.4, 0) · `tail_3` (8, -13.8, 0) |
| 20 | linear | `body` (2, 0, 0) · `ear_l_flop` (10, 0, 0) · `ear_l_up` (10, 0, 0) · `ear_r_flop` (10, 0, 0) · `ear_r_up` (10, 0, 0) · `front_l_upper` (15, 0, 0) · `front_r_upper` (15, 0, 0) · `head` (6, 0, 0) · `hind_l_thigh` (-12, 0, 0) · `hind_r_thigh` (-12, 0, 0) · `tail_1` (20, 0, 0) · `tail_2` (14, 6.4, 0) · `tail_3` (8, 13.8, 0) |

## 으르렁 (`GROWL`) — 20틱 반복

그림: `anim/growl.png`

으르렁(반복): 자세를 낮추고 머리를 내밀어 이를 드러냄(턱 반쯤), 귀를 뒤로, 꼬리를 아래로 내림, 몸이 미세하게 떨림.

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `body` (8, 0, 0) · `ear_l_flop` (-35, 0, 0) · `ear_l_up` (-35, 0, 0) · `ear_r_flop` (-35, 0, 0) · `ear_r_up` (-35, 0, 0) · `front_l_lower` (-25, 0, 0) · `front_l_upper` (20, 0, 0) · `front_r_lower` (-25, 0, 0) · `front_r_upper` (20, 0, 0) · `head` (15, 0, 0) · `hind_l_lower` (-25, 0, 0) · `hind_l_thigh` (15, 0, 0) · `hind_r_lower` (-25, 0, 0) · `hind_r_thigh` (15, 0, 0) · `jaw` (-36, 0, 0) · `neck` (-20, 0, 0) · `tail_1` (-40, 0, 0) · `tail_2` (-40, 0, 0) · `tail_3` (-40, 0, 0) |
| 4 | catmullrom | `body` (8, 0, 0) · `ear_l_flop` (-35, 0, 0) · `ear_l_up` (-35, 0, 0) · `ear_r_flop` (-35, 0, 0) · `ear_r_up` (-35, 0, 0) · `front_l_lower` (-25, 0, 0) · `front_l_upper` (20, 0, 0) · `front_r_lower` (-25, 0, 0) · `front_r_upper` (20, 0, 0) · `head` (15, 0, 0) · `hind_l_lower` (-25, 0, 0) · `hind_l_thigh` (15, 0, 0) · `hind_r_lower` (-25, 0, 0) · `hind_r_thigh` (15, 0, 0) · `jaw` (-36, 0, 0) · `neck` (-20, 0, 0) · `tail_1` (-40, 0, 0) · `tail_2` (-40, 0, 0) · `tail_3` (-40, 0, 0) |
| 8 | catmullrom | `body` (8, 0, 0) · `ear_l_flop` (-35, 0, 0) · `ear_l_up` (-35, 0, 0) · `ear_r_flop` (-35, 0, 0) · `ear_r_up` (-35, 0, 0) · `front_l_lower` (-25, 0, 0) · `front_l_upper` (20, 0, 0) · `front_r_lower` (-25, 0, 0) · `front_r_upper` (20, 0, 0) · `head` (15, 0, 0) · `hind_l_lower` (-25, 0, 0) · `hind_l_thigh` (15, 0, 0) · `hind_r_lower` (-25, 0, 0) · `hind_r_thigh` (15, 0, 0) · `jaw` (-36, 0, 0) · `neck` (-20, 0, 0) · `tail_1` (-40, 0, 0) · `tail_2` (-40, 0, 0) · `tail_3` (-40, 0, 0) |
| 12 | catmullrom | `body` (8, 0, 0) · `ear_l_flop` (-35, 0, 0) · `ear_l_up` (-35, 0, 0) · `ear_r_flop` (-35, 0, 0) · `ear_r_up` (-35, 0, 0) · `front_l_lower` (-25, 0, 0) · `front_l_upper` (20, 0, 0) · `front_r_lower` (-25, 0, 0) · `front_r_upper` (20, 0, 0) · `head` (15, 0, 0) · `hind_l_lower` (-25, 0, 0) · `hind_l_thigh` (15, 0, 0) · `hind_r_lower` (-25, 0, 0) · `hind_r_thigh` (15, 0, 0) · `jaw` (-36, 0, 0) · `neck` (-20, 0, 0) · `tail_1` (-40, 0, 0) · `tail_2` (-40, 0, 0) · `tail_3` (-40, 0, 0) |
| 16 | catmullrom | `body` (8, 0, 0) · `ear_l_flop` (-35, 0, 0) · `ear_l_up` (-35, 0, 0) · `ear_r_flop` (-35, 0, 0) · `ear_r_up` (-35, 0, 0) · `front_l_lower` (-25, 0, 0) · `front_l_upper` (20, 0, 0) · `front_r_lower` (-25, 0, 0) · `front_r_upper` (20, 0, 0) · `head` (15, 0, 0) · `hind_l_lower` (-25, 0, 0) · `hind_l_thigh` (15, 0, 0) · `hind_r_lower` (-25, 0, 0) · `hind_r_thigh` (15, 0, 0) · `jaw` (-36, 0, 0) · `neck` (-20, 0, 0) · `tail_1` (-40, 0, 0) · `tail_2` (-40, 0, 0) · `tail_3` (-40, 0, 0) |
| 20 | catmullrom | `body` (8, 0, 0) · `ear_l_flop` (-35, 0, 0) · `ear_l_up` (-35, 0, 0) · `ear_r_flop` (-35, 0, 0) · `ear_r_up` (-35, 0, 0) · `front_l_lower` (-25, 0, 0) · `front_l_upper` (20, 0, 0) · `front_r_lower` (-25, 0, 0) · `front_r_upper` (20, 0, 0) · `head` (15, 0, 0) · `hind_l_lower` (-25, 0, 0) · `hind_l_thigh` (15, 0, 0) · `hind_r_lower` (-25, 0, 0) · `hind_r_thigh` (15, 0, 0) · `jaw` (-36, 0, 0) · `neck` (-20, 0, 0) · `tail_1` (-40, 0, 0) · `tail_2` (-40, 0, 0) · `tail_3` (-40, 0, 0) |

## 그릇에서 먹기 (`EAT`) — 10틱 반복

그림: `anim/eat.png`

그릇에서 먹기(반복): 고개를 그릇까지 숙이고 턱을 크게 벌렸다(0) 오므려 씹음(5틱), 꼬리 흔듦.

**이벤트 틱**: `CHEW` 5틱

| 틱 | 함께 일어나는 일 |
|---|---|
| 5 | 씹는 소리 · 그릇 1회분은 EAT 4번 반복(40틱)에 소모 |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `body` (12, 0, 0) · `body` [0, 0.8, 0] · `front_l_upper` (10, 0, 0) · `front_r_upper` (10, 0, 0) · `head` (-60, 0, 0) · `hind_l_thigh` (-5, 0, 0) · `hind_r_thigh` (-5, 0, 0) · `jaw` (-25, 0, 0) · `neck` (-55, 0, 0) · `tail_2` (-0, 12.9, 0) · `tail_3` (-0, 27.6, 0) |
| 5 | catmullrom | `body` (12, 0, 0) · `body` [0, 0.8, 0] · `front_l_upper` (10, 0, 0) · `front_r_upper` (10, 0, 0) · `head` (-65, 0, 0) · `hind_l_thigh` (-5, 0, 0) · `hind_r_thigh` (-5, 0, 0) · `jaw` (-2, 0, 0) · `neck` (-55, 0, 0) · `tail_2` (-0, -12.9, 0) · `tail_3` (-0, -27.6, 0) |
| 10 | catmullrom | `body` (12, 0, 0) · `body` [0, 0.8, 0] · `front_l_upper` (10, 0, 0) · `front_r_upper` (10, 0, 0) · `head` (-60, 0, 0) · `hind_l_thigh` (-5, 0, 0) · `hind_r_thigh` (-5, 0, 0) · `jaw` (-25, 0, 0) · `neck` (-55, 0, 0) · `tail_2` (-0, 12.9, 0) · `tail_3` (-0, 27.6, 0) |

## 물 마시기 (`DRINK`) — 6틱 반복

그림: `anim/drink.png`

물 마시기(반복): 고개를 숙이고 혀로 빠르게 할짝(3틱마다).

**이벤트 틱**: `LAP` 3틱

| 틱 | 함께 일어나는 일 |
|---|---|
| 3 | 할짝 소리 |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `body` (12, 0, 0) · `body` [0, 0.8, 0] · `front_l_upper` (10, 0, 0) · `front_r_upper` (10, 0, 0) · `head` (-30, 0, 0) · `hind_l_thigh` (-5, 0, 0) · `hind_r_thigh` (-5, 0, 0) · `jaw` (-6, 0, 0) · `neck` (-55, 0, 0) |
| 3 | catmullrom | `body` (12, 0, 0) · `body` [0, 0.8, 0] · `front_l_upper` (10, 0, 0) · `front_r_upper` (10, 0, 0) · `head` (-30, 0, 0) · `hind_l_thigh` (-5, 0, 0) · `hind_r_thigh` (-5, 0, 0) · `jaw` (-14, 0, 0) · `neck` (-55, 0, 0) |
| 6 | catmullrom | `body` (12, 0, 0) · `body` [0, 0.8, 0] · `front_l_upper` (10, 0, 0) · `front_r_upper` (10, 0, 0) · `head` (-30, 0, 0) · `hind_l_thigh` (-5, 0, 0) · `hind_r_thigh` (-5, 0, 0) · `jaw` (-6, 0, 0) · `neck` (-55, 0, 0) |

## 낑낑 (`WHINE`) — 30틱 반복

그림: `anim/whine.png`

낑낑(반복, 배고픔·목마름·주인을 잃음): 귀를 눕히고 고개를 숙였다 올려다봄, 꼬리를 다리 사이로 내리고 천천히 흔듦, 앞발 하나를 들었다 내림.

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `ear_l_flop` (-50, 0, 0) · `ear_l_up` (-50, 0, 0) · `ear_r_flop` (-50, 0, 0) · `ear_r_up` (-50, 0, 0) · `head` (15, 0, 0) · `jaw` (-3, 0, 0) · `neck` (5, 0, 0) · `tail_1` (-55, -0, 0) · `tail_2` (-45, -0, 0) · `tail_3` (-35, -0, 0) |
| 5 | catmullrom | `ear_l_flop` (-50, 0, 0) · `ear_l_up` (-50, 0, 0) · `ear_r_flop` (-50, 0, 0) · `ear_r_up` (-50, 0, 0) · `head` (2, 0, 6.9) · `jaw` (-3, 0, 0) · `neck` (5, 0, 0) · `tail_1` (-55, -8.7, 0) · `tail_2` (-45, -8.7, 0) · `tail_3` (-35, -8.7, 0) |
| 10 | catmullrom | `ear_l_flop` (-50, 0, 0) · `ear_l_up` (-50, 0, 0) · `ear_r_flop` (-50, 0, 0) · `ear_r_up` (-50, 0, 0) · `front_r_lower` (40, 0, 0) · `front_r_upper` (-25, 0, 0) · `head` (2, 0, -6.9) · `jaw` (-3, 0, 0) · `neck` (5, 0, 0) · `tail_1` (-55, 8.7, 0) · `tail_2` (-45, 8.7, 0) · `tail_3` (-35, 8.7, 0) |
| 15 | catmullrom | `ear_l_flop` (-50, 0, 0) · `ear_l_up` (-50, 0, 0) · `ear_r_flop` (-50, 0, 0) · `ear_r_up` (-50, 0, 0) · `front_r_lower` (40, 0, 0) · `front_r_upper` (-25, 0, 0) · `head` (15, 0, -0) · `jaw` (-3, 0, 0) · `neck` (5, 0, 0) · `tail_1` (-55, 0, 0) · `tail_2` (-45, 0, 0) · `tail_3` (-35, 0, 0) |
| 20 | catmullrom | `ear_l_flop` (-50, 0, 0) · `ear_l_up` (-50, 0, 0) · `ear_r_flop` (-50, 0, 0) · `ear_r_up` (-50, 0, 0) · `front_r_lower` (40, 0, 0) · `front_r_upper` (-25, 0, 0) · `head` (28, 0, 6.9) · `jaw` (-3, 0, 0) · `neck` (5, 0, 0) · `tail_1` (-55, -8.7, 0) · `tail_2` (-45, -8.7, 0) · `tail_3` (-35, -8.7, 0) |
| 25 | catmullrom | `ear_l_flop` (-50, 0, 0) · `ear_l_up` (-50, 0, 0) · `ear_r_flop` (-50, 0, 0) · `ear_r_up` (-50, 0, 0) · `head` (28, 0, -6.9) · `jaw` (-3, 0, 0) · `neck` (5, 0, 0) · `tail_1` (-55, 8.7, 0) · `tail_2` (-45, 8.7, 0) · `tail_3` (-35, 8.7, 0) |
| 30 | catmullrom | `ear_l_flop` (-50, 0, 0) · `ear_l_up` (-50, 0, 0) · `ear_r_flop` (-50, 0, 0) · `ear_r_up` (-50, 0, 0) · `head` (15, 0, -0) · `jaw` (-3, 0, 0) · `neck` (5, 0, 0) · `tail_1` (-55, 0, 0) · `tail_2` (-45, 0, 0) · `tail_3` (-35, 0, 0) |

## 냄새 맡기 (`SNIFF`) — 20틱 반복

그림: `anim/sniff.png`

냄새 맡기(반복, 주인 추적·구역 순찰): 코를 땅에 대고 좌우로 훑으며 걸음, 귀 쫑긋.

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `head` (-25, -0, 0) · `neck` (-45, 0, 0) · `tail_2` (-0, 12.9, 0) · `tail_3` (-0, 27.6, 0) |
| 4 | catmullrom | `head` (-25, -28.5, 0) · `neck` (-45, 0, 0) · `tail_1` (-0, -7.1, 0) · `tail_2` (-0, -19.4, 0) · `tail_3` (-0, -25.1, 0) |
| 8 | catmullrom | `head` (-25, -17.6, 0) · `neck` (-45, 0, 0) · `tail_1` (-0, 11.4, 0) · `tail_2` (-0, 18.5, 0) · `tail_3` (-0, 13.1, 0) |
| 12 | catmullrom | `head` (-25, 17.6, 0) · `neck` (-45, 0, 0) · `tail_1` (-0, -11.4, 0) · `tail_2` (-0, -10.6, 0) · `tail_3` (-0, 4, 0) |
| 16 | catmullrom | `head` (-25, 28.5, 0) · `neck` (-45, 0, 0) · `tail_1` (-0, 7.1, 0) · `tail_2` (-0, -1.4, 0) · `tail_3` (-0, -19.5, 0) |
| 20 | catmullrom | `head` (-25, 0, 0) · `neck` (-45, 0, 0) · `tail_2` (-0, 12.9, 0) · `tail_3` (-0, 27.6, 0) |

