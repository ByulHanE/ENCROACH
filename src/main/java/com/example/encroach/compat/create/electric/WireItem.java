package com.example.encroach.compat.create.electric;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 전선 (12/8) — MISERY 식 배선: ① 기기의 출력 단자(파랑)를 오른쪽 클릭 → ② 벽 · 바닥 · 천장을 눌러 고정점(클립)을 박으며 길을 냄 →
 * ③ 다른 기기의 입력 단자(빨강)를 누르면 연결(전선 1개 씀). 웅크리고 클릭 = 마지막 고정점 취소(없으면 배선 취소).
 * 한 전선 = 출력 하나 ↔ 입력 하나, 최대 길이 32블록 · 고정점 24개. 진행 중 경로는 아이템 데이터(custom_data "elec_route")에.
 */
public class WireItem extends Item {
    public static final double MAX_LEN = 32;
    /** 전신주끼리는 64칸 (12/9 · 56) */
    public static double maxLen(ElecNode src, ElecNode dst) {
        boolean a = src != null && src.owner instanceof DeviceBE d && d.kind == DeviceBlock.Kind.UTILITY_POLE;
        boolean b = dst == null || (dst.owner instanceof DeviceBE e && e.kind == DeviceBlock.Kind.UTILITY_POLE);
        return a && b ? 64 : MAX_LEN;
    }
    public static final int MAX_PTS = 24;
    public WireItem(Properties p) { super(p); }

    public record Route(BlockPos from, int port, List<Vec3> pts) {}
    public record Hit(boolean out, int index, Vec3 pos) {}

    // ---------------------------------------------------------------- 경로 데이터
    public static Route route(ItemStack s) {
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        if (cd == null) return null;
        CompoundTag t = cd.copyTag();
        if (!t.contains("elec_route")) return null;
        CompoundTag r = t.getCompound("elec_route");
        List<Vec3> pts = new ArrayList<>();
        for (Tag e : r.getList("pts", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) e; pts.add(new Vec3(c.getDouble("x"), c.getDouble("y"), c.getDouble("z"))); }
        return new Route(BlockPos.of(r.getLong("from")), r.getInt("port"), pts);
    }
    static void setRoute(ItemStack s, Route r) {
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        CompoundTag t = cd == null ? new CompoundTag() : cd.copyTag();
        if (r == null) t.remove("elec_route");
        else {
            CompoundTag c = new CompoundTag();
            c.putLong("from", r.from().asLong()); c.putInt("port", r.port());
            ListTag l = new ListTag();
            for (Vec3 p : r.pts()) { CompoundTag q = new CompoundTag(); q.putDouble("x", p.x); q.putDouble("y", p.y); q.putDouble("z", p.z); l.add(q); }
            c.put("pts", l);
            t.put("elec_route", c);
        }
        if (t.isEmpty()) s.remove(DataComponents.CUSTOM_DATA); else s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
    }

    /** 클릭한 곳에서 가장 가까운 단자 (wantOut: true 출력만 · false 입력만 · null 둘 다) */
    public static Hit nearestPort(ElecNode n, Direction face, Vec3 loc, Boolean wantOut) {
        Hit best = null; double bd = 1e9;
        for (int k = 0; k < 2; k++) {
            boolean out = k == 1;
            if (wantOut != null && wantOut != out) continue;
            int cnt = out ? n.spec.outs() : n.spec.ins();
            for (int i = 0; i < cnt; i++) {
                Spec.Port p = out ? n.spec.outPort(i) : n.spec.inPort(i);
                Vec3 w = p.world(n.owner.pos(), n.owner.facing());
                double d = w.distanceTo(loc) + (p.worldFace(n.owner.facing()) == face ? 0 : 0.35);
                if (d < bd) { bd = d; best = new Hit(out, i, w); }
            }
        }
        return bd < 0.9 ? best : null;
    }

    // ---------------------------------------------------------------- 클릭
    @Override
    public InteractionResult useOn(UseOnContext c) {
        Level l = c.getLevel(); Player p = c.getPlayer(); ItemStack st = c.getItemInHand();
        if (p == null) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS;
        Route r = route(st);
        if (p.isShiftKeyDown()) { undo(l, p, st, r); return InteractionResult.SUCCESS; }
        ElecNode n = Electric.nodeAt(l, c.getClickedPos());
        if (r == null) {                                                                       // ① 시작: 출력 단자
            Hit h = n == null ? null : nearestPort(n, c.getClickedFace(), c.getClickLocation(), true);
            if (h == null) { say(p, "message.encroach.elec.need_out"); return InteractionResult.FAIL; }
            if (!n.outFree(h.index())) { say(p, "message.encroach.elec.busy"); return InteractionResult.FAIL; }
            setRoute(st, new Route(c.getClickedPos().immutable(), h.index(), new ArrayList<>()));
            l.playSound(null, c.getClickedPos(), SoundEvents.TRIPWIRE_ATTACH, SoundSource.PLAYERS, 0.6F, 1.4F);
            say(p, "message.encroach.elec.start");
            return InteractionResult.SUCCESS;
        }
        ElecNode src = Electric.nodeAt(l, r.from());
        if (src == null || !src.outFree(r.port())) { setRoute(st, null); say(p, "message.encroach.elec.lost"); return InteractionResult.FAIL; }
        Vec3 a = src.portPos(true, r.port());
        Hit in = n == null || n == src ? null : nearestPort(n, c.getClickedFace(), c.getClickLocation(), false);
        if (in != null) {                                                                      // ③ 끝: 입력 단자
            if (!n.inFree(in.index())) { say(p, "message.encroach.elec.busy"); return InteractionResult.FAIL; }
            double len = Cable.length(a, r.pts(), in.pos()), max = maxLen(src, n);
            if (len > max) { p.displayClientMessage(Component.translatable("message.encroach.elec.too_long", String.format("%.1f", len), (int) max).withStyle(ChatFormatting.RED), true); return InteractionResult.FAIL; }
            src.out[r.port()] = new Cable(c.getClickedPos().immutable(), in.index(), List.copyOf(r.pts()));
            n.inFrom[in.index()] = r.from(); n.inPort[in.index()] = r.port();
            src.owner.changed(); n.owner.changed();
            if (!p.getAbilities().instabuild) st.shrink(1);
            setRoute(st, null);
            l.playSound(null, c.getClickedPos(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.8F, 1.2F);
            p.displayClientMessage(Component.translatable("message.encroach.elec.connected", String.format("%.1f", len)).withStyle(ChatFormatting.GREEN), true);
            return InteractionResult.SUCCESS;
        }
        if (n != null) { say(p, n == src ? "message.encroach.elec.same" : "message.encroach.elec.need_in"); return InteractionResult.FAIL; }
        // ② 고정점: 누른 면에서 살짝 띄워 박음
        if (r.pts().size() >= MAX_PTS) { say(p, "message.encroach.elec.max_pts"); return InteractionResult.FAIL; }
        Vec3 pt = c.getClickLocation().add(Vec3.atLowerCornerOf(c.getClickedFace().getNormal()).scale(0.035));
        List<Vec3> pts = new ArrayList<>(r.pts()); pts.add(pt);
        double len = Cable.length(a, pts, null), max = maxLen(src, null);
        if (len > max) { p.displayClientMessage(Component.translatable("message.encroach.elec.too_long", String.format("%.1f", len), (int) max).withStyle(ChatFormatting.RED), true); return InteractionResult.FAIL; }
        setRoute(st, new Route(r.from(), r.port(), pts));
        l.playSound(null, c.getClickedPos(), SoundEvents.CHAIN_HIT, SoundSource.PLAYERS, 0.5F, 1.6F);
        p.displayClientMessage(Component.translatable("message.encroach.elec.point", pts.size(), MAX_PTS, String.format("%.1f", len), (int) max).withStyle(ChatFormatting.YELLOW), true);
        return InteractionResult.SUCCESS;
    }
    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack st = p.getItemInHand(h);
        if (p.isShiftKeyDown() && route(st) != null) {
            if (!l.isClientSide) undo(l, p, st, route(st));
            return InteractionResultHolder.sidedSuccess(st, l.isClientSide);
        }
        return InteractionResultHolder.pass(st);
    }
    private static void undo(Level l, Player p, ItemStack st, Route r) {
        if (r == null) return;
        if (r.pts().isEmpty()) { setRoute(st, null); say(p, "message.encroach.elec.cancel"); return; }
        List<Vec3> pts = new ArrayList<>(r.pts()); pts.remove(pts.size() - 1);
        setRoute(st, new Route(r.from(), r.port(), pts));
        p.displayClientMessage(Component.translatable("message.encroach.elec.undo", pts.size(), MAX_PTS).withStyle(ChatFormatting.GRAY), true);
    }
    private static void say(Player p, String key) { p.displayClientMessage(Component.translatable(key), true); }

    @Override public boolean isFoil(ItemStack s) { return route(s) != null; }
    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> tip, TooltipFlag f) {
        for (int i = 0; i < 3; i++) tip.add(Component.translatable("tooltip.encroach.wire." + i).withStyle(ChatFormatting.GRAY));
        if (route(s) != null) tip.add(Component.translatable("tooltip.encroach.wire.routing", route(s).pts().size()).withStyle(ChatFormatting.YELLOW));
    }
}
