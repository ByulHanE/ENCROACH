"""도면 v7 (12/13): 실제 맵 방향 (북 = IDEA · 동 = 고샨 · 남 = OLI · 서 = 갤러리 · 정문). v6 결과(몰 뼈대 · 오브젝트)를 시계 90° 돌림.
v7 몰 로컬 = (x', z') = (224 − z, x)  ← v6 (x, z) 칸. 칸 상자 (x0, z0, 가로, 세로) → (225 − z0 − 세로, x0, 세로, 가로). 앞 방향 북→동→남→서."""
import numpy as np
import ic_place

CW = {'N': 'E', 'E': 'S', 'S': 'W', 'W': 'N'}
XOFF = -1                                   # 돌린 배열 0번 열 = v7 로컬 x −1 (v6 z = 225 줄)

def rot_volume(V):
    """V[y, z, x] (v6) → R[y, z', j] (j = x' − XOFF)"""
    NY, H, W = V.shape                       # H = 226, W = 360
    R = np.zeros((NY, W, H), V.dtype)
    for z in range(H):
        R[:, :, (224 - z) - XOFF] = V[:, z, :]
    return R

def rot_rect(x0, z0, fw, fd): return (225 - z0 - fd, x0, fd, fw)

def rot_obj(e):
    p = ic_place.PROPS[e['key']]
    x0, z0, fw, fd = rot_rect(*e['rect'])
    bf = CW[e['face']]; front = CW[e['front']]
    if p['kitP']: w, d = e['len'], p['d']
    else: w, d = p['w'], p['d']
    ox, oz = ic_place.origin_of(bf, x0, z0, fw, fd, w, d)
    r = dict(e); r.update(x=ox, z=oz, face=bf, front=front, rect=(x0, z0, fw, fd))
    return r
