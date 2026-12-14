"""모션 개편 (12/7) geo 손질 — 설치된 근접무기 geo 에 바로 씀 (모델을 다시 만들면 이 스크립트도 다시 돌릴 것).
  · 파이프렌치: 무기 뼈를 손잡이 기준 180° → 턱이 앞(휘두르는 쪽) (예전엔 거꾸로 들림)
  · 두 손 긴 무기: 3인칭 쥐는 점(thirdperson_hand)을 자루 끝 오른손 자리로 (예전엔 너무 짧게 잡음)"""
import json
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun/geo_models/melee'
TP_Y = {'fire_axe': 1.6, 'sledgehammer': 1.5, 'shovel': 1.2, 'road_sign': -1.0, 'pitchfork': 2.0, 'wood_spear': 3.0}
WROT = {'pipe_wrench': [0, 180, 0]}
for wid in set(TP_Y) | set(WROT):
    p = f'{A}/{wid}_geo.json'; d = json.load(open(p))
    for b in d['minecraft:geometry'][0]['bones']:
        if b['name'] == 'thirdperson_hand' and wid in TP_Y: b['pivot'][1] = TP_Y[wid] + 0.3
        if b['name'] == 'weapon' and wid in WROT: b['rotation'] = WROT[wid]
    json.dump(d, open(p, 'w'), indent=1); print('geo', wid)
