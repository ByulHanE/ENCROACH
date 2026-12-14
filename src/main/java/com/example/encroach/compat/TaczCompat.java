package com.example.encroach.compat;

import com.example.encroach.EncroachConfig;
import com.example.encroach.core.NoiseEvents;
import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * TaCZ(Timeless & Classics Guns: Zero) 연동. TaCZ 가 설치되어 있을 때만 이 클래스를 불러온다.
 * 총을 쏘면 그 소리를 듣고 주변 감염체가 몰려온다. 소음기를 달면 들리는 거리가 줄어든다.
 */
public final class TaczCompat {
    /** 연사할 때 매 발마다 주변을 찾지 않도록, 쏜 사람마다 5틱에 한 번만 소리를 낸다. */
    private static final Map<UUID, Long> LAST = new WeakHashMap<>();

    /** 모드에 든 TaCZ 애드온 건팩(정화탄 + 정화 소총) — 게임이 시작될 때 TaCZ 가 tacz 폴더로 내보내 불러옴 */
    public static final ResourceLocation PURGE_RIFLE = ResourceLocation.fromNamespaceAndPath("encroach_gun", "purge_rifle");

    public static void init() {
        com.tacz.guns.api.resource.ResourceManager.registerExportResource(com.example.encroach.EncroachMod.class, "/assets/encroach/custom/encroach_gun");
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, SniperRule::onShoot);   // 저격소총: 조준해야 사격 (요구 #253)
        NeoForge.EVENT_BUS.addListener(JamRule::onShoot);                                                   // 철관 카빈 탄 걸림 (요구 #257 · #262)
        NeoForge.EVENT_BUS.addListener(JamRule::onReload);
        NeoForge.EVENT_BUS.addListener(TaczCompat::onShoot);
        NeoForge.EVENT_BUS.addListener(JavelinRule::onFinishReload);                                         // 재블린: 새 관은 앞 덮개 씌움 (요구 #264)
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, JavelinRule::onFire);       // 재블린: TaCZ 탄 대신 유도 미사일 (요구 #263)
        NeoForge.EVENT_BUS.addListener(JavelinRule::onFireSelect);                                           // 재블린: 톱 어택 ↔ 다이렉트
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, IglaRule::onFire);         // 이글라: TaCZ 탄 대신 대공 미사일 (요구 #273)
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, PipeShotgunRule::onFire);   // 사제 파이프 샷건: 쏠수록 닳음 (요구 #278)
        NeoForge.EVENT_BUS.addListener(PipeShotgunRule::onTick);                                              // 다 닳으면 부서짐
        NeoForge.EVENT_BUS.addListener(PipeShotgunRule::onTooltip);                                           // 툴팁: 내구도
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, true, com.tacz.guns.api.event.server.AmmoHitBlockEvent.class, com.example.encroach.impact.BulletImpact::onHit);   // 피탄 효과 · 소리 (요구 #245) — 다른 모드(TaCZ Tweaks 등)가 취소해도 받음
        NeoForge.EVENT_BUS.addListener(TaczCompat::onBulletHit);
        NeoForge.EVENT_BUS.addListener(TaczCompat::onBodyHit);
        NeoForge.EVENT_BUS.addListener(TaczCompat::onVigilShot);                                             // 비질리아 강한 탄 ×1.8 · 방탄 절반 (12/12)
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOW, true, com.tacz.guns.api.event.server.AmmoHitBlockEvent.class, TaczCompat::onVigilImpact);   // 비질리아 곁 4칸 탄착 → 경계 태세
        AmmoGrade.init();                                                                                     // 탄 등급: 조잡한 탄 · 일반탄 · 철갑탄 (12/7)
        AmmoFlight.init();                                                                                    // 탄종 탄도: 실제 탄 속도 · 공기 저항 (12/7)
    }

    /** 정화탄: 감염체에게 두 배 피해, 군체의 어머니에게 맞으면 최종 페이즈 방어를 뚫음 */
    private static void onBulletHit(com.tacz.guns.api.event.common.EntityHurtByGunEvent.Pre e) {
        if (e.getLogicalSide() != LogicalSide.SERVER || !PURGE_RIFLE.equals(e.getGunId())) return;
        net.minecraft.world.entity.Entity hit = e.getHurtEntity();
        if (hit instanceof com.example.encroach.entity.infected.MotherPart mp) hit = mp.getParent();        // 어머니의 머리·꼬리 등 부위
        if (hit == null || !com.example.encroach.core.EncroachEvents.isInfected(hit)) return;
        e.setBaseAmount(e.getBaseAmount() * 2.0F);
        if (hit instanceof com.example.encroach.entity.infected.ColonyMotherEntity m) m.markPurgeHit();
        if (hit.level() instanceof ServerLevel sl) {
            sl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1.0F, 0.15F, 0.2F), 2.0F),
                    hit.getX(), hit.getY() + hit.getBbHeight() * 0.6, hit.getZ(), 25, hit.getBbWidth() * 0.3, hit.getBbHeight() * 0.3, hit.getBbWidth() * 0.3, 0.05);
        }
    }

    /** 비질리아가 쏜 탄 (12/12): 피해 ×1.8 · 방탄을 절반만 인정 (두 발 중 한 발꼴로 방어구 무시) — 겉보기 탄은 보통 탄 그대로 */
    private static void onVigilShot(com.tacz.guns.api.event.common.EntityHurtByGunEvent.Pre e) {
        if (e.getLogicalSide() != LogicalSide.SERVER || !(e.getAttacker() instanceof com.example.encroach.entity.npc.PmcEntity m) || !m.vigil()) return;
        e.setBaseAmount(e.getBaseAmount() * 1.8F);
        net.minecraft.world.damagesource.DamageSource ap = e.getDamageSource(com.tacz.guns.api.event.common.GunDamageSourcePart.ARMOR_PIERCING);
        if (ap != null && m.getRandom().nextBoolean()) e.setDamageSource(com.tacz.guns.api.event.common.GunDamageSourcePart.NON_ARMOR_PIERCING, ap);
    }
    private static void onVigilImpact(com.tacz.guns.api.event.server.AmmoHitBlockEvent e) {
        if (!(e.getLevel() instanceof ServerLevel sl) || e.getAmmo() == null) return;
        com.example.encroach.entity.npc.Vigil.onImpact(sl, e.getHitResult().getLocation(), e.getAmmo().getOwner());
        if (e.getAmmo().getOwner() instanceof net.minecraft.world.entity.player.Player p && sl.getBlockState(e.getHitResult().getBlockPos()).is(com.example.encroach.vigil.VigilBlocks.CAGE.get()))
            com.example.encroach.vigil.VigilMod.hitChain(sl, e.getHitResult().getBlockPos(), p);                // 우리 사슬을 쏨 (3번이면 열림)
    }

    /** 요구 #206 부위 피격: 맞은 순간 총알 위치(헤드샷이면 머리) → 부위를 피해 이벤트에 넘김, 헤드샷 배율은 설정값(머리 체력이 낮으므로 기본 1) */
    private static void onBodyHit(com.tacz.guns.api.event.common.EntityHurtByGunEvent.Pre e) {
        if (e.getLogicalSide() != LogicalSide.SERVER || !(e.getHurtEntity() instanceof LivingEntity le) || !com.example.encroach.body.Body.tracked(le)) return;
        net.minecraft.world.entity.Entity b = e.getBullet();
        com.example.encroach.body.BodyPart p = e.isHeadShot() ? com.example.encroach.body.BodyPart.HEAD
                : b != null ? com.example.encroach.body.BodyHit.zone(le, b.position()) : com.example.encroach.body.BodyPart.THORAX;
        com.example.encroach.body.Body.pend(le, p, com.example.encroach.body.Body.Kind.BULLET);
        if (e.isHeadShot()) e.setHeadshotMultiplier((float) (double) com.example.encroach.BodyConfig.TACZ_HEADSHOT_MUL.get());
    }

    private static void onShoot(GunShootEvent e) {
        if (e.getLogicalSide() != LogicalSide.SERVER) return;
        LivingEntity shooter = e.getShooter();
        if (!(shooter.level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        Long last = LAST.get(shooter.getUUID());
        if (last != null && now - last < 5) return;
        LAST.put(shooter.getUUID(), now);

        boolean sup = suppressed(e.getGunItemStack());
        double radius = com.example.encroach.AiConfig.ENABLED.get()
                ? (sup ? com.example.encroach.AiConfig.N_GUN_SUP.get() : com.example.encroach.AiConfig.N_GUN.get())          // 2-4 B: 총성 48 · 소음기 16
                : (sup ? EncroachConfig.NOISE_RADIUS_SUPPRESSED.get() : EncroachConfig.NOISE_RADIUS.get());
        NoiseEvents.emit(level, shooter.position(), radius, NoiseEvents.Kind.GUNFIRE, shooter);
    }

    /** 총구 부착물(직접 단 것 또는 기본 장착)이 소음기 종류인지 이름으로 판단한다. */
    private static boolean suppressed(ItemStack gun) {
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null) return false;
        return isSilencer(iGun.getAttachmentId(gun, AttachmentType.MUZZLE))
                || isSilencer(iGun.getBuiltInAttachmentId(gun, AttachmentType.MUZZLE));
    }

    private static boolean isSilencer(ResourceLocation id) {
        if (id == null) return false;
        String p = id.getPath();
        return p.contains("silence") || p.contains("suppress");
    }

    /** Q-023 손전등: 레이저 · 전술등 칸(LASER)에 부착물이 있는 총 (직접 단 것 또는 기본 장착) — TaCZ 는 켜고 끄는 상태를 서버에 주지 않으므로 들고 있으면 켜진 것으로 봄 */
    public static boolean hasTacticalLight(ItemStack gun) {
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null) return false;
        return real(iGun.getAttachmentId(gun, AttachmentType.LASER)) || real(iGun.getBuiltInAttachmentId(gun, AttachmentType.LASER));
    }
    private static boolean real(ResourceLocation id) { return id != null && !id.getPath().isEmpty() && !id.getPath().equals("empty"); }

    private TaczCompat() {}
}
