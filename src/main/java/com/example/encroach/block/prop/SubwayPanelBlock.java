package com.example.encroach.block.prop;

import com.example.encroach.world.city.CityPlan;
import com.example.encroach.world.city.Subway;
import com.example.encroach.world.city.TownGen;
import com.example.encroach.world.geo.Places;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 지하철 전력 제어반: 누르면 이 역이 있는 노선의 선로 두 줄을 Create 철도망에 등록함 (= 열차를 조립·운행할 수 있게 됨).
 * 세계 생성 때 놓인 Create 선로는 아직 철도망(그래프)에 없음 — 생성 중에 등록하면 노선 전체 청크를 한꺼번에 불러와야 해서
 * 플레이어가 고른 때에 한 노선씩 등록함. Create 는 컴파일 의존성이 아니라서 리플렉션으로 부름.
 */
public class SubwayPanelBlock extends PropBlock {
    public SubwayPanelBlock(Properties p, double[][] boxes) { super(p, boxes); }

    static final Set<String> DONE = ConcurrentHashMap.newKeySet();

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        int x = pos.getX(), z = pos.getZ();
        Subway.Sys sys; int dy;
        if (CityPlan.qw(x, z) >= 0.5) { sys = Subway.sys(com.example.encroach.world.city.CityBuild.quarantineCtx()); dy = 0; }
        else {
            Places.City c = Places.settlement(x, z);
            if (c == null) { player.displayClientMessage(Component.literal("이 근처엔 지하철 노선이 없음"), true); return InteractionResult.SUCCESS; }
            sys = Subway.sys(TownGen.ctxOf(c)); dy = sys.sub;
        }
        Subway.Line L = Subway.lineAt(sys, x, z);
        if (L == null) { player.displayClientMessage(Component.literal("이 근처엔 지하철 노선이 없음"), true); return InteractionResult.SUCCESS; }
        String key = level.dimension().location() + "/" + sys.key + "/" + L.ns + "/" + L.c;
        String name = Subway.COLOR_KO[L.color] + " 노선";
        Method m = railMethod();
        if (m == null) {
            player.displayClientMessage(Component.literal(name + ": Create 모드가 없어 일반 레일 노선입니다 (전동 레일 + 레드스톤 블록)"), false);
            return InteractionResult.SUCCESS;
        }
        if (!DONE.add(key)) { player.displayClientMessage(Component.literal(name + ": 이미 전원이 들어와 있음"), true); return InteractionResult.SUCCESS; }
        player.displayClientMessage(Component.literal(name + " 선로 전원 복구 중… (노선 전체를 불러오느라 잠시 멈출 수 있음)"), false);
        int ok = 0;
        for (int[] s : Subway.trackSeeds(L)) {
            BlockPos p = new BlockPos(s[0], s[1] + dy, s[2]);
            try {
                BlockState st = level.getBlockState(p);
                if (st.isAir()) continue;
                m.invoke(null, level, p, st);
                ok++;
            } catch (Throwable e) {
                org.slf4j.LoggerFactory.getLogger("encroach").warn("subway power: {}", e.toString());
            }
        }
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.8F, 1.2F);
        player.displayClientMessage(Component.literal(name + ": 선로 " + ok + "줄 전원 복구 완료 — 승강장 선로에 Create '열차 역'을 놓고 열차를 조립하세요"), false);
        if (ok == 0) DONE.remove(key);
        return InteractionResult.SUCCESS;
    }

    static Method cached; static boolean looked;
    static synchronized Method railMethod() {
        if (looked) return cached;
        looked = true;
        try {
            Class<?> tp = Class.forName("com.simibubi.create.content.trains.track.TrackPropagator");
            for (Method m : tp.getMethods()) if (m.getName().equals("onRailAdded") && m.getParameterCount() == 3) { cached = m; break; }
        } catch (Throwable ignored) {}
        return cached;
    }
}
