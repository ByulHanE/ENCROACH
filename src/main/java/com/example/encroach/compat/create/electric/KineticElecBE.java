package com.example.encroach.compat.create.electric;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 회전 발전기 · 전기 모터 블록 엔티티 (12/8).
 *  회전 발전기: Create 회전을 받아 전기를 만듦 — |RPM| × 0.25 FE/t, 부하 8 su/RPM (과부하면 0)
 *  전기 모터: 전기로 Create 회전을 만듦 — RPM × 1 FE/t 를 쓰고 16 su/RPM 을 냄 (전기가 모자라면 멈춤)
 *  → 모터로 돌려 발전기로 다시 받으면 손해 (영구 기관 안 됨)
 */
public class KineticElecBE extends GeneratingKineticBlockEntity implements ElecHolder {
    public static final int[] SPEEDS = {16, 32, 64, 128, 256};
    public final boolean motor;
    public final ElecNode node;
    public int speedIdx = 2, dir = 1;
    public boolean running;
    private int starve;

    public KineticElecBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        motor = state.getBlock() instanceof KineticGenBlock k && k.motor;
        node = new ElecNode(this, Spec.KINETIC_GEN);
    }
    @Override public ElecNode node() { return node; }
    @Override public BlockPos pos() { return worldPosition; }
    @Override public Direction facing() { return getBlockState().getValue(DirectionalKineticBlock.FACING); }
    @Override public void changed() { setChanged(); sendData(); }

    @Override public void initialize() { super.initialize(); if (level != null && level.isClientSide) ElecClientHooks.track(this); if (motor && level != null && !level.isClientSide) updateGeneratedRotation(); }
    @Override public void remove() { super.remove(); if (level != null && level.isClientSide) ElecClientHooks.untrack(this); }

    public int rpm() { return SPEEDS[Math.max(0, Math.min(SPEEDS.length - 1, speedIdx))]; }
    @Override public float getGeneratedSpeed() { return motor && running ? convertToDirection(rpm() * dir, facing()) : 0; }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;
        if (motor) {
            boolean was = running;
            if (node.use(rpm())) { starve = 0; running = true; }
            else if (running && ++starve > 10) running = false;
            else if (!running && node.energy >= rpm() * 20) running = true;                        // 1초 치 모이면 다시 돎
            if (running != was) { updateGeneratedRotation(); changed(); }
        } else if (getSpeed() != 0 && !isOverStressed()) {
            node.produce(Math.max(1, Math.round(Math.abs(getSpeed()) * 0.25F)));
        }
        node.tick(level, !motor);
        if (node.dirty && level.getGameTime() % 40 == 0) { node.dirty = false; setChanged(); sendData(); }
    }

    void cycleSpeed(Player p) {
        if (p.isShiftKeyDown()) dir = -dir; else speedIdx = (speedIdx + 1) % SPEEDS.length;
        level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, 1.4F);
        if (running) updateGeneratedRotation();
        changed();
        p.displayClientMessage(status(), true);
    }

    public Component status() {
        String s = motor ? "  " + rpm() * dir + " RPM · " + rpm() + " FE/t · " + Component.translatable(running ? "message.encroach.elec.running" : "message.encroach.elec.stopped").getString()
                : "  " + Math.round(Math.abs(getSpeed()) * 0.25F) + " FE/t" + (isOverStressed() ? " · " + Component.translatable("message.encroach.elec.overstressed").getString() : "");
        return getBlockState().getBlock().getName().copy().withStyle(ChatFormatting.GOLD)
                .append(Component.literal("  " + Electric.fmt(node.energy) + " FE" + s).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tip, boolean sneaking) {
        super.addToGoggleTooltip(tip, sneaking);                                                     // Create 회전 · 부하 정보
        Electric.goggle(tip, getBlockState().getBlock().getName(), node);
        tip.add(Component.literal("    ").append(motor
                ? Component.translatable("goggles.encroach.elec.motor", rpm() * dir, rpm(), Component.translatable(running ? "message.encroach.elec.running" : "message.encroach.elec.stopped"))
                : Component.translatable("goggles.encroach.elec.kgen", Math.round(Math.abs(getSpeed()) * 0.25F))).withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider reg, boolean client) {
        super.write(tag, reg, client);
        node.save(tag);
        tag.putInt("Speed", speedIdx); tag.putInt("Dir", dir); tag.putBoolean("Running", running);
    }
    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider reg, boolean client) {
        super.read(tag, reg, client);
        node.load(tag);
        speedIdx = tag.contains("Speed") ? tag.getInt("Speed") : 2; dir = tag.getInt("Dir") == -1 ? -1 : 1; running = tag.getBoolean("Running");
    }
}
