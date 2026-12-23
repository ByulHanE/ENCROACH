package com.example.encroach.compat;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

/**
 * LesRaisins Tactical Equipements(lrtactical) 연동 — 투척물(M67·RGN·섬광·연막)과 의약품을 ACR 대원이 실제로 씀.
 * 아이템은 TaCZ 처럼 '바탕 아이템 + id' 구조: lrtactical:throwable / lrtactical:consumable 에 setId(stack, id).
 *  - 던지기: 아이템의 투척물 정보(ThrowableIndex).createEntity(stack, 던지는 대원) → 위치·속도를 우리가 정해 월드에 추가
 *  - 의약품: stack.finishUsingItem(level, 대원) — 회복량·효과·해제 효과를 모드가 그대로 적용
 * 클래스를 직접 부르지 않고 리플렉션만 쓰므로 모드가 없으면 false/빈 값만 돌려줌.
 */
public final class LrPmc {
    public static final String M67 = "m67", RGN = "rgn", FLASH = "flash_grenade", SMOKE = "smoke_grenade";
    /** 잠식 의료품 (요구 #304) — 네임스페이스 포함 id */
    public static final String BANDAGE = "encroach_gun:aseptic_bandage", ARMY_BANDAGE = "encroach_gun:army_bandage", TOURNIQUET = "encroach_gun:tourniquet",
            HEMOSTATIC = "encroach_gun:hemostatic", SPLINT = "encroach_gun:splint", ALU_SPLINT = "encroach_gun:alu_splint";
    public static final String AI2 = "ai2", CAR = "carfak", BLOOD = "blood_pack", AMOX = "amoxycillin", IBU = "ibuprofen", BALM = "goldenstar", VASELINE = "vaseline";
    private static Boolean loaded;
    private static Holder<MobEffect> blind;

    public static boolean loaded() {
        if (loaded == null) loaded = ModList.get().isLoaded("lrtactical");
        return loaded;
    }

    private static ItemStack make(String base, String id) {
        if (!loaded()) return ItemStack.EMPTY;
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("lrtactical", base));
        if (it == Items.AIR) return ItemStack.EMPTY;
        ItemStack s = new ItemStack(it);
        try {
            Method m = it.getClass().getMethod("setId", ItemStack.class, ResourceLocation.class);
            m.invoke(it, s, id.contains(":") ? ResourceLocation.parse(id) : ResourceLocation.fromNamespaceAndPath("lrtactical", id));
        } catch (Throwable t) { return ItemStack.EMPTY; }
        return s;
    }

    public static ItemStack throwable(String id) { return make("throwable", id); }
    public static ItemStack consumable(String id) { return make("consumable", id); }

    /**
     * 투척: from 에서 to 를 향해 포물선으로 (lob = 높이 띄움 정도, 0.3 낮게 ~ 0.9 높게). 성공하면 true.
     * 중력은 투척물 엔티티가 쓰는 값(getDefaultGravity)으로 계산.
     */
    public static boolean throwAt(LivingEntity thrower, ItemStack stack, Vec3 from, Vec3 to, double lob) {
        if (stack.isEmpty()) return false;
        try {
            Item it = stack.getItem();
            Optional<?> idx = (Optional<?>) it.getClass().getMethod("getThrowableIndex", ItemStack.class).invoke(it, stack);
            if (idx.isEmpty()) return false;
            Object index = idx.get();
            Entity ent = (Entity) index.getClass().getMethod("createEntity", ItemStack.class, LivingEntity.class).invoke(index, stack, thrower);
            if (ent == null) return false;
            double g = 0.05;
            try { g = (double) ent.getClass().getMethod("getDefaultGravity").invoke(ent); } catch (Throwable ignored) {}
            Vec3 v = solve(from, to, g, lob);
            ent.setPos(from.x, from.y, from.z);
            ent.setDeltaMovement(v);
            thrower.level().addFreshEntity(ent);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 공기 저항 약간(0.99/틱)을 감안한 포물선 초속: 비행 시간을 거리·lob 으로 정하고 역산 */
    static Vec3 solve(Vec3 a, Vec3 b, double g, double lob) {
        Vec3 d = b.subtract(a);
        double h = Math.sqrt(d.x * d.x + d.z * d.z);
        double t = Math.max(8.0, h * (1.1 + lob * 1.6));                 // 틱
        double drag = 1.0 / Math.pow(0.99, t * 0.5);
        double vx = d.x / t * drag, vz = d.z / t * drag;
        double vy = (d.y + 0.5 * g * t * t) / t * drag;
        return new Vec3(vx, vy, vz);
    }

    /** 의약품 사용 완료 처리 (회복·효과·해제를 lrtactical 이 적용) */
    /** lrtactical 의약품(consumable)이면 "lrtactical:<의약품 id>", 아니면 null — 부위 치료 표(Medical) 키 */
    public static String consumableId(ItemStack st) {
        if (!loaded() || st.isEmpty()) return null;
        Item it = st.getItem();
        ResourceLocation k = BuiltInRegistries.ITEM.getKey(it);
        if (!k.getNamespace().equals("lrtactical") || !k.getPath().equals("consumable")) return null;
        try {
            Object r = it.getClass().getMethod("getId", ItemStack.class).invoke(it, st);
            if (r instanceof Optional<?> o) r = o.orElse(null);
            if (r instanceof ResourceLocation rl) return rl.toString();
            if (r != null) return r.toString().contains(":") ? r.toString() : "lrtactical:" + r;
        } catch (Throwable ignored) {}
        var cd = st.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);              // 메서드 이름이 다르면 데이터에서 id 찾기
        if (cd != null) {
            var t = cd.copyTag();
            for (String key : t.getAllKeys()) {
                String v = t.getString(key);
                if (v.startsWith("lrtactical:") || v.startsWith("encroach_gun:")) return v;
            }
        }
        return null;
    }

    public static boolean consume(LivingEntity user, String id) {
        ItemStack s = consumable(id);
        if (s.isEmpty()) return false;
        try { s.finishUsingItem(user.level(), user); return true; } catch (Throwable t) { return false; }
    }

    /** 섬광탄에 눈이 먼 상태(lrtactical:blinded) */
    public static boolean blinded(LivingEntity e) {
        if (!loaded()) return false;
        if (blind == null) blind = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceKey.create(Registries.MOB_EFFECT,
                ResourceLocation.fromNamespaceAndPath("lrtactical", "blinded"))).orElse(null);
        return blind != null && e.hasEffect(blind);
    }

    /** 근처에서 연기를 뿜는(땅에 멈춘) 연막탄 */
    public static Entity smokeNear(LivingEntity e, double r) {
        if (!loaded()) return null;
        List<Entity> l = e.level().getEntities(e, e.getBoundingBox().inflate(r), x -> isSmoke(x) && x.getDeltaMovement().lengthSqr() < 0.01);
        return l.isEmpty() ? null : l.get(0);
    }

    public static boolean isSmoke(Entity x) {
        ResourceLocation k = BuiltInRegistries.ENTITY_TYPE.getKey(x.getType());
        return k.getNamespace().equals("lrtactical") && k.getPath().contains("smoke");
    }

    /** 두 점 사이 시야가 연막에 가려졌나 (연막 중심에서 4.5칸 안을 지나면 가림) */
    public static boolean smokeBlocks(LivingEntity looker, Vec3 a, Vec3 b) {
        if (!loaded()) return false;
        for (Entity s : looker.level().getEntities(looker, looker.getBoundingBox().inflate(48), x -> isSmoke(x) && x.tickCount > 30)) {
            Vec3 c = s.position().add(0, 1.2, 0);
            Vec3 ab = b.subtract(a); double len2 = ab.lengthSqr();
            double t = len2 < 1e-6 ? 0 : Math.max(0, Math.min(1, c.subtract(a).dot(ab) / len2));
            if (a.add(ab.scale(t)).distanceToSqr(c) < 4.5 * 4.5) return true;
        }
        return false;
    }

    private LrPmc() {}
}
