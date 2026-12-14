# 잠식 런처

- 빌드: GitHub Actions (`빌드` 워크플로) 가 Windows 에서 `EncroachLauncher.exe` 를 만들어 릴리스에 올림
- 런처 버전: `version.txt` — 바꾸면 기존 런처가 다음 실행 때 스스로 새 버전으로 바뀜
- 공지: `notices.json` — 사용자가 쓴 공지만 넣음. 형식 `[{"title": "제목", "body": "내용"}]`, 비우면 `[]`
- 오류 보고 주소: `config.json` 의 `reportUrl` (relay/README.md)

## 런처가 하는 일 (커스포지 연동)
1. 처음 켜면: 커스포지 Instances 폴더를 찾아, 어느 모드팩에 설치할지 한 번 고름 (NeoForge 1.21.1 모드팩)
2. `releases/latest/download/manifest.json` 으로 최신 버전 · 받을 파일(잠식 jar · 고정 버전 외부 모드 · sha1) 확인 (서명 검증)
3. 받기 → 고른 모드팩의 `mods` 폴더에 설치: 옛 잠식 jar 는 지우고, 잠식 + 고정 버전 외부 모드를 넣음 (쓰는 사람이 넣은 다른 모드는 건드리지 않음)
4. 완료 후 커스포지 열기 → 사용자가 그 모드팩을 실행해 플레이
5. NeoForge 는 커스포지에서 관리 (낮으면 올리라고 안내만)
6. 새 업데이트가 있으면 모드팩에 다시 설치. 런처 창을 닫으면 알림 영역, 충돌 기록이 있으면 자동 보고
