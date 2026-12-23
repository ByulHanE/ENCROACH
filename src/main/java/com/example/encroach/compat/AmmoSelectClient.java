package com.example.encroach.compat;

import com.example.encroach.compat.AmmoGrade.Grade;
import com.example.encroach.network.AmmoPayloads;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * 탄 종류 고르기 원형 창 (12/7 · 5차) — 총을 든 채 R(재장전 키)을 꾹 누르면 열림, 짧게 누르면 원래대로 재장전.
 * 가진 탄 중 이 총 구경에 맞는 잠식 4계열(조잡한 탄 · 일반탄 · FMJ 탄 · 철갑탄)만 칸으로 나옴.
 * 마우스로 칸을 가리키고 R 을 떼거나 클릭하면 그 탄으로 재장전, Esc · 빈 곳에서 떼면 취소.
 *  ZeroContact 가 있으면: 고른 탄을 ZeroContact 에 알려(그쪽 탄 고르기 신호) ZeroContact 가 그 탄으로 재장전 — 방탄복 관통 계산 그대로.
 *  없으면: 잠식 등급 표시 탄 → 서버가 남은 탄을 돌려주고 그 등급으로 재장전 (AmmoPayloads).
 */
public final class AmmoSelectClient {
    private AmmoSelectClient() {}

    // ---------------------------------------------------------------- R 길게 누르기
    static final long HOLD_MS = 250;
    static long pressedAt;
    static boolean bypass;

    /** TaCZ 가 R 을 받았을 때 (ReloadKeyHoldMixin) — true 면 재장전을 잠시 붙잡아 둠 */
    public static boolean interceptPress() {
        if (bypass) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || mc.player.isSpectator()) return false;
        ItemStack st = mc.player.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(st);
        if (gun == null || gun.useInventoryAmmo(st)) return false;
        if (pressedAt == 0) pressedAt = System.currentTimeMillis();
        return true;
    }

    /** 매 틱 (ModKeys.tick 이 부름): 떼었으면 재장전, 오래 누르고 있으면 원형 창 */
    public static void tick() {
        if (pressedAt == 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) { pressedAt = 0; return; }
        if (!com.tacz.guns.client.input.ReloadKey.RELOAD_KEY.isDown()) { pressedAt = 0; reloadNow(); return; }
        if (System.currentTimeMillis() - pressedAt >= HOLD_MS) { pressedAt = 0; open(); }
    }

    static void reloadNow() {
        bypass = true;
        try { com.tacz.guns.client.input.ReloadKey.onReloadPress(); } finally { bypass = false; }
    }

    // ---------------------------------------------------------------- 후보
    record Opt(Grade grade, ItemStack stack, int count) {}

    /** 이 탄이 잠식 4계열 중 무엇인지 (그 밖 → null: ZeroContact 기본 탄 등은 창에 안 나옴) */
    static Grade tier(ItemStack s) {
        if (!AmmoGrade.ZC) return AmmoGrade.grade(s);
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(s.getItem());
        if ("tacz".equals(id.getNamespace()) && "ammo".equals(id.getPath())) return Grade.NORMAL;
        if (!"zerocontact".equals(id.getNamespace())) return null;
        for (Grade g : Grade.values()) if (g != Grade.NORMAL && id.getPath().startsWith("enc_" + g.id + "_")) return g;
        return null;
    }

    /** ZeroContact 가 있으면 그쪽 장전 인벤토리(몸 + 전술 조끼 등), 없거나 못 찾으면 플레이어 인벤토리 */
    static net.neoforged.neoforge.items.IItemHandler reloadInv(net.minecraft.world.entity.player.Player p) {
        if (AmmoGrade.ZC) try {
            Object inv = Class.forName("net.zerocontact.caliber.compat.ReloadManager")
                    .getMethod("resolveReloadInv", net.minecraft.world.entity.LivingEntity.class).invoke(null, p);
            Object h = inv.getClass().getMethod("rawHandler").invoke(inv);
            if (h instanceof net.neoforged.neoforge.items.IItemHandler ih) return ih;
        } catch (Throwable ignored) {}
        return new net.neoforged.neoforge.items.wrapper.InvWrapper(p.getInventory());
    }

    static java.util.List<Opt> options(net.minecraft.world.entity.player.Player p, ItemStack gun) {
        ItemStack[] first = new ItemStack[Grade.values().length]; int[] n = new int[Grade.values().length];
        var h = reloadInv(p);
        for (int i = 0; i < h.getSlots(); i++) {
            ItemStack s = h.getStackInSlot(i);
            IAmmo a = IAmmo.getIAmmoOrNull(s);
            if (a == null || !a.isAmmoOfGun(gun, s)) continue;
            Grade g = tier(s); if (g == null) continue;
            n[g.ordinal()] += s.getCount();
            if (first[g.ordinal()] == null) first[g.ordinal()] = s.copyWithCount(1);
        }
        java.util.List<Opt> l = new java.util.ArrayList<>();
        for (Grade g : Grade.values()) if (n[g.ordinal()] > 0) l.add(new Opt(g, first[g.ordinal()], n[g.ordinal()]));
        return l;
    }

    public static void open() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        ItemStack gun = mc.player.getMainHandItem();
        if (IGun.getIGunOrNull(gun) == null) return;
        var l = options(mc.player, gun);
        if (l.isEmpty()) { mc.player.displayClientMessage(Component.translatable("message.encroach.ammo.none"), true); return; }
        mc.setScreen(new Wheel(gun, l));
    }

    public static void done(boolean ok) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (ok) IClientPlayerGunOperator.fromLocalPlayer(mc.player).reload();
        else mc.player.displayClientMessage(Component.translatable("message.encroach.ammo.none"), true);
    }

    static void choose(Opt o) {
        if (AmmoGrade.ZC) {
            try {
                Object pk = Class.forName("net.zerocontact.network.c2s.SelectAmmoPacket").getConstructor(ItemStack.class).newInstance(o.stack());
                PacketDistributor.sendToServer((net.minecraft.network.protocol.common.custom.CustomPacketPayload) pk);
                return;
            } catch (Throwable t) {
                com.mojang.logging.LogUtils.getLogger().warn("[잠식] ZeroContact 탄 고르기 신호 실패", t);
            }
        }
        PacketDistributor.sendToServer(new AmmoPayloads.Select(o.grade().id));
    }

    static Component name(Grade g) { return Component.translatable("tooltip.encroach.ammo." + g.id); }

    // ---------------------------------------------------------------- 원형 창
    /**
     * 잠식 HUD 와 같은 결 (12/7 · 6차): 화면을 거의 가리지 않는 얇은 흰 선 + 옅은 반투명 칸, 글자는 그림자 있는 작은 글씨.
     * 등급 색은 칸 안쪽 가장자리의 짧은 눈금으로만 (색이 화면을 덮지 않게). 열릴 때 0.14초 동안 살짝 커지며 나타나고,
     * 가리킨 칸은 부드럽게 밝아지며 바깥으로 조금 밀려 나옴 + 작게 '딸깍'. 가운데 = 지금 탄창 탄 수 · 구경.
     */
    static final class Wheel extends Screen {
        static final int LINE = 0xE8ECEF, DIM = 0xFF8A9096;
        static final int[] ACC = {0xB8875A, 0xD8DCE0, 0x8CB8D8, 0xD8806C};                                 // 조잡 · 일반 · FMJ · AP (차분한 색)
        static final float RI = 30, RO = 78, GAP = 1.6F;
        final ItemStack gun; final java.util.List<Opt> opts; final Grade cur;
        final long openedAt = System.currentTimeMillis();
        final float[] hl;
        long lastFrame = openedAt;
        int hover = -1;
        final String caliber; final int mag, max;
        Wheel(ItemStack gun, java.util.List<Opt> opts) {
            super(Component.translatable("screen.encroach.ammo_select")); this.gun = gun; this.opts = opts;
            this.cur = AmmoGrade.ZC ? null : AmmoGrade.grade(gun);
            this.hl = new float[opts.size()];
            IAmmo a = IAmmo.getIAmmoOrNull(opts.get(0).stack());
            this.caliber = a == null ? "" : a.getAmmoId(opts.get(0).stack()).getPath();
            IGun ig = IGun.getIGunOrNull(gun);
            this.mag = ig == null ? 0 : ig.getCurrentAmmoCount(gun) + (ig.hasBulletInBarrel(gun) ? 1 : 0);
            this.max = ig == null ? 0 : com.tacz.guns.api.TimelessAPI.getCommonGunIndex(ig.getGunId(gun)).map(i -> i.getGunData().getAmmoAmount()).orElse(0);
        }
        @Override public boolean isPauseScreen() { return false; }
        @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) {}

        float cx() { return width / 2F; }
        float cy() { return height / 2F; }
        float a0(int i) { return -90F + i * 360F / opts.size() - (opts.size() == 1 ? 0 : 180F / opts.size()); }   // 첫 칸이 위 가운데
        int pickAt(double mx, double my) {
            double dx = mx - cx(), dy = my - cy(), r = Math.sqrt(dx * dx + dy * dy);
            if (r < RI * 0.7 || r > RO * 1.8) return -1;
            if (opts.size() == 1) return 0;
            double a = Math.toDegrees(Math.atan2(dy, dx)) + 90 + 180.0 / opts.size(); a = ((a % 360) + 360) % 360;
            return Math.min(opts.size() - 1, (int) (a / (360.0 / opts.size())));
        }

        static void arc(org.joml.Matrix4f m, com.mojang.blaze3d.vertex.BufferBuilder b, float cx, float cy, float ri, float ro, float d0, float d1, int argb) {
            arc(m, b, cx, cy, ri, ro, d0, d1, argb, argb);
        }
        /** 안쪽 색 → 바깥 색 (부드러운 그늘용) */
        static void arc(org.joml.Matrix4f m, com.mojang.blaze3d.vertex.BufferBuilder b, float cx, float cy, float ri, float ro, float d0, float d1, int in, int out) {
            int steps = Math.max(3, (int) Math.ceil((d1 - d0) / 3));
            for (int k = 0; k < steps; k++) {
                double t0 = Math.toRadians(d0 + (d1 - d0) * k / steps), t1 = Math.toRadians(d0 + (d1 - d0) * (k + 1) / steps);
                float c0 = (float) Math.cos(t0), s0 = (float) Math.sin(t0), c1 = (float) Math.cos(t1), s1 = (float) Math.sin(t1);
                b.addVertex(m, cx + ri * c0, cy + ri * s0, 0).setColor(in); b.addVertex(m, cx + ro * c0, cy + ro * s0, 0).setColor(out); b.addVertex(m, cx + ro * c1, cy + ro * s1, 0).setColor(out);
                b.addVertex(m, cx + ri * c0, cy + ri * s0, 0).setColor(in); b.addVertex(m, cx + ro * c1, cy + ro * s1, 0).setColor(out); b.addVertex(m, cx + ri * c1, cy + ri * s1, 0).setColor(in);
            }
        }
        static int a(int rgb, float alpha) { return (Math.max(0, Math.min(255, (int) (alpha * 255))) << 24) | (rgb & 0xFFFFFF); }

        void small(GuiGraphics g, String s, float x, float y, int c) {
            var ps = g.pose(); ps.pushPose(); ps.translate(x, y, 0); ps.scale(0.75F, 0.75F, 1); g.drawString(font, s, 0, 0, c, true); ps.popPose();
        }
        void centered(GuiGraphics g, Component t, float x, float y, int c, float sc) {
            var ps = g.pose(); ps.pushPose(); ps.translate(x, y, 0); ps.scale(sc, sc, 1); g.drawString(font, t, -font.width(t) / 2, 0, c, true); ps.popPose();
        }

        @Override public void render(GuiGraphics g, int mx, int my, float pt) {
            long now = System.currentTimeMillis();
            float open = Math.min(1F, (now - openedAt) / 140F), ease = 1 - (1 - open) * (1 - open);
            float dt = Math.min(0.1F, (now - lastFrame) / 1000F); lastFrame = now;
            int h = pickAt(mx, my);
            if (h != hover && h >= 0 && minecraft != null)
                minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 1.8F, 0.12F));
            hover = h;
            int n = opts.size();
            for (int i = 0; i < n; i++) hl[i] += ((i == hover ? 1 : 0) - hl[i]) * Math.min(1F, dt * 18);

            float cx = cx(), cy = cy();
            var ps = g.pose(); ps.pushPose();
            ps.translate(cx, cy, 0); float sc = 0.92F + 0.08F * ease; ps.scale(sc, sc, 1); ps.translate(-cx, -cy, 0);

            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
            com.mojang.blaze3d.systems.RenderSystem.disableCull();
            com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);
            var b = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.TRIANGLES, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
            var m = ps.last().pose();
            arc(m, b, cx, cy, 0, RO, 0, 360, a(0x000000, 0.20F * ease));                                     // 은은한 그늘 — 바깥으로 갈수록 사라짐 (화면을 거의 안 가림)
            arc(m, b, cx, cy, RO, RO + 34, 0, 360, a(0x000000, 0.20F * ease), 0);
            for (int i = 0; i < n; i++) {
                float e = hl[i], push = 4 * e;
                float d0 = a0(i) + (n > 1 ? GAP : 0), d1 = a0(i + 1) - (n > 1 ? GAP : 0);
                arc(m, b, cx, cy, RI + push, RO + push, d0, d1, a(0x101418, (0.55F + 0.15F * e) * ease));    // 칸 바탕 (어두운 반투명)
                arc(m, b, cx, cy, RI + push, RO + push, d0, d1, a(0xFFFFFF, 0.16F * e * ease));               // 가리키면 옅게 밝아짐
                arc(m, b, cx, cy, RO + push - (1 + e), RO + push, d0, d1, a(LINE, (0.45F + 0.5F * e) * ease)); // 바깥 테 (얇은 흰 선)
                arc(m, b, cx, cy, RI + push, RI + push + 1, d0, d1, a(LINE, 0.25F * ease));                  // 안쪽 테
                float mid = (d0 + d1) / 2, w = Math.min(10, (d1 - d0) / 2);
                arc(m, b, cx, cy, RI + push + 1, RI + push + 3, mid - w, mid + w, a(ACC[opts.get(i).grade().ordinal()], 0.9F * ease));  // 등급 눈금
            }
            arc(m, b, cx, cy, 0, RI - 5, 0, 360, a(0x0A0D10, 0.62F * ease));                                // 가운데 원
            arc(m, b, cx, cy, RI - 6, RI - 5, 0, 360, a(LINE, 0.35F * ease));
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(b.buildOrThrow());
            com.mojang.blaze3d.systems.RenderSystem.enableCull();

            int textA = (int) (ease * 255) << 24;
            for (int i = 0; i < n; i++) {
                Opt o = opts.get(i); float e = hl[i];
                double mid = Math.toRadians((a0(i) + a0(i + 1)) / 2); float rm = (RI + RO) / 2 + 4 * e;
                float ix = cx + rm * (float) Math.cos(mid), iy = cy + rm * (float) Math.sin(mid);
                float isc = 1.4F + 0.25F * e;
                ps.pushPose(); ps.translate(ix, iy - 6, 0); ps.scale(isc, isc, 1); ps.translate(-8, -8, 0);
                g.renderItem(o.stack(), 0, 0);
                ps.popPose();
                String cnt = "×" + o.count();
                small(g, cnt, ix - font.width(cnt) * 0.375F, iy + 8, textA | (e > 0.5F ? 0xE8ECEF : 0x8A9096));
                if (o.grade() == cur) small(g, "●", ix + 9, iy - 15, textA | ACC[o.grade().ordinal()]);       // 지금 장전된 등급
            }
            // 가운데: 탄창 · 구경
            if (max > 0) centered(g, Component.literal(mag + ""), cx, cy - 9, textA | 0xE8ECEF, 1.25F);
            centered(g, Component.literal(max > 0 ? "/ " + max : ""), cx, cy + 4, textA | 0x8A9096, 0.75F);
            centered(g, Component.literal(caliber), cx, cy + 12, textA | 0x6A7076, 0.75F);
            // 아래: 가리킨 탄 이름 · 설명 — 없으면 안내
            float ty = cy + RO + 12;
            if (hover >= 0) {
                Opt o = opts.get(hover);
                String rc = AmmoNames.code(caliber, o.grade());                                              // 실제 탄 이름 (12/7 · 10차)
                Component nm = rc == null ? name(o.grade()) : name(o.grade()).copy().append(" · " + rc + " " + AmmoNames.desc(caliber, o.grade()));
                centered(g, nm, cx, ty, textA | ACC[o.grade().ordinal()], 1F);
                centered(g, Component.translatable("tooltip.encroach.ammo." + o.grade().id + (AmmoGrade.ZC ? ".zc" : "") + ".desc"), cx, ty + 11, textA | 0xBFC4C8, 0.75F);
            } else centered(g, title, cx, ty, textA | 0xBFC4C8, 1F);
            centered(g, Component.translatable("screen.encroach.ammo_select.hint"), cx, ty + 24, textA | 0x6A7076, 0.75F);
            ps.popPose();
            com.mojang.blaze3d.systems.RenderSystem.disableBlend();
            super.render(g, mx, my, pt);
        }

        void finish(double mx, double my) {
            int i = pickAt(mx, my);
            if (i >= 0) choose(opts.get(i));
            onClose();
        }
        @Override public boolean mouseClicked(double mx, double my, int b) { if (b == 0) { finish(mx, my); return true; } if (b == 1) { onClose(); return true; } return super.mouseClicked(mx, my, b); }
        @Override public boolean keyReleased(int key, int sc, int mod) {
            if (com.tacz.guns.client.input.ReloadKey.RELOAD_KEY.matches(key, sc)) {
                Minecraft mc = Minecraft.getInstance();
                double mx = mc.mouseHandler.xpos() * width / mc.getWindow().getScreenWidth(), my = mc.mouseHandler.ypos() * height / mc.getWindow().getScreenHeight();
                finish(mx, my); return true;
            }
            return super.keyReleased(key, sc, mod);
        }
        @Override public boolean keyPressed(int key, int sc, int mod) {
            if (key >= GLFW.GLFW_KEY_1 && key < GLFW.GLFW_KEY_1 + opts.size()) { choose(opts.get(key - GLFW.GLFW_KEY_1)); onClose(); return true; }
            return super.keyPressed(key, sc, mod);
        }
    }

}
