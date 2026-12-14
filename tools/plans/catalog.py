"""배치표 오브젝트 이름 → 실제 오브젝트 놓기 (요구 #205).
놓기 줄: (kind, x0, z0, x1, z1, y, f)  — 사각형 = 오브젝트 바닥 크기 그대로, f = 도면 방향(N0 E1 S2 W3).
kind 가 'B:' 로 시작하면 Pal 블록 한 칸 (방향 있는 블록은 f 사용)."""
import re
UNMAPPED = set()
GRID = {}          # key → {base: rows} (convert 가 채움, 방향 고를 때 씀)

# 이름 → (w, h, d)  정면 = 북쪽일 때 w = x 폭, d = z 깊이
KINDS = {
    # 약국 (기존 + 새것)
    "med_shelf": (1, 3, 1), "drink_cooler": (1, 3, 1), "otc_showcase": (1, 1, 1), "pill_packager": (1, 2, 1),
    "promo_cylinder_yellow": (1, 2, 1), "promo_cylinder_pink": (1, 2, 1), "license_frames": (2, 1, 1), "mintforest_emblem": (2, 2, 1),
    "pharm_water_purifier": (1, 2, 1), "pharm_brochure_rack": (1, 2, 1), "pharm_wait_chair": (1, 1, 1), "pharm_counter": (1, 1, 1),
    "pharm_counter_pos": (1, 1, 1), "pharm_poster_stand": (2, 2, 1), "pharm_gondola_low": (1, 1, 1), "pharm_dispensing_table": (2, 1, 1),
    "pharm_drawer_cabinet": (1, 3, 1), "pharm_recycle_bins": (3, 1, 1),
    # 거실
    "sofa_gray_2": (2, 1, 1), "sofa_gray_3": (3, 1, 1), "sofa_gray_4": (4, 1, 1), "sofa_corner_gray": (1, 1, 1),
    "sofa_beige_3": (3, 1, 1), "sofa_navy_2": (2, 1, 1), "armchair_lounge": (1, 1, 1),
    "coffee_table_2": (2, 1, 1), "coffee_table_3": (3, 1, 1), "sofa_table_2": (2, 1, 1), "low_table_square": (2, 1, 2),
    "low_table_small": (1, 1, 1), "side_table_round": (1, 1, 1), "console_slim": (1, 1, 1),
    "tv_unit_2": (2, 2, 1), "tv_unit_3": (3, 2, 1), "tv_wall_1": (1, 2, 1), "bookcase_tall": (1, 3, 1),
    "plant_tall": (1, 2, 1), "pendant_globe": (1, 1, 1), "chandelier_ring": (1, 1, 1), "ceiling_panel": (1, 1, 1),
    # 주방
    "kitchen_base": (1, 1, 1), "kitchen_sink_unit": (1, 1, 1), "kitchen_cooktop": (1, 1, 1), "kitchen_upper": (1, 2, 1), "kitchen_hood": (1, 2, 1),
    "fridge_single": (1, 3, 1), "fridge_double": (2, 3, 1), "tall_pantry": (1, 3, 1), "island_marble_4": (4, 1, 1), "bar_stool_wood": (1, 1, 1),
    "home_bar": (1, 1, 1), "dining_table_6": (3, 1, 2), "dining_table_long3": (3, 1, 1), "dining_table_2": (2, 1, 1), "dining_table_small": (1, 1, 1),
    "dining_chair_wood": (1, 1, 1), "dining_chair_fabric": (1, 1, 1),
    # 침실
    "bed_double": (2, 1, 2), "bed_queen": (2, 1, 2), "bed_king": (2, 1, 3), "bed_long_double": (2, 1, 3), "bed_single": (1, 1, 2),
    "nightstand_lamp": (1, 1, 1), "wardrobe_tall": (1, 3, 1), "vanity_table": (1, 1, 1), "desk_2": (2, 1, 1), "desk_3": (3, 1, 1), "desk_chair": (1, 1, 1),
    "yo_bedding_2": (2, 1, 2), "bandaji_tall": (1, 2, 1), "storage_cabinet_tall": (1, 3, 1),
    # 욕실 · 다용도
    "toilet_modern": (1, 1, 1), "washbasin_vanity": (1, 1, 1), "bath_mirror": (1, 1, 1), "shower_glass": (1, 3, 1),
    "bathtub_large": (3, 1, 2), "bathtub_compact": (2, 1, 1), "washer_dryer": (1, 2, 1), "washer": (1, 1, 1), "boiler": (1, 2, 1),
    "shoe_cabinet_tall": (1, 2, 1), "storage_rack": (1, 3, 1),
    # 바깥
    "outdoor_chair": (1, 1, 1), "outdoor_table_2": (2, 1, 1), "outdoor_table_square": (2, 1, 2), "sunbed": (1, 1, 2), "sunbed_double": (2, 1, 2),
    "cafe_chair": (1, 1, 1), "cafe_table_round": (1, 1, 1), "bench_wood": (1, 1, 1), "parked_sedan": (2, 2, 4),
    # 정읍 한옥 별채 (20차 그대로 — 이 집에 맞춰 만든 것)
    "bangseok_red": (1, 1, 1), "bangseok_navy": (1, 1, 1), "byeongpung": (3, 2, 1), "seoan_desk": (1, 1, 1), "low_table_long": (1, 1, 2),
    # 새솔빛여고 (23차 새것 + 이 학교 전용으로 만들었던 칠판 · 교탁 · 사물함 · 피아노)
    "school_toilet_stall": (1, 2, 1), "school_washbasin": (1, 2, 1), "snack_drink_fridge": (1, 3, 1), "snack_wall_rack": (1, 2, 1),
    "snack_counter": (1, 1, 1), "snack_counter_pos": (1, 1, 1), "infirmary_bed": (1, 1, 2), "medicine_cabinet_glass": (1, 3, 1),
    "reagent_cabinet": (1, 3, 1), "staff_desk": (2, 1, 1), "principal_desk": (3, 1, 1), "office_chair_mesh": (1, 1, 1), "principal_chair": (1, 1, 1),
    "meeting_table_seg": (1, 1, 1), "meeting_chair": (1, 1, 1), "school_shoe_locker": (1, 2, 1), "lobby_info_desk": (1, 1, 1),
    "steel_file_cabinet": (1, 2, 1), "safe_cabinet": (1, 3, 1), "admin_counter": (1, 1, 1), "serving_counter": (1, 1, 1),
    "cafeteria_table": (1, 1, 1), "cafeteria_stool": (1, 1, 1), "broadcast_console": (1, 1, 1), "mic_desk": (2, 1, 1), "equipment_rack": (1, 3, 1),
    "reception_sofa_3": (3, 1, 1), "reception_table_3": (3, 1, 1), "library_shelf": (1, 3, 1), "library_shelf_double": (1, 3, 1),
    "reading_table_seg": (1, 1, 1), "library_chair": (1, 1, 1), "student_desk": (1, 1, 1), "student_chair": (1, 1, 1), "staff_board": (1, 2, 1),
    "bulletin_board": (1, 2, 1), "instrument_cabinet": (1, 3, 1), "teaching_aid_shelf": (1, 3, 1), "wall_screen": (1, 2, 1), "stage_screen": (1, 3, 1),
    "auditorium_seat": (1, 1, 1), "commons_table": (1, 1, 1), "commons_chair": (1, 1, 1), "pc_desk": (1, 1, 1), "pc_chair": (1, 1, 1),
    "study_carrel": (1, 1, 1), "book_locker": (1, 2, 1), "lab_counter": (1, 1, 1), "lab_sink_counter": (1, 1, 1), "lab_bench": (2, 1, 2), "lab_stool": (1, 1, 1),
    "class_board": (4, 2, 1), "teacher_lectern": (2, 1, 1), "school_locker": (1, 2, 1), "grand_piano": (2, 1, 2),
}
OBJS = []          # convert 가 건물마다 채움 (책상 방향 = 붙은 의자 쪽)

def fp(kind, f):
    """방향 f 일 때 도면 위 바닥 크기 (x, z)"""
    if kind.startswith("B:"): return 1, 1
    w, h, d = KINDS[kind]
    return (w, d) if f in (0, 2, -1) else (d, w)

def free_score(o, f, rows):
    """f 쪽 앞 칸이 빈 바닥인지 (방향 고를 때)"""
    if not rows: return 0
    dx, dz = ((0, -1), (1, 0), (0, 1), (-1, 0))[f]
    s = 0
    for x in range(o["x0"], o["x1"] + 1):
        for z in range(o["z0"], o["z1"] + 1):
            for k in (1, 2):
                xx, zz = x + dx * k, z + dz * k
                if 0 <= zz < len(rows) and 0 <= xx < len(rows[0]) and rows[zz][xx] not in "#gdP ":
                    s += 1
    return s

def tile(kind, o, f=None, y=None, rows=None):
    """사각형을 kind 로 채움 (남는 칸은 가운데 맞춤). f 가 안 맞으면 맞는 쪽으로 돌림."""
    f = o["f"] if f is None else f
    y = o["y0"] if y is None else y
    rx, rz = o["x1"] - o["x0"] + 1, o["z1"] - o["z0"] + 1
    def ok(ff):
        a, b = fp(kind, ff)
        return a <= rx and b <= rz
    if f < 0 or not ok(f):
        cand = [ff for ff in (2, 0, 1, 3) if ok(ff)] or [max(f, 0)]
        if f >= 0 and len(cand) > 1:
            cand.sort(key=lambda ff: (-free_score(o, ff, rows), ff))
        f = cand[0]
    a, b = fp(kind, f)
    nx, nz = max(1, rx // a), max(1, rz // b)
    ox = o["x0"] + (rx - nx * a) // 2; oz = o["z0"] + (rz - nz * b) // 2
    out = []
    for i in range(nx):
        for k in range(nz):
            x0, z0 = ox + i * a, oz + k * b
            out.append((kind, x0, z0, x0 + a - 1, z0 + b - 1, y, f))
    return out

def line_cells(o):
    """사각형을 1칸씩 (긴 쪽 순서)"""
    return [(x, z) for x in range(o["x0"], o["x1"] + 1) for z in range(o["z0"], o["z1"] + 1)]

def snap_wall(o, rows):
    """벽에서 딱 1칸 떨어져 놓인 것 → 그 벽에 붙임 (사용자 확인: 분리수거함이 벽과 한 칸 떨어져 보임)"""
    if not rows: return o
    W, D = len(rows[0]), len(rows)
    def wall(x, z): return not (0 <= x < W and 0 <= z < D) or rows[z][x] in "#gdPm"
    def free(x, z): return 0 <= x < W and 0 <= z < D and rows[z][x] not in "#gdPm "
    xs, zs = range(o["x0"], o["x1"] + 1), range(o["z0"], o["z1"] + 1)
    for dx, dz in ((0, -1), (0, 1), (-1, 0), (1, 0)):
        edge = [(x, o["z0"] if dz < 0 else o["z1"]) for x in xs] if dz else [(o["x0"] if dx < 0 else o["x1"], z) for z in zs]
        if all(free(x + dx, z + dz) and wall(x + 2 * dx, z + 2 * dz) for x, z in edge):
            return dict(o, x0=o["x0"] + dx, x1=o["x1"] + dx, z0=o["z0"] + dz, z1=o["z1"] + dz, f=((0, -1), (1, 0), (0, 1), (-1, 0)).index((-dx, -dz)))
    return o

def one(kind, x, z, y, f): return (kind, x, z, x, z, y, f)

def kitchen(o, upper=True, rows=None):
    """일자 조리대: 칸마다 하부장, 가운데 싱크, 한쪽 끝에서 두 번째 칸 쿡탑(+ 위 후드), 위(y+3) 상부장"""
    cs = line_cells(o); n = len(cs); f = o["f"] if o["f"] >= 0 else 2
    out = []
    sink = n // 2; cook = 1 if n >= 4 else (0 if n == 2 else -1)
    if cook == sink: cook = n - 1 if n > 2 else -1
    for i, (x, z) in enumerate(cs):
        k = "kitchen_sink_unit" if i == sink else "kitchen_cooktop" if i == cook else "kitchen_base"
        out.append(one(k, x, z, o["y0"], f))
        if upper: out.append(one("kitchen_hood" if i == cook else "kitchen_upper", x, z, o["y0"] + 3, f))
    return out

def bath_pair(o, first="toilet_modern"):
    """변기·세면대 (2칸): 한 칸 변기, 한 칸 세면대 + 거울"""
    cs = line_cells(o); f = o["f"] if o["f"] >= 0 else 2
    out = []
    for i, (x, z) in enumerate(cs):
        if (i == 0) == (first == "toilet_modern"): out.append(one("toilet_modern", x, z, o["y0"], f))
        else: out += [one("washbasin_vanity", x, z, o["y0"], f), one("bath_mirror", x, z, o["y0"] + 2, f)]
    return out

def bed(kind, o, rows):
    f = o["f"]
    if o["head"] and f >= 0: f = (f + 2) & 3                                        # 침대 정면 = 발 쪽
    return tile(kind, o, f, rows=rows)

R = []
def rule(pat, fn, keys=None): R.append((re.compile(pat), fn, keys))

def seat_dir(o, pat=r"(의자|소파)"):
    """같은 방에서 이 사각형에 바로 붙은 의자 쪽 방향 (N0 E1 S2 W3), 없으면 -1"""
    for c in OBJS:
        if c is o or c["sec"] != o["sec"] or c["y0"] != o["y0"] or not re.search(pat, c["name"]): continue
        xo = c["x0"] <= o["x1"] and c["x1"] >= o["x0"]; zo = c["z0"] <= o["z1"] and c["z1"] >= o["z0"]
        if xo and c["z1"] == o["z0"] - 1: return 0
        if xo and c["z0"] == o["z1"] + 1: return 2
        if zo and c["x0"] == o["x1"] + 1: return 1
        if zo and c["x1"] == o["x0"] - 1: return 3
    return -1
def faced(o):
    """방향 없는 책상류: 붙은 의자 쪽을 정면으로"""
    if o["f"] >= 0: return o
    return dict(o, f=seat_dir(o))
def seat_side(kind, o, r):
    """깊이 2칸 책상(직원 책상 2×2): 의자 붙은 줄만 책상, 나머지 줄은 비움"""
    f = seat_dir(o)
    if f < 0: return tile(kind, o, rows=r)
    q = dict(o, f=f)
    if f == 1: q.update(x0=o["x1"])
    elif f == 3: q.update(x1=o["x0"])
    elif f == 0: q.update(z1=o["z0"])
    else: q.update(z0=o["z1"])
    return tile(kind, q, rows=r)
def island4(o, r):
    """4인 책상 섬 2×2: 서쪽 줄은 서쪽 의자, 동쪽 줄은 동쪽 의자를 봄 (책상은 세로로 돌린 교직원 책상)"""
    if o["x1"] > o["x0"]:
        return [("staff_desk", o["x0"], o["z0"], o["x0"], o["z1"], o["y0"], 3), ("staff_desk", o["x1"], o["z0"], o["x1"], o["z1"], o["y0"], 1)]
    return [("staff_desk", o["x0"], o["z0"], o["x1"], o["z0"], o["y0"], 0), ("staff_desk", o["x0"], o["z1"], o["x1"], o["z1"], o["y0"], 2)]
def each(kind, o):
    f = o["f"] if o["f"] >= 0 else 0
    return [one(kind, x, z, o["y0"], f) for (x, z) in line_cells(o)]
def blocks(name, o):
    return [("B:" + name, o["x0"], o["z0"], o["x1"], o["z1"], y, 0) for y in range(o["y0"], o["y1"] + 1)]
S_ = {"SCHOOL"}
def _school():
    rule(r"계단식 좌석", lambda o, r: [], S_)                                                    # 계단식 스탠드는 GirlsHigh 가 블록으로 지음
    rule(r"변기 칸", lambda o, r: tile("school_toilet_stall", o, rows=r), S_)
    rule(r"세면대 줄", lambda o, r: tile("school_washbasin", o, rows=r), S_)
    rule(r"음료 냉장고", lambda o, r: tile("snack_drink_fridge", o, rows=r), S_)
    rule(r"벽 진열대", lambda o, r: tile("snack_wall_rack", o, rows=r), S_)
    rule(r"^계산대", lambda o, r: [one("snack_counter_pos" if i == len(line_cells(o)) // 2 else "snack_counter", x, z, o["y0"], o["f"]) for i, (x, z) in enumerate(line_cells(o))], S_)
    rule(r"환자 침대", lambda o, r: bed("infirmary_bed", o, r), S_)
    rule(r"약품장", lambda o, r: tile("medicine_cabinet_glass", o, rows=r), S_)
    rule(r"시약장", lambda o, r: tile("reagent_cabinet", o, rows=r), S_)
    rule(r"4인 책상 섬", lambda o, r: island4(o, r), S_)
    rule(r"직원 책상", lambda o, r: seat_side("staff_desk", o, r), S_)
    rule(r"(보건교사 책상|교사 PC 책상)", lambda o, r: tile("staff_desk", faced(o), rows=r), S_)
    rule(r"집무 책상", lambda o, r: tile("principal_desk", faced(o), rows=r), S_)
    rule(r"집무 의자", lambda o, r: tile("principal_chair", o, rows=r), S_)
    rule(r"(보건교사 의자|운영 의자|직원 의자|^의자 \d+-[동서] \(2석\))", lambda o, r: tile("office_chair_mesh", o, rows=r), S_)
    rule(r"회의 테이블", lambda o, r: each("meeting_table_seg", o), S_)
    rule(r"^의자 \((북|남)쪽 줄\)", lambda o, r: tile("meeting_chair", o, rows=r), S_)
    rule(r"신발장", lambda o, r: tile("school_shoe_locker", o, rows=r), S_)
    rule(r"안내 데스크", lambda o, r: each("lobby_info_desk", dict(o, f=o["f"] if o["f"] >= 0 else 2)), S_)
    rule(r"금고", lambda o, r: tile("safe_cabinet", o, rows=r), S_)
    rule(r"서류장", lambda o, r: tile("steel_file_cabinet", o, rows=r), S_)
    rule(r"배식대", lambda o, r: tile("serving_counter", o, rows=r), S_)
    rule(r"긴 식탁", lambda o, r: each("cafeteria_table", o), S_)
    rule(r"식탁 의자", lambda o, r: tile("cafeteria_stool", o, rows=r), S_)
    rule(r"방송 콘솔", lambda o, r: tile("broadcast_console", o, rows=r), S_)
    rule(r"마이크 책상", lambda o, r: tile("mic_desk", dict(o, f=o["f"] if o["f"] >= 0 else 2), rows=r), S_)
    rule(r"장비 랙", lambda o, r: tile("equipment_rack", o, rows=r), S_)
    rule(r"응접 소파", lambda o, r: tile("reception_sofa_3", o, rows=r), S_)
    rule(r"응접 테이블", lambda o, r: tile("reception_table_3", dict(o, f=1), rows=r), S_)
    rule(r"민원 카운터", lambda o, r: tile("admin_counter", o, rows=r), S_)
    rule(r"(발표 스크린|^스크린)", lambda o, r: tile("wall_screen", o, rows=r), S_)
    rule(r"무대 스크린", lambda o, r: tile("stage_screen", o, rows=r), S_)
    rule(r"^무대", lambda o, r: blocks("SPRUCE_PLANKS", o), S_)
    rule(r"그랜드 피아노", lambda o, r: tile("grand_piano", o, rows=r), S_)
    rule(r"오선 칠판", lambda o, r: tile("staff_board", o, rows=r), S_)
    rule(r"(학생 의자|^의자 줄)", lambda o, r: tile("student_chair", o, rows=r), S_)
    rule(r"악기장", lambda o, r: tile("instrument_cabinet", o, rows=r), S_)
    rule(r"석영 기둥", lambda o, r: blocks("QUARTZ_PILLAR", o), S_)
    rule(r"객석 의자", lambda o, r: tile("auditorium_seat", o, rows=r), S_)
    rule(r"양면 서가", lambda o, r: tile("library_shelf_double", o, rows=r), S_)
    rule(r"벽 서가", lambda o, r: tile("library_shelf", o, rows=r), S_)
    rule(r"열람 테이블", lambda o, r: each("reading_table_seg", o), S_)
    rule(r"열람 의자", lambda o, r: tile("library_chair", o, rows=r), S_)
    rule(r"칠판·전자칠판", lambda o, r: tile("class_board", o, rows=r), S_)
    rule(r"교탁", lambda o, r: tile("teacher_lectern", o, rows=r), S_)
    rule(r"학생 책상", lambda o, r: tile("student_desk", faced(o), rows=r), S_)
    rule(r"책 사물함", lambda o, r: tile("book_locker", o, rows=r), S_)
    rule(r"사물함", lambda o, r: tile("school_locker", o, rows=r), S_)
    rule(r"게시판", lambda o, r: tile("bulletin_board", o, rows=r), S_)
    rule(r"교구 선반", lambda o, r: tile("teaching_aid_shelf", o, rows=r), S_)
    rule(r"원형 테이블", lambda o, r: tile("commons_table", o, rows=r), S_)
    rule(r"^의자 \d+-[동서남북]$", lambda o, r: tile("commons_chair", o, rows=r), S_)
    rule(r"PC 책상", lambda o, r: tile("pc_desk", faced(o), rows=r), S_)
    rule(r"PC 의자", lambda o, r: tile("pc_chair", o, rows=r), S_)
    rule(r"칸막이 책상", lambda o, r: tile("study_carrel", faced(o), rows=r), S_)
    rule(r"개수대·실험 조리대", lambda o, r: [one("lab_sink_counter" if i % 3 == 1 else "lab_counter", x, z, o["y0"], o["f"]) for i, (x, z) in enumerate(line_cells(o))], S_)
    rule(r"^실험대", lambda o, r: tile("lab_bench", dict(o, f=0), rows=r), S_)
    rule(r"실험 의자", lambda o, r: tile("lab_stool", o, rows=r), S_)
_school()

# ---- 약국
rule(r"벽 진열 선반 2", lambda o, r: [p for (x, z) in line_cells(o) for p in
     ([one("pharm_drawer_cabinet", x, z, o["y0"], o["f"])] if x >= 8 else [one("med_shelf", x, z, o["y0"], o["f"])])], {"PHARM"})
rule(r"(벽 진열 선반|동쪽 벽 선반|조제실 약품 선반)", lambda o, r: tile("med_shelf", o, rows=r), {"PHARM"})
rule(r"음료 냉장고", lambda o, r: tile("drink_cooler", o, rows=r), {"PHARM"})
rule(r"정수기", lambda o, r: tile("pharm_water_purifier", o, rows=r))
rule(r"브로셔", lambda o, r: tile("pharm_brochure_rack", o, rows=r))
rule(r"대기 의자", lambda o, r: tile("pharm_wait_chair", o, rows=r))
rule(r"옆 카운터", lambda o, r: tile("otc_showcase", o, rows=r), {"PHARM"})
rule(r"앞 카운터", lambda o, r: [one("pharm_counter_pos" if i == 3 else "pharm_counter", x, z, o["y0"], o["f"]) for i, (x, z) in enumerate(line_cells(o))], {"PHARM"})
rule(r"원통 홍보 진열대 \(노랑", lambda o, r: tile("promo_cylinder_yellow", o, rows=r))
rule(r"원통 홍보 진열대 \(분홍", lambda o, r: tile("promo_cylinder_pink", o, rows=r))
rule(r"분리수거", lambda o, r: (lambda q: tile("pharm_recycle_bins", q, rows=r))(snap_wall(o, r)))
rule(r"포스터대", lambda o, r: tile("pharm_poster_stand", o, rows=r))
rule(r"곤돌라", lambda o, r: tile("pharm_gondola_low", o, rows=r))
rule(r"조제대", lambda o, r: tile("pharm_dispensing_table", o, rows=r))
rule(r"자동조제기", lambda o, r: tile("pill_packager", o, rows=r))
# ---- 주거: 앉는 것
rule(r"ㄷ자 소파", lambda o, r: tile("sofa_corner_gray" if (o["x1"] == o["x0"] and o["z1"] == o["z0"]) else
                                 ("sofa_gray_4" if max(o["x1"] - o["x0"], o["z1"] - o["z0"]) == 3 else "sofa_gray_2"), o, rows=r))
rule(r"가족실 소파", lambda o, r: tile("sofa_gray_4", o, rows=r))
rule(r"3인 소파", lambda o, r: tile("sofa_beige_3" if o.get("key") == "DAMYANG" else
                                ("sofa_gray_4" if max(o["x1"] - o["x0"], o["z1"] - o["z0"]) == 3 else "sofa_gray_3"), o, rows=r))
rule(r"2인 소파", lambda o, r: tile("sofa_navy_2" if o.get("key") in ("ONEROOM", "OFFICETEL") else "sofa_gray_2", o, rows=r))
rule(r"(라운지 체어|1인 소파)", lambda o, r: tile("armchair_lounge", o, rows=r))
rule(r"(아일랜드 스툴|홈바$)", lambda o, r: tile("bar_stool_wood", o, rows=r))
rule(r"(식탁 의자)", lambda o, r: tile("dining_chair_fabric" if o.get("key") == "GIMJE" else "dining_chair_wood", o, rows=r))
rule(r"(야외 의자|테라스 의자|포치 의자)", lambda o, r: tile("outdoor_chair", o, rows=r))
rule(r"포치2 의자", lambda o, r: tile("cafe_chair", o, rows=r))
rule(r"포치2 카페 테이블", lambda o, r: tile("cafe_table_round", o, rows=r))
rule(r"(벤치)", lambda o, r: tile("bench_wood", o, rows=r))
rule(r"(테라스 선베드)", lambda o, r: tile("sunbed_double", o, rows=r))
rule(r"선베드", lambda o, r: tile("sunbed", o, rows=r))
rule(r"서재 의자|책상 의자", lambda o, r: tile("desk_chair", o, rows=r))
# ---- 테이블
rule(r"6인 식탁", lambda o, r: tile("dining_table_6" if o["z1"] > o["z0"] and o["x1"] > o["x0"] else "dining_table_long3", o, rows=r))
rule(r"8인 식탁", lambda o, r: tile("dining_table_long3", o, rows=r))
rule(r"4인 식탁", lambda o, r: tile("dining_table_2", o, rows=r))
rule(r"2인 식탁", lambda o, r: tile("dining_table_small", o, rows=r))
rule(r"(거실 테이블|가족실 테이블)", lambda o, r: tile("coffee_table_3" if max(o["x1"] - o["x0"], o["z1"] - o["z0"]) == 2 else "coffee_table_2", o, rows=r))
rule(r"소파 테이블", lambda o, r: tile("sofa_table_2", o, rows=r))
rule(r"좌식 테이블", lambda o, r: tile("low_table_square" if o["x1"] > o["x0"] and o["z1"] > o["z0"] else "low_table_small", o, rows=r))
rule(r"(사이드 테이블|화장대)", lambda o, r: tile("vanity_table" if "화장대" in o["name"] else "side_table_round", o, rows=r))
rule(r"(야외 테이블|테라스 테이블)", lambda o, r: tile("outdoor_table_square" if o["x1"] > o["x0"] and o["z1"] > o["z0"] else "outdoor_table_2", o, rows=r))
rule(r"아일랜드$", lambda o, r: tile("island_marble_4", o, rows=r))
rule(r"콘솔", lambda o, r: tile("console_slim", o, rows=r))
rule(r"(서재 책상|침실. 책상|^책상)", lambda o, r: tile("desk_3" if max(o["x1"] - o["x0"], o["z1"] - o["z0"]) == 2 else "desk_2", o, rows=r))
rule(r"홈바", lambda o, r: tile("home_bar", o, rows=r))
# ---- 침실
rule(r"킹 침대", lambda o, r: bed("bed_king", o, r))
rule(r"퀸 침대", lambda o, r: bed("bed_queen", o, r))
rule(r"더블 침대", lambda o, r: bed("bed_long_double" if max(o["x1"] - o["x0"], o["z1"] - o["z0"]) == 2 else "bed_double", o, r))
rule(r"침대", lambda o, r: bed("bed_single" if (o["x1"] - o["x0"] + 1) * (o["z1"] - o["z0"] + 1) == 2 else "bed_queen", o, r))
rule(r"협탁", lambda o, r: tile("nightstand_lamp", o, rows=r))
rule(r"옷장", lambda o, r: tile("wardrobe_tall", o, rows=r))
rule(r"수납장", lambda o, r: tile("storage_cabinet_tall", o, rows=r))
rule(r"요\(바닥 침구\)", lambda o, r: bed("yo_bedding_2", o, r))
rule(r"반닫이", lambda o, r: tile("bandaji_tall", o, rows=r))
rule(r"병풍", lambda o, r: tile("byeongpung", o, rows=r))
rule(r"서안", lambda o, r: tile("seoan_desk", o, rows=r))
rule(r"좌탁", lambda o, r: tile("low_table_long", o, rows=r))
rule(r"툇마루 방석", lambda o, r: tile("bangseok_navy", o, rows=r))
rule(r"방석", lambda o, r: tile("bangseok_red", o, rows=r))
# ---- 주방
rule(r"(벽 조리대|공동 조리대|조리대·싱크|ㄱ자 주방 조리대|주방 조리대|보조주방 조리대)",
     lambda o, r: kitchen(o, upper=("상부장" in o["note"] or "벽" in o["name"] or "공동" in o["name"]), rows=r))
rule(r"냉장고·키큰장|보조 냉장고", lambda o, r: tile("fridge_double", o, rows=r))
rule(r"냉장고", lambda o, r: tile("fridge_single", o, rows=r))
rule(r"팬트리 선반|창고 선반", lambda o, r: tile("storage_rack", o, rows=r))
# ---- 욕실 · 다용도
rule(r"변기·세면대|세면대·변기", lambda o, r: bath_pair(o) if (o["x1"] - o["x0"] + o["z1"] - o["z0"]) >= 1 else
     [one("toilet_modern", o["x0"], o["z0"], o["y0"], o["f"] if o["f"] >= 0 else 2)])
rule(r"세면대", lambda o, r: [one("washbasin_vanity", o["x0"], o["z0"], o["y0"], o["f"]), one("bath_mirror", o["x0"], o["z0"], o["y0"] + 2, o["f"])])
rule(r"변기", lambda o, r: tile("toilet_modern", o, rows=r))
rule(r"샤워", lambda o, r: tile("shower_glass", o, rows=r))
rule(r"욕조", lambda o, r: tile("bathtub_large" if (o["x1"] - o["x0"] + 1) * (o["z1"] - o["z0"] + 1) >= 6 else "bathtub_compact", o, rows=r))
rule(r"세탁기·건조기·보일러", lambda o, r: [one("washer_dryer" if i == 0 else "boiler", x, z, o["y0"], o["f"]) for i, (x, z) in enumerate(line_cells(o))]
     if len(line_cells(o)) > 1 else tile("washer_dryer", o, rows=r))
rule(r"세탁기·건조기", lambda o, r: tile("washer_dryer", o, rows=r))
rule(r"세탁기", lambda o, r: tile("washer", o, rows=r))
rule(r"보일러", lambda o, r: tile("boiler", o, rows=r))
rule(r"신발장", lambda o, r: tile("shoe_cabinet_tall", o, rows=r))
rule(r"책장", lambda o, r: tile("bookcase_tall", o, rows=r))
# ---- 거실 기타
rule(r"TV\(벽걸이\)", lambda o, r: tile("tv_wall_1", o, rows=r))
rule(r"TV장", lambda o, r: (lambda n: tile("tv_unit_3" if n % 3 == 0 or n == 5 else "tv_unit_2", o, rows=r))(max(o["x1"] - o["x0"], o["z1"] - o["z0"]) + 1))
rule(r"화분", lambda o, r: tile("plant_tall", o, rows=r))
rule(r"펜던트", lambda o, r: tile("pendant_globe", o, rows=r))
rule(r"샹들리에", lambda o, r: tile("chandelier_ring", o, rows=r))
rule(r"러그", lambda o, r: [("B:CARPET_GRAY_RUG", x, z, x, z, o["y0"], 0) for (x, z) in line_cells(o)])
rule(r"승용차", lambda o, r: tile("parked_sedan", o, rows=r))

def resolve(key, o):
    o = dict(o, key=key)
    rows = GRID.get(key, {}).get(o["y0"])
    for pat, fn, keys in R:
        if keys and key not in keys and not any(k in key for k in keys): continue
        if pat.search(o["name"]):
            return fn(o, rows)
    UNMAPPED.add(f"{key}:{o['name']}")
    return []
