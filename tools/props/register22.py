"""specs21 오브젝트를 Java(Pal·Props2·Obj)에 등록 (한 번만, 표시: // v4-22)."""
import sys, re
sys.path.insert(0, "/home/claude/encroach/tools/props")
from specs22 import ALL22 as ALL12
J = "/home/claude/encroach/src/main/java/com/example/encroach"
PAL, PROPS, OBJ = f"{J}/world/city/Pal.java", f"{J}/block/prop/Props2.java", f"{J}/world/geo/Obj.java"
pal, props, obj = open(PAL).read(), open(PROPS).read(), open(OBJ).read()
P, R, O = [], [], []
from removed import REMOVED; ALL12 = [a for a in ALL12 if a[0] not in REMOVED]          # 요구 #145: 지운 오브젝트는 다시 만들지 않음
for name, boxes, size, render, ko, en, cat in ALL12:
    U = name.upper(); w, h, d = size; n = w * h * d
    if re.search(rf"\b{U}\s*=", pal): continue
    P.append(f'    public static final short[] {U} = multi("{name}", {n}, 0xd8d8d0);')
    snd = 'METAL' if cat == 'sign' or name in ('fridge_single', 'fridge_double', 'washer', 'washer_dryer', 'boiler', 'storage_rack', 'sedan', 'kitchen_hood') else 'WOOD'
    lt = '.lightLevel(s -> 15)' if name in ('ceiling_panel', 'pendant_globe', 'chandelier_ring', 'bath_mirror') else ''
    R.append(f'    public static final DeferredBlock<MultiPropBlock> {U} = reg("{name}", "{cat}", () -> new MultiPropBlock(props(MapColor.SNOW, SoundType.{snd}, 1.5F){lt}, {w}, {h}, {d}, PropShapes13.{U}, PropShapes13.{U}_PARTS));')
    O.append(f'    public static final Kind {U} = k(Pal.{U}, {w}, {h}, {d}, PropShapes13.{U}_PARTS);')
if P:
    i = pal.rindex("    private static short[] multi(")
    pal = pal[:i] + "    // v4-22: 확장판 가구 · 약국 집기 (요구 #205)\n" + "\n".join(P) + "\n" + pal[i:]
    i = props.rstrip().rindex("}")
    props = props[:i] + "    // v4-22: 확장판 가구 · 약국 집기 (요구 #205)\n" + "\n".join(R) + "\n" + props[i:]
    i = obj.index("    public static final Kind[] GAS_PYLON")
    obj = obj[:i] + "    // v4-22\n" + "\n".join(O) + "\n" + obj[i:]
    open(PAL, "w").write(pal); open(PROPS, "w").write(props); open(OBJ, "w").write(obj)
print(len(P), "registered")
