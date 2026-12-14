package com.example.encroach.compat.create.electric;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.ArrayList;
import java.util.List;

/**
 * 전기 한 기기의 속 (12/8) — 전기 저장(버퍼) · 단자(입력 빨강 / 출력 파랑) · 출력 단자에서 나가는 전선 · 다른 모드용 FE 창구.
 * 단위: 전기 1 = FE 1. 한 틱마다 출력 단자의 전선을 따라 '받는 쪽이 받을 수 있는 만큼' 보냄 (MISERY 처럼 받는 쪽이 필요한 만큼 당김).
 * 전선 하나 = 출력 단자 하나 ↔ 입력 단자 하나. 전선은 보내는 쪽(출력) 기기가 저장하고, 받는 쪽은 '누가 꽂혀 있는지'만 기억.
 */
public final class ElecNode {
    public final ElecHolder owner;
    public final Spec spec;
    public int energy;
    /** 출력 단자 번호 → 전선 (없으면 null) */
    public final Cable[] out;
    /** 입력 단자 번호 → 꽂힌 전선의 보내는 쪽 위치 (없으면 null) */
    public final BlockPos[] inFrom;
    public final int[] inPort;
    /** 지난 틱 들어온 · 나간 · 쓴 양 (고글 · 측정용) */
    public int lastIn, lastOut, lastUse, accIn, accOut, accUse;
    public boolean dirty;
    /** 보낼 때 받는 쪽이 받는 비율 (변압기 손실 3% → 0.97) */
    public float efficiency = 1F;
    /** 받는 쪽 거르기: 이 기기가 누구(보내는 기기 위치)에게서 받을지 (자동 전환 스위치) — null = 모두 */
    public java.util.function.Predicate<BlockPos> acceptFrom;
    /** 보내는 쪽 거르기: 이 기기가 어떤 기기에게 보낼지 (승압 변압기 → 변압기만) — null = 모두 */
    public java.util.function.Predicate<ElecNode> sendTo;

    public ElecNode(ElecHolder owner, Spec spec) {
        this.owner = owner; this.spec = spec;
        out = new Cable[spec.outs()];
        inFrom = new BlockPos[spec.ins()];
        inPort = new int[spec.ins()];
    }

    // ---------------------------------------------------------------- 저장소
    /** 출력 전선이 이어진 수 (12/10 · 69) */
    public int linkCount() { int n = 0; for (Cable c : out) if (c != null) n++; return n; }
    public int space() { return Math.max(0, spec.capacity() - energy); }
    /** 받기 (입력 단자 · FE) — 실제로 받은 양 */
    public int receive(int amount, boolean sim) {
        int r = Math.min(Math.min(amount, spec.maxIn()), space());
        if (!sim && r > 0) { energy += r; accIn += r; dirty = true; }
        return r;
    }
    /** 기기가 직접 쓰기 (전등 · 모터 등) — 모자라면 false (안 씀) */
    public boolean use(int amount) {
        if (amount <= 0) return true;
        if (energy < amount) return false;
        energy -= amount; accUse += amount; dirty = true;
        return true;
    }
    /** 발전 (발전기) */
    public void produce(int amount) {
        int r = Math.min(amount, space());
        if (r > 0) { energy += r; accIn += r; dirty = true; }
    }
    public int extract(int amount, boolean sim) {
        int r = Math.min(Math.min(amount, spec.maxOut()), energy);
        if (!sim && r > 0) { energy -= r; accOut += r; dirty = true; }
        return r;
    }

    // ---------------------------------------------------------------- 매 틱 (서버)
    public void tick(Level level, boolean passOn) {
        if (level.getGameTime() % 20 == 0) {                                                       // 1초 평균
            lastIn = accIn / 20; lastOut = accOut / 20; lastUse = accUse / 20;
            accIn = accOut = accUse = 0;
        }
        if (!passOn) return;
        int n = 0;
        for (Cable c : out) if (c != null) n++;
        if (n == 0 || energy <= 0) return;
        int budget = Math.min(energy, spec.maxOut());
        int share = Math.max(1, budget / n);                                                       // 분배기: 고르게 나눠 보내기
        for (int i = 0; i < out.length; i++) {
            Cable c = out[i];
            if (c == null) continue;
            ElecNode t = Electric.nodeAt(level, c.to());
            if (t == null || c.toPort() >= t.inFrom.length || !owner.pos().equals(t.inFrom[c.toPort()])) {   // 받는 쪽이 없어졌으면 전선 회수
                drop(level, i, true);
                continue;
            }
            int give = Math.min(share, energy);
            if (give <= 0) break;
            if (sendTo != null && !sendTo.test(t)) continue;
            if (t.acceptFrom != null && !t.acceptFrom.test(owner.pos())) continue;
            int got = t.receive(efficiency < 1F ? (int) (give * efficiency) : give, false);
            int spent = efficiency < 1F ? Math.min(energy, (int) Math.ceil(got / efficiency)) : got;
            if (got > 0) { energy -= spent; accOut += got; dirty = true; }
        }
    }

    // ---------------------------------------------------------------- 전선
    public boolean outFree(int port) { return port >= 0 && port < out.length && out[port] == null; }
    public boolean inFree(int port) { return port >= 0 && port < inFrom.length && inFrom[port] == null; }

    /** 출력 단자 전선 떼기 — 전선 아이템을 떨어뜨림(dropItem), 받는 쪽 기억도 지움 */
    public void drop(Level level, int port, boolean dropItem) {
        Cable c = out[port];
        if (c == null) return;
        out[port] = null; dirty = true;
        ElecNode t = Electric.nodeAt(level, c.to());
        if (t != null && c.toPort() < t.inFrom.length && owner.pos().equals(t.inFrom[c.toPort()])) { t.inFrom[c.toPort()] = null; t.owner.changed(); }
        if (dropItem) {
            Vec3 p = Vec3.atCenterOf(owner.pos());
            Containers.dropItemStack(level, p.x, p.y, p.z, new ItemStack(Electric.WIRE.get()));
        }
        owner.changed();
    }
    /** 입력 단자에 꽂힌 전선 떼기 (보내는 쪽에서 지움) */
    public void dropIn(Level level, int port, boolean dropItem) {
        BlockPos from = inFrom[port];
        if (from == null) return;
        ElecNode s = Electric.nodeAt(level, from);
        if (s != null) {
            for (int i = 0; i < s.out.length; i++)
                if (s.out[i] != null && s.out[i].to().equals(owner.pos()) && s.out[i].toPort() == port) { s.drop(level, i, dropItem); return; }
        }
        inFrom[port] = null; dirty = true; owner.changed();
    }
    /** 기기가 부서질 때: 모든 전선을 떼고 전선 아이템을 돌려줌 */
    public void removeAll(Level level) {
        for (int i = 0; i < out.length; i++) drop(level, i, true);
        for (int i = 0; i < inFrom.length; i++) dropIn(level, i, true);
    }

    /** 단자의 세계 위치 (전선이 꽂히는 점) */
    public Vec3 portPos(boolean isOut, int i) {
        Spec.Port p = isOut ? spec.outPort(i) : spec.inPort(i);
        return p.world(owner.pos(), owner.facing());
    }

    // ---------------------------------------------------------------- 저장
    public void save(CompoundTag tag) {
        tag.putInt("E", energy);
        ListTag l = new ListTag();
        for (int i = 0; i < out.length; i++) if (out[i] != null) { CompoundTag c = out[i].save(); c.putInt("port", i); l.add(c); }
        tag.put("Cables", l);
        ListTag in = new ListTag();
        for (int i = 0; i < inFrom.length; i++) if (inFrom[i] != null) {
            CompoundTag c = new CompoundTag(); c.putInt("port", i); c.putLong("from", inFrom[i].asLong()); in.add(c);
        }
        tag.put("In", in);
        tag.putInt("LI", lastIn); tag.putInt("LO", lastOut); tag.putInt("LU", lastUse);
    }
    public void load(CompoundTag tag) {
        energy = Math.min(tag.getInt("E"), spec.capacity());
        java.util.Arrays.fill(out, null); java.util.Arrays.fill(inFrom, null);
        for (Tag t : tag.getList("Cables", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t; int i = c.getInt("port");
            if (i >= 0 && i < out.length) out[i] = Cable.load(c);
        }
        for (Tag t : tag.getList("In", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t; int i = c.getInt("port");
            if (i >= 0 && i < inFrom.length) inFrom[i] = BlockPos.of(c.getLong("from"));
        }
        lastIn = tag.getInt("LI"); lastOut = tag.getInt("LO"); lastUse = tag.getInt("LU");
    }

    /** 다른 모드 FE 창구 (spec 이 허락한 방향만) */
    public IEnergyStorage fe() {
        return new IEnergyStorage() {
            @Override public int receiveEnergy(int a, boolean sim) { return spec.feIn() ? receive(a, sim) : 0; }
            @Override public int extractEnergy(int a, boolean sim) { return spec.feOut() ? extract(a, sim) : 0; }
            @Override public int getEnergyStored() { return energy; }
            @Override public int getMaxEnergyStored() { return spec.capacity(); }
            @Override public boolean canExtract() { return spec.feOut(); }
            @Override public boolean canReceive() { return spec.feIn(); }
        };
    }

    public List<Cable> cables() { List<Cable> l = new ArrayList<>(); for (Cable c : out) if (c != null) l.add(c); return l; }
}
