package com.example.encroach.client.gui;

import com.example.encroach.effect.ModEffects;
import com.example.encroach.network.MedPayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import com.example.encroach.skill.Skill;
import com.example.encroach.skill.Skills;
import com.example.encroach.skill.SkillConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * 의료 단말기 화면 (텍스처 없이 직접 그림). 흰 강화 플라스틱 본체 + 청록 띠 + 청색 의료 화면.
 *  [F1] 정밀 진단 : 심전도(약물·부정맥이면 빨라지고 불규칙), 상태 등급, 체력·흡수·허기·포만·방어·산소,
 *                  감지된 이상(균사 침투·식중독 단계와 다음 단계까지 남은 시간·약물 효과·부작용·외상) + 권장 처치
 *  [F2] 의약품 안내 : 의료 아이템마다 효과 / 사용법 / 만드는 법·구하는 곳 / 주의
 *  [F3] 질병 정보   : 질병·상태 이상마다 원인 / 증상 / 진행 / 치료 (지금 걸려 있으면 표시)
 * 열려 있는 동안 1초마다 서버에 새 진단 요청. 키: F1~F3 / 1~3 / ←→ 화면, ↑↓ 목록, 마우스 휠 설명 스크롤
 */
public final class MedScreen extends EconScreens.Panel {
    private static final int W = 400, H = 260;
    private static final int CY = 0xFF7CEBFF, DIM = 0xFF3A98AC, DARK = 0xFF113A46, BG = 0xFF04121A, AMBER = 0xFFFFC040, RED = 0xFFFF5048,
            GOOD = 0xFF70FFA0, BLUE = 0xFF8AB4FF;
    private static final int TABS = 4, TAB_W = 92, TAB_STEP = 97;
    private CompoundTag data = new CompoundTag();
    private int tab, opened, selItem, selDis, scroll, maxScroll;
    /** 장착된 데이터칩 (1 생체 진단, 2 감염학, 4 독성학, 8 약리학) / 방금 인식한 칩과 그 뒤 지난 틱 (동기화 연출) */
    /** 방금 지식이 오른 의료 분야(Skill 순번 비트)와 그 뒤 지난 틱 → 인식·업데이트 연출 뒤 글자가 서서히 풀림 */
    private int freshMask, freshT = 1000, selSkill;
    /** 이번 접속에서 마지막으로 본 분야별 지식 (오르면 자동으로 업데이트 연출) */
    private static final int[] SEEN = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1};
    private static final int SYNC = 40, REVEAL = 30;

    /** 의약품 안내 목록 (아이템 id) */
    private static final String[] ITEMS = {"first_aid_kit", "detox_injection", "purified_water", "taint_gland", "mycelium_suppressant", "antidote",
            "concentrated_antidote", "regen_stimulant", "injector_rush", "injector_ironhide", "injector_nighteye", "injector_sapper", "injector_vessel",
            "injector_heatsink", "injector_abyss", "injector_berserk", "injector_wraith", "injector_leap", "injector_spent"};
    /** 질병 정보 목록 (키) */
    private static final String[] DISEASES = {"mycelium", "food_poisoning", "withdrawal", "arrhythmia", "tremor", "hallucination", "tunnel",
            "bristled", "acid_burn", "sonic_mark", "head_parasite", "sanity"};

    public static void receive(MedPayloads.Data p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof MedScreen m) m.load(p.data());
        else if (p.open()) mc.setScreen(new MedScreen(p.data()));
    }

    MedScreen(CompoundTag d) { super(Component.translatable("item.encroach.med_terminal")); load(d); }

    void load(CompoundTag d) {
        int f = d.getInt("Fresh");
        if (f != 0) fresh(f);
        data = d;
    }
    private void fresh(int mask) {
        freshMask |= mask; freshT = 0;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BEACON_POWER_SELECT, 2.0F, 0.4F));
    }

    // ---------------------------------------------------------------- 지식 잠금: 모르는 건 글자가 깨지거나 ????
    private static Skills.Data sd() { LocalPlayer p = Minecraft.getInstance().player; return p == null ? Skills.Data.EMPTY : Skills.get(p); }
    private static int know(Skill s) { return Skills.knowledge(sd(), s); }
    /** 이 정보(분야 s, 필요한 지식 need)가 얼마나 풀렸는지 0~1. 방금 지식이 오른 분야는 업데이트 연출 뒤 서서히 풀림 */
    private float rev(Skill s, int need) {
        if (know(s) < need) return 0;
        if ((freshMask & (1 << s.ordinal())) == 0) return 1;
        return Mth.clamp((freshT - SYNC) / (float) REVEAL, 0, 1);
    }
    private static final String GL = "#%&@$?§¤*!▒░▓¿≠∆";
    private String garble(String str, float r) {
        StringBuilder b = new StringBuilder();
        int n = str.length(), shown = (int) (r * n);
        for (int i = 0; i < n; i++) {
            char ch = str.charAt(i);
            if (i < shown || Character.isWhitespace(ch) || ch == '·' || ch == '/' || ch == ':') { b.append(ch); continue; }
            int h = (i * 73 + (opened / 3) * 151 + ch) * 0x9E3779B1;
            b.append(GL.charAt(((h >>> 7) & 0x7FFFFFFF) % GL.length()));
        }
        return b.toString();
    }
    private Component lock(Component c, Skill s, int need) {
        float r = rev(s, need);
        return r >= 1 ? c : Component.literal(garble(c.getString(), r));
    }
    private Component lockName(Component c, Skill s, int need) {
        float r = rev(s, need);
        if (r >= 1) return c;
        if (r <= 0) return Component.literal("?".repeat(Math.max(3, Math.min(8, c.getString().length()))));
        return Component.literal(garble(c.getString(), r));
    }
    private static Skill itemSkill(String id) {
        return switch (id) {
            case "mycelium_suppressant", "antidote", "concentrated_antidote" -> Skill.INFECTION;
            case "first_aid_kit", "detox_injection", "purified_water", "taint_gland" -> Skill.TOXICOLOGY;
            default -> Skill.PHARMA;
        };
    }
    private static Skill diseaseSkill(String id) {
        return switch (id) {
            case "mycelium", "sonic_mark", "head_parasite" -> Skill.INFECTION;
            case "food_poisoning", "bristled", "acid_burn" -> Skill.TOXICOLOGY;
            default -> Skill.PHARMA;
        };
    }

    /** 지식이 모자랄 때 화면 아래: 무엇이 얼마나 필요한지 (이 줄만은 읽을 수 있음) */
    private void needLine(GuiGraphics g, Font f, Skill s, int need, int x) {
        int k = know(s);
        if (k >= need) return;
        if ((opened / 10) % 3 != 2)
            g.drawString(f, Component.translatable("med.encroach.need", Component.translatable("skill.encroach." + s.id), need, k), x, H - 26, AMBER, false);
    }

    /** 지식이 오른 분야 인식·업데이트 연출 (2초) */
    private void drawSync(GuiGraphics g, Font f) {
        if (freshMask == 0 || freshT >= SYNC) return;
        int bx = W / 2 - 120, by = H / 2 - 36;
        g.fill(bx, by, bx + 240, by + 72, 0xEE02080C);
        EconScreens.frame(g, bx, by, 240, 72, CY);
        Component names = Component.empty();
        boolean first = true;
        for (Skill s : Skill.values()) if ((freshMask & (1 << s.ordinal())) != 0) {
            if (!first) names = names.copy().append(", ");
            names = names.copy().append(Component.translatable("skill.encroach." + s.id)).append(" Lv" + know(s));
            first = false;
        }
        g.drawCenteredString(f, Component.translatable("med.encroach.sync.found"), W / 2, by + 8, GOOD);
        g.drawCenteredString(f, names, W / 2, by + 20, CY);
        float p = Mth.clamp(freshT / (float) SYNC, 0, 1);
        EconScreens.frame(g, bx + 20, by + 38, 200, 8, DIM);
        g.fill(bx + 21, by + 39, bx + 21 + (int) (198 * p), by + 45, CY);
        g.drawCenteredString(f, Component.translatable("med.encroach.sync.progress", (int) (p * 100)), W / 2, by + 54, (opened / 4) % 2 == 0 ? CY : DIM);
    }

    @Override int[] box() { return new int[]{-16, -26, W + 16, H + 32}; }
    @Override float[] frac() { return new float[]{0.64F, 0.88F}; }
    @Override protected void init() { layout(); }

    @Override
    public void tick() {
        opened++; freshT++;
        if (freshT > SYNC + REVEAL + 5) freshMask = 0;
        int up = 0;
        for (Skill s : Skill.values()) {
            if (!s.medical) continue;
            int k = know(s);
            if (SEEN[s.ordinal()] >= 0 && k > SEEN[s.ordinal()]) up |= 1 << s.ordinal();
            SEEN[s.ordinal()] = k;
        }
        if (up != 0) fresh(up);
        if (opened % 20 == 0) PacketDistributor.sendToServer(new MedPayloads.Refresh(0));
    }

    private void click() { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.8F, 0.2F)); }
    private void setTab(int t) { t = (t + TABS) % TABS; if (t == tab) return; tab = t; scroll = 0; click(); }

    @Override
    public boolean keyPressed(int key, int sc, int mod) {
        if (key == 290 || key == 49) { setTab(0); return true; }
        if (key == 291 || key == 50) { setTab(1); return true; }
        if (key == 292 || key == 51) { setTab(2); return true; }
        if (key == 293 || key == 52) { setTab(3); return true; }
        if (key == 263) { setTab(tab - 1); return true; }
        if (key == 262) { setTab(tab + 1); return true; }
        if (key == 265 || key == 264) {
            int d = key == 264 ? 1 : -1;
            if (tab == 1) { selItem = Mth.clamp(selItem + d, 0, ITEMS.length - 1); scroll = 0; return true; }
            if (tab == 2) { selDis = Mth.clamp(selDis + d, 0, DISEASES.length - 1); scroll = 0; return true; }
            if (tab == 3) { selSkill = Mth.clamp(selSkill + d, 0, Skill.values().length - 1); return true; }
        }
        return super.keyPressed(key, sc, mod);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        double x = lx(mx);
        if (tab == 3) { selSkill = Mth.clamp(selSkill + (dy < 0 ? 1 : -1), 0, Skill.values().length - 1); return true; }
        if (tab != 0 && x < 150) {                                                        // 목록
            int d = dy < 0 ? 1 : -1;
            if (tab == 1) selItem = Mth.clamp(selItem + d, 0, ITEMS.length - 1); else selDis = Mth.clamp(selDis + d, 0, DISEASES.length - 1);
            scroll = 0; return true;
        }
        scroll = Mth.clamp(scroll + (dy < 0 ? 20 : -20), 0, Math.max(0, maxScroll));
        return true;
    }

    @Override
    public boolean mouseClicked(double rmx, double rmy, int btn) {
        double mx = lx(rmx), my = ly(rmy);
        if (my >= 6 && my < 20) for (int t = 0; t < TABS; t++) if (mx >= 8 + t * TAB_STEP && mx < 8 + t * TAB_STEP + TAB_W) { setTab(t); return true; }
        if (tab == 3 && mx >= 10 && mx < 176) for (int i = 0; i < Skill.values().length; i++) {
            int y = skillRowY(i);
            if (my >= y && my < y + 18) { selSkill = i; click(); return true; }
        }
        if ((tab == 1 || tab == 2) && mx >= 10 && mx < 146) {
            int n = tab == 1 ? ITEMS.length : DISEASES.length, first = listFirst(tab == 1 ? selItem : selDis, n);
            for (int i = 0; i < Math.min(ROWS, n); i++) {
                int y = 32 + i * 15;
                if (my >= y && my < y + 14) {
                    if (tab == 1) selItem = first + i; else selDis = first + i;
                    scroll = 0; click(); return true;
                }
            }
        }
        return super.mouseClicked(rmx, rmy, btn);
    }

    // ================================================================ 그리기
    @Override
    public void render(GuiGraphics g, int rmx, int rmy, float pt) {
        this.renderTransparentBackground(g);
        layout();
        begin(g);
        Font f = this.font;
        drawBody(g, f);
        g.fill(0, 0, W, H, BG);
        String[] tabs = {"med.encroach.tab.diag", "med.encroach.tab.items", "med.encroach.tab.disease", "med.encroach.tab.skills"};
        for (int t = 0; t < TABS; t++) {
            int tx = 8 + t * TAB_STEP;
            Component lab = Component.translatable(tabs[t]);
            if (tab == t) { g.fill(tx, 6, tx + TAB_W, 19, CY); g.drawString(f, lab, tx + (TAB_W - f.width(lab)) / 2, 9, BG, false); }   // 그림자 없이 (글자 깨짐)
            else { EconScreens.frame(g, tx, 6, TAB_W, 13, DARK); g.drawCenteredString(f, lab, tx + TAB_W / 2, 9, DIM); }
        }
        g.fill(6, 23, W - 6, 24, DIM);
        switch (tab) {
            case 0 -> drawDiag(g, f, pt);
            case 1 -> drawItems(g, f);
            case 2 -> drawDiseases(g, f);
            default -> drawSkills(g, f);
        }
        drawSync(g, f);
        g.drawString(f, "> " + Component.translatable("med.encroach.hint").getString() + ((opened / 8) % 2 == 0 ? "_" : " "), 10, H - 12, DARK, false);
        for (int y = 0; y < H; y += 3) g.fill(0, y, W, y + 1, 0x1E000000);                 // 주사선
        for (int k = 0; k < 5; k++) {
            g.fill(0, k, W, k + 1, 0x22000000); g.fill(0, H - k - 1, W, H - k, 0x22000000);
            g.fill(k, 0, k + 1, H, 0x22000000); g.fill(W - k - 1, 0, W - k, H, 0x22000000);
        }
        end(g);
    }

    /** 본체: 흰 강화 플라스틱 + 회색 고무 모서리 + 청록 띠 + 손가락 센서 집게 + 독자 문양(육각형 안의 맥박선) */
    private void drawBody(GuiGraphics g, Font f) {
        g.fill(-16, -14, W + 16, H + 32, 0xFF8A9096);
        g.fill(-14, -12, W + 14, H + 30, 0xFFD8DDE0);
        g.fill(-12, -10, W + 12, -8, 0xFFF2F5F6);
        g.fill(-14, H + 10, W + 14, H + 14, 0xFF2AA8A8);                               // 청록 띠
        g.fill(-4, -4, W + 4, H + 4, 0xFF4A5056);
        g.fill(-2, -2, W + 2, H + 2, 0xFF0A0E10);
        int[][] corners = {{-16, -14}, {W - 4, -14}, {-16, H + 12}, {W - 4, H + 12}};
        for (int[] c : corners) { g.fill(c[0], c[1], c[0] + 20, c[1] + 20, 0xFF3A3E44); g.fill(c[0] + 2, c[1] + 2, c[0] + 18, c[1] + 4, 0xFF555A60); }
        g.fill(40, -26, 90, -14, 0xFF6A7076);                                            // 손가락 센서 집게
        g.fill(44, -24, 86, -16, 0xFF3A3E44);
        g.fill(60, -22, 70, -18, (opened / 6) % 2 == 0 ? 0xFFFF3030 : 0xFF6A1010);
        int ex = W - 60, ey = H + 15;                                                     // 문양: 육각 테두리 + 맥박선
        for (int i = 0; i < 6; i++) {
            double a0 = Math.PI / 3 * i, a1 = Math.PI / 3 * (i + 1);
            line(g, ex + (int) (Math.cos(a0) * 7), ey + 4 + (int) (Math.sin(a0) * 7), ex + (int) (Math.cos(a1) * 7), ey + 4 + (int) (Math.sin(a1) * 7), 0xFF1E7E80);
        }
        line(g, ex - 5, ey + 4, ex - 2, ey + 4, 0xFF1E7E80); line(g, ex - 2, ey + 4, ex, ey, 0xFF1E7E80);
        line(g, ex, ey, ex + 2, ey + 8, 0xFF1E7E80); line(g, ex + 2, ey + 8, ex + 5, ey + 4, 0xFF1E7E80);
        g.drawString(f, Component.translatable("med.encroach.model"), 6, H + 18, 0xFF4A5056, false);
        g.fill(W - 30, H + 16, W - 18, H + 24, 0xFF2AA8A8);                               // 버튼
        g.fill(W - 14, H + 16, W - 4, H + 24, 0xFF3A3E44);
    }

    // ---------------------------------------------------------------- [F1] 정밀 진단
    private record Cond(Component name, Component detail, int col) {}

    private void drawDiag(GuiGraphics g, Font f, float pt) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        lockSkill = Skill.DIAGNOSIS; need = 0;                                            // 요구 #196: 워치를 차면 기본 생체 정보(이름 · 상태 등급 · 심전도 · 심박 · 체력 · 허기 · 방어력 · 속도)는 지식 없이도 보임
        boolean dead = false;
        List<Cond> conds = new ArrayList<>();
        List<Component> advice = new ArrayList<>();
        int sev = collect(p, conds, advice);                                              // 0 정상 1 주의 2 위험 3 위독
        int[] sevCol = {GOOD, CY, AMBER, RED};
        ds(g, f, Component.translatable("med.encroach.subject", p.getName().getString()), 12, 30, DIM, false);
        boolean blink = sev == 3 && (opened / 6) % 2 == 1;
        if (!blink) ds(g, f, Component.translatable("med.encroach.grade." + sev), 12, 42, dead ? DIM : sevCol[sev], false);
        // 심전도
        int bpm = heartRate(p);
        boolean irregular = p.hasEffect(ModEffects.ARRHYTHMIA);
        int gx = 12, gy = 56, gw = 168, gh = 34;
        g.fill(gx, gy, gx + gw, gy + gh, 0xFF020A0E);
        for (int x = gx; x < gx + gw; x += 12) g.fill(x, gy, x + 1, gy + gh, 0xFF0A2228);
        for (int y = gy; y < gy + gh; y += 8) g.fill(gx, y, gx + gw, y + 1, 0xFF0A2228);
        float t = (opened + pt);
        double period = 1200.0 / Math.max(30, bpm);                                       // 한 박의 틱 수
        int prevY = gy + gh / 2;
        for (int x = 0; x < gw; x++) {
            double tt = t - (gw - x) * 0.35;
            double beat = tt / period;
            if (irregular) beat += Math.sin(tt * 0.13) * 0.35;
            double ph = beat - Math.floor(beat);
            double v = dead ? (((x * 7919 + opened * 31) % 97) / 97.0 - 0.5) * 0.5 : ph < 0.08 ? Math.sin(ph / 0.08 * Math.PI) * 0.15 : ph < 0.13 ? -0.2 : ph < 0.17 ? 1.0 - (ph - 0.13) * 20 : ph < 0.2 ? -0.35 : ph < 0.4 ? Math.sin((ph - 0.2) / 0.2 * Math.PI) * 0.22 : 0;
            int y = gy + gh / 2 - (int) (v * gh * 0.45);
            int col = x > gw - 6 ? 0xFFFFFFFF : (bpm > 140 || irregular ? AMBER : GOOD);
            g.fill(gx + x, Math.min(prevY, y), gx + x + 1, Math.max(prevY, y) + 1, col);
            prevY = y;
        }
        ds(g, f, Component.translatable("med.encroach.bpm", dead ? "???" : bpm), gx + gw - 52, gy + 2, bpm > 140 || irregular ? AMBER : GOOD, false);
        if (irregular && (opened / 8) % 2 == 0) ds(g, f, Component.translatable("med.encroach.irregular"), gx + 3, gy + gh - 10, RED, false);
        // 수치
        int y = 96;
        float hp = p.getHealth(), mhp = p.getMaxHealth(), abs = p.getAbsorptionAmount();
        y = bar(g, f, y, Component.translatable("med.encroach.health", String.format("%.1f", hp), String.format("%.0f", mhp), abs > 0 ? String.format(" +%.0f", abs) : ""),
                hp / mhp, hp < mhp * 0.3F ? RED : hp < mhp * 0.6F ? AMBER : GOOD);
        var fd = p.getFoodData();
        y = bar(g, f, y, Component.translatable("med.encroach.food", fd.getFoodLevel() * 5, String.format("%.1f", fd.getSaturationLevel())), fd.getFoodLevel() / 20.0F,
                fd.getFoodLevel() < 6 ? AMBER : GOOD);
        y = bar(g, f, y, Component.translatable("med.encroach.armor", (int) p.getAttributeValue(Attributes.ARMOR), (int) p.getAttributeValue(Attributes.ARMOR_TOUGHNESS)),
                (float) p.getAttributeValue(Attributes.ARMOR) / 20.0F, BLUE);
        if (p.isUnderWater() || p.getAirSupply() < p.getMaxAirSupply())
            y = bar(g, f, y, Component.translatable("med.encroach.air"), p.getAirSupply() / (float) p.getMaxAirSupply(), p.getAirSupply() < 60 ? RED : BLUE);
        double spd = p.getAttributeValue(Attributes.MOVEMENT_SPEED) / 0.1;
        ds(g, f, Component.translatable("med.encroach.speed", Math.round(spd * 100)), 12, y, spd < 0.85 ? AMBER : DIM, false);
        // 오른쪽: 감지된 이상 (이름 지식 3, 자세히 4) + 권장 처치 (지식 5)
        need = 3;
        int rx = 192, wrap = W - 10 - rx;
        g.fill(186, 28, 187, H - 16, DARK);
        ds(g, f, Component.translatable("med.encroach.found", conds.size()), rx, 30, DIM, false);
        int cy = 43, bottom = H - 18 - (advice.isEmpty() ? 0 : 12 + Math.min(4, advice.size()) * 10);
        if (conds.isEmpty()) { ds(g, f, Component.translatable("med.encroach.none"), rx, cy, GOOD, false); cy += 12; }
        for (Cond c : conds) {
            if (cy > bottom - 18) { ds(g, f, "…", rx, cy, DIM, false); break; }
            ds(g, f, c.name(), rx, cy, c.col(), false);
            cy += 10;
            for (FormattedCharSequence l : f.split(lock(c.detail(), Skill.DIAGNOSIS, 4), wrap - 6)) { if (cy > bottom - 8) break; g.drawString(f, l, rx + 6, cy, DIM, false); cy += 9; }
            cy += 3;
        }
        need = 5;
        if (!advice.isEmpty()) {
            int ay = H - 18 - Math.min(4, advice.size()) * 10 - 12;
            g.fill(rx, ay - 2, W - 10, ay - 1, DARK);
            ds(g, f, Component.translatable("med.encroach.advice"), rx, ay + 1, CY, false);
            ay += 12;
            for (int i = 0; i < Math.min(4, advice.size()); i++) { ds(g, f, Component.literal("· ").append(advice.get(i)), rx, ay, AMBER, false); ay += 10; }
        }
        int k = know(Skill.DIAGNOSIS);
        if (k < 5) needLine(g, f, Skill.DIAGNOSIS, k + 1, 12);
    }

    /** 심박수 = Vitals (정신력 연동, 요구 #196) */
    private int heartRate(LocalPlayer p) { com.example.encroach.client.Vitals.poisonStage = data.getInt("PoisonStage"); return com.example.encroach.client.Vitals.bpm(p); }

    /** 걸린 이상을 모아 목록·권장 처치를 만들고 상태 등급을 돌려줌 */
    private int collect(LocalPlayer p, List<Cond> out, List<Component> adv) {
        int sev = 0;
        float hp = p.getHealth() / p.getMaxHealth();
        if (hp < 0.3F) { out.add(new Cond(Component.translatable("med.encroach.c.wounded"), Component.translatable("med.encroach.c.wounded.d"), RED)); sev = Math.max(sev, 2); adv.add(Component.translatable("med.encroach.a.heal")); }
        MobEffectInstance my = p.getEffect(ModEffects.MYCELIUM);
        if (my != null) {
            int lv = my.getAmplifier() + 1, max = data.getInt("InfMax") + 1;
            boolean term = lv >= max;
            out.add(new Cond(Component.translatable("med.encroach.c.mycelium", lv, max), Component.translatable(term ? "med.encroach.c.mycelium.term" : "med.encroach.c.mycelium.d", time(my.getDuration())), term ? RED : AMBER));
            sev = Math.max(sev, term ? 3 : lv >= max / 2 ? 2 : 1);
            adv.add(Component.translatable(lv >= 3 ? "med.encroach.a.antidote2" : "med.encroach.a.antidote"));
        }
        int ps = data.getInt("PoisonStage");
        if (ps > 0) {
            int t = data.getInt("PoisonT"), next = ps == 1 ? data.getInt("S2") : ps == 2 ? data.getInt("S3") : ps == 3 ? data.getInt("S4") : -1;
            Component d = next > 0 ? Component.translatable("med.encroach.c.poison.next", Component.translatable("med.encroach.c.poison.s" + ps), time(next - t))
                    : Component.translatable("med.encroach.c.poison.last", Component.translatable("med.encroach.c.poison.s" + ps));
            out.add(new Cond(Component.translatable("med.encroach.c.poison", ps), d, ps >= 3 ? RED : AMBER));
            sev = Math.max(sev, ps >= 4 ? 3 : ps >= 3 ? 2 : 1);
            adv.add(Component.translatable(ps <= data.getInt("FirstAidMax") ? "med.encroach.a.firstaid" : "med.encroach.a.detox"));
        }
        if (data.getBoolean("FoodInfected")) { out.add(new Cond(Component.translatable("med.encroach.c.foodinf"), Component.translatable("med.encroach.c.foodinf.d"), RED)); sev = Math.max(sev, 2); }
        // 약물·부작용·외상: 정해진 효과 + 그 밖의 해로운 효과
        List<Holder<MobEffect>> known = new ArrayList<>();
        Object[][] table = {
                {ModEffects.WITHDRAWAL, "withdrawal", 1}, {ModEffects.ARRHYTHMIA, "arrhythmia", 2}, {ModEffects.TREMOR, "tremor", 1},
                {ModEffects.HALLUCINATION, "hallucination", 1}, {ModEffects.TUNNEL, "tunnel", 1}, {ModEffects.BRISTLED, "bristled", 1},
                {ModEffects.ACID_BURN, "acid_burn", 2}, {ModEffects.SONIC_MARK, "sonic_mark", 2}};
        for (Object[] r : table) {
            @SuppressWarnings("unchecked") Holder<MobEffect> h = (Holder<MobEffect>) r[0];
            known.add(h);
            MobEffectInstance e = p.getEffect(h);
            if (e == null) continue;
            int s = (int) r[2];
            out.add(new Cond(Component.translatable("med.encroach.c.fx", e.getEffect().value().getDisplayName(), e.getAmplifier() + 1, e.isInfiniteDuration() ? "∞" : time(e.getDuration())),
                    Component.translatable("med.encroach.c." + r[1] + ".d"), s >= 2 ? RED : AMBER));
            sev = Math.max(sev, s);
            adv.add(Component.translatable("med.encroach.a." + r[1]));
        }
        int st = com.example.encroach.client.SanityClient.tier();                       // 정신 쇠약 (요구 #180)
        if (st >= 1) {
            out.add(new Cond(Component.translatable("med.encroach.c.sanity", Component.translatable("sanity.encroach.tier." + st), Math.round(com.example.encroach.client.SanityClient.value())),
                    Component.translatable("med.encroach.c.sanity.d" + st), st >= 3 ? RED : AMBER));
            sev = Math.max(sev, st >= 3 ? 2 : 1);
            adv.add(Component.translatable("med.encroach.a.sanity"));
        }
        known.add(ModEffects.MYCELIUM); known.add(ModEffects.FOOD_POISONING);
        Holder<?>[] drugs = {ModEffects.ADRENALINE, ModEffects.PAINLESS, ModEffects.STEADY, ModEffects.LUNGS, ModEffects.FEATHERBONE, ModEffects.HEATSHIELD};
        StringBuilder active = new StringBuilder();
        for (MobEffectInstance e : p.getActiveEffects()) {
            Holder<MobEffect> h = e.getEffect();
            boolean isDrug = false;
            for (Holder<?> d : drugs) if (d.value() == h.value()) isDrug = true;
            if (isDrug) { if (active.length() > 0) active.append(", "); active.append(h.value().getDisplayName().getString()).append(" ").append(time(e.getDuration())); continue; }
            boolean isKnown = false;
            for (Holder<MobEffect> k : known) if (k.value() == h.value()) isKnown = true;
            if (isKnown || h.value().isBeneficial() || h.value() == ModEffects.INOCULATED.get()) continue;
            out.add(new Cond(Component.translatable("med.encroach.c.fx", h.value().getDisplayName(), e.getAmplifier() + 1, e.isInfiniteDuration() ? "∞" : time(e.getDuration())),
                    Component.translatable(h.value() == MobEffects.POISON.value() || h.value() == MobEffects.WITHER.value() ? "med.encroach.c.toxin.d" : "med.encroach.c.other.d"), AMBER));
            sev = Math.max(sev, 1);
        }
        if (active.length() > 0) out.add(new Cond(Component.translatable("med.encroach.c.drugs"), Component.literal(active.toString()), BLUE));
        int im = data.getInt("Immune");
        if (im > 0) out.add(new Cond(Component.translatable("med.encroach.c.immune"), Component.translatable("med.encroach.c.immune.d", time(im)), GOOD));
        MobEffectInstance ino = p.getEffect(ModEffects.INOCULATED);
        if (ino != null) out.add(new Cond(Component.translatable("med.encroach.c.inoculated"), Component.translatable("med.encroach.c.inoculated.d", time(ino.getDuration())), GOOD));
        if (sev == 0 && hp < 0.6F) sev = 1;
        return sev;
    }

    private Skill lockSkill = Skill.DIAGNOSIS;
    private int need = 1;
    private void ds(GuiGraphics g, Font f, Component c, int x, int y, int col, boolean sh) { g.drawString(f, lock(c, lockSkill, need), x, y, col, sh); }
    private void ds(GuiGraphics g, Font f, String c, int x, int y, int col, boolean sh) { g.drawString(f, garble(c, rev(lockSkill, need)), x, y, col, sh); }

    private int bar(GuiGraphics g, Font f, int y, Component label, float v, int col) {
        ds(g, f, label, 12, y, DIM, false);
        if (rev(lockSkill, need) <= 0) v = ((y * 13 + opened * 7) % 50) / 50.0F;
        EconScreens.frame(g, 12, y + 10, 168, 6, DARK);
        g.fill(13, y + 11, 13 + (int) (166 * Mth.clamp(v, 0, 1)), y + 15, col);
        return y + 21;
    }

    // ---------------------------------------------------------------- [F2] 의약품 안내 / [F3] 질병 정보
    private static final int ROWS = 14;
    private static int listFirst(int sel, int n) { return Mth.clamp(sel - ROWS / 2, 0, Math.max(0, n - ROWS)); }

    private Object[] args() {
        return new Object[]{data.getInt("AntidoteLv"), data.getInt("FirstAidMax"), data.getInt("DetoxImmune") / 20, data.getInt("InfMax") + 1,
                data.getInt("InfChance"), data.getInt("InfTicks") / 20, data.getInt("S2") / 1200, data.getInt("S3") / 1200, data.getInt("S4") / 1200, data.getInt("FoodChance")};
    }

    private void drawList(GuiGraphics g, Font f, String[] ids, int sel, boolean items) {
        int first = listFirst(sel, ids.length);
        for (int i = 0; i < Math.min(ROWS, ids.length); i++) {
            int k = first + i, y = 32 + i * 15;
            Skill bit = items ? itemSkill(ids[k]) : diseaseSkill(ids[k]);
            Component nm = lockName(items ? itemStack(ids[k]).getHoverName() : Component.translatable("med.encroach.d." + ids[k]), bit, 1);
            boolean on = k == sel;
            if (on) g.fill(10, y, 146, y + 14, CY);
            boolean cur = !items && rev(bit, 1) >= 1 && hasDisease(ids[k]);
            g.drawString(f, nm, 14, y + 3, on ? BG : cur ? AMBER : DIM, false);
            if (cur) g.fill(140, y + 5, 143, y + 8, on ? BG : RED);
        }
        if (first > 0) g.drawString(f, "▲", 136, 26, DIM, false);
        if (first + ROWS < ids.length) g.drawString(f, "▼", 136, 32 + ROWS * 15 - 4, DIM, false);
        g.fill(150, 28, 151, H - 16, DARK);
    }

    private static ItemStack itemStack(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("encroach", id)));
    }

    private void drawItems(GuiGraphics g, Font f) {
        drawList(g, f, ITEMS, selItem, true);
        String id = ITEMS[selItem];
        int x = 158, y = 30, wrap = W - 12 - x;
        ItemStack st = itemStack(id);
        Skill bit = itemSkill(id);
        EconScreens.frame(g, x, y, 22, 22, DIM);
        if (rev(bit, 1) > 0.3F) g.renderItem(st, x + 3, y + 3);
        else g.drawCenteredString(f, "?", x + 11, y + 7, (opened / 6) % 2 == 0 ? DIM : DARK);
        g.drawString(f, lockName(st.getHoverName(), bit, 1), x + 28, y + 2, CY, false);
        g.drawString(f, lock(Component.translatable("med.encroach.cat." + category(id)), bit, 1), x + 28, y + 13, DIM, false);
        String k = "med.encroach.i." + key(id);
        Object[] a = args();
        String[][] sections = {{"effect", "med.encroach.sec.effect", "2"}, {"use", "med.encroach.sec.use", "3"}, {"get", "med.encroach.sec.get", "5"}, {"warn", "med.encroach.sec.warn", "7"}};
        detail(g, f, x, y + 28, wrap, k, sections, a, bit);
    }

    private void drawDiseases(GuiGraphics g, Font f) {
        drawList(g, f, DISEASES, selDis, false);
        String id = DISEASES[selDis];
        int x = 158, y = 30, wrap = W - 12 - x;
        Skill bit = diseaseSkill(id);
        g.drawString(f, lockName(Component.translatable("med.encroach.d." + id), bit, 1), x, y + 2, CY, false);
        boolean cur = hasDisease(id);
        if (rev(bit, 1) >= 1) g.drawString(f, Component.translatable(cur ? "med.encroach.d.now" : "med.encroach.d.clear"), x, y + 13, cur ? RED : GOOD, false);
        else g.drawString(f, lock(Component.translatable("med.encroach.d.clear"), bit, 1), x, y + 13, DARK, false);
        String[][] sections = {{"cause", "med.encroach.sec.cause", "2"}, {"symptom", "med.encroach.sec.symptom", "3"}, {"course", "med.encroach.sec.course", "4"}, {"cure", "med.encroach.sec.cure", "5"}};
        detail(g, f, x, y + 28, wrap, "med.encroach.d." + id, sections, args(), bit);
    }

    /** 제목 + 문단들을 줄바꿈해 그림 (마우스 휠로 스크롤) */
    private void detail(GuiGraphics g, Font f, int x, int top, int wrap, String key, String[][] sections, Object[] a, Skill bit) {
        int lack = 0;
        for (String[] s : sections) { int nd = Integer.parseInt(s[2]); if (know(bit) < nd && (lack == 0 || nd < lack)) lack = nd; }
        if (know(bit) < 1) lack = 1;
        if (lack > 0) needLine(g, f, bit, lack, x);
        int bottom = lack > 0 ? H - 28 : H - 16, y = top - scroll, total = 0;
        g.fill(x, top - 4, W - 10, top - 3, DARK);
        for (String[] s : sections) {
            Component body = Component.translatableWithFallback(key + "." + s[0], "", a);
            if (body.getString().isEmpty()) continue;
            body = lock(body, bit, Integer.parseInt(s[2]));
            if (y >= top && y < bottom - 8) g.drawString(f, Component.translatable(s[1]), x, y, s[0].equals("warn") ? AMBER : CY, false);
            y += 11; total += 11;
            for (FormattedCharSequence l : f.split(body, wrap)) {
                if (y >= top && y < bottom - 8) g.drawString(f, l, x + 4, y, 0xFFCFEFF5, false);
                y += 10; total += 10;
            }
            y += 5; total += 5;
        }
        maxScroll = Math.max(0, total - (bottom - top) + 8);
        if (scroll > 0) g.drawString(f, "▲", W - 18, top, DIM, false);
        if (scroll < maxScroll) g.drawString(f, "▼", W - 18, bottom - 10, DIM, false);
    }

    private static String key(String id) { return id.startsWith("injector_") && !id.equals("injector_spent") ? id.substring(9) : id; }
    private static String category(String id) {
        if (id.equals("injector_spent")) return "waste";
        if (id.startsWith("injector_")) return "drug";
        return switch (id) {
            case "first_aid_kit", "detox_injection" -> "food";
            case "purified_water", "taint_gland" -> "material";
            case "regen_stimulant" -> "heal";
            default -> "infection";
        };
    }

    private boolean hasDisease(String id) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return false;
        return switch (id) {
            case "mycelium" -> p.hasEffect(ModEffects.MYCELIUM);
            case "food_poisoning" -> data.getInt("PoisonStage") > 0;
            case "withdrawal" -> p.hasEffect(ModEffects.WITHDRAWAL);
            case "arrhythmia" -> p.hasEffect(ModEffects.ARRHYTHMIA);
            case "tremor" -> p.hasEffect(ModEffects.TREMOR);
            case "hallucination" -> p.hasEffect(ModEffects.HALLUCINATION);
            case "tunnel" -> p.hasEffect(ModEffects.TUNNEL);
            case "bristled" -> p.hasEffect(ModEffects.BRISTLED);
            case "acid_burn" -> p.hasEffect(ModEffects.ACID_BURN);
            case "sonic_mark" -> p.hasEffect(ModEffects.SONIC_MARK);
            case "sanity" -> com.example.encroach.client.SanityClient.tier() >= 1;
            default -> false;
        };
    }

    // ---------------------------------------------------------------- [F4] 지식·기술 (좀보이드식)
    private static int skillRowY(int i) { return 40 + i * 19 + (i >= 4 ? 10 : 0); }

    private void drawSkills(GuiGraphics g, Font f) {
        Skills.Data d = sd();
        Skill[] all = Skill.values();
        g.drawString(f, Component.translatable("med.encroach.sk.medical"), 12, 29, CY, false);
        g.drawString(f, Component.translatable("med.encroach.sk.survival"), 12, skillRowY(4) - 10, 0xFFFFC870, false);
        for (int i = 0; i < all.length; i++) {
            Skill s = all[i];
            int y = skillRowY(i), lv = Skills.level(d.xp(s));
            boolean on = i == selSkill;
            if (on) { g.fill(10, y - 1, 176, y + 17, 0xFF0E3440); EconScreens.frame(g, 10, y - 1, 166, 18, CY); }
            g.fill(13, y + 3, 17, y + 7, 0xFF000000 | s.color);
            g.drawString(f, Component.translatable("skill.encroach." + s.id), 21, y + 1, on ? CY : DIM, false);
            for (int b = 0; b < Skill.MAX; b++) {                                      // 레벨 칸 10개
                int bx = 92 + b * 8;
                if (b < lv) g.fill(bx, y + 1, bx + 6, y + 8, 0xFF000000 | s.color);
                else if (b == lv && lv < Skill.MAX) {
                    g.fill(bx, y + 1, bx + 6, y + 8, 0xFF0A1A20);
                    int h = (int) (7 * Skills.progress(d.xp(s)));
                    g.fill(bx, y + 8 - h, bx + 6, y + 8, (0x99 << 24) | s.color);
                } else g.fill(bx, y + 1, bx + 6, y + 8, 0xFF0A1A20);
            }
            int v = Skill.volFor(lv);
            if (lv < Skill.MAX && Skills.hasRead(d, s, v)) g.drawString(f, "×" + Skills.chipMult(v), 21, y + 9, GOOD, false);
        }
        g.fill(182, 28, 183, H - 16, DARK);
        Skill s = all[selSkill];
        int x = 190, y = 30, wrap = W - 10 - x, lv = Skills.level(d.xp(s));
        g.fill(x, y + 1, x + 6, y + 7, 0xFF000000 | s.color);
        g.drawString(f, Component.translatable("skill.encroach." + s.id), x + 10, y, CY, false);
        g.drawString(f, Component.translatable("med.encroach.sk.level", lv, Skill.MAX), W - 70, y, 0xFF000000 | s.color, false);
        y += 12;
        int[] t = Skills.table();
        float into = d.xp(s);
        for (int i = 0; i < lv && i < Skill.MAX; i++) into -= t[i];
        EconScreens.frame(g, x, y, wrap, 7, DARK);
        g.fill(x + 1, y + 1, x + 1 + (int) ((wrap - 2) * Skills.progress(d.xp(s))), y + 6, 0xFF000000 | s.color);
        y += 10;
        g.drawString(f, lv >= Skill.MAX ? Component.translatable("med.encroach.sk.max") : Component.translatable("med.encroach.sk.xp", (int) into, t[lv], fmt(Skills.mult(d, s))), x, y, DIM, false);
        y += 12;
        if (s.medical) { g.drawString(f, Component.translatable("med.encroach.sk.know", Skills.knowledge(d, s)), x, y, CY, false); y += 11; }
        // 읽은 데이터칩 (Vol.1~5)
        g.drawString(f, Component.translatable("med.encroach.sk.chips"), x, y, DIM, false);
        for (int v = 1; v <= Skill.VOLS; v++) {
            int cx = x + 66 + (v - 1) * 26;
            boolean r = Skills.hasRead(d, s, v), cur = v == Skill.volFor(lv) && lv < Skill.MAX;
            EconScreens.frame(g, cx, y - 1, 24, 10, cur ? CY : DARK);
            g.drawCenteredString(f, (r ? "✔" : "") + v, cx + 12, y, r ? GOOD : DARK);
        }
        y += 14;
        g.fill(x, y, W - 10, y + 1, DARK); y += 4;
        y = para(g, f, Component.translatable("skill.encroach." + s.id + ".desc"), x, y, wrap, 0xFFCFEFF5) + 4;
        g.drawString(f, Component.translatable("med.encroach.sk.now"), x, y, CY, false); y += 10;
        y = para(g, f, effect(s, lv), x + 4, y, wrap - 4, GOOD) + 3;
        if (lv < Skill.MAX) { g.drawString(f, Component.translatable("med.encroach.sk.next"), x, y, CY, false); y += 10; y = para(g, f, effect(s, lv + 1), x + 4, y, wrap - 4, DIM) + 3; }
        g.drawString(f, Component.translatable("med.encroach.sk.how"), x, y, CY, false); y += 10;
        para(g, f, Component.translatable("skill.encroach." + s.id + ".xp"), x + 4, y, wrap - 4, 0xFFCFEFF5);
    }

    private static String fmt(double v) { return v == Math.floor(v) ? String.valueOf((int) v) : String.format("%.1f", v); }
    private static String pct(double v) { return fmt(Math.round(v * 1000) / 10.0); }

    /** 그 레벨에서의 실제 효과 문구 */
    private static Component effect(Skill s, int lv) {
        String k = "skill.encroach." + s.id + ".effect";
        return switch (s) {
            case DIAGNOSIS -> Component.translatable(k, pct(lv * SkillConfig.DIAG_HEAL.get()));
            case INFECTION -> Component.translatable(k, pct(lv * SkillConfig.INF_RESIST.get()), SkillConfig.INF_EXTRA_AT.get() > 0 && lv >= SkillConfig.INF_EXTRA_AT.get() ? Component.translatable("skill.encroach.infection.extra") : "");
            case TOXICOLOGY -> Component.translatable(k, pct(lv * SkillConfig.TOX_SLOW.get()),
                    SkillConfig.TOX_FIRSTAID_AT.get() > 0 && lv >= SkillConfig.TOX_FIRSTAID_AT.get() ? Component.translatable("skill.encroach.toxicology.firstaid") : "",
                    SkillConfig.TOX_IMMUNE_AT.get() > 0 && lv >= SkillConfig.TOX_IMMUNE_AT.get() ? Component.translatable("skill.encroach.toxicology.resist", pct(SkillConfig.TOX_IMMUNE.get())) : "");
            case PHARMA -> Component.translatable(k, pct(lv * SkillConfig.PHARMA_BAD.get()), pct(lv * SkillConfig.PHARMA_GOOD.get()));
            case MELEE -> Component.translatable(k, pct(lv * SkillConfig.MELEE_DMG.get()));
            case FIREARMS -> Component.translatable(k, pct(lv * SkillConfig.GUN_DMG.get()));
            case STEALTH -> Component.translatable(k, pct(lv * SkillConfig.STEALTH_SNEAK.get()), pct(lv * SkillConfig.STEALTH_WALK.get()));
            case FITNESS -> Component.translatable(k, pct(lv * SkillConfig.FIT_SPEED.get()), fmt(lv * SkillConfig.FIT_HEALTH.get()));
            case CRAFTING -> Component.translatable(k, pct(lv * SkillConfig.CRAFT_BONUS.get()));
            case COOKING -> Component.translatable(k, pct(lv * SkillConfig.COOK_FOOD.get()));
        };
    }

    private static int para(GuiGraphics g, Font f, Component c, int x, int y, int w, int col) {
        for (FormattedCharSequence line : f.split(c, w)) { g.drawString(f, line, x, y, col, false); y += 10; }
        return y;
    }

    private static String time(int ticks) { int s = Math.max(0, ticks) / 20; return String.format("%d:%02d", s / 60, s % 60); }

    private static void line(GuiGraphics g, int x0, int y0, int x1, int y1, int col) {
        int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= n; i++) {
            int x = x0 + (x1 - x0) * i / Math.max(1, n), y = y0 + (y1 - y0) * i / Math.max(1, n);
            g.fill(x, y, x + 1, y + 1, col);
        }
    }
}
