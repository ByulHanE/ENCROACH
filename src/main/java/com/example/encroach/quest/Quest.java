package com.example.encroach.quest;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

/** 방역 단말기 의뢰 하나 */
public final class Quest {
    public enum Type { HUNT_INFECTED, HUNT_ACR, DELIVER, SCOUT, RESCUE }

    public int id;
    public Type type;
    public int need, have;
    public String item = "";                 // 납품 물건 id
    public int tx, tz;                       // 정찰·구조 지점
    public BlockPos board;                   // 수락한 단말기 (구조 대상 데려올 곳)
    public int reward;                       // 화폐
    public String bonus = ""; public int bonusCount;
    public boolean spawned, done;
    public UUID npc;

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putInt("Id", id); t.putString("Type", type.name()); t.putInt("Need", need); t.putInt("Have", have);
        t.putString("Item", item); t.putInt("Tx", tx); t.putInt("Tz", tz);
        if (board != null) t.putLong("Board", board.asLong());
        t.putInt("Reward", reward); t.putString("Bonus", bonus); t.putInt("BonusN", bonusCount);
        t.putBoolean("Spawned", spawned); t.putBoolean("Done", done);
        if (npc != null) t.putUUID("Npc", npc);
        return t;
    }

    public static Quest load(CompoundTag t) {
        Quest q = new Quest();
        q.id = t.getInt("Id");
        try { q.type = Type.valueOf(t.getString("Type")); } catch (IllegalArgumentException e) { q.type = Type.HUNT_INFECTED; }
        q.need = t.getInt("Need"); q.have = t.getInt("Have"); q.item = t.getString("Item"); q.tx = t.getInt("Tx"); q.tz = t.getInt("Tz");
        if (t.contains("Board")) q.board = BlockPos.of(t.getLong("Board"));
        q.reward = t.getInt("Reward"); q.bonus = t.getString("Bonus"); q.bonusCount = t.getInt("BonusN");
        q.spawned = t.getBoolean("Spawned"); q.done = t.getBoolean("Done");
        if (t.hasUUID("Npc")) q.npc = t.getUUID("Npc");
        return q;
    }

    public Quest copy() { return load(save()); }
}
