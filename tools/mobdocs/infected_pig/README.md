# 토르크 트리아스 (`infected_pig`) — 최종본

> **작업 AI에게: 이 폴더의 모델 · 애니메이션 · 텍스처를 그대로 쓰고, 새로 모델링하거나 애니메이션을 새로 만들지 말 것.**

| 파일 | 내용 |
|---|---|
| `InfectedPigModel.java` | 모델 + `Animated` 인터페이스 + `setupAnim` (애니메이션 연결 완료) |
| `InfectedPigAnimations.java` | 애니메이션 25개 (`*_LENGTH_TICKS` · 판정 틱 상수) — 자동 생성, 손으로 고치지 말 것 |
| `infected_pig.bbmodel` | 블록벤치 모델 + 같은 애니메이션 25개 |
| `textures/infected_pig.png` · `infected_pig_eyes.png` | 텍스처 · 발광(오른쪽 눈만) |
| `토르크트리아스_애니메이션.md` · `anim/*.png` · `토르크트리아스_애니메이션_미리보기.mp4` | 동작 표 · 그림 · 영상 |
| `토르크트리아스_검수.md` · `토르크트리아스_판정위치.png` | 판정 지점 · 점검 결과 |
| `anim_src/` | 애니메이션 원본(anims.py) — 고칠 때는 원본을 고쳐 build.py 로 다시 만들 것 |

## 재생 규칙
사망 · 뒹굴기 · 매복 → 단독. 그 외 = 걸음(걷기 · 달리기 · 돌진 · 냄새 추적 · 파헤치기 중 `gaitKind()`) + 분노 폭주(덧씌움) + 대기 + 행동 · 기술.
사망 중 바닐라 사망 회전 끄기 · 30틱부터 발광 끄기. 흙 갑옷 `armor_1~3` 은 `armorLayers()` 겹수만큼 보임.
