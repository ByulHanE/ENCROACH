# 잠식 오류 보고 중계 서버

런처는 오류가 나면 이 중계 서버로 기록을 보내고, 중계 서버가 GitHub 이슈로 올린 뒤 접수 번호를 돌려줘요.
(토큰을 런처 안에 넣으면 누구나 꺼내 쓸 수 있어서, 토큰은 중계 서버에만 둡니다.)

## 처음 한 번 설정 (Cloudflare 무료)

1. https://dash.cloudflare.com 가입 → **Workers & Pages** → **Create** → **Create Worker** → 이름 `encroach-report` → Deploy
2. **Edit code** → `worker.js` 내용을 통째로 붙여 넣고 **Deploy**
3. GitHub 토큰 만들기: GitHub → Settings → Developer settings → **Fine-grained tokens** → Generate
   - Repository access: **Only select repositories → ENCROACH**
   - Permissions → Repository → **Issues: Read and write** (다른 권한은 주지 않음)
4. Worker → **Settings → Variables and Secrets**
   - `REPO` (Text) = `ByulHanE/ENCROACH`
   - `GITHUB_TOKEN` (Secret) = 3번 토큰
5. Worker 주소(`https://encroach-report.<계정>.workers.dev`)를 Claude 에게 알려 주면 `launcher/config.json` 의 `reportUrl` 에 넣고 올림 → 다음 빌드부터 런처가 사용

주소가 정해지기 전에 난 오류는 각 PC 의 `%APPDATA%\.encroach\launcher\오류_기록` 에 모였다가, 주소가 생기면 런처가 자동으로 보냅니다.

## 보내는 내용
오류 종류 · 런처/모드 버전 · Windows 버전 · 메모리 크기 · 오류 내용 · 런처 기록 끝부분 · (게임 충돌이면) 충돌 보고서와 latest.log 끝부분.
PC 사용자 이름 · 사용자 폴더 경로 · PC 이름 · IP 주소 · 로그인 토큰 같은 값은 보내기 전에 가립니다.
저장소가 공개라 이슈도 공개로 보여요.

---
# 서명 (업데이트 보험장치) — launcher/배포_설정.md 참고
업데이트 정보(manifest.json)는 비밀 열쇠 `ENCROACH_SIGN_KEY` 로 서명되고, 런처는 안에 든 공개 열쇠로 확인해요.
비밀값을 넣는 법과 공개 배포 저장소 설정은 `launcher/배포_설정.md` 에 있어요.
