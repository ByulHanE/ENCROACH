package com.example.encroach.compat;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.common.GunDamageSourcePart;
import com.tacz.guns.api.event.common.GunReloadEvent;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.Map;

/**
 * 탄 등급 (12/7 · 2차) — TaCZ 모든 총 · 잠식 총 공통, 같은 구경 탄에 등급 표시만 붙여 어느 총에나 그대로 들어감. 방탄복(ZeroContact 갑옷 수치)과 맞물림:
 *  · 조잡한 탄 (crude): 맨몸 ×1.15 · 방탄복 관통 0% (TaCZ 의 관통 몫까지 막힘) — Create 기계 제작 · 창고/집 상자 · 상인
 *  · 일반탄 (표시 없음): ×1.0 · 총 설정 그대로 — 상자 · 상인(조금 낮은 확률)
 *  · FMJ 탄 (fmj): ×0.92 · 맞을 때마다 50% 확률로 방탄복을 뚫음 — 상자 · 상인(낮은 확률)
 *  · 철갑탄 AP (ap): ×0.85 · 방탄복을 늘 뚫음 — 상자에서만 (아주 드묾)
 *  사용자 요청: 맨몸 피해 조잡한 탄 > 일반탄 > (FMJ) > AP, 방탄복 앞에서는 뒤집힘.
 * 장전: 총을 든 채 Alt (AmmoSelectClient) → 가진 탄 중 이 총 구경의 등급을 고름 → 서버가 남은 탄을 원래 등급으로 돌려주고 재장전 —
 *  재장전을 시작할 때 고른 등급 탄을 인벤토리 같은 구경 탄 칸 중 맨 앞으로 옮겨 TaCZ 가 그것부터 쓰게 하고, 총에 그 등급을 기록.
 */
public final class AmmoGrade {
    private AmmoGrade() {}
    public static final String KEY = "EncroachGrade", GUN_KEY = "EncroachLoaded", PREF_KEY = "EncroachSelect";
    public enum Grade {
        CRUDE("crude", 1.15F, 0F, ChatFormatting.GOLD, 0xFFC8A040), NORMAL("normal", 1.0F, -1F, ChatFormatting.GRAY, 0xFFB8B8B8),
        FMJ("fmj", 0.92F, 0.5F, ChatFormatting.GREEN, 0xFF7CC860), AP("ap", 0.85F, 1F, ChatFormatting.AQUA, 0xFF60C8E8);
        public final String id; public final float dmg, pen; public final ChatFormatting col; public final int argb;
        Grade(String id, float dmg, float pen, ChatFormatting col, int argb) { this.id = id; this.dmg = dmg; this.pen = pen; this.col = col; this.argb = argb; }
        public static Grade of(String s) { for (Grade g : values()) if (g.id.equals(s)) return g; return NORMAL; }
    }
    /** 조잡한 탄 제작 · 전리품 · 상인 구경 */
    /** 모든 TaCZ 탄종 (12/7 · 9차, tools/ammo/ammo_data.py 와 같게) — 40mm 유탄 · RPG · 미사일은 총알이 아니라 제외 */
    public static final String[] PISTOL = {"9mm", "45acp", "762x25", "57x28", "46x30", "22wmr"},
            MAGNUM = {"357mag", "50ae", "500mag", "45_70"},
            RIFLE = {"556x45", "545x39", "762x39", "58x42", "300blk", "68x51fury"},
            SNIPER = {"308", "30_06", "762x54", "792x57", "338", "50bmg"},
            SHOTGUN = {"12g"};
    public static final String[] ALL = java.util.stream.Stream.of(PISTOL, MAGNUM, RIFLE, SNIPER, SHOTGUN).flatMap(java.util.Arrays::stream).toArray(String[]::new);
    public static final String[] CALIBERS = java.util.Arrays.stream(ALL).map(c -> "tacz:" + c).toArray(String[]::new);
    /** 상자 · 상인에서 '#그룹' → 그 그룹 탄종들 (앞쪽이 흔한 탄: 무게 2배) */
    static String[] group(String key) {
        return switch (key) {
            case "#pistol" -> PISTOL; case "#magnum" -> MAGNUM; case "#rifle" -> RIFLE; case "#sniper" -> SNIPER; case "#shotgun" -> SHOTGUN;
            default -> new String[]{key.substring(key.indexOf(':') + 1)};
        };
    }
    /** 큰 탄일수록 상자에서 적게 나옴 */
    static float countScale(String cal) {
        return switch (cal) { case "50bmg" -> 0.25F; case "338" -> 0.4F; case "500mag", "50ae", "45_70" -> 0.5F; case "357mag", "30_06", "762x54", "792x57", "68x51fury" -> 0.7F; default -> 1F; };
    }

    public static void init() {
        if (!ZC) {                                                                                          // ZeroContact 가 없을 때만: 표시 붙인 TaCZ 탄
            NeoForge.EVENT_BUS.addListener(AmmoGrade::onReload);
            NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOW, AmmoGrade::onHurt);
        }
        NeoForge.EVENT_BUS.addListener(AmmoGrade::onTooltip);                                               // 실제 탄 이름 (12/7 · 10차)
        NeoForge.EVENT_BUS.addListener(AmmoGrade::onLoot);
    }

    // ---------------------------------------------------------------- ZeroContact 탄 (12/7 · 3차)
    /** ZeroContact 가 있으면 조잡 · FMJ · AP 탄은 ZeroContact 탄 아이템 (zerocontact:enc_<등급>_<구경>) — Alt 탄 고르기 창 · 방탄복 관통 등급이 ZeroContact 몫 */
    public static final boolean ZC = com.example.encroach.EncroachMod.ZC;
    public static net.minecraft.world.item.Item zcItem(String ammoId, Grade g) {
        if (!ZC || g == Grade.NORMAL) return net.minecraft.world.item.Items.AIR;
        String cal = ammoId.substring(ammoId.indexOf(':') + 1);
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("zerocontact", "enc_" + g.id + "_" + cal));
    }

    // ---------------------------------------------------------------- Alt 창에서 고름 (서버)
    /** 고른 등급으로 바꿈: 남은 탄은 원래 등급으로 돌려주고 총에 '고른 등급' 기록 → 클라가 바로 재장전. 그 등급 탄이 없으면 false */
    public static boolean select(net.minecraft.server.level.ServerPlayer p, String gradeId) {
        ItemStack gun = p.getMainHandItem();
        IGun ig = IGun.getIGunOrNull(gun);
        if (ig == null) return false;
        Grade want = Grade.of(gradeId);
        ResourceLocation ammoId = null; boolean have = false;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            IAmmo a = IAmmo.getIAmmoOrNull(s);
            if (a == null || !a.isAmmoOfGun(gun, s)) continue;
            if (ammoId == null) ammoId = a.getAmmoId(s);
            if (grade(s) == want) { have = true; ammoId = a.getAmmoId(s); }
        }
        if (!have || ammoId == null) return false;
        Grade cur = grade(gun);
        int left = ig.getCurrentAmmoCount(gun);
        if (left > 0 && cur != want && !p.isCreative()) {                                                   // 탄창에 남은 탄을 원래 등급으로 돌려줌
            ItemStack back = make(ammoId.toString(), left, cur);
            if (!p.getInventory().add(back)) p.drop(back, false);
            ig.setCurrentAmmoCount(gun, 0);
        }
        CustomData.update(DataComponents.CUSTOM_DATA, gun, t -> t.putString(PREF_KEY, want.id));
        return true;
    }

    /** 고른 등급 탄을 같은 구경 탄 칸들 중 앞쪽으로 (TaCZ 는 앞 칸부터 씀) */
    private static void sortFor(Player p, ItemStack gun, Grade want) {
        var inv = p.getInventory();
        java.util.List<Integer> slots = new java.util.ArrayList<>(); java.util.List<ItemStack> stacks = new java.util.ArrayList<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i); IAmmo a = IAmmo.getIAmmoOrNull(s);
            if (a != null && a.isAmmoOfGun(gun, s)) { slots.add(i); stacks.add(s); }
        }
        if (slots.size() < 2) return;
        java.util.List<ItemStack> sorted = new java.util.ArrayList<>(stacks);
        sorted.sort(java.util.Comparator.comparingInt(s -> grade(s) == want ? 0 : 1));
        if (sorted.equals(stacks)) return;
        for (int k = 0; k < slots.size(); k++) inv.setItem(slots.get(k), sorted.get(k));
    }

    // ---------------------------------------------------------------- 등급 읽기 · 만들기
    public static Grade grade(ItemStack s) {
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        if (cd == null) return Grade.NORMAL;
        CompoundTag t = cd.copyTag();
        return Grade.of(t.contains(KEY) ? t.getString(KEY) : t.contains(GUN_KEY) ? t.getString(GUN_KEY) : "normal");
    }
    public static ItemStack make(String ammoId, int count, Grade grade) {
        if (ZC && grade != Grade.NORMAL) {
            net.minecraft.world.item.Item it = zcItem(ammoId, grade);
            if (it != net.minecraft.world.item.Items.AIR) return new ItemStack(it, count);
        }
        final Grade g = ZC ? Grade.NORMAL : grade;                                                          // ZeroContact 인데 그 구경에 이 등급이 없음 (12게이지 FMJ) → 일반탄
        ItemStack s = AmmoItemBuilder.create().setId(ResourceLocation.parse(ammoId)).setCount(count).build();
        if (g != Grade.NORMAL) {
            CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putString(KEY, g.id));
        }
        return s;
    }

    // ---------------------------------------------------------------- 장전: 어떤 탄을 넣었나
    private static void onReload(GunReloadEvent e) {
        if (e.getLogicalSide() != LogicalSide.SERVER || !(e.getEntity() instanceof Player p)) return;
        ItemStack gun = e.getGunItemStack();
        if (IGun.getIGunOrNull(gun) == null) return;
        Grade g = null;
        CustomData gcd = gun.get(DataComponents.CUSTOM_DATA);
        String pref = gcd == null ? "" : gcd.copyTag().getString(PREF_KEY);
        if (!pref.isEmpty() && !p.isCreative()) sortFor(p, gun, Grade.of(pref));
        if (p.isCreative()) g = pref.isEmpty() ? Grade.NORMAL : Grade.of(pref);
        else for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            IAmmo a = IAmmo.getIAmmoOrNull(s);
            if (a != null && a.isAmmoOfGun(gun, s)) { g = grade(s); break; }
        }
        if (g == null) return;
        final Grade fg = g;
        CustomData.update(DataComponents.CUSTOM_DATA, gun, t -> { if (fg == Grade.NORMAL) t.remove(GUN_KEY); else t.putString(GUN_KEY, fg.id); });
    }

    // ---------------------------------------------------------------- 맞았을 때: 피해 · 방탄 관통
    private static void onHurt(EntityHurtByGunEvent.Pre e) {
        if (e.getLogicalSide() != LogicalSide.SERVER || e.getAttacker() == null) return;
        ItemStack gun = e.getAttacker().getMainHandItem();
        if (IGun.getIGunOrNull(gun) == null) return;
        Grade g = grade(gun);
        if (g == Grade.NORMAL) return;
        e.setBaseAmount(e.getBaseAmount() * g.dmg);
        DamageSource non = e.getDamageSource(GunDamageSourcePart.NON_ARMOR_PIERCING), ap = e.getDamageSource(GunDamageSourcePart.ARMOR_PIERCING);
        boolean pierce = g.pen >= 1 || (g.pen > 0 && e.getAttacker().getRandom().nextFloat() < g.pen);
        if (pierce && ap != null) e.setDamageSource(GunDamageSourcePart.NON_ARMOR_PIERCING, ap);             // 피해 전부가 방어구 무시
        if (g.pen == 0 && non != null) e.setDamageSource(GunDamageSourcePart.ARMOR_PIERCING, non);         // 조잡한 탄: 관통 몫도 방어구가 막음
    }

    // ---------------------------------------------------------------- 툴팁
    private static void onTooltip(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        IAmmo a = IAmmo.getIAmmoOrNull(s);
        boolean ammo = a != null, gun = !ammo && IGun.getIGunOrNull(s) != null;
        if (!ammo && !gun) return;
        List<Component> t = e.getToolTip();
        int at = Math.min(1, t.size());
        String cal = ammo ? a.getAmmoId(s).getPath() : null;
        boolean taczItem = "tacz".equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace());
        if (ZC) {                                                                                           // ZeroContact: 등급 탄은 이름에 실제 탄이 들어감 → TaCZ 기본(일반) 탄에만
            if (!ammo || !taczItem) return;
            String c = AmmoNames.code(cal, Grade.NORMAL);
            if (c != null) t.add(at, Component.translatable("tooltip.encroach.ammo.real", c, AmmoNames.desc(cal, Grade.NORMAL)).withStyle(ChatFormatting.GRAY));
            return;
        }
        Grade g = grade(s);
        if (gun && g == Grade.NORMAL) return;
        String gid = g.id;
        t.add(at, Component.translatable(gun ? "tooltip.encroach.ammo.loaded" : "tooltip.encroach.ammo.grade", Component.translatable("tooltip.encroach.ammo." + gid)).withStyle(g.col));
        String c = ammo ? AmmoNames.code(cal, g) : null;
        if (c != null) { t.add(at + 1, Component.translatable("tooltip.encroach.ammo.real", c, AmmoNames.desc(cal, g)).withStyle(ChatFormatting.GRAY)); at++; }
        t.add(at + 1, Component.translatable("tooltip.encroach.ammo." + gid + ".desc").withStyle(ChatFormatting.DARK_GRAY));
    }

    // ---------------------------------------------------------------- 전리품 (철갑탄 · 일반탄 · 가끔 조잡한 탄)
    /** 상자 표 → {구경 · 등급 · 개수 · 무게(1000 분의)} — 철갑탄은 아주 드묾 (0.5~1%) */
    private static final Map<String, Object[][]> LOOT = Map.of(
            "encroach:chests/acr_supply", new Object[][]{{"#rifle", Grade.NORMAL, 30, 280}, {"#pistol", Grade.NORMAL, 30, 220}, {"#rifle", Grade.FMJ, 20, 90}, {"#pistol", Grade.FMJ, 24, 70}, {"#sniper", Grade.NORMAL, 10, 40}, {"#rifle", Grade.AP, 10, 8}, {"#sniper", Grade.AP, 6, 4}},
            "encroach:chests/city_government", new Object[][]{{"#pistol", Grade.NORMAL, 24, 200}, {"#shotgun", Grade.NORMAL, 10, 120}, {"#magnum", Grade.NORMAL, 10, 50}, {"#pistol", Grade.FMJ, 16, 50}, {"#pistol", Grade.AP, 8, 5}},
            "encroach:chests/state_shelter", new Object[][]{{"#pistol", Grade.NORMAL, 20, 160}, {"#rifle", Grade.NORMAL, 20, 100}, {"#rifle", Grade.FMJ, 15, 40}, {"#sniper", Grade.FMJ, 8, 15}},
            "encroach:chests/city_warehouse", new Object[][]{{"#shotgun", Grade.CRUDE, 8, 100}, {"#pistol", Grade.CRUDE, 16, 100}, {"#rifle", Grade.CRUDE, 15, 60}, {"#rifle", Grade.NORMAL, 15, 80}, {"#magnum", Grade.CRUDE, 8, 30}, {"#pistol", Grade.FMJ, 12, 20}},
            "encroach:chests/city_house", new Object[][]{{"#shotgun", Grade.NORMAL, 6, 60}, {"#pistol", Grade.CRUDE, 10, 60}, {"#pistol", Grade.NORMAL, 10, 40}, {"#magnum", Grade.NORMAL, 6, 15}},
            "encroach:chests/supply_military", new Object[][]{{"#rifle", Grade.NORMAL, 30, 200}, {"#pistol", Grade.NORMAL, 30, 160}, {"#rifle", Grade.FMJ, 30, 120}, {"#sniper", Grade.NORMAL, 10, 50}, {"#shotgun", Grade.NORMAL, 12, 60}, {"#rifle", Grade.AP, 15, 20}},   // 보급 (12/9 · 63)
            "encroach:chests/supply_special", new Object[][]{{"#rifle", Grade.FMJ, 60, 150}, {"#rifle", Grade.AP, 30, 80}, {"#sniper", Grade.AP, 10, 40}, {"#pistol", Grade.AP, 30, 60}, {"#magnum", Grade.FMJ, 12, 40}},
            "encroach:chests/arche_lab", new Object[][]{{"#rifle", Grade.FMJ, 20, 80}, {"#pistol", Grade.FMJ, 20, 60}, {"#sniper", Grade.FMJ, 10, 30}, {"#rifle", Grade.AP, 10, 10}, {"#pistol", Grade.AP, 10, 6}, {"#sniper", Grade.AP, 5, 4}});

    private static CompoundTag ammoTag(String id, Grade g) {
        CompoundTag t = new CompoundTag(); t.putString("AmmoId", id);
        if (g != Grade.NORMAL) t.putString(KEY, g.id);
        return t;
    }

    private static void onLoot(LootTableLoadEvent e) {
        Object[][] rows = LOOT.get(e.getName().toString());
        if (rows == null) return;
        net.minecraft.world.item.Item ammo = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tacz", "ammo"));
        if (ammo == net.minecraft.world.item.Items.AIR) return;
        var b = net.minecraft.world.level.storage.loot.LootPool.lootPool().name("encroach_ammo")
                .setRolls(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1));
        int sum = 0;
        for (Object[] r : rows) {
            Grade g = (Grade) r[1];
            int n0 = (Integer) r[2], w0 = (Integer) r[3];
            String[] cals = group((String) r[0]);
            int tw = 0; for (int i = 0; i < cals.length; i++) tw += i == 0 ? 2 : 1;                         // 그룹 첫 탄종(흔한 탄)은 무게 2배
            for (int i = 0; i < cals.length; i++) {
                String id = "tacz:" + cals[i];
                int w = Math.max(1, Math.round(w0 * (i == 0 ? 2F : 1F) / tw));
                int n = Math.max(1, Math.round(n0 * countScale(cals[i])));
                net.minecraft.world.item.Item zi = zcItem(id, g);
                net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder<?> it;
                if (zi != net.minecraft.world.item.Items.AIR) it = net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(zi);   // ZeroContact 탄
                else {
                    it = net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(ammo);
                    it.apply(net.minecraft.world.level.storage.loot.functions.SetCustomDataFunction.setCustomData(ammoTag(id, ZC ? Grade.NORMAL : g)));
                }
                it.setWeight(w);
                it.apply(net.minecraft.world.level.storage.loot.functions.SetItemCountFunction.setCount(
                        net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(Math.max(1, n / 2), n)));
                b.add(it); sum += w;
            }
        }
        if (sum < 1000) b.add(net.minecraft.world.level.storage.loot.entries.EmptyLootItem.emptyItem().setWeight(1000 - sum));
        e.getTable().addPool(b.build());
    }

    // ---------------------------------------------------------------- 상인
    /** kind 0 배급소 · 1 고물상 — 일반탄(조금 낮은 확률) · FMJ(낮은 확률) · 조잡한 탄. 철갑탄은 팔지 않음 (상자에서만) */
    public static void offers(List<com.example.encroach.econ.Trades.Offer> l, RandomSource r, int kind) {
        if (r.nextFloat() < 0.4F) { String c = pickCal(r); com.example.encroach.econ.Trades.addStack(l, make("tacz:" + c, Math.max(4, Math.round(15 * countScale(c))), Grade.NORMAL), 7 + r.nextInt(3), false, 2); }
        if (r.nextFloat() < (kind == 1 ? 0.5F : 0.25F)) { String c = pickCal(r); com.example.encroach.econ.Trades.addStack(l, make("tacz:" + c, Math.max(4, Math.round(20 * countScale(c))), Grade.CRUDE), 4 + r.nextInt(3), false, 2); }
        if (kind == 1 && r.nextFloat() < 0.15F) { String c = pickCal(r); com.example.encroach.econ.Trades.addStack(l, make("tacz:" + c, Math.max(3, Math.round(10 * countScale(c))), Grade.FMJ), 13 + r.nextInt(5), false, 1); }
    }
    /** 캐러밴 상인 (12/10 · 76): 철갑탄 1 + 50% 로 저격탄(.308 · .338 · 7.62×54 FMJ) 1 — 기존 탄 등급 그대로, 값 10~30 */
    public static void caravanOffers(List<com.example.encroach.econ.Trades.Offer> l, RandomSource r, float mult) {
        String c = pickCal(r);
        com.example.encroach.econ.Trades.addStack(l, make("tacz:" + c, Math.max(3, Math.round(12 * countScale(c))), Grade.AP), Math.max(1, Math.round((20 + r.nextInt(9)) * mult)), false, 1 + r.nextInt(2));
        if (r.nextBoolean()) {
            String[] snip = {"308", "338", "762x54"};
            String s = snip[r.nextInt(snip.length)];
            com.example.encroach.econ.Trades.addStack(l, make("tacz:" + s, Math.max(3, Math.round(10 * countScale(s))), Grade.FMJ), Math.max(1, Math.round((14 + r.nextInt(7)) * mult)), false, 1 + r.nextInt(2));
        }
    }
    /** 상인 탄종: 흔한 탄(9mm · 5.56 · 12게이지 · 7.62×39 · .45 · .308)이 2배 잘 나옴 */
    static String pickCal(RandomSource r) {
        String[] common = {"9mm", "556x45", "12g", "762x39", "45acp", "308"};
        return r.nextInt(ALL.length + common.length) < common.length ? common[r.nextInt(common.length)] : ALL[r.nextInt(ALL.length)];
    }

}
