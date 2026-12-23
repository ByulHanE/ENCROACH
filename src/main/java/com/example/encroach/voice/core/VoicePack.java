package com.example.encroach.voice.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 외부 사운드팩 하나(모드 밖 폴더). 모드 본체 · GitHub 에는 들어가지 않음.
 * <pre>
 * &lt;팩 폴더&gt;/
 *   voicepack.json   (선택) 이름 · 화자 · 음성 목록 · 자막
 *   wedge/wedge_0001.ogg ...   OGG(Vorbis) 또는 WAV(PCM 8/16/24/32비트 · 32비트 실수)
 * </pre>
 * voicepack.json 에 없는 파일도 파일 이름(확장자 뺀 것)이 음성 ID 면 자동으로 잡음(자막 없음).
 */
public final class VoicePack {
    public static final String MANIFEST = "voicepack.json";
    public static final long MAX_FILE_BYTES = 16L * 1024 * 1024;

    public enum Format { OGG, WAV }

    public record Entry(String id, Path file, Format format, String subtitle, float volume, float pitch) {}

    public record Speaker(String id, String name, float volume, float pitch) {}

    private final String folderName;
    private final String name;
    private final Map<String, Entry> entries;
    private final Map<String, Speaker> speakers;
    private final List<String> problems;

    private VoicePack(String folderName, String name, Map<String, Entry> entries, Map<String, Speaker> speakers, List<String> problems) {
        this.folderName = folderName;
        this.name = name;
        this.entries = Collections.unmodifiableMap(entries);
        this.speakers = Collections.unmodifiableMap(speakers);
        this.problems = Collections.unmodifiableList(problems);
    }

    public String folderName() { return folderName; }
    public String name() { return name; }
    public Entry get(String id) { return entries.get(id); }
    public int size() { return entries.size(); }
    public Speaker speaker(String id) { return speakers.get(id); }
    /** 읽으며 찾은 문제(빠진 파일 · 잘못된 경로 · 형식 오류). 팩은 나머지로 계속 씀. */
    public List<String> problems() { return problems; }

    public static VoicePack load(Path dir) throws IOException {
        Path root = dir.toRealPath();
        List<String> problems = new ArrayList<>();
        Map<String, Entry> entries = new LinkedHashMap<>();
        Map<String, Speaker> speakers = new LinkedHashMap<>();
        String name = root.getFileName().toString();

        Path manifest = root.resolve(MANIFEST);
        if (Files.isRegularFile(manifest)) {
            try (Reader r = Files.newBufferedReader(manifest, StandardCharsets.UTF_8)) {
                JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
                if (o.has("name")) name = o.get("name").getAsString();
                if (o.has("speakers")) for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("speakers").entrySet()) {
                    JsonObject s = e.getValue().getAsJsonObject();
                    speakers.put(e.getKey(), new Speaker(e.getKey(), str(s, "name", e.getKey()), num(s, "volume", 1f), num(s, "pitch", 1f)));
                }
                if (o.has("voices")) for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("voices").entrySet()) {
                    String id = e.getKey();
                    JsonObject v = e.getValue().getAsJsonObject();
                    String rel = str(v, "file", null);
                    if (rel == null || rel.isBlank()) { problems.add(id + ": file 이 비어 있음"); continue; }
                    Path f;
                    try { f = inside(root, rel); } catch (java.nio.file.InvalidPathException | IOException ex) { problems.add(id + ": 경로를 읽지 못함 — " + rel); continue; }
                    if (f == null) { problems.add(id + ": 팩 폴더 밖을 가리키는 경로라 무시 — " + rel); continue; }
                    Entry en = check(id, f, str(v, "subtitle", ""), num(v, "volume", 1f), num(v, "pitch", 1f), problems);
                    if (en != null) entries.put(id, en);
                }
            } catch (RuntimeException ex) {
                problems.add(MANIFEST + " 형식 오류: " + ex.getMessage());
            }
        }

        // 목록에 없는 파일 — 파일 이름이 곧 음성 ID
        try (Stream<Path> walk = Files.walk(root, 4)) {
            for (Path f : (Iterable<Path>) walk::iterator) {
                if (!Files.isRegularFile(f)) continue;
                Format fmt = formatOf(f);
                if (fmt == null) continue;
                String fn = f.getFileName().toString();
                String id = fn.substring(0, fn.lastIndexOf('.'));
                if (entries.containsKey(id)) continue;
                Path real = f.toRealPath();
                if (!real.startsWith(root)) { problems.add(id + ": 팩 폴더 밖을 가리키는 링크라 무시"); continue; }
                Entry en = check(id, real, "", 1f, 1f, problems);
                if (en != null) entries.put(id, en);
            }
        }
        return new VoicePack(root.getFileName().toString(), name, entries, speakers, problems);
    }

    private static Entry check(String id, Path f, String subtitle, float volume, float pitch, List<String> problems) {
        try {
            if (!Files.isRegularFile(f)) { problems.add(id + ": 파일 없음 — " + f.getFileName()); return null; }
            Format fmt = formatOf(f);
            if (fmt == null) { problems.add(id + ": OGG · WAV 가 아님 — " + f.getFileName()); return null; }
            long size = Files.size(f);
            if (size > MAX_FILE_BYTES) { problems.add(id + ": 16MB 넘음 — " + f.getFileName()); return null; }
            byte[] head = new byte[12];
            int n;
            try (InputStream in = Files.newInputStream(f)) { n = in.readNBytes(head, 0, 12); }
            boolean ok = fmt == Format.OGG ? n >= 4 && head[0] == 'O' && head[1] == 'g' && head[2] == 'g' && head[3] == 'S'
                    : n >= 12 && head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F' && head[8] == 'W' && head[9] == 'A' && head[10] == 'V' && head[11] == 'E';
            if (!ok) { problems.add(id + ": 확장자와 내용이 다름 — " + f.getFileName()); return null; }
            return new Entry(id, f, fmt, subtitle == null ? "" : subtitle, volume, pitch);
        } catch (IOException ex) {
            problems.add(id + ": 읽기 실패 — " + ex.getMessage());
            return null;
        }
    }

    /** 팩 폴더 밖(../ · 절대 경로 · 링크)은 거부. */
    static Path inside(Path root, String rel) throws IOException {
        Path p = root.resolve(rel).normalize();
        if (!p.startsWith(root)) return null;
        if (Files.exists(p) && !p.toRealPath().startsWith(root)) return null;
        return p;
    }

    static Format formatOf(Path f) {
        String n = f.getFileName().toString().toLowerCase(Locale.ROOT);
        if (n.endsWith(".ogg")) return Format.OGG;
        if (n.endsWith(".wav")) return Format.WAV;
        return null;
    }

    private static String str(JsonObject o, String k, String d) { return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : d; }
    private static float num(JsonObject o, String k, float d) { return o.has(k) ? o.get(k).getAsFloat() : d; }
}
