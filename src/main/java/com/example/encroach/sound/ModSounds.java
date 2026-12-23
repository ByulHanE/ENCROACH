package com.example.encroach.sound;

import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 모드 전용 소리 (파일: assets/encroach/sounds/*.ogg, 목록: sounds.json) */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, EncroachMod.MOD_ID);

    /** 비 올 때 재생되는 빗소리 앰비언스 루프 (sounds/ambient/rain.ogg) */
    public static final DeferredHolder<SoundEvent, SoundEvent> RAIN_AMBIENT = SOUNDS.register("ambient.rain", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("ambient.rain")));

    /** 감염 박쥐 비명: 딸깍이는 초음파 연발 → 여러 목이 겹친 쇳소리 비명 → 젖은 꾸르륵 + 동굴 울림 */
    // ---- 반려견 (sounds/dog, tools/dog_sfx.py 로 합성 — 바닐라 늑대 소리를 쓰지 않음)
    /** 녹슨 바퀴 견인차 디젤 공회전 (12/12, tools/mobdocs/gangs/truck_idle_sfx.py 로 합성 — 되풀이용 2.4초) */
    public static final DeferredHolder<SoundEvent, SoundEvent> TRUCK_IDLE = SOUNDS.register("rusty_wheel.truck_idle", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("rusty_wheel.truck_idle")));
    // 재블린 (요구 #270): Superb Warfare 재블린 소리 (GPL-3.0)
    public static final DeferredHolder<SoundEvent, SoundEvent> JAVELIN_LOCKING = SOUNDS.register("javelin.locking", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("javelin.locking")));
    public static final DeferredHolder<SoundEvent, SoundEvent> JAVELIN_LOCKED = SOUNDS.register("javelin.locked", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("javelin.locked")));
    public static final DeferredHolder<SoundEvent, SoundEvent> JAVELIN_FAR = SOUNDS.register("javelin.far", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("javelin.far")));
    // 이글라 (요구 #273): Superb Warfare 이글라 소리 (GPL-3.0)
    public static final DeferredHolder<SoundEvent, SoundEvent> IGLA_LOCKING = SOUNDS.register("igla.locking", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("igla.locking")));
    public static final DeferredHolder<SoundEvent, SoundEvent> IGLA_LOCKED = SOUNDS.register("igla.locked", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("igla.locked")));
    public static final DeferredHolder<SoundEvent, SoundEvent> IGLA_FAR = SOUNDS.register("igla.far", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("igla.far")));
    // ---- 담배 (sounds/smoke, tools/smoke/sfx.py 로 합성)
    public static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> SMOKE = new java.util.HashMap<>();
    static {
        for (String n : new String[]{"rustle", "pull", "lid_open", "lid_close", "strike", "match", "scrape", "shake", "inhale", "exhale", "flick", "land"})
            SMOKE.put(n, SOUNDS.register("smoke." + n, () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("smoke." + n))));
    }
    // ---- 그라프비트니르 (sounds/boss, tools/boss_sfx.py 로 합성)
    // ---- 정신력 (sounds/sanity, tools/sanity/sfx.py 로 합성) — 요구 #179
    public static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> SANITY = new java.util.HashMap<>();
    static {
        for (String n : new String[]{"whisper", "ringing", "stinger"})
            SANITY.put(n, SOUNDS.register("sanity." + n, () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sanity." + n))));
    }
    // 아스피도켈론
    // 탐식자
    public static final DeferredHolder<SoundEvent, SoundEvent> FEED_BITE = SOUNDS.register("feed.bite", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("feed.bite")));
    public static final DeferredHolder<SoundEvent, SoundEvent> FEED_CHEW = SOUNDS.register("feed.chew", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("feed.chew")));
    /** 시체 고치가 터지며 감염체가 기어 나옴 */
    public static final DeferredHolder<SoundEvent, SoundEvent> CORPSE_BURST = SOUNDS.register("corpse_burst",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("corpse_burst")));


    // ---- 인젝터: 꺼내기 → 뚜껑 → 찌름(용수철) → 약물 주입 → 뽑기 → 던짐 → 바닥에 떨어져 튕김
    public static final DeferredHolder<SoundEvent, SoundEvent> INJECTOR_DRAW = SOUNDS.register("injector_draw",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("injector_draw")));
    public static final DeferredHolder<SoundEvent, SoundEvent> INJECTOR_CAP = SOUNDS.register("injector_cap",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("injector_cap")));
    public static final DeferredHolder<SoundEvent, SoundEvent> INJECTOR_JAB = SOUNDS.register("injector_jab",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("injector_jab")));
    public static final DeferredHolder<SoundEvent, SoundEvent> INJECTOR_INJECT = SOUNDS.register("injector_inject",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("injector_inject")));
    public static final DeferredHolder<SoundEvent, SoundEvent> INJECTOR_PULL = SOUNDS.register("injector_pull",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("injector_pull")));
    public static final DeferredHolder<SoundEvent, SoundEvent> INJECTOR_TOSS = SOUNDS.register("injector_toss",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("injector_toss")));
    public static final DeferredHolder<SoundEvent, SoundEvent> INJECTOR_LAND = SOUNDS.register("injector_land",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("injector_land")));

    private ModSounds() {}

    /**
     * ACR 대원 상황 음성 (무전). 지금은 임시 무전 잡음 소리 — 나중에 음성 AI 로 만든 파일을
     * assets/encroach/sounds/acr/<키>_<번호>.ogg 로 덮어쓰면 그대로 바뀜 (번호 0~2, sounds.json 에서 무작위).
     */
    public static final String[] VOICE_KEYS = {"contact", "tighten", "reload", "frag_out", "flash_out", "smoke_out", "man_down", "help", "medic",
            "moving", "moving_casualty", "covering", "healing", "blind", "sniper", "target_down", "clear", "cough"};
    /** 국가 세력: st_ = 경찰·방역군 무전, cv_ = 시민 육성 */
    public static final String[] STATE_KEYS = {"st_contact", "st_suspect", "st_infected", "st_acr", "st_reload", "st_frag_out", "st_flash_out", "st_smoke_out",
            "st_man_down", "st_help", "st_medic", "st_moving", "st_moving_casualty", "st_covering", "st_healing", "st_blind", "st_target_down", "st_clear",
            "st_tighten", "st_warn", "cv_scream", "cv_help", "cv_plead", "cv_angry", "cv_greet", "cv_flee"};
    private static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> VOICE = new java.util.HashMap<>();
    static {
        for (String k : VOICE_KEYS) VOICE.put(k, SOUNDS.register("acr." + k, () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("acr." + k))));
        for (String k : STATE_KEYS) VOICE.put(k, SOUNDS.register("state." + k, () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("state." + k))));
    }
    // ---- 캐러밴 상인 대사 음성 (sounds/voice/caravan, tools/caravan/voice/install.py 로 넣음 — 맨얼굴 · 방독면 두 벌, 12/11)
    private static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> CARAVAN = new java.util.HashMap<>();
    static {
        for (String id : com.example.encroach.caravan.dialogue.CaravanVoiceIds.IDS)
            for (String n : new String[]{"voice." + id, "voice." + id + ".mask"})
                CARAVAN.put(n, SOUNDS.register(n, () -> SoundEvent.createVariableRangeEvent(EncroachMod.id(n))));
    }
    /** 캐러밴 상인 대사 음성 — 녹음이 없으면 null */
    public static SoundEvent caravan(String id, boolean mask) {
        if (!com.example.encroach.caravan.dialogue.CaravanVoiceIds.has(id)) return null;
        DeferredHolder<SoundEvent, SoundEvent> h = CARAVAN.get("voice." + id + (mask ? ".mask" : ""));
        return h == null || !h.isBound() ? null : h.get();
    }
    public static SoundEvent voice(String key) {
        DeferredHolder<SoundEvent, SoundEvent> h = VOICE.get(key);
        return h == null || !h.isBound() ? null : h.get();
    }
}
