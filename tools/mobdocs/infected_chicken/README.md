# 코카트리스 (`infected_chicken`) — 모델 폴더 (최종본)

> **작업 AI에게: 이 폴더의 모델(`infected_chicken.bbmodel` / `InfectedChickenModel.java`)과 텍스처 · 애니메이션을 그대로 쓰고, 새로 모델링하지 말 것.**

## 변경 기록
- 외형을 초기 감염 닭(11월 22일, `참고_초기감염닭.png`)을 바탕으로 다시 만듦 — 꺾인 목에 매달린 머리 · 뼈 날개 · 쪼개진 부리 + 배 주머니 · 감염 알 · 꼬리 촉수 · 찢긴 볏 · 부리 안 이빨, 다리는 바닐라식 모양에 관절(발목 뒤로 꺾임). 버섯 뺌.
- 애니메이션 17개 · 검수(판정 지점 · 권장 거리) 추가.

## 들어 있는 것
| 파일 | 내용 |
|---|---|
| `infected_chicken.bbmodel` | 블록벤치 모델 (뼈 23 · 큐브 40) + 애니메이션 17 |
| `InfectedChickenModel.java` | NeoForge 1.21.1 `HierarchicalModel` — `Animated` 인터페이스 · `setupAnim`(애니메이션 · 한쪽 눈 노려보기 · 주머니 차오름 · 알 수) |
| `InfectedChickenAnimations.java` | 키프레임 애니메이션 17개 + 판정 틱 상수 (`client/animation`) |
| `textures/infected_chicken.png` · `_eyes.png` | 64×32 텍스처 · 발광(오른쪽 눈) |
| `코카트리스_infected_chicken_프롬프트.md` | 프롬프트 (외형 '변경' 줄 추가) |
| `코카트리스_애니메이션.md` · `anim/*.png` | 틱 표 · 동작 그림 |
| `코카트리스_검수.md` · `코카트리스_판정위치.png` | 검수 · 판정 지점 · 권장 거리 |
| `infected_chicken_model_views.png` · `코카트리스_초기닭vs모델.png` · `참고_초기감염닭.png` | 모델 렌더 · 비교 |
| `코카트리스_애니메이션_미리보기.mp4` | 애니메이션 미리보기 |
| `model_src/` | 모델 원본 (`cockatrice.py` — 잠식 tools 의 inflib 로 만듦, `inf_chicken.py` 초기 디자인) |
| `anim_src/` | 애니메이션 원본 (`anims.py` 고치고 `build.py`) |

## 넣는 방법
1. 두 Java 파일의 패키지와 `LAYER_LOCATION` modid 를 모드에 맞게 (`InfectedChickenAnimations` 는 `client/animation`).
2. 텍스처 2개를 `assets/<modid>/textures/entity/` 에.
3. `LAYER_LOCATION` 을 `createBodyLayer()` 로 등록, 렌더러에서 쓰고 `_eyes.png` 를 eyes 레이어로 (사망 15틱부터는 그리지 않음).
4. 히트박스 0.4 × 0.7. 사망 · 죽은 척은 렌더러의 바닐라 사망 회전을 끌 것.

## 뼈 구조
- 바닐라 닭처럼 부위가 루트에 따로 붙음: `body`(90° 눕힌 몸) · `neck` → `head` → `beak_upper` · `beak_low` · `wattle` · `wing_r_1` → `wing_r_2` · `wing_l` · `belly_sac` → `egg_1~3` · `tail_1` → `tail_2~4` · `leg_{r,l}_thigh` → `_shin` → `_foot`
- 프롬프트와 다른 점: `neck` 추가(꺾인 목), 발가락 `toe0~3` 은 `leg_*_foot` 하나로 합침.

## 애니메이션 → 엔티티 연결
| 애니메이션 | 길이 | 엔티티가 할 일 |
|---|---|---|
| `WALK` / `RUN` + `HEAD_LOCK` | 12 / 8 / 12틱 반복 | 걸음 기준 — `isRunning()` 만 |
| `IDLE` · `ROOST` · `DUST_BATH` | 반복 | 상태에 맞게 start / stop |
| `SCRATCH_PECK` | 32틱 | 평상시 먹이 찾기 |
| `PECK` | 10틱 | `PECK_HIT_TICK` 8 판정 |
| `POUNCE` | 16틱 | 8틱에 대상 쪽으로 띄움, `POUNCE_HIT_TICK` 14 판정 |
| `SPUR_KICK` | 14틱 | `KICK_HIT_TICK` 10 판정 (거리 0.8 권장) |
| `TAIL_WRAP` | 18틱 | `TAIL_HIT_TICK` 12 판정 (뒤 1.3 권장) |
| `ALARM` · `STARTLE` | 24 · 12틱 | |
| `LAY_EGG` · `BURY_EGG` | 40 · 30틱 | `EGG_SPAWN_TICK` 32 에 알 엔티티 · `eggsShown()` 하나 줄이고 `sacFill()` 0.6 부터 2분에 걸쳐 1.0 |
| `PLAY_DEAD` · `DEATH` | 반복 · 20틱 | 단독 재생 |
