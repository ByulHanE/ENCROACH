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
    public static final DeferredHolder<SoundEvent, SoundEvent> DOG_BARK = SOUNDS.register("dog.bark", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("dog.bark")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DOG_GROWL = SOUNDS.register("dog.growl", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("dog.growl")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DOG_WHINE = SOUNDS.register("dog.whine", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("dog.whine")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DOG_PANT = SOUNDS.register("dog.pant", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("dog.pant")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DOG_HURT = SOUNDS.register("dog.hurt", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("dog.hurt")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DOG_DEATH = SOUNDS.register("dog.death", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("dog.death")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DOG_WHISTLE = SOUNDS.register("dog.whistle", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("dog.whistle")));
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
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_APPEAR = SOUNDS.register("boss.appear", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.appear")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_IDLE = SOUNDS.register("boss.idle", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.idle")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_SLAM = SOUNDS.register("boss.slam", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.slam")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_SWEEP = SOUNDS.register("boss.sweep", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.sweep")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_BURROW = SOUNDS.register("boss.burrow", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.burrow")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_SPIT = SOUNDS.register("boss.spit", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.spit")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_HURT = SOUNDS.register("boss.hurt", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.hurt")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_SEVER = SOUNDS.register("boss.sever", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.sever")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_DEATH = SOUNDS.register("boss.death", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.death")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_ROAR = SOUNDS.register("boss.roar", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.roar")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_TONGUE = SOUNDS.register("boss.tongue", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.tongue")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_BITE = SOUNDS.register("boss.bite", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.bite")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_HAIR = SOUNDS.register("boss.hair", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.hair")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_EMERGE = SOUNDS.register("boss.emerge", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("boss.emerge")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_IDLE = SOUNDS.register("bile.idle", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.idle")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_HURT = SOUNDS.register("bile.hurt", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.hurt")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_DEATH = SOUNDS.register("bile.death", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.death")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_VOMIT = SOUNDS.register("bile.vomit", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.vomit")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_SLAM = SOUNDS.register("bile.slam", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.slam")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_GURGLE = SOUNDS.register("bile.gurgle", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.gurgle")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_SQUELCH = SOUNDS.register("bile.squelch", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.squelch")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_STEP = SOUNDS.register("bile.step", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.step")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_SLOSH = SOUNDS.register("bile.slosh", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.slosh")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_SPRAY = SOUNDS.register("bile.spray", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.spray")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_THROW = SOUNDS.register("bile.throw", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.throw")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_SPLAT = SOUNDS.register("bile.splat", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.splat")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_SUCK = SOUNDS.register("bile.suck", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.suck")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_SCREAM = SOUNDS.register("bile.scream", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.scream")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_BURST = SOUNDS.register("bile.burst", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.burst")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_SLAP = SOUNDS.register("bile.slap", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.slap")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_RAM = SOUNDS.register("bile.ram", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.ram")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BILE_RIP = SOUNDS.register("bile.rip", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bile.rip")));
    // 아스피도켈론
    public static final DeferredHolder<SoundEvent, SoundEvent> ASPIDO_HISS = SOUNDS.register("aspido.hiss", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("aspido.hiss")));
    public static final DeferredHolder<SoundEvent, SoundEvent> ASPIDO_BLAST = SOUNDS.register("aspido.blast", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("aspido.blast")));
    public static final DeferredHolder<SoundEvent, SoundEvent> ASPIDO_POP = SOUNDS.register("aspido.pop", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("aspido.pop")));
    public static final DeferredHolder<SoundEvent, SoundEvent> ASPIDO_DASH = SOUNDS.register("aspido.dash", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("aspido.dash")));
    public static final DeferredHolder<SoundEvent, SoundEvent> ASPIDO_SPIN = SOUNDS.register("aspido.spin", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("aspido.spin")));
    public static final DeferredHolder<SoundEvent, SoundEvent> ASPIDO_FLIP = SOUNDS.register("aspido.flip", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("aspido.flip")));
    // 탐식자
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_IDLE = SOUNDS.register("glutton.idle", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.idle")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_SNIFF = SOUNDS.register("glutton.sniff", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.sniff")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_BITE = SOUNDS.register("glutton.bite", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.bite")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_RIP = SOUNDS.register("glutton.rip", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.rip")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_CHEW = SOUNDS.register("glutton.chew", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.chew")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_BURP = SOUNDS.register("glutton.burp", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.burp")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_STUFF = SOUNDS.register("glutton.stuff", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.stuff")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_CLAW = SOUNDS.register("glutton.claw", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.claw")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_MAW = SOUNDS.register("glutton.maw", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.maw")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_VOMIT = SOUNDS.register("glutton.vomit", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.vomit")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_RAGE = SOUNDS.register("glutton.rage", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.rage")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_HURT = SOUNDS.register("glutton.hurt", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.hurt")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GLUTTON_DEATH = SOUNDS.register("glutton.death", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("glutton.death")));
    // ---- 수중 감염체 2세대 (sounds/sea, tools/sea_sfx.py 로 합성)
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_TENTACLE_LASH = SOUNDS.register("sea.tentacle_lash", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.tentacle_lash")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_GRAB = SOUNDS.register("sea.grab", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.grab")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_INK = SOUNDS.register("sea.ink", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.ink")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_GURGLE = SOUNDS.register("sea.gurgle", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.gurgle")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_BITE = SOUNDS.register("sea.bite", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.bite")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_ROAR = SOUNDS.register("sea.roar", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.roar")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_SEVER = SOUNDS.register("sea.sever", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.sever")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_FLESH_HURT = SOUNDS.register("sea.flesh_hurt", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.flesh_hurt")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_FUSE = SOUNDS.register("sea.fuse", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.fuse")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_CLICK = SOUNDS.register("sea.click", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.click")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_SONAR_CHARGE = SOUNDS.register("sea.sonar_charge", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.sonar_charge")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_SONAR = SOUNDS.register("sea.sonar", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.sonar")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_SONAR_BREAK = SOUNDS.register("sea.sonar_break", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.sonar_break")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SEA_SWELL = SOUNDS.register("sea.swell", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("sea.swell")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BAT_SCREECH = SOUNDS.register("bat_screech",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("bat_screech")));

    /** 비명자 비명: 거친 들숨 → 여러 음높이의 박쥐 떼가 한꺼번에 우는 듯한 비명 + 딸깍이는 클릭 무리 + 젖은 저음 + 긴 울림 */
    public static final DeferredHolder<SoundEvent, SoundEvent> SCREAMER_SCREAM = SOUNDS.register("screamer_scream",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("screamer_scream")));

    /** 비명자 평소 소리(여러 목이 수군대듯 젖은 꾸르륵 + 딸깍임) / 다칠 때(짧은 여러 겹 비명) */
    public static final DeferredHolder<SoundEvent, SoundEvent> SCREAMER_IDLE = SOUNDS.register("screamer_idle",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("screamer_idle")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SCREAMER_HURT = SOUNDS.register("screamer_hurt",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("screamer_hurt")));

    /** 군체의 어머니: 평소(깊은 젖은 신음 + 여러 목의 웅얼거림) / 다칠 때 / 죽을 때 / 부름(낮게 울리는 합창 같은 울음) / 산란(꿀렁이는 젖은 소리) */
    // 군체의 어머니 (리워크)
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_SCYTHE = SOUNDS.register("mother.scythe", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother.scythe")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_TAIL = SOUNDS.register("mother.tail", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother.tail")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_QUILLS = SOUNDS.register("mother.quills", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother.quills")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_STAB = SOUNDS.register("mother.stab", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother.stab")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_INJECT = SOUNDS.register("mother.inject", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother.inject")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_BURROW = SOUNDS.register("mother.burrow", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother.burrow")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_PLANT = SOUNDS.register("mother.plant", () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother.plant")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_IDLE = SOUNDS.register("mother_idle",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother_idle")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_HURT = SOUNDS.register("mother_hurt",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother_hurt")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_DEATH = SOUNDS.register("mother_death",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother_death")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_CALL = SOUNDS.register("mother_call",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother_call")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTHER_LAY = SOUNDS.register("mother_lay",
            () -> SoundEvent.createVariableRangeEvent(EncroachMod.id("mother_lay")));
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
