# 반려견 (`companion_dog`) · 개 사료 · 반려 그릇 — 전달 폴더

**작업 AI에게**: 이 폴더의 모델·애니메이션·아이템 파일을 그대로 쓴다. 바닐라 늑대 모델·텍스처·AI·소리는 쓰지 않는다. 행동은 `companion_dog_프롬프트.md` 대로.

| 파일 | 내용 |
|---|---|
| `companion_dog.bbmodel` / `CompanionDogModel.java` / `CompanionDogAnimations.java` | 모델(큐브 28, 뼈 25 — 선 귀·늘어진 귀 두 벌 포함) · 애니메이션 13개 |
| `textures/companion_dog_{jindo_white, jindo_yellow, husky, retriever, beagle}.png` | 견종 5종 텍스처(같은 UV) |
| `companion_dog_견종5종_3면도.png` | 5견종 정면·측면·후면 (실제 모델 + 견종 텍스처·귀·꼬리·크기 적용) |
| `items/item/` → `textures/item/` | `dog_food.png` · `kibble_bag.png` · `pet_bowl.png` |
| `items/mob_effect/` → `textures/mob_effect/` | `kibble_gut.png` (개밥 체기) |
| `items/block/` → `textures/block/` · `items/assets/` | 반려 그릇 블록 텍스처 4장 · blockstate(`food`·`water` 0~4) · 모델 25개 |
| `items/data/recipe/` → `data/encroach/recipe/` | `stove/dog_food.json`(캠핑 버너 냄비) · `pet_bowl.json` |
| `anim/*.png` · `companion_dog_애니메이션.md` · `companion_dog_프롬프트.md` | |

**견종 처리(모델 코드에 들어 있음)**: `Animated.breed()` 로 귀(선 귀: 진돗개 2종·허스키 / 늘어진 귀: 리트리버·비글)·꼬리 기본 각도 결정, `isTame()` 이면 목줄 표시. 렌더러가 견종별 텍스처와 크기(×1.0 · ×1.0 · ×1.05 · ×1.1 · ×0.85)를 적용.
검수: 5견종 3면도 확인, 13개 동작 땅 뚫림·뜸 0, Java 컴파일 ✓, bbmodel JSON ✓.
