package com.example.encroach.caravan.dialogue.client;

import com.example.encroach.caravan.dialogue.DialoguePayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * 캐러밴 상인 대화 화면 (12/10 · 77, 「대화 · 임무 · 약탈 기획서」 — 실제 대화처럼 · 3인칭 대각선 · 폴아웃 4식 카메라).
 *  위 · 아래 검은 띠(카메라와 함께 들어옴) · 아래 왼쪽 자막 상자(이름표 + 한 글자씩) · 오른쪽 아래 대답(상인 말이 끝나면 아래에서 하나씩 올라옴).
 *  대답을 고르면 그 말이 내 자막(초록 이름표)이 되며 B 컷 → 서버의 다음 말. Space = 글자 다 보이기 / 넘기기, 1~4 · 클릭 = 대답, H = 대화 기록, ESC = 끝.
 *  화면 표시(핫바 · 십자선 · 이름표)는 DialogueCamera 가 숨김. 기존 거래 화면 색(녹슨 갈색 · 노랑 경고 띠 · 골판지 · 마스킹 테이프).
 */
public class DialogueScreen extends Screen {
    static final double CPS_M = 22, CPS_P = 45, HOLD_M = 0.7, HOLD_P = 0.6;

    static final class Seg {
        boolean me; String text; char shot; List<Component> choices = new ArrayList<>(); List<Boolean> red = new ArrayList<>();
        boolean close, abort; int then;
        double start = -1; int shown; double typeEnd = -1;
        // 녹음된 대사 (12/11): 줄마다 음성 이름("" = 없음) · 줄 시작 글자 위치 · 상인이 방독면을 썼는지 · 지금까지 튼 줄
        List<String> voices = new ArrayList<>(); List<Integer> starts = new ArrayList<>(); boolean mask; int voiceIdx = -1;
    }
    private net.minecraft.client.resources.sounds.SoundInstance voice;
    private double lastT = -1;
    private final int entity;
    private final ArrayDeque<Seg> queue = new ArrayDeque<>();
    private Seg cur;
    private final List<String[]> log = new ArrayList<>();
    private boolean showLog, ending;
    private Component name = Component.literal("?"), repLevel = Component.empty(), top = null;   // top: 위 띠 글을 통째로 (까마귀 우편 — 신뢰도 · 거래 횟수, 12/11)
    private int rep, tickets, merchantRun;
    private double choiceAt = -1; private int sel = -1, picked = -1; private double pickedAt;
    private int then;

    DialogueScreen(int entity) { super(Component.translatable("dlg.encroach.log")); this.entity = entity; }

    /** 서버에서 상인 말이 옴 */
    public static void receive(DialoguePayloads.Show m) {
        Minecraft mc = Minecraft.getInstance();
        CompoundTag t = m.data();
        DialogueScreen s = mc.screen instanceof DialogueScreen d && d.entity == m.entity() ? d : null;
        if (t.getBoolean("Abort")) { if (s != null) s.leave(0); else DialogueCamera.stop(); return; }
        if (s == null) {
            s = new DialogueScreen(m.entity());
            mc.setScreen(s);
            DialogueCamera.begin(m.entity());
        }
        s.accept(t);
    }
    void accept(CompoundTag t) {
        var reg = Minecraft.getInstance().level.registryAccess();
        if (t.contains("Name")) name = Component.Serializer.fromJson(t.getString("Name"), reg);
        if (t.contains("RepLevel")) repLevel = Component.Serializer.fromJson(t.getString("RepLevel"), reg);
        rep = t.getInt("Rep"); tickets = t.getInt("Tickets");
        top = t.contains("Top") ? Component.Serializer.fromJson(t.getString("Top"), reg) : null;
        Seg s = new Seg();
        StringBuilder sb = new StringBuilder();
        ListTag lines = t.getList("Lines", Tag.TAG_STRING);
        ListTag vs = t.getList("Voices", Tag.TAG_STRING);
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) sb.append('\n');
            s.starts.add(sb.length()); s.voices.add(i < vs.size() ? vs.getString(i) : "");
            Component c = Component.Serializer.fromJson(lines.getString(i), reg); sb.append(c == null ? "" : c.getString());
        }
        s.mask = t.getBoolean("Mask");
        s.text = sb.toString(); s.shot = t.getString("Shot").isEmpty() ? 'A' : t.getString("Shot").charAt(0);
        ListTag ch = t.getList("Choices", Tag.TAG_COMPOUND);
        for (int i = 0; i < ch.size(); i++) { CompoundTag c = ch.getCompound(i); s.choices.add(Component.Serializer.fromJson(c.getString("Text"), reg)); s.red.add(c.getBoolean("Red")); }
        s.close = t.getBoolean("Close"); s.then = t.getInt("Then");
        if (s.text.isEmpty() && s.close) { leave(s.then); return; }
        queue.add(s);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) {}
    @Override public boolean shouldCloseOnEsc() { return false; }

    static double now() { return DialogueCamera.now(); }
    static double typeTime(String s, double cps) {
        double t = 0; for (char c : s.toCharArray()) t += (c == '…' ? 6 : ".?!".indexOf(c) >= 0 ? 4 : 1) / cps; return t;
    }
    static int typed(String s, double el, double cps) {
        double acc = 0; int n = 0;
        for (char c : s.toCharArray()) { double d = (c == '…' ? 6 : ".?!".indexOf(c) >= 0 ? 4 : 1) / cps; if (acc + d > el) break; acc += d; n++; }
        return n;
    }

    // ---------------------------------------------------------------- 진행
    @Override public void tick() {
        double t = now(), dt = lastT < 0 ? 0 : t - lastT; lastT = t;
        if (ending) return;
        if (cur == null || (done(cur) && !waiting(cur) && t >= cur.typeEnd + (cur.me ? HOLD_P : HOLD_M) && !queue.isEmpty() && !voiceBusy())) next();
        if (cur == null) return;
        int was = cur.shown;
        cur.shown = typed(cur.text, t - cur.start, cur.me ? CPS_P : CPS_M);
        if (!cur.me) {                                                                                    // 녹음된 대사: 줄 시작에서 음성을 틂 · 앞 줄 음성이 안 끝났으면 글자도 기다림
            int nl = cur.voiceIdx + 1;
            if (nl < cur.starts.size() && cur.shown >= cur.starts.get(nl)) {
                if (voiceBusy()) { cur.start += dt; cur.shown = Math.min(cur.shown, Math.max(was, cur.starts.get(nl))); }
                else { cur.voiceIdx = nl; playVoice(cur.voices.get(nl), cur.mask); }
            }
        }
        if (cur.shown > was && !cur.me && !lineVoiced(cur) && cur.shown % 2 == 0 && cur.shown < cur.text.length())    // 말소리 (작게, 녹음 없는 줄만)
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BIT.value(), 1.5F + (cur.shown % 5) * 0.06F, 0.09F));
        if (cur.typeEnd < 0 && done(cur)) cur.typeEnd = t;
        if (!cur.me && cur.shot == 'A' && t - cur.start > 4 && cur.text.indexOf('\n') > 0 && cur.shown > cur.text.indexOf('\n') && DialogueCamera.active()) { cur.shot = 'C'; DialogueCamera.cut('C'); }   // 길게 말하면 A → C
        if (done(cur) && !cur.choices.isEmpty() && choiceAt < 0 && t >= cur.typeEnd + 0.25) { choiceAt = t; sel = 0; }
        if (done(cur) && cur.close && t >= cur.typeEnd + 1.4 && !voiceBusy()) leave(cur.then);
        if (picked >= 0 && t - pickedAt > 0.35) { int i = picked; picked = -1; say(i); }
    }
    boolean done(Seg s) { return s.shown >= s.text.length(); }
    /** 지금 글자가 나오는 줄에 녹음이 있는지 */
    boolean lineVoiced(Seg s) {
        int li = 0; for (int i = 0; i < s.starts.size(); i++) if (s.shown >= s.starts.get(i)) li = i;
        return li < s.voices.size() && !s.voices.get(li).isEmpty();
    }
    boolean voiceBusy() { return voice != null && minecraft != null && minecraft.getSoundManager().isActive(voice); }
    void stopVoice() { if (voice != null && minecraft != null) minecraft.getSoundManager().stop(voice); voice = null; }
    /** 상인 음성 — 방독면을 썼으면 먹먹한 쪽. 상인 몸에서 남 (거리 · 방향 반영) */
    void playVoice(String id, boolean mask) {
        stopVoice();
        if (id == null || id.isEmpty()) return;
        var ev = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.get(com.example.encroach.EncroachMod.id("voice." + id + (mask ? ".mask" : "")));
        if (ev == null) return;
        net.minecraft.world.entity.Entity e = minecraft.level == null ? null : minecraft.level.getEntity(entity);
        voice = e != null ? new net.minecraft.client.resources.sounds.EntityBoundSoundInstance(ev, net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 1.0F, e, e.getRandom().nextLong())
                : SimpleSoundInstance.forUI(ev, 1.0F, 1.0F);
        minecraft.getSoundManager().play(voice);
    }
    boolean waiting(Seg s) { return !s.choices.isEmpty(); }
    void next() {
        Seg s = queue.poll();
        if (s == null) return;
        if (cur != null) log.add(new String[]{cur.me ? "me" : "m", cur.text});
        cur = s; s.start = now(); s.shown = 0; choiceAt = -1; sel = -1;
        char k = s.me ? 'B' : s.shot;
        if (!s.me) { merchantRun++; if (k == 'A' && merchantRun % 2 == 0) k = 'C'; } else merchantRun = 0;
        s.shot = k;
        DialogueCamera.cut(k);
    }
    /** 대답 i 를 말함 → 내 자막 + 서버로 */
    void say(int i) {
        if (cur == null || i < 0 || i >= cur.choices.size()) return;
        Seg me = new Seg(); me.me = true; me.text = cur.choices.get(i).getString(); me.shot = 'B';
        cur.choices.clear(); choiceAt = -1; stopVoice();
        queue.addFirst(me);
        cur.typeEnd = Math.min(cur.typeEnd, now() - 5);                                     // 바로 다음으로
        PacketDistributor.sendToServer(new DialoguePayloads.Choose(entity, i));
    }
    void pick(int i) {
        if (cur == null || choiceAt < 0 || picked >= 0 || i < 0 || i >= cur.choices.size()) return;
        picked = i; sel = i; pickedAt = now();
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), cur.red.get(i) ? 0.7F : 1.1F, 0.4F));
    }
    /** 끝: 카메라를 돌려놓은 뒤 서버에 알리고 닫음 */
    void leave(int then) {
        if (ending) return;
        ending = true; this.then = then;
        if (then != 0 || cur == null || !cur.close) stopVoice();                    // 작별 인사는 끝까지 들림
        DialogueCamera.finish(() -> {
            PacketDistributor.sendToServer(new DialoguePayloads.End(entity, this.then));
            if (minecraft.screen == this) minecraft.setScreen(null);
        });
    }
    @Override public void removed() {
        super.removed();
        if (!ending) stopVoice();
        if (!ending) { ending = true; PacketDistributor.sendToServer(new DialoguePayloads.End(entity, 0)); }
        if (DialogueCamera.active()) DialogueCamera.stop();
    }

    // ---------------------------------------------------------------- 입력 (키 번호: ESC 256 · H 72 · 1~9 49~57 · ↑ 265 · ↓ 264 · Enter 257 · Space 32)
    @Override public boolean keyPressed(int key, int sc, int mods) {
        if (key == 256) { leave(0); return true; }
        if (key == 72) { showLog = !showLog; return true; }
        if (key >= 49 && key <= 57) { pick(key - 49); return true; }
        if (key == 265 && choiceAt >= 0 && cur != null) { sel = Math.max(0, sel - 1); return true; }
        if (key == 264 && choiceAt >= 0 && cur != null) { sel = Math.min(cur.choices.size() - 1, sel + 1); return true; }
        if (key == 257 && choiceAt >= 0) { pick(sel); return true; }
        if (key == 32) { skip(); return true; }
        return super.keyPressed(key, sc, mods);
    }
    void skip() {
        if (cur == null) return;
        if (!done(cur)) { cur.start = now() - typeTime(cur.text, cur.me ? CPS_P : CPS_M) - 0.01; stopVoice(); cur.voiceIdx = cur.starts.size(); return; }   // 넘기면 음성도 끊음
        if (!waiting(cur)) { cur.typeEnd = now() - 5; stopVoice(); }
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        int row = choiceAt(mx, my);
        if (row >= 0) { pick(row); return true; }
        skip();
        return true;
    }
    @Override public void mouseMoved(double mx, double my) { int row = choiceAt(mx, my); if (row >= 0 && picked < 0) sel = row; }

    // ---------------------------------------------------------------- 그리기
    int bar() { return (int) (height * 0.075 * DialogueCamera.letter()); }
    int cx0() { return (int) (width * 0.64); }
    int cw() { return (int) (width * 0.30); }
    int n() { return cur == null ? 0 : Math.max(1, cur.choices.size()); }
    int gap() { return 3; }
    /** 줄 높이: 선택지가 많아 위 띠에 닿으면 줄여서 다 들어가게 (12/10 · 77 수정) */
    int rowH() { int room = height - bar() - 10 - (bar() + 24); return Mth.clamp((room + gap()) / n() - gap(), 11, 15); }
    /** 선택지 목록 아래 끝 = 자막 상자 아래 끝 (선택지 수만큼 위로 쌓음 — 전엔 위 끝이 고정이라 6개면 화면 밖으로 내려갔음) */
    int choiceTop() { return height - bar() - 10 - (n() * (rowH() + gap()) - gap()); }
    int choiceAt(double mx, double my) {
        if (cur == null || choiceAt < 0) return -1;
        for (int i = 0; i < cur.choices.size(); i++) {
            int y = choiceTop() + i * (rowH() + gap());
            if (mx >= cx0() && mx <= cx0() + cw() && my >= y && my < y + rowH()) return i;
        }
        return -1;
    }
    static int a(int argb, double al) { return ((int) (((argb >>> 24) & 255) * al) << 24) | (argb & 0xFFFFFF); }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        Font f = this.font;
        double lb = DialogueCamera.letter(), al = Mth.clamp((lb - 0.5) * 2, 0, 1);
        int bar = bar();
        if (bar > 0) { g.fill(0, 0, width, bar, 0xFF000000); g.fill(0, height - bar, width, height, 0xFF000000); }
        if (al <= 0.01) return;
        // 위: 평판 · 배급표 / 키 안내
        if (bar >= 10) {
            g.drawString(f, top != null ? top : Component.translatable("dlg.encroach.top", (rep > 0 ? "+" : "") + rep, repLevel, tickets), 8, (bar - 8) / 2, a(0xFFC8C0AA, al), false);
            Component k = Component.translatable("dlg.encroach.keys");
            g.drawString(f, k, width - 8 - f.width(k), (bar - 8) / 2, a(0xFF968F82, al), false);
        }
        // 자막 상자
        int x0 = (int) (width * 0.06), x1 = (int) (width * 0.62), y1 = height - bar - 10, y0 = y1 - 74;
        g.fill(x0 - 2, y0 - 2, x1 + 2, y1 + 2, a(0xE61A1612, al)); g.fill(x0, y0, x1, y1, a(0xD02E2822, al));
        for (int y = y0; y < y1; y += 4) g.fill(x0, y, x1, y + 2, a(0x40352E27, al));
        g.fill(x0, y0, x1, y0 + 4, a(0xFFE0B020, al));
        for (int x = x0 - 8; x < x1; x += 8) for (int j = 0; j < 4; j++) { int s0 = Math.max(x0, x + j), s1 = Math.min(x1, x + j + 3); if (s1 > s0) g.fill(s0, y0 + j, s1, y0 + j + 1, a(0xFF141414, al)); }
        if (cur != null) {
            Component who = cur.me ? Component.translatable("dlg.encroach.me") : name;
            int tw = f.width(who) + 10;
            g.fill(x0 + 8, y0 + 9, x0 + 8 + tw, y0 + 21, a(cur.me ? 0xFF78A060 : 0xFFC9B98C, al));
            g.drawString(f, who, x0 + 13, y0 + 11, a(0xFF2A2018, al), false);
            String shown = cur.text.substring(0, Math.min(cur.shown, cur.text.length()));
            int ty = y0 + 27, last = x0 + 12;
            for (String para : shown.split("\n", -1)) {
                for (FormattedCharSequence line : f.split(Component.literal(para), x1 - x0 - 24)) {
                    if (ty > y1 - 10) break;
                    g.drawString(f, line, x0 + 12, ty, a(0xFFF0E6C8, al), false);
                    last = x0 + 12 + f.width(line); ty += 11;
                }
            }
            if (!done(cur) && (System.currentTimeMillis() / 250) % 2 == 0) g.fill(last + 1, ty - 11, last + 5, ty - 3, a(0xFFF0E6C8, al));
            if (done(cur) && !waiting(cur)) { Component sk = Component.translatable("dlg.encroach.skip"); g.drawString(f, sk, x1 - 6 - f.width(sk), y1 - 11, a(0xFFB0A68C, al), false); }
        }
        // 대답
        if (cur != null && choiceAt >= 0) {
            double t = now() - choiceAt;
            for (int i = 0; i < cur.choices.size(); i++) {
                double k = Mth.clamp((t - i * 0.08) / 0.25, 0, 1);
                if (picked >= 0 && i != picked) k *= Math.max(0, 1 - (now() - pickedAt) * 3);
                if (k <= 0.01) continue;
                int y = choiceTop() + i * (rowH() + gap()) + (int) ((1 - k) * 12);
                boolean red = cur.red.get(i), hov = i == sel; int ty = y + (rowH() - 8) / 2;
                int bg = red ? (hov ? 0xFF802820 : 0xFF6A2A22) : hov ? 0xFFA0805A : (i % 2 == 0 ? 0xFF8B6B45 : 0xFF84643F);
                if (picked == i && ((int) ((now() - pickedAt) * 14)) % 2 == 0) bg = red ? 0xFFDC503C : 0xFFE6C88C;
                double ka = k * al;
                g.fill(cx0(), y, cx0() + cw(), y + rowH(), a(bg, ka)); g.fill(cx0(), y + rowH() - 1, cx0() + cw(), y + rowH(), a(0xFF5E4628, ka));
                g.drawString(f, (i + 1) + ".", cx0() + 4, ty, a(red ? 0xFFE8B0A0 : 0xFF6A4A2C, ka), false);
                Component c = cur.choices.get(i);
                List<FormattedCharSequence> ls = f.split(c, cw() - 26);
                g.drawString(f, ls.isEmpty() ? FormattedCharSequence.EMPTY : ls.get(0), cx0() + 16, ty, a(red ? 0xFFF0D0C0 : 0xFF1E1610, ka), false);
                if (hov) g.drawString(f, "◀", cx0() + cw() - 10, ty, a(0xFF1E1610, ka), false);
            }
        }
        // 대화 기록 (H)
        if (showLog) {
            int lx0 = (int) (width * 0.06), lx1 = (int) (width * 0.62), ly0 = bar + 8, ly1 = height - bar - 92;
            g.fill(lx0, ly0, lx1, ly1, a(0xD0201A14, al));
            g.drawString(f, Component.translatable("dlg.encroach.log"), lx0 + 6, ly0 + 5, a(0xFFE0B020, al), false);
            int y = ly1 - 6;
            for (int i = log.size() - 1; i >= 0 && y > ly0 + 18; i--) {
                String[] e = log.get(i);
                List<FormattedCharSequence> ls = f.split(Component.literal((e[0].equals("me") ? "▶ " : "") + e[1].replace('\n', ' ')), lx1 - lx0 - 14);
                y -= ls.size() * 10 + 3;
                int yy = y;
                for (FormattedCharSequence l : ls) { if (yy > ly0 + 18) g.drawString(f, l, lx0 + 7, yy, a(e[0].equals("me") ? 0xFFA8D090 : 0xFFE8DCC0, al), false); yy += 10; }
            }
        }
    }
}
