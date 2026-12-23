package com.example.encroach.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 바닐라 포션 · 양조기 제거 (12/13 사용자 요청). 효과(MobEffect) 자체는 그대로 둠 — 모드에서 씀.
 *  - 지우는 것: 마시는 포션 · 투척형 · 잔류형 (물병만 예외 — 모드 물 시스템이 씀), 양조기 아이템 · 제작법(데이터 · 해금 발전과제 끔)
 *  - 얻는 길 막기: 크리에이티브 탭, 상인(방랑 상인 · 주민) 거래
 *  - 이미 있는 것: 보이는 대로 없앰 — 플레이어 인벤토리(1초마다) · 여는 상자/컨테이너 · 땅에 떨어지는 아이템
 *  - 세계에 놓인 양조기: 새로 생성되는 곳은 빈 칸 (도시 · 전초기지), 이미 놓인 것은 우클릭하면 사라짐
 * 모드 안에서 쓰는 투척 포션 엔티티(비질리아의 피 투척 등)는 아이템이 아니라 그대로 둠.
 */
public final class PotionBan {
    private PotionBan() {}

    public static boolean banned(ItemStack s) {
        if (s == null || s.isEmpty()) return false;
        if (s.is(Items.BREWING_STAND) || s.is(Items.SPLASH_POTION) || s.is(Items.LINGERING_POTION)) return true;
        if (s.is(Items.POTION)) {
            PotionContents pc = s.get(DataComponents.POTION_CONTENTS);
            return pc == null || !pc.is(Potions.WATER);                            // 물병은 남김
        }
        return false;
    }

    // ---------------------------------------------------------------- 보이는 대로 없앰
    public static void onPlayerTick(PlayerTickEvent.Post e) {
        Player p = e.getEntity();
        if (p.level().isClientSide() || p.tickCount % 20 != 0) return;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (banned(inv.getItem(i))) inv.setItem(i, ItemStack.EMPTY);
        if (banned(p.containerMenu.getCarried())) p.containerMenu.setCarried(ItemStack.EMPTY);
    }
    public static void onOpen(PlayerContainerEvent.Open e) {
        if (e.getEntity().level().isClientSide()) return;
        for (Slot s : e.getContainer().slots) if (banned(s.getItem())) s.set(ItemStack.EMPTY);
    }
    public static void onJoin(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide() && e.getEntity() instanceof ItemEntity it && banned(it.getItem())) e.setCanceled(true);
    }
    /** 이미 놓인 양조기: 우클릭하면 사라짐 (아이템도 안 나옴) */
    public static void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
        BlockPos pos = e.getPos();
        if (!e.getLevel().getBlockState(pos).is(Blocks.BREWING_STAND)) return;
        if (!e.getLevel().isClientSide()) {
            e.getLevel().removeBlockEntity(pos);
            e.getLevel().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
        e.setCanceled(true); e.setCancellationResult(InteractionResult.SUCCESS);
    }

    // ---------------------------------------------------------------- 얻는 길 막기
    private static boolean sellsBanned(VillagerTrades.ItemListing l) {
        try {
            MerchantOffer o = l.getOffer(null, net.minecraft.util.RandomSource.create(1));
            return o != null && banned(o.getResult());
        } catch (Throwable t) { return false; }
    }
    public static void onWanderer(WandererTradesEvent e) {
        e.getGenericTrades().removeIf(PotionBan::sellsBanned);
        e.getRareTrades().removeIf(PotionBan::sellsBanned);
    }
    public static void onVillager(VillagerTradesEvent e) {
        for (List<VillagerTrades.ItemListing> list : e.getTrades().values()) list.removeIf(PotionBan::sellsBanned);
    }
    /** 크리에이티브 탭에서 빼기 (모드 버스) — MobBan 과 같은 방식 (NeoForge 버전마다 목록 이름이 달라 있는 쪽을 씀) */
    public static void creativeTab(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e) {
        for (String name : new String[]{"getEntries", "getParentEntries", "getSearchEntries"}) {
            Object col;
            try { col = e.getClass().getMethod(name).invoke(e); } catch (ReflectiveOperationException | RuntimeException ex) { continue; }
            if (col == null) continue;
            try {
                List<Object> keys = new ArrayList<>();
                Iterable<?> it = col instanceof java.util.Map<?, ?> m ? m.keySet() : col instanceof Iterable<?> i ? i : null;
                if (it == null) continue;
                for (Object o : it) {
                    Object k = o instanceof java.util.Map.Entry<?, ?> en ? en.getKey() : o;
                    if (k instanceof ItemStack st && banned(st)) keys.add(k);
                }
                for (Object k : keys) {
                    if (col instanceof java.util.Map<?, ?> m) m.remove(k);
                    else if (col instanceof java.util.Collection<?> c) c.remove(k);
                    else col.getClass().getMethod("remove", Object.class).invoke(col, k);
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
    }
}
