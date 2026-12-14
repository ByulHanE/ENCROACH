package com.example.encroach.compat.create;

import com.example.encroach.farming.Farming;
import com.example.encroach.farming.PurifierBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.List;

/**
 * 정수 필터 동작 (12/7, 큰 구조물의 주 블록): 0.5초마다 — 돌고 있고(과부하 아님) 물이 있으면 켜짐.
 * 물: 탱크(4 버킷 — 왼쪽 원수 탱크 위의 파이프 · 펌프로만 채움)에서 회전 속도만큼 씀 (16 RPM 당 0.5초에 1 mB · 256 RPM 이면 0.5초에 16 mB).
 * 고글로 보면 물 양 · 상태가 나옴.
 */
public class WaterFilterBlockEntity extends KineticBlockEntity {
    /** 원수 탱크 (그냥 물만 — 정수된 물은 안 받음) */
    public final FluidTank tank = new FluidTank(4000, fs -> fs.getFluid().isSame(net.minecraft.world.level.material.Fluids.WATER)) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    /** 맑은 물 탱크 (정수된 물, 12/7) — 파이프로 뽑아 스프링클러 등에 보냄 */
    public final FluidTank out = new FluidTank(4000, com.example.encroach.farming.PurifiedWater::is) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    /** 물 넣는 곳 (왼쪽 원수 탱크 위) — 넣기만 (12/9 · 62) */
    public final IFluidHandler inlet = new IFluidHandler() {
        @Override public int getTanks() { return 1; }
        @Override public net.neoforged.neoforge.fluids.FluidStack getFluidInTank(int i) { return tank.getFluid(); }
        @Override public int getTankCapacity(int i) { return 4000; }
        @Override public boolean isFluidValid(int i, net.neoforged.neoforge.fluids.FluidStack s) { return tank.isFluidValid(s); }
        @Override public int fill(net.neoforged.neoforge.fluids.FluidStack s, FluidAction a) { return tank.fill(s, a); }
        @Override public net.neoforged.neoforge.fluids.FluidStack drain(net.neoforged.neoforge.fluids.FluidStack s, FluidAction a) { return net.neoforged.neoforge.fluids.FluidStack.EMPTY; }
        @Override public net.neoforged.neoforge.fluids.FluidStack drain(int n, FluidAction a) { return net.neoforged.neoforge.fluids.FluidStack.EMPTY; }
    };
    /** 맑은 물 나오는 곳 (오른쪽 앞 꼭지) — 빼기만 */
    public final IFluidHandler outlet = new IFluidHandler() {
        @Override public int getTanks() { return 1; }
        @Override public net.neoforged.neoforge.fluids.FluidStack getFluidInTank(int i) { return out.getFluid(); }
        @Override public int getTankCapacity(int i) { return 4000; }
        @Override public boolean isFluidValid(int i, net.neoforged.neoforge.fluids.FluidStack s) { return false; }
        @Override public int fill(net.neoforged.neoforge.fluids.FluidStack s, FluidAction a) { return 0; }
        @Override public net.neoforged.neoforge.fluids.FluidStack drain(net.neoforged.neoforge.fluids.FluidStack s, FluidAction a) { return out.drain(s, a); }
        @Override public net.neoforged.neoforge.fluids.FluidStack drain(int n, FluidAction a) { return out.drain(n, a); }
    };
    /** (예전) 넣기 · 빼기 둘 다 */
    public final IFluidHandler handler = new IFluidHandler() {
        @Override public int getTanks() { return 2; }
        @Override public net.neoforged.neoforge.fluids.FluidStack getFluidInTank(int i) { return i == 0 ? tank.getFluid() : out.getFluid(); }
        @Override public int getTankCapacity(int i) { return 4000; }
        @Override public boolean isFluidValid(int i, net.neoforged.neoforge.fluids.FluidStack s) { return i == 0 ? tank.isFluidValid(s) : out.isFluidValid(s); }
        @Override public int fill(net.neoforged.neoforge.fluids.FluidStack s, FluidAction a) { return tank.fill(s, a); }
        @Override public net.neoforged.neoforge.fluids.FluidStack drain(net.neoforged.neoforge.fluids.FluidStack s, FluidAction a) { return out.drain(s, a); }
        @Override public net.neoforged.neoforge.fluids.FluidStack drain(int n, FluidAction a) { return out.drain(n, a); }
    };
    boolean registered;
    int lastSent = -1;                                                                                     // 물통 그림용: 물 양이 바뀌면 클라이언트로 보냄

    public WaterFilterBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) { super(t, p, s); }
    @Override public void addBehaviours(List<BlockEntityBehaviour> b) {}

    int need() { return Math.max(1, (int) Math.ceil(Math.abs(getSpeed()) / 16F)); }

    @Override public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;
        if (!registered) {
            Farming.add(level, worldPosition); registered = true;
            com.example.encroach.farming.FilterStructure.ensure(level, worldPosition, getBlockState().getValue(WaterFilterBlock.FACING));   // 예전 한 칸 필터 → 큰 구조물
            if (!level.getBlockState(worldPosition).is(getBlockState().getBlock())) return;
            // 12/9 · 64: 연결 자리 칸에 블록 엔티티를 만들고 옆 파이프 모양을 다시 계산 → 이미 놓아 둔 Create 파이프도 꺾여 붙음
            Direction fc = getBlockState().getValue(WaterFilterBlock.FACING);
            for (int part : new int[]{com.example.encroach.farming.FilterStructure.INLET_PART, com.example.encroach.farming.FilterStructure.OUTLET_PART}) {
                BlockPos q = com.example.encroach.farming.FilterStructure.partPos(worldPosition, fc, part);
                BlockState qs = level.getBlockState(q);
                if (!qs.is(com.example.encroach.farming.Farming.FILTER_PART.get())) continue;
                level.getBlockEntity(q);
                qs.updateNeighbourShapes(level, q, 3);
            }
        }
        if (level.getGameTime() % 10 != 0) return;
        boolean turning = getSpeed() != 0 && !isOverStressed();
        boolean source = false;                                                                            // 12/9 · 62: 옆 물 블록은 안 됨 — 정해진 자리의 파이프 · 펌프로만
        boolean on = turning && tank.getFluidAmount() >= need();
        if (on) tank.drain(need(), IFluidHandler.FluidAction.EXECUTE);
        if (on) out.fill(new net.neoforged.neoforge.fluids.FluidStack(com.example.encroach.farming.PurifiedWater.SOURCE.get(), need()), IFluidHandler.FluidAction.EXECUTE);   // 거른 만큼 정수된 물
        pushOut();
        BlockState s = getBlockState();
        if (s.hasProperty(WaterFilterBlock.ACTIVE) && s.getValue(WaterFilterBlock.ACTIVE) != on) level.setBlock(worldPosition, s.setValue(WaterFilterBlock.ACTIVE, on), 3);
        int amt = source ? tank.getCapacity() : tank.getFluidAmount();                                     // 옆에 물 블록이 닿아 있으면 물통이 가득 찬 그림
        int o = out.getFluidAmount();
        if (Math.abs(amt - lastSent) >= 50 || (amt == 0) != (lastSent == 0) || Math.abs(o - shownOut) >= 50 || (o == 0) != (shownOut == 0)) { lastSent = amt; shownAmount = amt; shownOut = o; sendData(); }
    }

    /** 배출구 바로 앞에 탱크 · 대야 같은 유체 저장 블록이 있으면 정수된 물을 직접 밀어 넣음 (12/9 · 64, 0.5초마다 최대 250 mB). 파이프는 펌프가 끌어감 */
    void pushOut() {
        if (out.isEmpty()) return;
        Direction f = getBlockState().getValue(WaterFilterBlock.FACING);
        BlockPos o = com.example.encroach.farming.FilterStructure.partPos(worldPosition, f, com.example.encroach.farming.FilterStructure.OUTLET_PART).relative(f);
        IFluidHandler h = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, o, f.getOpposite());
        if (h == null) return;
        int n = h.fill(out.drain(250, IFluidHandler.FluidAction.SIMULATE), IFluidHandler.FluidAction.EXECUTE);
        if (n > 0) out.drain(n, IFluidHandler.FluidAction.EXECUTE);
    }

    /** 클라이언트 그림용: 맑은 물 탱크 높이 (렌더러가 시간에 따라 올리고 내림) */
    public float cleanVis; public long visAt = System.currentTimeMillis();
    /** 클라이언트 그림용 (0~1) */
    int shownAmount, shownOut;
    public float clientClean() { return Math.min(1F, shownOut / 4000F); }
    public float clientFill() { return Math.min(1F, shownAmount / (float) tank.getCapacity()); }
    public boolean clientActive() { return getBlockState().hasProperty(WaterFilterBlock.ACTIVE) && getBlockState().getValue(WaterFilterBlock.ACTIVE); }

    @Override protected net.minecraft.world.phys.AABB createRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition).inflate(2.5); }   // 구조물 전체 (가로 3 · 깊이 2 · 높이 2)

    @Override public void invalidate() { super.invalidate(); if (level != null && !level.isClientSide) Farming.remove(level, worldPosition); registered = false; }

    @Override protected void write(CompoundTag t, HolderLookup.Provider r, boolean client) { super.write(t, r, client); t.put("Tank", tank.writeToNBT(r, new CompoundTag())); t.put("Out", out.writeToNBT(r, new CompoundTag())); t.putInt("Shown", shownAmount); t.putInt("ShownOut", shownOut); }
    @Override protected void read(CompoundTag t, HolderLookup.Provider r, boolean client) { super.read(t, r, client); tank.readFromNBT(r, t.getCompound("Tank")); out.readFromNBT(r, t.getCompound("Out")); shownAmount = t.getInt("Shown"); shownOut = t.getInt("ShownOut"); }

    @Override public boolean addToGoggleTooltip(List<Component> tip, boolean sneaking) {
        super.addToGoggleTooltip(tip, sneaking);
        boolean on = getBlockState().hasProperty(WaterFilterBlock.ACTIVE) && getBlockState().getValue(WaterFilterBlock.ACTIVE);
        tip.add(Component.literal("    ").append(Component.translatable(on ? "goggle.encroach.water_filter.on" : "goggle.encroach.water_filter.off")).withStyle(on ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        tip.add(Component.literal("    ").append(Component.translatable("goggle.encroach.water_filter.water", tank.getFluidAmount(), tank.getCapacity())).withStyle(ChatFormatting.DARK_AQUA));
        tip.add(Component.literal("    ").append(Component.translatable("goggle.encroach.water_filter.clean", out.getFluidAmount(), out.getCapacity())).withStyle(ChatFormatting.AQUA));
        if (getSpeed() == 0) tip.add(Component.literal("    ").append(Component.translatable("goggle.encroach.water_filter.need_cog")).withStyle(ChatFormatting.GOLD));
        if (tank.isEmpty()) tip.add(Component.literal("    ").append(Component.translatable("goggle.encroach.water_filter.need_pipe")).withStyle(ChatFormatting.GOLD));
        return true;
    }
}
