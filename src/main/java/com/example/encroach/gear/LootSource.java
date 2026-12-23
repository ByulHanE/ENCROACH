package com.example.encroach.gear;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 파밍창(LootMenu)에 보여 줄 시체 · 보관함 (서버 쪽, 2026-12-20 택기어 담당).
 * 장비 칸 몇 개 + 그중 하나는 격자 장비(캐리어 · 가방) — 그 격자 안 물건도 파밍창에서 낱개로 꺼냄 (내용은 장비 아이템의 encroach:grid 그대로).
 * 칸 종류(kind)는 시체 판에서 상자 모양만 정함: KIND_HALF 반 칸(헬멧 · 마스크) · KIND_WIDE 넓은 무기 · KIND_NARROW 좁은 무기 · KIND_GRID 격자 장비.
 */
public interface LootSource {
    int KIND_HALF = 0, KIND_WIDE = 1, KIND_NARROW = 2, KIND_GRID = 3;

    /** 시체 판 맨 위 이름 */
    Component lootName();
    /** 장비 칸 수 */
    int lootSlots();
    /** 상자 이름표 번역 키 */
    String lootLabel(int i);
    /** 상자 모양 (KIND_*) — KIND_GRID 는 하나만 */
    int lootKind(int i);
    ItemStack lootGet(int i);
    void lootSet(int i, ItemStack s);
    /** 플레이어가 그 칸에 넣을 수 있는가 (시체에 넣기) */
    boolean lootMayPlace(int i, ItemStack s);
    /** 아직 열어 둘 수 있는가 (시체가 남아 있고 가까움) */
    boolean lootValid(Player p);
}
