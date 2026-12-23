package com.example.encroach.client.npc;

/** tools/pmc_anim.py 가 만든 파일 — 직접 고치지 말 것. 사람 NPC(ACR·국가 세력) 관절 애니메이션 키프레임 (도, 기본 자세 = 1e9)
 *  채널 27개: 머리 0-2, 상체 3-5, 오른팔 6-8, 왼팔 9-11, 오른다리 12-14, 왼다리 15-17, 루트 18-22, 오른·왼 팔꿈치 23-24, 오른·왼 무릎 25-26 */
public final class PmcAnimTable {
    public static final int[] LEN = {0, 26, 19, 34, 26, 32, 40, 93, 121, 145, 50, 112, 57, 80, 24, 20, 24, 20, 20, 100, 40, 26, 24, 30, 12, 30, 64, 58, 160, 30, 40, 44, 38, 60, 32, 18, 18, 14, 28, 40, 64, 36, 30, 80, 56, 72, 34, 32, 72, 84, 64, 60, 24, 32, 30, 70, 80, 26, 48, 60, 64, 40, 60, 26, 48, 40, 14, 16, 18, 44, 46, 84, 26, 76, 26};
    public static final boolean[] LOOP = {false, false, false, false, false, true, true, false, false, false, false, false, false, true, false, true, true, true, true, false, true, false, true, true, false, false, false, false, true, false, true, false, false, true, false, false, false, false, false, false, false, false, false, true, false, true, false, false, false, false, true, false, true, true, false, false, true, false, false, true, true, false, false, false, false, true, false, false, false, false, false, false, false, false, false};
    /** 빈사 자세에서 바로 이어지는 동작: 시작할 때 서 있는 자세와 섞지 않음 */
    public static final boolean[] SNAP = {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, true, false, true, false, true, true, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, true, false, false, false, false, false, false, false, false};
    /** 키프레임: assets/encroach/npc/pmc_anim_keys.txt (예전 자바 배열 글 그대로 — 12/12, 코드 64KB 한도 때문에 옮김) */
    public static final float[][][] KEYS = load();

    private static float[][][] load() {
        String s;
        try (var in = PmcAnimTable.class.getResourceAsStream("/assets/encroach/npc/pmc_anim_keys.txt")) {
            s = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) { throw new IllegalStateException("encroach: pmc_anim_keys.txt 를 못 읽음", e); }
        StringBuilder b = new StringBuilder(s.length());                        // 주석 빼기
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '/') { while (i < s.length() && s.charAt(i) != '\n') i++; continue; }
            if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '*') { int j = s.indexOf("*/", i + 2); i = j < 0 ? s.length() : j + 1; continue; }
            b.append(c);
        }
        String t = b.toString();
        int[] pos = {t.indexOf('{', t.indexOf("KEYS"))};
        java.util.List<java.util.List<float[]>> acts = new java.util.ArrayList<>();
        expect(t, pos, '{');
        while (true) {
            skip(t, pos);
            if (t.charAt(pos[0]) == '}') break;
            expect(t, pos, '{');
            java.util.List<float[]> rows = new java.util.ArrayList<>();
            while (true) {
                skip(t, pos);
                if (t.charAt(pos[0]) == '}') { pos[0]++; break; }
                expect(t, pos, '{');
                java.util.List<Float> v = new java.util.ArrayList<>();
                while (true) {
                    skip(t, pos);
                    if (t.charAt(pos[0]) == '}') { pos[0]++; break; }
                    int st = pos[0];
                    while ("-+.0123456789eE".indexOf(t.charAt(pos[0])) >= 0) pos[0]++;
                    v.add(Float.parseFloat(t.substring(st, pos[0])));
                    if (t.charAt(pos[0]) == 'F' || t.charAt(pos[0]) == 'f') pos[0]++;
                    comma(t, pos);
                }
                float[] r = new float[v.size()];
                for (int k = 0; k < r.length; k++) r[k] = v.get(k);
                rows.add(r);
                comma(t, pos);
            }
            acts.add(rows);
            comma(t, pos);
        }
        float[][][] out = new float[Math.max(acts.size(), LEN.length)][][];
        for (int i = 0; i < out.length; i++) out[i] = i < acts.size() ? acts.get(i).toArray(new float[0][]) : new float[0][];
        if (acts.size() != LEN.length) System.err.println("[encroach] pmc_anim_keys.txt: 동작 " + acts.size() + "개 / LEN " + LEN.length + "개 — 툴을 다시 돌릴 것");
        return out;
    }
    private static void skip(String t, int[] p) { while (Character.isWhitespace(t.charAt(p[0]))) p[0]++; }
    private static void expect(String t, int[] p, char c) { skip(t, p); if (t.charAt(p[0]) != c) throw new IllegalStateException("encroach: pmc_anim_keys.txt 형식 (" + p[0] + ")"); p[0]++; }
    private static void comma(String t, int[] p) { skip(t, p); if (t.charAt(p[0]) == ',') p[0]++; }
    private PmcAnimTable() {}
}
