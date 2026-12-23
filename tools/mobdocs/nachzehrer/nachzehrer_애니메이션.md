# 나흐체러 (`nachzehrer`) — 애니메이션 상세

> 이 표·그림(`anim/*.png`)·`NachzehrerAnimations.java`·`.bbmodel` 애니메이션은 **같은 원본 데이터에서 자동으로 만든 것**이라 서로 똑같다.
> 값은 모델 기본 자세에 **더하는 값**. 회전은 도, 위치는 픽셀(1칸 = 16px). 표의 값은 Blockbench 키프레임 값(= Java `degreeVec`/`posVec` 인수) 그대로.
> 보간: `catmullrom` = 부드럽게, `linear` = 직선(내리꽂기·물기처럼 빠른 순간). 보간 표시는 **그 키프레임으로 들어오는 구간**에 적용된다(바닐라 방식).

## 재생 규칙 (setupAnim — 이미 모델 파일에 들어 있음)

1. 매 프레임 `resetPose` → 2. 사망 중이면 사망만 → 3. 시체 흉내(깨어나는 중 아님)면 `FEIGN` 고정 자세 + 다리 4개·눈 혹 `visible=false` → 4. 깨어나는 중이면 `WAKE` 만 → 5. 그 밖: 공격 중이 아니면 `WALK`(limbSwing 기준), 항상 `IDLE`, 그리고 공격·피격 상태를 겹쳐 재생 → 6. 눈 혹이 대상을 따라봄(netHeadYaw·headPitch).

## 상태 흐름

```
시체 흉내 ──(플레이어 4칸 / 시체 맞음 / 6초 응시)──▶ 깨어남 20틱 ──▶ 공격 A ──▶ 추격(대기+걷기) ⇄ 공격 A·B·C
     ▲                                                             │
     └──────────────(24칸 이상 멀어짐 / 20초 못 때림 → 어두운 곳에서)─────┘
어느 상태든 체력 0 → 사망 60틱
```

## 대기 (`idle`) — 60틱 반복

그림: `anim/idle.png`

깨어 있을 때 기본. 몸통은 거의 고정, 매달린 시체·등의 눈·촉수만 시간차로 흔들림.

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | `head` (-2, 0, 0) · `right_leg` (-3, 0, 0) · `left_leg` (3, 0, 0) · `eye_bulb` (0, -12, 0) · `tendril_right_2` (0, -8, 0) · `tendril_left_1` (0, 10, 0) |
| 15 | catmullrom | `body` [0, -0.8, 0] · `head` (0, 0, 5) · `right_arm` (-6, 0, 2) · `left_arm` (5, 0, -3) · `maw_right` (0, 0, -5) · `maw_left` (0, 0, 5) · `eye_bulb` (8, 0, 0) · `front_right_leg_1` (2.4, -0, 0) · `front_right_leg_2` (-5.2, -1.7, 0) · `front_right_leg_3` (14.7, 1.4, 0) · `front_left_leg_1` (2.4, -0, 0) · `front_left_leg_2` (-5.2, 1.7, 0) · `front_left_leg_3` (14.7, -1.4, 0) · `hind_right_leg_1` (2.7, -0, 0) · `hind_right_leg_2` (-2.4, -1.9, 0) · `hind_right_leg_3` (9.3, 2.9, 0) · `hind_left_leg_1` (3.3, -0, 0) · `hind_left_leg_2` (0.2, -0.1, 0) · `hind_left_leg_3` (4, -1.6, 0) · `tendril_right_1` (0, -12, 0) · `tendril_left_2` (0, 8, 0) |
| 30 | catmullrom | `head` (2, 0, 0) · `right_leg` (3, 0, 0) · `left_leg` (-3, 0, 0) · `eye_bulb` (0, 12, 0) · `tendril_right_2` (0, 8, 0) · `tendril_left_1` (0, -10, 0) |
| 45 | catmullrom | `body` [0, -0.8, 0] · `head` (0, 0, -5) · `right_arm` (6, 0, -2) · `left_arm` (-5, 0, 3) · `maw_right` (0, 0, -5) · `maw_left` (0, 0, 5) · `eye_bulb` (-8, 0, 0) · `front_right_leg_1` (2.4, -0, 0) · `front_right_leg_2` (-5.2, -1.7, 0) · `front_right_leg_3` (14.7, 1.4, 0) · `front_left_leg_1` (2.4, -0, 0) · `front_left_leg_2` (-5.2, 1.7, 0) · `front_left_leg_3` (14.7, -1.4, 0) · `hind_right_leg_1` (2.7, -0, 0) · `hind_right_leg_2` (-2.4, -1.9, 0) · `hind_right_leg_3` (9.3, 2.9, 0) · `hind_left_leg_1` (3.3, -0, 0) · `hind_left_leg_2` (0.2, -0.1, 0) · `hind_left_leg_3` (4, -1.6, 0) · `tendril_right_1` (0, 12, 0) · `tendril_left_2` (0, -8, 0) |
| 60 | catmullrom | `head` (-2, 0, 0) · `right_leg` (-3, 0, 0) · `left_leg` (3, 0, 0) · `eye_bulb` (0, -12, 0) · `tendril_right_2` (0, -8, 0) · `tendril_left_1` (0, 10, 0) |

## 걷기 (`walk`) — 20틱 반복

그림: `anim/walk.png`

네 다리 순서 왼앞(0) → 오른뒤(5틱) → 오른앞(10틱) → 왼뒤(15틱). 다리마다 15틱 디딤(앞 12° → 뒤 12°) + 5틱 옮기기(최대 5px 들어 올림). 항상 세 다리 이상 디딤.

다리 한 개의 한 주기(φ = 0~1, 다리마다 시작 위치가 다름):

| φ | 다리 | 엉덩이 축 앞뒤 회전 | 들어 올림 |
|---|---|---|---|
| 0 | 디딤 시작(앞에 착지) | 앞 12° | 0 |
| 0 → 0.75 | 디딤(발끝 땅에 고정, 몸이 앞으로 지나감) | 앞 12° → 뒤 12° | 0 |
| 0.75 → 1 | 옮기기 | 뒤 12° → 앞 12° | 최대 5px (0.875 에서) |

시작 위치: 왼앞 0, 오른뒤 0.25, 오른앞 0.5, 왼뒤 0.75 → 어느 순간이든 세 다리 이상 디딤. 몸통 좌우 기울기 ±2°, 디딜 때 0.4px 내려앉음. 시체 머리 ±6°(3틱 늦게), 팔 ±10°(4틱 늦게), 다리 ±4°(5틱 늦게), 촉수 ±8°(6~7틱 늦게).
키프레임은 1틱마다(21개) — 값 전체는 `NachzehrerAnimations.WALK`.

## 시체 흉내 (`feign`) — 고정 자세

그림: `anim/feign.png`

바닥에 엎어진 광부 시체. 다리 4개는 숨김(visible=false), 등 아가리 닫힘, 눈 혹은 몸속으로.

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | linear | `body` (0, 0, 6) · `body` [0, -9, 0] · `head` (-6, 0, 10) · `head` [0, 2.4, 0] · `right_arm` (30, 0, 86) · `left_arm` (40, 0, -94) · `right_leg` (47, 0, 2) · `left_leg` (33, 0, -6) · `maw_right` (0, 0, 38) · `maw_left` (0, 0, -32) · `eye_bulb` [0, -4.5, 0] · `front_right_leg_1` (12.9, 6.2, 0) · `front_right_leg_2` (-15.9, 98.2, 0) · `front_right_leg_3` (-8.6, -66.2, 0) · `front_left_leg_1` (24.4, 9.4, 0) · `front_left_leg_2` (-13.9, 105.8, 0) · `front_left_leg_3` (-13.8, -69, 0) · `hind_right_leg_1` (14.2, -5.5, 0) · `hind_right_leg_2` (-8, -77.5, 0) · `hind_right_leg_3` (-9.8, 68.1, 0) · `hind_left_leg_1` (31.5, -7.5, 0) · `hind_left_leg_2` (-10, 169, 0) · `hind_left_leg_3` (-64.8, 21.7, 0) · `tendril_right_1` [0, 2, 0] · `tendril_right_2` [0, 2, 0] · `tendril_right_3` [0, 2, 0] · `tendril_left_1` [0, 2, 0] · `tendril_left_2` [0, 2, 0] · `tendril_left_3` [0, 2, 0] |

## 깨어남 (`wake`) — 20틱 한 번

그림: `anim/wake.png`

0틱: 다리 4개가 등을 찢고 위로 솟음(보이기 시작) → 5틱: 다리가 펼쳐져 바닥을 짚음 → 13틱: 몸이 들려 시체가 덜렁 → 16틱: 살짝 넘쳐 올라가며 아가리 활짝 → 20틱: 서 있는 자세. 20틱이 끝나면 바로 공격 A.

| 틱 | 함께 일어나는 일 (서버 판정 · 소리 · 입자) |
|---|---|
| 0 | 흙·돌가루 입자 폭발, 살 찢기는 소리, 히트박스 1.4×0.5 → 1.6×1.5 (`refreshDimensions`) |
| 5 | 다리 끝 4개 착지 딸깍 ×4 |
| 16 | 짧은 비명(아가리) |
| 20 | 깨어남 끝 → 다음 틱 공격 A 시작 |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | linear | `body` (0, 0, 6) · `body` [0, -9, 0] · `head` (-6, 0, 10) · `head` [0, 2.4, 0] · `right_arm` (30, 0, 86) · `left_arm` (40, 0, -94) · `right_leg` (47, 0, 2) · `left_leg` (33, 0, -6) · `maw_right` (0, 0, 38) · `maw_left` (0, 0, -32) · `eye_bulb` [0, -4.5, 0] · `front_right_leg_1` (29.9, 3.2, 0) · `front_right_leg_2` (62, 175.9, 0) · `front_right_leg_3` (-57.7, -151.3, 0) · `front_left_leg_1` (29.9, -3.2, 0) · `front_left_leg_2` (62, -175.9, 0) · `front_left_leg_3` (-57.7, 151.3, 0) · `hind_right_leg_1` (31.6, 1.7, 0) · `hind_right_leg_2` (63.2, -165.5, 0) · `hind_right_leg_3` (-71.2, 142.6, 0) · `hind_left_leg_1` (39.4, -1.7, 0) · `hind_left_leg_2` (71.7, 159.2, 0) · `hind_left_leg_3` (-71.3, -116.7, 0) · `tendril_right_1` [0, 2, 0] · `tendril_right_2` [0, 2, 0] · `tendril_right_3` [0, 2, 0] · `tendril_left_1` [0, 2, 0] · `tendril_left_2` [0, 2, 0] · `tendril_left_3` [0, 2, 0] |
| 5 | linear | `body` (0, 0, 6) · `body` [0, -9, 0] · `head` (-6, 0, 10) · `head` [0, 2.4, 0] · `right_arm` (30, 0, 86) · `left_arm` (40, 0, -94) · `right_leg` (47, 0, 2) · `left_leg` (33, 0, -6) · `maw_right` (0, 0, 20) · `maw_left` (0, 0, -16) · `eye_bulb` [0, -4.5, 0] · `front_right_leg_1` (16.6, 7, 0) · `front_right_leg_2` (-14.7, 59.4, 0) · `front_right_leg_3` (24.9, -56.4, 0) · `front_left_leg_1` (27.8, 11, 0) · `front_left_leg_2` (-12.2, 79.4, 0) · `front_left_leg_3` (10.1, -63.5, 0) · `hind_right_leg_1` (18.2, -6.2, 0) · `hind_right_leg_2` (-7, -53.5, 0) · `hind_right_leg_3` (11.8, 59.7, 0) · `hind_left_leg_1` (35.7, -9, 0) · `hind_left_leg_2` (-12.3, -91.4, 0) · `hind_left_leg_3` (15.9, 57.9, 0) · `tendril_right_1` [0, 2, 0] · `tendril_right_2` [0, 2, 0] · `tendril_right_3` [0, 2, 0] · `tendril_left_1` [0, 2, 0] · `tendril_left_2` [0, 2, 0] · `tendril_left_3` [0, 2, 0] |
| 13 | catmullrom | `body` (0, 0, -3) · `body` [0, -1, 0] · `head` (10, 0, -14) · `right_arm` (25, 0, 10) · `left_arm` (30, 0, -12) · `right_leg` (15, 0, 0) · `left_leg` (12, 0, 0) · `maw_right` (0, 0, -6) · `maw_left` (0, 0, 6) · `eye_bulb` [0, -1, 0] · `front_right_leg_1` (6.2, -2.5, 0) · `front_right_leg_2` (-5.5, -11.4, 0) · `front_right_leg_3` (17.2, 4.9, 0) · `front_left_leg_1` (-0.2, -2.2, 0) · `front_left_leg_2` (-6, -6.7, 0) · `front_left_leg_3` (16.3, 1.2, 0) · `hind_right_leg_1` (6.8, 2.2, 0) · `hind_right_leg_2` (-2.9, 6.2, 0) · `hind_right_leg_3` (12.4, 0.3, 0) · `hind_left_leg_1` (0.6, 1.6, 0) · `hind_left_leg_2` (-0.7, 10.4, 0) · `hind_left_leg_3` (6.6, -4.4, 0) |
| 16 | catmullrom | `body` (0, 0, 1) · `body` [0, 1, 0] · `head` (-6, 0, 10) · `right_arm` (-12, 0, -4) · `left_arm` (-14, 0, 4) · `maw_right` (0, 0, -16) · `maw_left` (0, 0, 16) · `eye_bulb` (12, 0, 0) · `eye_bulb` [0, 1, 0] · `front_right_leg_1` (-4.4, 0.6, 0) · `front_right_leg_2` (-2.1, 2.6, 0) · `front_left_leg_1` (-2.2, 0.7, 0) · `front_left_leg_2` (-1.8, 1.7, 0) · `hind_right_leg_1` (-4.9, -0.6, 0) · `hind_right_leg_2` (1.3, -1.1, 0) · `hind_right_leg_3` (-8.9, -2, 0) · `hind_left_leg_1` (-3.3, -0.5, 0) · `hind_left_leg_2` (-2.9, 2.1, 0) |
| 20 | catmullrom | 기본 자세 |

## 공격 A 솟구쳐 찌르기 (`attack_a`) — 24틱 한 번

그림: `anim/attack_a.png`

0~8틱 몸을 뒤로 낮추며 앞다리 둘을 머리 위로 치켜듦·아가리 활짝 → 8~10틱 정지(예비 끝, 바닥 표시) → 10~12틱 내리꽂기(빠르게, 직선 보간) → 12틱 타격 → 15틱까지 박힌 채 정지 → 24틱 복귀.

**타격 틱**: 12틱(앞다리 두 끝)

| 틱 | 함께 일어나는 일 (서버 판정 · 소리 · 입자) |
|---|---|
| 0 | 바닥 표시 시작(앞 부채꼴 ±30°, 2.9칸), 다리 끝 긁는 소리 |
| 9 | 방향 고정 |
| 10 | 바닥 표시 끝 |
| 12 | ◆ 서버 판정 (두 앞다리 끝 상자), 돌 깨지는 입자·쿵 소리 |
| 24 | 끝 — 대기 8초 시작 |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | 기본 자세 |
| 8 | catmullrom | `body` (-6, 0, 0) · `body` [0, -2, 3] · `head` (0, 0, 8) · `right_arm` (40, 0, 14) · `left_arm` (40, 0, -14) · `right_leg` (22, 0, 0) · `left_leg` (18, 0, 0) · `maw_right` (0, 0, -25) · `maw_left` (0, 0, 25) · `eye_bulb` (15, 0, 0) · `eye_bulb` [0, 1.5, 0] · `front_right_leg_1` (20.5, -2.9, 0) · `front_right_leg_2` (59.3, 156.3, 0) · `front_right_leg_3` (-43.8, -72.7, 0) · `front_left_leg_1` (20.5, 2.9, 0) · `front_left_leg_2` (59.3, -156.3, 0) · `front_left_leg_3` (-43.8, 72.7, 0) · `hind_right_leg_1` (12.5, -27.7, 0) · `hind_right_leg_2` (13.7, -27.8, 0) · `hind_right_leg_3` (6.4, 21.2, 0) · `hind_left_leg_1` (14.4, 26.2, 0) · `hind_left_leg_2` (16.2, 22.1, 0) · `hind_left_leg_3` (7.7, -13.5, 0) |
| 10 | linear | `body` (-7, 0, 0) · `body` [0, -2.2, 3.5] · `head` (0, 0, 8) · `right_arm` (40, 0, 14) · `left_arm` (40, 0, -14) · `right_leg` (22, 0, 0) · `left_leg` (18, 0, 0) · `maw_right` (0, 0, -25) · `maw_left` (0, 0, 25) · `eye_bulb` (15, 0, 0) · `eye_bulb` [0, 1.5, 0] · `front_right_leg_1` (20.5, -2.9, 0) · `front_right_leg_2` (59.3, 156.3, 0) · `front_right_leg_3` (-43.8, -72.7, 0) · `front_left_leg_1` (20.5, 2.9, 0) · `front_left_leg_2` (59.3, -156.3, 0) · `front_left_leg_3` (-43.8, 72.7, 0) · `hind_right_leg_1` (13.1, -33.1, 0) · `hind_right_leg_2` (16.7, -31.3, 0) · `hind_right_leg_3` (5.1, 24.8, 0) · `hind_left_leg_1` (15.2, 31.3, 0) · `hind_left_leg_2` (19.1, 25.7, 0) · `hind_left_leg_3` (7.4, -17.2, 0) |
| 12 | linear | `body` (8, 0, 0) · `body` [0, 0, -4] · `head` (-8, 0, -14) · `right_arm` (-30, 0, 0) · `left_arm` (-28, 0, 0) · `maw_right` (0, 0, -25) · `maw_left` (0, 0, 25) · `eye_bulb` (-8, 0, 0) · `eye_bulb` [0, 1, 0] · `front_right_leg_1` (-6.3, -24.5, 0) · `front_right_leg_2` (-6.4, 106.8, 0) · `front_left_leg_1` (-6.3, 24.5, 0) · `front_left_leg_2` (-6.4, -106.8, 0) · `hind_right_leg_1` (-15.4, 20.4, 0) · `hind_right_leg_2` (-12.8, 109.9, 0) · `hind_right_leg_3` (-14.6, -22.5, 0) · `hind_left_leg_1` (-14.8, -19.7, 0) · `hind_left_leg_2` (-10.1, -128.6, 0) |
| 15 | catmullrom | `body` (8, 0, 0) · `body` [0, -0.5, -4] · `head` (-4, 0, 6) · `right_arm` (-10, 0, 0) · `left_arm` (-8, 0, 0) · `maw_right` (0, 0, -25) · `maw_left` (0, 0, 25) · `eye_bulb` (-8, 0, 0) · `eye_bulb` [0, 1, 0] · `front_right_leg_1` (-6.3, -24.5, 0) · `front_right_leg_2` (-6.4, 106.8, 0) · `front_left_leg_1` (-6.3, 24.5, 0) · `front_left_leg_2` (-6.4, -106.8, 0) · `hind_right_leg_1` (-13.8, 20.6, 0) · `hind_right_leg_2` (-12.6, 110.7, 0) · `hind_right_leg_3` (-15.5, -25.2, 0) · `hind_left_leg_1` (-12.9, -19.9, 0) · `hind_left_leg_2` (-10.2, -113.7, 0) |
| 24 | catmullrom | 기본 자세 |

## 공격 B 다리 찌르기 2연타 (`attack_b`) — 24틱 한 번

그림: `anim/attack_b.png`

0~5틱 오른앞다리를 뒤로 당겨 듦(몸이 오른쪽으로 비틂) → 7틱 찌르기 타격 → 10틱 제자리 → 17틱 왼앞다리 당김 → 19틱 찌르기 타격(첫 타와 12틱 간격 — 무적 시간 10틱보다 길게) → 24틱 복귀.

**타격 틱**: 7틱(오른앞다리 끝), 19틱(왼앞다리 끝)

| 틱 | 함께 일어나는 일 (서버 판정 · 소리 · 입자) |
|---|---|
| 0 | 바닥 표시(일직선 3칸, 오른쪽) |
| 4 | 방향 고정 |
| 7 | ◆ 1타 판정(오른앞다리 끝) |
| 10 | 두 번째 바닥 표시(왼쪽) |
| 16 | 방향 고정 |
| 19 | ◆ 2타 판정(왼앞다리 끝) |
| 24 | 끝 |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | 기본 자세 |
| 5 | catmullrom | `body` (0, 8, 0) · `body` [0, 0, 1] · `head` (0, 0, 5) · `eye_bulb` (0, -10, 0) · `front_right_leg_1` (12.6, 16.3, 0) · `front_right_leg_2` (44.2, 135.2, 0) · `front_right_leg_3` (-31.6, -99.8, 0) · `front_left_leg_1` (-2, -6.8, 0) · `front_left_leg_2` (-8.4, 1.6, 0) · `front_left_leg_3` (11.8, -1.3, 0) · `hind_right_leg_1` (0.3, -17.1, 0) · `hind_right_leg_2` (3.2, -5.7, 0) · `hind_right_leg_3` (-2.5, 1.1, 0) · `hind_left_leg_1` (2.1, -6.8, 0) · `hind_left_leg_2` (3.6, -3.4, 0) |
| 7 | linear | `body` (0, 4, 0) · `body` [0, 0, -1.5] · `head` (0, 0, -6) · `right_arm` (-15, 0, 0) · `eye_bulb` (0, -6, 0) · `front_right_leg_1` (-7.8, -24.1, 0) · `front_right_leg_2` (16, 145.8, 0) · `front_right_leg_3` (-7.3, -32.6, 0) · `front_left_leg_1` (2.2, -13.3, 0) · `front_left_leg_2` (4.2, -5.1, 0) · `hind_right_leg_1` (-2.8, 1.2, 0) · `hind_right_leg_2` (-9, -1.4, 0) · `hind_right_leg_3` (9.2, 1.6, 0) · `hind_left_leg_1` (-2.1, -13, 0) · `hind_left_leg_2` (-5.2, -4.9, 0) |
| 10 | catmullrom | 기본 자세 |
| 17 | catmullrom | `body` (0, -8, 0) · `body` [0, 0, 1] · `head` (0, 0, -5) · `eye_bulb` (0, 10, 0) · `front_right_leg_1` (-2, 6.8, 0) · `front_right_leg_2` (-8.4, -1.6, 0) · `front_right_leg_3` (11.8, 1.3, 0) · `front_left_leg_1` (12.6, -16.3, 0) · `front_left_leg_2` (44.2, -135.2, 0) · `front_left_leg_3` (-31.6, 99.8, 0) · `hind_right_leg_1` (2.3, 6.8, 0) · `hind_right_leg_2` (7.3, 3.1, 0) · `hind_right_leg_3` (-8.9, -2, 0) · `hind_left_leg_1` (0.3, 17.1, 0) · `hind_left_leg_2` (2.6, 6.1, 0) |
| 19 | linear | `body` (0, -4, 0) · `body` [0, 0, -1.5] · `head` (0, 0, 8) · `left_arm` (-15, 0, 0) · `eye_bulb` (0, 6, 0) · `front_right_leg_1` (2.2, 13.3, 0) · `front_right_leg_2` (4.2, 5.1, 0) · `front_left_leg_1` (-7.8, 24.1, 0) · `front_left_leg_2` (16, -145.8, 0) · `front_left_leg_3` (-7.3, 32.6, 0) · `hind_right_leg_1` (-2.3, 13, 0) · `hind_right_leg_2` (-8.2, 6.9, 0) · `hind_right_leg_3` (8.4, -2.1, 0) · `hind_left_leg_1` (-2.5, -1.2, 0) · `hind_left_leg_2` (-7, 7.2, 0) · `hind_left_leg_3` (3.6, -1.8, 0) |
| 24 | catmullrom | 기본 자세 |

## 공격 C 등 아가리 물기 (`attack_c`) — 24틱 한 번

그림: `anim/attack_c.png`

0~6틱 몸을 낮추고 앞으로 숙이며 아가리 활짝 → 8틱 닫아 물기(타격) → 14틱 다시 엶 → 19틱 물기(타격, 첫 타와 11틱 간격) → 24틱 복귀. 다리 끝은 계속 땅에 고정.

**타격 틱**: 8틱(등 아가리), 19틱(등 아가리)

| 틱 | 함께 일어나는 일 (서버 판정 · 소리 · 입자) |
|---|---|
| 0 | 바닥 표시(원 1.5칸), 아가리 여는 끈적한 소리 |
| 8 | ◆ 1타 판정 + 1초 붙잡기 시작, 뼈 씹는 소리 |
| 19 | ◆ 2타 판정 |
| 24 | 끝 |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | catmullrom | 기본 자세 |
| 6 | catmullrom | `body` (14, 0, 0) · `body` [0, -5, -1] · `head` (-24, 0, 10) · `head` [0, 2, 0] · `right_arm` (60, 0, 40) · `left_arm` (66, 0, -42) · `maw_right` (0, 0, -30) · `maw_left` (0, 0, 30) · `eye_bulb` (20, 0, 0) · `eye_bulb` [0, -1, 0] · `front_right_leg_1` (20.5, 32.2, 0) · `front_right_leg_2` (10.3, 64.8, 0) · `front_right_leg_3` (15.2, -49.4, 0) · `front_left_leg_1` (20.5, -32.2, 0) · `front_left_leg_2` (10.3, -64.8, 0) · `front_left_leg_3` (15.2, 49.4, 0) · `hind_right_leg_1` (-1.3, 18.1, 0) · `hind_right_leg_2` (-7, 85.3, 0) · `hind_right_leg_3` (1.1, -46.6, 0) · `hind_left_leg_1` (1.5, -16.6, 0) · `hind_left_leg_2` (-4.7, -114, 0) · `hind_left_leg_3` (-3.6, 36.8, 0) |
| 8 | linear | `body` (16, 0, 0) · `body` [0, -6, -2] · `head` (-30, 0, -8) · `head` [0, 2.5, 0] · `right_arm` (64, 0, 46) · `left_arm` (70, 0, -46) · `maw_right` (0, 0, 42) · `maw_left` (0, 0, -36) · `eye_bulb` (-10, 0, 0) · `eye_bulb` [0, -2, 0] · `front_right_leg_1` (21.5, 45.6, 0) · `front_right_leg_2` (20.9, 69.6, 0) · `front_right_leg_3` (10.2, -57.2, 0) · `front_left_leg_1` (21.5, -45.6, 0) · `front_left_leg_2` (20.9, -69.6, 0) · `front_left_leg_3` (10.2, 57.2, 0) · `hind_right_leg_1` (-3.6, 22.6, 0) · `hind_right_leg_2` (-5.5, 107.8, 0) · `hind_right_leg_3` (-15.6, -52.3, 0) · `hind_left_leg_1` (-0.3, -21.2, 0) · `hind_left_leg_2` (-1.1, -134.9, 0) · `hind_left_leg_3` (-17.9, 38.5, 0) · `tendril_left_1` [0, 1, 0] · `tendril_left_2` [0, 1, 0] · `tendril_left_3` [0, 1, 0] |
| 14 | catmullrom | `body` (14, 0, 0) · `body` [0, -5, -1] · `head` (-24, 0, 10) · `head` [0, 2, 0] · `right_arm` (60, 0, 40) · `left_arm` (66, 0, -42) · `maw_right` (0, 0, -30) · `maw_left` (0, 0, 30) · `eye_bulb` (20, 0, 0) · `eye_bulb` [0, -1, 0] · `front_right_leg_1` (20.5, 32.2, 0) · `front_right_leg_2` (10.3, 64.8, 0) · `front_right_leg_3` (15.2, -49.4, 0) · `front_left_leg_1` (20.5, -32.2, 0) · `front_left_leg_2` (10.3, -64.8, 0) · `front_left_leg_3` (15.2, 49.4, 0) · `hind_right_leg_1` (-1.3, 18.1, 0) · `hind_right_leg_2` (-7, 85.3, 0) · `hind_right_leg_3` (1.1, -46.6, 0) · `hind_left_leg_1` (1.5, -16.6, 0) · `hind_left_leg_2` (-4.7, -114, 0) · `hind_left_leg_3` (-3.6, 36.8, 0) |
| 19 | linear | `body` (16, 0, 0) · `body` [0, -6, -2] · `head` (-30, 0, -8) · `head` [0, 2.5, 0] · `right_arm` (64, 0, 46) · `left_arm` (70, 0, -46) · `maw_right` (0, 0, 42) · `maw_left` (0, 0, -36) · `eye_bulb` (-10, 0, 0) · `eye_bulb` [0, -2, 0] · `front_right_leg_1` (21.5, 45.6, 0) · `front_right_leg_2` (20.9, 69.6, 0) · `front_right_leg_3` (10.2, -57.2, 0) · `front_left_leg_1` (21.5, -45.6, 0) · `front_left_leg_2` (20.9, -69.6, 0) · `front_left_leg_3` (10.2, 57.2, 0) · `hind_right_leg_1` (-3.6, 22.6, 0) · `hind_right_leg_2` (-5.5, 107.8, 0) · `hind_right_leg_3` (-15.6, -52.3, 0) · `hind_left_leg_1` (-0.3, -21.2, 0) · `hind_left_leg_2` (-1.1, -134.9, 0) · `hind_left_leg_3` (-17.9, 38.5, 0) · `tendril_left_1` [0, 1, 0] · `tendril_left_2` [0, 1, 0] · `tendril_left_3` [0, 1, 0] |
| 24 | catmullrom | 기본 자세 |

## 피격 (`hurt`) — 8틱 한 번

그림: `anim/hurt.png`

2틱 만에 몸이 뒤로 움찔·기울고 아가리가 반쯤 닫히며 눈이 움츠러듦 → 4틱 반동 → 8틱 복귀.

| 틱 | 함께 일어나는 일 (서버 판정 · 소리 · 입자) |
|---|---|
| 0 | 피격 소리. 시체(몸통·머리·팔다리)를 맞으면 70%, 아가리가 열린 동안 눈 혹을 맞으면 200% |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | linear | 기본 자세 |
| 2 | linear | `body` (0, 0, -6) · `body` [0, 0.6, 0.8] · `head` (0, 0, 15) · `right_arm` (12, 0, 0) · `left_arm` (-10, 0, 0) · `maw_right` (0, 0, 20) · `maw_left` (0, 0, -20) · `eye_bulb` [0, -1.5, 0] · `front_right_leg_1` (2.7, -8.3, 0) · `front_right_leg_2` (-1.6, -17.4, 0) · `front_left_leg_1` (-9.7, -0.2, 0) · `front_left_leg_2` (-4.2, -12.4, 0) · `hind_right_leg_1` (6.3, -0.5, 0) · `hind_right_leg_2` (6, 9.8, 0) · `hind_right_leg_3` (-8.9, -2, 0) · `hind_left_leg_1` (-9.2, 6.5, 0) · `hind_left_leg_2` (0.8, 17.2, 0) |
| 4 | catmullrom | `body` (0, 0, 3) · `body` [0, 0.2, 0.3] · `head` (0, 0, -6) · `front_right_leg_1` (-4.4, 0.7, 0) · `front_right_leg_2` (-1.7, 5.7, 0) · `front_left_leg_1` (2, 3.7, 0) · `front_left_leg_2` (-0.6, 7.6, 0) · `hind_right_leg_1` (-3.8, -3.2, 0) · `hind_right_leg_2` (3.9, -3.6, 0) · `hind_right_leg_3` (-8.9, -2, 0) · `hind_left_leg_1` (3.2, 0, 0) · `hind_left_leg_2` (0.8, -6.9, 0) |
| 8 | catmullrom | 기본 자세 |

## 사망 (`death`) — 60틱, 마지막 자세 유지

그림: `anim/death.png`

8틱 오른앞다리 무릎이 꺾임 → 16틱 왼앞다리도 꺾여 앞이 주저앉음 → 26틱 네 다리 모두 꺾여 시체가 바닥으로 → 34~46틱 등 아가리가 활짝 열리며 기생체 눈 혹이 밀려 나와 촉수와 함께 경련 → 52틱 눈 혹이 앞으로 축 늘어짐 → 60틱 정지(마지막 자세 유지).

| 틱 | 함께 일어나는 일 (서버 판정 · 소리 · 입자) |
|---|---|
| 0 | 판정·AI 정지 |
| 8 | 다리 꺾이는 뚝 소리 |
| 34 | 아가리에서 피 입자, 기생체 비명 |
| 60 | 정지 — 시체는 5초 뒤 사라짐, 드롭 |

| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] |
|---|---|---|
| 0 | linear | 기본 자세 |
| 8 | catmullrom | `body` (0, 0, -8) · `body` [0, -2, 0] · `head` (0, 0, -10) · `right_arm` (30, 0, 55) · `left_arm` (10, 0, -10) · `front_right_leg_1` (-47, 5.6, 0) · `front_right_leg_2` (61.7, -177.2, 0) · `front_right_leg_3` (-41.3, -157.1, 0) · `front_left_leg_1` (-3, -5.5, 0) · `front_left_leg_2` (-8, -22.9, 0) · `front_left_leg_3` (22.9, 9.8, 0) · `hind_right_leg_1` (15.1, 7.4, 0) · `hind_right_leg_2` (-4.3, 25.8, 0) · `hind_right_leg_3` (21.3, -10.8, 0) · `hind_left_leg_1` (-1.6, 4.1, 0) · `hind_left_leg_2` (-1.4, 31, 0) · `hind_left_leg_3` (10.5, -15, 0) |
| 16 | catmullrom | `body` (6, 0, -6) · `body` [0, -5, 0] · `head` (-10, 0, 14) · `right_arm` (30, 0, 76) · `left_arm` (30, 0, -78) · `right_leg` (30, 0, 0) · `left_leg` (20, 0, 0) · `front_right_leg_1` (-30.7, 7.1, 0) · `front_right_leg_2` (43.9, -179.2, 0) · `front_right_leg_3` (-39.6, -153.9, 0) · `front_left_leg_1` (-44.1, -7.3, 0) · `front_left_leg_2` (48.9, -177.5, 0) · `front_left_leg_3` (-37, 148.5, 0) · `hind_right_leg_1` (14.5, 15.1, 0) · `hind_right_leg_2` (-6.3, 63.9, 0) · `hind_right_leg_3` (18.1, -44.7, 0) · `hind_left_leg_1` (5.3, -1.8, 0) · `hind_left_leg_2` (-10.7, 28.9, 0) · `hind_left_leg_3` (23.2, -30.9, 0) |
| 26 | catmullrom | `body` (4, 0, -4) · `body` [0, -8, 0] · `head` (-12, 0, 18) · `head` [0, 3, 0] · `right_arm` (30, 0, 88) · `left_arm` (40, 0, -96) · `right_leg` (44, 0, 0) · `left_leg` (30, 0, 0) · `front_right_leg_1` (-20.9, 6.9, 0) · `front_right_leg_2` (34.4, -178.1, 0) · `front_right_leg_3` (-41.9, -154.9, 0) · `front_left_leg_1` (-30.1, -8.2, 0) · `front_left_leg_2` (37.3, -178.4, 0) · `front_left_leg_3` (-39.6, 150.6, 0) · `hind_right_leg_1` (-24.9, -2.1, 0) · `hind_right_leg_2` (34.7, -165.9, 0) · `hind_right_leg_3` (-52.3, 156, 0) · `hind_left_leg_1` (-26.3, 4.6, 0) · `hind_left_leg_2` (54.1, 159.1, 0) · `hind_left_leg_3` (-50.1, -146.8, 0) · `tendril_right_1` [0, 1.2, 0] · `tendril_right_2` [0, 1.2, 0] · `tendril_right_3` [0, 1.2, 0] · `tendril_left_1` [0, 1.2, 0] · `tendril_left_2` [0, 1.2, 0] · `tendril_left_3` [0, 1.2, 0] |
| 34 | catmullrom | `body` (4, 0, -4) · `body` [0, -8, 0] · `head` (-12, 0, 18) · `head` [0, 3, 0] · `right_arm` (30, 0, 88) · `left_arm` (40, 0, -96) · `right_leg` (44, 0, 0) · `left_leg` (30, 0, 0) · `maw_right` (0, 0, -35) · `maw_left` (0, 0, 35) · `eye_bulb` (30, 0, 0) · `eye_bulb` [0, 3, -1] · `front_right_leg_1` (-20.9, 6.9, 0) · `front_right_leg_2` (34.4, -178.1, 0) · `front_right_leg_3` (-41.9, -154.9, 0) · `front_left_leg_1` (-30.1, -8.2, 0) · `front_left_leg_2` (37.3, -178.4, 0) · `front_left_leg_3` (-39.6, 150.6, 0) · `hind_right_leg_1` (-24.9, -2.1, 0) · `hind_right_leg_2` (34.7, -165.9, 0) · `hind_right_leg_3` (-52.3, 156, 0) · `hind_left_leg_1` (-26.3, 4.6, 0) · `hind_left_leg_2` (54.1, 159.1, 0) · `hind_left_leg_3` (-50.1, -146.8, 0) · `tendril_right_1` (0, -30, 0) · `tendril_right_1` [0, 1.2, 0] · `tendril_right_2` [0, 1.2, 0] · `tendril_right_3` [0, 1.2, 0] · `tendril_left_1` (0, 30, 0) · `tendril_left_1` [0, 1.2, 0] · `tendril_left_2` [0, 1.2, 0] · `tendril_left_3` [0, 1.2, 0] |
| 40 | catmullrom | `body` (4, 0, -4) · `body` [0, -8, 0] · `head` (-12, 0, 18) · `head` [0, 3, 0] · `right_arm` (30, 0, 88) · `left_arm` (40, 0, -96) · `right_leg` (44, 0, 0) · `left_leg` (30, 0, 0) · `maw_right` (0, 0, -35) · `maw_left` (0, 0, 35) · `eye_bulb` (-20, 0, 10) · `eye_bulb` [0, 3, -1] · `front_right_leg_1` (-20.9, 6.9, 0) · `front_right_leg_2` (34.4, -178.1, 0) · `front_right_leg_3` (-41.9, -154.9, 0) · `front_left_leg_1` (-30.1, -8.2, 0) · `front_left_leg_2` (37.3, -178.4, 0) · `front_left_leg_3` (-39.6, 150.6, 0) · `hind_right_leg_1` (-24.9, -2.1, 0) · `hind_right_leg_2` (34.7, -165.9, 0) · `hind_right_leg_3` (-52.3, 156, 0) · `hind_left_leg_1` (-26.3, 4.6, 0) · `hind_left_leg_2` (54.1, 159.1, 0) · `hind_left_leg_3` (-50.1, -146.8, 0) · `tendril_right_1` (0, 25, 0) · `tendril_right_1` [0, 1.2, 0] · `tendril_right_2` [0, 1.2, 0] · `tendril_right_3` [0, 1.2, 0] · `tendril_left_1` (0, -25, 0) · `tendril_left_1` [0, 1.2, 0] · `tendril_left_2` [0, 1.2, 0] · `tendril_left_3` [0, 1.2, 0] |
| 46 | catmullrom | `body` (4, 0, -4) · `body` [0, -8, 0] · `head` (-12, 0, 18) · `head` [0, 3, 0] · `right_arm` (30, 0, 88) · `left_arm` (40, 0, -96) · `right_leg` (44, 0, 0) · `left_leg` (30, 0, 0) · `maw_right` (0, 0, -30) · `maw_left` (0, 0, 30) · `eye_bulb` (10, 0, -8) · `eye_bulb` [0, 3, -1] · `front_right_leg_1` (-20.9, 6.9, 0) · `front_right_leg_2` (34.4, -178.1, 0) · `front_right_leg_3` (-41.9, -154.9, 0) · `front_left_leg_1` (-30.1, -8.2, 0) · `front_left_leg_2` (37.3, -178.4, 0) · `front_left_leg_3` (-39.6, 150.6, 0) · `hind_right_leg_1` (-24.9, -2.1, 0) · `hind_right_leg_2` (34.7, -165.9, 0) · `hind_right_leg_3` (-52.3, 156, 0) · `hind_left_leg_1` (-26.3, 4.6, 0) · `hind_left_leg_2` (54.1, 159.1, 0) · `hind_left_leg_3` (-50.1, -146.8, 0) · `tendril_right_1` (0, -20, 0) · `tendril_right_1` [0, 1.2, 0] · `tendril_right_2` [0, 1.2, 0] · `tendril_right_3` [0, 1.2, 0] · `tendril_left_1` (0, 20, 0) · `tendril_left_1` [0, 1.2, 0] · `tendril_left_2` [0, 1.2, 0] · `tendril_left_3` [0, 1.2, 0] |
| 52 | catmullrom | `body` (4, 0, -4) · `body` [0, -8, 0] · `head` (-12, 0, 18) · `head` [0, 3, 0] · `right_arm` (30, 0, 88) · `left_arm` (40, 0, -96) · `right_leg` (44, 0, 0) · `left_leg` (30, 0, 0) · `maw_right` (0, 0, -10) · `maw_left` (0, 0, 10) · `eye_bulb` (-70, 0, 20) · `eye_bulb` [0, 0, -2] · `front_right_leg_1` (-20.9, 6.9, 0) · `front_right_leg_2` (34.4, -178.1, 0) · `front_right_leg_3` (-41.9, -154.9, 0) · `front_left_leg_1` (-30.1, -8.2, 0) · `front_left_leg_2` (37.3, -178.4, 0) · `front_left_leg_3` (-39.6, 150.6, 0) · `hind_right_leg_1` (-24.9, -2.1, 0) · `hind_right_leg_2` (34.7, -165.9, 0) · `hind_right_leg_3` (-52.3, 156, 0) · `hind_left_leg_1` (-26.3, 4.6, 0) · `hind_left_leg_2` (54.1, 159.1, 0) · `hind_left_leg_3` (-50.1, -146.8, 0) · `tendril_right_1` [0, 1.2, 0] · `tendril_right_2` [0, 1.2, 0] · `tendril_right_3` [0, 1.2, 0] · `tendril_left_1` [0, 1.2, 0] · `tendril_left_2` [0, 1.2, 0] · `tendril_left_3` [0, 1.2, 0] |
| 60 | linear | `body` (4, 0, -4) · `body` [0, -8, 0] · `head` (-12, 0, 18) · `head` [0, 3, 0] · `right_arm` (30, 0, 88) · `left_arm` (40, 0, -96) · `right_leg` (44, 0, 0) · `left_leg` (30, 0, 0) · `maw_right` (0, 0, -10) · `maw_left` (0, 0, 10) · `eye_bulb` (-70, 0, 20) · `eye_bulb` [0, 0, -2] · `front_right_leg_1` (-20.9, 6.9, 0) · `front_right_leg_2` (34.4, -178.1, 0) · `front_right_leg_3` (-41.9, -154.9, 0) · `front_left_leg_1` (-30.1, -8.2, 0) · `front_left_leg_2` (37.3, -178.4, 0) · `front_left_leg_3` (-39.6, 150.6, 0) · `hind_right_leg_1` (-24.9, -2.1, 0) · `hind_right_leg_2` (34.7, -165.9, 0) · `hind_right_leg_3` (-52.3, 156, 0) · `hind_left_leg_1` (-26.3, 4.6, 0) · `hind_left_leg_2` (54.1, 159.1, 0) · `hind_left_leg_3` (-50.1, -146.8, 0) · `tendril_right_1` [0, 1.2, 0] · `tendril_right_2` [0, 1.2, 0] · `tendril_right_3` [0, 1.2, 0] · `tendril_left_1` [0, 1.2, 0] · `tendril_left_2` [0, 1.2, 0] · `tendril_left_3` [0, 1.2, 0] |

## 다리 IK 메모

다리 세 마디 값은 손으로 정한 숫자가 아니라 "무릎·발목·발끝을 어디에 둘지"를 정한 뒤 발끝이 정확히 그 점(디딤 중엔 땅 y=0)에 닿도록 풀어 낸 값이다. 숫자를 고치면 발이 땅을 뚫거나 뜰 수 있으니, 바꾸고 싶으면 원하는 동작을 말로 알려 주면 다시 풀어서 만든다.

## 검사 결과

- 모든 키프레임에서 몸 어느 부분도 땅 아래로 0.8px 넘게 들어가지 않음, 디딤 중 다리 끝 y = 0.
- 연타 간격: B 12틱, C 11틱 — 바닐라 피격 무적 시간(10틱)보다 길어 2타째가 무시되지 않음.
- `NachzehrerAnimations.java` + `NachzehrerModel.java` 컴파일 확인(1.21.1 API 형태의 스텁 클래스 기준).
