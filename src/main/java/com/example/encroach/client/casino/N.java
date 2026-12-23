package com.example.encroach.client.casino;

import java.util.*;

/** 화면이 읽는 서버 상태 한 덩어리 (CompoundTag 를 그대로 옮긴 가벼운 나무). 숫자 · 글자 · 참거짓 · N · 목록 · int[] */
public final class N {
    public static final N EMPTY = new N(Collections.emptyMap());
    public final Map<String, Object> m;
    public N(Map<String, Object> m) { this.m = m; }
    public static N of() { return new N(new LinkedHashMap<>()); }
    public N put(String k, Object v) { m.put(k, v); return this; }

    public boolean has(String k) { return m.containsKey(k); }
    public boolean isEmpty() { return m.isEmpty(); }
    private Object o(String k) { return m.get(k); }
    public long l(String k) { return o(k) instanceof Number n ? n.longValue() : 0L; }
    public int i(String k) { return o(k) instanceof Number n ? n.intValue() : 0; }
    public double d(String k) { return o(k) instanceof Number n ? n.doubleValue() : 0; }
    public boolean b(String k) { Object v = o(k); return v instanceof Boolean x ? x : v instanceof Number n && n.intValue() != 0; }
    public String s(String k) { return o(k) instanceof String s ? s : ""; }
    public N c(String k) { return o(k) instanceof N n ? n : EMPTY; }
    public int[] ints(String k) { return o(k) instanceof int[] a ? a : new int[0]; }
    public List<?> list(String k) { return o(k) instanceof List<?> l ? l : Collections.emptyList(); }
    public List<String> strs(String k) { List<String> r = new ArrayList<>(); for (Object v : list(k)) if (v instanceof String s) r.add(s); return r; }
    public List<N> nodes(String k) { List<N> r = new ArrayList<>(); for (Object v : list(k)) if (v instanceof N s) r.add(s); return r; }
    public List<int[]> intLists(String k) { List<int[]> r = new ArrayList<>(); for (Object v : list(k)) if (v instanceof int[] s) r.add(s); return r; }
}
