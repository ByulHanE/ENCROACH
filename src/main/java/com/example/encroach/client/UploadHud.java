package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.item.SkillChipItem;
import com.example.encroach.skill.Skill;
import com.example.encroach.skill.Skills;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 데이터칩 업로드 화면 (클라이언트).
 *  - 칩을 꽂는 동안 화면 위쪽 가운데에 단말기풍 업로드 창: 연결 중 → 칩 인식 → 진행 막대·%·전송 중인 블록·속도·남은 시간 → 업로드 완료
 *  - 업로드가 끝나는 순간 오른쪽 위에 '업로드 완료' 알림(토스트) — 칩 아이콘, 분야·권, 얻은 효과
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class UploadHud {
    private UploadHud() {}

    private static final int W = 210, H = 60;
    private static final int BG = 0xE0081418, EDGE = 0xFF2E8A9C, CYAN = 0xFF8AF0FF, DIM = 0xFF3A98AC, GREEN = 0xFF7CFFB0, BAR_BG = 0xFF0E2A30;

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || !p.isUsingItem()) return;
        ItemStack st = p.getUseItem();
        if (!(st.getItem() instanceof SkillChipItem)) return;
        Skill s = SkillChipItem.skill(st);
        if (s == null) return;
        int v = SkillChipItem.vol(st);
        int dur = st.getUseDuration(p);
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        float el = dur - p.getUseItemRemainingTicks() + Mth.clamp(pt, 0, 1);
        float time = p.tickCount + pt;
        float up = SkillChipItem.upload(el, dur);
        boolean done = el >= dur - SkillChipItem.POST;

        GuiGraphics g = e.getGuiGraphics();
        Font f = mc.font;
        int x = (g.guiWidth() - W) / 2, y = 8;
        float in = Mth.clamp(el / 6F, 0, 1), out = Mth.clamp((dur - el) / 6F, 0, 1);            // 창이 열리고 닫힐 때 위에서 미끄러짐
        y -= (int) ((1 - Math.min(in, out)) * (H + 10));

        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.fill(x, y, x + W, y + H, BG);
        g.renderOutline(x, y, W, H, done ? GREEN : EDGE);
        g.fill(x + 1, y + 1, x + W - 1, y + 2, done ? 0x667CFFB0 : 0x662E8A9C);
        g.renderFakeItem(st, x + 5, y + 5);

        Component name = Component.translatable("skill.encroach." + s.id);
        int tx = x + 25;
        if (el < 24) {                                                                         // 단말기에 칩을 가져가는 중
            boolean blink = ((int) (time / 5)) % 2 == 0;
            g.drawString(f, Component.translatable("hud.encroach.upload.connect"), tx, y + 6, blink ? CYAN : DIM, false);
            g.drawString(f, Component.translatable("hud.encroach.upload.chip", name, v), tx, y + 18, DIM, false);
            bar(g, x, y, 0, false, time);
        } else if (el < SkillChipItem.PRE) {                                                   // 꽂힘 → 인식
            g.drawString(f, Component.translatable("hud.encroach.upload.recog"), tx, y + 6, CYAN, false);
            g.drawString(f, Component.translatable("hud.encroach.upload.chip", name, v), tx, y + 18, CYAN, false);
            bar(g, x, y, 0, false, time);
        } else if (!done) {                                                                    // 업로드 중
            g.drawString(f, Component.translatable("hud.encroach.upload.title", name, v), tx, y + 6, CYAN, false);
            int pct = (int) (up * 100);
            String ps = pct + "%";
            g.drawString(f, ps, x + W - 6 - f.width(ps), y + 6, CYAN, false);
            bar(g, x, y, up, false, time);
            float total = 32F * v;                                                              // 그럴듯한 데이터 크기 (Vol 하나에 32MB)
            int blk = (int) (up * 64 * v);
            String file = s.id.substring(0, Math.min(6, s.id.length())) + "_v" + v + "/blk_" + String.format("%04d", blk) + ".dat";
            g.drawString(f, file, tx, y + 37, DIM, false);
            float speed = total / (Math.max(1, dur - SkillChipItem.PRE - SkillChipItem.POST) / 20F) * (0.85F + 0.15F * Mth.sin(time * 0.7F) + 0.08F * Mth.sin(time * 2.3F));
            String sp = String.format("%.1fMB/s", speed);
            g.drawString(f, sp, x + W - 6 - f.width(sp), y + 37, DIM, false);
            int left = (int) Math.ceil((dur - SkillChipItem.POST - el) / 20F);
            g.drawString(f, Component.translatable("hud.encroach.upload.left", left), tx, y + 48, DIM, false);
            String size = String.format("%.1f / %.0f MB", total * up, total);
            g.drawString(f, size, x + W - 6 - f.width(size), y + 48, DIM, false);
        } else {                                                                               // 완료 (칩을 빼는 중)
            g.drawString(f, Component.translatable("hud.encroach.upload.done"), tx, y + 6, GREEN, false);
            g.drawString(f, "100%", x + W - 6 - f.width("100%"), y + 6, GREEN, false);
            bar(g, x, y, 1, true, time);
            g.drawString(f, Component.translatable("hud.encroach.upload.applied"), tx, y + 42, GREEN, false);
        }
        g.pose().popPose();
    }

    /** 진행 막대 (칸 나뉜 단말기풍 + 앞쪽 끝이 반짝임) */
    private static void bar(GuiGraphics g, int x, int y, float k, boolean done, float time) {
        int bx = x + 25, by = y + 24, bw = W - 31, bh = 8;
        g.fill(bx, by, bx + bw, by + bh, BAR_BG);
        int fill = (int) (bw * k);
        int col = done ? GREEN : CYAN;
        for (int i = 0; i < fill; i += 4) g.fill(bx + i, by + 1, bx + Math.min(fill, i + 3), by + bh - 1, col);
        if (!done && k > 0 && k < 1 && ((int) (time / 2)) % 2 == 0) g.fill(bx + fill, by, bx + Math.min(bw, fill + 2), by + bh, 0xFFFFFFFF);
        g.renderOutline(bx - 1, by - 1, bw + 2, bh + 2, done ? GREEN : DIM);
    }

    /** 업로드 완료 알림 띄우기 */
    public static void toast(ItemStack chip) {
        Minecraft.getInstance().getToasts().addToast(new Done(chip));
    }

    /** 오른쪽 위 '업로드 완료' 알림 — 5초 */
    private static final class Done implements Toast {
        private final ItemStack chip;
        private Done(ItemStack chip) { this.chip = chip; }

        @Override public int width() { return 190; }
        @Override public int height() { return 36; }

        @Override
        public Visibility render(GuiGraphics g, ToastComponent tc, long ms) {
            Font f = tc.getMinecraft().font;
            Skill s = SkillChipItem.skill(chip);
            int v = SkillChipItem.vol(chip);
            g.fill(0, 0, width(), height(), 0xF0081418);
            g.renderOutline(0, 0, width(), height(), GREEN);
            float flash = Mth.clamp(1 - ms / 400F, 0, 1);                                      // 뜰 때 한 번 번쩍
            if (flash > 0) g.fill(1, 1, width() - 1, height() - 1, ((int) (flash * 0x60) << 24) | 0x7CFFB0);
            g.renderFakeItem(chip, 6, 10);
            g.drawString(f, Component.translatable("toast.encroach.upload.title"), 28, 4, GREEN, false);
            if (s != null) {
                g.drawString(f, Component.translatable("toast.encroach.upload.body", Component.translatable("skill.encroach." + s.id), v), 28, 14, CYAN, false);
                Component gain = s.medical
                        ? Component.translatable("toast.encroach.upload.gain_med", 2 * v - 2, 2 * v - 1, Skills.chipMult(v), 2 * v)
                        : Component.translatable("toast.encroach.upload.gain", 2 * v - 2, 2 * v - 1, Skills.chipMult(v));
                g.drawString(f, gain, 28, 24, DIM, false);
            }
            return ms >= 5000L ? Visibility.HIDE : Visibility.SHOW;
        }
    }
}
