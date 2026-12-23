package com.example.encroach.voice.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 켜 둔 외부 사운드팩들(앞쪽이 우선). 같은 음성 ID 가 여러 팩에 있으면 앞 팩 것. */
public final class VoicePacks {
    public record Found(VoicePack pack, VoicePack.Entry entry) {}

    private final List<VoicePack> packs;
    private final List<String> report;

    private VoicePacks(List<VoicePack> packs, List<String> report) {
        this.packs = Collections.unmodifiableList(packs);
        this.report = Collections.unmodifiableList(report);
    }

    public static VoicePacks empty() { return new VoicePacks(List.of(), List.of()); }

    public List<VoicePack> packs() { return packs; }
    public List<String> report() { return report; }

    public Found find(String id) {
        for (VoicePack p : packs) {
            VoicePack.Entry e = p.get(id);
            if (e != null) return new Found(p, e);
        }
        return null;
    }

    public VoicePack.Speaker speaker(String id) {
        for (VoicePack p : packs) { VoicePack.Speaker s = p.speaker(id); if (s != null) return s; }
        return null;
    }

    /**
     * @param folder  팩들이 든 폴더(없으면 만들고 안내 파일을 씀)
     * @param active  켤 팩 폴더 이름들(우선순위 순). "*" 하나면 폴더 안 전부(이름순).
     */
    public static VoicePacks load(Path folder, List<String> active) {
        List<VoicePack> out = new ArrayList<>();
        List<String> report = new ArrayList<>();
        try {
            if (!Files.isDirectory(folder)) {
                Files.createDirectories(folder);
                Files.writeString(folder.resolve("README.txt"), README, StandardCharsets.UTF_8);
            }
            List<String> names = new ArrayList<>(active);
            if (names.size() == 1 && names.get(0).equals("*")) {
                names.clear();
                try (var s = Files.list(folder)) { s.filter(Files::isDirectory).map(p -> p.getFileName().toString()).sorted().forEach(names::add); }
            }
            for (String n : names) {
                if (n.isBlank() || n.contains("/") || n.contains("\\") || n.contains("..")) { report.add("팩 이름이 잘못됨: " + n); continue; }
                Path dir = folder.resolve(n);
                if (!Files.isDirectory(dir)) { report.add("팩 폴더 없음: " + n); continue; }
                VoicePack p = VoicePack.load(dir);
                out.add(p);
                report.add("팩 '" + p.name() + "' (" + n + "): 음성 " + p.size() + "개" + (p.problems().isEmpty() ? "" : " · 문제 " + p.problems().size() + "개"));
                for (String pr : p.problems()) report.add("  - " + pr);
            }
        } catch (IOException ex) {
            report.add("사운드팩 폴더를 읽지 못함: " + ex.getMessage());
        }
        return new VoicePacks(out, report);
    }

    static final String README = """
            잠식(Encroach) 외부 음성 팩 폴더
            ================================
            이 폴더는 모드 밖입니다. 여기 넣은 소리는 모드 jar · GitHub 에 들어가지 않습니다.

            1. 팩마다 폴더 하나:  encroach_voicepacks/<팩이름>/
            2. 소리 파일: <음성ID>.ogg 또는 <음성ID>.wav (예: wedge/wedge_0019.ogg)
               - OGG(Vorbis) 권장. WAV 는 PCM 8/16/24/32비트 · 32비트 실수.
               - 스테레오는 자동으로 모노로 합침(거리에 따라 소리가 작아지려면 모노여야 함).
            3. (선택) voicepack.json — 이름 · 화자 · 자막 · 음량:
               {"format":1,"name":"내 팩","speakers":{"wedge":{"name":"웨지","volume":1.0,"pitch":1.0}},
                "voices":{"wedge_0019":{"file":"wedge/wedge_0019.ogg","subtitle":"재장전!","volume":1.0}}}
            4. 설정 파일 config/encroach-voice-client.toml 의 activePacks 에 팩 폴더 이름을 넣고
               게임 안에서 /encroachvoice reload
            5. 파일이 없는 음성은 설정의 fallbackSound(기본 소리)로 대신 나오고 자막은 그대로 뜹니다.

            사용 권한이 있는 소리(직접 녹음 · 허락받은 녹음)만 넣으세요.
            """;
}
