package com.example.encroach.ic;

import com.example.encroach.EncroachMod;
import com.example.encroach.block.prop.MultiPropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 인터체인지 (ULTRA 몰) 새 오브젝트 블록 (12/13 · 구조물 단계 B-1).
 * 목록 · 크기 · 부품 · 빛나는 부품은 assets/encroach/ic/props.txt, 판정 상자는 ic/shapes/<이름>.txt — 둘 다 tools/mobdocs/interchange/ic_register.py 가 만듦.
 *  - 고정 오브젝트: MultiPropBlock (한 칸을 부수면 통째로 사라짐)
 *  - 조립 블록 (kitP > 0): 끝 1칸 + 반복 P칸 + 끝 1칸 모델을 원하는 길이로 이어 붙임 · 칸마다 따로 부서짐 (랙 · 곤돌라 · 벽 선반 · 난간)
 * 시험: /encroach ic place <이름> [길이] · 크리에이티브 탭 '잠식: 인터체인지'
 */
public final class IcBlocks {
    private IcBlocks() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EncroachMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EncroachMod.MOD_ID);

    public static final class Entry {
        public final String key, title, sound; public final int w, h, d, kitP; public final int[] valid; public final Set<Integer> light;
        public DeferredBlock<MultiPropBlock> block; public DeferredItem<BlockItem> item;
        Entry(String[] f) {
            key = f[0]; w = Integer.parseInt(f[1]); h = Integer.parseInt(f[2]); d = Integer.parseInt(f[3]);
            valid = Arrays.stream(f[4].split(",")).filter(s -> !s.isEmpty()).mapToInt(Integer::parseInt).toArray();
            light = new HashSet<>(); for (String s : f[5].split(",")) if (!s.isEmpty()) light.add(Integer.parseInt(s));
            kitP = Integer.parseInt(f[6]); sound = f[7]; title = f[9];
        }
        public boolean kit() { return kitP > 0; }
    }
    public static final List<Entry> ALL = new ArrayList<>();
    public static final Map<String, Entry> BY_KEY = new HashMap<>();

    private static SoundType sound(String s) {
        return switch (s) { case "WOOL" -> SoundType.WOOL; case "WOOD" -> SoundType.WOOD; case "STONE" -> SoundType.STONE; case "SLIME_BLOCK" -> SoundType.SLIME_BLOCK; default -> SoundType.METAL; };
    }
    static double[][][] shapes(String key, int n) {
        double[][][] out = new double[Math.max(2, n)][][];
        for (int i = 0; i < out.length; i++) out[i] = new double[0][];
        try (InputStream in = IcBlocks.class.getResourceAsStream("/assets/encroach/ic/shapes/" + key + ".txt")) {
            if (in == null) return out;
            String[] parts = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim().split("\\|", -1);
            for (int i = 0; i < parts.length && i < out.length; i++) {
                if (parts[i].isEmpty()) continue;
                String[] bx = parts[i].split(";");
                double[][] b = new double[bx.length][6];
                for (int k = 0; k < bx.length; k++) { String[] v = bx[k].split(","); for (int q = 0; q < 6; q++) b[k][q] = Double.parseDouble(v[q]); }
                out[i] = b;
            }
        } catch (Exception e) { System.err.println("[ic] 판정 상자 읽기 실패 " + key + ": " + e); }
        return out;
    }

    static {
        try (InputStream in = IcBlocks.class.getResourceAsStream("/assets/encroach/ic/props.txt")) {
            if (in != null) {
                BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                for (String line; (line = r.readLine()) != null; ) {
                    if (line.isBlank() || line.startsWith("#")) continue;
                    Entry e = new Entry(line.split("\\|", -1));
                    ALL.add(e); BY_KEY.put(e.key, e);
                }
            }
        } catch (Exception ex) { System.err.println("[ic] props.txt 읽기 실패: " + ex); }
        for (Entry e : ALL) {
            final Entry en = e;
            e.block = BLOCKS.register(e.key, () -> {
                BlockBehaviour.Properties p = BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F).sound(sound(en.sound))
                        .noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK).isViewBlocking((s, l, pos) -> false).isSuffocating((s, l, pos) -> false);
                if (!en.light.isEmpty()) p = p.lightLevel(s -> {
                    for (Property<?> pr : s.getProperties()) if (pr.getName().equals("part")) return en.light.contains((Integer) s.getValue(pr)) ? 10 : 0;
                    return 0;
                });
                MultiPropBlock b = new MultiPropBlock(p, en.w, en.h, en.d, shapes(en.key, en.w * en.h * en.d), en.valid);
                b.group = !en.kit();
                return b;
            });
            e.item = ITEMS.registerSimpleBlockItem(e.block);
        }
    }

    /** 철 블록 대신 쓰는 오리지널 블록 (12/13 · 세계관 규칙: 건물에 광물 블록 금지) — 강도 · 폭발 저항 · 도구 조건은 철 블록과 같음, 부숴도 아무것도 안 나옴 */
    private static net.minecraft.world.level.block.Block steelLike(MapColor c) {
        return new net.minecraft.world.level.block.Block(BlockBehaviour.Properties.of().mapColor(c).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noLootTable());
    }
    public static final DeferredBlock<net.minecraft.world.level.block.Block> ROLLED_SHUTTER_STEEL = BLOCKS.register("rolled_shutter_steel", () -> steelLike(MapColor.METAL));   // 내린 철제 셔터
    public static final DeferredBlock<net.minecraft.world.level.block.Block> STEEL_TRIM_DARK = BLOCKS.register("steel_trim_dark", () -> steelLike(MapColor.COLOR_GRAY));    // 짙은 철제 문틀 · 띠
    public static final DeferredBlock<IcLightBlock> CEILING_LIGHT = BLOCKS.register("ic_ceiling_light", () -> new IcLightBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(1.0F).sound(SoundType.GLASS).noOcclusion().noLootTable().lightLevel(st -> st.getValue(IcLightBlock.LIT) ? 15 : 0)));   // 천장 조명 (B-5)
    public static final DeferredItem<BlockItem> CEILING_LIGHT_ITEM = ITEMS.registerSimpleBlockItem(CEILING_LIGHT);
    public static final DeferredItem<BlockItem> ROLLED_SHUTTER_STEEL_ITEM = ITEMS.registerSimpleBlockItem(ROLLED_SHUTTER_STEEL);
    public static final DeferredItem<BlockItem> STEEL_TRIM_DARK_ITEM = ITEMS.registerSimpleBlockItem(STEEL_TRIM_DARK);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("interchange", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.interchange")).withTabsBefore(com.example.encroach.item.ModItems.TAB_BUILDING.getKey())
            .icon(() -> BY_KEY.containsKey("ic_gold_tree") ? new ItemStack(BY_KEY.get("ic_gold_tree").item.get()) : new ItemStack(net.minecraft.world.item.Items.GOLD_BLOCK))
            .displayItems((params, out) -> { for (Entry e : ALL) out.accept(e.item.get()); out.accept(ROLLED_SHUTTER_STEEL_ITEM.get()); out.accept(STEEL_TRIM_DARK_ITEM.get()); out.accept(CEILING_LIGHT_ITEM.get()); })
            .build());

    public static void init(IEventBus modBus) { BLOCKS.register(modBus); ITEMS.register(modBus); TABS.register(modBus); }

    // ------------------------------------------------------------------ 놓기
    /** 모델 칸 (a = 길이 축, j = 높이, k = 깊이) → 세계 위치 (MultiPropBlock.posOf 와 같은 돌림) */
    public static BlockPos at(BlockPos origin, Direction f, int a, int j, int k) {
        return switch (f) {
            case EAST -> origin.offset(-k, j, a);
            case SOUTH -> origin.offset(-a, j, -k);
            case WEST -> origin.offset(k, j, -a);
            default -> origin.offset(a, j, k);
        };
    }
    /** 조립 블록: 길이 n 칸 → 모델 칸 번호 (끝A · 반복 · 끝B) */
    public static int[] kitSequence(int P, int n) {
        if (n <= 1) return new int[]{0};
        int[] s = new int[n]; s[0] = 0; s[n - 1] = P + 1;
        for (int i = 1; i < n - 1; i++) s[i] = 1 + ((i - 1) % P);
        return s;
    }
    /**
     * 오브젝트 놓기 — origin = 모델 칸 (0,0,0) 의 세계 자리 · face = 앞이 바라보는 쪽 · length = 조립 블록 길이 (고정 오브젝트는 무시).
     * 자리에 무엇이 있든 덮어씀 (구조물 생성용). 놓은 칸 수를 돌려줌.
     */
    public static int place(Level l, BlockPos origin, Direction face, Entry e, int length) {
        int[] n = {0};
        cells(origin, face, e, length, (p, st) -> { l.setBlock(p, st, 2); n[0]++; });
        return n[0];
    }
    /** 오브젝트가 차지하는 칸마다 (세계 자리, 블록 상태) — 놓기 · 월드 생성(v10 미리 놓기) 둘 다 씀 */
    public static void cells(BlockPos origin, Direction face, Entry e, int length, java.util.function.BiConsumer<BlockPos, BlockState> out) {
        MultiPropBlock b = e.block.get();
        BlockState base = b.defaultBlockState().setValue(MultiPropBlock.FACING, face);
        if (!e.kit()) {
            for (int idx : e.valid) out.accept(b.posOf(origin, face, idx), base.setValue(b.part(), idx));
            return;
        }
        Set<Integer> valid = new HashSet<>(); for (int v : e.valid) valid.add(v);
        int[] seq = kitSequence(e.kitP, Math.max(1, length));
        for (int a = 0; a < seq.length; a++)
            for (int j = 0; j < e.h; j++)
                for (int k = 0; k < e.d; k++) {
                    int idx = seq[a] + e.w * (j + e.h * k);
                    if (!valid.contains(idx)) continue;
                    out.accept(at(origin, face, a, j, k), base.setValue(b.part(), idx));
                }
    }
}
