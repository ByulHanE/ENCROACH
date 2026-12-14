package com.example.encroach.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** 공용 코드에서 클라이언트 전용 값을 안전하게 꺼낼 때 (이 클래스는 클라이언트에서만 불림) */
public final class ClientHooks {
    private ClientHooks() {}
    public static Player player() { return Minecraft.getInstance().player; }
    /** 데이터칩 업로드 완료 알림 */
    /** ㈜임도혁 단말기 열기 (page < 0 = 처음부터 부팅, machine = 룰렛 머신 좌표 long 또는 0) */
    public static void openTablet(int page, long machine) { com.example.encroach.client.casino.TabletScreen.open(page, machine); }
    /** 룰렛 머신 전용 화면 */
    public static void openMachine(long pos) { net.minecraft.client.Minecraft.getInstance().setScreen(new com.example.encroach.client.casino.MachineScreen(net.minecraft.core.BlockPos.of(pos))); }
    public static void uploadDone(net.minecraft.world.item.ItemStack chip) { UploadHud.toast(chip); }
    public static void mapUploadDone(net.minecraft.world.item.ItemStack chip) { MapUploadHud.toast(chip); }
}
