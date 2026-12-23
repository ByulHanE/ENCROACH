import sys, math, numpy as np
sys.path.insert(0, "/home/claude/tools/injector"); sys.path.insert(0, ".")
import raster
from PIL import Image
R = "/home/claude/encroach/src/main/resources/assets/encroach/models"
ROTY = {"north": 0, "east": 90, "south": 180, "west": 270}
def placed(model, x, y, z, facing="north"):
    q, _ = raster.load_model(f"{R}/block/prop/{model}.json")
    a = math.radians(ROTY[facing]); c, s = math.cos(a), math.sin(a)
    out = []
    for V, UV, img, sh in q:
        P = V - [0.5, 0, 0.5]
        # 블록스테이트 y 회전 = 위에서 볼 때 시계 방향: (x,z) → (-z, x) (중심 기준)
        Pr = np.stack([P[:, 0] * c - P[:, 2] * s, P[:, 1], P[:, 0] * s + P[:, 2] * c], 1)
        out.append((Pr + [0.5 + x, y, 0.5 + z], UV, img, sh))
    return out
def slab(x0, y0, z0, x1, y1, z1, col): return raster.box_quads((x0, y0, z0), (x1, y1, z1), col, scale=1.0)
def mat4(yaw, pitch, dist, cx, cy, cz):
    def T(x, y, z): m = np.eye(4); m[:3, 3] = (x, y, z); return m
    cy_, sy = math.cos(yaw), math.sin(yaw); cp, sp = math.cos(pitch), math.sin(pitch)
    RY = np.array([[cy_, 0, sy, 0], [0, 1, 0, 0], [-sy, 0, cy_, 0], [0, 0, 0, 1]])
    RX = np.array([[1, 0, 0, 0], [0, cp, -sp, 0], [0, sp, cp, 0], [0, 0, 0, 1]])
    return np.diag([-1.0, 1, 1, 1]) @ T(0, 0, -dist) @ RX @ RY @ T(-cx, -cy, -cz)
def render(scene, M, out):
    c = raster.Canvas((40, 42, 48), (40, 42, 48))
    for item in scene: c.draw(item, M, mc=True)
    c.image().transpose(Image.FLIP_LEFT_RIGHT).save(out)

# 아파트 부엌·거실
A = [slab(0, -0.1, 0, 7, 0, 5, (150, 120, 84)), slab(-0.1, 0, 0, 0, 3, 5, (206, 184, 170)), slab(0, 0, 5, 7, 3, 5.1, (206, 184, 170))]
A += [placed("fridge_lower", 0, 0, 4, "north"), placed("fridge_upper", 0, 1, 4, "north"), placed("stove", 1, 0, 4, "north"),
      placed("medicine_cabinet", 2, 1, 4, "north"), placed("crt_tv", 5, 0, 4, "north"), placed("trash_bags", 3, 0, 4, "north"),
      placed("ceiling_light_lit", 3, 2, 2), placed("water_cooler_lower", 0, 0, 1, "east"), placed("water_cooler_upper", 0, 1, 1, "east"),
      placed("fire_extinguisher", 6, 0, 1, "west")]
render(A, mat4(math.radians(-150), math.radians(24), 8.5, 3.5, 0.9, 2.5), "/tmp/dio_home.png")
# 사무실·연구소
B = [slab(0, -0.1, 0, 8, 0, 5, (110, 112, 116)), slab(-0.1, 0, 0, 0, 3, 5, (176, 178, 176)), slab(0, 0, 5, 8, 3, 5.1, (176, 178, 176))]
B += [placed("computer", 1, 0, 2, "south"), placed("office_chair", 1, 0, 1, "north"), placed("filing_cabinet", 0, 0, 4, "north"),
      placed("vending_machine_lower", 2, 0, 4, "north"), placed("vending_machine_upper", 2, 1, 4, "north"),
      placed("culture_vat_lower", 5, 0, 4, "north"), placed("culture_vat_upper", 5, 1, 4, "north"),
      placed("centrifuge", 6, 0, 2, "north"), placed("microscope", 4, 0, 2, "north"), placed("biohazard_bin", 7, 0, 4, "north"),
      placed("exit_sign", 3, 2, 2, "west"), placed("metal_shelf", 3, 0, 4, "north"), placed("oil_drum", 7, 0, 1), placed("tool_chest", 6, 0, 4, "north")]
render(B, mat4(math.radians(-150), math.radians(24), 9.5, 4.0, 0.9, 2.5), "/tmp/dio_work.png")
print("ok")
