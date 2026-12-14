package com.example.encroach.core;

import com.example.encroach.EncroachConfig;
import com.example.encroach.effect.MyceliumEffect;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** 잠식도 점수와 균사 침투(감염 → 죽으면 되살아남)를 처리한다. */
public final class EncroachEvents {
    public static void init() {
        NeoForge.EVENT_BUS.addListener(EncroachEvents::onServerTick);
        NeoForge.EVENT_BUS.addListener(EncroachEvents::onDamaged);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, EncroachEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(EncroachEvents::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(EncroachEvents::onEntityTick);
        NeoForge.EVENT_BUS.addListener(EncroachEvents::onDrops);
        NeoForge.EVENT_BUS.addListener(EncroachEvents::onChangeTarget);
        NeoForge.EVENT_BUS.addListener(EncroachEvents::onJoinLevel);
        NeoForge.EVENT_BUS.addListener(EncroachEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(EncroachEvents::onRespawn);
    }

    /** 인젝터 후유증(지연 효과)을 때맞춰 걸어 줌 */
    private static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p && p.tickCount % 10 == 0)
            com.example.encroach.item.InjectorItem.tickLater(p);
    }

    /** 죽으면 남은 후유증은 사라짐 */
    private static void onRespawn(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p && !e.isEndConquered())
            com.example.encroach.item.InjectorItem.clearLater(p);
    }

    /** 자연 스폰은 잠식 단계가 모자라면 막는다(생성 알, 명령어, 되살아남은 그대로 허용). */
    private static void onFinalizeSpawn(FinalizeSpawnEvent e) {
        if (e.getSpawnType() != MobSpawnType.NATURAL && e.getSpawnType() != MobSpawnType.CHUNK_GENERATION) return;
        int need = PhaseGate.requiredPhase(e.getEntity().getType());
        if (need <= 0) return;
        MinecraftServer server = e.getLevel().getLevel().getServer();
        if (EncroachData.get(server).phase() < need) e.setSpawnCancelled(true);
    }

    /** 감염체는 5초마다 확률적으로 발밑 땅을 감염시킨다. */
    private static void onEntityTick(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e) {
        Entity ent = e.getEntity();
        if (!(ent.level() instanceof ServerLevel level) || ent.tickCount % 100 != 0 || !isInfected(ent) || !ent.onGround()) return;
        if (EncroachData.get(level.getServer()).phase() < EncroachConfig.MOB_SEED_MIN_PHASE.get()) return;
        if (ent.getRandom().nextDouble() >= EncroachConfig.MOB_SEED_CHANCE.get()) return;
        com.example.encroach.block.Infestation.seed(level, ent.blockPosition().below(), 0, ent.getRandom());
    }

    private static void onServerTick(ServerTickEvent.Post e) {
        com.example.encroach.casino.Casino.tick(e.getServer());                       // ㈜임도혁 단말기 회차·로또
        EncroachData.get(e.getServer()).tick();
        NestSpawner.tick(e.getServer());
        com.example.encroach.entity.npc.PmcSpawns.tick(e.getServer());
        com.example.encroach.entity.npc.StateSpawns.tick(e.getServer());
        com.example.encroach.entity.npc.Gang.tick(e.getServer());                    // 갱단 약탈조 (12/11)
        com.example.encroach.entity.npc.Vigil.tick(e.getServer());                   // 비질리아 밤의 매복 무리 (12/12)
        if (e.getServer().getTickCount() % 20 == 7)
            for (net.minecraft.server.level.ServerPlayer p : e.getServer().getPlayerList().getPlayers()) com.example.encroach.quest.QuestData.tick(p);
    }

    /** 감염체에게 실제로 피해를 입으면 확률적으로 균사 침투가 한 단계 쌓인다. */
    private static void onDamaged(LivingDamageEvent.Post e) {
        LivingEntity victim = e.getEntity();
        if (victim.level().isClientSide || e.getNewDamage() <= 0) return;
        Entity src = e.getSource().getEntity();
        if (src == null || !isInfected(src) || isInfected(victim)) return;
        // 플레이어는 맞을 때마다 확률적으로 감염(기본 25%), 그 밖의 생물은 항상 감염
        double chance = victim instanceof Player ? EncroachConfig.INFECTION_CHANCE_PLAYER.get() : EncroachConfig.INFECTION_CHANCE_MOB.get();
        if (victim.getRandom().nextDouble() < chance) MyceliumEffect.stack(victim);
    }

    private static void onDeath(LivingDeathEvent e) {
        if (e.isCanceled()) return;
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) return;
        MinecraftServer server = level.getServer();
        EncroachData data = EncroachData.get(server);
        Entity killer = e.getSource().getEntity();
        if (killer instanceof net.minecraft.server.level.ServerPlayer sp) com.example.encroach.quest.QuestData.onKill(sp, dead);   // 의뢰 진행
        com.example.encroach.entity.infected.land.CorpseGluttonEntity.onDeathNearby(level, dead);                                  // 탐식자가 고개를 홱

        if (isInfected(dead)) {
            if (killer instanceof Player) data.addPoints(server, -EncroachConfig.POINTS_LOST_KILLED.get());
            infectedCorpse(level, dead);                                                            // 감염체도 시체를 남김 (탐식자는 모든 시체를 먹음)
            return;
        }
        if (killer != null && isInfected(killer)) data.addPoints(server, EncroachConfig.POINTS_KILL.get());

        boolean rained = !MyceliumEffect.isTerminal(dead) && com.example.encroach.entity.infected.SporeDrifterEntity.rainedOn(level, dead.position())
                && dead.getRandom().nextDouble() < com.example.encroach.SporeDrifterConfig.RAIN_REBIRTH.get();   // 마나낭갈 포자 비를 맞은 땅에서 죽음
        if ((MyceliumEffect.isTerminal(dead) || rained) && reanimate(level, dead)) {
            data.addPoints(server, EncroachConfig.POINTS_INFECT.get());
            return;
        }
        // 죽은 몹은 일정 확률로 시체 오브젝트를 남김 (군체의 어머니 근처면 반드시) → 어머니가 재탄생시킬 수 있음
        if (dead instanceof net.minecraft.world.entity.Mob && !(dead instanceof net.minecraft.world.entity.boss.wither.WitherBoss)
                && !(dead instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon) && !dead.isInWater()) {
            boolean nearMother = com.example.encroach.entity.infected.ColonyMotherEntity.near(level, dead.position(), 32.0);
            if (nearMother || dead.getRandom().nextFloat() < CORPSE_CHANCE) com.example.encroach.entity.infected.CorpseEntity.spawnFrom(level, dead);
        }
    }

    /** 감염체 시체: 스스로 시체를 남기는 몹(탐식자·담즙 짐꾼·거북·연어)과 보스·부속물은 빼고 확률로 */
    private static void infectedCorpse(ServerLevel level, LivingEntity dead) {
        if (!(dead instanceof net.minecraft.world.entity.Mob) || dead.isInWater() || dead.isMultipartEntity() || dead.getMaxHealth() >= 200) return;
        EntityType<?> t = dead.getType();
        if (t == com.example.encroach.entity.ModEntities.CORPSE_GLUTTON.get() || t == com.example.encroach.entity.ModEntities.BILE_PORTER.get()
                || t == com.example.encroach.entity.ModEntities.ROTMINE_TURTLE.get() || t == com.example.encroach.entity.ModEntities.GUTTED_SALMON.get()
                || t == com.example.encroach.entity.ModEntities.ENCROACH_TUMOR.get() || t == com.example.encroach.entity.ModEntities.FLESH_CHUNK.get()) return;
        if (dead.getRandom().nextDouble() < com.example.encroach.GluttonConfig.INFECTED_CORPSE.get()) com.example.encroach.entity.infected.CorpseEntity.spawnFrom(level, dead);
    }

    /** 표(Reanimation)에 등록된 감염체로 그 자리에서 되살린다. 표에 없으면 false. */
    public static boolean reanimate(ServerLevel level, LivingEntity dead) {
        EntityType<? extends Mob> type = HostTakeover.into(dead);           // 기생체에 먹힌 숙주는 그 기생체가 정한 감염체로
        if (type == null) type = Reanimation.target(dead.getType());
        if (type == null) return false;
        Mob mob = type.create(level);
        if (mob == null) return false;
        mob.moveTo(dead.getX(), dead.getY(), dead.getZ(), dead.getYRot(), dead.getXRot());
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.CONVERSION, null);
        if (dead instanceof Player p) {
            mob.setCustomName(Component.translatable("entity.encroach.reanimated_name", p.getDisplayName()));
            mob.setPersistenceRequired();
        } else if (dead.hasCustomName()) {
            mob.setCustomName(dead.getCustomName());
        }
        level.addFreshEntity(mob);
        com.example.encroach.block.Infestation.seed(level, dead.blockPosition().below(), 2, level.random);   // 되살아난 자리에 감염이 핀다
        return true;
    }

    /** 정화탄 재료 드롭: 비명자 → 울음주머니(반드시 1), 응집체 → 심장(60%) */
    private static void onDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) {
        LivingEntity d = e.getEntity();
        if (d instanceof com.example.encroach.entity.npc.PmcEntity) { e.getDrops().clear(); e.setCanceled(true); return; }   // NPC: 아직은 아무것도 안 떨굼
        net.minecraft.world.item.ItemStack st = null;
        if (d.getType() == com.example.encroach.entity.ModEntities.SCREAMER.get()) st = new net.minecraft.world.item.ItemStack(com.example.encroach.item.ModItems.SCREAMER_VOCAL_SAC.get());
        else if (d.getType() == com.example.encroach.entity.ModEntities.FLESH_AMALGAM.get() && d.getRandom().nextFloat() < 0.6F)
            st = new net.minecraft.world.item.ItemStack(com.example.encroach.item.ModItems.AMALGAM_HEART.get());
        if (st != null) e.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(d.level(), d.getX(), d.getY() + 0.5, d.getZ(), st));
    }

    /** 죽은 몹이 시체를 남길 확률 */
    public static final float CORPSE_CHANCE = 0.35F;

    public static boolean isInfected(Entity e) {
        return e.getType().is(ModTags.INFECTED);
    }

    private EncroachEvents() {}

    /** 철골렘·주민 쪽은 국가 세력(경찰·방역군·시민)을 공격하지 않음 */
    private static void onChangeTarget(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent e) {
        if (e.getNewAboutToBeSetTarget() instanceof com.example.encroach.entity.npc.PmcEntity p
                && p.role.faction == com.example.encroach.entity.npc.PmcEntity.Faction.STATE
                && e.getEntity() instanceof net.minecraft.world.entity.animal.IronGolem) e.setCanceled(true);
    }

    /**
     * 해저 유적 감염: 엘더 가디언은 잠식 4단계부터 바다 보스 '심연의 장로'로 바뀜 (가디언은 그대로 둠).
     * 한 마리마다 한 번만 판정 (단계가 모자라면 판정하지 않고 다음에 다시 봄)
     */
    private static void onJoinLevel(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof ServerLevel sl)) return;
        Entity ent = e.getEntity();
        if (ent.getType() != net.minecraft.world.entity.EntityType.ELDER_GUARDIAN) return;
        if (ent.getPersistentData().getBoolean("encroach_checked")) return;
        if (EncroachData.get(sl.getServer()).phase() < 4) return;
        ent.getPersistentData().putBoolean("encroach_checked", true);
        e.setCanceled(true);
        double x = ent.getX(), y = ent.getY(), z = ent.getZ(); float yr = ent.getYRot();
        sl.getServer().execute(() -> {                                   // 엔티티를 들이는 중에는 새로 넣지 않고 다음 틱에
            var m = com.example.encroach.entity.ModEntities.ABYSSAL_ELDER.get().create(sl);
            if (m == null) return;
            m.moveTo(x, y, z, yr, 0);
            m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.CONVERSION, null);
            sl.addFreshEntity(m);
        });
    }
}
