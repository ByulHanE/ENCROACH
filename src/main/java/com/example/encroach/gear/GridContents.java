package com.example.encroach.gear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 조끼 · 배낭 안의 격자 내용 (요구 #255) — 아이템 데이터 컴포넌트 encroach:grid.
 * 칸마다 (왼쪽 위 x, y, 눕힘 여부, 아이템). 크기는 ItemSize 에서 매번 계산(저장 안 함) → 크기표가 바뀌어도 아이템은 그대로.
 * 바꿀 수 없는 값(컴포넌트) — 고칠 땐 새 GridContents 를 만들어 다시 넣음.
 */
public final class GridContents {
    public record Entry(int x, int y, boolean rot, ItemStack stack) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("x").forGetter(Entry::x),
                Codec.INT.fieldOf("y").forGetter(Entry::y),
                Codec.BOOL.optionalFieldOf("rot", false).forGetter(Entry::rot),
                ItemStack.CODEC.fieldOf("item").forGetter(Entry::stack)).apply(i, Entry::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Entry::x, ByteBufCodecs.VAR_INT, Entry::y, ByteBufCodecs.BOOL, Entry::rot,
                ItemStack.STREAM_CODEC, Entry::stack, Entry::new);
        /** 차지하는 너비 · 높이 (눕히면 바뀜) */
        public int w() { int[] s = ItemSize.of(stack); return rot ? s[1] : s[0]; }
        public int h() { int[] s = ItemSize.of(stack); return rot ? s[0] : s[1]; }
        public boolean covers(int cx, int cy) { return cx >= x && cy >= y && cx < x + w() && cy < y + h(); }
        public Entry with(ItemStack s) { return new Entry(x, y, rot, s); }
    }

    public static final GridContents EMPTY = new GridContents(List.of());
    public static final Codec<GridContents> CODEC = Entry.CODEC.listOf().xmap(GridContents::new, g -> g.entries);
    public static final StreamCodec<RegistryFriendlyByteBuf, GridContents> STREAM_CODEC =
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list(256)).map(GridContents::new, g -> g.entries);

    private final List<Entry> entries;
    public GridContents(List<Entry> entries) { this.entries = List.copyOf(entries); }
    public List<Entry> entries() { return entries; }
    public boolean isEmpty() { return entries.isEmpty(); }
    public List<Entry> copyList() { List<Entry> l = new ArrayList<>(entries.size()); for (Entry e : entries) l.add(e.with(e.stack().copy())); return l; }

    /** (cx, cy) 칸을 덮은 아이템 번호, 없으면 −1 */
    public int at(int cx, int cy) { for (int i = 0; i < entries.size(); i++) if (entries.get(i).covers(cx, cy)) return i; return -1; }

    public int used() { int n = 0; for (Entry e : entries) n += e.w() * e.h(); return n; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GridContents g) || g.entries.size() != entries.size()) return false;
        for (int i = 0; i < entries.size(); i++) {
            Entry a = entries.get(i), b = g.entries.get(i);
            if (a.x != b.x || a.y != b.y || a.rot != b.rot || !ItemStack.matches(a.stack, b.stack)) return false;
        }
        return true;
    }
    @Override public int hashCode() {
        int h = 1;
        for (Entry e : entries) h = h * 31 + ((e.x * 37 + e.y) * 2 + (e.rot ? 1 : 0)) * 31 + ItemStack.hashItemAndComponents(e.stack) * 17 + e.stack.getCount();
        return h;
    }
}
