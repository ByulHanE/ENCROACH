# 반려견 리워크 v2 — 전달 폴더

**작업 AI에게: 이 폴더의 모델 · 텍스처를 그대로 쓰고 새로 모델링하지 말 것.** 행동은 `companion_dog_v2_프롬프트.md`.

| 파일 | 내용 |
|---|---|
| `companion_dog.bbmodel` | Blockbench 모델(박스 UV, 34부위, 백구 텍스처 포함) |
| `CompanionDogModel.java` | 모양 + 절차 애니메이션(가중치 섞기) |
| `textures/companion_dog_*.png` | 견종 5종 128×128 |
| `companion_dog_v2_3면도.png` | 콘셉트 3면도 (5견종 정면 · 측면 · 후면) |
| `companion_dog_v2_모델렌더.png` | 모델 렌더 3면도 (게임과 같은 변환으로 그린 실제 모델) |
| `companion_dog_v2_자세.png` | 자세 18가지 (발끝 높이 표시 — 24.0 = 땅) |

## 뼈 표 (부모 → 자식, 회전 중심 = 부모 기준 위치 px)

| 뼈 | 부모 | 회전 중심 | 기본 회전(°) |
|---|---|---|---|
| body | (root) | 0, 13.2, −1 | 0 |
| loin | body | 0, −1.4, 0 | 0 |
| hips | loin | 0, 0, 3.8 | 0 |
| hind_r/l_thigh → gaskin → meta → paw | hips | ∓2.2, 1.5, 2.6 / 0, 3.8, −0.4 / 0, 3.6, 0 / 0, 2.8, 0.2 | −14 / +42 / −28 / 0 |
| tail1 → tail2 → tail3 → tail4 | hips | 0, −2.3, 4.3 / 0, 0, 2.8 ×3 | 28 / 8 / 6 / 0 (+ 견종 각도) |
| neck | body | 0, −3, −5.6 | 40 |
| collar | neck | 0, −1.2, 0.2 | 0 |
| head | neck | 0, −3.6, −0.6 | −40 |
| jaw → tongue | head | 0, 1.6, −2.8 / 0, −0.1, −0.6 | 0 |
| ear_r/l_up → _tip | head | ∓1.9, −2.6, 0.2 / 0, −3, 0 | −8, 0, ∓10 |
| ear_r/l_flop → _tip | head | ∓2.9, −2.4, 0.3 / 0, 2.5, 0 | 0, 0, ±8 |
| front_r/l_upper → fore → paw | body | ∓2, 1.2, −4.6 / 0, 3.4, 0.1 / 0, 3.6, 0 | 8 / −8 / 0 |

애니메이션 → 뼈: 걸음(다리 전부 · body · loin · hips · neck · head · tail1) · 짖기(body · 다리 · neck · head · jaw · tongue) · 쓰다듬기(neck · head · jaw · tongue · hips · loin · tail) · 앉기/엎드림/배(body · hips · 다리 · neck · head · tail1) · 귀(ear 4쌍).
검수: 5견종 3면도 · 모델 렌더 비교 ✓, 18자세 발끝 24.0 ✓(질주는 공중), Java 컴파일 ✓(스텁), bbmodel JSON ✓.
