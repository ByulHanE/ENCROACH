package com.example.encroach.client.casino;

import com.example.encroach.network.CasinoPayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.time.LocalTime;

/**
 * ㈜임도혁 전용 단말기 화면 (마인크래프트 쪽 껍데기). 내용 · 배치는 TabletUi, 그리기는 McGfx.
 * 서버가 1초마다 새 상태를 보내고, 화면은 연출만 함.
 */
public class TabletScreen extends Screen {
    private static TabletScreen current;
    private static N latest = N.EMPTY;
    private final TabletUi ui;
    private final McGfx gfx = new McGfx();
    private int ticks;

    public static void open(int page, long machine) { Minecraft.getInstance().setScreen(new TabletScreen(page)); }

    public TabletScreen(int page) {
        super(Component.translatable("item.encroach.idh_tablet"));
        ui = new TabletUi(page);
        ui.sender = m -> PacketDistributor.sendToServer(new CasinoPayloads.Act(McGfx.tag(m)));
        ui.tick = clientTime();
        ui.setData(latest, ui.tick);
    }

    public static void receive(CompoundTag t) {
        if (t.getBoolean("machine")) {                                                  // 룰렛 머신 화면 몫 (단말기와 따로)
            if (Minecraft.getInstance().screen instanceof MachineScreen ms) ms.accept(t);
            return;
        }
        latest = McGfx.node(t);
        if (current != null) { current.ui.tick = clientTime(); current.ui.accept(latest, current.gfx); }
    }

    private static long clientTime() { Minecraft mc = Minecraft.getInstance(); return mc.level == null ? 0 : mc.level.getGameTime(); }
    private void sync() { PacketDistributor.sendToServer(new CasinoPayloads.Act(McGfx.tag(new java.util.HashMap<>(java.util.Map.of("a", "sync"))))); }

    @Override protected void init() { current = this; sync(); }
    @Override public void removed() { if (current == this) current = null; McGfx.clearEntities(); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void tick() { if (++ticks % 20 == 0) sync(); McGfx.tickEntities(); }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) { g.fill(0, 0, width, height, 0xA0000000); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        Minecraft mc = Minecraft.getInstance();
        ui.tick = clientTime() + pt;
        if (mc.level != null) ui.day = (int) (mc.level.getDayTime() / 24000L) + 1;
        ui.clock = LocalTime.now().toString().substring(0, 5);
        ui.battery = 2 + (int) ((System.currentTimeMillis() / 60000) % 2);
        gfx.layout(TabletUi.TW, TabletUi.TH);
        gfx.begin(g);
        ui.render(gfx, (int) Math.floor(gfx.dx(mx)), (int) Math.floor(gfx.dy(my)), System.currentTimeMillis());
        gfx.end();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (ui.booting()) return true;
        if (b == 0 && ui.click(gfx.dx(mx), gfx.dy(my))) return true;
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256 && ui.back()) return true;                                       // ESC: 광고 닫기 → 메인 → 한 번 더 = 닫기
        return super.keyPressed(key, scan, mods);
    }
}
