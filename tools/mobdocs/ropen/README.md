# 로펜 (`ropen`) — 감염 팬텀 진화형 · 모델 전달 폴더

**작업 AI에게**: 이 폴더의 모델·애니메이션을 그대로 쓴다. 새로 모델링하지 말고, 행동은 `ropen_프롬프트.md` 대로 구현한다.

| 파일 | 내용 |
|---|---|
| `ropen.bbmodel` | Blockbench 프로젝트 (텍스처·애니메이션 11개 포함) |
| `RopenModel.java` | `HierarchicalModel` (큐브 67, 뼈 31, `setupAnim` 채워짐) |
| `RopenAnimations.java` | 애니메이션 11개 + 길이·타격 틱 상수 |
| `textures/ropen.png` · `textures/ropen_spore_sac.png` | 몹 텍스처(256×256) · 드롭 아이템 '로펜 포자낭' 아이콘 |
| `ropen_concept_3view.png` / `ropen_model_3view.png` / `ropen_콘셉트vs모델_비교.png` | 정면 · 측면 · **위** (비행 몹이라 후면 대신 위에서 본 날개) |
| `ropen_프롬프트.md` | 작업 AI 프롬프트 (⑦ 명중 실측 표 · 부록 2-3) |
| `ropen_애니메이션.md` · `anim/*.png` | 동작별 틱 표 · 키프레임 그림 |

넣는 방법: 모델은 클라이언트 모델 패키지, 애니메이션은 `com.encroach.client.animation`, `LAYER_LOCATION` modid 확인. 렌더러 그림자 1.0, 발광 눈 레이어(#FF2218 1픽셀). 엔티티가 `RopenModel.Animated`(AnimationState 11개)를 구현.
검수: 콘셉트↔모델 100% 일치, 감염 서명 4(찢긴 막·살점 / 진홍 사슬+상아 고리 / 네모 이빨 / 오른눈 발광) ✓, Java 컴파일 ✓, bbmodel JSON ✓.
