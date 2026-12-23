package com.example.encroach.voice.core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;

/** 같은 상황 안에서 음성을 무작위로 고름 — 같은 화자가 바로 직전에 한 대사는 피함(줄이 2개 이상일 때). */
public final class VoiceSelector {
    private final Map<String, String> last = new HashMap<>();

    /**
     * @param who    말하는 개체를 구분하는 열쇠(엔티티 UUID 등)
     * @param lines  후보 음성 ID
     * @param random bound → 0..bound-1 정수
     */
    public synchronized String pick(String who, List<String> lines, IntUnaryOperator random) {
        if (lines == null || lines.isEmpty()) return null;
        if (lines.size() == 1) { last.put(who, lines.get(0)); return lines.get(0); }
        String prev = last.get(who);
        String id = lines.get(random.applyAsInt(lines.size()));
        if (id.equals(prev)) {
            int i = lines.indexOf(id);
            id = lines.get((i + 1 + random.applyAsInt(lines.size() - 1)) % lines.size());
        }
        last.put(who, id);
        return id;
    }

    public synchronized void forget(String who) { last.remove(who); }
}
