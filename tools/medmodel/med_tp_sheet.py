"""3인칭 관절 동작 요약 시트 (요구 #304 ⑤): 의료품마다 주요 순간 5개 (오른쪽 앞 비스듬히)."""
import numpy as np, med_tp as TP, gunpose as GP, jav_tp_preview as JP
from PIL import Image, ImageDraw
KO = {'aseptic_bandage': '무균 붕대', 'army_bandage': '군용 붕대', 'tourniquet': '회전식 지혈대', 'hemostatic': '지혈 과립\n주입기', 'splint': '고정 부목', 'alu_splint': '알루미늄 부목'}
TS = {'aseptic_bandage': [(5, '포장 듦'), (12, '찢기'), (26, '왼팔 내밈'), (32, '손목 감기'), (46, '끝 붙임')],
      'army_bandage': [(5, '포장 듦'), (16, '패드 붕대 꺼냄'), (26, '왼팔 내밈'), (36, '감기'), (46, '고리 걸기')],
      'tourniquet': [(8, '고리 끼움'), (18, '밀어 올림'), (24, '띠 당김'), (40, '막대 돌림'), (57, '걸쇠')],
      'hemostatic': [(6, '캡 잡음'), (11, '캡 뺌'), (18, '허벅지 상처로'), (26, '밀대 밀기'), (54, '캡 끼움')],
      'splint': [(10, '팔 아래 댐'), (22, '맞춤'), (36, '띠 감기'), (64, '둘째 띠'), (88, '툭툭')],
      'alu_splint': [(8, '두 손으로 듦'), (22, '펴기'), (32, '접기'), (44, '팔 아래 댐'), (55, '눌러 맞춤')]}
W, H = 250, 320
def tp_img(i, v):
    Lr, root, err = GP.build(v); wR, wP = GP.fk(Lr, root); Q = []
    def box(j, x0, y0, z0, x1, y1, z1, col):
        R, P, r0 = wR[GP.J[j]], wP[GP.J[j]], GP.REST[GP.J[j]]
        c = np.array([[x, y, z] for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)], float); w = (c - r0) @ R.T + P
        for a, b, cc, dd, n in [(0, 1, 3, 2, (-1, 0, 0)), (4, 5, 7, 6, (1, 0, 0)), (0, 1, 5, 4, (0, -1, 0)), (2, 3, 7, 6, (0, 1, 0)), (0, 2, 6, 4, (0, 0, -1)), (1, 3, 7, 5, (0, 0, 1))]:
            Q.append((w[[a, b, cc, dd]], col, R @ np.array(n, float)))
    for bx in JP.BOXES: box(*bx)
    for (x0, y0), (x1, y1), col in JP.FACE: box('Head', x0, y0, -4.05, x1, y1, -4.0, col)
    box('Hand_R', -7.1, 10.6, -3.4, -4.9, 12.6, -1.4, TP.COLOR[i])
    Vm = JP.view_mat(-35, 10)
    return JP.draw(Q, np.zeros((2, 2, 4), np.uint8), Vm, W, H, 10.5, Vm @ np.array([0, 7.0, 0]))
F, G = JP.font(16), JP.font(20)
img = Image.new('RGB', (130 + W * 5, len(TS) * (H + 8)), (28, 30, 34)); d = ImageDraw.Draw(img)
for r, (i, ts) in enumerate(TS.items()):
    L, fn = TP.ITEMS[i]; ks = fn(L); y = r * (H + 8)
    d.multiline_text((10, y + H // 2 - 12), KO[i], font=G, fill=(240, 240, 240))
    for c, (t, lab) in enumerate(ts):
        im = tp_img(i, GP.sample(ks, t)); img.paste(im, (130 + c * W, y))
        d.rectangle([130 + c * W, y, 130 + c * W + W, y + 24], fill=(20, 22, 24)); d.text((136 + c * W, y + 3), f'{t / 20:.2f}초 · {lab}', font=F, fill=(230, 230, 230))
img.save('/mnt/user-data/outputs/의료품6종/의료품6종_3인칭관절동작.png'); print(img.size)
