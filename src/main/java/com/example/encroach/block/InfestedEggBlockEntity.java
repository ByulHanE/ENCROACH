package com.example.encroach.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 감염 알의 애니메이션 시각(게임 시간)을 기억하고 클라이언트에 알려 줌. */
public class InfestedEggBlockEntity extends BlockEntity {
    /** 몸부림(터지기 직전) 시작 시각, 없으면 -1 */
    public long agitateStart = -1;
    /** 터진 시각, 없으면 -1 */
    public long burstTime = -1;
    /** 안의 새끼가 이미 기어 나왔나 */
    public boolean spawned = false;

    public InfestedEggBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INFESTED_EGG.get(), pos, state);
    }

    public void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        tag.putLong("agitate", agitateStart); tag.putLong("burst", burstTime); tag.putBoolean("spawned", spawned);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        agitateStart = tag.contains("agitate") ? tag.getLong("agitate") : -1;
        burstTime = tag.contains("burst") ? tag.getLong("burst") : -1;
        spawned = tag.getBoolean("spawned");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider reg) { return saveWithoutMetadata(reg); }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
