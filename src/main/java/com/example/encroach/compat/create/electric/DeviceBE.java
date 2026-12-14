package com.example.encroach.compat.create.electric;

import com.example.encroach.compat.create.electric.DeviceBlock.Kind;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.*;

/**
 * 일반 전기 기기 블록 엔티티 (12/8) — 종류마다 하는 일:
 *  발전: 휘발유 발전기(연료) · 풍력(높이 · 날씨) · 태양광(낮 · 하늘)
 *  저장 · 분배: 자동차 배터리 · 축전기 · 합류기 · 분배기 · 스위치(손 · 레드스톤) · FE 단자(옆 다른 모드 기계와 FE 주고받기)
 *  사용: 전등 · 투광등(앞쪽 15칸까지 빛) · 전기 울타리 발전기(이어진 울타리에 닿으면 감전) · 충전기(FE 아이템) · 전기 레인지(위 가스버너를 전기로) · 경보 사이렌(감염체 감지)
 */
public class DeviceBE extends SmartBlockEntity implements ElecHolder, IHaveGoggleInformation {
    public final Kind kind;
    public final ElecNode node;
    // 휘발유 발전기
    public ItemStack fuel = ItemStack.EMPTY;
    public int burn, burnRate;
    // 스위치
    public boolean switchOn = true;
    // 충전기
    public ItemStack charging = ItemStack.EMPTY;
    // 12/9 · 59 생활 기기 (LifeDevices): 넣은 물건 · 그릴 4칸 · 물 · 뜨거운 물 · 종이 · 진행 · 멈춤 · 끝남 · 단파 라디오 보급 위치
    public ItemStack slot = ItemStack.EMPTY;
    public final ItemStack[] grill = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
    public final int[] grillT = new int[4];
    public int tank, hot, paper, work, stall;
    public boolean done;
    public long nextDrop = -1, dropUntil;
    public BlockPos dropPos;
    public boolean moonSaid;
    /** 라디오 소식 (12/10 · 75): 다음 소식 시각 · 바로 전 소식 번호 (저장 안 함) */
    public long newsAt; public int lastNews = -1;
    // 투광등 빛 블록
    private final List<BlockPos> lights = new ArrayList<>();
    // 전기 울타리
    private Set<BlockPos> fence = Set.of();
    private long fenceAt;
    /** 울타리 발전기: 지난 틱 끝의 전기 — 늘지 않았으면 들어오는 전기가 없는 것 (따로 저장하지 않음) */
    private int fedMark;
    // 사이렌
    public boolean alarm;
    private int hornCd;
    // 전등 · 투광등 전구 (처음엔 새 전구가 끼워져 있음)
    public ItemStack bulb = ItemStack.EMPTY;
    // 전기 레인지: 마지막으로 열을 준 시각
    public long heatAt;
    private int starve;
    // ---- 12/9 · 56 전력망 · 조명 · 장식
    /** 변압기: true = 승압(위로) */
    public boolean stepUp = true;
    /** 차단기: 최대 흐름 FE/t · 끊김 */
    public int limit = 1024; public boolean tripped;
    /** 자동 전환 스위치: 주 전원이 마지막으로 전기를 준 시각 · 예비로 바뀜 */
    private long mainAt = -999; public boolean onBackup;
    /** 페달 발전기: 마지막으로 페달을 밟은 시각 */
    public long pedalAt = -999;
    /** 클라: 페달 그림 각 (마지막 각에 멈춰 있음) */
    public float crankShow;
    private long partsAt;

    public DeviceBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.kind = state.getBlock() instanceof DeviceBlock d ? d.kind : state.getBlock() instanceof FenceEnergizerBlock ? Kind.FENCE_ENERGIZER : Kind.COMBINER;
        this.node = new ElecNode(this, kind.spec);
        if (kind == Kind.LAMP || kind == Kind.FLOODLIGHT || kind == Kind.STREET_LAMP) bulb = BulbItem.fresh();
        if (kind == Kind.TRANSFORMER) node.efficiency = 0.97F;
        if (kind == Kind.TRANSFORMER) node.sendTo = t -> !stepUp || (t.owner instanceof DeviceBE d && d.kind == Kind.TRANSFORMER && !d.stepUp);
        if (kind == Kind.TRANSFER_SWITCH) node.acceptFrom = from -> {
            boolean main = from.equals(node.inFrom[0]);
            if (main && level != null) mainAt = level.getGameTime();
            return main || !mainOk();
        };
    }
    void setBulb(ItemStack b) {
        bulb = b;
        BlockState s = getBlockState();
        if (s.getValue(DeviceBlock.BULB) == b.isEmpty()) level.setBlock(worldPosition, s.setValue(DeviceBlock.BULB, !b.isEmpty()), 3);
        setChanged(); sendData();
    }
    /** 켜진 동안 1초마다 전구가 닳음 */
    private void wearBulb(boolean lit, int wear) {
        if (!lit || level.getGameTime() % 20 != 0) return;
        ItemStack n = BulbItem.wear(level, worldPosition, bulb, wear);
        if (n != bulb) { boolean dead = !BulbItem.works(n); bulb = n; setChanged(); if (dead) sendData(); }
    }

    @Override public void addBehaviours(List<BlockEntityBehaviour> b) {}
    @Override public ElecNode node() { return node; }
    @Override public BlockPos pos() { return worldPosition; }
    @Override public Direction facing() { return getBlockState().hasProperty(DeviceBlock.FACING) ? getBlockState().getValue(DeviceBlock.FACING) : Direction.NORTH; }
    @Override public void changed() { setChanged(); sendData(); }

    @Override public void initialize() { super.initialize(); if (level != null && level.isClientSide) ElecClientHooks.track(this); }

    // ---------------------------------------------------------------- 매 틱
    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;
        boolean lit = getBlockState().getValue(DeviceBlock.LIT);
        boolean nowLit = lit;
        switch (kind) {
            case GAS_GEN -> nowLit = gas();
            case WIND -> node.produce(windRate());
            case SOLAR -> node.produce(solarRate());
            case FE_TERMINAL -> feNeighbors();
            case LAMP -> { nowLit = BulbItem.works(bulb) && keep(2, lit); wearBulb(nowLit, 1); }
            case FLOODLIGHT -> { nowLit = BulbItem.works(bulb) && keep(6, lit); wearBulb(nowLit, 2); if (nowLit != lit || level.getGameTime() % 40 == 0) floodlight(nowLit); }
            case FENCE_ENERGIZER -> nowLit = energizer();
            case CHARGER -> charge();
            case RANGE -> nowLit = level.getGameTime() - heatAt < 10;
            case SIREN -> nowLit = siren();
            case SWITCH -> nowLit = on();
            case JUNCTION -> nowLit = junction();
            case TRANSFORMER -> nowLit = transformer();
            case UTILITY_POLE -> nowLit = node.lastOut > 0;
            case CIRCUIT_BREAKER -> nowLit = breaker();
            case TRANSFER_SWITCH -> nowLit = transfer();
            case BATTERY_BANK -> { if (level.getGameTime() % 20 == 0) level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock()); }
            case PEDAL_GEN -> {                                                   // 12/10 · 69: 타고 W 를 누르는 동안만 미약하게 발전 · 축전지로 안 보내면 저장분이 새어 나감
                nowLit = level.getGameTime() - pedalAt < 4; if (nowLit) node.produce(PEDAL_FE);
                if (level.getGameTime() % 20 == 0 && node.energy > 0) { node.energy -= Math.min(node.energy, Math.max(4, node.energy / 12)); node.dirty = true; }
            }
            case STREET_LAMP -> { boolean want = !level.isDay() || level.isThundering() || level.hasNeighborSignal(worldPosition);
                                  nowLit = want && BulbItem.works(bulb) && keep(12, lit); wearBulb(nowLit, 1); }
            default -> { if (kind.life()) nowLit = LifeDevices.tick(this, lit); }
        }
        if (kind.tall() && (nowLit != lit || level.getGameTime() - partsAt > 40) && getBlockState().getBlock() instanceof DeviceBlock db) {   // 윗칸 방향 · 켜짐 맞춤
            partsAt = level.getGameTime();
            db.placeParts(level, worldPosition, getBlockState().setValue(DeviceBlock.LIT, nowLit));
        }
        if (kind == Kind.BATTERY_BANK || kind == Kind.CAR_BATTERY || kind == Kind.ACCUMULATOR) { if (level.getGameTime() % 20 == 0) level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock()); }
        node.tick(level, (kind != Kind.SWITCH || on()) && !(kind == Kind.CIRCUIT_BREAKER && tripped));
        if (nowLit != lit) level.setBlock(worldPosition, getBlockState().setValue(DeviceBlock.LIT, nowLit), 3);
        if (node.dirty && level.getGameTime() % 10 == 0) { node.dirty = false; setChanged(); if (level.getGameTime() % 40 == 0) sendData(); }
    }
    /** 소비 기기: 틱마다 need 만큼 쓰면 켜짐 (잠깐 모자란 건 0.5초 버팀) */
    boolean keep(int need, boolean lit) {
        if (node.use(need)) { starve = 0; return true; }
        return lit && ++starve < 10;
    }
    boolean on() { return switchOn || level.hasNeighborSignal(worldPosition); }

    // ---------------------------------------------------------------- 발전
    private boolean gas() {
        if (burn <= 0 && !fuel.isEmpty() && node.space() > 0) {
            boolean can = fuel.is(Electric.GASOLINE.get());
            int t = can ? 6000 : fuel.getBurnTime(RecipeType.SMELTING);
            if (t > 0) {
                burn = t; burnRate = can ? 80 : 40;
                ItemStack rem = fuel.getCraftingRemainingItem();
                fuel.shrink(1);
                if (fuel.isEmpty() && !rem.isEmpty()) fuel = rem;
                changed();
                level.playSound(null, worldPosition, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4F, 0.6F);
            }
        }
        if (burn > 0) {
            burn--;
            node.produce(burnRate);
            if (level.getGameTime() % 30 == 0) level.playSound(null, worldPosition, SoundEvents.MINECART_RIDING, SoundSource.BLOCKS, 0.15F, 0.6F);
            return true;
        }
        return false;
    }
    public int windRate() {
        if (!level.canSeeSky(worldPosition.above())) return 1;
        double r = Math.max(2, Math.min(32, (worldPosition.getY() - 58) / 3.0));
        if (level.isThundering()) r *= 1.8; else if (level.isRaining()) r *= 1.4;
        return (int) Math.round(r);
    }
    public int solarRate() {
        if (!level.isDay() || !level.canSeeSky(worldPosition.above())) return 0;
        return level.isRaining() ? 8 : 24;
    }
    /** 휘발유 통 · 화로 연료 넣기 */
    boolean insertFuel(Player p, ItemStack st) {
        boolean ok = st.is(Electric.GASOLINE.get()) || st.getBurnTime(RecipeType.SMELTING) > 0;
        if (!ok) return false;
        if (level.isClientSide) return true;
        if (fuel.isEmpty()) { fuel = st.split(Math.min(st.getCount(), 16)); }
        else if (ItemStack.isSameItemSameComponents(fuel, st) && fuel.getCount() < 16) { int n = Math.min(16 - fuel.getCount(), st.getCount()); fuel.grow(n); st.shrink(n); }
        else return false;
        changed();
        p.displayClientMessage(status(), true);
        return true;
    }

    // ---------------------------------------------------------------- 분배 · FE
    void toggleSwitch(Player p) {
        switchOn = !switchOn;
        level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, switchOn ? 0.7F : 0.55F);
        changed();
        p.displayClientMessage(Component.translatable(switchOn ? "message.encroach.elec.switch_on" : "message.encroach.elec.switch_off"), true);
    }
    private void feNeighbors() {
        for (Direction d : Direction.values()) {
            BlockPos np = worldPosition.relative(d);
            if (Electric.nodeAt(level, np) != null) continue;                                             // 잠식 기기끼리는 전선으로만
            IEnergyStorage e = level.getCapability(Capabilities.EnergyStorage.BLOCK, np, d.getOpposite());
            if (e == null) continue;
            if (e.canReceive() && node.energy > 0) {                                                       // 다른 모드 기계로 보냄
                int give = e.receiveEnergy(Math.min(node.energy, 1024), false);
                if (give > 0) { node.energy -= give; node.accOut += give; node.dirty = true; }
            } else if (e.canExtract() && node.space() > 0) {                                               // 다른 모드 발전기에서 받음
                int take = e.extractEnergy(Math.min(node.space(), 1024), false);
                if (take > 0) node.receive(take, false);
            }
        }
    }

    // ---------------------------------------------------------------- 지중 단자함: 땅속 전선으로 이어진 단자함끼리 전기를 보냄
    // 파랑(출력)에 전선이 꽂힌 단자함 = 받는 쪽, 아닌 단자함 = 보내는 쪽 (빨강으로 받은 전기를 받는 쪽들에 고르게 나눔, 틱마다 최대 1024)
    private List<BlockPos> jNet = List.of();
    private long netAt = -999;
    public int netSize, netJunctions;
    private boolean sink() { return node.out.length > 0 && node.out[0] != null; }
    private boolean junction() {
        if (level.getGameTime() - netAt > 40) { jNet = junctionNet(); netAt = level.getGameTime(); }
        if (sink()) return node.lastOut > 0;                                       // 받는 쪽: 받은 걸 파란 단자로 (node.tick)
        if (node.energy <= 0 || jNet.isEmpty()) return false;
        List<DeviceBE> sinks = new ArrayList<>();
        for (BlockPos p : jNet) if (level.isLoaded(p) && level.getBlockEntity(p) instanceof DeviceBE d && d.kind == Kind.JUNCTION && d.sink()) sinks.add(d);
        if (sinks.isEmpty()) return false;
        int budget = Math.min(node.energy, 1024), share = Math.max(1, budget / sinks.size()), sent = 0;
        for (DeviceBE d : sinks) sent += d.node.receive(Math.min(share, budget - sent), false);
        if (sent > 0) { node.energy -= sent; node.accOut += sent; node.dirty = true; }
        return sent > 0;
    }
    /** 이 단자함에 맞닿은 지중 전선에서 시작해 이어진 다른 단자함들 (전선 8192칸까지) */
    private List<BlockPos> junctionNet() {
        java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>();
        List<BlockPos> found = new ArrayList<>();
        for (Direction d : Direction.values()) { BlockPos n = worldPosition.relative(d); if (level.getBlockState(n).getBlock() instanceof BuriedCableBlock) q.add(n); }
        int cables = 0;
        while (!q.isEmpty() && cables < 8192) {
            BlockPos p = q.poll();
            if (!seen.add(p)) continue;
            cables++;
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (seen.contains(n) || n.equals(worldPosition)) continue;
                if (!level.isLoaded(n)) continue;
                var st = level.getBlockState(n);
                if (st.getBlock() instanceof BuriedCableBlock) q.add(n);
                else if (st.getBlock() instanceof DeviceBlock db && db.kind == Kind.JUNCTION && !found.contains(n)) found.add(n.immutable());
            }
        }
        netSize = cables; netJunctions = found.size();
        if (netAt > 0) sendData();
        return found;
    }

    // ---------------------------------------------------------------- 사용 기기
    private void floodlight(boolean on) {
        for (BlockPos p : lights) if (level.getBlockState(p).is(Blocks.LIGHT)) level.removeBlock(p, false);
        lights.clear();
        if (on) {
            Direction f = facing();
            for (int i = 2; i <= 16; i += 3) {
                BlockPos p = worldPosition.relative(f, i);
                BlockState s = level.getBlockState(p);
                if (!s.isAir() && !s.is(Blocks.LIGHT)) { if (s.canOcclude()) break; else continue; }
                level.setBlock(p, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15), 3);
                lights.add(p);
            }
        }
        setChanged();
    }
    /** 울타리 발전기 (12/8): 저장 없이 전선으로 들어오는 전기를 바로 씀 — 끊기면 그 틱에 바로 꺼짐 */
    private boolean energizer() {
        boolean fed = node.energy > fedMark;
        if (!fed) { if (node.energy > 0) { node.energy = 0; node.dirty = true; } fedMark = 0; return false; }
        boolean on = node.use(4);
        if (on && level.getGameTime() % 10 == 0) shock();
        fedMark = node.energy;
        return on;
    }
    private void shock() {
        if (level.getGameTime() - fenceAt > 100) { fence = Electric.fenceFrom(level, worldPosition, 512); fenceAt = level.getGameTime(); }
        if (fence.isEmpty()) return;
        int x0 = Integer.MAX_VALUE, y0 = x0, z0 = x0, x1 = Integer.MIN_VALUE, y1 = x1, z1 = x1;
        for (BlockPos p : fence) { x0 = Math.min(x0, p.getX()); y0 = Math.min(y0, p.getY()); z0 = Math.min(z0, p.getZ()); x1 = Math.max(x1, p.getX()); y1 = Math.max(y1, p.getY()); z1 = Math.max(z1, p.getZ()); }
        AABB all = new AABB(x0 - .3, y0 - .3, z0 - .3, x1 + 1.3, y1 + 1.3, z1 + 1.3);
        boolean paid = false;                                                           // 한 번 튀는 펄스 = 40 FE (닿은 것 모두에게)
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, all, LivingEntity::isAlive)) {
            AABB bb = e.getBoundingBox().inflate(0.15);
            boolean touch = false;
            for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(bb.minX, bb.minY, bb.minZ), BlockPos.containing(bb.maxX, bb.maxY, bb.maxZ)))
                if (fence.contains(p)) { touch = true; break; }
            if (!touch || e.invulnerableTime > 10) continue;
            if (!paid) { if (!node.use(40)) return; paid = true; }
            boolean player = e instanceof Player;
            // 12/10 · 66: 전기 울타리는 '물리치는' 게 아니라 '저지'하는 수단 — 피해 약하게 · 밀치기 거의 없음 · 튀어오름(경직) 없음 · 대신 잠깐 느려져서 울타리 앞에 묶임
            e.hurt(level.damageSources().lightningBolt(), player ? 3.0F : 1.5F);       // 12/10 · 67: 몹 1.5 · 사람 3
            var c = e.getBoundingBox().getCenter();
            var nearest = fence.stream().min(Comparator.comparingDouble(p -> p.getCenter().distanceToSqr(c))).orElse(worldPosition);
            var away = c.subtract(nearest.getCenter()).multiply(1, 0, 1).normalize();
            e.setDeltaMovement(e.getDeltaMovement().multiply(0.3, 1, 0.3).add(away.x * 0.04, 0, away.z * 0.04)); e.hurtMarked = true;   // 울타리 쪽으로 미는 힘만 끊음
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 30, player ? 0 : 2, false, false, true));
            if (level instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 12, 0.3, 0.4, 0.3, 0.1);
            level.playSound(null, e.blockPosition(), SoundEvents.BEE_HURT, SoundSource.BLOCKS, 0.8F, 0.5F);
        }
    }
    private void charge() {
        if (charging.isEmpty() || node.energy <= 0) return;
        IEnergyStorage e = charging.getCapability(Capabilities.EnergyStorage.ITEM);
        if (e == null || !e.canReceive()) return;
        int got = e.receiveEnergy(Math.min(node.energy, 200), false);
        if (got > 0) { node.energy -= got; node.accUse += got; node.dirty = true; if (level.getGameTime() % 20 == 0) sendData(); }
    }
    boolean insertCharge(Player p, ItemStack st, InteractionHand h) {
        if (!charging.isEmpty() || st.getCapability(Capabilities.EnergyStorage.ITEM) == null) return false;
        if (level.isClientSide) return true;
        charging = st.split(1); changed();
        level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6F, 1.2F);
        return true;
    }
    boolean takeCharge(Player p) {
        if (charging.isEmpty()) return false;
        if (!p.addItem(charging)) Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .6, worldPosition.getZ() + .5, charging);
        charging = ItemStack.EMPTY; changed();
        return true;
    }
    /** 전기 레인지: 위 가스버너가 조리 중 한 틱 열을 달라고 함 (CampStoveBlockEntity.ELECTRIC) */
    public boolean heat() {
        if (!node.use(30)) return false;
        heatAt = level.getGameTime();
        return true;
    }
    /** 웨이브(호드) 중인가 — 레드 문 밤 또는 습격이 걸린 곳 (Q-028 과 같은 기준) */
    private boolean horde() {
        return com.example.encroach.core.RedMoon.active() || (level instanceof ServerLevel sl && sl.isRaided(worldPosition));
    }
    /** 경보 사이렌 (12/8): 웨이브(호드) 중에만 작동 — 평소에는 전기도 안 쓰고 조용히 대기 */
    private boolean siren() {
        if (!horde()) { if (alarm) { alarm = false; level.updateNeighborsAt(worldPosition, getBlockState().getBlock()); } hornCd = 0; return false; }
        if (!node.use(2)) return false;
        if (level.getGameTime() % 20 == 0) {
            boolean was = alarm;
            alarm = !level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(24),
                    e -> e.isAlive() && e.getType().is(com.example.encroach.core.ModTags.INFECTED)).isEmpty();
            if (alarm != was) level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }
        if (alarm && --hornCd <= 0 && node.use(20)) {
            hornCd = 80;
            level.playSound(null, worldPosition, SoundEvents.RAID_HORN.value(), SoundSource.BLOCKS, 3.0F, 1.0F);
        }
        return alarm;
    }

    // ---------------------------------------------------------------- 12/9 · 56 전력망 · 조명 · 장식
    /** 변압기: 승압이면 변압기(강압)에게만 보냄 — 아닌 곳에 꽂혀 있으면 불꽃 */
    private boolean transformer() {
        if (stepUp && level.getGameTime() % 40 == 0 && node.energy > 0) {
            for (Cable c : node.out) {
                if (c == null) continue;
                ElecNode t = Electric.nodeAt(level, c.to());
                if (t != null && !(t.owner instanceof DeviceBE d && d.kind == Kind.TRANSFORMER && !d.stepUp) && level instanceof ServerLevel sl) {
                    var v = c.to().getCenter();
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, v.x, v.y + .3, v.z, 8, .2, .2, .2, .05);
                    level.playSound(null, c.to(), SoundEvents.BEE_HURT, SoundSource.BLOCKS, 0.4F, 0.4F);
                }
            }
        }
        return node.lastOut > 0;
    }
    void toggleStep(Player p) {
        stepUp = !stepUp; changed();
        level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5F, stepUp ? 0.8F : 0.6F);
        p.displayClientMessage(Component.translatable(stepUp ? "message.encroach.elec.step_up" : "message.encroach.elec.step_down"), true);
    }
    /** 차단기: 1초 평균이 한도를 넘으면 끊김 */
    private boolean breaker() {
        if (tripped) return false;
        if (node.lastIn > limit) {
            tripped = true; changed();
            level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 1.6F);
            if (level instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + .5, worldPosition.getY() + .6, worldPosition.getZ() + .5, 14, .2, .2, .2, .08);
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            return false;
        }
        return node.lastOut > 0 || node.energy > 0;
    }
    static final int[] LIMITS = {64, 128, 256, 512, 1024, 2048, 4096};
    void cycleLimit(Player p) {
        int i = 0; while (i < LIMITS.length && LIMITS[i] != limit) i++;
        limit = LIMITS[(i + 1) % LIMITS.length]; changed();
        level.playSound(null, worldPosition, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4F, 1.4F);
        p.displayClientMessage(Component.translatable("message.encroach.elec.limit", limit), true);
    }
    void resetBreaker(Player p) {
        if (!tripped) { p.displayClientMessage(status(), true); return; }
        tripped = false; node.lastIn = 0; changed();
        level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.7F, 0.7F);
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        p.displayClientMessage(Component.translatable("message.encroach.elec.breaker_reset"), true);
    }
    /** 자동 전환 스위치: 주 전원이 0.5초 안에 전기를 줬는가 */
    boolean mainOk() { return level != null && level.getGameTime() - mainAt < 10; }
    private boolean transfer() {
        boolean back = !mainOk() && node.inFrom.length > 1 && node.inFrom[1] != null;
        if (onBackup && !back) { if (++returnWait < 200) return true; }                  // 주 전원이 돌아와도 10초 지켜본 뒤 되돌림
        else returnWait = 0;
        if (back != onBackup) {
            onBackup = back; changed();
            level.playSound(null, worldPosition, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.6F, 1.3F);
        }
        return onBackup;
    }
    private int returnWait;
    /** 페달 발전기: 오른쪽 클릭을 누르고 있는 동안 (4틱마다 불림) — 지구력을 씀 */
    /** 페달 발전량 (FE/t) — 미약하게 */
    public static final int PEDAL_FE = 12;

    /** 우클릭: 자전거에 앉음 (안장 엔티티 PedalSeat) */
    void mount(Player p) {
        if (p.isPassenger()) return;
        if (!level.getEntitiesOfClass(PedalSeat.class, new net.minecraft.world.phys.AABB(worldPosition).inflate(0.5), s -> worldPosition.equals(s.bike())).isEmpty()) {
            p.displayClientMessage(Component.translatable("message.encroach.elec.pedal_taken").withStyle(ChatFormatting.GRAY), true); return;
        }
        PedalSeat s = new PedalSeat(Electric.PEDAL_SEAT.get(), level);
        s.setup(worldPosition, facing());
        level.addFreshEntity(s);
        if (p.startRiding(s)) p.displayClientMessage(Component.translatable("message.encroach.elec.pedal_mount").withStyle(ChatFormatting.AQUA), true);
        else s.discard();
    }

    /** 안장에서 W 를 누르는 동안 매 틱 (PedalSeat.tick) — 지쳤으면 false */
    boolean pedalTick(Player p) {
        var st = com.example.encroach.survival.Survival.state(p);
        long t = level.getGameTime();
        if (st.exhausted) { if (t % 20 == 0) p.displayClientMessage(Component.translatable("message.encroach.elec.pedal_tired").withStyle(ChatFormatting.RED), true); return false; }
        com.example.encroach.survival.Survival.spend(p, st, 0.1F);
        if (t - pedalAt > 30 || t % 24 == 0) level.playSound(null, worldPosition, SoundEvents.MINECART_RIDING, SoundSource.BLOCKS, 0.18F, 1.7F);
        pedalAt = t;
        if (t % 20 < 1) com.example.encroach.core.Sanity.add(p, 0.05);
        if (t % 10 == 0) p.displayClientMessage(Component.translatable(nodeLinked() ? "message.encroach.elec.pedal" : "message.encroach.elec.pedal_leak", PEDAL_FE, Electric.fmt(node.energy)).withStyle(ChatFormatting.AQUA), true);
        return true;
    }
    /** 출력 전선이 어딘가에 이어져 있음 */
    boolean nodeLinked() { return node.linkCount() > 0; }

    void pedal(Player p) {
        var st = com.example.encroach.survival.Survival.state(p);
        if (st.exhausted) { p.displayClientMessage(Component.translatable("message.encroach.elec.pedal_tired").withStyle(ChatFormatting.RED), true); return; }
        com.example.encroach.survival.Survival.spend(p, st, 0.4F);
        if (level.getGameTime() - pedalAt > 30) level.playSound(null, worldPosition, SoundEvents.MINECART_RIDING, SoundSource.BLOCKS, 0.25F, 1.6F);
        pedalAt = level.getGameTime();
        if (level.getGameTime() % 20 < 4) com.example.encroach.core.Sanity.add(p, 0.05);
        p.displayClientMessage(Component.translatable("message.encroach.elec.pedal", Electric.fmt(node.energy)).withStyle(ChatFormatting.AQUA), true);
    }

    // ---------------------------------------------------------------- 부서짐
    void onBroken() {
        node.removeAll(level);
        if (!fuel.isEmpty()) Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, fuel);
        if (!charging.isEmpty()) Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, charging);
        if (!slot.isEmpty()) Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, slot);
        for (ItemStack g : grill) if (!g.isEmpty()) Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, g);
        if (kind == Kind.SEALER && paper > 0) Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, new ItemStack(net.minecraft.world.item.Items.PAPER, paper));
        if (!bulb.isEmpty()) Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, bulb);
        for (BlockPos p : lights) if (level.getBlockState(p).is(Blocks.LIGHT)) level.removeBlock(p, false);
        lights.clear();
    }
    @Override public void remove() { super.remove(); if (level != null && level.isClientSide) ElecClientHooks.untrack(this); }

    // ---------------------------------------------------------------- 상태 글
    public Component status() {
        MutableComponent c = getBlockState().getBlock().getName().copy().withStyle(ChatFormatting.GOLD)
                .append(Component.literal(kind == Kind.FENCE_ENERGIZER ? "  " + node.lastIn + " FE/t" : "  " + Electric.fmt(node.energy) + " / " + Electric.fmt(kind.spec.capacity()) + " FE").withStyle(ChatFormatting.WHITE));
        String extra = switch (kind) {
            case GAS_GEN -> burn > 0 ? "  · " + burnRate + " FE/t · " + (burn / 20) + "s" : fuel.isEmpty() ? "  · " + Component.translatable("message.encroach.elec.no_fuel").getString() : "";
            case WIND -> "  · " + windRate() + " FE/t";
            case SOLAR -> "  · " + solarRate() + " FE/t";
            case SIREN -> "  · " + Component.translatable(horde() ? "message.encroach.elec.siren_wave" : "message.encroach.elec.siren_idle").getString();
            case FENCE_ENERGIZER -> "  · " + Component.translatable("goggles.encroach.elec.no_store").getString();
            case SWITCH -> "  · " + Component.translatable(on() ? "message.encroach.elec.switch_on" : "message.encroach.elec.switch_off").getString();
            case LAMP, FLOODLIGHT -> "  · " + BulbItem.goggleLine(bulb).getString().trim();
            case JUNCTION -> "  · " + Component.translatable(sink() ? "goggles.encroach.elec.junction_out" : "goggles.encroach.elec.junction_in", netJunctions, netSize).getString();
            case TRANSFORMER -> "  · " + Component.translatable(stepUp ? "message.encroach.elec.step_up" : "message.encroach.elec.step_down").getString();
            case CIRCUIT_BREAKER -> "  · " + Component.translatable(tripped ? "message.encroach.elec.tripped" : "message.encroach.elec.closed", limit).getString();
            case TRANSFER_SWITCH -> "  · " + Component.translatable(onBackup ? "message.encroach.elec.on_backup" : "message.encroach.elec.on_main").getString();
            case STREET_LAMP -> "  · " + BulbItem.goggleLine(bulb).getString().trim();
            default -> kind.life() ? "  · " + LifeDevices.status(this).getString() : "";
        };
        return c.append(Component.literal(extra).withStyle(ChatFormatting.GRAY));
    }
    @Override
    public boolean addToGoggleTooltip(List<Component> tip, boolean sneaking) {
        Electric.goggle(tip, getBlockState().getBlock().getName(), node);
        switch (kind) {
            case GAS_GEN -> tip.add(Component.literal("    ").append(Component.translatable("goggles.encroach.elec.fuel", fuel.isEmpty() ? "-" : fuel.getHoverName().getString() + " ×" + fuel.getCount(), burn / 20)).withStyle(ChatFormatting.GRAY));
            case WIND -> tip.add(Component.literal("    ").append(Component.translatable("goggles.encroach.elec.wind", windRate())).withStyle(ChatFormatting.GRAY));
            case SOLAR -> tip.add(Component.literal("    ").append(Component.translatable("goggles.encroach.elec.solar", solarRate())).withStyle(ChatFormatting.GRAY));
            case LAMP, FLOODLIGHT, STREET_LAMP -> tip.add(BulbItem.goggleLine(bulb));
            case TRANSFORMER -> tip.add(Component.literal("    ").append(Component.translatable(stepUp ? "message.encroach.elec.step_up" : "message.encroach.elec.step_down")).withStyle(ChatFormatting.GRAY));
            case CIRCUIT_BREAKER -> tip.add(Component.literal("    ").append(Component.translatable(tripped ? "message.encroach.elec.tripped" : "message.encroach.elec.closed", limit)).withStyle(tripped ? ChatFormatting.RED : ChatFormatting.GRAY));
            case TRANSFER_SWITCH -> tip.add(Component.literal("    ").append(Component.translatable(onBackup ? "message.encroach.elec.on_backup" : "message.encroach.elec.on_main")).withStyle(onBackup ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
            case JUNCTION -> tip.add(Component.literal("    ").append(Component.translatable(sink() ? "goggles.encroach.elec.junction_out" : "goggles.encroach.elec.junction_in", netJunctions, netSize)).withStyle(ChatFormatting.GRAY));
            case SIREN -> {
                tip.add(Component.literal("    ").append(Component.translatable(horde() ? "message.encroach.elec.siren_wave" : "message.encroach.elec.siren_idle")).withStyle(ChatFormatting.GRAY));
                tip.add(Component.literal("    ").append(Component.translatable(alarm ? "goggles.encroach.elec.alarm" : "goggles.encroach.elec.quiet")).withStyle(alarm ? ChatFormatting.RED : ChatFormatting.GRAY));
            }
            default -> { if (kind.life()) tip.add(Component.literal("    ").append(LifeDevices.status(this)).withStyle(ChatFormatting.GRAY)); }
        }
        return true;
    }

    // ---------------------------------------------------------------- 저장
    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider reg, boolean client) {
        super.write(tag, reg, client);
        node.save(tag);
        if (!fuel.isEmpty()) tag.put("Fuel", fuel.save(reg));
        tag.putInt("Burn", burn); tag.putInt("BurnRate", burnRate);
        tag.putBoolean("On", switchOn); tag.putBoolean("Alarm", alarm);
        if (kind == Kind.JUNCTION) { tag.putInt("NetJ", netJunctions); tag.putInt("NetC", netSize); }
        if (!charging.isEmpty()) tag.put("Charging", charging.save(reg));
        if (kind == Kind.LAMP || kind == Kind.FLOODLIGHT || kind == Kind.STREET_LAMP) { if (bulb.isEmpty()) tag.putBoolean("NoBulb", true); else tag.put("Bulb", bulb.save(reg)); }
        tag.putBoolean("StepUp", stepUp); tag.putInt("Limit", limit); tag.putBoolean("Tripped", tripped); tag.putBoolean("Backup", onBackup);
        if (!client) { ListTag l = new ListTag(); for (BlockPos p : lights) l.add(LongTag.valueOf(p.asLong())); tag.put("Lights", l); }
        if (kind.life()) {
            if (!slot.isEmpty()) tag.put("Slot", slot.save(reg));
            ListTag g = new ListTag();
            for (int i = 0; i < 4; i++) { CompoundTag c = new CompoundTag(); if (!grill[i].isEmpty()) c.put("I", grill[i].save(reg)); c.putInt("T", grillT[i]); g.add(c); }
            tag.put("Grill", g);
            tag.putInt("Tank", tank); tag.putInt("Hot", hot); tag.putInt("Paper", paper); tag.putInt("Work", work); tag.putInt("Stall", stall); tag.putBoolean("Done", done);
            if (!client) { tag.putLong("NextDrop", nextDrop); tag.putLong("DropUntil", dropUntil); if (dropPos != null) tag.putLong("DropPos", dropPos.asLong()); tag.putBoolean("MoonSaid", moonSaid); }
        }
    }
    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider reg, boolean client) {
        super.read(tag, reg, client);
        node.load(tag);
        fuel = tag.contains("Fuel") ? ItemStack.parseOptional(reg, tag.getCompound("Fuel")) : ItemStack.EMPTY;
        burn = tag.getInt("Burn"); burnRate = tag.getInt("BurnRate");
        switchOn = !tag.contains("On") || tag.getBoolean("On"); alarm = tag.getBoolean("Alarm");
        netJunctions = tag.getInt("NetJ"); netSize = tag.getInt("NetC");
        charging = tag.contains("Charging") ? ItemStack.parseOptional(reg, tag.getCompound("Charging")) : ItemStack.EMPTY;
        if (tag.getBoolean("NoBulb")) bulb = ItemStack.EMPTY;                                       // 저장된 게 없으면(예전 세계) 새 전구 그대로
        else if (tag.contains("Bulb")) bulb = ItemStack.parseOptional(reg, tag.getCompound("Bulb"));
        if (!client) { lights.clear(); for (Tag t : tag.getList("Lights", Tag.TAG_LONG)) lights.add(BlockPos.of(((LongTag) t).getAsLong())); }
        stepUp = !tag.contains("StepUp") || tag.getBoolean("StepUp"); if (tag.contains("Limit")) limit = tag.getInt("Limit"); tripped = tag.getBoolean("Tripped"); onBackup = tag.getBoolean("Backup");
        if (kind.life()) {
            slot = tag.contains("Slot") ? ItemStack.parseOptional(reg, tag.getCompound("Slot")) : ItemStack.EMPTY;
            ListTag g = tag.getList("Grill", Tag.TAG_COMPOUND);
            for (int i = 0; i < 4; i++) { CompoundTag c = i < g.size() ? g.getCompound(i) : new CompoundTag(); grill[i] = c.contains("I") ? ItemStack.parseOptional(reg, c.getCompound("I")) : ItemStack.EMPTY; grillT[i] = c.getInt("T"); }
            tank = tag.getInt("Tank"); hot = tag.getInt("Hot"); paper = tag.getInt("Paper"); work = tag.getInt("Work"); stall = tag.getInt("Stall"); done = tag.getBoolean("Done");
            if (!client) { nextDrop = tag.contains("NextDrop") ? tag.getLong("NextDrop") : -1; dropUntil = tag.getLong("DropUntil"); dropPos = tag.contains("DropPos") ? BlockPos.of(tag.getLong("DropPos")) : null; moonSaid = tag.getBoolean("MoonSaid"); }
        }
    }
}
