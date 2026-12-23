package com.example.encroach.casino;

import com.example.encroach.econ.Currency;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

/**
 * 룰렛 머신 (단말기와 따로): 마지막으로 돌린 시각·결과·최근 기록을 클라이언트로 동기화 → 렌더러·머신 화면이 같은 연출.
 * 당첨 배급표는 휠이 멈추는 순간(6초 뒤) 건 사람에게 줌. 블록 엔티티는 아래칸에만.
 */
public class RouletteMachineBlockEntity extends BlockEntity {
    public static final int SPIN_TICKS = 120;                                               // 6초
    public long spinStart = -100000; public int result;
    public int[] hist = new int[0];
    private UUID payTo; private int pay; private boolean paid = true;

    public RouletteMachineBlockEntity(BlockPos pos, BlockState state) { super(CasinoRegistry.MACHINE_BE.get(), pos, state); }

    public boolean busy() { return level != null && level.getGameTime() - spinStart < SPIN_TICKS + 10; }

    public void spin(int n, UUID who, int win) {
        if (level == null) return;
        spinStart = level.getGameTime(); result = n; payTo = who; pay = win; paid = false;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        level.playSound(null, worldPosition.above(), SoundEvents.UI_LOOM_SELECT_PATTERN, SoundSource.BLOCKS, 0.9F, 0.7F);
    }

    public void serverTick() {
        if (paid || level == null || level.getGameTime() - spinStart < SPIN_TICKS) return;
        paid = true;
        int[] h = new int[Math.min(12, hist.length + 1)]; h[0] = result; System.arraycopy(hist, 0, h, 1, h.length - 1); hist = h;
        if (payTo != null && level.getServer() != null) {
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(payTo);
            if (pay > 0) {
                if (p != null) { Currency.give(p, pay); p.displayClientMessage(Component.translatable("message.encroach.machine.win", result, pay), true); }
                level.playSound(null, worldPosition.above(), SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.8F, 1.3F);
            } else {
                if (p != null) p.displayClientMessage(Component.translatable("message.encroach.machine.lose", result), true);
                level.playSound(null, worldPosition.above(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 0.6F, 0.6F);
            }
        }
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider reg) {
        super.saveAdditional(t, reg); t.putLong("spin", spinStart); t.putInt("res", result); t.putIntArray("hist", hist);
        t.putBoolean("paid", paid); t.putInt("pay", pay); if (payTo != null) t.putUUID("payTo", payTo);
    }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider reg) {
        super.loadAdditional(t, reg); spinStart = t.getLong("spin"); result = t.getInt("res"); hist = t.getIntArray("hist");
        paid = !t.contains("paid") || t.getBoolean("paid"); pay = t.getInt("pay"); payTo = t.hasUUID("payTo") ? t.getUUID("payTo") : null;
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider reg) {
        CompoundTag t = new CompoundTag(); t.putLong("spin", spinStart); t.putInt("res", result); t.putIntArray("hist", hist); return t;
    }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    public AABB getRenderBoundingBox() { return new AABB(worldPosition).expandTowards(0, 1, 0).inflate(0.2); }
}
