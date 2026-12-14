package com.example.encroach.command;

import com.example.encroach.core.EncroachData;
import com.example.encroach.item.GaugeItem;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * 테스트용 명령어(관리자 권한 2 필요).
 * /encroach ai [대상]     (2-4 J) 감염체 상태 기계 기록 — 최근 20번 전환과 이유 (대상 없으면 바라보는 몹)
 * /encroach info          지금 단계와 점수
 * /encroach phase <0~8>   단계를 바로 바꿈
 * /encroach points <수>   점수를 더함(음수면 뺌)
 * /encroach map scan <id> [반경]  (테스트) 지금 서 있는 곳 둘레를 지역 지도로 확보 — 단말기 [F3] 에서 열람
 * /encroach map clear     확보한 지역 지도를 모두 지움
 */
public final class EncroachCommand {
    /** /encroach water settle (12/10 · 73) */
    private static int settle(net.minecraft.commands.CommandSourceStack src, int r) {
        if (!com.example.encroach.water.FiniteWater.on()) { src.sendFailure(Component.translatable("message.encroach.water.status_off")); return 0; }
        int n = com.example.encroach.water.FiniteWater.settle(src.getLevel(), net.minecraft.core.BlockPos.containing(src.getPosition()), r);
        src.sendSuccess(() -> Component.translatable("message.encroach.water.settle", n, r), true);
        return n;
    }

    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("encroach").requires(s -> s.hasPermission(2))
                .then(Commands.literal("contaminate").executes(c -> {                // 시험용: 내 음식 1~3칸을 오염
                    int n = com.example.encroach.core.Contamination.contaminate(c.getSource().getPlayerOrException(), c.getSource().getLevel().getRandom());
                    c.getSource().sendSuccess(() -> Component.literal("Contaminated slots: " + n), false); return n; }))
                .then(Commands.literal("sanity")                                     // 정신력 (요구 #179): 보기 · 정하기 (시험용)
                        .then(Commands.literal("get").executes(c -> {
                            var pl = c.getSource().getPlayerOrException();
                            float v = com.example.encroach.core.Sanity.get(pl);
                            c.getSource().sendSuccess(() -> Component.literal(String.format("Sanity: %.1f (tier %d)", v, com.example.encroach.core.Sanity.tierOf(v))), false); return 1; }))
                        .then(Commands.literal("set").then(Commands.argument("value", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0, 100)).executes(c -> {
                            var pl = c.getSource().getPlayerOrException();
                            float v = com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "value");
                            com.example.encroach.core.Sanity.set(pl, v);
                            c.getSource().sendSuccess(() -> Component.literal("Sanity set: " + v), true); return 1; }))))
                .then(Commands.literal("mapchip")                                    // 지역 지도 칩 받기 (요구 #187): 인자 없음 = 지금 자리 도시, 숫자 = 도시 id
                        .executes(c -> { var pl = c.getSource().getPlayerOrException();
                            var city = com.example.encroach.world.city.RegionMap.nearest(pl.getBlockX(), pl.getBlockZ());
                            pl.getInventory().add(com.example.encroach.item.MapChipItem.of(city));
                            c.getSource().sendSuccess(() -> Component.literal("Map chip: " + city.en + " (#" + city.id + ")"), false); return 1; })
                        .then(Commands.argument("city", IntegerArgumentType.integer(1, 999)).executes(c -> { var pl = c.getSource().getPlayerOrException();
                            var city = com.example.encroach.world.city.RegionMap.city(IntegerArgumentType.getInteger(c, "city"));
                            if (city == null) { c.getSource().sendFailure(Component.literal("No city with that id")); return 0; }
                            pl.getInventory().add(com.example.encroach.item.MapChipItem.of(city));
                            c.getSource().sendSuccess(() -> Component.literal("Map chip: " + city.en + " (#" + city.id + ")"), false); return 1; })))
                .then(Commands.literal("spawnmap")                                   // 시작 위치 선택 지도 다시 열기 (요구 #186)
                        .executes(c -> { com.example.encroach.core.SpawnChoice.open(c.getSource().getPlayerOrException()); return 1; })
                        .then(Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players()).executes(c -> {
                            var ps = net.minecraft.commands.arguments.EntityArgument.getPlayers(c, "targets");
                            for (var pl : ps) com.example.encroach.core.SpawnChoice.open(pl);
                            c.getSource().sendSuccess(() -> Component.literal("Spawn map opened: " + ps.size()), true); return ps.size(); })))
                .then(Commands.literal("water")                                      // 유한한 물 켜기 · 끄기 · 상태 (12/10 · 72) — encroach-water.toml 에 저장
                        .executes(c -> { boolean on = com.example.encroach.water.FiniteWater.on();
                            c.getSource().sendSuccess(() -> Component.translatable(on ? "message.encroach.water.status_on" : "message.encroach.water.status_off"), false); return on ? 1 : 0; })
                        .then(Commands.literal("on").executes(c -> com.example.encroach.water.FiniteWater.toggle(c.getSource(), true)))
                        .then(Commands.literal("off").executes(c -> com.example.encroach.water.FiniteWater.toggle(c.getSource(), false)))
                        .then(Commands.literal("settle")                             // 멈춰 있는 물 깨우기 (12/10 · 73)
                                .executes(c -> settle(c.getSource(), 32))
                                .then(Commands.argument("radius", IntegerArgumentType.integer(1, 96)).executes(c -> settle(c.getSource(), IntegerArgumentType.getInteger(c, "radius"))))))
                .then(Commands.literal("supply")                                     // 보급 이벤트 (12/9 · 63): 바로 부르기 · 취소 (시험용)
                        .then(Commands.literal("now").executes(c -> {
                            var sl = c.getSource().getServer().overworld();
                            var d = com.example.encroach.supply.SupplyData.get(c.getSource().getServer());
                            if (d.active()) { c.getSource().sendFailure(Component.literal("Supply drop already running (cancel first)")); return 0; }
                            var by = c.getSource().getPlayer();
                            boolean ok = com.example.encroach.supply.SupplyEvents.start(sl, d, by != null && by.level() == sl ? by : null);
                            if (!ok) { c.getSource().sendFailure(Component.literal("No listener (stand in the overworld or near a powered radio)")); return 0; }
                            c.getSource().sendSuccess(() -> Component.literal("Supply drop: " + d.x + ", " + d.z), true); return 1; }))
                        .then(Commands.literal("cancel").executes(c -> {
                            com.example.encroach.supply.SupplyEvents.cancel(c.getSource().getServer().overworld());
                            c.getSource().sendSuccess(() -> Component.literal("Supply drop cancelled"), true); return 1; })))
                .then(Commands.literal("gang")                                       // 갱단 잿빛 이빨 (12/11, 시험용): spawn = 눈앞 12칸에 약탈조 · decoy = 미끼 포함
                        .then(Commands.literal("spawn").executes(c -> gang(c.getSource(), false)))
                        .then(Commands.literal("decoy").executes(c -> gang(c.getSource(), true))))
                .then(Commands.literal("ic")                                         // 인터체인지 오브젝트 (12/13): 내 앞 2칸에 놓기 (앞이 나를 봄) · 조립 블록은 길이
                        .then(Commands.literal("place").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(com.example.encroach.ic.IcBlocks.BY_KEY.keySet(), b))
                                .executes(c -> icPlace(c.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name"), 0))
                                .then(Commands.argument("length", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 64))
                                        .executes(c -> icPlace(c.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "length"))))))
                        .then(Commands.literal("build")                                     // 건물 뼈대 (12/13 · B-2): 안내 → confirm 으로 짓기 · stop
                                .executes(c -> { c.getSource().sendSuccess(() -> Component.literal(com.example.encroach.ic.IcShell.info()), false); return 1; })
                                .then(Commands.literal("confirm").executes(c -> { String m = com.example.encroach.ic.IcShell.start(c.getSource().getPlayerOrException());
                                    c.getSource().sendSuccess(() -> Component.literal(m), true); return 1; }))
                                .then(Commands.literal("objects").executes(c -> { String m = com.example.encroach.ic.IcShell.startObjects(c.getSource().getPlayerOrException());
                                    c.getSource().sendSuccess(() -> Component.literal(m), true); return 1; }))
                                .then(Commands.literal("stop").executes(c -> { String m = com.example.encroach.ic.IcShell.stop();
                                    c.getSource().sendSuccess(() -> Component.literal(m), true); return 1; })))
                        .then(Commands.literal("where").executes(c -> { String m = com.example.encroach.ic.IcWorld.where(c.getSource().getLevel());   // 세계에 정해진 인터체인지 자리 (12/13)
                            c.getSource().sendSuccess(() -> Component.literal(m), false); return 1; }))
                        .then(Commands.literal("gallery").executes(c -> {                  // 전시장: 112종을 남쪽으로 줄지어 (앞 = 북 · 조립 블록은 7칸)
                            var pl = c.getSource().getPlayerOrException();
                            net.minecraft.core.BlockPos base = pl.blockPosition().offset(2, 0, 2);
                            int x = 0, z = 0, rowD = 0, n = 0;
                            for (var en : com.example.encroach.ic.IcBlocks.ALL) {
                                int w = en.kit() ? 7 : en.w, d = en.d;
                                if (x + w > 64) { x = 0; z += rowD + 3; rowD = 0; }
                                n += com.example.encroach.ic.IcBlocks.place(pl.serverLevel(), base.offset(x, 0, z), net.minecraft.core.Direction.NORTH, en, en.kit() ? 7 : 0);
                                x += w + 2; rowD = Math.max(rowD, d);
                            }
                            int nn = n; c.getSource().sendSuccess(() -> Component.literal("인터체인지 전시장: " + com.example.encroach.ic.IcBlocks.ALL.size() + "종 · " + nn + "칸 (남동쪽)"), false);
                            return nn; })))
                .then(Commands.literal("vida")                                       // 보스 비다 (12/13 애니메이션 시험): 32칸 안 비다에게 자세 · 동작
                        .then(Commands.literal("pose").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.List.of("low", "rushfire", "rush", "aim", "slide", "kneel"), b))
                                .executes(c -> { var pl = c.getSource().getPlayerOrException();
                                    int k = java.util.List.of("low", "rushfire", "rush", "aim", "slide", "kneel").indexOf(com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name"));
                                    if (k < 0) { c.getSource().sendFailure(Component.literal("low · rushfire · rush · aim · slide · kneel")); return 0; }
                                    var list = pl.serverLevel().getEntitiesOfClass(com.example.encroach.entity.npc.PmcEntity.class, pl.getBoundingBox().inflate(32), w -> w.boss());
                                    for (var w : list) com.example.encroach.entity.npc.Vida.testPose(w, k);
                                    c.getSource().sendSuccess(() -> Component.literal("Vida x" + list.size() + " pose " + k), false); return list.size(); })))
                        .then(Commands.literal("act").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.List.of("shrug", "reload", "slide", "nade", "fall"), b))
                                .executes(c -> { var pl = c.getSource().getPlayerOrException();
                                    String n = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name").toUpperCase(java.util.Locale.ROOT);
                                    com.example.encroach.entity.npc.PmcAction a;
                                    try { a = com.example.encroach.entity.npc.PmcAction.valueOf("GANG_VIDA_" + n); } catch (IllegalArgumentException ex) { c.getSource().sendFailure(Component.literal("shrug · reload · slide · nade · fall")); return 0; }
                                    var list = pl.serverLevel().getEntitiesOfClass(com.example.encroach.entity.npc.PmcEntity.class, pl.getBoundingBox().inflate(32), w -> w.boss());
                                    for (var w : list) w.testAction(a);
                                    c.getSource().sendSuccess(() -> Component.literal("Vida x" + list.size() + " -> " + a.name()), false); return list.size(); }))))
                .then(Commands.literal("vigil")                                      // 비질리아 (12/12, 시험용): spawn = 눈앞 12칸에 한 무리 · props = 우리 · 제단 · 팻말 · 걸개를 내 앞에
                        .then(Commands.literal("spawn").executes(c -> { var pl = c.getSource().getPlayerOrException(); var sl = pl.serverLevel();
                            var lk = pl.getLookAngle().multiply(1, 0, 1).normalize().scale(12);
                            var at = net.minecraft.core.BlockPos.containing(pl.getX() + lk.x, pl.getY(), pl.getZ() + lk.z);
                            int n = com.example.encroach.entity.npc.Gang.spawnVigil(sl, at, sl.random).size();
                            c.getSource().sendSuccess(() -> Component.literal("Vigilia: " + n + " spawned"), false); return n; }))
                        .then(Commands.literal("act").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())   // 애니메이션 확인 (12/12): 24칸 안 비질리아가 한 번
                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.List.of("welcome", "pray", "preach", "bell", "unchain", "throw", "bless", "collapse"), b))
                                .executes(c -> { var pl = c.getSource().getPlayerOrException();
                                    String n = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name").toUpperCase(java.util.Locale.ROOT);
                                    com.example.encroach.entity.npc.PmcAction a;
                                    try { a = com.example.encroach.entity.npc.PmcAction.valueOf("GANG_VIGIL_" + n); } catch (IllegalArgumentException ex) { c.getSource().sendFailure(Component.literal("welcome · pray · preach · bell · unchain · throw · bless · collapse")); return 0; }
                                    var list = pl.serverLevel().getEntitiesOfClass(com.example.encroach.entity.npc.PmcEntity.class, pl.getBoundingBox().inflate(24), w -> w.vigil());
                                    for (var w : list) w.testAction(a);
                                    c.getSource().sendSuccess(() -> Component.literal("Vigilia x" + list.size() + " -> " + a.name()), false); return list.size(); })))
                        .then(Commands.literal("shelter").executes(c -> { var pl = c.getSource().getPlayerOrException();   // 쉼터 방송 (12/12): 40칸 안 건물을 바로 쉼터로
                            String r = com.example.encroach.vigil.VigilMod.test(pl); c.getSource().sendSuccess(() -> Component.literal("Vigilia shelter: " + r), false); return 1; }))
                        .then(Commands.literal("shelter_clear").executes(c -> { int n = com.example.encroach.vigil.VigilMod.clear(c.getSource().getLevel());
                            c.getSource().sendSuccess(() -> Component.literal("Vigilia shelters cleared: " + n), false); return n; }))
                        .then(Commands.literal("props").executes(c -> { var pl = c.getSource().getPlayerOrException(); var sl = pl.serverLevel();
                            var f = pl.getDirection(); var side = f.getClockWise(); var base = pl.blockPosition().relative(f, 3);
                            var face = f.getOpposite();                                   // 정면이 나를 봄
                            int ok = 0;
                            if (com.example.encroach.vigil.VigilBlocks.place(sl, base.relative(side, -5), face, com.example.encroach.vigil.VigilBlocks.CAGE.get())) ok++;
                            if (com.example.encroach.vigil.VigilBlocks.place(sl, base.relative(side, -1), face, com.example.encroach.vigil.VigilBlocks.ALTAR.get())) ok++;
                            if (com.example.encroach.vigil.VigilBlocks.place(sl, base.relative(side, 2), face, com.example.encroach.vigil.VigilBlocks.SIGN.get())) ok++;
                            if (com.example.encroach.vigil.VigilBlocks.place(sl, base.relative(side, 4), face, com.example.encroach.vigil.VigilBlocks.HANGING.get())) ok++;
                            int n = ok; c.getSource().sendSuccess(() -> Component.literal("Vigilia props: " + n + "/4 placed"), false); return n; })))
                .then(Commands.literal("fang")                                       // 굶주린 송곳니 (12/12, 시험용): spawn = 눈앞 12칸에 한 무리 · props = 덫 · 미끼 블록 · hunt = 근처에 사냥터 · status · clear
                        .then(Commands.literal("spawn").executes(c -> { var pl = c.getSource().getPlayerOrException(); var sl = pl.serverLevel();
                            var lk = pl.getLookAngle().multiply(1, 0, 1).normalize().scale(12);
                            var at = net.minecraft.core.BlockPos.containing(pl.getX() + lk.x, pl.getY(), pl.getZ() + lk.z);
                            int n = com.example.encroach.entity.npc.Gang.spawnFang(sl, at, sl.random).size();
                            c.getSource().sendSuccess(() -> Component.literal("Hungry Fang: " + n + " spawned"), false); return n; }))
                        .then(Commands.literal("act").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())   // 애니메이션 확인 (12/12): 24칸 안 굶주린 송곳니가 한 번
                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.List.of("horn", "drive", "press", "throw", "set_trap", "lurk", "flinch"), b))
                                .executes(c -> { var pl = c.getSource().getPlayerOrException();
                                    String n = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name").toUpperCase(java.util.Locale.ROOT);
                                    com.example.encroach.entity.npc.PmcAction a;
                                    try { a = com.example.encroach.entity.npc.PmcAction.valueOf("GANG_FANG_" + n); } catch (IllegalArgumentException ex) { c.getSource().sendFailure(Component.literal("horn · drive · press · throw · set_trap · lurk · flinch")); return 0; }
                                    var list = pl.serverLevel().getEntitiesOfClass(com.example.encroach.entity.npc.PmcEntity.class, pl.getBoundingBox().inflate(24), w -> w.fang());
                                    for (var w : list) w.testAction(a);
                                    c.getSource().sendSuccess(() -> Component.literal("Hungry Fang x" + list.size() + " -> " + a.name()), false); return list.size(); })))
                        .then(Commands.literal("props").executes(c -> { var pl = c.getSource().getPlayerOrException(); var sl = pl.serverLevel();
                            var f = pl.getDirection(); var side = f.getClockWise(); var base = pl.blockPosition().relative(f, 3);
                            var bs = java.util.List.of(com.example.encroach.fang.FangBlocks.BEAR_TRAP, com.example.encroach.fang.FangBlocks.SNARE, com.example.encroach.fang.FangBlocks.MARKER_KNOT,
                                    com.example.encroach.fang.FangBlocks.MARKER_BONES, com.example.encroach.fang.FangBlocks.MEAT_BAIT, com.example.encroach.fang.FangBlocks.FAKE_CRATE, com.example.encroach.fang.FangBlocks.SMOKE_DRUM);
                            int i = -3;
                            for (var b : bs) { sl.setBlock(base.relative(side, i * 2), b.get().defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, f.getOpposite()), 3); i++; }
                            c.getSource().sendSuccess(() -> Component.literal("Hungry Fang props placed"), false); return 1; }))
                        .then(Commands.literal("hunt").executes(c -> { var pl = c.getSource().getPlayerOrException(); var l = pl.serverLevel();   // 사냥터 (12/12 AI 단계): 근처 40~70칸 흙 · 풀밭에 바로 (낮이면 반나절)
                            var h = com.example.encroach.fang.FangMod.start(l, com.example.encroach.fang.FangData.get(l.getServer()), pl, 40, 70, true);
                            c.getSource().sendSuccess(() -> Component.literal(h == null ? "Hungry Fang: no open dirt/grass 40~70 blocks away (outside town)" : "Hungry Fang hunt #" + h.id + " at " + h.crate().toShortString() + " (crew " + h.crew.size() + ", traps " + h.traps.size() + ")"), false); return h == null ? 0 : 1; }))
                        .then(Commands.literal("status").executes(c -> { var l = c.getSource().getPlayerOrException().serverLevel();
                            for (String line : com.example.encroach.fang.FangMod.status(l)) c.getSource().sendSuccess(() -> Component.literal(line), false); return 1; }))
                        .then(Commands.literal("clear").executes(c -> { var l = c.getSource().getPlayerOrException().serverLevel();
                            int n = com.example.encroach.fang.FangMod.clearAll(l);
                            c.getSource().sendSuccess(() -> Component.literal("Hungry Fang hunts cleared: " + n), false); return n; })))
                .then(Commands.literal("wheel")                                      // 녹슨 바퀴 (12/12, 시험용): act <동작> = 24칸 안 녹슨 바퀴가 동작을 한 번 함 · checkpoint = 근처(24~80칸) 길에 검문소 · status · clear
                        .then(Commands.literal("checkpoint").executes(c -> { var pl = c.getSource().getPlayerOrException(); var l = pl.serverLevel();
                            var cp = com.example.encroach.wheel.WheelMod.start(l, com.example.encroach.wheel.WheelData.get(l.getServer()), pl, 24, 80, true);
                            c.getSource().sendSuccess(() -> Component.literal(cp == null ? "Rusty Wheel: no straight paved road 24~80 blocks away" : "Rusty Wheel checkpoint #" + cp.id + " at " + cp.center().toShortString() + " (crew " + cp.crew.size() + ")"), false); return cp == null ? 0 : 1; }))
                        .then(Commands.literal("status").executes(c -> { var l = c.getSource().getLevel();
                            for (String line : com.example.encroach.wheel.WheelMod.status(l.getServer().overworld(), c.getSource().getPlayer())) c.getSource().sendSuccess(() -> Component.literal(line), false); return 1; }))
                        .then(Commands.literal("clear").executes(c -> { int n = com.example.encroach.wheel.WheelMod.clearAll(c.getSource().getServer().overworld());
                            c.getSource().sendSuccess(() -> Component.literal("Rusty Wheel checkpoints cleared: " + n), true); return n; }))
                        .then(Commands.literal("act").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.List.of("block", "haggle", "wave", "signal", "cover", "snipe", "fix"), b))
                                .executes(c -> { var pl = c.getSource().getPlayerOrException();
                                    String n = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name").toUpperCase(java.util.Locale.ROOT);
                                    com.example.encroach.entity.npc.PmcAction a;
                                    try { a = com.example.encroach.entity.npc.PmcAction.valueOf("GANG_WHEEL_" + n); } catch (IllegalArgumentException ex) { c.getSource().sendFailure(Component.literal("block · haggle · wave · signal · cover · snipe · fix")); return 0; }
                                    var list = pl.serverLevel().getEntitiesOfClass(com.example.encroach.entity.npc.PmcEntity.class, pl.getBoundingBox().inflate(24), w -> w.wheel());
                                    for (var w : list) w.testAction(a);
                                    c.getSource().sendSuccess(() -> Component.literal("Rusty Wheel x" + list.size() + " -> " + a.name()), false); return list.size(); }))))
                .then(Commands.literal("crow")                                       // 까마귀 우편 (12/11, 시험용): mark = 근처(12~24칸) 벽에 표식 · meet = 바로 정보상이 걸어 나옴 · trust <n> · status · clear
                        .then(Commands.literal("mark").executes(c -> { var pl = c.getSource().getPlayerOrException(); var l = pl.serverLevel();
                            var pos = com.example.encroach.crow.CrowMod.placeNear(l, com.example.encroach.crow.CrowData.get(l.getServer()), pl, l.getGameTime(), 12, 24);
                            c.getSource().sendSuccess(() -> Component.literal(pos == null ? "Crow mark: no wall found nearby" : "Crow mark at " + pos.toShortString()), false); return pos == null ? 0 : 1; }))
                        .then(Commands.literal("meet").executes(c -> { var pl = c.getSource().getPlayerOrException();
                            var cr = com.example.encroach.entity.npc.Crow.spawnFor(pl.serverLevel(), pl, pl.blockPosition());
                            c.getSource().sendSuccess(() -> Component.literal(cr == null ? "Crow: no spot" : "Crow coming"), false); return cr == null ? 0 : 1; }))
                        .then(Commands.literal("trust").then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 99)).executes(c -> {
                            var pl = c.getSource().getPlayerOrException(); var d = com.example.encroach.crow.CrowData.get(pl.server);
                            d.trades.put(pl.getUUID(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n")); d.cut.remove(pl.getUUID()); d.setDirty();
                            c.getSource().sendSuccess(() -> Component.literal("Crow trust: " + d.trust(pl.getUUID())), false); return 1; })))
                        .then(Commands.literal("status").executes(c -> { var pl = c.getSource().getPlayerOrException(); var d = com.example.encroach.crow.CrowData.get(pl.server); long now = pl.serverLevel().getGameTime();
                            String st = "marks " + d.marks.size() + ", next in " + Math.max(0, d.next - now) / 20 + "s, trades " + d.trades(pl.getUUID()) + " (" + d.trust(pl.getUUID()) + ")" + (d.isCut(pl.getUUID(), now) ? ", CUT " + (d.cut.get(pl.getUUID()) - now) / 20 + "s" : "");
                            c.getSource().sendSuccess(() -> Component.literal("Crow: " + st), false); return 1; }))
                        .then(Commands.literal("clear").executes(c -> { var pl = c.getSource().getPlayerOrException(); var d = com.example.encroach.crow.CrowData.get(pl.server);
                            for (var m : d.marks) m.expired = true; d.cut.remove(pl.getUUID()); d.setDirty();
                            c.getSource().sendSuccess(() -> Component.literal("Crow marks cleared"), false); return 1; })))
                .then(Commands.literal("marks")                                      // 갱단 상징 마크 (12/12, 시험용): 둘레 2~8칸 벽 · 나무에 네 갱단 마크를 하나씩
                        .executes(c -> { var pl = c.getSource().getPlayerOrException(); var sl = pl.serverLevel(); var at = pl.blockPosition();
                            int n = 0;
                            for (var b : java.util.List.of(com.example.encroach.gangmark.GangMarks.ASH_TEETH, com.example.encroach.gangmark.GangMarks.RUSTY_WHEEL,
                                    com.example.encroach.gangmark.GangMarks.HUNGRY_FANG, com.example.encroach.gangmark.GangMarks.VIGILIA))
                                n += com.example.encroach.gangmark.GangMarks.paint(sl, b.get(), at, 2, 8, 1, false);
                            final int fn = n; c.getSource().sendSuccess(() -> Component.literal("Gang marks painted: " + fn + " / 4" + (fn < 4 ? " (need walls or trees nearby)" : "")), false); return n; }))
                .then(Commands.literal("npc")                                        // 사람 NPC 공통 바탕 (12/11): info = 바라보는(24칸) · 가장 가까운(8칸) NPC 의 사기 · 성향 · 감각 · 기억
                        .then(Commands.literal("info").executes(c -> com.example.encroach.entity.npc.NpcMind.info(c.getSource().getPlayerOrException()))))
                .then(Commands.literal("blockade")                                   // 방역 봉쇄선 (12/11): now = 예보부터 · here = 내 자리 가운데로 바로 · stop · status (시험용)
                        .then(Commands.literal("now").executes(c -> blockade(c.getSource(), false)))
                        .then(Commands.literal("here").executes(c -> blockade(c.getSource(), true)))
                        .then(Commands.literal("stop").executes(c -> {
                            com.example.encroach.quarantine.Blockade.stop(c.getSource().getServer().overworld());
                            c.getSource().sendSuccess(() -> Component.literal("Blockade stopped"), true); return 1; }))
                        .then(Commands.literal("status").executes(c -> {
                            String st = com.example.encroach.quarantine.Blockade.status(c.getSource().getServer().overworld());
                            c.getSource().sendSuccess(() -> Component.literal("Blockade: " + st), false); return 1; })))
                .then(Commands.literal("bite")                                       // 물린 상처 (12/11, 시험용): <부위 0~6> = 그 부위 생상처 · age <분> = 상처 나이 더하기 · clear
                        .then(Commands.literal("clear").executes(c -> { var pl = c.getSource().getPlayerOrException();
                            var s = com.example.encroach.body.Body.state(pl); s.biteMask = 0; s.bandaged = 0; s.dirty = true;
                            c.getSource().sendSuccess(() -> Component.literal("Bites cleared"), false); return 1; }))
                        .then(Commands.literal("age").then(Commands.argument("minutes", IntegerArgumentType.integer(1, 100000)).executes(c -> { var pl = c.getSource().getPlayerOrException();
                            var s = com.example.encroach.body.Body.state(pl); int add = IntegerArgumentType.getInteger(c, "minutes") * 1200;
                            for (int i = 0; i < s.biteAge.length; i++) s.biteAge[i] = (int) Math.min(Integer.MAX_VALUE - 100, (long) s.biteAge[i] + add);
                            s.dirty = true; c.getSource().sendSuccess(() -> Component.literal("Bites aged"), false); return 1; })))
                        .then(Commands.argument("part", IntegerArgumentType.integer(0, 6)).executes(c -> { var pl = c.getSource().getPlayerOrException();
                            var part = com.example.encroach.body.BodyPart.of(IntegerArgumentType.getInteger(c, "part"));
                            com.example.encroach.body.Bite.record(com.example.encroach.body.Body.state(pl), part);
                            c.getSource().sendSuccess(() -> Component.literal("Bitten: " + part.key()), false); return 1; })))
                .then(Commands.literal("rep")                                        // 국가 세력 평판 (12/10 · 77): get · set <값> (시험용)
                        .then(Commands.literal("get").executes(c -> { var pl = c.getSource().getPlayerOrException();
                            int v = com.example.encroach.rep.Reputation.value(pl);
                            c.getSource().sendSuccess(() -> Component.literal("Reputation: " + v + " (").append(com.example.encroach.rep.Reputation.Level.of(v).label()).append(")"), false); return 1; }))
                        .then(Commands.literal("set").then(Commands.argument("value", IntegerArgumentType.integer(-100, 100)).executes(c -> { var pl = c.getSource().getPlayerOrException();
                            com.example.encroach.rep.Reputation.set(pl, IntegerArgumentType.getInteger(c, "value")); return 1; }))))
                .then(Commands.literal("caravan")                                    // 캐러밴 장터 (12/10 · 76): now = 예고 방송 · here = 앞 14칸에 바로 차림 · cancel · status (시험용)
                        .then(Commands.literal("now").executes(c -> caravan(c.getSource(), false)))
                        .then(Commands.literal("here").executes(c -> caravan(c.getSource(), true)))
                        .then(Commands.literal("cancel").executes(c -> {
                            com.example.encroach.caravan.CaravanEvents.cancel(c.getSource().getServer().overworld());
                            c.getSource().sendSuccess(() -> Component.literal("Caravan cancelled"), true); return 1; }))
                        .then(Commands.literal("status").executes(c -> {
                            String st = com.example.encroach.caravan.CaravanEvents.status(c.getSource().getServer().overworld());
                            c.getSource().sendSuccess(() -> Component.literal("Caravan: " + st), false); return 1; })))
                .then(Commands.literal("redmoon")
                        .then(Commands.literal("on").executes(c -> { com.example.encroach.core.RedMoon.set(true); c.getSource().sendSuccess(() -> Component.literal("Red moon: ON"), true); return 1; }))
                        .then(Commands.literal("off").executes(c -> { com.example.encroach.core.RedMoon.set(false); c.getSource().sendSuccess(() -> Component.literal("Red moon: OFF"), true); return 1; })))
                .then(Commands.literal("arche").executes(c -> {                      // v4: 아르케 제약 자리 (세계마다 무작위)
                    com.example.encroach.world.city.Arche.Place ap = com.example.encroach.world.city.Arche.place();
                    c.getSource().sendSuccess(() -> Component.literal(ap.ok ? "Arche Pharma: " + ap.cx + " " + (ap.y0 + 1) + " " + ap.cz : "Arche Pharma: not placed"), false); return 1; }))
                .then(find("school", com.example.encroach.world.city.Finder.Kind.SCHOOL))       // 특별 건물 찾기: 가까운 순 5곳 (눌러서 이동)
                .then(find("pharmacy", com.example.encroach.world.city.Finder.Kind.PHARMACY))
                .then(find("jeongeup", com.example.encroach.world.city.Finder.Kind.JEONGEUP))
                .then(find("damyang", com.example.encroach.world.city.Finder.Kind.DAMYANG))
                .then(Commands.literal("goto").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer()).executes(c -> {
                    var pl = c.getSource().getPlayerOrException();
                    int x = IntegerArgumentType.getInteger(c, "x"), z = IntegerArgumentType.getInteger(c, "z");
                    var lv = pl.serverLevel();
                    lv.getChunk(x >> 4, z >> 4);
                    int y = lv.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 1;
                    pl.teleportTo(lv, x + 0.5, y, z + 0.5, pl.getYRot(), pl.getXRot());
                    c.getSource().sendSuccess(() -> Component.literal("→ " + x + " " + y + " " + z), false);
                    return 1; }))))
                .then(Commands.literal("ai")                                         // 2-4 J: 감염체 상태 기계 기록 (최근 20번 전환 · 이유)
                        .executes(c -> {
                            var pl = c.getSource().getPlayerOrException();
                            net.minecraft.world.phys.Vec3 eye = pl.getEyePosition(), end = eye.add(pl.getLookAngle().scale(32));
                            var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(pl.level(), pl, eye, end,
                                    pl.getBoundingBox().expandTowards(pl.getLookAngle().scale(32)).inflate(1), x -> x instanceof net.minecraft.world.entity.Mob);
                            net.minecraft.world.entity.Entity tgt = hit != null ? hit.getEntity()
                                    : pl.level().getNearestEntity(net.minecraft.world.entity.Mob.class, net.minecraft.world.entity.ai.targeting.TargetingConditions.forNonCombat(), pl, pl.getX(), pl.getY(), pl.getZ(), pl.getBoundingBox().inflate(16));
                            if (tgt == null) { c.getSource().sendFailure(Component.literal("No mob in sight")); return 0; }
                            for (Component line : com.example.encroach.ai.AiDebug.report(tgt)) c.getSource().sendSuccess(() -> line, false);
                            return 1; })
                        .then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.entity()).executes(c -> {
                            var tgt = net.minecraft.commands.arguments.EntityArgument.getEntity(c, "target");
                            for (Component line : com.example.encroach.ai.AiDebug.report(tgt)) c.getSource().sendSuccess(() -> line, false);
                            return 1; })))
                .then(Commands.literal("info").executes(c -> {
                    c.getSource().sendSuccess(() -> GaugeItem.describe(EncroachData.get(c.getSource().getServer())), false);
                    return 1;
                }))
                .then(Commands.literal("phase").then(Commands.argument("phase", IntegerArgumentType.integer(0, EncroachData.MAX_PHASE))
                        .executes(c -> {
                            CommandSourceStack s = c.getSource();
                            EncroachData.get(s.getServer()).forcePhase(s.getServer(), IntegerArgumentType.getInteger(c, "phase"));
                            s.sendSuccess(() -> GaugeItem.describe(EncroachData.get(s.getServer())), true);
                            return 1;
                        })))
                .then(Commands.literal("map")
                        .then(Commands.literal("scan").then(Commands.argument("id", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .executes(c -> scanMap(c.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "id"), 96))
                                .then(Commands.argument("radius", IntegerArgumentType.integer(16, 256))
                                        .executes(c -> scanMap(c.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "id"), IntegerArgumentType.getInteger(c, "radius"))))))
                        .then(Commands.literal("clear").executes(c -> {
                            com.example.encroach.core.GaugeData.clearMaps(c.getSource().getPlayerOrException());
                            c.getSource().sendSuccess(() -> Component.translatable("message.encroach.map_cleared"), false);
                            return 1;
                        })))
                .then(Commands.literal("points").then(Commands.argument("amount", LongArgumentType.longArg())
                        .executes(c -> {
                            CommandSourceStack s = c.getSource();
                            EncroachData d = EncroachData.get(s.getServer());
                            if (d.lockTicks() > 0) {
                                s.sendFailure(Component.translatable("message.encroach.locked"));
                                return 0;
                            }
                            d.addPoints(s.getServer(), LongArgumentType.getLong(c, "amount"));
                            s.sendSuccess(() -> GaugeItem.describe(d), true);
                            return 1;
                        }))));
    }

    private static int scanMap(CommandSourceStack s, String id, int r) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var p = s.getPlayerOrException();
        com.example.encroach.core.GaugeData.grantMap(p, id, id, p.getBlockX(), p.getBlockZ(), r);
        s.sendSuccess(() -> Component.translatable("message.encroach.map_scanned", id, r * 2), false);
        return 1;
    }

    private EncroachCommand() {}

    /** /encroach find <종류> [반경] — 플레이어 둘레에서 가까운 순 5곳 (줄을 누르면 /encroach goto 로 이동) */
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> find(String name, com.example.encroach.world.city.Finder.Kind kind) {
        return Commands.literal("find").then(Commands.literal(name)
                .executes(c -> findRun(c.getSource(), kind, 6000))
                .then(Commands.argument("radius", IntegerArgumentType.integer(500, 40000)).executes(c -> findRun(c.getSource(), kind, IntegerArgumentType.getInteger(c, "radius")))));
    }
    private static int findRun(CommandSourceStack s, com.example.encroach.world.city.Finder.Kind kind, int radius) {
        net.minecraft.world.phys.Vec3 at = s.getPosition();
        var hits = com.example.encroach.world.city.Finder.find(kind, (int) at.x, (int) at.z, radius, 5);
        if (hits.isEmpty()) { s.sendFailure(Component.literal("반경 " + radius + "칸 안에 없음 — 더 넓게: /encroach find " + kind.name().toLowerCase() + " 20000")); return 0; }
        for (var h : hits) {
            int d = (int) Math.hypot(h.x() - at.x, h.z() - at.z);
            Component line = Component.literal("· " + h.city() + "  x " + h.x() + "  z " + h.z() + "  (" + d + "칸) [이동]")
                    .withStyle(st -> st.withColor(net.minecraft.ChatFormatting.AQUA)
                            .withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/encroach goto " + h.x() + " " + h.z())));
            s.sendSuccess(() -> line, false);
        }
        return hits.size();
    }

    /** 갱단 약탈조 부르기 (시험용): 바라보는 쪽 12칸 */
    private static int gang(net.minecraft.commands.CommandSourceStack src, boolean decoy) {
        var p = src.getPlayer();
        if (p == null || !(p.level() instanceof net.minecraft.server.level.ServerLevel sl)) { src.sendFailure(Component.literal("Player only")); return 0; }
        var look = p.getLookAngle().multiply(1, 0, 1).normalize().scale(12);
        var at = net.minecraft.core.BlockPos.containing(p.getX() + look.x, p.getY(), p.getZ() + look.z);
        at = new net.minecraft.core.BlockPos(at.getX(), sl.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()), at.getZ());
        int n = com.example.encroach.entity.npc.Gang.spawnGroup(sl, at, sl.random, 3, decoy).size();
        src.sendSuccess(() -> Component.literal("Gang: " + n + " spawned"), true); return 1;
    }
    /** 방역 봉쇄선 부르기 (시험용) — 진행 중이면 먼저 stop */
    private static int blockade(net.minecraft.commands.CommandSourceStack src, boolean here) {
        var sl = src.getServer().overworld();
        var d = com.example.encroach.quarantine.BlockadeData.get(src.getServer());
        if (d.active()) { src.sendFailure(Component.literal("Blockade already running (stop first)")); return 0; }
        var by = src.getPlayer();
        if (by == null || by.level() != sl) { src.sendFailure(Component.literal("Stand in the overworld")); return 0; }
        com.example.encroach.quarantine.Blockade.begin(sl, d, by, here);
        src.sendSuccess(() -> Component.literal("Blockade: " + com.example.encroach.quarantine.Blockade.status(sl)), true); return 1;
    }
    /** 캐러밴 장터 부르기 (시험용) — 진행 중이면 먼저 cancel */
    private static int caravan(net.minecraft.commands.CommandSourceStack src, boolean here) {
        var sl = src.getServer().overworld();
        var d = com.example.encroach.caravan.CaravanData.get(src.getServer());
        if (d.active()) { src.sendFailure(Component.literal("Caravan already running (cancel first)")); return 0; }
        var by = src.getPlayer();
        if (here && (by == null || by.level() != sl)) { src.sendFailure(Component.literal("Stand in the overworld")); return 0; }
        boolean ok = com.example.encroach.caravan.CaravanEvents.announce(sl, d, by != null && by.level() == sl ? by : null, here);
        if (!ok) { src.sendFailure(Component.literal("No listener (stand in the overworld or near a powered radio)")); return 0; }
        src.sendSuccess(() -> Component.literal("Caravan: " + com.example.encroach.caravan.CaravanEvents.status(sl)), true); return 1;
    }

    /** /encroach ic place: 내 앞 2칸 · 앞면이 나를 봄 */
    private static int icPlace(CommandSourceStack src, String name, int len) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var pl = src.getPlayerOrException();
        var e = com.example.encroach.ic.IcBlocks.BY_KEY.get(name);
        if (e == null) { src.sendFailure(Component.literal("없는 이름: " + name)); return 0; }
        net.minecraft.core.Direction look = pl.getDirection();
        net.minecraft.core.Direction face = look.getOpposite();
        net.minecraft.core.BlockPos o = pl.blockPosition().relative(look, 2);
        int n = com.example.encroach.ic.IcBlocks.place(pl.serverLevel(), o, face, e, len > 0 ? len : (e.kit() ? e.kitP + 2 : 0));
        src.sendSuccess(() -> Component.literal(e.title + " · " + n + "칸"), false);
        return n;
    }
}
