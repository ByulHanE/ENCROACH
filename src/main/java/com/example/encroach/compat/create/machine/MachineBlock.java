package com.example.encroach.compat.create.machine;

import com.example.encroach.compat.create.machine.Machines.Kind;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Create 기계 블록 (12/8): 축은 아래에서 받음 (세로 축), 앞(facing)은 놓는 사람 쪽. ACTIVE = 돌고 있고 일하는 중.
 * 손에 든 것 오른쪽 클릭 = 넣기 (양동이는 탱크로) · 빈손 = 창 열기. 레이더는 감염체 수만큼 레드스톤 신호.
 */
public class MachineBlock extends KineticBlock implements IBE<MachineBE> {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public final Kind kind;

    public MachineBlock(Kind kind, Properties p) {
        super(p);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(FACING, ACTIVE); }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction f = c.getHorizontalDirection().getOpposite();
        for (int[] o : kind.parts) {                                                       // 큰 기계: 차지할 칸이 비어 있어야 놓임
            BlockPos q = Machines.partPos(c.getClickedPos(), f, o);
            if (!c.getLevel().getBlockState(q).canBeReplaced(c) || !c.getLevel().isInWorldBounds(q)) return null;
        }
        return defaultBlockState().setValue(FACING, f);
    }
    @Override
    public void setPlacedBy(Level l, BlockPos p, BlockState s, net.minecraft.world.entity.LivingEntity who, ItemStack st) {
        super.setPlacedBy(l, p, s, who, st);
        if (l.isClientSide) return;
        for (int[] o : kind.parts) {
            BlockPos q = Machines.partPos(p, s.getValue(FACING), o);
            l.setBlock(q, MachinePartBlock.toward(q, p), 3);
        }
    }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }

    // ---------------------------------------------------------------- Create 회전
    @Override public boolean hasShaftTowards(LevelReader l, BlockPos p, BlockState s, Direction face) { return !kind.elec && face == Direction.DOWN; }   // 전기 기기는 축 없음
    @Override public Direction.Axis getRotationAxis(BlockState s) { return Direction.Axis.Y; }
    @Override public SpeedLevel getMinimumRequiredSpeedLevel() { return kind.speed; }
    @Override protected boolean areStatesKineticallyEquivalent(BlockState a, BlockState b) { return a.getBlock() == b.getBlock(); }

    // ---------------------------------------------------------------- 모양
    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return switch (kind) {
            case SEARCHLIGHT, INFECTED_RADAR -> box(2, 0, 2, 14, 15, 14);
            case SENTRY_TURRET -> box(1, 0, 1, 15, 15, 15);
            case POWER_METER -> box(1, 0, 3, 15, 12, 13);
            default -> box(0, 0, 0, 16, 16, 16);
        };
    }

    // ---------------------------------------------------------------- 손으로 쓰기
    @Override
    protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        if (st.getItem() instanceof com.example.encroach.compat.create.electric.WireItem || st.getItem() instanceof com.example.encroach.compat.create.electric.WireCutterItem)
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;                    // 전선 · 절단기는 아이템 쪽에서 처리
        if (st.isEmpty() || st.getItem() instanceof com.simibubi.create.content.equipment.wrench.WrenchItem) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(l.getBlockEntity(p) instanceof MachineBE be)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (be.usesBulb() && com.example.encroach.compat.create.electric.BulbItem.isBulb(st)) {                                             // 전구 갈아 끼우기
            if (!l.isClientSide) be.setBulb(com.example.encroach.compat.create.electric.BulbItem.swap(pl, h, st, be.bulb, l, p));
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        if (l.isClientSide) return ItemInteractionResult.SUCCESS;
        return be.handInsert(pl, h, st) ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof MachineBE be)) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS;
        if (be.usesBulb() && pl.isShiftKeyDown() && com.example.encroach.compat.create.electric.BulbItem.takeOut(pl, be.bulb, l, p)) { be.setBulb(ItemStack.EMPTY); return InteractionResult.SUCCESS; }   // 웅크리고 빈손 = 전구 빼기
        if (pl instanceof net.minecraft.server.level.ServerPlayer sp) {
            if (kind == Kind.REFRIGERATOR) {                                          // 냉장고: 누른 문에 따라 냉동실(왼쪽) / 냉장실(오른쪽)
                BlockPos side = Machines.partPos(p, s.getValue(FACING), new int[]{1, 0, 0});
                net.minecraft.world.phys.Vec3 d = net.minecraft.world.phys.Vec3.atLowerCornerOf(side.subtract(p));
                int room = hit.getLocation().subtract(net.minecraft.world.phys.Vec3.atCenterOf(p)).dot(d) > 0.5 ? 1 : 2;
                net.minecraft.network.chat.Component title = net.minecraft.network.chat.Component.translatable(room == 1 ? "gui.encroach.machine.freezer_room" : "gui.encroach.machine.fridge_room");
                sp.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, who) -> new MachineMenu(id, inv, be, be.data, room), title), buf -> { buf.writeBlockPos(p); buf.writeByte(room); });
            } else sp.openMenu(be, buf -> { buf.writeBlockPos(p); buf.writeByte(0); });
        }
        return InteractionResult.SUCCESS;
    }
    @Override
    public void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && !l.isClientSide) {
            if (l.getBlockEntity(p) instanceof MachineBE be) be.dropAll();
            for (int[] o : kind.parts) {                                                   // 나머지 칸 치우기
                BlockPos q = Machines.partPos(p, s.getValue(FACING), o);
                if (l.getBlockState(q).getBlock() instanceof MachinePartBlock && MachinePartBlock.masterOf(q, l.getBlockState(q)).equals(p)) l.removeBlock(q, false);
            }
        }
        super.onRemove(s, l, p, n, moving);
    }

    // ---------------------------------------------------------------- 레이더 신호
    @Override protected boolean isSignalSource(BlockState s) { return kind == Kind.INFECTED_RADAR; }
    @Override
    protected int getSignal(BlockState s, BlockGetter l, BlockPos p, Direction d) {
        return kind == Kind.INFECTED_RADAR && l.getBlockEntity(p) instanceof MachineBE be ? be.signal : 0;
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return kind.slots() > 0 || kind == Kind.POWER_METER || kind.fluid > 0; }
    @Override
    protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) {
        if (!(l.getBlockEntity(p) instanceof MachineBE be)) return 0;
        if (kind == Kind.POWER_METER) return Math.min(15, (be.node.lastOut + 31) / 32);                               // 32 FE/t 마다 1
        if (kind.slots() == 0 && kind.fluid > 0) return Math.round(15F * be.tank.getFluidAmount() / kind.fluid);
        return net.neoforged.neoforge.items.ItemHandlerHelper.calcRedstoneFromInventory(be.inv);
    }

    @Override public Class<MachineBE> getBlockEntityClass() { return MachineBE.class; }
    @Override public BlockEntityType<? extends MachineBE> getBlockEntityType() { return kind.elec ? Machines.EBE.get() : Machines.BE.get(); }
}
