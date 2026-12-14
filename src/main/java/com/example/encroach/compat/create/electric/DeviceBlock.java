package com.example.encroach.compat.create.electric;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 일반 전기 기기 블록 (12/8) — 종류(Kind)마다 단자 · 하는 일만 다르고 같은 블록 클래스. 가로 방향(facing) + 켜짐(lit).
 * Create 렌치: 돌리기 · 웅크리고 렌치 = 회수 (전선은 전선 아이템으로 돌려줌).
 */
public class DeviceBlock extends HorizontalDirectionalBlock implements IBE<DeviceBE>, IWrenchable {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** 전구가 끼워져 있는가 (전등 모양에 씀) */
    public static final BooleanProperty BULB = BooleanProperty.create("bulb");
    /** 벽에 붙음 (전등: false = 천장) */
    public static final BooleanProperty WALL = BooleanProperty.create("wall");
    public final Kind kind;

    public enum Kind {
        GAS_GEN(Spec.GAS_GEN), WIND(Spec.WIND), SOLAR(Spec.SOLAR), CAR_BATTERY(Spec.CAR_BATTERY), ACCUMULATOR(Spec.ACCUMULATOR),
        COMBINER(Spec.COMBINER), SPLITTER(Spec.SPLITTER), SWITCH(Spec.SWITCH), FE_TERMINAL(Spec.FE_TERMINAL),
        LAMP(Spec.LAMP), FLOODLIGHT(Spec.FLOODLIGHT), FENCE_ENERGIZER(Spec.FENCE_ENERGIZER), CHARGER(Spec.CHARGER),
        RANGE(Spec.RANGE), SIREN(Spec.SIREN), JUNCTION(Spec.JUNCTION),
        // 12/9 · 56 전력망 · 조명 · 장식
        TRANSFORMER(Spec.TRANSFORMER), UTILITY_POLE(Spec.UTILITY_POLE), CIRCUIT_BREAKER(Spec.CIRCUIT_BREAKER), TRANSFER_SWITCH(Spec.TRANSFER_SWITCH),
        BATTERY_BANK(Spec.BATTERY_BANK), PEDAL_GEN(Spec.PEDAL_GEN), STREET_LAMP(Spec.STREET_LAMP),
        // 12/9 · 59 생활 · 생존
        PURIFIER(Spec.PURIFIER), AIRCON(Spec.AIRCON), WASHER(Spec.WASHER), MICROWAVE(Spec.MICROWAVE), SEALER(Spec.SEALER), KETTLE(Spec.KETTLE), RADIO(Spec.RADIO), GRILL(Spec.GRILL);
        public final Spec spec;
        Kind(Spec s) { spec = s; }
        /** 3칸 높이 (윗칸 DevicePartBlock 둘) */
        public boolean tall() { return this == UTILITY_POLE || this == STREET_LAMP; }
        /** 벽에만 붙음 */
        public boolean wallOnly() { return this == CIRCUIT_BREAKER || this == AIRCON; }
        /** 물건을 넣고 꺼내는 생활 기기 (12/9 · 59) */
        public boolean life() { return ordinal() >= PURIFIER.ordinal(); }
    }

    public DeviceBlock(Kind kind, Properties p) {
        super(p);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false).setValue(BULB, true).setValue(WALL, false));
    }
    @Override protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(p -> new DeviceBlock(kind, p)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT, BULB, WALL); }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction face = c.getClickedFace();
        if (kind == Kind.LAMP) {                              // 전등: 천장 밑면 → 천장, 벽 옆면 → 벽, 바닥 → 안 붙음
            if (face == Direction.DOWN) return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()).setValue(WALL, false);
            if (face.getAxis().isHorizontal()) return defaultBlockState().setValue(FACING, face).setValue(WALL, true);
            return null;
        }
        if (kind.wallOnly()) {                                                       // 차단기 · 네온사인: 벽 옆면에만
            if (!face.getAxis().isHorizontal()) return null;
            return defaultBlockState().setValue(FACING, face).setValue(WALL, true);
        }
        if (kind.tall()) {                                                           // 전신주 · 가로등: 위 두 칸이 비어 있어야
            BlockPos p = c.getClickedPos();
            for (int i = 1; i <= 2; i++) if (!c.getLevel().getBlockState(p.above(i)).canBeReplaced(c)) return null;
        }
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }
    @Override
    public void setPlacedBy(Level l, BlockPos p, BlockState s, net.minecraft.world.entity.LivingEntity by, ItemStack st) {
        super.setPlacedBy(l, p, s, by, st);
        if (kind.tall() && !l.isClientSide) placeParts(l, p, s);
    }
    /** 윗칸 둘 놓기 · 방향 · 켜짐 맞추기 */
    public void placeParts(Level l, BlockPos p, BlockState s) {
        Block part = kind == Kind.UTILITY_POLE ? Electric.POLE_PART.get() : Electric.LAMP_PART.get();
        for (int i = 1; i <= 2; i++) {
            BlockState want = part.defaultBlockState().setValue(DevicePartBlock.FACING, s.getValue(FACING)).setValue(DevicePartBlock.PART, i).setValue(DevicePartBlock.LIT, s.getValue(LIT));
            BlockState now = l.getBlockState(p.above(i));
            if (now != want && (now.canBeReplaced() || now.getBlock() == part)) l.setBlock(p.above(i), want, 3);
        }
    }
    public static VoxelShape boxOf(Direction f, double x0, double y0, double z0, double x1, double y1, double z1) { return box(f, x0, y0, z0, x1, y1, z1); }
    /** 붙은 천장 · 벽이 있어야 함 (없어지면 떨어짐) */
    @Override
    protected boolean canSurvive(BlockState s, net.minecraft.world.level.LevelReader l, BlockPos p) {
        if (kind.wallOnly()) { Direction back = s.getValue(FACING).getOpposite(); return l.getBlockState(p.relative(back)).isFaceSturdy(l, p.relative(back), back.getOpposite()); }
        if (kind != Kind.LAMP) return true;
        if (s.getValue(WALL)) { Direction back = s.getValue(FACING).getOpposite(); return l.getBlockState(p.relative(back)).isFaceSturdy(l, p.relative(back), back.getOpposite()); }
        return l.getBlockState(p.above()).isFaceSturdy(l, p.above(), Direction.DOWN, net.minecraft.world.level.block.SupportType.CENTER);
    }
    @Override
    protected BlockState updateShape(BlockState s, Direction d, BlockState n, net.minecraft.world.level.LevelAccessor l, BlockPos p, BlockPos np) {
        if ((kind == Kind.LAMP || kind.wallOnly()) && !canSurvive(s, l, p)) return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        return super.updateShape(s, d, n, l, p, np);
    }

    // ---------------------------------------------------------------- 모양 (북쪽 기준 상자 → 방향대로 돌림)
    private static VoxelShape box(Direction f, double x0, double y0, double z0, double x1, double y1, double z1) {
        var a = Spec.rot(new net.minecraft.world.phys.Vec3(x0 / 16 - .5, y0 / 16 - .5, z0 / 16 - .5), f);
        var b = Spec.rot(new net.minecraft.world.phys.Vec3(x1 / 16 - .5, y1 / 16 - .5, z1 / 16 - .5), f);
        return Shapes.box(Math.min(a.x, b.x) + .5, Math.min(a.y, b.y) + .5, Math.min(a.z, b.z) + .5, Math.max(a.x, b.x) + .5, Math.max(a.y, b.y) + .5, Math.max(a.z, b.z) + .5);
    }
    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        Direction f = s.getValue(FACING);
        return switch (kind) {
            case SOLAR -> box(f, 0, 0, 0, 16, 7, 16);
            case CAR_BATTERY -> box(f, 2, 0, 4, 14, 10, 12);
            case COMBINER, SPLITTER -> box(f, 2, 2, 3, 14, 13, 13);
            case SWITCH -> box(f, 4, 3, 10, 12, 13, 16);
            case FE_TERMINAL -> box(f, 1, 0, 1, 15, 16, 15);
            case LAMP -> s.getValue(WALL) ? box(f, 4.5, 2.5, 2.5, 11.5, 15, 16) : box(f, 4, 4, 4, 12, 16, 12);
            case JUNCTION -> box(f, 3, 0, 3, 13, 14, 13);
            case FLOODLIGHT -> box(f, 3, 0, 2, 13, 13, 14);
            case FENCE_ENERGIZER -> box(f, 3, 0.4, 4.4, 13, 14.4, 16);
            case SIREN -> box(f, 3, 0, 4, 13, 12, 14);
            case CHARGER -> box(f, 2, 0, 3, 14, 7, 14);
            case RANGE -> box(f, 0, 0, 0, 16, 4, 16);
            case WIND -> box(f, 5, 0, 5, 11, 16, 11);
            case TRANSFORMER -> box(f, 2, 0, 2, 14, 16, 14);
            case UTILITY_POLE -> box(f, 5, 0, 5, 11, 16, 11);
            case CIRCUIT_BREAKER -> box(f, 4, 1, 11, 12, 15, 16);
            case TRANSFER_SWITCH -> box(f, 2, 0, 3, 14, 16, 16);
            case BATTERY_BANK -> box(f, 0.5, 0, 1, 15.5, 15, 15);
            case PEDAL_GEN -> box(f, 2, 0, 1, 14, 15, 16);
            case STREET_LAMP -> box(f, 4, 0, 4, 12, 16, 12);
            case PURIFIER -> box(f, 3, 0, 3, 13, 16, 14);
            case AIRCON -> box(f, 0, 8, 9, 16, 15, 16);
            case WASHER -> box(f, 1, 0, 1, 15, 15, 15);
            case MICROWAVE -> box(f, 1, 0, 3, 15, 8, 14);
            case SEALER -> box(f, 2, 0, 4, 14, 4, 13);
            case KETTLE -> box(f, 4, 0, 4, 12, 10, 12);
            case RADIO -> box(f, 2, 0, 5, 14, 9, 12);
            case GRILL -> box(f, 1, 0, 1, 15, 5, 15);
            default -> Shapes.block();
        };
    }

    @Override
    public int getLightEmission(BlockState s, BlockGetter l, BlockPos p) {
        if (!s.getValue(LIT)) return 0;
        return switch (kind) { case LAMP -> 15; case FLOODLIGHT -> 12; case SIREN -> 6; case RANGE -> 4; case GAS_GEN -> 3;
            case STREET_LAMP -> 6; case TRANSFORMER, PEDAL_GEN -> 2; case GRILL -> 5; case MICROWAVE, RADIO, WASHER -> 2; default -> 0; };
    }
    @Override public boolean isSignalSource(BlockState s) { return kind == Kind.SIREN || kind == Kind.CIRCUIT_BREAKER; }
    @Override public int getSignal(BlockState s, BlockGetter l, BlockPos p, Direction d) {
        if (kind == Kind.SIREN) return s.getValue(LIT) ? 15 : 0;
        if (kind == Kind.CIRCUIT_BREAKER) return l.getBlockEntity(p) instanceof DeviceBE be && be.tripped ? 15 : 0;   // 끊기면 신호
        return 0;
    }
    @Override public boolean hasAnalogOutputSignal(BlockState s) { return kind == Kind.BATTERY_BANK || kind == Kind.CAR_BATTERY || kind == Kind.ACCUMULATOR; }
    @Override public int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) {
        return l.getBlockEntity(p) instanceof DeviceBE be ? (int) Math.floor(15.0 * be.node.energy / Math.max(1, be.node.spec.capacity())) : 0;
    }

    // ---------------------------------------------------------------- 손으로 쓰기
    @Override
    protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        if (st.getItem() instanceof WireItem || st.getItem() instanceof WireCutterItem) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;   // 전선 · 절단기 → 아이템 쪽에서
        if (st.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (l.getBlockEntity(p) instanceof DeviceBE be) {
            if (kind == Kind.GAS_GEN && be.insertFuel(pl, st)) return ItemInteractionResult.sidedSuccess(l.isClientSide);
            if (kind == Kind.CHARGER && be.insertCharge(pl, st, h)) return ItemInteractionResult.sidedSuccess(l.isClientSide);
            if (kind.life()) {                                                                                     // 생활 기기: 넣기 · 물 붓기 · 받기
                if (l.isClientSide) return LifeDevices.couldUse(be, st) ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                return LifeDevices.useItem(be, pl, h, st) ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if ((kind == Kind.LAMP || kind == Kind.FLOODLIGHT || kind == Kind.STREET_LAMP) && BulbItem.isBulb(st)) {                          // 전구 갈아 끼우기
                if (!l.isClientSide) be.setBulb(BulbItem.swap(pl, h, st, be.bulb, l, p));
                return ItemInteractionResult.sidedSuccess(l.isClientSide);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof DeviceBE be)) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS;
        if (kind == Kind.SWITCH) { be.toggleSwitch(pl); return InteractionResult.SUCCESS; }
        if (kind == Kind.CHARGER && be.takeCharge(pl)) return InteractionResult.SUCCESS;
        if (kind.life() && LifeDevices.useEmpty(be, pl)) return InteractionResult.SUCCESS;
        if ((kind == Kind.LAMP || kind == Kind.FLOODLIGHT || kind == Kind.STREET_LAMP) && pl.isShiftKeyDown() && BulbItem.takeOut(pl, be.bulb, l, p)) { be.setBulb(ItemStack.EMPTY); return InteractionResult.SUCCESS; }
        switch (kind) {
            case TRANSFORMER -> { be.toggleStep(pl); return InteractionResult.SUCCESS; }
            case CIRCUIT_BREAKER -> { if (pl.isShiftKeyDown()) be.cycleLimit(pl); else be.resetBreaker(pl); return InteractionResult.SUCCESS; }
            case PEDAL_GEN -> { be.mount(pl); return InteractionResult.SUCCESS; }          // 12/10 · 69: 우클릭 = 앉기 · W = 페달
            default -> {}
        }
        pl.displayClientMessage(be.status(), true);
        return InteractionResult.SUCCESS;
    }

    // ---------------------------------------------------------------- 부서짐 · 소리 · 연기
    @Override
    public void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof DeviceBE be) be.onBroken();
        if (!s.is(n.getBlock()) && !l.isClientSide && kind.tall())                    // 윗칸 같이 없앰
            for (int i = 1; i <= 2; i++) if (l.getBlockState(p.above(i)).getBlock() instanceof DevicePartBlock) l.removeBlock(p.above(i), false);
        IBE.onRemove(s, l, p, n);
    }
    @Override
    public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        if (!s.getValue(LIT)) return;
        if (kind == Kind.GAS_GEN && r.nextInt(3) == 0) {
            var e = Spec.rot(new net.minecraft.world.phys.Vec3(0.25, 0.45, 0.3), s.getValue(FACING));
            l.addParticle(ParticleTypes.SMOKE, p.getX() + .5 + e.x, p.getY() + .5 + e.y, p.getZ() + .5 + e.z, 0, 0.05, 0);
        }
        if (kind == Kind.PEDAL_GEN && r.nextInt(3) == 0) l.addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + .5, p.getY() + .4, p.getZ() + .5, (r.nextFloat() - .5) * .1, .05, (r.nextFloat() - .5) * .1);
        if (kind == Kind.TRANSFORMER && r.nextInt(12) == 0) l.addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + .3 + r.nextFloat() * .4, p.getY() + 1.02, p.getZ() + .5, 0, .02, 0);
        if (kind.life()) LifeDevices.particles(kind, s, l, p, r);
        if (kind == Kind.RANGE && r.nextInt(6) == 0) l.addParticle(ParticleTypes.SMOKE, p.getX() + .3 + r.nextFloat() * .4, p.getY() + .3, p.getZ() + .3 + r.nextFloat() * .4, 0, 0.02, 0);
    }

    @Override public Class<DeviceBE> getBlockEntityClass() { return DeviceBE.class; }
    @Override public BlockEntityType<? extends DeviceBE> getBlockEntityType() { return Electric.DEVICE_BE.get(); }
    public Component name() { return getName(); }
}
