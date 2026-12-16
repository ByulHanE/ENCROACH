package com.example.encroach.network;

import com.example.encroach.client.gui.StruggleClientState;
import com.example.encroach.entity.infected.ai.LeapAndHoldGoal;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** 힘겨루기 미니게임 패킷 등록 (모드 버스). 클라이언트 처리는 StruggleClientState 로만 전달 */
public final class EncroachNetwork {
    private EncroachNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(com.example.encroach.cosmetic.CosmeticPayloads.Open.TYPE, com.example.encroach.cosmetic.CosmeticPayloads.Open.STREAM_CODEC, com.example.encroach.cosmetic.CosmeticPayloads.Open::handle);   // 치장 (12/7)
        registrar.playToClient(BitePayloads.Sync.TYPE, BitePayloads.Sync.STREAM_CODEC, BitePayloads.Sync::handle);   // 물린 상처 (12/11)
        registrar.playToClient(com.example.encroach.supply.SupplyPayloads.Hud.TYPE, com.example.encroach.supply.SupplyPayloads.Hud.STREAM_CODEC, com.example.encroach.supply.SupplyPayloads.Hud::handle);   // 보급 화살표 (12/9 · 63)
        registrar.playToClient(com.example.encroach.horde.HordePayloads.BloodMoon.TYPE, com.example.encroach.horde.HordePayloads.BloodMoon.STREAM_CODEC, com.example.encroach.horde.HordePayloads.BloodMoon::handle);   // 블러드 문 연출 (12/16)
        registrar.playToClient(com.example.encroach.cosmetic.CosmeticPayloads.Sync.TYPE, com.example.encroach.cosmetic.CosmeticPayloads.Sync.STREAM_CODEC, com.example.encroach.cosmetic.CosmeticPayloads.Sync::handle);
        registrar.playToServer(com.example.encroach.gear.GearPayloads.Open.TYPE, com.example.encroach.gear.GearPayloads.Open.STREAM_CODEC, com.example.encroach.gear.GearPayloads.Open::handle);   // 요구 #255 격자 인벤토리
        registrar.playToServer(com.example.encroach.gear.GearPayloads.Grid.TYPE, com.example.encroach.gear.GearPayloads.Grid.STREAM_CODEC, com.example.encroach.gear.GearPayloads.Grid::handle);
        registrar.playToClient(com.example.encroach.gear.GearPayloads.Sync.TYPE, com.example.encroach.gear.GearPayloads.Sync.STREAM_CODEC, com.example.encroach.gear.GearPayloads.Sync::handle);
        registrar.playToServer(JavelinPayloads.Lock.TYPE, JavelinPayloads.Lock.STREAM_CODEC,                       // 요구 #263 재블린 잠금
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) com.example.encroach.entity.JavelinMissileEntity.setLock(player, payload.targetId());
                }));
        registrar.playToServer(AmmoPayloads.Select.TYPE, AmmoPayloads.Select.STREAM_CODEC,                             // 탄 등급 고르기 (Alt, 12/7)
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player && com.example.encroach.EncroachMod.TACZ)
                        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new AmmoPayloads.Done(com.example.encroach.compat.AmmoGrade.select(player, payload.grade())));
                }));
        registrar.playToClient(AmmoPayloads.Done.TYPE, AmmoPayloads.Done.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.compat.AmmoSelectClient.done(payload.ok())));
        registrar.playToServer(SpearPayloads.Throw.TYPE, SpearPayloads.Throw.STREAM_CODEC,                           // 요구 #305 나무 창 던지기
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) com.example.encroach.entity.ThrownSpearEntity.throwFrom(player, payload.charge());
                }));
        registrar.playToClient(StrugglePayloads.State.TYPE, StrugglePayloads.State.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> StruggleClientState.update(payload)));
        registrar.playToServer(StrugglePayloads.Mash.TYPE, StrugglePayloads.Mash.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) LeapAndHoldGoal.onMash(player);
                }));
        registrar.playToClient(com.example.encroach.caravan.dialogue.DialoguePayloads.Show.TYPE, com.example.encroach.caravan.dialogue.DialoguePayloads.Show.STREAM_CODEC, com.example.encroach.caravan.dialogue.DialoguePayloads.Show::handle);   // 캐러밴 상인 대화 (12/10 · 77)
        registrar.playToServer(com.example.encroach.caravan.dialogue.DialoguePayloads.Choose.TYPE, com.example.encroach.caravan.dialogue.DialoguePayloads.Choose.STREAM_CODEC, com.example.encroach.caravan.dialogue.DialoguePayloads.Choose::handle);
        registrar.playToServer(com.example.encroach.caravan.dialogue.DialoguePayloads.End.TYPE, com.example.encroach.caravan.dialogue.DialoguePayloads.End.STREAM_CODEC, com.example.encroach.caravan.dialogue.DialoguePayloads.End::handle);
        registrar.playToClient(EconPayloads.TradeOpen.TYPE, EconPayloads.TradeOpen.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.gui.EconScreens.trade(payload)));
        registrar.playToClient(EconPayloads.QuestOpen.TYPE, EconPayloads.QuestOpen.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.gui.EconScreens.terminal(payload)));
        registrar.playToClient(GaugePayloads.Data.TYPE, GaugePayloads.Data.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.gui.GaugeScreen.receive(payload)));
        registrar.playToServer(GaugePayloads.Refresh.TYPE, GaugePayloads.Refresh.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) com.example.encroach.core.GaugeData.send(player, false);
                }));
        registrar.playToClient(ImpactPayloads.Hit.TYPE, ImpactPayloads.Hit.STREAM_CODEC,                             // 요구 #245 피탄 효과
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.impact.ImpactFx.receive(payload.data())));
        registrar.playToClient(BodyPayloads.State.TYPE, BodyPayloads.State.STREAM_CODEC,                              // 요구 #206 부위 피격
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.BodyClient.receive(payload.data())));
        registrar.playToServer(BodyPayloads.Select.TYPE, BodyPayloads.Select.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (!(context.player() instanceof ServerPlayer player) || !com.example.encroach.body.Body.tracked(player)) return;
                    var s = com.example.encroach.body.Body.state(player);
                    s.selected = payload.part() >= -1 && payload.part() < com.example.encroach.body.BodyPart.N ? payload.part() : -1;
                    s.dirty = true;
                }));
        registrar.playToClient(SurvivalPayloads.State.TYPE, SurvivalPayloads.State.STREAM_CODEC,                      // 요구 #220 지구력 · 수분
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.SurvivalClient.receive(payload.data())));
        registrar.playToServer(SurvivalPayloads.Boost.TYPE, SurvivalPayloads.Boost.STREAM_CODEC,                       // 요구 #234 빠른 달리기
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) com.example.encroach.survival.SurvivalEvents.boost(player, payload.on());
                }));
        registrar.playToServer(SurvivalPayloads.ParkourAct.TYPE, SurvivalPayloads.ParkourAct.STREAM_CODEC,            // 요구 #237 파쿠르
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) com.example.encroach.survival.Parkour.action(player, payload.kind());
                }));
        registrar.playToClient(SurvivalPayloads.ParkourDeny.TYPE, SurvivalPayloads.ParkourDeny.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.ParkourClient.deny(payload.kind())));
        registrar.playToClient(SurvivalPayloads.ParkourAnim.TYPE, SurvivalPayloads.ParkourAnim.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.ParkourClient.remote(payload.entity(), payload.kind())));
        registrar.playToServer(SurvivalPayloads.Drink.TYPE, SurvivalPayloads.Drink.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) com.example.encroach.survival.SurvivalEvents.drinkFromSource(player);
                }));
        registrar.playToClient(MedPayloads.Data.TYPE, MedPayloads.Data.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.gui.MedScreen.receive(payload)));
        registrar.playToServer(MedPayloads.Refresh.TYPE, MedPayloads.Refresh.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (!(context.player() instanceof ServerPlayer player)) return;
                    if (payload.dummy() == 0) { com.example.encroach.core.MedData.send(player, false, 0); return; }   // 열린 화면 새로고침
                    // 1 = 잠식 측정기 [F2] '의료 정밀 진단' 버튼 — 의료용 스마트 워치를 차거나 가지고 있어야 함
                    if (!com.example.encroach.item.MedTerminalItem.has(player)) {
                        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.encroach.med.no_watch"), true);
                        return;
                    }
                    com.example.encroach.item.MedTerminalItem.openFromGauge(player);
                }));
        registrar.playToServer(EconPayloads.TradeAct.TYPE, EconPayloads.TradeAct.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) com.example.encroach.econ.Trades.act(player, payload.entity(), payload.index());
                }));
        registrar.playToClient(CasinoPayloads.Data.TYPE, CasinoPayloads.Data.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.casino.TabletScreen.receive(payload.data())));
        registrar.playToServer(CasinoPayloads.Act.TYPE, CasinoPayloads.Act.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) com.example.encroach.casino.Casino.act(player, payload.data());
                }));
        registrar.playToClient(MobPayloads.Data.TYPE, MobPayloads.Data.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.MobClient.receive(payload.data())));
        registrar.playToServer(MobPayloads.Whistle.TYPE, MobPayloads.Whistle.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player && com.example.encroach.compat.CuriosSlots.has(player, com.example.encroach.item.ModItems.WHISTLE.get()))
                        com.example.encroach.item.WhistleItem.blow(player);
                }));
        registrar.playToClient(SpawnMapPayloads.Open.TYPE, SpawnMapPayloads.Open.STREAM_CODEC,                     // 시작 위치 선택 지도 (요구 #186)
                (payload, context) -> context.enqueueWork(() -> com.example.encroach.client.gui.SpawnMapScreen.open(payload.data())));
        registrar.playToServer(SpawnMapPayloads.Choose.TYPE, SpawnMapPayloads.Choose.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) com.example.encroach.core.SpawnChoice.choose(player, payload.city());
                }));
        registrar.playToServer(EconPayloads.QuestAct.TYPE, EconPayloads.QuestAct.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) com.example.encroach.quest.QuestData.act(player, payload.board(), payload.action(), payload.id());
                }));
    }
}
