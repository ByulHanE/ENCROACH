package com.example.encroach.compat.create.electric;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** 전기 기기 블록 엔티티 공통 (일반 기기 DeviceBE · Create 발전기 · 모터) */
public interface ElecHolder {
    ElecNode node();
    BlockPos pos();
    Direction facing();
    /** 전선 · 저장 바뀜 → 저장 + 화면 동기화 */
    void changed();
}
