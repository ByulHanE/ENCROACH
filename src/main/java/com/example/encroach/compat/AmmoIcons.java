package com.example.encroach.compat;

import com.example.encroach.EncroachMod;
import com.tacz.guns.api.item.IAmmo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * 잠식 탄 그림 (12/7 · 7차) — ZeroContact 느낌으로 새로 그린 16×16 그림 (tools/ammo_icons/draw_icons.py).
 * 모든 TaCZ 탄종(23) × 4 등급 = models/item/ammo/<등급>_<구경>.json. ZeroContact 가 없어도 씀:
 *  TaCZ 탄(tacz:ammo)은 인벤토리 · 원형 창 같은 GUI 칸에서만 이 그림으로 바꿔 그림 (AmmoIconMixin), 손 · 바닥에서는 TaCZ 3D 모델 그대로.
 *  ZeroContact 잠식 탄(zerocontact:enc_*)은 모델 JSON 이 바로 이 그림을 가리킴.
 */
public final class AmmoIcons {
    private AmmoIcons() {}
    static final String[] CALS = AmmoGrade.ALL;

    static ModelResourceLocation mrl(String grade, String cal) { return ModelResourceLocation.standalone(EncroachMod.id("item/ammo/" + grade + "_" + cal)); }

    public static void register(Consumer<ModelResourceLocation> reg) {
        for (String c : CALS) for (AmmoGrade.Grade g : AmmoGrade.Grade.values()) reg.accept(mrl(g.id, c));
    }

    /** GUI 칸에 그릴 잠식 그림 (없으면 null → TaCZ 원래 그림) */
    public static BakedModel model(ItemStack stack) {
        IAmmo a = IAmmo.getIAmmoOrNull(stack);
        if (a == null) return null;
        ResourceLocation id = a.getAmmoId(stack);
        if (!"tacz".equals(id.getNamespace())) return null;
        String cal = id.getPath();
        boolean ok = false; for (String c : CALS) if (c.equals(cal)) { ok = true; break; }
        if (!ok) return null;
        AmmoGrade.Grade g = AmmoGrade.ZC ? AmmoGrade.Grade.NORMAL : AmmoGrade.grade(stack);
        var mm = Minecraft.getInstance().getModelManager();
        BakedModel m = mm.getModel(mrl(g.id, cal));
        return m == mm.getMissingModel() ? null : m;
    }
}
