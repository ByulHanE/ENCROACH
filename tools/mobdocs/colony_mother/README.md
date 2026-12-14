# 군체의 어머니 (`colony_mother`) — 모델 전달 폴더 (v4 네 발 짐승 · 모성 본능 · **외형 v5 기괴함 강화**)

**외형 v5(2026-11-28)**: 뼈대는 v4 그대로, 생김새만 더 기괴하게(제작프롬프트 1-1). 이전 v4 모델 파일은 버리고 이것으로 교체.
**작업 AI에게**: 이 폴더의 모델을 그대로 쓴다. 새로 모델링하지 말고, 이 파일을 모드에 넣은 뒤 애니메이션·행동만 프롬프트대로 구현한다.
모양·크기·뼈 이름·회전 중심·텍스처는 이 폴더 파일이 기준이며, 프롬프트와 다르면 **이 폴더 파일이 우선**한다. 이전에 받은 군체의 어머니 모델(고정형·두 발 v1~v3)은 모두 버리고 이것으로 교체한다.
**작업 AI에게 넘길 프롬프트는 `colony_mother_제작프롬프트.md` 하나다** (실제 뼈 이름·실측 위치 포함). `colony_mother_프롬프트.md` 는 통합 문서의 설계 원문(참고용).
**이동은 제작프롬프트 2장 네 발 걸음을 반드시 따른다** — 스텝 높이 1.5, 점프 호출 없음, 걷기는 왼뒤→왼앞→오른뒤→오른앞 순서로 항상 세 발 이상 땅에.
**애니메이션은 이미 만들어 둠**: `ColonyMotherAnimations.java` + `ColonyMotherModel.java` 의 `setupAnim`(제작프롬프트 2-1). 엔티티가 `ColonyMotherModel.Animated` 를 구현하면 된다. Blockbench 로 `.bbmodel` 을 열면 애니메이션 탭에서 19개 동작을 재생해 볼 수 있다.
**공격 명중**: 제작프롬프트 3-1 의 타격 틱·판정 상자(애니메이션에서 실측)를 그대로 쓴다.
**모성 본능(⑦-1)** 이 이 보스의 핵심 행동이다 — 새끼를 공격한 대상 우선 추적, 모성 분노 스택, 감싸기, 원한 표식.

## 만든 순서

프롬프트 v4(`colony_mother_프롬프트.md`) → 콘셉트 3면도 → 스타일 점검(감염 인간과 같은 픽셀 크기 비교) → 콘셉트를 그대로 옮긴 모델 → 1차 비교 → 2차 세부 검수 → 전달

## 폴더 구성

| 파일 | 내용 |
|---|---|
| `colony_mother.bbmodel` | Blockbench 프로젝트 (Modded Entity, Box UV, 텍스처 내장) |
| `ColonyMotherModel.java` | NeoForge 1.21.1 `HierarchicalModel` 코드 (큐브 220개, 뼈 146개) |
| `textures/colony_mother.png` | 텍스처 256×256 → `assets/<modid>/textures/entity/colony_mother.png` |
| `colony_mother_concept_3view.png` | 콘셉트 3면도 |
| `colony_mother_스타일점검_감염인간비교.png` | 감염 인간(기준)과 같은 픽셀 크기 비교 |
| `colony_mother_model_3view.png` | 모델 파일을 그대로 렌더링한 3면도 |
| `colony_mother_콘셉트vs모델_비교.png` | 콘셉트(위)와 모델(아래) |
| `ColonyMotherAnimations.java` | 애니메이션 19개 키프레임 + 길이·타격 틱 상수 → `com.encroach.client.animation` |
| `colony_mother_애니메이션.md` | 동작별 틱 표·보간·서버 판정/소리/입자 시점 |
| `anim/*.png` | 동작별 키프레임 그림(측면 · 앞 3/4) |
| `colony_mother_제작프롬프트.md` | **작업 AI에게 넘길 프롬프트** — 뼈 이름·실측 판정 위치·점프 방지 표·모성 본능·페이즈·작업 순서 |
| `colony_mother_프롬프트.md` | 설계 원문(통합 문서 발췌): v4 프롬프트(네 발 짐승·모성 본능) + 2-1 비주얼 · 2-2 움직임 규칙 + 잠식 종양 |

## 검수 결과

| 항목 | 결과 |
|---|---|
| 콘셉트 ↔ 모델 실루엣 겹침 | 정면 94.4% · 측면 93.8% · 후면 96.6% (v5) |
| 크기 (실측) | 어깨 48px ≈ 3칸, 머리 끝 39px ≈ 2.5칸(머리를 낮게 내밂), 왕좌 혈관 끝 62px ≈ 3.9칸, 코끝 → 꼬리 끝 92px ≈ 5.7칸, 폭 29px. 프롬프트도 이 값으로 고쳐 둠 |
| 땅 | 네 발이 y≈0(최저 −0.24px), 알주머니 바닥 5.4px(약 0.34칸 떠 있음) |
| 모드 스타일 | 굵은 블록 비율, 넓은 단색 면 + 윗줄 밝게·아랫줄 어둡게, 고어는 갈비뼈 우리·다리 상처·망토 안쪽·촉수·새끼 머리에만 |
| 감염 서명 4가지 | 튀어나온 갈비뼈 막대 8·심장 2·상처 큐브 ✓ · 진홍 사슬+상아 고리(탯줄 관·왕좌 혈관) ✓ · 세 갈래 턱 안쪽 2px 네모 이빨 + 목구멍 이빨 고리 ✓ · 오른쪽 맨 앞 눈구멍 하나만 #FF2218 ✓ |
| 외형 v5 (기괴함) | 사람 손 앞발(손가락 4 × 마디 2) ✓, 가슴 세로 아가리 이빨 12 ✓, 퇴화한 사람 팔 2 ✓, 뿌연 눈 7(발광 없음) ✓, 알주머니 눌린 얼굴 3 ✓, 망토 판마다 눌린 얼굴 ✓, 드러난 척추뼈 4 ✓, 왼앞다리 종양 ✓, 등의 융합 상반신(하늘로 뻗은 두 팔) ✓, 새끼 머리 이빨 ✓ |
| 애니메이션 재검사 | 19개 전부 v5 모양으로 다시 검사 — 땅 뚫림 없음(둥지 탯줄 관 제외), 공격 A 타격점 가운뎃손가락 끝으로 재측정 |
| 모성 외형 | 알주머니(배아 그림자·핏줄) ✓, 작은 팔 2개가 알주머니 앞을 감싸 안음(손가락 3×3) ✓, 등에 업힌 새끼 4마리 ✓ |
| 프롬프트 ③ 관절 | 앞몸·뒷몸·갈비뼈 우리 2·심장 2 / 목 2·머리·턱 3·주입 침 4 / 앞다리(위팔·아래팔·발 + 갈퀴 3)×2 / 뒷다리(허벅지·정강이·발목·발 + 발가락 3)×2 / 감싸는 팔(팔·손 + 손가락 3×3)×2 / 알주머니·알 꼬리 6·산란관·덮개 3 / 망토 3×2 ×2 / 새끼 4 / 뼈 바늘 2 / 왕좌 혈관 3×3 / 탯줄 관 4×3 — 모두 있음 |
| 프롬프트와 다른 점 | ① 손가락·갈퀴·발가락·탯줄 관·왕좌 혈관의 마디 뼈는 부모(손/발/알주머니/앞몸)의 직속 자식 ② 갑각 판은 `chest`·`hind_body`·`neck_1` 의 상자 ③ 붙잡기 소켓 = `right_cradle_hand`·`left_cradle_hand` |
| 텍스처 | 31색, 회색 대체색 없음, UV 겹침 0 |
| 코드·파일 | 모델·애니메이션 Java 컴파일 통과(1.21.1 형태의 스텁 클래스로 확인), .bbmodel JSON 정상(애니메이션 19개 포함) |

## 넣는 방법

1. `ColonyMotherModel.java` 를 클라이언트 모델 패키지에 넣고 `package` 와 modid(`encroach`)를 실제 값으로 바꾼다.
2. `event.registerLayerDefinition(ColonyMotherModel.LAYER_LOCATION, ColonyMotherModel::createBodyLayer);`
3. 렌더러: `new ColonyMotherModel<>(context.bakeLayer(ColonyMotherModel.LAYER_LOCATION))`, 텍스처 `textures/entity/colony_mother.png`, 그림자 반지름 약 1.8.
4. 히트박스 3.0 × 3.2. 알주머니 타격 부위(피해 120%, 맞을 때마다 모성 분노 1스택)는 멀티파트로.
5. 빛나는 눈은 발광 레이어로 따로. 페이즈 4 붉은 발광은 별도 텍스처.

## 좌표 규칙

Blockbench 기준: 위 +y, 발 y=0, 1칸 = 16픽셀, **앞(머리) = 북쪽(−z)**, 몹 오른쪽 = 동쪽(+x). 뼈 회전값은 기본 자세이며 애니메이션은 여기에 더한다(`setupAnim` 맨 앞 `resetPose()`).

## 뼈 목록

| 뼈 이름 | 부모 | 회전 중심 (x, y, z) | 기본 회전 (x, y, z °) | 큐브 수 |
|---|---|---|---|---|
| `right_front_upper` | (root) | 9, 38, -12 | 6, 0, 0 | 2 |
| `right_front_fore` | right_front_upper | 9, 24, -12 | -8, 0, 0 | 1 |
| `right_front_paw` | right_front_fore | 9, 4, -12 | 2, 0, 0 | 1 |
| `right_claw_1` | right_front_paw | 6.4, 1.8, -14.6 | -9.2, -173.9, 0 | 1 |
| `right_claw_1_tip` | right_front_paw | 5.88, 2.6, -19.5 | 14, -174.4, 0 | 1 |
| `right_claw_2` | right_front_paw | 9, 1.8, -14.6 | -9.3, 180, 0 | 1 |
| `right_claw_2_tip` | right_front_paw | 9, 2.6, -19.5 | 14, 180, 0 | 1 |
| `right_claw_3` | right_front_paw | 11.6, 1.8, -14.6 | -9.2, 173.9, 0 | 1 |
| `right_claw_3_tip` | right_front_paw | 12.12, 2.6, -19.5 | 14, 174.4, 0 | 1 |
| `right_claw_4` | right_front_paw | 5.4, 1.4, -12.5 | -3.2, -146.3, 0 | 1 |
| `right_claw_4_tip` | right_front_paw | 3.4, 1.6, -15.5 | 1.8, -165.5, 0 | 1 |
| `left_front_upper` | (root) | -9, 38, -12 | 10, 0, 0 | 3 |
| `left_front_fore` | left_front_upper | -9, 24, -12 | -12, 0, 0 | 2 |
| `left_front_paw` | left_front_fore | -9, 4, -12 | 2, 0, 0 | 1 |
| `left_claw_1` | left_front_paw | -11.6, 1.8, -14.6 | -9.2, -173.9, 0 | 1 |
| `left_claw_1_tip` | left_front_paw | -12.12, 2.6, -19.5 | 14, -174.4, 0 | 1 |
| `left_claw_2` | left_front_paw | -9, 1.8, -14.6 | -9.3, 180, 0 | 1 |
| `left_claw_2_tip` | left_front_paw | -9, 2.6, -19.5 | 14, 180, 0 | 1 |
| `left_claw_3` | left_front_paw | -6.4, 1.8, -14.6 | -9.2, 173.9, 0 | 1 |
| `left_claw_3_tip` | left_front_paw | -5.88, 2.6, -19.5 | 14, 174.4, 0 | 1 |
| `left_claw_4` | left_front_paw | -5.4, 1.4, -12.5 | -3.2, 146.3, 0 | 1 |
| `left_claw_4_tip` | left_front_paw | -3.4, 1.6, -15.5 | 1.8, 165.5, 0 | 1 |
| `right_hind_thigh` | (root) | 8, 34, 15 | 30, 0, 0 | 1 |
| `right_hind_shin` | right_hind_thigh | 8, 20, 15 | -64, 0, 0 | 1 |
| `right_hind_ankle` | right_hind_shin | 8, 6, 15 | 40, 0, 0 | 1 |
| `right_hind_foot` | right_hind_ankle | 8, -3, 15 | -6, 0, 0 | 0 |
| `right_hind_toe_1` | right_hind_foot | 8, -2.6, 15 | -0, 150, 0 | 1 |
| `right_hind_toe_2` | right_hind_foot | 8, -2.6, 15 | -0, 180, 0 | 1 |
| `right_hind_toe_3` | right_hind_foot | 8, -2.6, 15 | -0, -150, 0 | 1 |
| `left_hind_thigh` | (root) | -8, 34, 15 | 26, 0, 0 | 2 |
| `left_hind_shin` | left_hind_thigh | -8, 20, 15 | -60, 0, 0 | 1 |
| `left_hind_ankle` | left_hind_shin | -8, 6, 15 | 40, 0, 0 | 1 |
| `left_hind_foot` | left_hind_ankle | -8, -3, 15 | -6, 0, 0 | 0 |
| `left_hind_toe_1` | left_hind_foot | -8, -2.6, 15 | -0, 150, 0 | 1 |
| `left_hind_toe_2` | left_hind_foot | -8, -2.6, 15 | -0, 180, 0 | 1 |
| `left_hind_toe_3` | left_hind_foot | -8, -2.6, 15 | -0, -150, 0 | 1 |
| `chest` | (root) | 0, 34, -6 | 0, 0, 0 | 15 |
| `hind_body` | chest | 0, 32, 2 | 3, 0, 0 | 8 |
| `womb` | hind_body | 0, 24, 9 | 0, 0, 0 | 5 |
| `umbilical_1_1` | womb | -4, 7.2, 3 | 68.9, -135, 0 | 1 |
| `umbilical_1_2` | womb | -4.6, 5, 2.4 | 21, 16.7, 0 | 1 |
| `umbilical_1_3` | womb | -4, 4.2, 4.4 | -29.2, 26.6, 0 | 1 |
| `umbilical_2_1` | womb | 4, 7.2, 3 | 68.9, 135, 0 | 1 |
| `umbilical_2_2` | womb | 4.6, 5, 2.4 | 21, -16.7, 0 | 1 |
| `umbilical_2_3` | womb | 4, 4.2, 4.4 | -29.2, -26.6, 0 | 1 |
| `umbilical_3_1` | womb | -4, 7.2, 13 | 68.9, -135, 0 | 1 |
| `umbilical_3_2` | womb | -4.6, 5, 12.4 | 21, 16.7, 0 | 1 |
| `umbilical_3_3` | womb | -4, 4.2, 14.4 | -29.2, 26.6, 0 | 1 |
| `umbilical_4_1` | womb | 4, 7.2, 13 | 68.9, 135, 0 | 1 |
| `umbilical_4_2` | womb | 4.6, 5, 12.4 | 21, -16.7, 0 | 1 |
| `umbilical_4_3` | womb | 4, 4.2, 14.4 | -29.2, -26.6, 0 | 1 |
| `tail_1` | hind_body | 0, 30, 20 | 34, 0, 0 | 5 |
| `tail_2` | tail_1 | 0, 29.5, 26 | 10, 0, 0 | 5 |
| `tail_3` | tail_2 | 0, 29, 32 | 8, 0, 0 | 5 |
| `tail_4` | tail_3 | 0, 28.5, 37 | 6, 0, 0 | 5 |
| `tail_5` | tail_4 | 0, 28, 42 | 4, 0, 0 | 5 |
| `tail_6` | tail_5 | 0, 27.5, 46 | 2, 0, 0 | 5 |
| `ovipositor` | tail_6 | 0, 27, 50 | 0, 0, 0 | 0 |
| `ovipositor_petal_1` | ovipositor | 0, 28.1, 50 | 0, 0, 0 | 1 |
| `ovipositor_petal_2` | ovipositor | -1.1, 26.3, 50 | 0, 0, 0 | 1 |
| `ovipositor_petal_3` | ovipositor | 1.1, 26.3, 50 | 0, 0, 0 | 1 |
| `fused_torso` | hind_body | 0, 40, 17 | 24, 0, 6 | 1 |
| `fused_head` | fused_torso | 0, 48, 17 | 28, 0, -16 | 1 |
| `fused_arm_right_1` | fused_torso | 3, 47, 17 | -62.2, 71.6, 0 | 1 |
| `fused_arm_right_2` | fused_torso | 6, 53, 18 | -75.2, 161.6, 0 | 1 |
| `fused_hand_right_1` | fused_torso | 6.5, 59, 16.5 | -67.4, 90, 0 | 1 |
| `fused_hand_right_2` | fused_torso | 6.5, 59, 16.5 | -76, 180, 0 | 1 |
| `fused_hand_right_3` | fused_torso | 6.5, 59, 16.5 | -67.4, -90, 0 | 1 |
| `fused_arm_left_1` | fused_torso | -3, 47, 17 | -54.9, -71.6, 0 | 1 |
| `fused_arm_left_2` | fused_torso | -6, 51.5, 18 | -70.5, -135, 0 | 1 |
| `fused_hand_left_1` | fused_torso | -7.5, 57.5, 16.5 | -67.4, -90, 0 | 1 |
| `fused_hand_left_2` | fused_torso | -7.5, 57.5, 16.5 | -76, 180, 0 | 1 |
| `fused_hand_left_3` | fused_torso | -7.5, 57.5, 16.5 | -67.4, 90, 0 | 1 |
| `brood_3` | hind_body | -3, 39, 8 | 0, -15, 0 | 2 |
| `brood_4` | hind_body | 4, 39, 13 | 0, 35, 0 | 2 |
| `ribcage_right` | chest | 3, 31, -20 | 0, -10, 0 | 4 |
| `ribcage_left` | chest | -3, 31, -20 | 0, 10, 0 | 4 |
| `heart_right` | chest | 1.5, 31, -20 | 0, 0, 0 | 1 |
| `heart_left` | chest | -1.5, 28, -20 | 0, 0, 0 | 1 |
| `neck_1` | chest | 0, 40, -20 | -10, 0, 0 | 2 |
| `neck_2` | neck_1 | 0, 38, -26 | -6, 0, 0 | 1 |
| `head` | neck_2 | 0, 37, -32 | 0, 0, 0 | 9 |
| `jaw_upper` | head | 0, 41, -46 | 12, 0, 0 | 1 |
| `jaw_left` | head | -5, 35, -46 | 0, 14, 0 | 1 |
| `jaw_right` | head | 5, 35, -46 | 0, -14, 0 | 1 |
| `injector_1` | head | 0, 35.5, -47 | 14, 180, 0 | 1 |
| `injector_2` | head | 0, 35, -49 | -25.9, 166, 0 | 1 |
| `injector_3` | head | 0.4, 35.8, -50.6 | -62.2, -161.6, 0 | 1 |
| `injector_4` | head | 0.2, 37, -51.2 | -16.6, -26.6, 0 | 1 |
| `right_cradle_arm` | chest | 5, 25, -8 | -48, 0, 6 | 1 |
| `right_cradle_hand` | right_cradle_arm | 5, 17, -8 | -34, 0, 0 | 1 |
| `right_finger_1_1` | right_cradle_hand | 4.1, 14.2, -8 | 57.1, -15.1, 0 | 1 |
| `right_finger_1_2` | right_cradle_hand | 3.83, 12.6, -7 | 40.6, 0, 0 | 1 |
| `right_finger_1_3` | right_cradle_hand | 3.83, 11.4, -5.6 | 13.8, 9.6, 0 | 1 |
| `right_finger_2_1` | right_cradle_hand | 5, 14.2, -8 | 58, 0, 0 | 1 |
| `right_finger_2_2` | right_cradle_hand | 5, 12.6, -7 | 40.6, 0, 0 | 1 |
| `right_finger_2_3` | right_cradle_hand | 5, 11.4, -5.6 | 14, 0, 0 | 1 |
| `right_finger_3_1` | right_cradle_hand | 5.9, 14.2, -8 | 57.1, 15.1, 0 | 1 |
| `right_finger_3_2` | right_cradle_hand | 6.17, 12.6, -7 | 40.6, 0, 0 | 1 |
| `right_finger_3_3` | right_cradle_hand | 6.17, 11.4, -5.6 | 13.8, -9.6, 0 | 1 |
| `left_cradle_arm` | chest | -5, 25, -8 | -48, 0, -6 | 1 |
| `left_cradle_hand` | left_cradle_arm | -5, 17, -8 | -34, 0, 0 | 1 |
| `left_finger_1_1` | left_cradle_hand | -5.9, 14.2, -8 | 57.1, -15.1, 0 | 1 |
| `left_finger_1_2` | left_cradle_hand | -6.17, 12.6, -7 | 40.6, 0, 0 | 1 |
| `left_finger_1_3` | left_cradle_hand | -6.17, 11.4, -5.6 | 13.8, 9.6, 0 | 1 |
| `left_finger_2_1` | left_cradle_hand | -5, 14.2, -8 | 58, 0, 0 | 1 |
| `left_finger_2_2` | left_cradle_hand | -5, 12.6, -7 | 40.6, 0, 0 | 1 |
| `left_finger_2_3` | left_cradle_hand | -5, 11.4, -5.6 | 14, 0, 0 | 1 |
| `left_finger_3_1` | left_cradle_hand | -4.1, 14.2, -8 | 57.1, 15.1, 0 | 1 |
| `left_finger_3_2` | left_cradle_hand | -3.83, 12.6, -7 | 40.6, 0, 0 | 1 |
| `left_finger_3_3` | left_cradle_hand | -3.83, 11.4, -5.6 | 13.8, -9.6, 0 | 1 |
| `mantle_right_1` | chest | 11, 44, -16 | 0, 0, -10 | 1 |
| `mantle_right_1_lower` | mantle_right_1 | 11, 34, -16 | 0, 0, -4 | 1 |
| `mantle_right_2` | chest | 11, 44, -9 | 0, 0, -10 | 1 |
| `mantle_right_2_lower` | mantle_right_2 | 11, 34, -9 | 0, 0, -4 | 1 |
| `mantle_right_3` | chest | 11, 44, -2 | 0, 0, -10 | 1 |
| `mantle_right_3_lower` | mantle_right_3 | 11, 34, -2 | 0, 0, -4 | 1 |
| `mantle_left_1` | chest | -11, 44, -16 | 0, 0, 10 | 1 |
| `mantle_left_1_lower` | mantle_left_1 | -11, 34, -16 | 0, 0, 4 | 1 |
| `mantle_left_2` | chest | -11, 44, -9 | 0, 0, 10 | 1 |
| `mantle_left_2_lower` | mantle_left_2 | -11, 34, -9 | 0, 0, 4 | 1 |
| `mantle_left_3` | chest | -11, 44, -2 | 0, 0, 10 | 1 |
| `mantle_left_3_lower` | mantle_left_3 | -11, 34, -2 | 0, 0, 4 | 1 |
| `spines_right` | chest | 6, 47, -14 | -48, 0, -14 | 3 |
| `spines_left` | chest | -6, 47, -14 | -44, 0, 14 | 3 |
| `brood_1` | chest | -4, 44, -4 | 0, 20, 0 | 2 |
| `brood_2` | chest | 4, 44, -10 | 0, -30, 0 | 2 |
| `vestigial_arm_right_1` | chest | 10.5, 31, -19 | 49, 163.3, 0 | 1 |
| `vestigial_arm_right_2` | chest | 12, 25, -24 | 62.2, -161.6, 0 | 1 |
| `vestigial_hand_right_1` | chest | 11, 19, -27 | 57.4, 147.3, 0 | 1 |
| `vestigial_hand_right_2` | chest | 11, 19, -27 | 65.2, 180, 0 | 1 |
| `vestigial_hand_right_3` | chest | 11, 19, -27 | 57.4, -147.3, 0 | 1 |
| `vestigial_arm_left_1` | chest | -10.5, 31, -19 | 43.8, -163.3, 0 | 1 |
| `vestigial_arm_left_2` | chest | -12, 26, -24 | 54.3, 166.6, 0 | 1 |
| `vestigial_hand_left_1` | chest | -11, 20, -28.2 | 57.4, -147.3, 0 | 1 |
| `vestigial_hand_left_2` | chest | -11, 20, -28.2 | 65.2, 180, 0 | 1 |
| `vestigial_hand_left_3` | chest | -11, 20, -28.2 | 57.4, 147.3, 0 | 1 |
| `throne_vessel_1_1` | chest | -4, 45, -3 | -51.2, -34, 0 | 1 |
| `throne_vessel_1_2` | chest | -6.7, 51, 1 | -39.8, -53.5, 0 | 1 |
| `throne_vessel_1_3` | chest | -10.75, 55.2, 4 | -21.4, -29.4, 0 | 1 |
| `throne_vessel_2_1` | chest | 0, 45, -3 | -63.4, 0, 0 | 1 |
| `throne_vessel_2_2` | chest | 0, 53, 1 | -61.8, 0, 0 | 1 |
| `throne_vessel_2_3` | chest | 0, 58.6, 4 | -31, 0, 0 | 1 |
| `throne_vessel_3_1` | chest | 4, 45, -3 | -51.2, 34, 0 | 1 |
| `throne_vessel_3_2` | chest | 6.7, 51, 1 | -39.8, 53.5, 0 | 1 |
| `throne_vessel_3_3` | chest | 10.75, 55.2, 4 | -21.4, 29.4, 0 | 1 |

## 애니메이션 → 뼈 대응

| 프롬프트 동작 | 움직일 뼈 |
|---|---|
| 걷기 (⑤-1, 32틱, 왼뒤→왼앞→오른뒤→오른앞) | `left_hind_*`·`left_front_*`·`right_hind_*`·`right_front_*` 25%씩 늦게, 디딤 70% / 옮기기 30%, `chest`·`hind_body` 좌우 ±3°·앞발 디딤 때 1px 내려앉음, `neck_1`·`neck_2` 로 머리 고정, `womb` 4~6틱 늦게 출렁 + `*_cradle_*` 받쳐 줌, `tail_*` 2틱씩 늦게, `mantle_*` 3~4틱 늦게, `brood_*` 따로 들썩 |
| 속보(페이즈 3, 20틱) | 대각선 짝(왼앞+오른뒤 / 오른앞+왼뒤) 함께, 네 발 동시에 뜨지 않음 |
| 대기 | `*_cradle_*` 알주머니 쓰다듬기, `womb` 맥동, `brood_*` 꿈틀, `head` 좌우 냄새 맡기 |
| A 앞발 갈퀴 내려찍기 | `right_front_*` 또는 `left_front_*` 들어 올림 → 내려찍기, `*_claw_*` 펼침, 예비 때 `mantle_*` 펼침 |
| B 몸통 휩쓸기 | 루트 yaw 큰 회전 + `tail_*` 감았다 풂 |
| C 뼈 바늘 | `spines_right`/`spines_left` 곤두섬, `throne_vessel_*` 부채꼴로 벌어짐 |
| D 주입 침 | `neck_*` 움츠렸다 뻗음, `jaw_*` 벌림, `injector_1~4` 뻗음(크기) |
| 치유·산란 주입 | `injector_*` / `hind_body` 낮춤 + `ovipositor`·`ovipositor_petal_*` 열림 |
| 감싸기(⑦-1) | `chest`·`hind_body` 낮추고 다리를 벌려 새끼 위를 덮음, `*_cradle_*` 앞으로 |
| 모성 분노 5스택 포효 | `head` 들고 `jaw_*` 최대, `throne_vessel_*` 곤두섬 |
| 페이즈 2 | `brood_*` 숨김(새끼가 내려감) |
| 페이즈 3 | `mantle_*_lower` 숨김, `ribcage_*` 벌어짐, `heart_*` 맥동 빨라짐 |
| 페이즈 4 | `womb` 을 땅으로 내림, 다리 벌려 덮음, `umbilical_*` 펴서 땅에 꽂기 |
| 사망 | 앞다리 꺾임 → `*_cradle_*` 로 `womb` 끌어안고 웅크림 → `womb` 터짐 → `head` 를 알주머니 쪽으로 |
