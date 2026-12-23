package com.example.encroach.gangmark;

import com.example.encroach.crow.CrowMarkBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 갱단 상징 마크 (12/12): 벽에 칠한 32x32 그림 (까마귀 표식과 같은 얇은 판 · 부딪힘 없음 · 부숴도 아무것도 안 나옴).
 * 무작위 틱으로 바램 — 플레이어 근처에서 평균 사흘쯤에 4단계를 거쳐 지워짐 (기본 무작위 틱 속도 3 기준).
 */
public class GangMarkBlock extends CrowMarkBlock {
    /** 무작위 틱 하나당 한 단계 바랠 확률 — 블록 하나는 평균 1365틱마다 뽑히므로 단계당 약 18000틱 (사흘 / 4) */
    static final float FADE = 0.076F;

    public GangMarkBlock(Properties p) { super(p); }

    @Override protected boolean isRandomlyTicking(BlockState s) { return true; }

    @Override
    protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
        if (r.nextFloat() >= FADE) return;
        int st = s.getValue(STAGE);
        if (st >= 3) l.removeBlock(p, false);
        else l.setBlock(p, s.setValue(STAGE, st + 1), 2);
    }
}
