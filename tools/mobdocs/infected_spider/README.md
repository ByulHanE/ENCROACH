# 조로구모 (`infected_spider`) — 모델 폴더

> **작업 AI에게: 이 폴더의 모델(`infected_spider.bbmodel` / `InfectedSpiderModel.java`)과 텍스처를 그대로 쓰고, 새로 모델링하지 말 것.**

## 변경 기록
- 검수 반영: 앞다리 찍기 사거리 맞춤(발끝 2.12칸) · 반복 이음새 · 땅 파고듦 · 끌어올리기 다리 튐 고침, 등 속살 · 입 속 눈 맥동, 발광 텍스처 추가 — `조로구모_검수.md`
- 애니메이션 11개 추가: `InfectedSpiderAnimations.java`(키프레임) · `.bbmodel` 애니메이션 · `anim/*.png` 동작 그림 · `조로구모_애니메이션.md` 틱 표. 모델에 `Animated` 인터페이스와 `setupAnim` 재생 코드 추가.
- 등 촉수(`bt0~5`)를 굵은 2×2 마디 버전으로 교체(뼈 이름·부모·마디 수 그대로, 회전 중심·기본 회전만 바뀜). 텍스처 빈 자리에 촉수 텍스처 추가.

## 들어 있는 것 (최종본)
| 파일 | 내용 |
|---|---|
| `infected_spider.bbmodel` | 블록벤치 모델 (뼈 103개 · 큐브 269개) + 애니메이션 11개 |
| `InfectedSpiderModel.java` | NeoForge 1.21.1 `HierarchicalModel` — `Animated` 인터페이스 · `setupAnim`(애니메이션 재생 · 머리 · 입 속 눈 시선) |
| `InfectedSpiderAnimations.java` | 키프레임 애니메이션 11개 + 판정 틱 상수 (`client/animation`) |
| `textures/infected_spider.png` | 256×256 텍스처 |
| `textures/infected_spider_eyes.png` | 발광 레이어 (입 속 붉은 눈만) |
| `조로구모_infected_spider_프롬프트.md` | 외형 · 수치 · 관절 · 공격 · AI · 확산 · 설정 |
| `조로구모_애니메이션.md` · `anim/*.png` | 애니메이션 틱 표 · 동작 그림 |
| `조로구모_검수.md` · `조로구모_판정위치.png` | 검수 결과 · 공격 판정 지점(서버가 쓸 값) |
| `infected_spider_concept_3view.png` · `_34.png` | 콘셉트 3면도 · 3/4 |
| `infected_spider_model_3view.png` · `_34.png` · `조로구모_콘셉트vs모델_*.png` | 최종 모델 렌더 · 콘셉트 비교 |
| `조로구모_애니메이션_미리보기.mp4` | 애니메이션 11개 미리보기 영상 |
| `anim_src/` | 애니메이션 원본 (`anims.py` 고치고 `build.py` → Java · bbmodel · 표 · 그림 다시 생성) |

## 넣는 방법
0. `InfectedSpiderAnimations.java` 는 `client/animation` 패키지(모드의 다른 *Animations 와 같은 곳)에 넣고, 모델의 import 를 맞춘다.
1. `InfectedSpiderModel.java` 의 패키지와 `LAYER_LOCATION` 의 modid를 모드에 맞게 바꾼다.
2. `textures/infected_spider.png` 를 `assets/<modid>/textures/entity/infected_spider.png` 에 넣는다.
3. 클라이언트 이벤트에서 `LAYER_LOCATION` 을 `createBodyLayer()` 로 등록하고 렌더러에서 쓴다.
4. 히트박스 너비 1.4 · 높이 0.9 (바닐라 거미와 같음). 다리는 히트박스 밖으로 나가도 된다.
5. 발광은 `mouth_eye`(입 속 붉은 눈)만 — `textures/infected_spider_eyes.png` 를 이미시브(eyes) 레이어로 그릴 것.

## 뼈 구조 요약
- `body`(머리가슴, 루트) → `head`(→ `chLo/chLi/chRi/chRo` 4갈래 협각 · `mouth_eye` · `palp_l/r` 더듬이 촉수) · `abdomen`(→ `back_flesh` 등 속살 → `bt0~5` 등 촉수 · `sp0~3` 배 끝 촉수)
- 다리: `leg_{r,l}{1~4}_coxa → femur → patella → tibia → meta → tarsus` (1=앞, 4=뒤). `leg_r1 · leg_l2 · leg_r3 · leg_l4` 의 `femur` 아래에 `_vine_1~4` 촉수.
- 관절 틈 메움 큐브는 아래 마디 뼈에 붙어 있어 꺾여도 틈이 생기지 않는다.

## 뼈 표
| 뼈 이름 | 부모 | 회전 중심 (x, y, z) | 기본 회전 (x, y, z °) | 큐브 수 |
|---|---|---|---|---|
| `body` | (root) | 0, 9, 0 | 0, -0, 0 | 25 |
| `head` | body | 0, 8, -4 | 0, -0, 0 | 15 |
| `mouth_eye` | head | -0.5, 6, -13.5 | 0, -0, 0 | 2 |
| `chLo` | head | -3, 7, -11 | 38, -0, -14 | 6 |
| `chLi` | head | -1, 7, -11 | 38, -0, -4 | 6 |
| `chRi` | head | 1, 7, -11 | 38, -0, 4 | 6 |
| `chRo` | head | 3, 7, -11 | 38, -0, 14 | 6 |
| `palp_l_1` | head | -4.5, 8, -11 | -155.9, -26.6, 180 | 1 |
| `palp_l_2` | palp_l_1 | -4.5, 8, -8.55 | 24.1, -46.9, 28.6 | 1 |
| `palp_r_1` | head | 4.5, 8, -11 | -155.9, 26.6, 180 | 1 |
| `palp_r_2` | palp_r_1 | 4.5, 8, -8.55 | 24.1, 46.9, -28.6 | 1 |
| `abdomen` | body | 0, 9, 3 | 0, -0, 0 | 27 |
| `back_flesh` | abdomen | 0, 12, 10 | 0, -0, 0 | 2 |
| `bt0_1` | back_flesh | 2.1, 15, 7 | 14.43, 0, 149.03 | 1 |
| `bt0_2` | bt0_1 | 2.1, 13, 7 | -3.56, -3.91, -15.41 | 1 |
| `bt0_3` | bt0_2 | 2.1, 11, 7 | -4.03, -2.47, -13.67 | 1 |
| `bt1_1` | back_flesh | 0.7, 16, 9 | -16.39, 0, 168.68 | 1 |
| `bt1_2` | bt1_1 | 0.7, 14, 9 | -25.1, 2.32, -7.93 | 1 |
| `bt1_3` | bt1_2 | 0.7, 12, 9 | -17.84, 7.35, -8.44 | 1 |
| `bt2_1` | back_flesh | -1.05, 15.5, 7.5 | 10.52, 0, -158.19 | 1 |
| `bt2_2` | bt2_1 | -1.05, 13.5, 7.5 | -7.12, 2.46, 13.4 | 1 |
| `bt2_3` | bt2_2 | -1.05, 11.5, 7.5 | -8.1, 0.78, 14.51 | 1 |
| `bt3_1` | back_flesh | -2.1, 14.5, 11 | -22.28, 0, -145.02 | 1 |
| `bt3_2` | bt3_1 | -2.1, 12.5, 11 | -18.4, -6.08, 15.07 | 1 |
| `bt3_3` | bt3_2 | -2.1, 10.5, 11 | -9.43, -8.37, 10.15 | 1 |
| `bt4_1` | back_flesh | 1.75, 14.5, 13 | -35.59, 0, 153.44 | 1 |
| `bt4_2` | bt4_1 | 1.75, 12.5, 13 | -20.67, 8.7, -12.35 | 1 |
| `bt4_3` | bt4_2 | 1.75, 10.5, 13 | -9.57, 11.84, -8.34 | 1 |
| `bt5_1` | back_flesh | -0.35, 15.5, 12.5 | -21.7, 0, -174.29 | 1 |
| `bt5_2` | bt5_1 | -0.35, 13.5, 12.5 | -26.49, -1.61, 4.06 | 1 |
| `bt5_3` | bt5_2 | -0.35, 11.5, 12.5 | -17.29, -4.82, 4.34 | 1 |
| `sp0_1` | abdomen | -1.2, 9, 15 | 17.9, -14.9, 0 | 1 |
| `sp0_2` | sp0_1 | -1.2, 9, 18.26 | 26.6, 3.4, -1.1 | 1 |
| `sp1_1` | abdomen | 0, 7, 15 | 18.4, -0, 0 | 1 |
| `sp1_2` | sp1_1 | 0, 7, 18.16 | 26.6, -0, 0 | 1 |
| `sp2_1` | abdomen | 1.2, 8, 15 | 17.9, 14.9, 0 | 1 |
| `sp2_2` | sp2_1 | 1.2, 8, 18.26 | 26.6, -3.4, 1.1 | 1 |
| `sp3_1` | abdomen | -0.6, 10, 15 | 18.3, -7.6, 0 | 1 |
| `sp3_2` | sp3_1 | -0.6, 10, 18.19 | 26.6, 1.8, -0.6 | 1 |
| `leg_r4_coxa` | body | 4.5, 9, 1.8 | -20.6, 48, 0 | 1 |
| `leg_r4_femur` | leg_r4_coxa | 4.5, 9, 3.51 | -43.9, -0, -0 | 3 |
| `leg_r4_patella` | leg_r4_femur | 4.5, 9, 13.2 | 51.1, 0, 0 | 2 |
| `leg_r4_tibia` | leg_r4_patella | 4.5, 9, 14.93 | 66.5, -0, 0 | 3 |
| `leg_r4_meta` | leg_r4_tibia | 4.5, 9, 23.68 | 13.8, -0, -0 | 2 |
| `leg_r4_tarsus` | leg_r4_meta | 4.5, 9, 34.92 | -36.7, -0, 0 | 3 |
| `leg_l4_coxa` | body | -4.5, 9, 1.8 | -20.6, -48, 0 | 1 |
| `leg_l4_femur` | leg_l4_coxa | -4.5, 9, 3.51 | -44.5, 0, 0 | 3 |
| `leg_l4_patella` | leg_l4_femur | -4.5, 9, 13.42 | 51.7, -0, -0 | 2 |
| `leg_l4_tibia` | leg_l4_patella | -4.5, 9, 15.15 | 66.5, 0, -0 | 3 |
| `leg_l4_meta` | leg_l4_tibia | -4.5, 9, 23.9 | 14.3, 0, 0 | 2 |
| `leg_l4_tarsus` | leg_l4_meta | -4.5, 9, 35.38 | -37.2, 0, -0 | 3 |
| `leg_l4_vine_1` | leg_l4_femur | -4.5, 10.2, 3.51 | 38.5, 14.1, 32.8 | 2 |
| `leg_l4_vine_2` | leg_l4_vine_1 | -4.5, 10.2, 7.43 | 68, -58.3, -105.3 | 2 |
| `leg_l4_vine_3` | leg_l4_vine_2 | -4.5, 10.2, 12.53 | 86.6, 2.5, 178.2 | 2 |
| `leg_l4_vine_4` | leg_l4_vine_3 | -4.5, 10.2, 17.64 | 157.4, -28.7, -118 | 2 |
| `leg_r3_coxa` | body | 4.5, 9, 0.2 | -20.6, 76, 0 | 1 |
| `leg_r3_femur` | leg_r3_coxa | 4.5, 9, 1.91 | -50.5, -0, -0 | 3 |
| `leg_r3_patella` | leg_r3_femur | 4.5, 9, 11.9 | 55.2, 0, -0 | 2 |
| `leg_r3_tibia` | leg_r3_patella | 4.5, 9, 13.36 | 73.7, 0, 0 | 3 |
| `leg_r3_meta` | leg_r3_tibia | 4.5, 9, 21.63 | 13.7, -0, 0 | 2 |
| `leg_r3_tarsus` | leg_r3_meta | 4.5, 9, 33.29 | -36.7, 0, -0 | 3 |
| `leg_r3_vine_1` | leg_r3_femur | 4.5, 10.2, 1.91 | 44.1, 7.4, 22.2 | 2 |
| `leg_r3_vine_2` | leg_r3_vine_1 | 4.5, 10.2, 6.12 | 82.3, -51.7, -136.6 | 2 |
| `leg_r3_vine_3` | leg_r3_vine_2 | 4.5, 10.2, 11.24 | 86.2, -2.6, -177.2 | 2 |
| `leg_r3_vine_4` | leg_r3_vine_3 | 4.5, 10.2, 16.36 | 143.5, -43.7, -90.5 | 2 |
| `leg_l3_coxa` | body | -4.5, 9, 0.2 | -20.6, -76, 0 | 1 |
| `leg_l3_femur` | leg_l3_coxa | -4.5, 9, 1.91 | -48.6, 0, 0 | 3 |
| `leg_l3_patella` | leg_l3_femur | -4.5, 9, 11.02 | 53.3, 0, 0 | 2 |
| `leg_l3_tibia` | leg_l3_patella | -4.5, 9, 12.49 | 73.7, -0, -0 | 3 |
| `leg_l3_meta` | leg_l3_tibia | -4.5, 9, 20.75 | 12.1, 0, -0 | 2 |
| `leg_l3_tarsus` | leg_l3_meta | -4.5, 9, 31.53 | -35.2, -0, 0 | 3 |
| `leg_r2_coxa` | body | 4.5, 9, -1.4 | 159.4, 68, 180 | 1 |
| `leg_r2_femur` | leg_r2_coxa | 4.5, 9, 0.31 | -45.5, -0, -0 | 3 |
| `leg_r2_patella` | leg_r2_femur | 4.5, 9, 9.91 | 52, -0, 0 | 2 |
| `leg_r2_tibia` | leg_r2_patella | 4.5, 9, 11.56 | 68.5, -0, -0 | 3 |
| `leg_r2_meta` | leg_r2_tibia | 4.5, 9, 20.16 | 13.5, -0, 0 | 2 |
| `leg_r2_tarsus` | leg_r2_meta | 4.5, 9, 31.35 | -36.5, 0, -0 | 3 |
| `leg_l2_coxa` | body | -4.5, 9, -1.4 | 159.4, -68, 180 | 1 |
| `leg_l2_femur` | leg_l2_coxa | -4.5, 9, 0.31 | -46.4, 0, 0 | 3 |
| `leg_l2_patella` | leg_l2_femur | -4.5, 9, 10.27 | 52.9, 0, -0 | 2 |
| `leg_l2_tibia` | leg_l2_patella | -4.5, 9, 11.92 | 68.5, 0, 0 | 3 |
| `leg_l2_meta` | leg_l2_tibia | -4.5, 9, 20.52 | 14.2, 0, -0 | 2 |
| `leg_l2_tarsus` | leg_l2_meta | -4.5, 9, 32.08 | -37.3, -0, 0 | 3 |
| `leg_l2_vine_1` | leg_l2_femur | -4.5, 10.2, 0.31 | 21.4, 18.4, 51.7 | 2 |
| `leg_l2_vine_2` | leg_l2_vine_1 | -4.5, 10.2, 3.69 | 59.4, -34.7, -76.2 | 2 |
| `leg_l2_vine_3` | leg_l2_vine_2 | -4.5, 10.2, 8.81 | 85.4, -37.8, -161.1 | 2 |
| `leg_l2_vine_4` | leg_l2_vine_3 | -4.5, 10.2, 13.92 | 166.7, 6.9, 164.6 | 2 |
| `leg_r1_coxa` | body | 4.5, 9, -3 | 159.4, 38, 180 | 1 |
| `leg_r1_femur` | leg_r1_coxa | 4.5, 9, -1.29 | -40.9, -0, 0 | 3 |
| `leg_r1_patella` | leg_r1_femur | 4.5, 9, 8.27 | 48.9, 0, 0 | 2 |
| `leg_r1_tibia` | leg_r1_patella | 4.5, 9, 10.1 | 63.9, 0, 0 | 3 |
| `leg_r1_meta` | leg_r1_tibia | 4.5, 9, 19.07 | 13.5, -0, 0 | 2 |
| `leg_r1_tarsus` | leg_r1_meta | 4.5, 9, 30.12 | -36.2, 0, -0 | 3 |
| `leg_r1_vine_1` | leg_r1_femur | 4.5, 10.2, -1.29 | 46.9, 6.6, 12.3 | 2 |
| `leg_r1_vine_2` | leg_r1_vine_1 | 4.5, 10.2, 2.93 | 91.7, -61.7, -149.5 | 2 |
| `leg_r1_vine_3` | leg_r1_vine_2 | 4.5, 10.2, 7.95 | 88.4, 6.8, 170.3 | 2 |
| `leg_r1_vine_4` | leg_r1_vine_3 | 4.5, 10.2, 12.97 | 116.2, -48.2, -55.8 | 2 |
| `leg_l1_coxa` | body | -4.5, 9, -3 | 159.4, -38, 180 | 1 |
| `leg_l1_femur` | leg_l1_coxa | -4.5, 9, -1.29 | -43, 0, -0 | 3 |
| `leg_l1_patella` | leg_l1_femur | -4.5, 9, 8.95 | 51, -0, 0 | 2 |
| `leg_l1_tibia` | leg_l1_patella | -4.5, 9, 10.79 | 63.9, -0, -0 | 3 |
| `leg_l1_meta` | leg_l1_tibia | -4.5, 9, 19.75 | 15.1, 0, -0 | 2 |
| `leg_l1_tarsus` | leg_l1_meta | -4.5, 9, 31.5 | -37.8, 0, -0 | 3 |

## 애니메이션 → 엔티티 연결
| 애니메이션 | 길이 | 엔티티가 할 일 |
|---|---|---|
| `WALK` / `RUN` / `CLIMB` | 16 / 10 / 16틱 반복 | 걸음 기준(`animateWalk`) — 상태 불필요. `isRunning()` · `isClimbing()` 만 돌려줌 |
| `IDLE` | 40틱 반복 | 멈춰 있으면 `idleState.startIfStopped`, 움직이면 `stop` |
| `BITE` | 18틱 | `BITE_HIT_TICK`(12) 에 앞 1.3칸 · 높이 0.35 반경 0.8 판정 |
| `STAB` | 14틱 | `STAB_HIT_TICK`(10) 에 앞 2.12칸 · 좌우 ±0.48 두 곳 반경 0.6 판정 |
| `SHOOT_WEB` | 20틱 | `WEB_FIRE_TICK`(14) 에 뒤 0.8칸 · 높이 1.23 에서 거미줄 투사체 발사 |
| `HOIST` | 24틱 반복 | 천장에 붙은 상태에서만. `HOIST_GRAB_TICK`(12) 에 실 끝 판정. 렌더러가 몸을 뒤집음 |
| `COCOON` | 40틱 반복 | 시체를 감싸는 동안 |
| `HURT` | 8틱 | 피격마다 start |
| `DEATH` | 30틱 (마지막 자세 유지) | 렌더러 `getFlipDegrees` 0 (바닐라 옆으로 눕힘 끄기), 사망 시간 30틱 이상 |

- 발광 레이어(`mouth_eye`)는 사망 24~30틱에 배율 0 이 되어 꺼진다.
- 애니메이션을 고칠 때는 `anim_src/anims.py` 를 고치고 `build.py` 로 다시 만든다(Java · bbmodel · 표 · 그림이 함께 바뀜).
