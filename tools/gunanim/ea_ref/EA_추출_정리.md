# Epic Arsenal 동작 · 관절 데이터 추출 정리

- 출처: epicarsenal-1.0.5-mc1.21.1-neoforge.jar (만든 사람 maliktijon · merlin204, 라이선스 All Rights Reserved)
- 관절: Epic Arsenal은 **자기 관절이 없고 Epic Fight biped 관절 20개를 그대로 씀** → 이미 잠식에 이식한 HumanRig 계층과 같음
  - 일부 파일에 IK 보조 뼈(IK-Thigh_R, Arm_R.IK 등, 최대 45개)가 더 들어 있지만 Epic Fight는 20개만 씀 → 변환에서도 20개만 사용
- 동작: 111개 (60fps로 구워져 있음)

## 1. 파일 구성

| 파일 | 내용 |
|---|---|
| `motions/*.json` (111개) | **잠식 형식으로 바꾼 동작 데이터** — 아래 2번 |
| `EA_동작목록.tsv` | 동작 이름 · 길이(초) · 키 수 · 관절 수 · 움직이는 관절 (원본 기준) |
| `EA_무기별_동작표.tsv` | 무기 종류(스타일)마다 상황(서있기 · 걷기 · 조준 · 발사 · 재장전 …) → 어떤 동작을 쓰는지 |
| `EA_레이어_마스크.tsv` | 동작마다 덮어쓰기 층 · 우선순위 · 관절 마스크 |
| `EA_동작_검수.png` | 변환한 동작을 우리 관절 모델 + TaCZ 총으로 그린 확인 그림 |

## 2. motions/*.json 형식 (잠식 HumanRig 에 바로 넣는 값)

```
{ "name": "rifle/aim", "length_s": 5.0, "fps": 20,
  "layer": "COMPOSITE_LAYER", "priority": "MIDDLE", "masks": [{"livingmotion":"ALL","type":"root_upper_joints"}],
  "frames": [ { "t": 0.0, "root": [x, y, z],                 ← 루트 이동(모델 px)
                "joints": { "Torso": [x°, y°, z°], ... } },  ← 관절 회전(부모 기준, 모델 축, Z·Y·X 순서)
              ... ] }
```
- 1초 20장(마크 1틱 = 1장). 회전이 0인 관절은 생략(= 쉼 자세)
- 값은 HumanRig.Skeleton.set(관절, x, y, z) 에 그대로 넣으면 같은 자세가 나옴 (검수 그림이 그 결과)
- 변환: Epic Fight 블렌더 축 → 모델 축(x 뒤집기, 위·앞 바꿈), 각 관절의 "쉼 자세에서 돌아간 양"만 뽑아 부모 기준으로 나눔

## 3. 무기 종류 고르는 방법 (코드에서 확인)

TaCZ 총 종류 이름으로 고름:
| TaCZ 종류 | 스타일 |
|---|---|
| pistol | PISTOL (발사마다 shoot / shoot2 번갈아 = PISTOL_ALT) |
| smg | SMG (권총 하체 + 소총 조준 · 발사, SMG 전용 재장전) |
| rifle · mg | RIFLE |
| sniper | BOLT_ACTION |
| shotgun | SHOTGUN (발사마다 번갈아) |
| rpg | PISTOL (기본값) / 이름에 launcher · rocket · rpg → LAUNCHER |
| 이름에 minigun | MINIGUN |
| 양손에 권총 / 소총 | DUAL_PISTOL / DUAL_RIFLE |

이름 규칙: smg · submachine · machine_pistol → SMG, shotgun → SHOTGUN, sniper · bolt → BOLT_ACTION, rifle · assault · carbine · dmr · mg · machine_gun → RIFLE, pistol · handgun → PISTOL. 이름에 sawn · sawed 가 들어간 산탄총은 따로 처리.

## 4. 상황 → 동작 (스타일 공통 패턴)

| 상황 | 쓰는 동작 |
|---|---|
| 서있기 | idle |
| 무릎(웅크려 앉기) | kneel |
| 걷기 | **aim** (걸을 땐 겨눈 채로) |
| 달리기 · 점프 | hold (총을 내린 자세) |
| 웅크려 걷기 | sneak (미니건 · 발사기 · 저격은 aim) |
| 조준 | aim |
| 발사 | shoot (권총 · 산탄총 · 쌍권총은 shoot2 번갈아) |
| 재장전 | reload (TaCZ 재장전 상태가 켜져 있는 동안) |
| 근접(개머리판) | melee |
| 집어넣기 · 꺼내기 | holster / unholster (소총 · 산탄총은 2종) |

- 조준 · 발사 · 들기 = 덮어쓰기 층 "중간", 재장전 · 근접 · 집어넣기/꺼내기 = "가장 높음", 모두 **루트 + 상체 마스크**(다리는 걷기 그대로)
- 집어넣는 위치(코드): 소총 · 산탄총 · 저격 = 등, 권총 = 왼쪽/오른쪽 허리, 쌍권총 · 투척물 · 기타 따로

## 5. 동작 수

소총 12 · 권총 13 · 산탄총 14 · 저격(볼트) 9 · 미니건 7 · 발사기 7 · 쌍권총 13 · 쌍소총 8 · 칼 13 · 활 8 · 쇠뇌 1 · 투척물 5 · 지친 자세(ParCool) 1 = 111
