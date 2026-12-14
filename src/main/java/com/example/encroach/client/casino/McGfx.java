package com.example.encroach.client.casino;

import com.example.encroach.EncroachMod;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Variant;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

/**
 * Gfx 를 GuiGraphics 로 그리는 쪽 + 설계 좌표 ↔ 화면 좌표 맞추기.
 * 설계 한 칸 = 실제 화면 픽셀 r 개 (정수) → GUI 배율과 상관없이 글자 · 선이 또렷함.
 */
public class McGfx implements Gfx {
    private GuiGraphics g;
    private final Font font = Minecraft.getInstance().font;
    /** 설계 → GUI: gui = o + design × k  (k = r / guiScale) */
    public double ox, oy, k; public int r, realX, realY;
    private final Deque<int[]> clips = new ArrayDeque<>();

    /** 설계 크기 w×h 를 창 가운데에, 들어가는 가장 큰 정수 배율로 */
    public void layout(int w, int h) {
        Window win = Minecraft.getInstance().getWindow();
        int fw = win.getWidth(), fh = win.getHeight();
        double gs = win.getGuiScale();
        r = Math.max(1, Math.min((fw - 16) / w, (fh - 16) / h));
        realX = (fw - w * r) / 2; realY = (fh - h * r) / 2;
        k = r / gs; ox = realX / gs; oy = realY / gs;
    }
    public double dx(double guiX) { return (guiX - ox) / k; }
    public double dy(double guiY) { return (guiY - oy) / k; }

    public void begin(GuiGraphics gg) { g = gg; g.pose().pushPose(); g.pose().translate(ox, oy, 0); g.pose().scale((float) k, (float) k, 1); }
    public void end() { while (!clips.isEmpty()) unclip(); g.pose().popPose(); g = null; }

    @Override public void fill(int x0, int y0, int x1, int y1, int c) { if (x1 > x0 && y1 > y0) g.fill(x0, y0, x1, y1, c); }
    @Override public void gradV(int x0, int y0, int x1, int y1, int t, int b) { g.fillGradient(x0, y0, x1, y1, t, b); }
    @Override public int width(String s) { return font.width(s); }
    @Override public void text(String s, float x, float y, int c, float sc, boolean shadow) {
        g.pose().pushPose(); g.pose().translate(x, y, 0); if (sc != 1) g.pose().scale(sc, sc, 1);
        g.drawString(font, s, 0, 0, c, shadow); g.pose().popPose();
    }
    private static final Map<String, ResourceLocation> TEX = new HashMap<>();
    @Override public void tex(String n, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int tint) {
        ResourceLocation rl = TEX.computeIfAbsent(n, q -> EncroachMod.id("textures/gui/casino/" + q + ".png"));
        final int S = 4096;                                                                // 그림 크기를 몰라도 되게 비율로 자름
        int uw = Math.max(1, Math.round((u1 - u0) * S)), vh = Math.max(1, Math.round((v1 - v0) * S));
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        g.setColor(((tint >> 16) & 255) / 255F, ((tint >> 8) & 255) / 255F, (tint & 255) / 255F, ((tint >>> 24) & 255) / 255F);
        g.pose().pushPose(); g.pose().translate(x, y, 0); g.pose().scale(w / uw, h / vh, 1);
        g.blit(rl, 0, 0, uw, vh, u0 * S, v0 * S, uw, vh, S, S);
        g.pose().popPose();
        g.setColor(1, 1, 1, 1);
    }
    @Override public void tile(String n, int x, int y, int w, int h, int tw, int th, int tint) {
        if (w <= 0 || h <= 0) return;
        ResourceLocation rl = TEX.computeIfAbsent(n, q -> EncroachMod.id("textures/gui/casino/" + q + ".png"));
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        g.setColor(((tint >> 16) & 255) / 255F, ((tint >> 8) & 255) / 255F, (tint & 255) / 255F, ((tint >>> 24) & 255) / 255F);
        g.blit(rl, x, y, w, h, 0F, 0F, w, h, tw, th);                                     // 그림보다 넓게 → 반복(REPEAT)
        g.setColor(1, 1, 1, 1);
    }
    @Override public void push() { g.pose().pushPose(); }
    @Override public void pop() { g.pose().popPose(); }
    @Override public void translate(float x, float y) { g.pose().translate(x, y, 0); }
    @Override public void rotate(float rad) { g.pose().mulPose(Axis.ZP.rotation(rad)); }
    @Override public void scale(float s) { g.pose().scale(s, s, 1); }
    /** 잘라 그리기: 실제 픽셀 단위로 바로 (GUI 정수 좌표로 반올림하면 GUI 배율만큼 어긋나서) */
    @Override public void clip(int x0, int y0, int x1, int y1) {
        int[] c = {realX + x0 * r, realY + y0 * r, realX + x1 * r, realY + y1 * r};
        if (!clips.isEmpty()) { int[] p = clips.peek(); c = new int[]{Math.max(c[0], p[0]), Math.max(c[1], p[1]), Math.min(c[2], p[2]), Math.min(c[3], p[3])}; }
        clips.push(c); apply();
    }
    @Override public void unclip() { clips.pop(); apply(); }
    private void apply() {
        g.flush();
        if (clips.isEmpty()) { RenderSystem.disableScissor(); return; }
        int[] c = clips.peek();
        int fh = Minecraft.getInstance().getWindow().getHeight();
        RenderSystem.enableScissor(c[0], fh - c[3], Math.max(0, c[2] - c[0]), Math.max(0, c[3] - c[1]));
    }

    // ── 엔티티 (경마 말 · 투기장 출전자)
    private static final Map<String, LivingEntity> ENT = new HashMap<>();
    private static LivingEntity make(String key) {
        return ENT.computeIfAbsent(key, q -> {
            try {
                Minecraft mc = Minecraft.getInstance();
                if (q.startsWith("horse:")) return EntityType.HORSE.create(mc.level);
                Entity e = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(q)).create(mc.level);
                return e instanceof LivingEntity le ? le : null;
            } catch (Throwable t) { return null; }
        });
    }
    public static void tickEntities() { for (LivingEntity e : ENT.values()) if (e != null) { e.tickCount++; if (e.hurtTime > 0) e.hurtTime--; } }
    public static void clearEntities() { ENT.clear(); }
    @Override public boolean entity(String key, float x, float y, float scale, int facing, float walk, boolean hurt) {
        LivingEntity e = make(key.startsWith("horse:") ? key.substring(0, key.lastIndexOf(':')) : key);
        if (e == null) return false;
        try {
            if (e instanceof Horse h) { try { h.setVariant(Variant.byId(Integer.parseInt(key.substring(key.lastIndexOf(':') + 1)))); } catch (Throwable ignored) {} }
            e.walkAnimation.update(walk, 0.4F);
            if (hurt && e.hurtTime <= 0) e.hurtTime = 6;
            e.yBodyRot = 0; e.yBodyRotO = 0; e.setYRot(0); e.yRotO = 0; e.setXRot(0); e.yHeadRot = 0; e.yHeadRotO = 0;
            float s = scale * (e instanceof Horse ? 1 : 1.8F / Math.max(1.0F, e.getBbHeight()));
            Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) (facing > 0 ? -Math.PI / 2 : Math.PI / 2)).rotateX((float) Math.toRadians(-8));
            InventoryScreen.renderEntityInInventory(g, x, y, s, new Vector3f(0, 0, 0), pose, null, e);
            return true;
        } catch (Throwable t) { return false; }
    }

    @Override public String tr(String key, Object... a) { return Component.translatable(key, a).getString(); }
    @Override public void sound(String id, float pitch) {
        SoundEvent e = switch (id) {
            case "coin" -> SoundEvents.EXPERIENCE_ORB_PICKUP;
            case "win" -> SoundEvents.PLAYER_LEVELUP;
            case "lose" -> SoundEvents.NOTE_BLOCK_BASS.value();
            case "spin" -> SoundEvents.UI_LOOM_SELECT_PATTERN;
            case "lever" -> SoundEvents.PISTON_EXTEND;
            default -> SoundEvents.UI_BUTTON_CLICK.value();
        };
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(e, id.equals("click") ? 1.4F : pitch, id.equals("click") ? 0.5F : 1F));
    }

    // ── 서버 상태 CompoundTag ↔ N
    public static N node(CompoundTag t) {
        N n = N.of();
        for (String k : t.getAllKeys()) n.put(k, val(t.get(k)));
        return n;
    }
    private static Object val(Tag v) {
        if (v instanceof CompoundTag c) return node(c);
        if (v instanceof IntArrayTag a) return a.getAsIntArray();
        if (v instanceof ListTag l) { List<Object> o = new ArrayList<>(); for (Tag x : l) o.add(val(x)); return o; }
        if (v instanceof NumericTag nt) return nt.getAsNumber();
        if (v instanceof StringTag s) return s.getAsString();
        return null;
    }
    public static CompoundTag tag(Map<String, Object> m) {
        CompoundTag t = new CompoundTag();
        m.forEach((k, v) -> {
            if (v instanceof String s) t.putString(k, s);
            else if (v instanceof Integer i) t.putInt(k, i);
            else if (v instanceof Long l) t.putLong(k, l);
            else if (v instanceof Boolean b) t.putBoolean(k, b);
            else if (v instanceof int[] a) t.putIntArray(k, a);
        });
        return t;
    }
}
