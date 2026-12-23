"""ammo_ballistics.py → compat/AmmoBallistics.java (12/7 · 11차, 손으로 고치지 말 것)"""
import sys, os
sys.path.insert(0, os.path.dirname(__file__))
from ammo_ballistics import BASE, B, CRUDE
rows = []
for c, (s, f, g, l) in BASE.items():
    b = B[c]
    rows.append(f'        T.put("{c}", new float[]{{{s}F, {f}F, {g}F, {l}F, {CRUDE[0]}F, {CRUDE[1]}F, {b["normal"][0]}F, {b["normal"][1]}F, {b["fmj"][0]}F, {b["fmj"][1]}F, {b["ap"][0]}F, {b["ap"][1]}F}});')
java = '''package com.example.encroach.compat;

import java.util.HashMap;
import java.util.Map;

/** 탄도 표 (12/7 · 11차, tools/ammo/gen_java_ballistics.py 가 ammo_ballistics.py 로 만든 파일 — 손으로 고치지 말 것).
 *  구경 → {기준 총구 속도(블록/초), friction, gravity, 수명(초), 조잡 vf, dm, 일반 vf, dm, FMJ vf, dm, AP vf, dm}
 *  vf = 총구 속도 배율 · dm = 공기 저항(friction) 배율 — 실제 탄끼리의 상대 차이 */
public final class AmmoBallistics {
    private AmmoBallistics() {}
    static final Map<String, float[]> T = new HashMap<>();
    static {
%s
    }
    public static float[] base(String cal) { return T.get(cal); }
    /** {vf, dm} · null = 표에 없는 탄종 */
    public static float[] mul(String cal, AmmoGrade.Grade g) { float[] r = T.get(cal); return r == null ? null : new float[]{r[4 + g.ordinal() * 2], r[5 + g.ordinal() * 2]}; }
}
''' % '\n'.join(rows)
open('/home/claude/encroach/src/main/java/com/example/encroach/compat/AmmoBallistics.java', 'w').write(java)
print('ok')
