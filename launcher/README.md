# 잠식 런처

- 빌드: GitHub Actions (`빌드` 워크플로) 가 Windows 에서 `EncroachLauncher.exe` 를 만들어 릴리스에 올림
- 런처 버전: `version.txt` — 바꾸면 기존 런처가 다음 실행 때 스스로 새 버전으로 바뀜
- 공지: `notices.json` — 사용자가 쓴 공지만 넣음. 형식 `[{"title": "제목", "body": "내용"}]`, 비우면 `[]`
- 오류 보고 주소: `config.json` 의 `reportUrl` (relay/README.md)

## 런처가 하는 일
1. `releases/latest/download/manifest.json` 으로 최신 버전 · 받을 파일(잠식 jar · 고정 버전 외부 모드 · sha1) 확인
2. 받기 → 설치: NeoForge(처음 한 번, 필요하면 Java 21 도 받음) → `%APPDATA%\.encroach\game\mods` 정리 (목록에 없는 jar 는 `mods_보관` 으로)
3. 공식 마인크래프트 런처에 '잠식' 프로필 등록 (게임 폴더 `%APPDATA%\.encroach\game`)
4. 게임 시작 → 공식 런처를 열고 런처는 알림 영역으로. 게임이 꺼지면 다시 나타남, 충돌 기록이 있으면 자동 보고
5. 새 업데이트가 있으면 받기 전에는 게임 시작이 막힘
