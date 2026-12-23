"""갱단 잿빛 이빨 lang (12/11) — python3 tools/mobdocs/gangs/gang_lang.py"""
import json, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../.."))
L = {
 "entity.encroach.ash_teeth_leader": ("잿빛 이빨 우두머리", "Ash Teeth Boss"),
 "entity.encroach.ash_teeth_gunner": ("잿빛 이빨 총잡이", "Ash Teeth Gunner"),
 "entity.encroach.ash_teeth_rusher": ("잿빛 이빨 돌격조", "Ash Teeth Rusher"),
 "entity.encroach.ash_teeth_melee": ("잿빛 이빨 근접조", "Ash Teeth Brawler"),
 "entity.encroach.ash_teeth_decoy": ("수상한 생존자", "Suspicious Survivor"),
 "faction.encroach.ash_teeth": ("[잿빛 이빨] ", "[Ash Teeth] "),
 "radio.encroach.gt_threat1": ("두 번 말 안 한다.", "I won't say it twice."),
 "radio.encroach.gt_threat2": ("가방 내려놔.", "Drop the bag."),
 "radio.encroach.gt_threat3": ("뒤돌아보지 마.", "Don't look back."),
 "radio.encroach.gt_threat4": ("한 발짝만 더 와 봐.", "Take one more step. Go on."),
 "radio.encroach.gt_attack": ("털어!", "Take 'em!"),
 "radio.encroach.gt_flee": ("튀어! 흩어져!", "Run! Split up!"),
 "radio.encroach.gt_reveal": ("미안하게 됐네.", "Sorry about this."),
 "radio.encroach.man_down": ("한 명 쓰러졌다!", "Man down!"),
}
for code, k in (("ko_kr", 0), ("en_us", 1)):
    p = os.path.join(ROOT, f"src/main/resources/assets/encroach/lang/{code}.json"); d = json.load(open(p, encoding="utf-8"))
    for key, v in L.items():
        if key == "radio.encroach.man_down" and key in d: continue        # 이미 있으면 그대로
        d[key] = v[k]
    json.dump(d, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("ok", len(L))
