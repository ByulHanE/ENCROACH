"""specs8 오브젝트를 Java(Pal·Props2·Obj)에 등록 (한 번만, 표시: // v3-8)."""
import sys, re
sys.path.insert(0, "/home/claude/encroach/tools/props")
from specs11 import ALL11 as ALL8
J = "/home/claude/encroach/src/main/java/com/example/encroach"
PAL, PROPS, OBJ = f"{J}/world/city/Pal.java", f"{J}/block/prop/Props2.java", f"{J}/world/geo/Obj.java"
# 이름 → (MapColor, Sound, 경도, 빛)
STYLE = {"order_kiosk": ("SNOW", "METAL", 2.0, "MultiPropBlock.lightAt(1, 5)"), "reception_desk": ("WOOD", "WOOD", 2.0, "MultiPropBlock.lightAt(0, 4)"), "forklift": ("COLOR_YELLOW", "METAL", 4.0, None), "pallet_rack": ("COLOR_BLUE", "METAL", 3.0, None), "control_cabinet": ("METAL", "METAL", 3.0, "MultiPropBlock.lightAt(1, 4)"), "pallet_boxes": ("WOOD", "WOOD", 1.5, None), "pallet_stack": ("WOOD", "WOOD", 1.5, None), "shipping_container": ("COLOR_RED", "METAL", 4.0, None), "mast_head": ("METAL", "METAL", 3.0, "s -> 15"), "mast_pole": ("METAL", "METAL", 3.0, None), "mast_base": ("STONE", "STONE", 3.0, None), "gas_pump": ("COLOR_RED", "METAL", 3.0, "MultiPropBlock.lightAt(1, 6)"), "air_station": ("COLOR_RED", "METAL", 3.0, None),
         "propane_cage": ("METAL", "METAL", 3.0, None), "ice_chest": ("SNOW", "METAL", 2.0, None), "auto_door": ("METAL", "GLASS", 2.0, None),
         "store_awning": ("COLOR_GREEN", "WOOL", 1.0, None), "patio_set": ("COLOR_GREEN", "WOOD", 1.0, None), "mall_canopy": ("METAL", "METAL", 3.0, "s -> 9"),
         "mall_railing": ("METAL", "GLASS", 2.0, None), "planter_box": ("STONE", "STONE", 1.5, None), "menu_board": ("COLOR_BLACK", "WOOD", 1.0, "s -> 5"),
         "tv_wall": ("COLOR_BLACK", "METAL", 2.0, "MultiPropBlock.lightAt(1, 6)"), "kitchen_pass": ("METAL", "METAL", 2.0, "MultiPropBlock.lightAt(1, 7)")}
pal, props, obj = open(PAL).read(), open(PROPS).read(), open(OBJ).read()
P, R, O = [], [], []
from removed import REMOVED; ALL8 = [a for a in ALL8 if a[0] not in REMOVED]          # 요구 #145: 지운 오브젝트는 다시 만들지 않음
for name, boxes, size, render, ko, en, cat in ALL8:
    U = name.upper(); w, h, d = size; n = w * h * d
    mc, snd, hard, light = STYLE.get(name, ("COLOR_LIGHT_GRAY" if not name.startswith("mall_sign") else "SNOW", "WOOD" if any(k in name for k in ("book", "shelf", "table", "counter", "wall", "room")) else "METAL", 2.0, None))
    if name.startswith("mall_sign"): light = "s -> 8"
    lt = f".lightLevel({light})" if light else ""
    if re.search(rf"\b{U}\s*=", pal): continue
    if n == 1:
        P.append(f'    public static final short[] {U} = prop("{name}", "", 0xd8d8d0);')
        R.append(f'    public static final DeferredBlock<PropBlock> {U} = reg("{name}", "{cat}", () -> new PropBlock(props(MapColor.{mc}, SoundType.{snd}, {hard}F){lt}, PropShapes2.{U}));')
    else:
        P.append(f'    public static final short[] {U} = multi("{name}", {n}, 0xd8d8d0);')
        R.append(f'    public static final DeferredBlock<MultiPropBlock> {U} = reg("{name}", "{cat}", () -> new MultiPropBlock(props(MapColor.{mc}, SoundType.{snd}, {hard}F){lt}, {w}, {h}, {d}, PropShapes2.{U}, PropShapes2.{U}_PARTS));')
        O.append(f'    public static final Kind {U} = k(Pal.{U}, {w}, {h}, {d}, PropShapes2.{U}_PARTS);')
if P:
    i = pal.rindex("    private static short[] multi(")
    pal = pal[:i] + "    // v3-11: 화분·키오스크·옷가게·로비\n" + "\n".join(P) + "\n" + pal[i:]
    i = props.rstrip().rindex("}")
    props = props[:i] + "    // v3-11: 화분·키오스크·옷가게·로비\n" + "\n".join(R) + "\n" + props[i:]
    i = obj.index("    public static final Kind[] GAS_PYLON")
    obj = obj[:i] + "    // v3-11\n" + "\n".join(O) + "\n" + obj[i:]
    open(PAL, "w").write(pal); open(PROPS, "w").write(props); open(OBJ, "w").write(obj)
print(len(P), "registered")
