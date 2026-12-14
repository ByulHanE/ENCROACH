package com.example.encroach.ic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 인터체인지 전력 (12/13 · 구조물 단계 B-5): 정전된 채 버려진 몰. 발전소 ★전력 복구 레버를 우클릭하면
 * 몰 1·2층과 지하 주차장의 천장 조명만 켜짐 (에스컬레이터 · 셔터는 계속 꺼짐). 다시 우클릭하면 꺼짐.
 * 조명 자리는 건물을 지을 때 기록 (IcShell) — 세계에 하나뿐인 구조물이라 저장 자료도 하나 (overworld).
 * 켜고 끄기는 틱마다 PER_TICK 개씩 (조명 2천여 개, 빛 계산이 몰리지 않게).
 */
public final class IcPower extends SavedData {
    private static final String NAME = "encroach_interchange_power";
    public static final int PER_TICK = 80;

    private long[] lamps = new long[0];
    private boolean powered;
    private final transient List<Long> pending = new ArrayList<>();

    public static IcPower get(ServerLevel l) {
        return l.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(IcPower::new, IcPower::load, null), NAME);
    }
    private static IcPower load(CompoundTag t, HolderLookup.Provider r) {
        IcPower d = new IcPower(); d.lamps = t.getLongArray("lamps"); d.powered = t.getBoolean("powered"); return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putLongArray("lamps", lamps); t.putBoolean("powered", powered); return t;
    }

    /** 새로 지을 때: 조명 목록을 비우고 정전 상태로 */
    public void reset(List<BlockPos> list) {
        lamps = list.stream().mapToLong(BlockPos::asLong).toArray(); powered = false; pending.clear(); setDirty();
    }
    public int lampCount() { return lamps.length; }
    public boolean powered() { return powered; }

    // ---------------------------------------------------------------- 켜고 끄기 (나눠서)
    private static ServerLevel jobLevel;
    private static boolean jobOn;
    private static int jobNext = -1;

    public static String toggle(ServerLevel l) {
        IcPower d = get(l);
        if (d.lamps.length == 0) d.reset(IcGen.lamps());                         // v10: 월드 생성 때 미리 놓인 조명 자리 (처음 한 번)
        if (d.lamps.length == 0) return "연결된 조명이 없음";
        d.powered = !d.powered; d.setDirty();
        jobLevel = l.getServer().overworld(); jobOn = d.powered; jobNext = 0;
        return d.powered ? "전력 복구 — 몰과 지하 주차장 조명 " + d.lamps.length + "개가 켜집니다" : "전력 차단 — 조명이 꺼집니다";
    }

    public static void onServerTick(ServerTickEvent.Post e) {
        if (jobNext < 0 || jobLevel == null) return;
        IcPower d = get(jobLevel);
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int end = Math.min(d.lamps.length, jobNext + PER_TICK);
        for (int i = jobNext; i < end; i++) {
            m.set(d.lamps[i]);
            BlockState st = jobLevel.getBlockState(m);
            if (!(st.getBlock() instanceof IcLightBlock)) continue;                // 부서진 조명은 건너뜀
            if (st.getValue(IcLightBlock.LIT) != jobOn) jobLevel.setBlock(m, st.setValue(IcLightBlock.LIT, jobOn), Block.UPDATE_CLIENTS);
        }
        jobNext = end;
        if (jobNext >= d.lamps.length) { jobNext = -1; jobLevel = null; }
    }

    /** 레버 패널(오브젝트)을 우클릭 → 전력 켜고 끄기 */
    public static void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
        if (e.getLevel().isClientSide()) return;
        var en = IcBlocks.BY_KEY.get("ic_power_lever");
        if (en == null || !e.getLevel().getBlockState(e.getPos()).is(en.block.get())) return;
        if (!(e.getLevel() instanceof ServerLevel sl)) return;
        String msg = toggle(sl);
        boolean on = get(sl).powered();
        sl.playSound(null, e.getPos(), on ? SoundEvents.LEVER_CLICK : SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 1.0F, on ? 0.6F : 0.5F);
        if (on) sl.playSound(null, e.getPos(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.6F, 0.7F);
        // v10 (사용자 12/13): 화면 안내 문구는 띄우지 않음 — 소리만
        e.setCanceled(true); e.setCancellationResult(InteractionResult.SUCCESS);
    }
}
