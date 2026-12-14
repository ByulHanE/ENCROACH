"""방역 봉쇄선 · 물린 상처 lang (12/11) — python3 tools/quarantine/lang.py  (포자 폭풍 키는 지움)"""
import json, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
L = {
 "message.encroach.blockade.warn": ("[방역 본부] %s, %s 일대 반경 %s칸 봉쇄 예정. 약 %s분 뒤 통행이 금지됩니다. 구역을 드나들 때는 검문소에서 검사를 받으십시오.",
                                    "[Quarantine HQ] The area around %s, %s (radius %s) will be sealed off in about %s min. Pass only through checkpoints and submit to inspection."),
 "message.encroach.blockade.start": ("[방역 본부] %s, %s 일대 봉쇄 시작. 검문소 외 통행 금지. 무단 통과자에게는 발포합니다.",
                                     "[Quarantine HQ] Area around %s, %s is now sealed. No passage except through checkpoints. Trespassers will be shot."),
 "message.encroach.blockade.end": ("[방역 본부] 봉쇄가 해제됐습니다. 검문소를 철수합니다.", "[Quarantine HQ] The blockade has been lifted. Checkpoints are withdrawing."),
 "caravan.encroach.line.blockade": ("방역군이 길을 막는대! 짐 싼다, 오늘 장사는 끝이야.", "The army's sealing the roads! Packing up - we're done for today."),
 "message.encroach.caravan.blockade_closed": ("캐러밴 장터가 방역 봉쇄를 피해 문을 닫았습니다.", "The caravan market closed ahead of the quarantine blockade."),
 "message.encroach.caravan.blockade_cancel": ("방역 봉쇄 때문에 캐러밴 장이 취소됐습니다.", "The caravan market was called off because of the quarantine blockade."),
 "quarantine.encroach.cp.stop": ("정지! 봉쇄 검문입니다. 그 자리에서 움직이지 마십시오. 측정기 검사하겠습니다.", "Halt! Quarantine checkpoint. Do not move. Scanning now."),
 "quarantine.encroach.cp.strip": ("몸을 확인해야 합니다. 벗으십시오 — %s (%s초)", "We need to check your body. Remove it - %s (%s s)"),
 "quarantine.encroach.cp.infected": ("측정기 반응 — 감염자다! 사격!", "Scanner's hot - infected! Open fire!"),
 "quarantine.encroach.cp.bite": ("물린 자국이다! 사격 개시!", "Bite mark! Open fire!"),
 "quarantine.encroach.cp.deep": ("상처가 있군. 정밀 검사하겠습니다. 움직이지 마십시오.", "You've got a wound. Running a full check. Don't move."),
 "quarantine.encroach.cp.deep_scar": ("오래된 상처… 측정기에 반응이 있다. 정밀 검사합니다.", "Old scar... and the scanner reacts. Running a full check."),
 "quarantine.encroach.cp.latent": ("잠복 감염 확인! 사격!", "Latent infection confirmed! Fire!"),
 "quarantine.encroach.cp.turned": ("감염 수치가 잡힙니다. 통과 불가. 돌아가십시오.", "Infection reading detected. No passage. Turn back."),
 "quarantine.encroach.cp.pass": ("이상 없음. 통과하십시오. 안쪽은 정리가 안 됐으니 조심하고.", "Clear. Move along - inside isn't cleaned up yet, watch yourself."),
 "quarantine.encroach.cp.refuse": ("검사 거부! 제압해!", "Refusing inspection! Take them down!"),
 "quarantine.encroach.cp.run": ("도주자 발생! 사격!", "Runner! Fire!"),
 "quarantine.encroach.cp.cross": ("봉쇄선 무단 통과! 발포한다!", "Blockade breach! Opening fire!"),
 "quarantine.encroach.slot.head": ("머리 장비", "headgear"),
 "quarantine.encroach.slot.chest": ("상의 장비", "upper-body gear"),
 "quarantine.encroach.slot.legs": ("하의 장비", "leg gear"),
 "quarantine.encroach.bar_scan": ("검문 중 — 측정기 검사 %s초", "Checkpoint - scanning %s s"),
 "quarantine.encroach.bar_strip": ("장비를 벗으세요 — %s초", "Remove your gear - %s s"),
 "quarantine.encroach.bar_deep": ("정밀 검사 중 — %s초", "Full check - %s s"),
 "quarantine.encroach.bar_pass": ("검문 통과 — 봉쇄가 풀릴 때까지 자유롭게 드나들 수 있다", "Cleared - free to pass until the blockade is lifted"),
 "body.encroach.st.bite_1": ("물림", "BITTEN"),
 "body.encroach.st.bite_2": ("딱지", "SCAB"),
 "body.encroach.st.bite_3": ("흉터", "SCAR"),
 "body.encroach.st.bite_band": ("붕대", "BANDAGED"),
 "body.encroach.tip.bite_1": ("물린 상처 — 생상처. 약 %s분 뒤 딱지가 앉음", "Bite wound - fresh. Scabs over in about %s min"),
 "body.encroach.tip.bite_2": ("물린 상처 — 딱지. 약 %s분 뒤 흉터가 됨", "Bite wound - scabbed. Turns to a scar in about %s min"),
 "body.encroach.tip.bite_3": ("물린 자국 — 흉터. 약 %s분 뒤 사라짐", "Bite mark - scar. Fades in about %s min"),
 "body.encroach.tip.bite_cover": ("붕대를 감으면 빨리 낫고 상처가 가려짐. 장비로 가리지 않으면 남들 눈에 보임", "A bandage speeds healing and hides it. Visible to others unless gear covers it"),
 "body.encroach.tip.bite_banded": ("붕대를 감음 — 빨리 낫는 중 (붕대도 검문소에선 의심받음)", "Bandaged - healing faster (checkpoints still find bandages suspicious)"),
 "body.encroach.tip.bite_seen": ("장비로 가리지 않으면 남들 눈에 보임", "Visible to others unless gear covers it"),
}
GONE = ["message.encroach.storm.warn", "message.encroach.storm.start", "message.encroach.storm.end", "message.encroach.storm.inhaled",
        "message.encroach.storm.filtered", "caravan.encroach.line.storm", "message.encroach.caravan.storm_closed", "message.encroach.caravan.storm_cancel"]
for code, k in (("ko_kr", 0), ("en_us", 1)):
    p = os.path.join(ROOT, f"src/main/resources/assets/encroach/lang/{code}.json"); d = json.load(open(p, encoding="utf-8"))
    for g in GONE: d.pop(g, None)
    for key, v in L.items(): d[key] = v[k]
    json.dump(d, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("ok", len(L), "removed", len(GONE))
