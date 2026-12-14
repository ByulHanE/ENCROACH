"""재블린 미사일 모양 (요구 #270): Superb Warfare 재블린 미사일 모델(GPL-3.0, Atsuishio · Roki27 · Light_Quanta 외)을
사각형 목록으로 굽고 → Java 클래스(JavelinMissileMesh) + 텍스처로 씀. 바꾼 점: 길이 약 1.1칸으로 줄임, 앞을 +z 로, 불꽃 판 뺌,
텍스처 황갈색 띠를 조금 더 올리브 쪽으로 · 꼬리 분사구를 회색으로."""
import sys, numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import tris
from PIL import Image
SRC = '/tmp/sbw_jar/x/assets/superbwarfare'
KIND = sys.argv[1] if len(sys.argv) > 1 else 'javelin'          # javelin / igla (요구 #273: 이글라 미사일도 같은 방법)
SRC_NAME, CLS, LENGTH = {'javelin': ('javelin_missile', 'JavelinMissileMesh', 1.1), 'igla': ('igla_9k38_missile', 'IglaMissileMesh', 1.25)}[KIND]
G = f'{SRC}/models/bedrock/projectile/{SRC_NAME}.geo.json'; T = f'{SRC}/textures/bedrock/projectile/{SRC_NAME}.png'
JAVA = f'/home/claude/encroach/src/main/java/com/example/encroach/client/model/{CLS}.java'
TEX = f'/home/claude/encroach/src/main/resources/assets/encroach/textures/entity/{KIND}_missile.png'
Q, Tx = tris(G, T, hide=('flare',))
P = np.concatenate([q[0] for q in Q]); zc = (P[:, 2].min() + P[:, 2].max()) / 2; L = P[:, 2].max() - P[:, 2].min()
s = LENGTH / L
TW, TH = Tx.shape[1], Tx.shape[0]
vals = []
for p, U, V, nw, n in Q:
    for k in range(4):
        x, y, z = p[k]
        vals += [-x * s, y * s, -(z - zc) * s, U[k] / TW, V[k] / TH, -nw[0], nw[1], -nw[2]]
body = ',\n'.join('        ' + ', '.join(f'{v:.5f}F' for v in vals[i:i + 8]) for i in range(0, len(vals), 8))
open(JAVA, 'w').write(f'''package com.example.encroach.client.model;

/**
 * {KIND} 미사일 모양 (요구 #270 · #273) — tools/javelin/missile_mesh.py 가 만듦 (손으로 고치지 말 것).
 * 원작: Superb Warfare 미사일 모델 (Atsuishio, Roki27, Light_Quanta 외, GNU GPL v3.0).
 * 사각형마다 꼭짓점 4개 × (x, y, z, u, v, nx, ny, nz). 단위 = 칸, 앞 = +z, 길이 약 {LENGTH}칸.
 */
public final class {CLS} {{
    private {CLS}() {{}}
    public static final float[] DATA = {{
{body}
    }};
}}
''')
# 텍스처: 황갈색 → 조금 올리브, 흰 분사구 → 회색
a = np.array(Image.open(T).convert('RGBA')).astype(float)
r, g, b = a[..., 0], a[..., 1], a[..., 2]
tan = (r > 120) & (g > 100) & (b < 110) & (r - b > 40)
a[..., 0] = np.where(tan, r * 0.9, r); a[..., 1] = np.where(tan, g * 0.97, g); a[..., 2] = np.where(tan, b * 0.8, b)
wht = (r > 190) & (g > 190) & (b > 190)
for c in range(3): a[..., c] = np.where(wht, a[..., c] * 0.72, a[..., c])
Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA').save(TEX)
print('quads', len(Q), 'len', round(L, 2), 'scale', round(s, 4))
