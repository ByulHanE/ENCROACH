"""ammo_real.py → src/main/java/com/example/encroach/compat/AmmoNames.java (실제 탄 이름 표, 12/7 · 10차)"""
import sys, os
sys.path.insert(0, os.path.dirname(__file__))
from ammo_real import R, CRUDE
rows = []
for c, g in R.items():
    rows.append(f'        T.put("{c}", new String[][]{{{{"{CRUDE[0]}", "{CRUDE[1]}"}}, {{"{g["normal"][0]}", "{g["normal"][1]}"}}, {{"{g["fmj"][0]}", "{g["fmj"][1]}"}}, {{"{g["ap"][0]}", "{g["ap"][1]}"}}}});')
java = '''package com.example.encroach.compat;

import java.util.HashMap;
import java.util.Map;

/** 실제 탄 이름 (12/7 · 10차, tools/ammo/gen_java_names.py 가 ammo_real.py 로 만든 파일 — 손으로 고치지 말 것).
 *  구경 → [등급(조잡 · 일반 · FMJ · AP)][표기, 한글 설명] */
public final class AmmoNames {
    private AmmoNames() {}
    static final Map<String, String[][]> T = new HashMap<>();
    static {
%s
    }
    /** 예: code("556x45", FMJ) = "M855" · null = 표에 없는 탄종 */
    public static String code(String cal, AmmoGrade.Grade g) { String[][] r = T.get(cal); return r == null ? null : r[g.ordinal()][0]; }
    public static String desc(String cal, AmmoGrade.Grade g) { String[][] r = T.get(cal); return r == null ? null : r[g.ordinal()][1]; }
}
''' % '\n'.join(rows)
open('/home/claude/encroach/src/main/java/com/example/encroach/compat/AmmoNames.java', 'w').write(java)
print('ok')
