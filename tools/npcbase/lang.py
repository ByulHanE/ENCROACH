"""사람 NPC 공통 바탕 lang (12/11) — python3 tools/npcbase/lang.py"""
import json, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
L = {
 "npc.encroach.info.none": ("가까이(8칸) 있거나 바라보는(24칸) 사람 NPC 가 없음", "No human NPC in view (24) or nearby (8)"),
 "npc.encroach.info.morale": ("사기", "Morale"),
 "npc.encroach.info.broken": ("꺾임", "BROKEN"),
 "npc.encroach.info.sees": ("나를 보고 있음: %s · 지금 표적: %s", "Notices you: %s · Current target: %s"),
 "npc.encroach.info.memory": ("  기억: %s — %s초 전, 마지막 자리 %s %s %s", "  Memory: %s - %s s ago, last at %s %s %s"),
 "npc.encroach.info.heard": ("  들은 소리: %s — %s %s %s 쪽, %s초 더 살핌", "  Heard: %s - toward %s %s %s, watching %s s more"),
 "npc.encroach.yes": ("예", "yes"), "npc.encroach.no": ("아니요", "no"),
 "npc.encroach.trait.courage": ("용기  ", "Courage   "), "npc.encroach.trait.aggression": ("공격성", "Aggression"),
 "npc.encroach.trait.discipline": ("규율  ", "Discipline"), "npc.encroach.trait.teamwork": ("협동  ", "Teamwork  "), "npc.encroach.trait.greed": ("탐욕  ", "Greed     "),
 "npc.encroach.why.hurt": ("맞음", "hurt"), "npc.encroach.why.ally_down": ("동료가 쓰러짐", "ally down"), "npc.encroach.why.leader_down": ("분대장이 쓰러짐", "leader down"),
 "npc.encroach.why.surrounded": ("포위됨", "surrounded"), "npc.encroach.why.outnumbered": ("적이 훨씬 많음", "outnumbered"), "npc.encroach.why.advantage": ("수적 우위", "advantage"),
 "npc.encroach.why.cover": ("엄폐 뒤", "in cover"), "npc.encroach.why.kill": ("적을 쓰러뜨림", "kill"), "npc.encroach.why.gunfire": ("가까운 총소리", "gunfire nearby"),
 "npc.encroach.sound.gunfire": ("총소리", "gunfire"), "npc.encroach.sound.explosion": ("폭발", "explosion"), "npc.encroach.sound.block_break": ("블록 부수는 소리", "block breaking"),
 "npc.encroach.sound.door": ("문 소리", "door"), "npc.encroach.sound.step": ("발소리", "footsteps"), "npc.encroach.sound.bark": ("개 짖는 소리", "barking"),
 "npc.encroach.sound.scream": ("비명", "scream"), "npc.encroach.sound.other": ("소리", "noise"),
 "radio.encroach.fallback": ("물러난다! 엄폐해!", "Fall back! Get to cover!"),
}
for code, k in (("ko_kr", 0), ("en_us", 1)):
    p = os.path.join(ROOT, f"src/main/resources/assets/encroach/lang/{code}.json"); d = json.load(open(p, encoding="utf-8"))
    for key, v in L.items(): d[key] = v[k]
    json.dump(d, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("ok", len(L))
