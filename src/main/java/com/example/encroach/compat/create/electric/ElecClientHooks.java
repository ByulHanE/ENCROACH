package com.example.encroach.compat.create.electric;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** 클라이언트에 불러온 전기 기기 목록 (전선을 들었을 때 단자 표시용) — 클라 전용 클래스는 안 부름 */
public final class ElecClientHooks {
    private ElecClientHooks() {}
    public static final Set<ElecHolder> LOADED = Collections.newSetFromMap(new WeakHashMap<>());
    public static void track(ElecHolder h) { LOADED.add(h); }
    public static void untrack(ElecHolder h) { LOADED.remove(h); }
}
