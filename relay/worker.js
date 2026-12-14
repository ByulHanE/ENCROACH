// 잠식 오류 보고 중계 (Cloudflare Worker)
// 런처가 보낸 오류 기록을 GitHub 이슈로 올리고 접수 번호를 돌려줌.
// 설정 (Worker → Settings → Variables):
//   REPO          = ByulHanE/ENCROACH
//   GITHUB_TOKEN  = (비밀 값) 이 저장소 하나에만 Issues: Read and write 권한이 있는 토큰
//   LIMIT (선택)  = KV 네임스페이스 — 있으면 IP 마다 1시간에 20건까지만 받음

const json = (o, status = 200) => new Response(JSON.stringify(o), { status, headers: { 'content-type': 'application/json; charset=utf-8' } });
const clip = (s, n) => String(s ?? '').slice(0, n);

export default {
  async fetch(req, env) {
    if (req.method !== 'POST') return new Response('잠식 오류 보고 중계', { status: 200 });
    if (!req.headers.get('X-Encroach-Launcher')) return json({ error: 'not launcher' }, 400);
    if (Number(req.headers.get('content-length') || 0) > 200000) return json({ error: 'too large' }, 413);

    let d;
    try { d = await req.json(); } catch { return json({ error: 'bad json' }, 400); }

    if (env.LIMIT) {
      const ip = req.headers.get('CF-Connecting-IP') || 'unknown';
      const key = `rl:${ip}:${Math.floor(Date.now() / 3600000)}`;
      const n = Number(await env.LIMIT.get(key) || 0);
      if (n >= 20) return json({ error: 'too many' }, 429);
      await env.LIMIT.put(key, String(n + 1), { expirationTtl: 7200 });
    }

    const kind = clip(d.kind, 30) || '오류';
    const title = `[${kind}] ${clip(d.title, 120)}`;
    const body =
      `| 항목 | 값 |\n|---|---|\n` +
      `| 모드 버전 | ${clip(d.version, 20)} |\n| 런처 | ${clip(d.launcher, 20)} |\n| OS | ${clip(d.os, 80)} |\n| 메모리 | ${clip(d.ram, 10)} |\n| 시각 | ${clip(d.time, 30)} |\n\n` +
      clip(d.body, 60000);

    const r = await fetch(`https://api.github.com/repos/${env.REPO}/issues`, {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${env.GITHUB_TOKEN}`,
        'User-Agent': 'encroach-report-relay',
        Accept: 'application/vnd.github+json',
        'X-GitHub-Api-Version': '2022-11-28',
      },
      body: JSON.stringify({ title, body, labels: ['오류 보고', kind] }),
    });
    if (!r.ok) return json({ error: 'github ' + r.status }, 502);
    const j = await r.json();
    return json({ number: j.number });
  },
};
