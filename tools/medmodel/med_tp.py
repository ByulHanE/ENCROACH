"""잠식 의료품 3인칭 관절 동작 (요구 #304 ⑤) — 3인칭 총 자세와 같은 방식(gunpose 자세 값 36개 + 해석적 팔 IK, 팔꿈치 · 가슴 · 머리 관절).
손 목표(모델 px, y 아래 · 앞 −z · 오른쪽 −x)와 팔꿈치 방향만 적으면 게임(client.gun.MedAnim → GunPose.apply)이 매 프레임 팔을 풂.
  python3 med_tp.py            → assets/encroach/medpose/<id>.json 6개 + /tmp/med6/tp_<id>.png 미리보기
시간 = 틱(20 = 1초), 사용 시간(use_duration) 과 같은 길이로 만듦 → 게임은 (사용 틱 / 사용 시간) 비율로 재생."""
import os, sys, json, math
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, '/home/claude/encroach/tools/gunanim')
import gunpose as GP
GP.POCKET = np.array([-3.4, 0.6, -2.4])        # 자바 GunPose.POCKET 과 맞춤 (미리보기 IK 도 같은 기준)
OUT = '/home/claude/encroach/src/main/resources/assets/encroach/medpose'
JPOCKET = np.array([-3.4, 0.6, -2.4])          # 자바 GunPose.POCKET (손잡이 값 기준점)
REST_R = np.array([-6.0, 10.0, 0.0]); REST_L = np.array([6.0, 10.0, 0.0])
POLE_R = (-0.7, 1.0, 0.35); POLE_L = (0.7, 1.0, 0.35)          # 팔꿈치: 바깥 · 아래 · 뒤


def V(grip, left, chest=(6, 0, 0), head=(28, 0, 0), torso=(2, 0, 0), gun=(0, -20, 0), pole_r=POLE_R, pole_l=POLE_L):
    p = dict(Torso=torso, Chest=chest, Head=head)
    v = np.zeros(GP.NP)
    v[0:3] = torso; v[3:6] = chest; v[6:9] = head
    v[9:12] = np.array(grip, float) - GP.chest_point(p, JPOCKET); v[12:15] = gun
    v[15] = 1; v[16:19] = left
    v[30:33] = pole_r; v[33:36] = pole_l
    return v


START = dict(grip=(-5.0, 8.4, -3.2), left=REST_L, chest=(2, 0, 0), head=(12, 0, 0))        # 들고 있던 자세 (바닐라 ITEM 과 비슷)
ARM_L = (-2.4, 6.2, -6.0)                                    # 왼팔을 몸 앞으로 내밀어 오른쪽으로 (치료받는 아래팔 · 손목)
POLE_L_OUT = (1.0, 0.6, 0.2)                                 # 내민 왼팔 팔꿈치는 바깥 · 아래
WRIST = np.array(ARM_L) + np.array([1.1, -0.1, 0.6])       # 내민 왼 손목 (감는 곳)
FA = np.array([-0.75, 0.05, -0.66]); FA = FA / np.linalg.norm(FA)       # 아래팔 방향 (팔꿈치 → 손)
N1 = np.array([0, -1.0, 0]); N2 = np.cross(FA, N1); N2 /= np.linalg.norm(N2)
TREAT = dict(chest=(10, 8, 0), head=(28, 6, 0), pole_l=POLE_L_OUT)      # 내민 왼팔을 내려다보는 몸


def P(back=0.0, up=0.0, side=0.0):
    """왼 아래팔 위의 점: 손목에서 팔꿈치 쪽 back, 위 up, 옆 side (px)"""
    return tuple(WRIST - FA * back + N1 * up + N2 * side)


def around(c, r, ang):
    a = math.radians(ang); return tuple(np.asarray(c, float) + (N1 * math.cos(a) + N2 * math.sin(a)) * r)


def T(grip, **kw):
    d = dict(TREAT); d.update(kw); return V(grip, ARM_L, **d)


END = dict(chest=(6, 4, 0), head=(26, 4, 0), pole_l=POLE_L_OUT)


def keys_bandage(L, army):
    k = [(0, V(**START))]
    k.append((5, V((-2.4, 6.0, -7.2), (2.4, 6.2, -7.2), chest=(8, 0, 0), head=(24, 0, 0))))          # 두 손으로 포장 앞에 듦
    k.append((9, V((-2.6, 5.0, -7.4), (2.4, 6.4, -7.2), chest=(8, 0, 0), head=(24, 0, 0))))
    k.append((12, V((-5.4, 4.0, -6.6), (2.4, 6.4, -7.2), chest=(8, -6, 0), head=(22, -6, 0))))       # 끝 찢어 오른쪽으로
    k.append((16, V((-2.8, 5.8, -7.6), (2.6, 6.8, -7.0), chest=(8, 0, 0), head=(24, 0, 0))))         # 롤 뽑기
    k.append((20, V((-3.4, 5.6, -7.0), (5.0, 9.4, -2.6), chest=(8, 0, 0), head=(22, 0, 0))))         # 왼손 포장 버림
    k.append((26, T(around(WRIST, 2.0, 0))))                                                         # 왼팔 내밈
    t0, t1 = 27, (44 if not army else 42)
    turns = 2.5 if not army else 2.0
    n = int(turns * 6)
    for i in range(1, n + 1):                                                                        # 손목 둘레로 롤을 넘기며 감기
        k.append((round(t0 + (t1 - t0) * i / n, 2), T(around(P(back=0.25 * i / n), 2.0, 360 * turns * i / n))))
    k.append((L - 4, T(P(back=0.4, up=1.5))))                                                       # 끝 눌러 붙임 / 고리 걸기
    k.append((L, V((-4.2, 7.2, -4.4), (-1.6, 6.4, -5.4), **END)))
    return k


def keys_tourniquet(L):
    k = [(0, V(**START))]
    k.append((8, T(tuple(np.array(P(up=1.2)) + FA * 2.2))))                                          # 왼손 끝에 고리를 끼움
    k.append((18, T(P(back=2.2, up=1.6))))                                                           # 아래팔 위로 밀어 올림
    k.append((24, T(tuple(np.array(P(back=2.2, up=1.6)) + np.array([-3.0, -1.4, -0.4])))))           # 띠 당겨 조임
    C = np.array(P(back=2.2, up=2.2))
    k.append((30, T(tuple(C))))
    for i in range(1, 13):                                                                           # 막대 한 바퀴 반 (손목 비틀며 돌림)
        a = math.radians(i * 45)
        k.append((30 + 2 * i, T(tuple(C + (FA * math.cos(a) + N2 * math.sin(a)) * 0.9))))
    k.append((57, T(P(back=2.6, up=1.9, side=0.6))))                                                # 걸쇠에 끼움
    k.append((62, T(P(back=2.2, up=1.5))))                                                           # 툭
    k.append((L, V((-4.2, 7.2, -4.4), (-1.6, 6.4, -5.4), **END)))
    return k


def keys_hemostatic(L):
    k = [(0, V(**START))]
    k.append((6, V((-2.4, 4.8, -6.4), (0.6, 3.0, -6.8), chest=(8, 0, 0), head=(22, 0, 0))))           # 왼손이 캡을 잡음
    k.append((11, V((-2.4, 4.8, -6.4), (4.4, 5.6, -4.6), chest=(8, 0, 0), head=(22, 0, 0))))           # 캡 뺌
    k.append((18, V((-3.4, 10.8, -3.8), (0.6, 10.4, -3.6), chest=(18, 0, 0), torso=(8, 0, 0), head=(26, 0, 0), gun=(0, -70, 0))))   # 허벅지 상처로
    for i, tt in enumerate((24, 28, 32, 36, 40)):                                                       # 밀대 밀기 (엄지 꾹꾹)
        k.append((tt, V((-3.4, 10.8 + (0.4 if i % 2 == 0 else 0.0), -3.8 + (0.2 if i % 2 == 0 else 0.0)), (0.6, 10.4, -3.6), chest=(18, 0, 0), torso=(8, 0, 0), head=(26, 0, 0), gun=(0, -70, 0))))
    k.append((47, V((-2.4, 4.8, -6.4), (4.4, 5.6, -4.6), chest=(8, 0, 0), head=(22, 0, 0))))
    k.append((54, V((-2.4, 4.8, -6.4), (0.6, 3.0, -6.8), chest=(8, 0, 0), head=(22, 0, 0))))           # 캡 다시 끼움
    k.append((L, V((-4.6, 7.6, -4.0), (5.0, 9.0, -1.6), chest=(4, 0, 0), head=(20, 0, 0))))
    return k


def keys_splint(L):
    k = [(0, V(**START))]
    k.append((10, T(P(back=1.6, up=-2.0))))                                                         # 부목을 왼팔 아래에 댐
    k.append((22, T(P(back=1.4, up=-1.6))))
    for t0, bk in ((30, 2.2), (58, 0.5)):                                                            # 찍찍이 띠 두 개: 위로 넘겨 감고 누름
        for i, ang in enumerate((200, 250, 300, 350, 40, 90)):
            k.append((t0 + 3 * i, T(around(P(back=bk), 1.9, ang))))
        k.append((t0 + 21, T(P(back=bk, up=1.4))))
    for tt, dy in ((84, 1.3), (88, 1.9), (92, 1.3)):
        k.append((tt, T(P(back=1.6, up=dy))))                                                        # 툭툭
    k.append((L, V((-4.2, 7.2, -4.4), (-1.6, 6.4, -5.4), **END)))
    return k


def keys_alu(L):
    k = [(0, V(**START))]
    k.append((8, V((-2.0, 5.0, -6.6), (2.2, 5.0, -6.6), chest=(8, 0, 0), head=(22, 0, 0))))            # 두 손으로 듦
    k.append((22, V((-6.6, 5.2, -5.4), (2.2, 5.0, -6.6), chest=(8, -6, 0), head=(22, -4, 0))))         # 끝 풀어 오른쪽으로 펴기
    k.append((32, V((-3.0, 5.6, -7.2), (2.0, 5.2, -6.8), chest=(8, 0, 0), head=(24, 0, 0))))           # 구부리기
    k.append((44, T(P(back=1.4, up=-1.6))))                                                           # 왼팔 아래에 댐
    for tt, p in ((50, P(back=0.4, up=1.4)), (55, P(back=1.6, up=1.6, side=0.8)), (60, P(back=2.6, up=1.4)), (65, P(back=1.2, up=1.5, side=-0.6))):   # 눌러 맞춤
        k.append((tt, T(p)))
    k.append((L, V((-4.2, 7.2, -4.4), (-1.6, 6.4, -5.4), **END)))
    return k


ITEMS = {'aseptic_bandage': (50, lambda L: keys_bandage(L, False)), 'army_bandage': (50, lambda L: keys_bandage(L, True)),
         'tourniquet': (70, keys_tourniquet), 'hemostatic': (60, keys_hemostatic), 'splint': (100, keys_splint), 'alu_splint': (80, keys_alu)}
COLOR = {'aseptic_bandage': (236, 236, 228), 'army_bandage': (96, 104, 66), 'tourniquet': (36, 36, 38), 'hemostatic': (200, 190, 150), 'splint': (176, 140, 92), 'alu_splint': (212, 112, 42)}


def export():
    os.makedirs(OUT, exist_ok=True)
    res = {}
    for i, (L, fn) in ITEMS.items():
        ks = fn(L)
        errs = [GP.build(v)[2] for _, v in ks]
        json.dump({'len': L, 'loop': False, 'additive': False, 'keys': [[t, [round(float(x), 4) for x in v]] for t, v in ks]},
                  open(f'{OUT}/{i}.json', 'w'), separators=(',', ':'))
        res[i] = (len(ks), round(max(errs), 2))
    return res


def preview(i, ts, out):
    import jav_tp_preview as JP
    from PIL import Image, ImageDraw
    L, fn = ITEMS[i]; ks = fn(L)
    W, H, SC = 360, 440, 12.0
    views = ((-35, 10), (-90, 0), (30, 12))
    img = Image.new('RGB', (W * len(views), (H + 30) * len(ts)), (30, 32, 36)); d = ImageDraw.Draw(img); F = JP.font(18)
    for r, t in enumerate(ts):
        v = GP.sample(ks, t)
        Lr, root, err = GP.build(v); wR, wP = GP.fk(Lr, root)
        Q = []
        def quad_box(j, x0, y0, z0, x1, y1, z1, col):
            R, P, r0 = wR[GP.J[j]], wP[GP.J[j]], GP.REST[GP.J[j]]
            c = np.array([[x, y, z] for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)], float)
            w = (c - r0) @ R.T + P
            for a, b, cc, dd, n in [(0, 1, 3, 2, (-1, 0, 0)), (4, 5, 7, 6, (1, 0, 0)), (0, 1, 5, 4, (0, -1, 0)), (2, 3, 7, 6, (0, 1, 0)), (0, 2, 6, 4, (0, 0, -1)), (1, 3, 7, 5, (0, 0, 1))]:
                Q.append((w[[a, b, cc, dd]], col, R @ np.array(n, float)))
        for bx in JP.BOXES: quad_box(*bx)
        for (x0, y0), (x1, y1), col in JP.FACE: quad_box('Head', x0, y0, -4.05, x1, y1, -4.0, col)
        tool = wP[GP.J['Tool_R']]; Rh = wR[GP.J['Hand_R']]
        c = tool + Rh @ np.array([0, 1.2, -0.6])                     # 손 끝 앞에 든 물건 (색 상자)
        w = 1.0
        cs = np.array([[x, y, z] for x in (-w, w) for y in (-w, w) for z in (-w, w)], float) @ Rh.T + c
        for a, b, cc, dd, n in [(0, 1, 3, 2, (-1, 0, 0)), (4, 5, 7, 6, (1, 0, 0)), (0, 1, 5, 4, (0, -1, 0)), (2, 3, 7, 6, (0, 1, 0)), (0, 2, 6, 4, (0, 0, -1)), (1, 3, 7, 5, (0, 0, 1))]:
            Q.append((cs[[a, b, cc, dd]], COLOR[i], Rh @ np.array(n, float)))
        T = np.zeros((2, 2, 4), np.uint8)
        for k_, (yaw, pitch) in enumerate(views):
            Vm = JP.view_mat(yaw, pitch)
            im = JP.draw(Q, T, Vm, W, H, SC, Vm @ np.array([0, 8.0, 0]))
            img.paste(im, (k_ * W, r * (H + 30) + 30))
        d.text((8, r * (H + 30) + 4), f'{i}  {t / 20:.2f}초  (IK 오차 {err:.2f}px)', font=F, fill=(235, 235, 235))
    img.save(out); return out


if __name__ == '__main__':
    print(export())
