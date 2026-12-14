package com.example.encroach.compat.create.electric;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** 전선 하나: 받는 기기 위치 · 입력 단자 번호 · 중간 고정점(벽 · 바닥에 박은 점, 세계 좌표) */
public record Cable(BlockPos to, int toPort, List<Vec3> points) {
    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putLong("to", to.asLong()); t.putInt("toPort", toPort);
        ListTag l = new ListTag();
        for (Vec3 p : points) { CompoundTag c = new CompoundTag(); c.putDouble("x", p.x); c.putDouble("y", p.y); c.putDouble("z", p.z); l.add(c); }
        t.put("pts", l);
        return t;
    }
    public static Cable load(CompoundTag t) {
        List<Vec3> pts = new ArrayList<>();
        for (Tag e : t.getList("pts", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) e; pts.add(new Vec3(c.getDouble("x"), c.getDouble("y"), c.getDouble("z"))); }
        return new Cable(BlockPos.of(t.getLong("to")), t.getInt("toPort"), pts);
    }
    /** 길이 (블록) */
    public static double length(Vec3 a, List<Vec3> pts, Vec3 b) {
        double d = 0; Vec3 prev = a;
        for (Vec3 p : pts) { d += prev.distanceTo(p); prev = p; }
        return d + (b == null ? 0 : prev.distanceTo(b));
    }
}
