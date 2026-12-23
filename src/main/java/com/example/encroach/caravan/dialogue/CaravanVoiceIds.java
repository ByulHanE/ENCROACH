package com.example.encroach.caravan.dialogue;

/** 캐러밴 상인 음성 목록 — tools/caravan/voice/install.py 가 만듦 (손으로 고치지 말 것). 녹음이 있는 대사만 들어감 */
public final class CaravanVoiceIds {
    private CaravanVoiceIds() {}
    public static final String[] IDS = {"caravan_greet_ally_1", "caravan_greet_ally_2", "caravan_greet_distrust_1", "caravan_greet_distrust_2", "caravan_greet_first_1", "caravan_greet_first_2", "caravan_greet_hostile"};
    private static final java.util.Set<String> SET = java.util.Set.of(IDS);
    public static boolean has(String id) { return id != null && SET.contains(id); }
    /** lang 키 → 음성 파일 이름 (음성대본 make_script.py 와 같은 규칙). dlg.caravan.greet.hostile → caravan_greet_hostile, caravan.encroach.line.poor → caravan_bark_poor */
    public static String idFor(String key) {
        if (key.startsWith("dlg.caravan.")) return "caravan_" + key.substring(12).replace('.', '_');
        if (key.equals("caravan.encroach.line.bye")) return "caravan_bye_1";
        if (key.startsWith("caravan.encroach.line.")) return "caravan_bark_" + key.substring(22).replace('.', '_');
        return null;
    }
}
