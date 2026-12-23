"""blocks.json → BuildBlocks.java + 블록 상태·모델·아이템 모델·전리품표·언어·도구 태그"""
import json, os
HERE = os.path.dirname(os.path.abspath(__file__))
R = "/home/claude/encroach/src/main/resources"
J = "/home/claude/encroach/src/main/java/com/example/encroach/block/build"
A = f"{R}/assets/encroach"
B = json.load(open(f"{HERE}/blocks.json"))

PROPS = {
    "stone": "BlockBehaviour.Properties.of().mapColor(MapColor.{c}).strength(1.8F, 6.0F).sound(SoundType.STONE)",
    "metal": "BlockBehaviour.Properties.of().mapColor(MapColor.{c}).strength(3.0F, 6.0F).sound(SoundType.METAL)",
    "wood": "BlockBehaviour.Properties.of().mapColor(MapColor.{c}).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()",
    "cloth": "BlockBehaviour.Properties.of().mapColor(MapColor.{c}).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()",
    "glass": "BlockBehaviour.Properties.of().mapColor(MapColor.{c}).strength(0.6F).sound(SoundType.GLASS).noOcclusion().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)",
}
lines = []
for name, ko, en, kind, mc in B:
    cls = "TransparentBlock" if kind == "glass" else "Block"
    lines.append(f'    public static final DeferredBlock<{cls}> {name.upper()} = reg("{name}", () -> new {cls}({PROPS[kind].format(c=mc)}));')
os.makedirs(J, exist_ok=True)
open(f"{J}/BuildBlocks.java", "w").write(f"""package com.example.encroach.block.build;

import com.example.encroach.block.prop.Props;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** 자동 생성 (tools/tex/gen_java.py): 건물용 오리지날 블록 {len(B)}종 (외벽·커튼월·실내 바닥·벽·지붕). 텍스처 32×32 + LabPBR */
public final class BuildBlocks {{
    private BuildBlocks() {{}}
    public static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();
    static <T extends Block> DeferredBlock<T> reg(String name, Supplier<T> sup) {{
        DeferredBlock<T> b = Props.BLOCKS.register(name, sup);
        ITEMS.add(Props.ITEMS.registerSimpleBlockItem(name, b));
        return b;
    }}
    /** Props 가 레지스터에 올리기 전에 이 클래스를 불러 등록을 끝내게 함 */
    public static void init() {{}}

{chr(10).join(lines)}
}}
""")

for name, ko, en, kind, mc in B:
    json.dump({"variants": {"": {"model": f"encroach:block/build/{name}"}}}, open(f"{A}/blockstates/{name}.json", "w"), indent=1)
    os.makedirs(f"{A}/models/block/build", exist_ok=True)
    if name == "limestone_trim":
        m = {"parent": "minecraft:block/cube_column", "textures": {"end": "encroach:block/build/limestone", "side": "encroach:block/build/limestone_trim"}}
    elif name == "white_stone_column":
        m = {"parent": "minecraft:block/cube_column", "textures": {"end": "encroach:block/build/white_stone_smooth", "side": "encroach:block/build/white_stone_column"}}
    else:
        m = {"parent": "minecraft:block/cube_all", "textures": {"all": f"encroach:block/build/{name}"}}
    if kind == "glass": m["render_type"] = "minecraft:translucent"
    json.dump(m, open(f"{A}/models/block/build/{name}.json", "w"), indent=1)
    json.dump({"parent": f"encroach:block/build/{name}"}, open(f"{A}/models/item/{name}.json", "w"), indent=1)
    json.dump({"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"encroach:{name}"}],
               "conditions": [{"condition": "minecraft:survives_explosion"}]}]},
              open(f"{R}/data/encroach/loot_table/blocks/{name}.json", "w"), indent=1)

for lang, idx in (("ko_kr", 1), ("en_us", 2)):
    p = f"{A}/lang/{lang}.json"; d = json.load(open(p))
    for b in B: d[f"block.encroach.{b[0]}"] = b[idx]
    d["itemGroup.encroach.building"] = "잠식: 건물 블록" if lang == "ko_kr" else "Encroach: Building Blocks"
    json.dump(d, open(p, "w"), ensure_ascii=False, indent=2)

for tool, kinds in (("pickaxe", ("stone", "metal")), ("axe", ("wood",))):
    p = f"{R}/data/minecraft/tags/block/mineable/{tool}.json"
    d = json.load(open(p)) if os.path.exists(p) else {"replace": False, "values": []}
    for b in B:
        v = f"encroach:{b[0]}"
        if b[3] in kinds and v not in d["values"]: d["values"].append(v)
    json.dump(d, open(p, "w"), indent=2)
print("ok", len(B))
