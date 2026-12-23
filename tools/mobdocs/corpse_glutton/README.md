# 지키닌키 (`corpse_glutton`, 구 탐식자) — 기존 모델 유지 리워크

**작업 AI에게**: 탐식자 모델(큐브·텍스처)은 **지금 프로젝트에 있는 것을 그대로 쓴다. 새로 모델링하지 말 것.**
`CorpseGluttonModel.java` 만 이 폴더 파일로 바꾸고(모양 부분 `createBodyLayer()` 는 원본과 글자 하나까지 같음, `setupAnim` 만 다름), 나머지는 `corpse_glutton_프롬프트.md` 대로 엔티티·설정을 고친다.
앞서 받은 '새 모델 지키닌키(zip: 잠식_모델_corpse_glutton.zip)'는 **버린다**.

## 폴더 구성

| 파일 | 내용 |
|---|---|
| `CorpseGluttonModel.java` | 원본 모델 + 지키닌키 동작이 더해진 `setupAnim` → `client/model/` 에 덮어쓰기 |
| `corpse_glutton_프롬프트.md` | 작업 AI에게 넘길 프롬프트 (엔티티·설정 변경, ⑦ 명중 실측 표, 부록 2-3) |
| `corpse_glutton_concept_3view_기존.png` | 기존 탐식자 3면도 (받은 그림) |
| `corpse_glutton_model_3view.png` | 실제 Java 모델을 그대로 실행해 그린 3면도 — 위 그림과 같음 |
| `anim/*.png` | 새·수정 동작 그림 (실제 `setupAnim` 을 실행한 결과): 질주 · ★덮치기 · 할퀴기 연타 · 벽 타기→벽에서 덮치기 · 벽 넘기 · 대기/비명 |

## 넣는 방법

1. `CorpseGluttonModel.java` 를 `src/main/java/com/example/encroach/client/model/` 에 덮어쓴다.
2. 엔티티에 `getExT(int, float)` · `getClimb(float)` 를 추가한다(프롬프트 ③ 코드 그대로) — 없으면 컴파일 안 됨.
3. 프롬프트 ④~⑦ 대로 엔티티·설정을 고친다. 텍스처·렌더러 등록은 그대로.

## 검수

| 항목 | 결과 |
|---|---|
| 모양 | `createBodyLayer()` 원본과 동일 (문자열 비교) — 큐브 143개, 파트 54개 그대로 |
| 검증 방법 | 실제 `CorpseGluttonModel.java` 를 가짜 MC 클래스 위에서 컴파일·실행해 파트 행렬을 뽑고, 원본 텍스처를 입혀 렌더 |
| 땅 뚫림 | 원본은 네 발 자세에서 손·발이 최대 0.45칸 박힘 → 몸을 5px 들어 올려 손가락 끝 0.15칸 이하로 줄임 |
| 연타 간격 | 할퀴기 8 → 19틱 (11틱, 무적 10틱보다 김) |
| 판정 위치 | 모든 판정 틱의 손끝·턱·갈비 문짝 위치를 실측 → 프롬프트 ⑦. 물기 높이(지금 1.6)가 실제 턱(1.24)보다 높아 빗나가던 문제 발견 |
