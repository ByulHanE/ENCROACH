# 알프 (`alp_mite`) — 숨어 있다가 몸에 올라타는 진드기 · 모델 전달 폴더

**작업 AI에게**: 이 폴더의 모델·애니메이션을 그대로 쓴다. 새로 모델링하지 말고, 행동은 `alp_mite_프롬프트.md` 대로 구현한다.

| 파일 | 내용 |
|---|---|
| `alp_mite.bbmodel` / `AlpMiteModel.java` / `AlpMiteAnimations.java` | 모델(큐브 36, 뼈 25) · 애니메이션 8개 |
| `textures/alp_mite.png` | 텍스처 64×64 |
| `items/` | `tweezers.png`(핀셋) · `alp_carcass.png`(알프 사체) · `alp_ride.png`/`alp_trace.png`(효과 아이콘) · `tweezers.json`(레시피) |
| 3면도 3장 · `alp_mite_프롬프트.md` · `alp_mite_애니메이션.md` · `anim/*.png` | |

**크기**: 모델 좌표는 실제의 4배. 땅에서는 렌더러에서 `poseStack.scale(0.25)`(약 0.15칸), 숙주 목덜미 레이어는 0.3(1단계)~0.5(4단계). 배 부풀기는 `setupAnim` 이 단계로 처리(코드 들어 있음).
**숙주 레이어**: 플레이어·NPC 렌더러에 `RenderLayer` 추가 → 머리 뼈 기준 목덜미 뒤(눈높이 −0.25, 뒤 0.2)에 이 모델을 그림. `Animated.isLatchedLayer()` = true, `stage()` = 기생 단계.
검수: 콘셉트↔모델 100%, 감염 서명 4(배 생살 / 실 촉수+고리 / 집게 이빨 / 등 발광 눈) ✓, 땅 뚫림 0, Java 컴파일 ✓.
