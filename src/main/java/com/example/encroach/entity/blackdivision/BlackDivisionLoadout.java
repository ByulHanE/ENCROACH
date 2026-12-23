package com.example.encroach.entity.blackdivision;

import com.encroach.tacgear.gear.BdLoot;
import com.encroach.tacgear.registry.ModItems;
import com.example.encroach.compat.AmmoGrade;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.api.item.gun.FireMode;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

/**
 * 블랙 디비전(웨지 · 경호원) 기본 장비 — 스폰할 때(서버) 엔티티가 한 번 부름: {@code BlackDivisionLoadout.equip(this);}
 * <ul>
 *   <li>주무기: TaCZ <b>HK MP7A1</b> (tacz:hk_mp7a1, 4.6×30) — 사용자 2026-12-20. 연사(AUTO) · 40발(경량 확장 탄창 2단계) · 약실 장전.</li>
 *   <li>보조무기: TaCZ <b>HK MK23</b> (tacz:hk_mk23, .45 ACP) — 사용자 2026-12-20. 단발(SEMI) · 12발 · 약실 장전. 손에 들지 않고 파밍 칸(보조무기)에만 — 몸에는 권총집이 그려짐.</li>
 *   <li>머리 칸: M53A1 방독면 — CS 연기를 막음(TacGear 규칙: 몹은 머리 칸의 방독면만 봄). 그리지는 않음(그림은 장비 층).</li>
 *   <li>파밍용 장비(BdLoot): 헬멧 세트 · M53A1 · LV-119 + 주무기 · 보조무기. 캐리어 안: 4.6×30 40발 ×2 · .45 ACP 12발 ×2(각각 탄창 2개 분량) · CS 1 · 섬광 1.</li>
 *   <li>탄 등급 — 사용자 2026-12-20: <b>경호원 FMJ · 웨지 AP</b>. 주무기 · 보조무기 · 캐리어 예비탄 모두 같은 등급.
 *       총에는 잠식 탄 등급 기록({@link AmmoGrade#GUN_KEY} — 맞힐 때 피해 · 방어구 관통을 바꿈)과
 *       ZeroContact 탄 종류(zerocontact:enc_fmj_46x30 등 — 방탄 등급 계산)를 함께 적음.
 *       예비탄은 {@link AmmoGrade#make} 로 만듦(ZeroContact 가 있으면 enc_fmj/enc_ap 아이템, 없으면 등급 기록을 단 TaCZ 탄).</li>
 * </ul>
 * 바닥에 떨어뜨리지 않음 — 손 · 머리 칸 떨어뜨림 확률 0. 얻는 길은 파밍창뿐.
 */
public final class BlackDivisionLoadout {
    public static final ResourceLocation MP7A1 = ResourceLocation.fromNamespaceAndPath("tacz", "hk_mp7a1");
    /** MP7 기본 탄창 20발 → 경량 확장 탄창 2단계 = 40발(MP7 데이터 extended_mag_ammo_amount [30, 40, 60]) */
    public static final ResourceLocation MAG_40 = ResourceLocation.fromNamespaceAndPath("tacz", "light_extended_mag_2");
    public static final ResourceLocation AMMO_46x30 = ResourceLocation.fromNamespaceAndPath("tacz", "46x30");
    public static final int MAG_SIZE = 40;
    public static final ResourceLocation MK23 = ResourceLocation.fromNamespaceAndPath("tacz", "hk_mk23");
    public static final ResourceLocation AMMO_45ACP = ResourceLocation.fromNamespaceAndPath("tacz", "45acp");
    /** MK23 기본 탄창 12발(확장 탄창은 달지 않음) */
    public static final int MK23_MAG = 12;

    private static final Logger LOG = LoggerFactory.getLogger("encroach/blackdivision");

    private BlackDivisionLoadout() {}

    /** 웨지 = AP, 경호원(그 밖) = FMJ. */
    public static AmmoGrade.Grade gradeFor(Mob mob) {
        return mob instanceof BlackDivisionWedge ? AmmoGrade.Grade.AP : AmmoGrade.Grade.FMJ;
    }

    /** 총에 탄 등급을 적음 — 잠식 기록 + ZeroContact 탄 종류. 이미 같은 등급이면 그대로. */
    public static ItemStack grade(ItemStack gun, AmmoGrade.Grade g, ResourceLocation ammoId) {
        if (gun.isEmpty()) return gun;
        CustomData.update(DataComponents.CUSTOM_DATA, gun, t -> t.putString(AmmoGrade.GUN_KEY, g.id));
        zcVariant(gun, "zerocontact:enc_" + g.id + "_" + ammoId.getPath());
        return gun;
    }

    /** 총에 이미 잠식 탄 등급 기록이 있는지. */
    public static boolean hasGrade(ItemStack gun) {
        CustomData d = gun.get(DataComponents.CUSTOM_DATA);
        return d != null && d.copyTag().contains(AmmoGrade.GUN_KEY);
    }

    private static Boolean zcReady;
    private static Object zcService;
    private static Method zcSetVariant;

    /** ZeroContact AmmoInjector.get().setAmmoVariantInGun(gun, id) — 잠식은 ZeroContact 를 필수로 두지 않아 리플렉션으로 부름. */
    private static void zcVariant(ItemStack gun, String variantId) {
        if (zcReady == null) {
            zcReady = false;
            if (ModList.get() != null && ModList.get().isLoaded("zerocontact")) {
                try {
                    Class<?> inj = Class.forName("net.zerocontact.caliber.AmmoInjector");
                    zcService = inj.getMethod("get").invoke(null);
                    zcSetVariant = zcService.getClass().getMethod("setAmmoVariantInGun", ItemStack.class, String.class);
                    zcReady = true;
                } catch (Throwable e) {
                    LOG.warn("[blackdivision] ZeroContact 탄 종류 연결 실패 — 잠식 탄 등급만 적용: {}", e.toString());
                }
            }
        }
        if (!zcReady) return;
        try {
            zcSetVariant.invoke(zcService, gun, variantId);
        } catch (Throwable e) {
            LOG.warn("[blackdivision] ZeroContact 탄 종류 {} 적용 실패: {}", variantId, e.toString());
        }
    }

    /** MP7A1 — 연사 · 40발 가득 · 약실 장전 · 경량 확장 탄창 2단계. 부착물이 있어 레지스트리 provider 필요. */
    public static ItemStack mp7a1(HolderLookup.Provider provider) {
        return GunItemBuilder.create()
                .setId(MP7A1)
                .setFireMode(FireMode.AUTO)
                .setAmmoCount(MAG_SIZE)
                .setAmmoInBarrel(true)
                .putAttachment(AttachmentType.EXTENDED_MAG, MAG_40)
                .build(provider);
    }

    /** HK MK23 — 단발 · 12발 가득 · 약실 장전 · 부착물 없음. */
    public static ItemStack mk23(HolderLookup.Provider provider) {
        return GunItemBuilder.create()
                .setId(MK23)
                .setFireMode(FireMode.SEMI)
                .setAmmoCount(MK23_MAG)
                .setAmmoInBarrel(true)
                .build(provider);
    }

    /** .45 ACP 탄 n발(등급 없음). */
    public static ItemStack ammo45acp(int rounds) {
        return AmmoItemBuilder.create().setId(AMMO_45ACP).setCount(rounds).build();
    }

    /** 4.6×30 탄 n발(낱발 — TaCZ 는 탄창 아이템이 없음, 등급 없음). */
    public static ItemStack ammo46x30(int rounds) {
        return AmmoItemBuilder.create().setId(AMMO_46x30).setCount(rounds).build();
    }

    /** 등급 탄 n발 — 잠식 AmmoGrade.make. 비면(드문 경우) 등급 없는 TaCZ 탄으로. */
    public static ItemStack gradedAmmo(ResourceLocation ammoId, int rounds, AmmoGrade.Grade g) {
        ItemStack s = AmmoGrade.make(ammoId.toString(), rounds, g);
        if (s == null || s.isEmpty()) s = AmmoItemBuilder.create().setId(ammoId).setCount(rounds).build();
        return s;
    }

    /** 스폰 때 한 번(서버). 이미 든 칸 · 파밍 칸은 덮어쓰지 않음(월드를 다시 불러와도 안전). */
    public static void equip(Mob mob) {
        HolderLookup.Provider provider = mob.level().registryAccess();
        AmmoGrade.Grade g = gradeFor(mob);
        if (mob.getMainHandItem().isEmpty()) mob.setItemSlot(EquipmentSlot.MAINHAND, grade(mp7a1(provider), g, AMMO_46x30));
        else if (!hasGrade(mob.getMainHandItem())) grade(mob.getMainHandItem(), g, AMMO_46x30);   // 등급 넣기 전에 스폰된 개체
        if (mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.GAS_MASK_M53.get()));
        mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        mob.setDropChance(EquipmentSlot.HEAD, 0.0F);
        boolean fresh = !BdLoot.has(mob);
        BdLoot.fillStandard(mob, mob.getMainHandItem(), grade(mk23(provider), g, AMMO_45ACP));   // 보조무기 MK23 — 파밍 칸 4
        if (fresh) {
            BdLoot.addToCarrier(mob, gradedAmmo(AMMO_46x30, MAG_SIZE, g));
            BdLoot.addToCarrier(mob, gradedAmmo(AMMO_46x30, MAG_SIZE, g));
            BdLoot.addToCarrier(mob, gradedAmmo(AMMO_45ACP, MK23_MAG, g));
            BdLoot.addToCarrier(mob, gradedAmmo(AMMO_45ACP, MK23_MAG, g));
            BdLoot.addToCarrier(mob, new ItemStack(ModItems.GRENADE_CS.get()));
            BdLoot.addToCarrier(mob, new ItemStack(ModItems.GRENADE_FLASH.get()));
        }
    }
}
