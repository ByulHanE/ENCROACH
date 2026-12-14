package com.example.encroach.cooking;

import com.example.encroach.core.Contamination;
import com.example.encroach.food.FoodConfig;
import com.example.encroach.food.Foods;
import com.example.encroach.item.ModItems;
import com.example.encroach.skill.Skill;
import com.example.encroach.skill.Skills;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 가스버너 속: 0 조리도구 · 1 부탄가스 · 2~7 재료 · 8 그릇 · 9 완성.
 * [점화] → 레시피 확인 → 불이 붙어 조리 시간만큼 익힘 (가스는 1초에 1) → 재료를 쓰고 완성 칸으로 → 불이 꺼짐.
 * 도중에 재료를 바꾸면 처음부터, 가스가 떨어지면 꺼짐. 요리 기술 레벨이 높을수록 빨리 익고 오래 감.
 */
public class CampStoveBlockEntity extends BaseContainerBlockEntity {
    public static final int TOOL = 0, GAS = 1, ING0 = 2, ING_N = 6, BOWL = 8, OUT = 9, SIZE = 10;
    /** 전기 레인지 (12/8, compat.create.electric): 버너 아래 켜진 전기 레인지가 있으면 부탄가스 없이 조리 — 이번 틱 전기를 썼으면 true */
    public static java.util.function.BiPredicate<Level, BlockPos> ELECTRIC = null;
    private boolean electric(boolean use) { return ELECTRIC != null && level != null && ELECTRIC.test(level, worldPosition); }

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private float progress;
    private int total, gasTick;
    private boolean lit;
    private UUID cook;
    private int cookLevel;
    private ItemStack planned = ItemStack.EMPTY;

    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> (int) progress; case 1 -> total; case 2 -> lit ? 1 : 0;
                case 3 -> ButaneItem.left(items.get(GAS).getItem() instanceof ButaneItem ? items.get(GAS) : ItemStack.EMPTY);
                case 4 -> FoodConfig.GAS_PER_CAN.get();
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 5; }
    };

    public CampStoveBlockEntity(BlockPos pos, BlockState state) { super(Cooking.STOVE_BE.get(), pos, state); }

    @Override protected Component getDefaultName() { return Component.translatable("block.encroach.camp_stove"); }
    @Override protected NonNullList<ItemStack> getItems() { return items; }
    @Override protected void setItems(NonNullList<ItemStack> l) { items = l; }
    @Override public int getContainerSize() { return SIZE; }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return new StoveMenu(id, inv, this, data, worldPosition); }

    public List<ItemStack> ingredients() { return new ArrayList<>(items.subList(ING0, ING0 + ING_N)); }

    @Override
    public boolean canPlaceItem(int slot, ItemStack s) {
        return switch (slot) {
            case TOOL -> Cooking.isCookware(s);
            case GAS -> s.getItem() instanceof ButaneItem;
            case BOWL -> s.is(Items.BOWL);
            case OUT -> false;
            default -> true;
        };
    }

    /** 조리도구가 바뀌면 블록 모양(냄비·팬)도 바꿈 */
    @Override
    public void setChanged() {
        super.setChanged();
        if (level == null || level.isClientSide) return;
        BlockState s = getBlockState();
        CampStoveBlock.Tool t = CampStoveBlock.Tool.of(Cooking.tool(items.get(TOOL)));
        if (s.hasProperty(CampStoveBlock.TOOL) && s.getValue(CampStoveBlock.TOOL) != t) level.setBlock(worldPosition, s.setValue(CampStoveBlock.TOOL, t), 3);
    }

    private void setLit(boolean on) {
        lit = on;
        BlockState s = getBlockState();
        if (level != null && s.hasProperty(CampStoveBlock.LIT) && s.getValue(CampStoveBlock.LIT) != on) level.setBlock(worldPosition, s.setValue(CampStoveBlock.LIT, on), 3);
        super.setChanged();
    }

    private boolean outputFits(ItemStack r) {
        ItemStack o = items.get(OUT);
        return o.isEmpty() || (ItemStack.isSameItemSameComponents(o, r) && o.getCount() + r.getCount() <= o.getMaxStackSize());
    }

    private static void say(Player p, String key, ChatFormatting c) {
        if (p != null) p.displayClientMessage(Component.translatable("message.encroach.stove." + key).withStyle(c), true);
    }

    /** [점화]/[불 끄기] 버튼 */
    public void toggle(Player p) {
        if (lit) { setLit(false); progress = 0; level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.6F); return; }
        Cooking.Plan plan = Cooking.plan(level, items.get(TOOL), ingredients());
        if (!plan.ok()) { say(p, plan.problem(), ChatFormatting.GRAY); return; }
        if ((!(items.get(GAS).getItem() instanceof ButaneItem) || ButaneItem.left(items.get(GAS)) <= 0) && !electric(true)) { say(p, "no_gas", ChatFormatting.GRAY); return; }
        if (plan.bowl() && !items.get(BOWL).is(Items.BOWL)) { say(p, "no_bowl", ChatFormatting.GRAY); return; }
        if (!outputFits(plan.result())) { say(p, "out_full", ChatFormatting.GRAY); return; }
        planned = plan.result().copy();
        total = plan.time(); progress = 0; gasTick = 0;
        cook = p.getUUID();
        cookLevel = p instanceof ServerPlayer sp ? Skills.level(sp, Skill.COOKING) : 0;
        setLit(true);
        level.playSound(null, worldPosition, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.8F, 1.2F);
        level.playSound(null, worldPosition, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.25F, 1.8F);
        if (plan.free()) say(p, "free", ChatFormatting.GOLD);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CampStoveBlockEntity be) { be.tick(); }

    private void tick() {
        if (!lit) return;
        Cooking.Plan plan = Cooking.plan(level, items.get(TOOL), ingredients());
        if (!plan.ok() || !ItemStack.isSameItem(plan.result(), planned)) { setLit(false); progress = 0; return; }   // 재료가 바뀜
        ItemStack gas = items.get(GAS);
        boolean elec = electric(true);                                                       // 아래 전기 레인지에서 전기를 받으면 가스를 안 씀
        if (!elec && (!(gas.getItem() instanceof ButaneItem) || ButaneItem.left(gas) <= 0)) { setLit(false); return; }
        if (plan.bowl() && !items.get(BOWL).is(Items.BOWL)) { setLit(false); return; }
        if (!elec && ++gasTick >= 20) {                                                       // 가스 1초에 1
            gasTick = 0;
            gas.setDamageValue(gas.getDamageValue() + 1);
            if (gas.getDamageValue() >= gas.getMaxDamage()) {
                items.set(GAS, new ItemStack(ModItems.EMPTY_CAN.get()));
                level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.2F);
                setLit(false);
                return;
            }
        }
        progress += 1.0F + cookLevel * FoodConfig.COOK_SPEED.get().floatValue();
        if (progress < total) { super.setChanged(); return; }
        finish(plan);
    }

    private void finish(Cooking.Plan plan) {
        List<ItemStack> ingr = ingredients();
        ItemStack res = plan.result().copy();
        if (Cooking.tainted(ingr)) res.set(Contamination.CONTAMINATED.get(), Unit.INSTANCE);
        long now = level.getGameTime();
        int bonus = (int) Math.round(cookLevel * FoodConfig.COOK_FRESH.get() * 100);
        Foods.stamp(res, now, bonus);
        if (!outputFits(res)) { setLit(false); progress = 0; return; }
        for (int i = ING0; i < ING0 + ING_N; i++) {                                              // 재료 쓰기 (깡통 등은 그 칸에 남김)
            ItemStack s = items.get(i);
            if (s.isEmpty()) continue;
            ItemStack rem = s.hasCraftingRemainingItem() ? s.getCraftingRemainingItem() : ItemStack.EMPTY;
            s.shrink(1);
            if (!rem.isEmpty()) {
                if (s.isEmpty()) items.set(i, rem);
                else level.addFreshEntity(new ItemEntity(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.7, worldPosition.getZ() + 0.5, rem));
            }
        }
        if (plan.bowl()) items.get(BOWL).shrink(1);
        ItemStack o = items.get(OUT);
        if (o.isEmpty()) items.set(OUT, res); else o.grow(res.getCount());
        progress = 0;
        setLit(false);
        level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.6F, 1.6F);
        if (level instanceof ServerLevel sl && cook != null) {
            ServerPlayer p = sl.getServer().getPlayerList().getPlayer(cook);
            if (p != null) {
                Skills.xp(p, Skill.COOKING, FoodConfig.XP_DISH.get() * (plan.free() ? 0.5 : 1.0));
                p.displayClientMessage(Component.translatable("message.encroach.stove.done", res.getHoverName()).withStyle(ChatFormatting.GREEN), true);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag t, HolderLookup.Provider reg) {
        super.loadAdditional(t, reg);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(t, items, reg);
        progress = t.getFloat("Progress"); total = t.getInt("Total"); lit = t.getBoolean("Lit"); cookLevel = t.getInt("CookLv");
        cook = t.hasUUID("Cook") ? t.getUUID("Cook") : null;
        planned = t.contains("Planned") ? ItemStack.parseOptional(reg, t.getCompound("Planned")) : ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag t, HolderLookup.Provider reg) {
        super.saveAdditional(t, reg);
        ContainerHelper.saveAllItems(t, items, reg);
        t.putFloat("Progress", progress); t.putInt("Total", total); t.putBoolean("Lit", lit); t.putInt("CookLv", cookLevel);
        if (cook != null) t.putUUID("Cook", cook);
        if (!planned.isEmpty()) t.put("Planned", planned.save(reg));
    }
}
