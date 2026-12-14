# 치료 아이템 용도 — 플레이어 · NPC 공통 (요구 #206)

새 의료품은 만들지 않는다. NPC(ACR · 주 경찰)가 맞았을 때 쓰는 아이템 — LesRaisins Tactical(`lrtactical`) 의약품 —
을 플레이어도 같이 쓰고, 부위 치료 효과는 **설정 표 하나**로 정한다. 용도 재정의는 이 표만 고치면 되고, NPC AI 수정도 이 표 기준.

## 1. 부위 · 상태

| 부위 (`BodyPart`) | 0이 되면 |
|---|---|
| `HEAD` 머리 · `THORAX` 흉부 | 사망 |
| `STOMACH` 복부 | 마비 — 들어오는 피해 ×1.5 가 다른 부위로 퍼짐 (플레이어 허기 소모 증가) |
| `LEFT_ARM` · `RIGHT_ARM` 팔 | 마비 — 피해 ×0.7 퍼짐, 플레이어 공격 · 캐기 느려짐 · 손 떨림, 몹 공격력 감소 |
| `LEFT_LEG` · `RIGHT_LEG` 다리 | 마비 — 피해 ×0.7 퍼짐, 이동 느려짐 · 달리기 불가 |

상태: 가벼운 출혈 · 심한 출혈 · 골절(팔 · 다리) · 통증(체력 50% 아래 · 골절) · 뇌진탕(머리 피격).

## 2. 표 — `config/encroach-body.toml` `[medical] items`

한 줄 = `아이템 = 효과, 효과 …`

- 아이템: 보통 아이템 id (`minecraft:golden_apple`), lrtactical 의약품은 `lrtactical:<의약품 id>` (`lrtactical:carfak`)
- 효과 (`Medical.Need`):

| 효과 | 뜻 | 값 (생략 시) |
|---|---|---|
| `LIGHT_BLEED[:n]` | 가벼운 출혈 n곳 멈춤 | 1 |
| `HEAVY_BLEED[:n]` | 심한 출혈 n곳 멈춤 | 1 |
| `FRACTURE[:n]` | 골절 n곳 고정 | 1 |
| `HP:양` | 부위 체력 회복 (부위 단위, 고른 곳 → 체력 낮은 곳 순) | 50 |
| `BLACKED[:n]` | 마비된 복부 · 팔 · 다리 살림 (최대 체력 잠시 감소) | 1 |
| `PAIN:초` | 무통 효과 (통증 · 떨림 없음, 골절이어도 달림) | 240 |
| `LIMBS` | 출혈 · 골절 · 체력 효과를 팔 · 다리에만 | — |

아이템 자체 효과(바닐라 체력 회복 · 독 해제 등)는 그대로 일어나고, 바닐라 체력 회복은 부위에 고르게 나뉜다. 표 효과는 그 위에 더해진다.

### 기본 표 (재정의 전 임시)

| 아이템 | NPC 쓰임 (PmcEntity.thinkHeal) | 기본 부위 효과 |
|---|---|---|
| `lrtactical:ai2` AI-2 | 체력 65% 아래 | 없음 (아이템 체력 회복 → 부위에 나눔) |
| `lrtactical:carfak` 카팩 | 체력 35% 아래 | `LIGHT_BLEED` |
| `lrtactical:blood_pack` 혈액팩 | 쓰러진 동료 살리기 | 없음 |
| `lrtactical:amoxycillin` 아목시실린 | 독 · 시듦 · 균사 | 없음 |
| `lrtactical:ibuprofen` 이부프로펜 | 느려짐 · 피로 · 실명 | `PAIN:280` |
| `lrtactical:goldenstar` 금성 연고 | 폭발 뒤 | `PAIN:350` |
| `lrtactical:vaseline` 바셀린 | 불붙음 | `PAIN:350` |

지혈대 · 붕대 · 부목 · 수술 키트 같은 lrtactical 의약품이 더 있으면 그 id 로 줄을 추가하면 된다.

## 3. 쓰는 곳

- 플레이어: 아이템을 끝까지 쓰면(`LivingEntityUseItemEvent.Finish`) 표 효과 적용. [H] 창에서 고른 부위가 맞으면 그곳부터.
- NPC: `PmcEntity.applyMed` · 혈액팩 구조 때 `Medical.applyKey(대상, "lrtactical:" + id)`.

## 4. NPC AI 수정 때 쓸 함수 (`com.example.encroach.body.Medical`)

```java
Set<Need> need = Medical.needs(npc);                  // 지금 필요한 치료
Medical.Def d  = Medical.def("lrtactical:carfak");    // 표에서 그 아이템 효과 (null = 부위 효과 없음)
Set<Need> can  = d.needs();                            // 그 아이템이 고치는 것
boolean done   = Medical.applyKey(npc, "lrtactical:carfak");  // 치료 실행 (아이템 소모는 부른 쪽)
```

- 권장 우선순위: `HEAVY_BLEED` → `LIGHT_BLEED` → `BLACKED`(다리 먼저) → `FRACTURE` → `HP` → `PAIN`.
- 부위 상태 직접 보기: `Body.tracked(e)`, `Body.state(e)` → `hp[] · max[] · lightBleed · heavyBleed · fracture` (비트 = `BodyPart.bit()`).
- 부위 판정 몹: 태그 `#encroach:body_parts` + 설정 `[mob_hp] extraMobs`.

## 5. 남은 것

- 아이템 용도 재정의 (사용자) → 표 갱신.
- `PmcEntity.thinkHeal` 이 지금은 바닐라 체력 비율로 고름 → 부위 상태(출혈 · 골절 · 마비)를 보고 표에서 맞는 아이템을 고르게 수정.
