"""v4 (요구 #133): 광물 블록 대신 쓰는 오리지날 블록 중 모양이 특별한 것 — 반 블록·계단·배터리 뱅크(신호)
→ BuildShapes.java + 블록 상태·모델·아이템 모델·전리품표·언어·곡괭이 태그"""
import json, os
R = "/home/claude/encroach/src/main/resources"
J = "/home/claude/encroach/src/main/java/com/example/encroach/block/build"
A = f"{R}/assets/encroach"
SLABS = [("white_stone_smooth_slab", "white_stone_smooth", "매끈한 백색 석재 반 블록", "Smooth White Stone Slab", "QUARTZ", "STONE"),
         ("patina_sheet_slab", "patina_sheet", "녹청 금속 지붕판 반 블록", "Patina Roof Sheet Slab", "COLOR_CYAN", "METAL"),
         # 도로 반 칸 오르막 (옛 광택 흑암 반 블록은 보랏빛이라 길과 색이 달라 턱처럼 보였음)
         ("asphalt_slab", "minecraft:black_concrete", "아스팔트 반 블록", "Asphalt Slab", "COLOR_BLACK", "STONE"),
         ("road_line_yellow_slab", "minecraft:yellow_concrete", "노란 차선 반 블록", "Yellow Road Line Slab", "COLOR_YELLOW", "STONE"),
         ("road_line_white_slab", "minecraft:white_concrete", "흰 차선 반 블록", "White Road Line Slab", "SNOW", "STONE")]
STAIRS = [("white_stone_smooth_stairs", "white_stone_smooth", "매끈한 백색 석재 계단", "Smooth White Stone Stairs", "QUARTZ")]
OTHER = [("battery_bank", "배터리 뱅크", "Battery Bank")]

def props(mc, snd): return f"BlockBehaviour.Properties.of().mapColor(MapColor.{mc}).strength({'3.0F' if snd == 'METAL' else '1.8F'}, 6.0F).sound(SoundType.{snd})"
L = []
for n, base, ko, en, mc, snd in SLABS:
    L.append(f'    public static final DeferredBlock<SlabBlock> {n.upper()} = reg("{n}", () -> new SlabBlock({props(mc, snd)}));')
for n, base, ko, en, mc in STAIRS:
    L.append(f'    public static final DeferredBlock<StairBlock> {n.upper()} = reg("{n}", () -> new StairBlock(BuildBlocks.{base.upper()}.get().defaultBlockState(), {props(mc, "STONE")}));')
L.append('    public static final DeferredBlock<BatteryBlock> BATTERY_BANK = reg("battery_bank", () -> new BatteryBlock(' + props("COLOR_GRAY", "METAL") + '));')
open(f"{J}/BuildShapes.java", "w").write("""package com.example.encroach.block.build;

import com.example.encroach.block.prop.Props;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.function.Supplier;

/** 자동 생성 (tools/tex/gen_shapes.py): v4 광물 블록 대신 쓰는 오리지날 블록 중 반 블록·계단·배터리 뱅크 (요구 #133) */
public final class BuildShapes {
    private BuildShapes() {}
    static <T extends Block> DeferredBlock<T> reg(String name, Supplier<T> sup) {
        DeferredBlock<T> b = Props.BLOCKS.register(name, sup);
        BuildBlocks.ITEMS.add(Props.ITEMS.registerSimpleBlockItem(name, b));
        return b;
    }
    public static void init() {}

""" + "\n".join(L) + """

    /** 배터리 뱅크: 옛 레드스톤 블록 자리 — 둘레에 신호 15 (대피소 비상등 등) */
    public static final class BatteryBlock extends Block {
        public BatteryBlock(BlockBehaviour.Properties p) { super(p); }
        @Override public boolean isSignalSource(net.minecraft.world.level.block.state.BlockState s) { return true; }
        @Override public int getSignal(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter l, net.minecraft.core.BlockPos p, net.minecraft.core.Direction d) { return 15; }
    }
}
""")

def jd(o, p): os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, "w"), indent=1)
def tex(b): return f"minecraft:block/{b.split(':')[1]}" if b.startswith("minecraft:") else f"encroach:block/build/{b}"
def full(b): return f"minecraft:block/{b.split(':')[1]}" if b.startswith("minecraft:") else f"encroach:block/build/{b}"
def drop(n, slab=False):
    e = {"type": "minecraft:item", "name": f"encroach:{n}"}
    if slab: e["functions"] = [{"function": "minecraft:set_count", "count": 2, "conditions": [{"condition": "minecraft:block_state_property", "block": f"encroach:{n}", "properties": {"type": "double"}}]}, {"function": "minecraft:explosion_decay"}]
    jd({"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [e], "conditions": [] if slab else [{"condition": "minecraft:survives_explosion"}]}]}, f"{R}/data/encroach/loot_table/blocks/{n}.json")

for n, base, *_ in SLABS:
    t = tex(base); m = f"encroach:block/build/{n}"
    jd({"parent": "minecraft:block/slab", "textures": {"bottom": t, "top": t, "side": t}}, f"{A}/models/block/build/{n}.json")
    jd({"parent": "minecraft:block/slab_top", "textures": {"bottom": t, "top": t, "side": t}}, f"{A}/models/block/build/{n}_top.json")
    jd({"variants": {"type=bottom": {"model": m}, "type=top": {"model": m + "_top"}, "type=double": {"model": full(base)}}}, f"{A}/blockstates/{n}.json")
    jd({"parent": m}, f"{A}/models/item/{n}.json"); drop(n, True)

for n, base, *_ in STAIRS:
    t = tex(base); m = f"encroach:block/build/{n}"
    for suf, par in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        jd({"parent": f"minecraft:block/{par}", "textures": {"bottom": t, "top": t, "side": t}}, f"{A}/models/block/build/{n}{suf}.json")
    V = {}
    ROTY = {"east": 0, "south": 90, "west": 180, "north": 270}
    for f in ("east", "north", "south", "west"):
        for half in ("bottom", "top"):
            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                mod = m + ("" if shape == "straight" else "_inner" if shape.startswith("inner") else "_outer")
                y = ROTY[f]
                if half == "bottom":
                    if shape in ("inner_left", "outer_left"): y -= 90
                else:
                    if shape in ("inner_right", "outer_right"): y += 90
                y %= 360
                v = {"model": mod}
                if half == "top": v["x"] = 180
                if y: v["y"] = y
                if half == "top" or y: v["uvlock"] = True
                V[f"facing={f},half={half},shape={shape}"] = v
    jd({"variants": V}, f"{A}/blockstates/{n}.json")
    jd({"parent": m}, f"{A}/models/item/{n}.json"); drop(n)

jd({"parent": "minecraft:block/cube_all", "textures": {"all": tex("battery_bank")}}, f"{A}/models/block/build/battery_bank.json")
jd({"variants": {"": {"model": "encroach:block/build/battery_bank"}}}, f"{A}/blockstates/battery_bank.json")
jd({"parent": "encroach:block/build/battery_bank"}, f"{A}/models/item/battery_bank.json"); drop("battery_bank")

names = [(s[0], s[2], s[3]) for s in SLABS] + [(s[0], s[2], s[3]) for s in STAIRS] + OTHER
for lang, i in (("ko_kr", 1), ("en_us", 2)):
    p = f"{A}/lang/{lang}.json"; d = json.load(open(p))
    for b in names: d[f"block.encroach.{b[0]}"] = b[i]
    json.dump(d, open(p, "w"), ensure_ascii=False, indent=2)
p = f"{R}/data/minecraft/tags/block/mineable/pickaxe.json"; d = json.load(open(p))
for b in names:
    if f"encroach:{b[0]}" not in d["values"]: d["values"].append(f"encroach:{b[0]}")
json.dump(d, open(p, "w"), indent=2)
for tag, lst in (("slabs", [s[0] for s in SLABS]), ("stairs", [s[0] for s in STAIRS])):
    p = f"{R}/data/minecraft/tags/block/{tag}.json"
    d = json.load(open(p)) if os.path.exists(p) else {"replace": False, "values": []}
    for n in lst:
        if f"encroach:{n}" not in d["values"]: d["values"].append(f"encroach:{n}")
    jd(d, p)
print("ok shapes", len(names))
