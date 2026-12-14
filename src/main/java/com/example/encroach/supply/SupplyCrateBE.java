package com.example.encroach.supply;

import com.example.encroach.EncroachMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 보급 상자 블록 엔티티 (12/9 · 63): 27칸 · 등급별 전리품 표 (encroach:chests/supply_basic · medical · military · special).
 * 잠금: 빈손 오른쪽 클릭을 누르고 있으면 5초 (같이 누르면 빨라짐) — 맞거나 손을 떼면 처음부터.
 * 낙하산이 찢어져 떨어진 상자는 열 때 내용물 30% 가 부서져 있음. 사라질 시각(expireAt)이 되면 스스로 사라짐 (불러오지 않았던 곳에서도).
 */
public class SupplyCrateBE extends RandomizableContainerBlockEntity {
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
    private boolean locked = true, torn;
    private long expireAt;
    private float progress;
    private long lastUse;
    private final Map<UUID, Long> users = new HashMap<>();
    boolean vanishing;

    public SupplyCrateBE(BlockPos p, BlockState s) { super(Supply.CRATE_BE.get(), p, s); }
    public boolean isLocked() { return locked; }

    void setup(int tier, boolean torn, long expireAt, RandomSource r) {
        this.torn = torn; this.expireAt = expireAt; locked = SupplyConfig.UNLOCK.get() > 0;
        setLootTable(ResourceKey.create(Registries.LOOT_TABLE, EncroachMod.id("chests/supply_" + SupplyEvents.TIERS[tier])), r.nextLong());
        setChanged();
    }

    void serverTick() {
        if (level == null || expireAt <= 0) return;
        if (level.getGameTime() >= expireAt) vanish();
    }
    /** 다른 생존자 · NPC 가 가져감: 내용물째 사라짐 (옆 신호 연막통도) */
    void vanish() {
        if (level == null || vanishing) return;
        vanishing = true;
        clearContent(); setLootTable(null);
        BlockPos p = worldPosition;
        if (level instanceof ServerLevel sl) sl.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, p.getX() + .5, p.getY() + .5, p.getZ() + .5, 12, .3, .3, .3, .02);
        for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(p.relative(d)).is(Supply.FLARE.get())) level.removeBlock(p.relative(d), false);
        level.removeBlock(p, false);
    }

    void use(Player pl) {
        if (level == null) return;
        if (!locked) { pl.openMenu(this); return; }
        if (!pl.getMainHandItem().isEmpty()) { pl.displayClientMessage(Component.translatable("message.encroach.supply.empty_hand").withStyle(ChatFormatting.YELLOW), true); return; }
        long now = level.getGameTime();
        if (now - lastUse > 10) { progress = 0; users.clear(); }                                    // 손을 뗌 → 처음부터
        if (pl.hurtTime > 0) { progress = 0; users.clear(); }                                        // 맞음 → 처음부터
        Long prev = users.put(pl.getUUID(), now);
        lastUse = now;
        progress += prev == null ? 4 : Math.min(8, now - prev);
        users.entrySet().removeIf(e -> now - e.getValue() > 10);
        int need = SupplyConfig.UNLOCK.get();
        int pct = Math.min(100, (int) (progress * 100 / Math.max(1, need)));
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 10; i++) bar.append(i < pct / 10 ? '■' : '□');
        Component msg = Component.translatable("message.encroach.supply.unlocking", bar.toString(), pct, users.size()).withStyle(ChatFormatting.GOLD);
        for (UUID u : users.keySet()) { Player q = level.getPlayerByUUID(u); if (q != null) q.displayClientMessage(msg, true); }
        if (now % 8 == 0) level.playSound(null, worldPosition, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.6F, 0.7F + level.random.nextFloat() * 0.3F);
        if (progress >= need) {
            locked = false; progress = 0; users.clear();
            level.setBlock(worldPosition, getBlockState().setValue(SupplyCrateBlock.OPEN, true), 3);
            level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1F, 0.8F);
            level.playSound(null, worldPosition, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 1F, 0.9F);
            setChanged();
            pl.displayClientMessage(Component.translatable("message.encroach.supply.unlocked").withStyle(ChatFormatting.GREEN), true);
            pl.openMenu(this);
        }
    }

    @Override public void unpackLootTable(Player p) {
        boolean had = getLootTable() != null;
        super.unpackLootTable(p);
        if (had && torn && level != null) {                                                          // 찢어진 낙하산: 30% 부서짐
            for (int i = 0; i < items.size(); i++) if (!items.get(i).isEmpty() && level.random.nextFloat() < 0.3F) items.set(i, ItemStack.EMPTY);
            setChanged();
        }
    }
    @Override protected Component getDefaultName() { return Component.translatable("container.encroach.supply_crate"); }
    @Override protected NonNullList<ItemStack> getItems() { return items; }
    @Override protected void setItems(NonNullList<ItemStack> l) { items = l; }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return ChestMenu.threeRows(id, inv, this); }
    @Override public int getContainerSize() { return 27; }
    @Override public boolean stillValid(Player p) { return !locked && super.stillValid(p); }

    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.loadAdditional(t, r);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(t)) net.minecraft.world.ContainerHelper.loadAllItems(t, items, r);
        locked = t.getBoolean("Locked"); torn = t.getBoolean("Torn"); expireAt = t.getLong("ExpireAt");
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.saveAdditional(t, r);
        if (!trySaveLootTable(t)) net.minecraft.world.ContainerHelper.saveAllItems(t, items, r);
        t.putBoolean("Locked", locked); t.putBoolean("Torn", torn); t.putLong("ExpireAt", expireAt);
    }
    static ResourceKey<LootTable> none() { return null; }
}
