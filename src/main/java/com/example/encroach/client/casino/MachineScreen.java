package com.example.encroach.client.casino;

import com.example.encroach.casino.RouletteMachineBlockEntity;
import com.example.encroach.network.CasinoPayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * ㈜임도혁 룰렛 머신 전용 화면 (단말기와 따로). 내용 · 배치는 MachineUi, 그리기는 McGfx.
 * 휠은 머신 블록과 같은 회전 (블록 엔티티의 spinStart · result 를 그대로 씀).
 */
public class MachineScreen extends Screen {
    private final BlockPos pos;
    private final MachineUi ui = new MachineUi();
    private final McGfx gfx = new McGfx();

    public MachineScreen(BlockPos pos) {
        super(Component.translatable("block.encroach.idh_roulette_machine"));
        this.pos = pos;
        ui.sender = m -> { m.put("pos", pos.asLong()); PacketDistributor.sendToServer(new CasinoPayloads.Act(McGfx.tag(m))); };
    }

    public void accept(CompoundTag t) { ui.tick = gameTime(); ui.accept(McGfx.node(t), gfx); }
    private static long gameTime() { Minecraft mc = Minecraft.getInstance(); return mc.level == null ? 0 : mc.level.getGameTime(); }
    private RouletteMachineBlockEntity be() { Minecraft mc = Minecraft.getInstance(); return mc.level != null && mc.level.getBlockEntity(pos) instanceof RouletteMachineBlockEntity b ? b : null; }
    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || be() == null || mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5) > 64) onClose();
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) { g.fill(0, 0, width, height, 0xA0000000); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        RouletteMachineBlockEntity be = be();
        if (be == null) return;
        ui.tick = gameTime() + pt;
        ui.spinStart = be.spinStart; ui.result = be.result; ui.hist = be.hist; ui.busy = be.busy(); ui.spinTicks = RouletteMachineBlockEntity.SPIN_TICKS;
        gfx.layout(MachineUi.MW, MachineUi.MH);
        gfx.begin(g);
        ui.render(gfx, (int) Math.floor(gfx.dx(mx)), (int) Math.floor(gfx.dy(my)), System.currentTimeMillis());
        gfx.end();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (b == 0 && ui.click(gfx.dx(mx), gfx.dy(my))) return true;
        return super.mouseClicked(mx, my, b);
    }
}
