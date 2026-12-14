# 요구 #205 확장판 건축 진행 메모 (Claude 작업용)
- 사용자 결정: 큰 건물(학교 121×89, 김제 93×47) = 이웃 블록 합친 큰 부지 / 원룸·아파트25평·오피스텔 = 기존 고층 건물 호실 교체 / 순서: 건축 먼저 → 4단계 AI
- (01:42) 사용자: 테스트 1차 수정요청(A-1~3, B-1~2) 먼저 → 4단계 AI → (건축 확장판은 그 뒤 이어서)
- 엔진: world/city/PlanHouse.java (도면 칸 글자 → 틀, 계단, 조명, 오브젝트 반사 조회), 데이터: PlanData.java (tools/plans/convert.py 생성)
- tools/plans: calib.py census.py catalog.py(이름→오브젝트) buildings.py convert.py
- 오브젝트: tools/props/specs22.py → gen22.py(PropShapes13) → register22.py (v4-22, 83개 등록 완료). 이름 충돌 주의(nightstand/wardrobe/bathtub/cafe_table/sedan 은 기존 것 → _lamp/_tall/_compact/_round/parked_sedan 로 바꿈, 기존 것 /tmp/restore4.py 로 복구함)
- 완료: 약국(MintPharmacy 새 엔진으로 교체, 렌더 검수 아직)
- 남음: 약국 렌더 검수 → 정읍(Estate) · 담양(MultiHouse) · 김제(새, 큰 부지) · 호실 3종(Interior/CityBuild) · 학교(GirlsHigh, 큰 부지, specs23 학교 집기) · 결과지 · 전달
- (01:49) 사용자: "주택 6종 재 전달 예정" → 정읍 · 담양 · 김제 · 원룸 · 아파트25평 · 오피스텔은 새 파일 올 때까지 보류 (catalog/specs22 가구는 재사용 가능). 약국 · 학교는 그대로.
- 테스트 1차 수정 코드 반영 완료(컴파일 확인 전): BodyPile/AiWorld.pileStart(A-1), Tsuchikorobi 아래쪽 직접 조향·낙하회피 끔(A-2), Nachzehrer 거미 길찾기 직진 버그 + 모든 상태 빛 검사 + 공격 금지 + debug(A-3), door 300틱(B-1), 개 call() 짖기 멈춤 10초(B-2), 로펜 debug 진단
- (02:00) 1.5배 판 도착 → tools/reference/expanded15, buildings.py 갱신(약국 28×21 · 정읍 25×16+별채 19×17 · 담양 31×19 · 김제 70×35 · 원룸 20×22 · 아파트 28×28 · 오피스텔 11×23 · 학교 91×67). 약국 1.5배 교체 완료. 다음: 4단계 AI → 그 뒤 주택 6종 · 학교
- (02:03) 약국 분리수거함 벽 붙임(catalog.snap_wall) 전달 완료.
## 4단계 AI 진행 메모
- 대상: InfectedCreeperEntity(125줄, InfectedHumanEntity 상속) · FleshChunkEntity · FleshAmalgamEntity · InfectedGolemEntity(854줄) · BroodMaggotEntity · 가축 4종(재탄생 AiReact.onDeath 이미 연결, 태그 infected.json 포함 → 확인만)
- 계획: 크리퍼 sight16/총성48 · 정면이면 옆 돌기 · 3칸 1.5초 맥동 · 5칸 밖 취소+2초 · WALL_PRESS(호드/레드문만, 벽너머 4칸, 피해×0.6) · 다른 감염체 싸움 쪽으로 · 살점 더
  살점: 이동 없음 · 10틱 검사 · 소리 없음 / 응집체: 진동 감지(VibrationSense) 12칸, 웅크림·정지 0, 마지막 진동 자리 대기, 흡수 우선(70%), 촉수 3칸 밖 ×3, 24칸 밖 포기 없음
  골렘: 우두머리 Q-014(AiGroup.leaderCall/leaderDied 있음 — 4단계 st()>=4 조건 확인), 던지기 Q-030, 시야32/총성48, 토큰2 / 구더기: 떼 몰림, 동시 도약 3, 어머니 연계
- (02:04~05) 사용자: 건물 앞 간격은 지금대로. 도로: "실제 도로 자료 기준" 선택 → 다운로드 불가 설명, 도시별 OSM GeoJSON 받기 vs 자료 없이 불규칙 대로+고속도로 연결 중 선택 대기. 4단계 끝난 뒤 진행.
- 4단계 진행: AiConfig 섹션 추가 완료(infected_creeper/flesh/infected_golem/brood_maggot), MobAi sight/hearing 추가 완료.
- (02:10) 사용자 도로: 1번(도시별 OSM 자료) — 워싱턴 · 보스턴 같은 큰 시 바탕. Overpass 받는 법 안내함. 자료 오면 4단계 뒤 작업
- (02:15) 4단계 AI 완료 · 전달(보고서 AI_작업보고_4단계.md). 다음: 사용자 시험 결과 대기 / 도로 GeoJSON 대기 / 주택 6종 · 학교 1.5배 판 작업
- (02:40) 워싱턴 OSM pbf → RealRoads/Net.realAxis 완료(대로 19줄). 보스턴 자료 대기
- (02:53) 정읍 · 담양 · 김제 1.5배 완료 · 전달. 남음: 호실 3종(기존 고층 건물 — CityBuild 구조 큼), 학교 91×67
- (07:40) 새솔빛여고 1.5배 완료(GirlsHigh 새로, specs23 51종, fits 95×76). 남음: 호실 3종(기존 고층 건물)
- (22:05) 호실 3종 완료(PlanUnits). 확장판 8종 전부 끝
