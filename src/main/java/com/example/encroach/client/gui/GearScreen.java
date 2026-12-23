package com.example.encroach.client.gui;

import com.example.encroach.gear.Gear;
import com.example.encroach.gear.GearItem;
import com.example.encroach.gear.GearMenu;
import com.example.encroach.gear.GearPayloads;
import com.example.encroach.gear.GridContents;
import com.example.encroach.gear.GridLayout;
import com.example.encroach.gear.GridOps;
import com.example.encroach.gear.ItemSize;
import com.example.encroach.gear.LootMenu;
import com.example.encroach.gear.LootSource;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 장비 화면 (요구 #255 · #256) — 2026-12-20 개편 2판 (택기어 담당).
 * 사용자가 보낸 목표 화면(게임 안 스크린샷)과 같은 크기 · 배치 · 보이는 방식으로 그림. 색은 사용자가 보낸 회색 시안 색.
 *  - 왼쪽 판: [장비 | 치료] 탭 · 헤드셋 · 헬멧 · 방탄복 (왼쪽 줄) · 모델(F8, 위에 이름 띠) · 보조무기 · 근접무기 · 주무기 1 · 2 (긴 상자)
 *    상자: 이름표 왼쪽 위 · 아이템 크게 가운데 · 아이템 이름 왼쪽 아래(작게, 넘치면 줄이고 …) · 내구도 막대 오른쪽 아래
 *    모델 오른쪽 끝 작은 칸 4개 (다리 · 발 · 왼손 · 의류) — 목표 화면에는 없지만 사용자 결정 C 로 둠
 *  - 가운데 판: "전술조끼/전술방탄복 수납  N칸" 한 줄 · [전술조끼] 상자 + 격자 · 주머니 6칸 · 가방 (+ N칸) · [가방] 상자 + 격자
 *    격자는 칸 묶음(GridLayout)대로 묶음마다 띄워 그림 — 플레이트 캐리어 = 목표 화면의 5×2 · 5×2 + 세로 1×2 · 4×1 (26칸)
 *    리그 격자가 길면 그만큼 주머니 · 가방을 내려 그림. 마우스 휠 = 가운데 판 전체를 올리고 내림.
 *  - 플레이트 캐리어(태그 encroach:plate_carriers)는 리그 칸 = [전술조끼] 상자에 입고 거기 보임 (2026-12-20 사용자 "방탄복으로 강제 이동당하는 문제" 고침).
 *    캐리어를 입는 동안 [방탄복] 상자는 "장착 불가" (캐리어 = 방탄 + 수납 — 가슴 방어구와 같이 못 입는 택기어 규칙), 제목은 "전술방탄복 수납".
 *  - 헤드셋 내장 헬멧(태그 encroach:locks_headset — 택기어 EXFIL 헬멧 세트, 2026-12-20)을 쓰면 [헤드셋] 상자도 "장착 불가"
 *  - [헤드셋] 옆 [마스크] 상자 (2026-12-20): 택기어 칸 51 — 방독면만 (헬멧 칸과 따로, 헬멧 바이저와는 무관)
 *  - 아래 줄: 단축키 5-9 · "단축키" · [조합대] (3×3 조합대 창, 2026-12-20 — 예전 [기본 인벤토리] 2×2 제작)
 *  - 개수 · 탄 수: 작게 칸 오른쪽 아래 (사용자 허용 4)
 * 파밍창 (2026-12-20, 메뉴가 LootMenu 일 때): 장비 화면 오른쪽에 시체 판 — 이름 · 든 장비 상자만 · 캐리어(격자 장비) 수납 격자 (which 2). 휠로 내림.
 *  시체 상자 누르기 = LootMenu.Click (집기 · 놓기 · 맞바꾸기 · Shift = 내 몸으로), 시체 격자 = 장비 화면 격자와 같은 Grid 통신.
 * 격자: R = 들고 있는 아이템 눕히기, 왼쪽 클릭 = 집기 · 놓기 · 맞바꾸기, 오른쪽 = 절반 집기 · 1개 놓기, Shift+클릭 = 빠른 이동.
 */
public class GearScreen extends AbstractContainerScreen<GearMenu> {
    // 색: 목표 화면(게임 안 스크린샷)에서 직접 뽑은 색 (2026-12-20 3판 — 회색 시안 색 282A28 등은 목표 화면보다 밝고 초록빛이라 버림).
    //  판 1A1A1A · 판 테두리 303030 · 빈 상자/칸 262626 · 아이템 든 상자/칸 363A37 · 상자 테두리 2E2E2E · 칸 테두리 3A3A3A · 모델 1B1B1B ·
    //  탭 켬 44483E / 끔 262626 · 막힌 상자 1C1C1C · 아래 줄 1B1B19 · 스크롤 999999 · 글자: 제목 E8E8E8 · 이름표 AAAAAA · 흐림 959595
    // 반투명: 판 · 아래 줄 90% (게임 화면이 살짝 비침, 목표 화면처럼), 상자 · 칸은 판 위에 94%. 테두리 · 글자는 불투명. 바깥 바탕 없음.
    // GREEN = 밝은 글자 (이름은 예전 그대로 둠)
    private static final int GREEN = 0xFFE8E8E8, LABEL = 0xFFAAAAAA, DIM = 0xFF959595, FAINT = 0xFF7A7A7A, DARK = 0xFF3A3A3A, AMBER = 0xFFE0B048, RED = 0xFFE05A4A,
            OK_EDGE = 0xFF6FD08C, PANEL = 0xE61A1A1A, PANEL_EDGE = 0xFF303030, BAR = 0xE61B1B19, MODEL_BG = 0xF01B1B1B, STRIP = 0xF0262626,
            CELL_BG = 0xF0262626, CELL_LINE = 0xFF303030, CELL_FULL = 0xF0363937, BOX_BG = 0xF0262626, BOX_FULL = 0xF0363A37, BOX_OFF = 0xF01C1C1C, BOX_EDGE = 0xFF2E2E2E,
            ITEM_FILL = 0xF0363937, ITEM_EDGE = 0xFF3A3A3A, HOVER_EDGE = 0xFF6A6A6A, SCROLL = 0xFF999999,
            TAB_ON = 0xF044483E, TAB_OFF = 0xF0262626, TAB_HV = 0xF0303030, TXT_TAB_ON = 0xFFC9CBC0, TXT_TAB_OFF = 0xFFA4A4A4,
            BTN = 0xF0262626, BTN_HV = 0xF0363A37,
            OK = 0x5550C878, BAD = 0x66E05040, HOVER = 0x14FFFFFF;
    /** 글자 크기 (목표 화면처럼 작게) */
    private static final float T = 0.6F, T_TAB = 0.7F;
    private static final int C = GearMenu.CELL, CY = GearMenu.CELL_H;          // 격자 칸 간격: 가로 19 · 세로 18 (목표 화면 잰 값)
    /** 택기어가 붙이는 칸 (헤드셋 · 의류) */
    private static final int SLOT_EAR = GearMenu.SLOTS, SLOT_OUTFIT = GearMenu.SLOTS + 1, SLOT_MASK = GearMenu.SLOTS + 2;   // 택기어가 붙이는 칸 (49 헤드셋 · 50 의류 · 51 마스크)
    private static final int SLOT_CHEST = 37, SLOT_VEST = GearMenu.SLOT_VEST, SLOT_PACK = GearMenu.SLOT_PACK, SLOT_POCKET = GearMenu.SLOT_POCKET;
    private static final TagKey<Item> PLATE_CARRIERS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("encroach", "plate_carriers"));
    private static final int KIND_BIG = 0, KIND_SMALL = 1, KIND_CELL = 2;

    /** 파밍창 시체 판: 장비 화면 왼쪽 위 기준 x · 너비, 격자 x (판 기준) */
    private static final int LOOT_X = 278, LOOT_W = 157, LOOT_GRID_X = 43, LOOT_ROW = 28;
    private int lootScroll;
    private boolean rot;
    private int tab;                                                                 // 0 장비 · 1 치료
    private int scrollPx;                                                            // 가운데 판을 몇 픽셀 내려 봄
    private static boolean modelOn = true;                                           // F8
    private int mouseX, mouseY;
    /** 칸 자리(x, y) → 칸 번호 (isHovering 은 자리만 받음) */
    private final Map<Long, Integer> byPos = new HashMap<>();
    /** 바닐라 인벤토리를 한 번 열게 함 (E 가로채기 건너뜀) */
    public static boolean skipOnce;

    public GearScreen(GearMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = GearMenu.W + (menu instanceof LootMenu ? LOOT_X - GearMenu.W + LOOT_W : 0); imageHeight = GearMenu.H;   // 파밍창: 오른쪽 시체 판만큼 넓게
    }

    @Override
    protected void init() {
        super.init();
        byPos.clear();
        for (Slot s : menu.slots) if (s.index >= 27) byPos.put(key(s.x, s.y), s.index);
        scrollPx = Math.min(scrollPx, maxScroll());
    }

    private static long key(int x, int y) { return ((long) x << 32) ^ (y & 0xFFFFFFFFL); }
    private static String tr(String key) { return Component.translatable(key).getString(); }
    private static String tr(String key, Object... a) { return Component.translatable(key, a).getString(); }

    // ---------------------------------------------------------------- 자리
    private int[] tabBtn(int i) { return i == 0 ? new int[]{leftPos + 4, topPos + 3, leftPos + 55, topPos + 11} : new int[]{leftPos + 57, topPos + 3, leftPos + 107, topPos + 11}; }
    private int[] vanBtn() { return new int[]{leftPos + 140, topPos + 191, leftPos + 196, topPos + 204}; }
    /** [장신구] 버튼 (2026-12-20 사용자 "우측에 Curios 칸 불러오는 버튼 과 전용 ui 추가") — [조합대] 오른쪽, 같은 크기 */
    private int[] accBtn() { return new int[]{leftPos + 199, topPos + 191, leftPos + 255, topPos + 204}; }
    private static boolean in(double mx, double my, int[] r) { return mx >= r[0] && my >= r[1] && mx < r[2] && my < r[3]; }
    private boolean inBox(double mx, double my, int[] b) { return mx >= leftPos + b[0] && my >= topPos + b[1] && mx < leftPos + b[0] + b[2] && my < topPos + b[1] + b[3]; }
    private boolean leftPanel(double mx, double my) { return mx >= leftPos && mx < leftPos + 112 && my >= topPos + 12 && my < topPos + GearMenu.PANEL_H; }

    /** [조합대] 버튼 (2026-12-20 사용자 "인벤토리가 아닌 조합대 창으로"): 서버가 3×3 조합대 창을 엶 — 조합대 블록 없이 */
    private void openCrafting() {
        if (minecraft == null || minecraft.player == null) return;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.example.encroach.gear.GearPayloads.OpenCrafting());
    }

    /** [장신구] 버튼: 장비 화면을 닫고(들고 있던 것은 서버가 돌려줌) 장신구 창을 엶 */
    private void openAccessories() {
        if (minecraft == null || minecraft.player == null) return;
        minecraft.player.closeContainer();
        minecraft.setScreen(new AccessoryScreen());
    }

    // ---------------------------------------------------------------- 가운데 판 배치 (리그 격자 높이에 따라)
    private GearItem gearItem(int which) { return menu.gear(which).getItem() instanceof GearItem g ? g : null; }
    private boolean carrierMode() { return menu.gear(0).is(PLATE_CARRIERS); }
    /** 격자를 그린 높이 (칸 묶음 틈 포함, 마지막 칸 아래 틈까지) — 장비 없으면 빈 자리 2줄 */
    private static int gridH(GearItem gi) {
        if (gi == null) return 2 * CY;
        int h = 0;
        for (int[] sec : GridLayout.of(gi)) h = Math.max(h, (sec[1] + sec[3]) * CY + sec[5]);
        return h;
    }
    /** 칸 (cx, cy) 를 그리는 자리 (격자 왼쪽 위 기준 픽셀) — 묶음 밖이면 묶음 틈 없이 */
    private static int[] cellPos(GearItem gi, int cx, int cy) {
        int[] sec = GridLayout.sectionAt(gi, cx, cy);
        return new int[]{cx * C + (sec == null ? 0 : sec[4]), cy * CY + (sec == null ? 0 : sec[5])};
    }
    /** 리그 격자 · 상자 아래 끝 */
    private int rigBottom() { return Math.max(GearMenu.BOX_RIG[1] + GearMenu.BOX_RIG[3], GearMenu.VEST_Y + gridH(gearItem(0))); }
    /** 주머니 · 가방을 기본 자리에서 얼마나 내려 그리는지 */
    private int dy() { return rigBottom() - GearMenu.RIG_BOTTOM; }
    private int contentBottom() { return GearMenu.PACK_Y + dy() + Math.max(GearMenu.BOX_PACK[3], gridH(gearItem(1))) + 3; }
    /** 몇 픽셀 안 넘치면 내리지 않음 */
    private int maxScroll() { int m = contentBottom() - (GearMenu.PANEL_H - 2); return m <= 6 ? 0 : m; }
    /** 가운데 판 보이는 자리 (화면 좌표) */
    private int[] view() { return new int[]{leftPos + GearMenu.MID_X + 1, topPos + 1, leftPos + GearMenu.MID_X + GearMenu.MID_W - 1, topPos + GearMenu.PANEL_H - 1}; }
    private boolean inView(double mx, double my) { return in(mx, my, view()); }
    /** 칸이 가운데 판에 있는지 (휠로 같이 움직임) */
    private boolean mid(int idx) {
        return idx == SLOT_VEST || idx == SLOT_PACK || (idx >= SLOT_POCKET && idx < SLOT_POCKET + Gear.POCKETS_N);
    }
    /** 가운데 판 칸의 세로 이동 (화면 기준) */
    private int shift(int idx) { return (idx == SLOT_VEST ? 0 : dy()) - scrollPx; }
    private int gridY(int which) {
        if (which == 2) return topPos + lootGridTop() + 8 - lootScroll;
        return topPos + (which == 0 ? GearMenu.VEST_Y : GearMenu.PACK_Y + dy()) - scrollPx;
    }
    private int gridX(int which) { return leftPos + (which == 2 ? LOOT_X + LOOT_GRID_X : GearMenu.GRID_X); }

    // ---------------------------------------------------------------- 파밍창 시체 판 (2026-12-20)
    private LootMenu loot() { return menu instanceof LootMenu lm ? lm : null; }
    /** 시체 판 상자 {칸 번호, x, y, w, h} (판 왼쪽 위 기준, 휠 전) — 든 장비만 (사용자 시안 1판), 격자 장비 상자는 수납 칸 옆 */
    private List<int[]> lootBoxes() {
        List<int[]> out = new java.util.ArrayList<>();
        LootMenu lm = loot();
        if (lm == null) return out;
        int x = 6, y = 13;
        boolean any = false;
        for (int i = 0; i < lm.lootSlots(); i++) {
            if (lm.kinds[i] == LootSource.KIND_GRID || lm.loot(i).isEmpty()) continue;
            int w = lm.kinds[i] == LootSource.KIND_HALF ? 70 : lm.kinds[i] == LootSource.KIND_WIDE ? 93 : 47;
            if (any && x + w > LOOT_W - 6) { x = 6; y += LOOT_ROW + 3; }
            out.add(new int[]{i, x, y, w, LOOT_ROW});
            x += w + 3; any = true;
        }
        LootMenu l2 = lm;
        if (l2.gridSlot >= 0 && !l2.loot(l2.gridSlot).isEmpty()) out.add(new int[]{l2.gridSlot, 8, lootGridTop() + 8, 31, 33});
        return out;
    }
    /** 수납 제목 줄 y (판 기준) — 위 상자 줄 아래 */
    private int lootGridTop() {
        LootMenu lm = loot();
        if (lm == null) return 0;
        int x = 6, y = 13;
        boolean any = false;
        for (int i = 0; i < lm.lootSlots(); i++) {
            if (lm.kinds[i] == LootSource.KIND_GRID || lm.loot(i).isEmpty()) continue;
            int w = lm.kinds[i] == LootSource.KIND_HALF ? 70 : lm.kinds[i] == LootSource.KIND_WIDE ? 93 : 47;
            if (any && x + w > LOOT_W - 6) { x = 6; y += LOOT_ROW + 3; }
            x += w + 3; any = true;
        }
        return (any ? y + LOOT_ROW + 3 : 13) + 2;
    }
    private int lootBottom() {
        LootMenu lm = loot();
        if (lm == null || lm.gridSlot < 0 || lm.loot(lm.gridSlot).isEmpty()) return lootGridTop();
        return lootGridTop() + 8 + Math.max(33, gridH(gearItem(2))) + 4;
    }
    private int lootMaxScroll() { int m = lootBottom() - (GearMenu.PANEL_H - 2); return m <= 6 ? 0 : m; }
    /** 시체 판 보이는 자리 (이름 줄 아래, 화면 좌표) */
    private int[] lootView() { return new int[]{leftPos + LOOT_X + 1, topPos + 11, leftPos + LOOT_X + LOOT_W - 1, topPos + GearMenu.PANEL_H - 1}; }
    /** 마우스 아래 시체 상자 {칸 번호, 화면 x, y, w, h} */
    private int[] lootBoxAt(double mx, double my) {
        if (loot() == null || !in(mx, my, lootView())) return null;
        for (int[] b : lootBoxes()) {
            int x = leftPos + LOOT_X + b[1], y = topPos + b[2] - lootScroll;
            if (mx >= x && my >= y && mx < x + b[3] && my < y + b[4]) return new int[]{b[0], x, y, b[3], b[4]};
        }
        return null;
    }

    /** 시체 판 그리기 (pass 0 = 판 · 상자 · 격자 칸, pass 1 = 격자 아이템) */
    private void lootPanel(GuiGraphics g, int mx, int my, int pass) {
        LootMenu lm = loot();
        if (lm == null) return;
        int x = leftPos + LOOT_X, y = topPos;
        lootScroll = Math.max(0, Math.min(lootScroll, lootMaxScroll()));
        int[] v = lootView();
        if (pass == 1) {
            g.enableScissor(v[0], v[1], v[2], v[3]);
            if (gearItem(2) != null) drawGrid(g, 2, mx, my, 1);
            g.disableScissor();
            return;
        }
        panel(g, x, y, LOOT_W, GearMenu.PANEL_H, PANEL);
        fit(g, lm.name.getString(), x + 6, y + 3, LOOT_W - 12, GREEN, 0.75F);
        g.enableScissor(v[0], v[1], v[2], v[3]);
        int[] hb = lootBoxAt(mx, my);
        for (int[] b : lootBoxes()) {
            int bx = x + b[1], by = y + b[2] - lootScroll, bw = b[3], bh = b[4];
            ItemStack s = lm.loot(b[0]);
            boolean hv = hb != null && hb[0] == b[0];
            g.fill(bx, by, bx + bw, by + bh, s.isEmpty() ? BOX_BG : BOX_FULL);
            if (hv) g.fill(bx, by, bx + bw, by + bh, HOVER);
            EconScreens.frame(g, bx, by, bw, bh, hv ? HOVER_EDGE : BOX_EDGE);
            label(g, tr(lm.labels[b[0]]), bx, by, bw, s.isEmpty() ? DIM : LABEL);
            if (!s.isEmpty()) bigItem(g, s, new int[]{bx, by, bw, bh, KIND_BIG});
        }
        GearItem gi = gearItem(2);
        if (gi != null) {
            int ty = y + lootGridTop() - lootScroll;
            String head = tr("gui.encroach.gear.store_carrier");
            txt(g, head, x + 8, ty, GREEN, 0.65F);
            txt(g, tr("gui.encroach.gear.cells_n", GridLayout.cells(gi)), x + 8 + font.width(head) * 0.65F + 4, ty, LABEL, 0.65F);
            drawGrid(g, 2, mx, my, 0);
        }
        g.disableScissor();
        if (lootMaxScroll() > 0) {                                                 // 스크롤 막대
            int bx = x + LOOT_W - 3, top = y + 2, h = GearMenu.PANEL_H - 4;
            g.fill(bx, top, bx + 2, top + h, PANEL_EDGE);
            int th = Math.max(10, h * (GearMenu.PANEL_H - 2) / lootBottom()), tyy = top + (h - th) * lootScroll / lootMaxScroll();
            g.fill(bx, tyy, bx + 2, tyy + th, SCROLL);
        }
    }

    /** 칸을 그리는 상자 {x, y, w, h, 종류} (화면 왼쪽 위 기준, 가운데 판은 내린 자리), 안 보이면 null */
    private int[] boxOf(int idx) {
        if (idx >= menu.slots.size()) return null;
        Slot s = menu.slots.get(idx);
        int[] b = switch (idx) {
            case 27 -> GearMenu.BOX_PRIM1;
            case 28 -> GearMenu.BOX_PRIM2;
            case 29 -> GearMenu.BOX_SIDEARM;
            case 30 -> GearMenu.BOX_MELEE;
            case 36 -> GearMenu.BOX_HEAD;
            case SLOT_CHEST -> GearMenu.BOX_CHEST;
            case SLOT_VEST -> GearMenu.BOX_RIG;                                      // 캐리어도 [전술조끼] 상자에 그대로 (사용자 2026-12-20 "강제 이동" 고침)
            case SLOT_PACK -> GearMenu.BOX_PACK;
            default -> null;
        };
        if (idx == SLOT_EAR) b = GearMenu.BOX_EAR;
        if (idx == SLOT_MASK) b = GearMenu.BOX_MASK;
        if (b != null) {
            int sy = mid(idx) ? shift(idx) : 0;
            return new int[]{b[0], b[1] + sy, b[2], b[3], KIND_BIG};
        }
        if (idx == 38 || idx == 39 || idx == 40 || idx == SLOT_OUTFIT) {           // 작은 칸
            int i = idx == SLOT_OUTFIT ? 3 : idx - 38;
            return new int[]{GearMenu.SMALL_X, GearMenu.SMALL_Y + i * GearMenu.SMALL_GAP, GearMenu.SMALL, GearMenu.SMALL, KIND_SMALL};
        }
        if ((idx >= 31 && idx <= 35) || mid(idx)) {                                  // 단축키 · 주머니
            int sy = mid(idx) ? shift(idx) : 0;
            return new int[]{s.x - 1, s.y - 1 + sy, 18, 18, KIND_CELL};
        }
        return null;
    }

    /** 마우스가 있는 격자 {which, cx, cy}, 없으면 null */
    private int[] cellAt(double mx, double my) {
        for (int w = 0; w < (loot() != null ? 3 : 2); w++) {
            if (w < 2 ? !inView(mx, my) : !in(mx, my, lootView())) continue;                // 2 = 파밍창 시체 격자
            GearItem g = gearItem(w);
            if (g == null) continue;
            int x0 = gridX(w), y0 = gridY(w);
            for (int[] sec : GridLayout.of(g)) {                                   // 칸 묶음마다 (묶음 사이 틈은 칸 아님)
                int sx = x0 + sec[0] * C + sec[4], sy = y0 + sec[1] * CY + sec[5];
                if (mx >= sx && my >= sy && mx < sx + sec[2] * C - 1 && my < sy + sec[3] * CY - 1)
                    return new int[]{w, sec[0] + (int) ((mx - sx) / C), sec[1] + (int) ((my - sy) / CY)};
            }
        }
        return null;
    }
    private int[] placeAt(int cx, int cy, ItemStack carried) {
        int[] sz = ItemSize.of(carried);
        int w = rot ? sz[1] : sz[0], h = rot ? sz[0] : sz[1];
        return new int[]{cx - (w - 1) / 2, cy - (h - 1) / 2, w, h};
    }

    /** 칸 위에 마우스가 있는지 — 상자 · 작은 칸 · 가운데 판(내린 자리, 보이는 곳만)까지 다룸 */
    @Override
    protected boolean isHovering(int x, int y, int w, int h, double mx, double my) {
        Integer idx = w == 16 && h == 16 ? byPos.get(key(x, y)) : null;
        if (idx == null) return super.isHovering(x, y, w, h, mx, my);
        if (tab != 0 && leftPanel(mx, my)) return false;
        if (idx == SLOT_CHEST && carrierMode()) return false;                       // 캐리어를 입으면 [방탄복] 상자 = 장착 불가
        if (mid(idx) && !inView(mx, my)) return false;
        int[] b = boxOf(idx);
        return b != null && inBox(mx, my, b);
    }

    // ---------------------------------------------------------------- 글자
    private void txt(GuiGraphics g, String s, float x, float y, int col, float sc) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(sc, sc, 1);
        g.drawString(font, s, 0, 0, col, false);
        pose.popPose();
    }
    /** 칸 너비에 맞춤 (사용자 허용 1): 넘치면 0.75배까지 더 줄이고, 그래도 넘치면 들어가는 데까지 + … */
    private void fit(GuiGraphics g, String s, float x, float y, int maxW, int col, float base) {
        float sc = base;
        if (font.width(s) * sc > maxW) sc = Math.max(base * 0.75F, maxW / (float) font.width(s));
        String out = s;
        if (font.width(out) * sc > maxW) {
            while (!out.isEmpty() && (font.width(out) + font.width("…")) * sc > maxW) out = out.substring(0, out.length() - 1);
            out = out + "…";
        }
        txt(g, out, x, y, col, sc);
    }

    // ---------------------------------------------------------------- 그리기
    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos;
        scrollPx = Math.min(scrollPx, maxScroll());
        panel(g, x, y, 112, GearMenu.PANEL_H, PANEL);
        panel(g, x + GearMenu.MID_X, y, GearMenu.MID_W, GearMenu.PANEL_H, PANEL);
        panel(g, x, y + 189, GearMenu.MID_X + GearMenu.MID_W, 18, BAR);
        // ---- 탭
        for (int i = 0; i < 2; i++) {
            int[] b = tabBtn(i);
            boolean on = tab == i, hv = in(mx, my, b);
            g.fill(b[0], b[1], b[2], b[3], on ? TAB_ON : hv ? TAB_HV : TAB_OFF);
            EconScreens.frame(g, b[0], b[1], b[2] - b[0], b[3] - b[1], BOX_EDGE);
            String s = tr(i == 0 ? "gui.encroach.gear.tab_equip" : "gui.encroach.gear.tab_med");
            txt(g, s, (b[0] + b[2] - font.width(s) * T_TAB) / 2, b[1] + 1.5F, on ? TXT_TAB_ON : TXT_TAB_OFF, T_TAB);
        }
        if (tab == 0) equipPanel(g, x, y, mx, my);
        // ---- 가운데 판 (휠로 통째로 올리고 내림)
        int[] v = view();
        g.enableScissor(v[0], v[1], v[2], v[3]);
        store(g, x, y, mx, my);
        for (int w = 0; w < 2; w++) drawGrid(g, w, mx, my, 0);
        g.disableScissor();
        if (maxScroll() > 0) {                                                     // 스크롤 막대
            int bx = x + GearMenu.MID_X + GearMenu.MID_W - 3, top = y + 2, h = GearMenu.PANEL_H - 4;
            g.fill(bx, top, bx + 2, top + h, PANEL_EDGE);
            int th = Math.max(10, h * (GearMenu.PANEL_H - 2) / contentBottom()), ty = top + (h - th) * scrollPx / maxScroll();
            g.fill(bx, ty, bx + 2, ty + th, SCROLL);
        }
        // ---- 아래 줄: 단축키 5-9 · "단축키" · 기본 인벤토리
        for (int c = 4; c < 9; c++) {
            int[] b = boxOf(27 + c);
            cell(g, x + b[0], y + b[1], b[2], b[3], inBox(mx, my, b), menu.slots.get(27 + c).hasItem());
            txt(g, String.valueOf(c + 1), x + b[0] + 1.5F, y + b[1] + 1.5F, 0xFFA0A0A0, T);
        }
        txt(g, tr("gui.encroach.gear.quick"), x + 106, y + 196, 0xFF9D9D9D, 0.7F);
        int[] b = vanBtn();
        boolean hb = in(mx, my, b);
        g.fill(b[0], b[1], b[2], b[3], hb ? BTN_HV : BTN);
        EconScreens.frame(g, b[0], b[1], b[2] - b[0], b[3] - b[1], hb ? HOVER_EDGE : ITEM_EDGE);
        fit(g, tr("gui.encroach.gear.vanilla"), b[0] + 3, b[1] + 4.5F, b[2] - b[0] - 6, hb ? GREEN : LABEL, T);
        int[] ab = accBtn();                                                       // [장신구] (2026-12-20)
        boolean ha = in(mx, my, ab);
        g.fill(ab[0], ab[1], ab[2], ab[3], ha ? BTN_HV : BTN);
        EconScreens.frame(g, ab[0], ab[1], ab[2] - ab[0], ab[3] - ab[1], ha ? HOVER_EDGE : ITEM_EDGE);
        fit(g, tr("gui.encroach.gear.accessory"), ab[0] + 3, ab[1] + 4.5F, ab[2] - ab[0] - 6, ha ? GREEN : LABEL, T);
        if (rot) {                                                                  // 눕히기 표시: [장신구] 가 아래 줄 자리를 써서 가운데 판 위 오른쪽 끝으로 옮김 (2026-12-20)
            String rs = tr("gui.encroach.gear.rot_on");
            txt(g, rs, x + GearMenu.MID_X + GearMenu.MID_W - 4 - font.width(rs) * T, y + 5.5F, AMBER, T);
        }
        // ---- 격자 아이템 (칸 위)
        g.enableScissor(v[0], v[1], v[2], v[3]);
        for (int w = 0; w < 2; w++) drawGrid(g, w, mx, my, 1);
        g.disableScissor();
        lootPanel(g, mx, my, 0);                                                    // 파밍창 시체 판 (2026-12-20)
        lootPanel(g, mx, my, 1);
    }

    /** 왼쪽 판 (탭 '장비') */
    private void equipPanel(GuiGraphics g, int x, int y, int mx, int my) {
        boolean carrier = carrierMode();
        if (menu.slots.size() > SLOT_EAR) {
            if (earLocked()) blocked(g, x, y, GearMenu.BOX_EAR, tr("gui.encroach.gear.slot_ear"));   // 헤드셋 내장 헬멧 (태그 encroach:locks_headset)
            else box(g, GearMenu.BOX_EAR, tr("gui.encroach.gear.slot_ear"), SLOT_EAR, mx, my);
        }
        if (menu.slots.size() > SLOT_MASK) box(g, GearMenu.BOX_MASK, tr("gui.encroach.gear.slot_mask"), SLOT_MASK, mx, my);   // [마스크] (방독면)
        box(g, GearMenu.BOX_HEAD, tr("gui.encroach.gear.slot_head"), 36, mx, my);
        if (carrier) blocked(g, x, y, GearMenu.BOX_CHEST, tr("gui.encroach.gear.slot_chest"));   // 캐리어를 입으면 [방탄복] 장착 불가
        else box(g, GearMenu.BOX_CHEST, tr("gui.encroach.gear.slot_chest"), SLOT_CHEST, mx, my);
        box(g, GearMenu.BOX_SIDEARM, tr("gui.encroach.gear.slot_sidearm"), 29, mx, my);
        box(g, GearMenu.BOX_MELEE, tr("gui.encroach.gear.slot_melee"), 30, mx, my);
        box(g, GearMenu.BOX_PRIM1, tr("gui.encroach.gear.slot_primary", 1), 27, mx, my);
        box(g, GearMenu.BOX_PRIM2, tr("gui.encroach.gear.slot_primary", 2), 28, mx, my);
        // 모델: 위에 이름 띠
        int[] mb = GearMenu.BOX_MODEL;
        int x0 = x + mb[0], y0 = y + mb[1], x1 = x0 + mb[2], y1 = y0 + mb[3];
        g.fill(x0, y0, x1, y1, MODEL_BG);
        g.fill(x0, y0, x1, y0 + 7, STRIP);
        EconScreens.frame(g, x0, y0, mb[2], mb[3], BOX_EDGE);
        txt(g, tr(modelOn ? "gui.encroach.gear.model_on" : "gui.encroach.gear.model_off"), x0 + 2, y0 + 1.5F, modelOn ? GREEN : DIM, T);
        if (modelOn && minecraft != null && minecraft.player != null)
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, x0 + 2, y0 + 8, x + GearMenu.SMALL_X - 1, y1 - 1, 24, 0.0625F, mx, my, minecraft.player);
        // 작은 칸 (다리 · 발 · 왼손 · 의류)
        for (int idx : new int[]{38, 39, 40, SLOT_OUTFIT}) {
            int[] b = boxOf(idx);
            if (b == null) continue;
            cell(g, x + b[0], y + b[1], b[2], b[3], inBox(mx, my, b), menu.slots.get(idx).hasItem());
        }
    }

    /** 막힌 상자 ("장착 불가") — 캐리어를 입은 [전술조끼] · 헤드셋 내장 헬멧을 쓴 [헤드셋] */
    private void blocked(GuiGraphics g, int x, int y, int[] b, String label) {
        g.fill(x + b[0], y + b[1], x + b[0] + b[2], y + b[1] + b[3], BOX_OFF);
        EconScreens.frame(g, x + b[0], y + b[1], b[2], b[3], BOX_EDGE);
        label(g, label, x + b[0], y + b[1], b[2], LABEL);
        if (b[2] < 20) {                                                           // 좁은 상자: "장착 / 불가" 두 줄
            String[] w = tr("gui.encroach.gear.blocked").split(" ");
            for (int i = 0; i < w.length; i++) fit(g, w[i], x + b[0] + 1, y + b[1] + 8 + i * 5.5F, b[2] - 2, LABEL, 0.5F);
        } else txt(g, tr("gui.encroach.gear.blocked"), x + b[0] + 2, y + b[1] + Math.min(14, b[3] - 7), LABEL, T);
    }

    /** 머리 칸 아이템이 헤드셋을 품은 헬멧인가 (태그 encroach:locks_headset — 택기어 EXFIL 헬멧 세트) */
    private boolean earLocked() {
        return menu.slots.size() > 36 && menu.slots.get(36).getItem().is(LOCKS_HEADSET);
    }

    private static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> LOCKS_HEADSET = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("encroach", "locks_headset"));

    /** 가운데 판: 수납 제목(한 줄, 사용자 허용 2) · 전술조끼 상자 · 주머니 · 가방 */
    private void store(GuiGraphics g, int x, int y, int mx, int my) {
        GearItem rig = gearItem(0), pack = gearItem(1);
        boolean carrier = carrierMode();
        int mx0 = x + GearMenu.MID_X, d = dy(), top = y - scrollPx;
        String head = rig == null ? tr("gui.encroach.gear.store_none") : tr(carrier ? "gui.encroach.gear.store_carrier" : "gui.encroach.gear.store_rig");
        txt(g, head, mx0 + 2, top + 5, GREEN, 0.65F);
        if (rig != null) txt(g, tr("gui.encroach.gear.cells_n", GridLayout.cells(rig)), mx0 + 2 + font.width(head) * 0.65F + 4, top + 5, LABEL, 0.65F);   // 칸 수: 제목 바로 뒤 (2026-12-20 글씨 배치)
        // [전술조끼] 상자 — 리그 · 플레이트 캐리어 모두 여기 (캐리어를 입으면 왼쪽 [방탄복] 상자가 "장착 불가")
        int[] rb = {GearMenu.BOX_RIG[0], GearMenu.BOX_RIG[1] - scrollPx, GearMenu.BOX_RIG[2], GearMenu.BOX_RIG[3]};
        box(g, rb, tr("gui.encroach.gear.rig_box"), SLOT_VEST, mx, my);
        // 주머니
        txt(g, tr("gui.encroach.gear.pockets"), mx0 + 2, top + GearMenu.POCKET_Y + d - 8, GREEN, 0.65F);          // 제목이 칸에 닿지 않게 (2026-12-20)
        for (int i = 0; i < Gear.POCKETS_N; i++) {
            int[] b = boxOf(SLOT_POCKET + i);
            cell(g, x + b[0], y + b[1], b[2], b[3], inView(mx, my) && inBox(mx, my, b), menu.slots.get(SLOT_POCKET + i).hasItem());
        }
        // 가방
        String packT = tr("gui.encroach.gear.pack");
        txt(g, packT, mx0 + 2, top + GearMenu.PACK_Y + d - 8, GREEN, 0.65F);                                // 제목이 상자에 닿지 않게 · 칸 수는 제목 바로 뒤 (2026-12-20)
        if (pack != null) txt(g, tr("gui.encroach.gear.cells_n", GridLayout.cells(pack)), mx0 + 2 + font.width(packT) * 0.65F + 4, top + GearMenu.PACK_Y + d - 8, LABEL, 0.65F);
        box(g, boxOf(SLOT_PACK), tr("gui.encroach.gear.pack_box"), SLOT_PACK, mx, my);
    }

    private void panel(GuiGraphics g, int x, int y, int w, int h, int bg) {
        g.fill(x, y, x + w, y + h, bg);
        EconScreens.frame(g, x, y, w, h, PANEL_EDGE);
    }
    /** 칸 하나 (주머니 · 단축키 · 작은 칸) */
    private void cell(GuiGraphics g, int x, int y, int w, int h, boolean hv, boolean full) {
        g.fill(x, y, x + w, y + h, full ? CELL_FULL : CELL_BG);
        EconScreens.frame(g, x, y, w, h, hv ? HOVER_EDGE : DARK);
        if (hv) g.fill(x + 1, y + 1, x + w - 1, y + h - 1, HOVER);
    }
    /** 큰 상자: 바탕 · 테두리 · 이름표 (아이템 · 아이템 이름은 renderSlot) */
    private void box(GuiGraphics g, int[] b, String label, int slot, int mx, int my) {
        if (b == null || slot >= menu.slots.size()) return;
        int x = leftPos + b[0], y = topPos + b[1];
        boolean hv = inBox(mx, my, b) && isHovering(menu.slots.get(slot).x, menu.slots.get(slot).y, 16, 16, mx, my);
        boolean full = menu.slots.get(slot).hasItem();
        g.fill(x, y, x + b[2], y + b[3], full ? BOX_FULL : BOX_BG);
        if (hv) g.fill(x, y, x + b[2], y + b[3], HOVER);
        EconScreens.frame(g, x, y, b[2], b[3], hv ? HOVER_EDGE : BOX_EDGE);
        label(g, label, x, y, b[2], full ? LABEL : DIM);
    }

    /** 상자 이름표 — 좁은 상자([헤드셋] · [마스크], 폭 14)는 작게 줄여 씀 */
    private void label(GuiGraphics g, String s, int x, int y, int w, int col) {
        if (w < 20) fit(g, s, x + 1, y + 1.5F, w - 2, col, 0.5F);
        else txt(g, s, x + 2, y + 2, col, T);
    }

    /** 칸 그리기: 상자 칸은 크게 + 이름 + 내구도, 작은 칸은 작게, 주머니 · 단축키는 목표 화면처럼 작게 (개수 작게) */
    @Override
    protected void renderSlot(GuiGraphics g, Slot slot) {
        int idx = slot.index;
        if (tab == 1 && !mid(idx) && !(idx >= 31 && idx <= 35)) return;            // 치료 탭: 왼쪽 판 칸은 안 그림
        int[] b = boxOf(idx);
        if (b == null) {
            if (idx < 27 || idx == SLOT_CHEST) return;                              // 숨은 칸 · 캐리어를 입었을 때 가슴 칸
            super.renderSlot(g, slot);
            return;
        }
        boolean clip = mid(idx);
        if (clip) { int[] v = view(); g.enableScissor(v[0], v[1], v[2], v[3]); }
        ItemStack s = slot.getItem();
        if (b[4] == KIND_SMALL) {
            if (s.isEmpty()) emptyIcon(g, slot, b);
            else drawItem(g, s, b[0] + b[2] / 2.0F, b[1] + b[3] / 2.0F, 0.7F, false);
        } else if (b[4] == KIND_CELL) {
            if (!s.isEmpty()) {
                drawItem(g, s, b[0] + 9, b[1] + 9, 0.85F, false);
                decor(g, s, b[0], b[1], 18, 18);
            }
        } else if (!s.isEmpty()) bigItem(g, s, b);
        if (clip) g.disableScissor();
    }

    /** 상자 안: 아이템 크게 가운데 · 이름 왼쪽 아래 · 내구도 막대 오른쪽 아래 (목표 화면처럼) */
    private void bigItem(GuiGraphics g, ItemStack s, int[] b) {
        int x = b[0], y = b[1], w = b[2], h = b[3];
        float sc = Math.min((h - 8) / 16.0F, w * 0.85F / 16.0F);
        int[] sz = ItemSize.of(s);
        if (w > 60) sc = Math.min((h - 12) / 16.0F * Math.max(1, sz[0] / (float) Math.max(1, sz[1])) * 0.75F, (h - 10) / 16.0F * 1.05F);
        sc = Math.max(0.7F, sc);
        drawItem(g, s, x + w / 2.0F, y + 6 + (h - 12) / 2.0F + 1, sc, false);
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);                                             // 글자 · 막대는 아이템 위
        boolean bar = s.isBarVisible();
        if (w < 20) {                                                              // 좁은 상자: 이름 없이 막대만 (방독면 필터 등)
            if (bar) {
                int bw = w - 4, bx = x + 2, by = y + h - 3;
                g.fill(bx, by, bx + bw, by + 2, 0xFF000000);
                g.fill(bx, by, bx + Math.round(s.getBarWidth() * bw / 13.0F), by + 1, s.getBarColor() | 0xFF000000);
            }
            g.pose().popPose();
            return;
        }
        fit(g, s.getHoverName().getString(), x + 2, y + h - 5.5F, w - 4 - (bar ? 15 : 0), LABEL, T);
        if (bar) {
            int bw = 13, bx = x + w - bw - 2, by = y + h - 4;
            g.fill(bx, by, bx + bw, by + 2, 0xFF000000);
            g.fill(bx, by, bx + s.getBarWidth(), by + 1, s.getBarColor() | 0xFF000000);
        }
        if (s.getCount() > 1) {
            String n = String.valueOf(s.getCount());
            txt(g, n, x + w - 2 - font.width(n) * T, y + 2, 0xFFFFFFFF, T);
        }
        g.pose().popPose();
    }

    /** 아이템 그림 (가운데 cx, cy 기준, sc 배) */
    private void drawItem(GuiGraphics g, ItemStack s, float cx, float cy, float sc, boolean r) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(cx, cy, 0);
        if (r) pose.mulPose(Axis.ZP.rotationDegrees(90));
        pose.scale(sc, sc, 1);
        g.renderItem(s, -8, -8);
        pose.popPose();
    }

    /** 개수 · 탄 수 작게 오른쪽 아래 (사용자 허용 4) + 내구도 막대 */
    private void decor(GuiGraphics g, ItemStack s, int x, int y, int w, int h) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(0, 0, 200);
        if (s.getCount() > 1) {
            String n = String.valueOf(s.getCount());
            txt(g, n, x + w - 1.5F - font.width(n) * T, y + h - 6, 0xFFFFFFFF, T);
        }
        if (s.isBarVisible()) {
            int bw = Math.min(13, w - 4), bx = x + 2, by = y + h - 3;
            g.fill(bx, by, bx + bw, by + 1, 0xFF000000);
            g.fill(bx, by, bx + Math.round(s.getBarWidth() * bw / 13.0F), by + 1, s.getBarColor() | 0xFF000000);
        }
        pose.popPose();
    }

    /** 빈 작은 칸: 바닐라 빈 칸 그림을 작게 */
    private void emptyIcon(GuiGraphics g, Slot slot, int[] b) {
        Pair<ResourceLocation, ResourceLocation> p = slot.getNoItemIcon();
        if (p == null || minecraft == null) return;
        TextureAtlasSprite sp = minecraft.getTextureAtlas(p.getFirst()).apply(p.getSecond());
        g.blit(b[0] + 1, b[1] + 1, 0, b[2] - 2, b[3] - 2, sp, 1F, 1F, 1F, 0.5F);
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics g, Slot slot, int mx, int my, float pt) {
        if (boxOf(slot.index) != null) return;                                       // 상자 · 칸 테두리를 bg 에서 밝힘
        super.renderSlotHighlight(g, slot, mx, my, pt);
    }

    /** pass 0 = 칸 · 바탕, pass 1 = 아이템 그림 · 미리보기 */
    private void drawGrid(GuiGraphics g, int which, int mx, int my, int pass) {
        int x0 = gridX(which), y0 = gridY(which);
        GearItem gi = gearItem(which);
        if (gi == null) {                                                         // 장비 없음: 점선 자리 + 안내
            if (pass == 1) return;
            int pw = 5 * C - 2, ph = 2 * CY - 2;
            for (int k = 0; k < pw; k += 4) { g.fill(x0 + k, y0, x0 + k + 2, y0 + 1, DARK); g.fill(x0 + k, y0 + ph - 1, x0 + k + 2, y0 + ph, DARK); }
            for (int k = 0; k < ph; k += 4) { g.fill(x0, y0 + k, x0 + 1, y0 + k + 2, DARK); g.fill(x0 + pw - 1, y0 + k, x0 + pw, y0 + k + 2, DARK); }
            String a = tr(which == 0 ? "gui.encroach.gear.no_vest" : "gui.encroach.gear.no_pack");
            txt(g, a, x0 + (pw - font.width(a) * 0.65F) / 2, y0 + ph / 2.0F - 6, DIM, 0.65F);
            String b = tr(which == 0 ? "gui.encroach.gear.no_vest2" : "gui.encroach.gear.no_pack2");
            txt(g, b, x0 + (pw - font.width(b) * 0.5F) / 2, y0 + ph / 2.0F + 1, FAINT, 0.5F);
            return;
        }
        GridContents gc = Gear.grid(menu.gear(which));
        int[] hov = cellAt(mx, my);
        if (pass == 1) { items(g, which, gi, gc, x0, y0, hov); return; }
        if (GridLayout.boxed(gi)) {                                                // 칸 묶음을 정한 장비 (LV-119 등): 묶음마다 상자 하나 · 안의 칸은 붙이고 가는 선 (사용자 B안 2026-12-20)
            for (int[] sec : GridLayout.of(gi)) {
                int px = x0 + sec[0] * C + sec[4], py = y0 + sec[1] * CY + sec[5], w = sec[2] * C - 2, h = sec[3] * CY - 2;
                g.fill(px, py, px + w, py + h, CELL_BG);
                for (int k = 1; k < sec[2]; k++) g.fill(px + k * C - 1, py + 1, px + k * C, py + h - 1, CELL_LINE);
                for (int k = 1; k < sec[3]; k++) g.fill(px + 1, py + k * CY - 1, px + w - 1, py + k * CY, CELL_LINE);
                EconScreens.frame(g, px, py, w, h, DARK);
            }
        } else for (int[] sec : GridLayout.of(gi))                                 // 칸 묶음마다 · 칸 하나하나 (사이 띄움, 목표 화면처럼)
            for (int cy = sec[1]; cy < sec[1] + sec[3]; cy++) for (int cx = sec[0]; cx < sec[0] + sec[2]; cx++) {
                int px = x0 + cx * C + sec[4], py = y0 + cy * CY + sec[5];
                g.fill(px, py, px + C - 2, py + CY - 2, CELL_BG);
                EconScreens.frame(g, px, py, C - 2, CY - 2, DARK);
            }
        for (GridContents.Entry e : gc.entries()) {
            int[] ep = cellPos(gi, e.x(), e.y());
            int ex = x0 + ep[0], ey = y0 + ep[1], ew = e.w() * C - 2, eh = e.h() * CY - 2;
            g.fill(ex, ey, ex + ew, ey + eh, ITEM_FILL);
            EconScreens.frame(g, ex, ey, ew, eh, ITEM_EDGE);
            if (hov != null && hov[0] == which && e.covers(hov[1], hov[2]) && menu.getCarried().isEmpty()) {
                g.fill(ex + 1, ey + 1, ex + ew - 1, ey + eh - 1, HOVER);
                EconScreens.frame(g, ex, ey, ew, eh, HOVER_EDGE);
            }
        }
    }

    private void items(GuiGraphics g, int which, GearItem gi, GridContents gc, int x0, int y0, int[] hov) {
        for (GridContents.Entry e : gc.entries()) {
            int[] ep = cellPos(gi, e.x(), e.y());
            int ex = x0 + ep[0], ey = y0 + ep[1], ew = e.w() * C - 2, eh = e.h() * CY - 2;
            int lw = e.rot() ? eh : ew, lh = e.rot() ? ew : eh;
            float sc = Math.min(lw, lh) / 16.0F * 0.8F;
            if (Math.max(lw, lh) >= 2 * C) sc = Math.max(sc, Math.min(Math.max(lw, lh) / 16.0F * 0.55F, Math.min(lw, lh) / 16.0F * 1.3F));
            drawItem(g, e.stack(), ex + ew / 2.0F, ey + eh / 2.0F, sc, e.rot());
            decor(g, e.stack(), ex, ey, ew, eh);
        }
        ItemStack carried = menu.getCarried();
        if (hov != null && hov[0] == which && !carried.isEmpty()) {
            int[] p = placeAt(hov[1], hov[2], carried);
            boolean ok = GridOps.allowed(carried) && (GridOps.fits(gi, gc.entries(), p[0], p[1], p[2], p[3], -1) || mergeOrSwap(gc.entries(), gi, p, hov, carried));
            int[] sec = GridLayout.sectionAt(gi, hov[1], hov[2]);                    // 마우스가 있는 묶음 안으로 잘라 보여 줌
            int sx = sec[4], sy = sec[5];
            int px = x0 + Math.max(sec[0], p[0]) * C + sx, py = y0 + Math.max(sec[1], p[1]) * CY + sy;
            int qx = x0 + Math.min(sec[0] + sec[2], p[0] + p[2]) * C - 2 + sx, qy = y0 + Math.min(sec[1] + sec[3], p[1] + p[3]) * CY - 2 + sy;
            g.pose().pushPose();
            g.pose().translate(0, 0, 250);
            g.fill(px, py, qx, qy, ok ? OK : BAD);
            EconScreens.frame(g, px, py, qx - px, qy - py, ok ? OK_EDGE : RED);
            g.pose().popPose();
        }
    }

    private static boolean mergeOrSwap(List<GridContents.Entry> l, GearItem gi, int[] p, int[] hov, ItemStack carried) {
        int hit = -1;
        for (int i = 0; i < l.size(); i++) if (l.get(i).covers(hov[1], hov[2])) { hit = i; break; }
        if (hit >= 0 && ItemStack.isSameItemSameComponents(l.get(hit).stack(), carried)) return true;
        int over = -1, cnt = 0;
        for (int i = 0; i < l.size(); i++) {
            GridContents.Entry e = l.get(i);
            if (p[0] < e.x() + e.w() && e.x() < p[0] + p[2] && p[1] < e.y() + e.h() && e.y() < p[1] + p[3]) { over = i; cnt++; }
        }
        return cnt == 1 && GridOps.fits(gi, l, p[0], p[1], p[2], p[3], over);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        mouseX = mx; mouseY = my;
        super.render(g, mx, my, pt);
        if (tab == 1) {                                                           // 치료 탭: 준비 중 (내용은 나중에)
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            String s = tr("gui.encroach.gear.med_soon");
            txt(g, s, leftPos + 56 - font.width(s) * 0.7F / 2, topPos + 90, DIM, 0.7F);
            g.pose().popPose();
        }
        int[] hov = cellAt(mx, my);
        if (hov != null && menu.getCarried().isEmpty()) {
            GridContents gc = Gear.grid(menu.gear(hov[0]));
            int i = gc.at(hov[1], hov[2]);
            if (i >= 0) g.renderTooltip(font, gc.entries().get(i).stack(), mx, my);
        }
        int[] lb = lootBoxAt(mx, my);                                               // 시체 상자 아이템 이름
        if (lb != null && menu.getCarried().isEmpty() && !loot().loot(lb[0]).isEmpty()) g.renderTooltip(font, loot().loot(lb[0]), mx, my);
        if (tab == 1 && leftPanel(mx, my)) return;
        if (hoveredSlot != null && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {   // 빈 작은 칸: 이름
            String k = switch (hoveredSlot.index) {
                case 38 -> "gui.encroach.gear.small_legs";
                case 39 -> "gui.encroach.gear.small_feet";
                case 40 -> "gui.encroach.gear.small_offhand";
                default -> hoveredSlot.index == SLOT_OUTFIT ? "gui.encroach.gear.small_outfit" : hoveredSlot.index == SLOT_MASK ? "gui.encroach.gear.slot_mask_tip" : null;
            };
            if (k != null) g.renderTooltip(font, Component.translatable(k), mx, my);
        }
        renderTooltip(g, mx, my);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) { }

    // ---------------------------------------------------------------- 입력
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < 2; i++) if (button == 0 && in(mx, my, tabBtn(i))) { tab = i; return true; }
        if (button == 0 && in(mx, my, vanBtn())) { openCrafting(); return true; }
        if (button == 0 && in(mx, my, accBtn())) { openAccessories(); return true; }
        int[] lb = lootBoxAt(mx, my);                                               // 파밍창 시체 상자
        if (lb != null && (button == 0 || button == 1)) { PacketDistributor.sendToServer(new LootMenu.Click(lb[0], button, hasShiftDown())); return true; }
        if (tab == 1 && leftPanel(mx, my)) return true;                            // 치료 탭: 왼쪽 판은 아직 비어 있음
        int[] hov = cellAt(mx, my);
        if (hov != null && (button == 0 || button == 1)) {
            ItemStack carried = menu.getCarried();
            int[] p = carried.isEmpty() ? new int[]{hov[1], hov[2], 1, 1} : placeAt(hov[1], hov[2], carried);
            PacketDistributor.sendToServer(new GearPayloads.Grid(hov[0], p[0], p[1], hov[1], hov[2], rot, button, hasShiftDown()));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (loot() != null && mx >= leftPos + LOOT_X && mx < leftPos + LOOT_X + LOOT_W && my >= topPos && my < topPos + GearMenu.PANEL_H) {   // 시체 판
            lootScroll = Math.max(0, Math.min(lootMaxScroll(), lootScroll - (int) Math.signum(dy) * C));
            return true;
        }
        if (mx >= leftPos + GearMenu.MID_X && mx < leftPos + GearMenu.MID_X + GearMenu.MID_W && my >= topPos && my < topPos + GearMenu.PANEL_H) {   // 가운데 판 전체를 올리고 내림
            scrollPx = Math.max(0, Math.min(maxScroll(), scrollPx - (int) Math.signum(dy) * C));
            return true;
        }
        return super.mouseScrolled(mx, my, dx, dy);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_R) { rot = !rot; return true; }
        if (key == GLFW.GLFW_KEY_F8) { modelOn = !modelOn; return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    protected boolean hasClickedOutside(double mx, double my, int left, int top, int button) {
        return mx < left - 4 || my < top - 4 || mx >= left + imageWidth + 4 || my >= top + imageHeight + 4;
    }
}
