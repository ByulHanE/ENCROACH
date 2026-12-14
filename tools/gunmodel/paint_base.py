"""③ 모델링 확인용 기본 칠 (재질 단색 + 약한 결 + 면 테두리). ④ 단계에서 녹·용접·테이프 줄무늬 등 세부를 그림."""
import sys, pickle, numpy as np
from PIL import Image
MATC = {'steel': (74, 78, 82), 'steel_dark': (46, 48, 52), 'steel_light': (122, 126, 130), 'weld': (176, 176, 170),
        'hole': (14, 14, 16), 'tape_y': (226, 184, 40), 'tape_b': (28, 28, 30), 'silver': (172, 174, 176),
        'shroud': (56, 58, 60), 'barrel': (40, 42, 44), 'thread': (96, 98, 100), 'guard': (92, 94, 98), 'wood': (158, 110, 60),
        'wood_end': (120, 80, 42), 'bolt': (60, 62, 66), 'brass': (196, 156, 72), 'copper': (176, 104, 62), 'plate': (108, 112, 116),
        'mag': (40, 40, 44), 'mag_plate': (58, 58, 62), 'wire': (92, 94, 98), 'rubber': (34, 34, 36), 'rubber_rib': (44, 44, 46),
        'arm': (200, 160, 130), 'tube': (98, 106, 66), 'tube_dark': (70, 76, 46), 'yellow': (226, 186, 40), 'cap': (58, 64, 46),
        'rubber_d': (24, 24, 24), 'handle': (60, 66, 42), 'handle_d': (44, 48, 32), 'metal': (116, 118, 108), 'seeker': (60, 70, 80),
        'foam': (70, 70, 72), 'foam_d': (46, 46, 48), 'foam_dk': (56, 56, 58), 'clu_b': (50, 52, 52), 'clu_bd': (34, 36, 36), 'pad': (84, 94, 62),
        'tan': (178, 158, 108), 'tan_d': (120, 100, 64), 'gold': (176, 146, 70), 'strap': (92, 96, 70), 'strap_d': (66, 70, 50), 'bcu': (70, 72, 70),
        'teal': (40, 150, 150), 'red': (200, 40, 36), 'handle_g': (84, 92, 56),
        'clu': (80, 90, 62), 'clu_d': (56, 64, 44), 'glass': (36, 86, 96), 'glass_d': (20, 30, 34), 'sling': (70, 80, 50), 'cap_d': (44, 50, 36)}
def paint(maps, seed=3):
    TH, TW = maps['MAT'].shape
    rng = np.random.default_rng(seed)
    img = np.zeros((TH, TW, 4))
    mats = maps['mats']; MAT = maps['MAT']; AB = maps['AB']; FW = maps['FW']
    noise = rng.normal(0, 1, (TH, TW))
    for k, name in enumerate(mats):
        m = MAT == k
        c = np.array(MATC.get(name, (255, 0, 255)), float)
        img[m, :3] = c * (1 + 0.035 * noise[m, None]); img[m, 3] = 255
    # 면 테두리 살짝 어둡게 (큰 면만)
    a = AB[..., 0]; b = AB[..., 1]; fw = FW[..., 0]; fh = FW[..., 1]
    big = (fw > 0) & (fh > 0)
    ea = np.minimum(a, 1 - a) * np.maximum(fw, 1e-3); eb = np.minimum(b, 1 - b) * np.maximum(fh, 1e-3)
    edge = big & ((ea < 0.08) | (eb < 0.08))
    img[edge, :3] *= 0.86
    return np.clip(img, 0, 255).astype(np.uint8)
if __name__ == '__main__':
    maps = pickle.load(open(sys.argv[1], 'rb'))
    Image.fromarray(paint(maps), 'RGBA').save(sys.argv[2]); print('ok')
