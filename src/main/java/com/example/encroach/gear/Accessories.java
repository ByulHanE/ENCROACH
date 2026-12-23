package com.example.encroach.gear;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * [장신구] 창 (2026-12-20 택기어 담당, 사용자 시안 2판 승인 "ㄱㄱ") — Curios 칸.
 *  - 창: 장비 화면 아래 줄 [조합대] 오른쪽 [장신구] → 새 창, 칸 종류별 한 줄 (종류 · 개수는 설치된 모드가 정한 Curios 칸, 숨긴 칸은 안 보임)
 *  - ZeroContact 칸(zc_*)은 창 · 우클릭 장착 모두에서 뺌 — ZeroContact 를 지울 예정 (2026-12-20)
 *  - 넣기: 장신구를 손에 들고 우클릭 → 맞는 빈 칸에 바로 장착 (사용자 결정). 자기 우클릭 기능이 있는 아이템은 그 기능을 그대로 둠 (적용안내 질문)
 *  - 빼기: 창에서 칸을 누르면 가방 · 주머니로 (Gear.stow = 줍기와 같은 순서). 자리가 없으면 빼지 않음 (적용안내 질문)
 * Curios 는 본체처럼 리플렉션으로만 부름 (Curios 가 없으면 창은 "칸 없음", 우클릭은 아무것도 안 함).
 */
public final class Accessories {
    private Accessories() {}
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

    /** 칸 종류 한 줄: 이름(id) · 칸들 · 정렬 순서 */
    public record Row(String id, IItemHandlerModifiable stacks, int order) {}

    private static Boolean loaded;
    private static Method getInv, getCurios, getStacks, isVisible, getSlotType, getOrder, isStackValid, getCurio, canEquip, canUnequip, onEquipFromUse;
    private static Constructor<?> slotCtx;

    public static boolean loaded() {
        if (loaded == null) loaded = ModList.get().isLoaded("curios");
        return loaded;
    }

    private static void bind() throws Exception {
        if (getInv != null) return;
        Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
        Class<?> ctx = Class.forName("top.theillusivec4.curios.api.SlotContext");
        Class<?> inv = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler");
        Class<?> sh = Class.forName("top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler");
        Class<?> st = Class.forName("top.theillusivec4.curios.api.type.ISlotType");
        Class<?> cur = Class.forName("top.theillusivec4.curios.api.type.capability.ICurio");
        getCurios = inv.getMethod("getCurios");
        getStacks = sh.getMethod("getStacks");
        isVisible = sh.getMethod("isVisible");
        getSlotType = api.getMethod("getSlot", String.class, Level.class);
        getOrder = st.getMethod("getOrder");
        isStackValid = api.getMethod("isStackValid", ctx, ItemStack.class);
        getCurio = api.getMethod("getCurio", ItemStack.class);
        canEquip = cur.getMethod("canEquip", ctx);
        canUnequip = cur.getMethod("canUnequip", ctx);
        onEquipFromUse = cur.getMethod("onEquipFromUse", ctx);
        slotCtx = ctx.getConstructor(String.class, LivingEntity.class, int.class, boolean.class, boolean.class);
        getInv = api.getMethod("getCuriosInventory", LivingEntity.class);   // 마지막에 (다 찾았을 때만 bind 끝)
    }

    /** 보이는 Curios 칸 종류들 (정렬 순서대로) — 서버 · 클라 둘 다 (Curios 가 자기 칸 내용을 클라로 보냄) */
    public static List<Row> rows(Player p) {
        List<Row> out = new ArrayList<>();
        if (!loaded()) return out;
        try {
            bind();
            Object h = ((Optional<?>) getInv.invoke(null, p)).orElse(null);
            if (h == null) return out;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) getCurios.invoke(h)).entrySet()) {
                Object handler = e.getValue();
                if (!(Boolean) isVisible.invoke(handler)) continue;
                if (!(getStacks.invoke(handler) instanceof IItemHandlerModifiable stacks) || stacks.getSlots() <= 0) continue;
                String id = String.valueOf(e.getKey());
                if (id.startsWith("zc_")) continue;                                  // ZeroContact 칸은 뺌 (2026-12-20 사용자 "ZeroContact 제거할거야 미리 빼놔")
                Object type = ((Optional<?>) getSlotType.invoke(null, id, p.level())).orElse(null);
                int order = type == null ? 1000 : (Integer) getOrder.invoke(type);
                out.add(new Row(id, stacks, order));
            }
        } catch (Throwable t) {
            LOG.debug("Curios 칸 읽기 실패", t);
            return new ArrayList<>();
        }
        out.sort(Comparator.comparingInt(Row::order).thenComparing(Row::id));
        return out;
    }

    private static Object ctx(String id, Player p, int i) throws Exception { return slotCtx.newInstance(id, p, i, false, true); }

    /** 그 칸에 넣을 수 있는가 (칸 규칙 + 아이템 자기 규칙) */
    private static boolean fits(Row r, int i, Player p, ItemStack s) throws Exception {
        Object c = ctx(r.id(), p, i);
        if (!(Boolean) isStackValid.invoke(null, c, s)) return false;
        Object curio = ((Optional<?>) getCurio.invoke(null, s)).orElse(null);
        return curio == null || (Boolean) canEquip.invoke(curio, c);
    }

    /** 아이템이 자기 우클릭 기능을 가졌는가 (Item.use 를 바꿔 씀) — 그런 아이템은 우클릭 장착을 하지 않음 */
    private static boolean ownUse(Item item) {
        try {
            return item.getClass().getMethod("use", Level.class, Player.class, InteractionHand.class).getDeclaringClass() != Item.class;
        } catch (Throwable t) { return true; }
    }

    /** 우클릭 장착: 맞는 빈 칸(정렬 순서대로 처음)에 1개 넣음 */
    public static void onUse(PlayerInteractEvent.RightClickItem e) {
        if (!loaded()) return;
        Player p = e.getEntity();
        ItemStack s = e.getItemStack();
        if (s.isEmpty() || p.isSpectator() || ownUse(s.getItem())) return;
        try {
            for (Row r : rows(p)) for (int i = 0; i < r.stacks().getSlots(); i++) {
                if (!r.stacks().getStackInSlot(i).isEmpty() || !fits(r, i, p, s)) continue;
                if (!p.level().isClientSide) {
                    ItemStack one = s.split(1);
                    r.stacks().setStackInSlot(i, one);
                    Object curio = ((Optional<?>) getCurio.invoke(null, one)).orElse(null);
                    if (curio != null) onEquipFromUse.invoke(curio, ctx(r.id(), p, i));   // Curios 장착 소리 등 (아이템이 정한 것)
                }
                e.setCancellationResult(InteractionResult.sidedSuccess(p.level().isClientSide));
                e.setCanceled(true);
                return;
            }
        } catch (Throwable t) {
            LOG.debug("장신구 우클릭 장착 실패", t);
        }
    }

    /** 칸에서 빼서 가방 · 주머니로 (서버) — 자리가 없으면 그대로 둠 */
    static void take(ServerPlayer p, String id, int index) {
        try {
            for (Row r : rows(p)) {
                if (!r.id().equals(id) || index < 0 || index >= r.stacks().getSlots()) continue;
                ItemStack s = r.stacks().getStackInSlot(index);
                if (s.isEmpty()) return;
                Object curio = ((Optional<?>) getCurio.invoke(null, s)).orElse(null);
                if (curio != null && !(Boolean) canUnequip.invoke(curio, ctx(id, p, index))) {
                    p.displayClientMessage(Component.translatable("gui.encroach.gear.acc_locked"), true);
                    return;
                }
                boolean grid = Gear.active(p);
                if (grid ? !Gear.stow(p, s, true).isEmpty() : !fitsVanilla(p, s)) {
                    p.displayClientMessage(Component.translatable("gui.encroach.gear.acc_full"), true);
                    return;
                }
                ItemStack moved = s.copy();
                r.stacks().setStackInSlot(index, ItemStack.EMPTY);
                if (grid) Gear.stow(p, moved, false); else p.getInventory().add(moved);
                return;
            }
        } catch (Throwable t) {
            LOG.debug("장신구 빼기 실패", t);
        }
    }

    /** 창작 · 설정 끔(바닐라 인벤토리): 다 들어가는가 */
    private static boolean fitsVanilla(Player p, ItemStack s) {
        var inv = p.getInventory();
        int need = s.getCount();
        for (int i = 0; i < inv.items.size() && need > 0; i++) {
            ItemStack o = inv.items.get(i);
            if (o.isEmpty()) need -= Math.min(need, s.getMaxStackSize());
            else if (ItemStack.isSameItemSameComponents(o, s)) need -= Math.min(need, o.getMaxStackSize() - o.getCount());
        }
        return need <= 0;
    }

    /** 클라 → 서버: 장신구 칸 누름 (빼기) */
    public record Take(String id, int index) implements CustomPacketPayload {
        public static final Type<Take> TYPE = new Type<>(EncroachMod.id("gear_acc_take"));
        public static final StreamCodec<ByteBuf, Take> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(64), Take::id, ByteBufCodecs.VAR_INT, Take::index, Take::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Take m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) take(p, m.id(), m.index()); });
        }
    }
}
