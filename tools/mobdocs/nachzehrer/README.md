# 나흐체러 (`nachzehrer`) — 모델 전달 폴더 (시체를 뒤집어쓴 기생체 · 탐지기에 잡히지 않음)

**작업 AI에게**: 이 폴더의 모델을 그대로 쓴다. 새로 모델링하지 말고, 이 파일을 모드에 넣은 뒤 애니메이션·행동만 `nachzehrer_프롬프트.md` 대로 구현한다.
모양·크기·뼈 이름·회전 중심·텍스처는 이 폴더 파일이 기준이며, 프롬프트와 다르면 **이 폴더 파일이 우선**한다.
**핵심**: 감염체 탐지기의 모든 기능에서 빠질 것(프롬프트 ⑥). 투명하게 만들지 말 것 — 눈으로는 보인다.
이전에 받은 그렌델(`grendel`) 모델·프롬프트는 버리고 이것으로 교체한다.

## 만든 순서

프롬프트 → 콘셉트 3면도 → 스타일 점검(감염 인간 3면도는 겉모습 참고용 — 자세·비율·속도는 따라 하지 않음) → 콘셉트를 그대로 옮긴 모델 → 1차 비교 → 2차 세부 검수 → 전달

## 폴더 구성

| 파일 | 내용 |
|---|---|
| `nachzehrer.bbmodel` | Blockbench 프로젝트 (Modded Entity, Box UV, 텍스처 내장) |
| `NachzehrerModel.java` | NeoForge 1.21.1 `HierarchicalModel` 코드 (큐브 50개, 뼈 28개) |
| `textures/nachzehrer.png` | 텍스처 128×128 → `assets/<modid>/textures/entity/nachzehrer.png` |
| `nachzehrer_concept_3view.png` | 콘셉트 3면도 |
| `nachzehrer_스타일점검_감염인간비교.png` | 감염 인간(참고)과 같은 픽셀 크기 — 질감·채도만 비교 |
| `nachzehrer_model_3view.png` | 모델 파일을 그대로 렌더링한 3면도 |
| `nachzehrer_콘셉트vs모델_비교.png` | 콘셉트(위)와 모델(아래) |
| `nachzehrer_프롬프트.md` | **작업 AI에게 넘길 프롬프트** (⑧ 공격 명중 보강 포함) |
| `NachzehrerAnimations.java` | 애니메이션 9개 키프레임 (대기·걷기·시체 흉내·깨어남·공격 A/B/C·피격·사망) + 길이·타격 틱 상수 → `com.encroach.client.animation` |
| `nachzehrer_애니메이션.md` | 동작별 틱 표·보간·서버 판정/소리/입자 시점 |
| `anim/*.png` | 동작별 키프레임 그림(측면 · 앞 3/4) |

## 넣는 방법

1. `NachzehrerModel.java` 를 클라이언트 모델 패키지에 넣고 `package`·`LAYER_LOCATION` 의 modid(`encroach`)를 실제 값으로.
2. `EntityRenderersEvent.RegisterLayerDefinitions` 에서 `event.registerLayerDefinition(NachzehrerModel.LAYER_LOCATION, NachzehrerModel::createBodyLayer);`
3. 렌더러에서 `new NachzehrerModel<>(ctx.bakeLayer(NachzehrerModel.LAYER_LOCATION))`, 그림자 반지름 0.9. 사망 시 바닐라 옆으로 쓰러짐 회전 끔.
4. 발광 눈: 텍스처의 #FF2218 픽셀 1개만 남긴 PNG 를 `eyes` 레이어로. 시체 흉내 중에는 `maw_*` 가 닫히고 `eye_bulb` 를 몸 안으로 내려(y −4) 눈이 안 보이게.
5. `setupAnim` 은 이미 채워져 있다 — 엔티티가 `NachzehrerModel.Animated`(AnimationState 7개 + `isFeigning()`)를 구현하면 된다. 서버가 동작을 시작하는 틱에 엔티티 이벤트로 클라이언트 AnimationState 를 시작.
7. `nachzehrer.bbmodel` 을 Blockbench 로 열면 애니메이션 탭에서 9개 동작을 재생해 볼 수 있다(Java 파일과 같은 값).
6. 기생체 다리는 `*_leg_1 → _2 → _3` 부모-자식 사슬이라 첫 마디만 돌려도 아래 마디가 따라간다.

## 검수 결과

| 항목 | 결과 |
|---|---|
| 콘셉트 ↔ 모델 실루엣 겹침 | 정면 98.2% · 측면 99.2% · 후면 98.6%, 겹친 곳 색차 평균 4~5 (같은 그림) |
| 크기 (실측) | 높이 25px ≈ 1.55칸, 폭 35px ≈ 2.2칸, 길이 32px ≈ 2칸, 다리 끝 4개 모두 y=0 (IK 로 정확히 맞춤) |
| 감염 서명 4 | 튀어나온 고어 큐브(옆구리 살점·어깨·등·왼다리 단면) ✓ · 진홍 촉수 사슬 + 상아 고리(등 촉수 2, 다리 첫 마디) ✓ · 네모 이빨(등 아가리 양쪽) + 갈비뼈 ✓ · 발광 눈 1개(등의 눈 혹, 정면에서 보임) ✓ |
| 텍스처 | 평평한 면 + 윗줄/아랫줄 명암, 픽셀 노이즈 없음, 회색 빈 칸 0, 발광 픽셀 1개, 좌우 비대칭(왼다리 절단, 왼뒷다리 무릎 낮음, 팔 각도 다름) |
| Java | 모델 + 애니메이션 파일 스텁 MC 클래스로 컴파일 통과 |
| 애니메이션 | 모든 키프레임에서 땅 뚫림 없음, 디딤 중 다리 끝 y=0(IK), 연타 간격 B 12틱 · C 11틱(무적 시간 10틱보다 김) |
| .bbmodel | JSON 유효 |
| 프롬프트 뼈 목록 | 28개 모두 있음 |

## 판정 기준점 (몸 중심 기준, 칸 — 오른쪽 r · 위 u · 앞 f)

| 지점 | 언제 | r | u | f |
|---|---|---|---|---|
| 앞다리 두 끝 (A 판정) | A 12틱 | ±0.62 | 0.05 | 2.03 |
| 오른앞다리 끝 (B 1타) | B 7틱 | 0.58 | 0.75 | 2.18 |
| 왼앞다리 끝 (B 2타) | B 19틱 | −0.58 | 0.75 | 2.18 |
| 등 아가리 (C) | C 8·19틱 | 0 | 0.59 | 0.19 |
| 기생체 눈 (약점) | 서 있을 때 | 0 | 1.16 | 0.16 |
| 서 있을 때 다리 끝 | — | ±1.03 / ±0.97 | 0 | 0.91 / −0.91 |

## 뼈 표 (기본 자세)

| 뼈 이름 | 부모 | 회전 중심 (x, y, z) | 기본 회전 (x, y, z °) | 큐브 수 |
|---|---|---|---|---|
| `body` | (root) | 0, 12, 0 | 0, 0, 0 | 5 |
| `head` | body | 0, 13, -6 | -12, 0, 14 | 1 |
| `helmet` | head | 0, 13, -6 | 0, 0, 0 | 3 |
| `right_arm` | body | 6, 13, -4 | 14, 0, -6 | 1 |
| `left_arm` | body | -6, 13, -3 | 24, 0, 9 | 1 |
| `right_leg` | body | 2, 11.5, 6 | 52, 0, -4 | 1 |
| `left_leg` | body | -2, 11.5, 6 | 38, 0, 10 | 3 |
| `maw_right` | body | 1, 15, 0 | 0, 0, -38 | 8 |
| `maw_left` | body | -1, 15, 0 | 0, 0, 32 | 7 |
| `eye_bulb` | body | 0, 15, -1 | 0, 0, 0 | 2 |
| `front_right_leg_1` | body | 3, 15, -3 | -42, 126.9, 0 | 1 |
| `front_right_leg_2` | front_right_leg_1 | 3, 15, 10 | 66.6, 173.6, 0 | 1 |
| `front_right_leg_3` | front_right_leg_2 | 3, 15, 24 | 0, -0, 0 | 1 |
| `hind_right_leg_1` | body | 3, 15, 4 | -40.3, 58, 0 | 1 |
| `hind_right_leg_2` | hind_right_leg_1 | 3, 15, 16 | 70, -164.3, 0 | 1 |
| `hind_right_leg_3` | hind_right_leg_2 | 3, 15, 30 | -8.9, -2, 0 | 1 |
| `front_left_leg_1` | body | -3, 15, -3 | -42, -126.9, 0 | 1 |
| `front_left_leg_2` | front_left_leg_1 | -3, 15, 10 | 66.6, -173.6, 0 | 1 |
| `front_left_leg_3` | front_left_leg_2 | -3, 15, 24 | 0, 0, 0 | 1 |
| `hind_left_leg_1` | body | -3, 15, 4 | -32.5, -58, 0 | 1 |
| `hind_left_leg_2` | hind_left_leg_1 | -3, 15, 15 | 74.6, 157.2, 0 | 1 |
| `hind_left_leg_3` | hind_left_leg_2 | -3, 15, 27 | -0, -0, 0 | 1 |
| `tendril_right_1` | body | 1.5, 15.5, 5.5 | 13.1, 54.5, 0 | 1 |
| `tendril_right_2` | body | 5, 14.5, 8 | 54.5, 53.1, 0 | 1 |
| `tendril_right_3` | body | 7, 11, 9.5 | 78.6, 135, 0 | 1 |
| `tendril_left_1` | body | -1.5, 15.5, -5 | 6.7, -135, 0 | 1 |
| `tendril_left_2` | body | -4.5, 15, -8 | 50.2, -126.9, 0 | 1 |
| `tendril_left_3` | body | -6.5, 12, -9.5 | 78.6, -45, 0 | 1 |

## 애니메이션

`NachzehrerAnimations.java` 와 `nachzehrer_애니메이션.md`, `anim/*.png` 참고 (모두 같은 데이터).
