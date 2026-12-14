package com.example.encroach.water;

import com.example.encroach.farming.PurifiedWater;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 유한한 물 (12/10 · 70) — 물 · 정수된 물은 양(1~8칸 높이 = 8 이 가득)이 정해져 있고 새로 생기지 않음.
 *  ① 바로 아래가 비었으면(또는 덜 찼으면) 아래로 흘러내림.
 *  ② 아래가 막히면 옆으로: 낭떠러지(옆 칸 아래가 빔)로 먼저 쏟아지고, 옆 칸과 2 이상 차이 나면 반씩 나눠 수면을 맞춤.
 *  ③ 바다 · 강 · 늪(해수면 아래, 하늘빛이 닿는 곳)의 덜 찬 물은 천천히 다시 차오름 → 퍼 가도 주변 수면 높이로 돌아옴. 비 맞는 덜 찬 물도 천천히 참.
 *  ④ 1칸짜리 웅덩이는 가끔 마름(오버월드) · 네더에선 바로 증발.
 *  ⑤ 무한 물(원천 두 개 사이 새 원천)은 없음 — 바닐라 퍼짐(FlowingFluid.tick)을 이 규칙으로 바꿈 (mixin.FlowingFluidMixin).
 *  물에 잠긴 블록(반 블록 · 해초 등)의 물은 움직이지 않음. 새로 생성된 청크에서 지형 생성이 남긴 물 흐름은 잠깐 막아 둠(바다가 동굴로 쏟아지지 않게).
 *  유리병은 2~3칸, 마시기는 1칸, 펌프 · 정수기는 쓴 만큼 물을 줄임.
 */
public final class FiniteWater {
    private FiniteWater() {}
    private static int used;
    private static final Map<ServerLevel, Map<Long, Long>> FRESH = new WeakHashMap<>();
    private static final Direction[] H = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    public static void init() {
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre e) -> used = 0);
        NeoForge.EVENT_BUS.addListener(FiniteWater::chunk);
        NeoForge.EVENT_BUS.addListener(FiniteWater::bottle);
    }

    public static boolean on() {
        try { return WaterConfig.ENABLED.get(); } catch (IllegalStateException e) { return false; }
    }
    /** /encroach water on|off (12/10 · 72): 설정 파일에 저장하고 바로 적용 */
    public static int toggle(net.minecraft.commands.CommandSourceStack src, boolean v) {
        if (on() == v) { src.sendSuccess(() -> net.minecraft.network.chat.Component.translatable(v ? "message.encroach.water.already_on" : "message.encroach.water.already_off"), false); return 0; }
        WaterConfig.ENABLED.set(v);
        WaterConfig.ENABLED.save();
        src.sendSuccess(() -> net.minecraft.network.chat.Component.translatable(v ? "message.encroach.water.on" : "message.encroach.water.off"), true);
        return 1;
    }
    /** LiquidBlock.updateShape (mixin): 옆이 바뀌면 원천이 아니어도 틱 예약 (12/10 · 73) */
    public static void onShape(BlockState st, net.minecraft.world.level.LevelAccessor l, BlockPos p) {
        if (!(l instanceof ServerLevel) || !on()) return;
        FluidState fs = st.getFluidState();
        if (!fs.isEmpty() && handles(fs.getType())) l.scheduleTick(p, fs.getType(), 5);
    }
    /** p 칸과 둘레 6칸의 물을 깨움 (이웃에 안 알리고 물을 지우는 다른 모드용) */
    public static void wake(Level l, BlockPos p) {
        if (l == null || l.isClientSide || !on()) return;
        wake1(l, p);
        for (Direction d : Direction.values()) wake1(l, p.relative(d));
    }
    private static void wake1(Level l, BlockPos q) {
        if (!l.isLoaded(q)) return;
        BlockState st = l.getBlockState(q);
        FluidState fs = st.getFluidState();
        if (st.getBlock() instanceof LiquidBlock && !fs.isEmpty() && handles(fs.getType())) l.scheduleTick(q, fs.getType(), 2);
    }
    /** /encroach water settle [반지름]: 둘레 물을 모두 깨워 멈춰 있던 물을 흘러내리게 함 → 깨운 칸 수 */
    public static int settle(ServerLevel l, BlockPos c, int r) {
        int n = 0;
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        int y0 = Math.max(l.getMinBuildHeight(), c.getY() - r), y1 = Math.min(l.getMaxBuildHeight() - 1, c.getY() + r);
        for (int x = c.getX() - r; x <= c.getX() + r; x++)
            for (int z = c.getZ() - r; z <= c.getZ() + r; z++) {
                if (!l.isLoaded(q.set(x, c.getY(), z))) continue;
                for (int y = y0; y <= y1; y++) {
                    BlockState st = l.getBlockState(q.set(x, y, z));
                    if (!(st.getBlock() instanceof LiquidBlock)) continue;
                    FluidState fs = st.getFluidState();
                    if (fs.isEmpty() || !handles(fs.getType())) continue;
                    if (fs.isSource() && l.getBlockState(q.below()).getFluidState().isSource()) continue;   // 꽉 찬 물 속 (바다 안쪽)은 건너뜀
                    l.scheduleTick(q.immutable(), fs.getType(), 1 + (n & 15)); n++;
                }
            }
        return n;
    }

    /** 이 규칙을 쓰는 액체: 물 · 정수된 물 */
    public static boolean handles(Fluid f) {
        return f.isSame(Fluids.WATER) || PurifiedWater.SOURCE.isBound() && f.isSame(PurifiedWater.SOURCE.get());
    }

    // ================================================================ 흐름 (FlowingFluid.tick 대신)
    /** true = 처리함(바닐라 퍼짐 건너뜀) */
    public static boolean tick(FlowingFluid f, Level l, BlockPos pos, FluidState fs) {
        if (!(l instanceof ServerLevel sl) || !handles(f) || !on()) return false;
        BlockState here = l.getBlockState(pos);
        if (!(here.getBlock() instanceof LiquidBlock)) return true;                       // 물에 잠긴 블록: 움직이지 않음 (무한 물 막기)
        int a = fs.getAmount();
        if (a <= 0) return true;
        if (used++ > WaterConfig.BUDGET.get()) { l.scheduleTick(pos, fs.getType(), 2 + l.random.nextInt(8)); return true; }
        if (a >= 8 && plugged(sl, pos)) return true;
        if (l.dimensionType().ultraWarm()) { set(l, pos, f, 0); steam(sl, pos); return true; }
        int a0 = a;
        // ① 아래로
        BlockPos d = pos.below();
        int rd = room(l, d, f);
        if (rd > 0) { int m = Math.min(a, rd); add(l, d, f, m); a -= m; }
        // ② 옆으로 (아래가 꽉 찼거나 막혔을 때)
        if (a > 0 && room(l, d, f) == 0) {
            int s = l.random.nextInt(4);
            for (int i = 0; i < 4 && a > 0; i++) {                                         // 낭떠러지 먼저
                BlockPos n = pos.relative(H[(s + i) & 3]);
                int rn = room(l, n, f);
                if (rn <= 0 || room(l, n.below(), f) <= 0) continue;
                int g = Math.min(rn, Math.max(1, (a + 1) / 2));
                add(l, n, f, g); a -= g;
            }
            for (int i = 0; i < 4 && a > 1; i++) {                                         // 수면 맞추기
                BlockPos n = pos.relative(H[(s + i) & 3]);
                int rn = room(l, n, f);
                if (rn <= 0) continue;
                int nb = amount(l, n, f);
                if (a - nb < 2) continue;
                int g = Math.min(rn, (a - nb) / 2);
                add(l, n, f, g); a -= g;
            }
        }
        // ②-b 멀리 수면 맞추기: 바로 옆과 1 차이라도 4칸 안에 더 낮은 곳(2 이상 낮음 · 낭떠러지)이 있으면 그쪽으로 1 밀기
        //      (이게 없으면 2 미만 차이가 계단처럼 남아 넓은 웅덩이 수면이 비스듬히 남음 — tools/water/sim_preview.py 로 확인)
        if (a == a0 && a > 1 && room(l, d, f) == 0) {
            int s = l.random.nextInt(4);
            outer:
            for (int i = 0; i < 4; i++) {
                Direction dir = H[(s + i) & 3];
                BlockPos n1 = pos.relative(dir);
                if (room(l, n1, f) <= 0 || amount(l, n1, f) > a - 1) continue;
                BlockPos c = pos;
                for (int k = 1; k <= 4; k++) {
                    c = c.relative(dir);
                    int cr = room(l, c, f), ca = amount(l, c, f);
                    if (cr <= 0 && ca == 0) break;                                         // 막힘
                    if ((cr > 0 && ca <= a - 2) || room(l, c.below(), f) > 0) { add(l, n1, f, 1); a -= 1; break outer; }
                }
            }
        }
        if (a != a0) { set(l, pos, f, a); return true; }
        // ③ · ④ 움직임이 없을 때: 다시 차오름 · 마름
        boolean water = f.isSame(Fluids.WATER);
        if (a < 8 && water && refills(sl, pos)) {
            int r = WaterConfig.OCEAN_REFILL.get();
            if (window(sl, pos, r)) set(l, pos, f, a + 1); else later(l, pos, f, r);
            return true;
        }
        if (a < 8 && sl.isRainingAt(pos.above())) {
            int r = WaterConfig.RAIN_REFILL.get();
            if (window(sl, pos, r)) set(l, pos, f, a + 1); else later(l, pos, f, r);
            return true;
        }
        if (a == 1) {
            int r = 900;
            if (window(sl, pos, r) && l.random.nextInt(WaterConfig.EVAPORATE.get()) == 0) set(l, pos, f, 0);
            else later(l, pos, f, r);
        }
        return true;
    }

    // ---------------------------------------------------------------- 칸 읽기 · 쓰기
    /** 이 칸에 더 들어갈 양 (0 = 못 들어감) */
    static int room(Level l, BlockPos p, Fluid f) {
        if (l.isOutsideBuildHeight(p)) return 0;
        BlockState st = l.getBlockState(p);
        if (st.isAir()) return 8;
        if (st.getBlock() instanceof LiquidBlock) {
            FluidState s = st.getFluidState();
            return s.getType().isSame(f) ? 8 - s.getAmount() : 0;
        }
        return st.getFluidState().isEmpty() && st.canBeReplaced() ? 8 : 0;
    }
    static int amount(Level l, BlockPos p, Fluid f) {
        BlockState st = l.getBlockState(p);
        if (!(st.getBlock() instanceof LiquidBlock)) return 0;
        FluidState s = st.getFluidState();
        return s.getType().isSame(f) ? s.getAmount() : 0;
    }
    static void add(Level l, BlockPos p, FlowingFluid f, int m) { set(l, p, f, amount(l, p, f) + m); }
    /** 양을 씀: 8 = 원천, 1~7 = 흐르는 물, 0 = 공기 */
    static void set(Level l, BlockPos p, FlowingFluid f, int n) {
        BlockState old = l.getBlockState(p);
        if (n <= 0) { if (old.getBlock() instanceof LiquidBlock) l.setBlock(p, Blocks.AIR.defaultBlockState(), 3); return; }
        BlockState ns = (n >= 8 ? f.getSource(false) : f.getFlowing(Math.min(n, 7), false)).createLegacyBlock();
        if (old == ns) return;
        if (!old.isAir() && !(old.getBlock() instanceof LiquidBlock)) Block.dropResources(old, l, p, old.hasBlockEntity() ? l.getBlockEntity(p) : null);
        l.setBlock(p, ns, 3);
    }
    /** 다음 '때'(위치마다 다른 주기 r 틱 창)에 다시 봄 */
    private static void later(Level l, BlockPos p, Fluid f, int r) {
        long t = l.getGameTime() + (p.asLong() * 31L & 0x7fffffffL);
        l.scheduleTick(p, l.getFluidState(p).getType(), (int) Math.max(1, r - t % r));
    }
    private static boolean window(Level l, BlockPos p, int r) {
        long t = l.getGameTime() + (p.asLong() * 31L & 0x7fffffffL);
        return t % r < 5;
    }
    /** 바다 · 강 · 늪: 해수면 아래이고 하늘빛이 닿음 */
    static boolean refills(ServerLevel l, BlockPos p) {
        if (p.getY() >= l.getSeaLevel() || l.getBrightness(LightLayer.SKY, p) <= 0) return false;
        var b = l.getBiome(p);
        return b.is(BiomeTags.IS_OCEAN) || b.is(BiomeTags.IS_RIVER) || b.is(Tags.Biomes.IS_SWAMP);
    }
    private static void steam(ServerLevel l, BlockPos p) {
        l.playSound(null, p, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 2.4F);
        l.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, p.getX() + .5, p.getY() + .5, p.getZ() + .5, 6, .3, .2, .3, 0);
    }

    // ---------------------------------------------------------------- 새 청크: 지형 생성이 남긴 흐름은 잠깐 막아 둠
    private static void chunk(ChunkEvent.Load e) {
        if (!e.isNewChunk() || !(e.getLevel() instanceof ServerLevel sl)) return;
        synchronized (FRESH) { FRESH.computeIfAbsent(sl, k -> new ConcurrentHashMap<>()).put(e.getChunk().getPos().toLong(), sl.getGameTime()); }
    }
    private static boolean plugged(ServerLevel l, BlockPos p) {
        Map<Long, Long> m;
        synchronized (FRESH) { m = FRESH.get(l); }
        if (m == null) return false;
        long k = net.minecraft.world.level.ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4);
        Long t = m.get(k);
        if (t == null) return false;
        if (l.getGameTime() - t <= WaterConfig.PLUG_TICKS.get()) return true;
        m.remove(k);
        return false;
    }

    // ================================================================ 물을 쓰는 곳
    /** p 칸의 물(또는 정수된 물)에서 n 칸 높이만큼 덜어 냄 → 덜어 낸 양. 유한한 물이 꺼져 있으면 그대로 n */
    public static int take(Level l, BlockPos p, int n) {
        if (!on()) return n;
        BlockState st = l.getBlockState(p);
        if (!(st.getBlock() instanceof LiquidBlock) || !(st.getFluidState().getType() instanceof FlowingFluid f) || !handles(f)) return 0;
        int a = st.getFluidState().getAmount(), t = Math.min(n, a);
        set(l, p, f, a - t);
        return t;
    }
    /** Create 열린 파이프가 p 칸에서 빨아들임: 그 칸 양 전부(1칸 = 125 mB) → 빈칸. 이 규칙 대상이 아니면 null (Create 원래대로) */
    public static net.neoforged.neoforge.fluids.FluidStack pipeDrain(Level l, BlockPos p, boolean sim) {
        if (l == null || p == null || !on() || !l.isLoaded(p)) return null;
        BlockState st = l.getBlockState(p);
        if (!(st.getBlock() instanceof LiquidBlock) || !(st.getFluidState().getType() instanceof FlowingFluid f) || !handles(f)) return null;
        int a = st.getFluidState().getAmount();
        if (a <= 0) return net.neoforged.neoforge.fluids.FluidStack.EMPTY;
        if (!sim) set(l, p, f, 0);
        return new net.neoforged.neoforge.fluids.FluidStack(f.getSource(), a * 125);
    }
    /** Create 열린 파이프가 p 칸에 물을 내보내려 함: 같은 물이 얕게 고여 있으면 덮어쓰지 말고 기다림 */
    public static boolean pipeBlocked(Level l, BlockPos p, net.neoforged.neoforge.fluids.FluidStack s) {
        if (l == null || p == null || s == null || s.isEmpty() || !on() || !handles(s.getFluid()) || !l.isLoaded(p)) return false;
        BlockState st = l.getBlockState(p);
        return st.getBlock() instanceof LiquidBlock && st.getFluidState().getType().isSame(s.getFluid()) && st.getFluidState().getAmount() > 0;
    }

    /** 이 칸에서 n 만큼 뜰 수 있나 (물에 잠긴 블록은 안 됨 · 유한한 물이 꺼져 있으면 원천만) */
    public static boolean has(Level l, BlockPos p, int n) {
        BlockState st = l.getBlockState(p);
        FluidState fs = st.getFluidState();
        if (!fs.is(FluidTags.WATER)) return false;
        if (!on()) return fs.isSource();
        return st.getBlock() instanceof LiquidBlock && fs.getAmount() >= n;
    }

    /** 유리병: 2~3칸을 덜어 물병 (바닐라 대신 — 바닐라는 원천을 안 줄임) */
    private static void bottle(PlayerInteractEvent.RightClickItem e) {
        if (!on() || !e.getItemStack().is(Items.GLASS_BOTTLE)) return;
        Player p = e.getEntity();
        Level l = e.getLevel();
        var eye = p.getEyePosition();
        BlockHitResult hit = l.clip(new ClipContext(eye, eye.add(p.getViewVector(1).scale(p.blockInteractionRange())), ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, p));
        if (hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos bp = hit.getBlockPos();
        if (!(l.getBlockState(bp).getBlock() instanceof LiquidBlock) || !l.getFluidState(bp).is(FluidTags.WATER) || !l.mayInteract(p, bp)) return;
        if (!has(l, bp, 2)) { e.setCanceled(true); e.setCancellationResult(InteractionResult.FAIL); return; }   // 너무 얕으면 못 뜸
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.sidedSuccess(l.isClientSide));
        if (l.isClientSide) return;
        boolean pure = PurifiedWater.SOURCE.isBound() && l.getFluidState(bp).getType().isSame(PurifiedWater.SOURCE.get());
        take(l, bp, l.random.nextInt(3) == 0 ? 2 : 3);                                    // 평균 약 2.7칸 = 양동이(8칸)의 1/3
        ItemStack out = pure ? new ItemStack(com.example.encroach.item.ModItems.PURIFIED_WATER.get()) : PotionContents.createItemStack(Items.POTION, Potions.WATER);
        p.setItemInHand(e.getHand(), ItemUtils.createFilledResult(e.getItemStack(), p, out));
        l.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
        l.gameEvent(p, GameEvent.FLUID_PICKUP, bp);
    }
}
