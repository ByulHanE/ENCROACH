package com.example.encroach.voice.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 화자 한 명의 상황 연결표(음성 ID · 상황 · 동작). 대사 내용 · 소리는 없음 — 그건 외부 사운드팩 몫.
 * 파일 형식: {"format":1,"speaker":"wedge","situations":{"reload":{"label":"재장전","motions":["reload"],"lines":["wedge_0001",...]}}}
 */
public final class VoiceMap {
    public record Situation(String key, String label, List<String> motions, List<String> lines) {}

    private final String speaker;
    private final Map<String, Situation> situations;

    private VoiceMap(String speaker, Map<String, Situation> situations) {
        this.speaker = speaker;
        this.situations = Collections.unmodifiableMap(situations);
    }

    public String speaker() { return speaker; }
    public Situation get(String key) { return situations.get(key); }
    public Set<String> keys() { return situations.keySet(); }

    /** 이 화자의 모든 음성 ID(중복 없음, 표 순서). */
    public List<String> allLines() {
        List<String> out = new ArrayList<>();
        for (Situation s : situations.values()) for (String id : s.lines()) if (!out.contains(id)) out.add(id);
        return out;
    }

    public static VoiceMap read(InputStream in) throws IOException {
        try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            String speaker = root.get("speaker").getAsString();
            Map<String, Situation> map = new LinkedHashMap<>();
            JsonObject sits = root.getAsJsonObject("situations");
            for (Map.Entry<String, JsonElement> e : sits.entrySet()) {
                JsonObject o = e.getValue().getAsJsonObject();
                String label = o.has("label") ? o.get("label").getAsString() : e.getKey();
                map.put(e.getKey(), new Situation(e.getKey(), label, strings(o.getAsJsonArray("motions")), strings(o.getAsJsonArray("lines"))));
            }
            return new VoiceMap(speaker, map);
        } catch (RuntimeException ex) {
            throw new IOException("상황 연결표를 읽지 못함: " + ex.getMessage(), ex);
        }
    }

    private static List<String> strings(JsonArray a) {
        List<String> out = new ArrayList<>();
        if (a != null) for (JsonElement e : a) out.add(e.getAsString());
        return Collections.unmodifiableList(out);
    }
}
