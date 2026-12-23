잠식(encroach) 모드의 TaCZ 애드온 건팩: 정화탄 + MRAD 저격 소총(정화탄).
잠식 모드가 게임 시작 때 자동으로 tacz 폴더에 내보냄.
총 모델·애니메이션·소리는 TaCZ 기본 MRAD, 탄환 모델·이미지는 .338 라푸아 매그넘을 그대로 가져다 씀(파일 복사 없이 이름으로만 참조).

재블린(FGM-148): 모델 · 텍스처(geo_models/gun/javelin_geo.json, gun/lod/javelin.json, ammo/javelin_tube.json, textures/gun/uv · lod/javelin.png, textures/ammo/uv/javelin_tube.png, 슬롯 · HUD 그림)은 Superb Warfare 0.8.9.2 (Atsuishio, Roki27, Light_Quanta 외 기여자)의 재블린 모델 · 텍스처를 바탕으로 고친 것이며, 원작과 같이 GNU GPL v3.0 을 따름. 고친 점: TaCZ 총 구조로 다시 묶음, 크기 ×4/3, 앞 · 뒤 완충 덮개를 떼어 낼 수 있게 나눔, 당김 손잡이 · 미사일 머리 추가, 띠 색 조금 바꿈. 동작 · 상태 기계(scripts/javelin_state_machine.lua)는 잠식 모드가 직접 만든 것. 소리는 TaCZ 기본 RPG-7 소리를 이름으로 참조. 발사 · 유도 · 잠금 · 조준 화면은 잠식 모드 코드(JavelinRule · JavelinMissileEntity · JavelinClient).
(원작 라이선스 전문: LICENSE_SuperbWarfare_GPL-3.0.txt)
재블린 소리(tacz_sounds/javelin: 재장전 · 발사)와 미사일 모양 · 잠금 소리도 Superb Warfare 원작(GPL-3.0)을 씀 (요구 #270).
M79 유탄발사기(요구 #271): 모델 · 텍스처(geo_models/gun/m79_geo.json, lod/m79.json, textures/gun/*/m79.png)와 소리(tacz_sounds/m79)는 Superb Warfare 0.8.9.2 (Atsuishio, Roki27, Light_Quanta 외 기여자) 의 M79 를 바탕으로 고친 것 — GNU GPL v3.0. 고친 점: TaCZ 구조로 다시 묶음(재장전 때 총열이 꺾임), 크기 ×1.2, 멜빵 고리 추가, 나무 · 쇠 · 개머리판 색 조금. 동작은 잠식이 직접 만듦.
9K38 이글라(요구 #273): 모델 · 텍스처(geo_models/gun/igla_geo.json, lod/igla.json, ammo/igla_tube.json, textures/*/igla*.png)와 소리(tacz_sounds/igla)는 Superb Warfare 0.8.9.2 (Atsuishio, Roki27, Light_Quanta 외 기여자) 의 이글라를 바탕으로 고친 것 — GNU GPL v3.0. 고친 점: TaCZ 구조로 다시 묶음(그립스톡 · BCU · 발사관), 크기 ×1.5, 관 속 미사일 머리 · 멜빵 고리 추가, 조준경 렌즈 · BCU 띠 · 올리브 색 조금.
사제 파이프 샷건(요구 #278): 모델 · 텍스처(geo_models/gun/pipe_shotgun_geo.json, lod/pipe_shotgun.json, textures/gun/*/pipe_shotgun.png)와 소리(tacz_sounds/pipe_shotgun: 발사 · 재장전)는 Superb Warfare 0.8.9.2 (Atsuishio, Roki27, Light_Quanta 외 기여자) 의 수제 산탄총(homemade_shotgun)을 바탕으로 고친 것 — GNU GPL v3.0. 고친 점: TaCZ 구조로 다시 묶음(꽂을대 · 탄 2발 따로), 크기 ×1.2, 총구 녹 띠 · 노란 테이프 추가, 나무판 · 테이프 색 조금. 동작은 잠식이 직접 만듦.
