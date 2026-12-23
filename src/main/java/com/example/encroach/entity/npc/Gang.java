package com.example.encroach.entity.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.EncroachData;
import com.example.encroach.core.EncroachEvents;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.CorpseEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * 갱단 '잿빛 이빨' (12/11, 3단계 AI) — 겉모습 · 무기 · 판단 · 등장. 기획표: tools/mobdocs/gangs/잿빛이빨_기획표.md
 *  - 한 사람이 총(철관 카빈 PK-9 · 사제 파이프 샷건)이나 근접무기(LR 근접무기) 중 하나만 듦. 미끼는 커터칼을 숨기고 있다 싸움이 나면 꺼냄
 *  - 우두머리 중심: 졸개는 우두머리 둘레 12칸 안. 우두머리가 쓰러지면 사기 −50 → 대부분 흩어져 도망 (NpcMind)
 *  - 플레이어: 숫자가 2배 이상이거나 다친 사람이면 덮침. 비슷하면 거리를 두고 위협(총 흔들기 · 공중 사격 · 대사)만 — 먼저 맞거나 너무 다가오면 덮침
 *  - 투박한 전투: 엄폐 없이 허리 높이 난사(정조준 안 함), 교대 엄호 없음. 근접조는 고함치며 달려들어 무기별 동작(내려치기 · 휘두르기 · 찌르기 · 두 손)으로 침
 *  - 욕심: 탐욕 높은 놈은 싸움 중에도 시체를 뒤지러 감 (빈틈). 항복은 안 하고 흩어져 도망 — 사기가 돌아오면 거점(스폰 자리)으로
 *  - 국가 세력 · ACR · 감염체와 모두 적대, 시민은 겁만 줌. 쓰러뜨리면 국가 평판 +4, 아무것도 떨구지 않음
 */
public final class Gang {
    private Gang() {}

    // ================================================================== 무기
    /** 근접무기: id → {피해, 재사용 대기(틱), 닿는 거리} — encroach_gun 근접 데이터(attack_left)와 같은 값 (피해 = 무기 + 맨손 1) */
    static final Map<String, float[]> MELEE = Map.ofEntries(
            Map.entry("wood_plank", new float[]{5.5F, 16, 4.0F}), Map.entry("claw_hammer", new float[]{5.0F, 13, 3.0F}), Map.entry("box_cutter", new float[]{4.65F, 8, 2.5F}),
            Map.entry("pipe_wrench", new float[]{5.6F, 17, 3.2F}), Map.entry("sledgehammer", new float[]{7.0F, 30, 3.6F}), Map.entry("cleaver", new float[]{5.3F, 13, 3.0F}),
            Map.entry("sashimi", new float[]{4.7F, 10, 3.2F}), Map.entry("machete", new float[]{5.6F, 14, 3.6F}),
            Map.entry("sickle", new float[]{4.8F, 11, 3.0F}), Map.entry("pitchfork", new float[]{5.4F, 18, 4.5F}), Map.entry("wood_spear", new float[]{4.8F, 15, 4.5F}));   // 굶주린 송곳니 (12/12): 왜낫 · 쇠스랑 · 나무 창
    /** 녹슨 바퀴 공구조: 파이프렌치 · 장도리 · 오함마 (각목 · 칼 · 마체테 안 씀) */
    static final String[] WHEEL_TOOLS = {"pipe_wrench", "claw_hammer", "sledgehammer"};
    static final String[] MELEE_POOL = {"wood_plank", "claw_hammer", "box_cutter", "pipe_wrench", "sledgehammer", "cleaver", "sashimi", "machete"};

    static PmcAction attackOf(String id, RandomSource r) {
        if (id == null) return PmcAction.GANG_CHOP;
        return switch (id) {
            case "box_cutter", "sashimi", "pitchfork", "wood_spear" -> PmcAction.GANG_STAB;
            case "sickle" -> r.nextBoolean() ? PmcAction.GANG_SWING : PmcAction.GANG_CHOP;
            case "sledgehammer" -> PmcAction.GANG_HEAVY;
            case "machete", "pipe_wrench" -> r.nextBoolean() ? PmcAction.GANG_SWING : PmcAction.GANG_CHOP;
            default -> PmcAction.GANG_CHOP;
        };
    }
    static ItemStack melee(String id) {
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("lrtactical", "melee"));
        if (it == Items.AIR) return new ItemStack(id.equals("sledgehammer") || id.equals("claw_hammer") ? Items.IRON_AXE : id.equals("wood_plank") ? Items.STICK : Items.IRON_SWORD);
        ItemStack st = new ItemStack(it);
        CompoundTag t = new CompoundTag(); t.putString("MeleeWeaponId", "encroach_gun:" + id);
        st.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        return st;
    }

    /** 스폰 때: 스킨 번호에 맞는 얼굴 비트 + 사람마다 보호대 1~3곳 (미끼 · 우두머리는 따로) */
    static void setup(PmcEntity m) {
        RandomSource r = m.getRandom();
        if (m.wheel()) { m.setGangGear(WheelLook.gear(m.look(), Math.floorMod(m.variant(), m.role.variants))); m.setCustomName(null); return; }   // 녹슨 바퀴: 사람마다 3면도 그대로 (12/12)
        if (m.fang()) { m.setGangGear(FangLook.gear(m.look(), Math.floorMod(m.variant(), m.role.variants))); m.setCustomName(null); return; }     // 굶주린 송곳니 (12/12)
        if (m.vigil()) { m.setGangGear(VigiliaLook.gear(m.look(), Math.floorMod(m.variant(), m.role.variants))); m.setCustomName(null); return; }   // 비질리아 (12/12)
        int g = GangLook.face(m.look(), Math.floorMod(m.variant(), m.role.variants));
        if (m.role != PmcEntity.Role.GANG_DECOY) {
            int n = m.role == PmcEntity.Role.GANG_LEADER ? r.nextInt(2) : 1 + r.nextInt(3);
            for (int i = 0; i < n; i++) g |= GangLook.GUARDS[r.nextInt(GangLook.GUARDS.length)];
        }
        m.setGangGear(g);
        m.setCustomName(null);
    }

    /** 무기: 총이나 근접무기 하나 (수류탄 없음, 붕대 조금) */
    static void equip(PmcEntity m) {
        RandomSource r = m.getRandom();
        String gun = null; int mag = 0;
        switch (m.role) {
            case GANG_LEADER -> { if (r.nextBoolean()) m.meleeId = "machete"; else { gun = "encroach_gun:pk9"; mag = 20; } }
            case GANG_GUNNER -> { gun = "encroach_gun:pk9"; mag = 20; }
            case GANG_RUSHER -> { gun = "encroach_gun:pipe_shotgun"; mag = 2; }
            case GANG_MELEE -> m.meleeId = MELEE_POOL[r.nextInt(MELEE_POOL.length)];
            case GANG_DECOY -> m.meleeId = "box_cutter";
            case WHEEL_LEADER -> { gun = "encroach_gun:pk9"; mag = 20; }                                         // 녹슨 바퀴 (12/12)
            case WHEEL_GUNNER -> { if (r.nextFloat() < 0.35F) { gun = "encroach_gun:pipe_shotgun"; mag = 2; } else { gun = "encroach_gun:pk9"; mag = 20; } }
            case WHEEL_TOOL -> m.meleeId = WHEEL_TOOLS[r.nextInt(WHEEL_TOOLS.length)];                          // 정비공답게 공구만
            case WHEEL_SNIPER -> { gun = "encroach_gun:pr7"; mag = 1; }
            case FANG_LEADER -> m.meleeId = "wood_spear";                                                          // 굶주린 송곳니 (12/12): 나무 창
            case FANG_BEATER -> m.meleeId = r.nextBoolean() ? "pitchfork" : "sickle";                                // 쇠스랑 · 왜낫
            case FANG_TRAPPER -> m.meleeId = "sickle";
            case FANG_SHOOTER -> { gun = "encroach_gun:pipe_shotgun"; mag = 2; }
            case VIGIL_PRIEST, VIGIL_GUIDE, VIGIL_KEEPER, VIGIL_FOLLOWER -> Vigil.equip(m);                      // 비질리아 (12/12 AI): 커터칼 · 사시미 · 마체테 · 장도리 (총은 경계 태세에서 꺼냄) · 사제는 맨손 + 큰 초
            default -> {}
        }
        ItemStack hand = ItemStack.EMPTY;
        if (gun != null) {
            m.mag = mag;
            if (EncroachMod.TACZ) try { hand = com.example.encroach.compat.TaczPmc.makeGun(gun, mag, Map.of(), m.registryAccess()); } catch (Throwable ignored) {}
            if (hand.isEmpty()) { hand = new ItemStack(Items.CROSSBOW); m.meleeId = null; }
        } else if (m.meleeId != null && m.role != PmcEntity.Role.GANG_DECOY) hand = melee(m.meleeId);   // 미끼는 숨김
        m.setItemSlot(EquipmentSlot.MAINHAND, hand);
        m.gunReady = false;
        m.nades = new int[4];
        m.meds = new int[]{0, 0, 0, 0, r.nextInt(2), 0, 0, 1 + r.nextInt(2), 0, 0};
    }

    // ================================================================== 무리 만들기 · 등장
    /** 굶주린 송곳니 한 무리 (12/12 모델 단계 시험용 — 사냥터 이벤트는 AI 단계): 우두머리 1 · 몰이꾼 2~3 · 덫꾼 1~2 · 사수 0~1 */
    public static List<PmcEntity> spawnFang(ServerLevel l, BlockPos at, RandomSource r) {
        List<PmcEntity> out = new ArrayList<>();
        List<PmcEntity.Role> roles = new ArrayList<>();
        roles.add(PmcEntity.Role.FANG_LEADER);
        for (int i = 2 + r.nextInt(2); i > 0; i--) roles.add(PmcEntity.Role.FANG_BEATER);
        for (int i = 1 + r.nextInt(2); i > 0; i--) roles.add(PmcEntity.Role.FANG_TRAPPER);
        if (r.nextBoolean()) roles.add(PmcEntity.Role.FANG_SHOOTER);
        for (PmcEntity.Role role : roles) {
            var type = switch (role) {
                case FANG_LEADER -> ModEntities.FANG_LEADER.get(); case FANG_TRAPPER -> ModEntities.FANG_TRAPPER.get();
                case FANG_SHOOTER -> ModEntities.FANG_SHOOTER.get(); default -> ModEntities.FANG_BEATER.get();
            };
            PmcEntity e = type.create(l);
            if (e == null) continue;
            BlockPos s = at.offset(r.nextInt(7) - 3, 0, r.nextInt(7) - 3);
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, s.getX(), s.getZ());
            e.moveTo(s.getX() + 0.5, y, s.getZ() + 0.5, r.nextFloat() * 360, 0);
            e.finalizeSpawn(l, l.getCurrentDifficultyAt(s), MobSpawnType.EVENT, null);
            e.home = at;
            out.add(e);
        }
        PmcSquad.form(out, at);
        for (PmcEntity e : out) l.addFreshEntity(e);
        com.example.encroach.gangmark.GangMarks.paint(l, com.example.encroach.gangmark.GangMarks.HUNGRY_FANG.get(), at, 3, 12, 1 + r.nextInt(2), false);   // 상징 마크 (12/12): 나무 · 바위 · 벽
        return out;
    }

    /** 비질리아 한 무리 (12/12 · 2판 시험용 — 매복 · 쉼터 방송은 AI 단계): 최소 5 · 최대 8명 = 보스 1 + 신도 4~7 (안내 1 · 사슬 1 · 그 밖 2~5).
     *  신도 가면은 한 무리 안에서 겹치지 않게 나눔 (가면 6가지 — 신도가 7명일 때만 하나 겹침). */
    public static List<PmcEntity> spawnVigil(ServerLevel l, BlockPos at, RandomSource r) {
        List<PmcEntity> out = new ArrayList<>();
        List<PmcEntity.Role> roles = new ArrayList<>(List.of(PmcEntity.Role.VIGIL_PRIEST, PmcEntity.Role.VIGIL_GUIDE, PmcEntity.Role.VIGIL_KEEPER));
        for (int i = 2 + r.nextInt(4); i > 0; i--) roles.add(PmcEntity.Role.VIGIL_FOLLOWER);   // 2~5 → 무리 5~8명
        List<Integer> masks = new ArrayList<>();
        for (PmcEntity.Role role : roles) {
            var type = switch (role) {
                case VIGIL_PRIEST -> ModEntities.VIGIL_PRIEST.get(); case VIGIL_GUIDE -> ModEntities.VIGIL_GUIDE.get();
                case VIGIL_KEEPER -> ModEntities.VIGIL_KEEPER.get(); default -> ModEntities.VIGIL_FOLLOWER.get();
            };
            PmcEntity e = type.create(l);
            if (e == null) continue;
            BlockPos s = at.offset(r.nextInt(7) - 3, 0, r.nextInt(7) - 3);
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, s.getX(), s.getZ());
            e.moveTo(s.getX() + 0.5, y, s.getZ() + 0.5, r.nextFloat() * 360, 0);
            e.finalizeSpawn(l, l.getCurrentDifficultyAt(s), MobSpawnType.EVENT, null);
            if (role != PmcEntity.Role.VIGIL_PRIEST) {                               // 가면 번호를 무리 안에서 돌려 씀 (겹치지 않게)
                if (masks.isEmpty()) { for (int mi = 0; mi < role.variants; mi++) masks.add(mi); java.util.Collections.shuffle(masks, new java.util.Random(r.nextLong())); }
                e.setVariant(masks.remove(0));
                e.setGangGear(VigiliaLook.gear(e.look(), Math.floorMod(e.variant(), e.role.variants)));
            }
            e.home = at;
            out.add(e);
        }
        PmcSquad.form(out, at);
        for (PmcEntity e : out) l.addFreshEntity(e);
        com.example.encroach.gangmark.GangMarks.paint(l, com.example.encroach.gangmark.GangMarks.VIGILIA.get(), at, 3, 12, 1 + r.nextInt(2), false);   // 상징 마크 (12/12)
        return out;
    }

    public static List<PmcEntity> spawnGroup(ServerLevel l, BlockPos at, RandomSource r, int extra, boolean withDecoy) {
        List<PmcEntity> out = new ArrayList<>();
        List<PmcEntity.Role> roles = new ArrayList<>();
        roles.add(PmcEntity.Role.GANG_LEADER);
        boolean rusher = false;
        for (int i = 0; i < extra; i++) {
            float f = r.nextFloat();
            if (!rusher && f < 0.25F) { roles.add(PmcEntity.Role.GANG_RUSHER); rusher = true; }
            else if (f < 0.62F) roles.add(PmcEntity.Role.GANG_GUNNER);
            else roles.add(PmcEntity.Role.GANG_MELEE);
        }
        if (withDecoy) roles.add(PmcEntity.Role.GANG_DECOY);
        for (PmcEntity.Role role : roles) {
            var type = switch (role) {
                case GANG_LEADER -> ModEntities.GANG_LEADER.get(); case GANG_RUSHER -> ModEntities.GANG_RUSHER.get();
                case GANG_MELEE -> ModEntities.GANG_MELEE.get(); case GANG_DECOY -> ModEntities.GANG_DECOY.get();
                default -> ModEntities.GANG_GUNNER.get();
            };
            PmcEntity e = type.create(l);
            if (e == null) continue;
            BlockPos s = at.offset(r.nextInt(7) - 3, 0, r.nextInt(7) - 3);
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, s.getX(), s.getZ());
            e.moveTo(s.getX() + 0.5, y, s.getZ() + 0.5, r.nextFloat() * 360, 0);
            e.finalizeSpawn(l, l.getCurrentDifficultyAt(s), MobSpawnType.EVENT, null);
            e.home = at;                                                         // 거점 = 스폰 자리 (멀어지면 사라짐: 고정 안 함)
            out.add(e);
        }
        PmcSquad.form(out, at);
        for (PmcEntity e : out) l.addFreshEntity(e);
        if (r.nextFloat() < 0.6F) com.example.encroach.gangmark.GangMarks.paint(l, com.example.encroach.gangmark.GangMarks.ASH_TEETH.get(), at, 3, 14, 1 + r.nextInt(2), true);   // 상징 마크 (12/12): 건물 벽
        return out;
    }

    /** 1분마다: 잠식 1단계부터, 도시(시가지) 근처에 약탈조 (밤에 더 자주). 근처에 이미 갱단이 있으면 안 만듦 */
    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % 1200 != 900 || !GangConfig.ON.get()) return;
        ServerLevel l = server.overworld();
        if (EncroachData.get(server).phase() < GangConfig.MIN_PHASE.get()) return;
        boolean night = l.isNight();
        for (ServerPlayer p : l.players()) {
            if (p.isSpectator()) continue;
            if (!l.getEntitiesOfClass(PmcEntity.class, p.getBoundingBox().inflate(96, 48, 96), PmcEntity::gang).isEmpty()) continue;
            var d = com.example.encroach.core.DistrictEvents.at(l, p.blockPosition());
            if (d != null && !d.urban) continue;                                 // 격리 도시: 시가지에서만
            double ch = night ? GangConfig.CHANCE_NIGHT.get() : GangConfig.CHANCE_DAY.get();
            if (l.random.nextDouble() >= ch) continue;
            BlockPos at = null;
            for (int k = 0; k < 10 && at == null; k++) {
                double a = l.random.nextDouble() * Math.PI * 2, r = 48 + l.random.nextDouble() * 24;
                at = PmcSpawns.surface(l, p.getX() + Math.cos(a) * r, p.getZ() + Math.sin(a) * r);
            }
            if (at != null) spawnGroup(l, at, l.random, 2 + l.random.nextInt(3), false);
        }
    }

    // ================================================================== 판단
    static final String[] THREATS = {"gt_threat1", "gt_threat2", "gt_threat3", "gt_threat4"};

    /** 갱단 대원의 판단 (매 틱: 동작 진행 · 이동 / 0.5초마다 표적 · 덮칠지) */
    static class Brain extends Goal {
        final PmcEntity mob;
        int repath, think, atkCd, threatCd, lootT, lootCd, aimT, coverCd, aimHold;   // aimT · coverCd: 녹슨 바퀴 저격 겨눔 · 엄폐 대기 (12/12)
        long threatSince = -1; boolean fled, revealed;
        int vgMode, vgSide, vgShoot, vgFinaleT, vgRiot, vgBottles = -1; boolean vgGun; String vgMelee; Vec3 vgFlank;   // 비질리아 (12/12 AI): 기습 · 총 · 우회 자리 · 폭사 (Vigil)
        LivingEntity target; boolean engage; Vec3 fleeTo;
        Brain(PmcEntity mob) { this.mob = mob; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return mob.gang(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            PmcAction a = mob.action();
            if (atkCd > 0) atkCd--;
            if (threatCd > 0) threatCd--;
            if (lootCd > 0) lootCd--;
            if (coverCd > 0) coverCd--;
            if (mob.wheel() && mob.tickCount % 100 == 17 && Wheel.retired(mob)) { mob.discard(); return; }   // 끝난 검문소에서 못 치운 사람
            if (mob.fang() && mob.tickCount % 100 == 23 && Fang.retired(mob)) { mob.discard(); return; }     // 끝난 사냥터에서 못 치운 사람 (12/12)
            if (a.gang()) { runAction(a); return; }
            if (a != PmcAction.NONE && a != PmcAction.COUGH) { mob.setGangPose(0); mob.setAimFlag(false); return; }   // 쓰러짐 · 섬광 등은 PmcEntity.tick
            long now = mob.level().getGameTime();
            PmcSquad sq = mob.squad();
            if (mob.vigil() && Vigil.control(this, mob, now)) return;            // 비질리아: 매복 · 기습 · 경계 태세 · 폭사 (12/12) — 겁먹어 흩어지지 않음
            // ---- 흩어짐 (사기 꺾임): 등을 돌려 뜀, 사기가 돌아오면 거점으로
            if (mob.mind.broken()) { flee(sq, now); return; }
            if (fled) { fled = false; fleeTo = null; mob.getNavigation().stop(); }
            if (mob.fang() && Fang.control(this, mob, now)) { target = null; engage = false; return; }   // 굶주린 송곳니: 숨음 · 몰이 · 둘러싸기 · 불빛 (12/12)
            if (--think <= 0) { think = 10; target = pick(sq, now); engage = target != null && decide(sq, target, now); }
            if (target != null && (!target.isAlive() || target instanceof Player tp && (tp.isCreative() || tp.isSpectator()))) { target = null; engage = false; }
            if (target == null) { idle(sq, now); return; }
            mob.setTarget(target);
            mob.lastTarget = target;
            double d = mob.distanceTo(target);
            boolean see = mob.sees(target);
            if (mob.wheel()) {                                                   // 녹슨 바퀴: 저격수는 자리에서 겨눔 · 맞으면 차 뒤로
                if (mob.role == PmcEntity.Role.WHEEL_SNIPER) { Wheel.snipe(this, mob, target, d, see); return; }
                if (Wheel.cover(this, mob)) return;
            }
            // 우두머리 중심: 졸개가 12칸 넘게 떨어지면 붙음 (표적이 코앞이면 싸움 먼저)
            PmcEntity lead = sq == null ? null : sq.leader();
            if (lead != null && lead != mob && mob.distanceTo(lead) > 12 && d > 6) {
                mob.setGangPose(0); mob.setAimFlag(false);
                if (--repath <= 0) { repath = 10; mob.getNavigation().moveTo(lead, 1.15); }
                mob.getLookControl().setLookAt(target, 30, 30);
                return;
            }
            // 욕심: 탐욕 높은 놈은 싸움 중에도 (표적이 안 보이면) 시체를 뒤지러 감
            if (lootCd <= 0 && mob.mind.t(NpcMind.GREED) >= 70 && (!see || d > 14) && tryLoot(sq)) return;
            if (!engage) { threaten(target, d, see, now); return; }
            if (mob.role == PmcEntity.Role.GANG_DECOY && !revealed) { revealed = true; mob.setItemSlot(EquipmentSlot.MAINHAND, melee(mob.meleeId == null ? "box_cutter" : mob.meleeId)); mob.voice("gt_reveal"); }
            if (mob.meleeId != null) fightMelee(target, d, see);
            else fightGun(sq, target, d, see);
        }

        /** 표적: 기억 중인 적 가운데 (시민은 빼고 — 나를 때린 시민만) 가까운 · 막 본 · 나를 노리는 것 */
        LivingEntity pick(PmcSquad sq, long now) {
            LivingEntity best = null; double bs = 1e9;
            LivingEntity hurtBy = mob.getLastHurtByMob();
            boolean recentHit = hurtBy != null && mob.tickCount - mob.getLastHurtByMobTimestamp() < 100;
            if (mob.role == PmcEntity.Role.WHEEL_SNIPER) {                      // 저격수: 분대 기억이 아니라 자기 눈으로 (96칸) — 나를 쏜 놈 → 적대한 플레이어 → 감염체
                if (recentHit && hurtBy.isAlive() && mob.enemyOf(hurtBy) && mob.distanceTo(hurtBy) < Wheel.range()) return hurtBy;
                return Wheel.sniperPick(mob, now);
            }
            if (sq != null) {
                for (PmcSquad.Track tr : sq.known.values()) {
                    LivingEntity e = tr.e;
                    if (!e.isAlive() || !mob.enemyOf(e)) continue;
                    if (mob.wheel() && e instanceof Player wp && !Wheel.hostile(mob, wp, now) && !(recentHit && hurtBy == e)) continue;   // 녹슨 바퀴: 통행료 안 낸 사람도 '건너는 걸 봐야' 적

                    if (e instanceof PmcEntity o && o.civilian() && !(recentHit && hurtBy == e)) continue;
                    double s = mob.distanceTo(e);
                    if (s > PmcSquad.CHASE + 8) continue;
                    if (now - tr.seen > 40) s += 10;
                    if (EncroachEvents.isInfected(e) && s < 8) s -= 10;
                    if (recentHit && hurtBy == e) s -= 8;
                    if (e == target) s -= 3;
                    if (s < bs) { bs = s; best = e; }
                }
            } else if (recentHit && mob.enemyOf(hurtBy)) best = hurtBy;
            else if (mob.role == PmcEntity.Role.WHEEL_SNIPER) best = Wheel.sniperPick(mob, now);   // 저격수는 분대 밖: 적대 플레이어 · 가까운 감염체를 스스로 찾음
            return best;
        }

        /** 덮칠지 (true) · 위협만 할지 (false) */
        boolean decide(PmcSquad sq, LivingEntity t, long now) {
            if (!(t instanceof Player p)) return true;                          // 감염체 · 군인 · ACR: 바로 싸움
            if (mob.wheel()) { if (!Wheel.hostile(mob, p, now)) Wheel.markHostile(mob, p, now); return commit(sq, p, now, "gt_attack"); }   // 여기까지 온 플레이어 = 적대 · 때린 사람
            if (sq != null && sq.hostileNow(p)) return true;                    // 이미 덮치기로 함 (먼저 맞음 · 앞서 정함)
            if (mob.getLastHurtByMob() == p && mob.tickCount - mob.getLastHurtByMobTimestamp() < 200) return commit(sq, p, now, "gt_attack");
            int ours = sq == null ? 1 : sq.ableCount(null);
            int theirs = mob.level().getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(24), x -> !x.isCreative() && !x.isSpectator()).size();
            boolean weak = p.getHealth() < p.getMaxHealth() * 0.5F;
            if (ours >= 2 * Math.max(1, theirs) || weak) return commit(sq, p, now, "gt_attack");
            if (threatSince < 0) threatSince = now;
            if (mob.distanceTo(p) < 3.5 || now - threatSince > 400 && mob.distanceTo(p) < 7) return commit(sq, p, now, "gt_attack");   // 경고를 무시하고 다가옴
            return false;
        }
        boolean commit(PmcSquad sq, Player p, long now, String key) {
            if (sq != null) { boolean first = !sq.hostileNow(p); sq.markHostile(p, now, null); if (first) mob.voice(key); }
            threatSince = -1;
            return true;
        }

        /** 위협: 10~13칸 거리를 두고 총을 흔들고 대사 · 우두머리는 가끔 공중 사격 */
        void threaten(LivingEntity t, double d, boolean see, long now) {
            mob.setGangPose(mob.meleeId != null ? 2 : 0); mob.setAimFlag(false);
            mob.getLookControl().setLookAt(t, 30, 30);
            if (d < 9) {
                mob.getNavigation().stop();
                mob.lookAt(t, 30, 30); mob.yBodyRot = mob.getYRot();
                mob.getMoveControl().strafe(-0.35F, Mth.sin(mob.tickCount * 0.05F + mob.slot) * 0.2F);
            } else if (d > 14 && --repath <= 0) {
                repath = 12;
                Vec3 dir = mob.position().subtract(t.position()).multiply(1, 0, 1);
                dir = dir.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : dir.normalize();
                Vec3 g = t.position().add(dir.scale(11));
                mob.getNavigation().moveTo(g.x, g.y, g.z, 0.9);
            } else if (d <= 14) mob.getNavigation().stop();
            if (see && threatCd <= 0 && mob.getRandom().nextFloat() < 0.06F) {
                threatCd = 80 + mob.getRandom().nextInt(80);
                boolean sky = mob.role == PmcEntity.Role.GANG_LEADER && mob.meleeId == null && mob.getRandom().nextFloat() < 0.35F;
                if (mob.meleeId == null && !mob.getMainHandItem().isEmpty()) mob.setAction(sky ? PmcAction.GANG_SKYSHOT : PmcAction.GANG_THREATEN);
                mob.voice(THREATS[mob.getRandom().nextInt(THREATS.length)]);
            }
        }

        /** 총 든 자세: 시야가 한 틱씩 가렸다 보였다 해도 자세가 휙휙 바뀌지 않게 1초 붙잡음 (12/12: 손이 덜덜 떨려 보이던 원인) */
        boolean holdAim(boolean in) {
            if (in) aimHold = 20; else if (aimHold > 0) aimHold--;
            boolean on = aimHold > 0;
            mob.setGangPose(on ? 1 : 0); mob.setAimFlag(on);
            return on;
        }

        /** 총: 거리만 대충 맞추고 엄폐 없이 허리 높이로 길게 갈김 */
        void fightGun(PmcSquad sq, LivingEntity t, double d, boolean see) {
            double near = mob.role.near, far = mob.role.far;
            mob.getLookControl().setLookAt(t, 30, 30);
            boolean inRange = see && d < far + 6;
            holdAim(inRange);
            if (d > far || !see) {
                if (--repath <= 0) { repath = 8; mob.getNavigation().moveTo(t, d > far + 8 ? 1.2 : 1.0); }
            } else if (d < near) {
                mob.getNavigation().stop(); mob.lookAt(t, 30, 30); mob.yBodyRot = mob.getYRot();
                mob.getMoveControl().strafe(-0.4F, 0);
            } else {
                mob.getNavigation().stop(); mob.lookAt(t, 30, 30); mob.yBodyRot = mob.getYRot();
                mob.getMoveControl().strafe(0.08F, Mth.sin(mob.tickCount * 0.07F + mob.slot) * 0.35F);   // 반쯤 드러난 채 이리저리
            }
            if (!inRange || mob.reloadT > 0 || mob.fireCd > 0) return;
            if (mob.burst <= 0) mob.burst = mob.role.shotgun() ? 1 : 4 + mob.getRandom().nextInt(5) + Math.max(0, 60 - mob.mind.t(NpcMind.DISCIPLINE)) / 15;
            float spread = t instanceof Player ? 3.4F : 2.2F;
            if (mob.fireAt(t, spread) && --mob.burst <= 0) mob.fireCd = mob.role.shotgun() ? 22 + mob.getRandom().nextInt(10) : 14 + mob.getRandom().nextInt(20);
        }

        /** 근접: 고함치며 달려들어 무기별 동작으로 침 */
        void fightMelee(LivingEntity t, double d, boolean see) {
            float[] st = MELEE.getOrDefault(mob.meleeId, new float[]{4.5F, 16, 3.0F});
            double reach = Math.max(2.2, st[2] - 0.6);
            mob.setAimFlag(false);
            mob.setGangPose(d > 4.5 ? 3 : 2);
            mob.getLookControl().setLookAt(t, 30, 30);
            if (d > reach - 0.3) {
                if (--repath <= 0) { repath = 5; mob.getNavigation().moveTo(t, d > 4.5 ? 1.3 : 1.05); }
            } else mob.getNavigation().stop();
            if (d <= reach && see && atkCd <= 0) {
                atkCd = (int) st[1] + 6;
                mob.lookAt(t, 60, 30); mob.yBodyRot = mob.getYRot();
                mob.setAction(attackOf(mob.meleeId, mob.getRandom()));
            }
        }

        /** 갱단 동작 진행: 근접 = mark 틱에 맞음 · 공중 사격 = mark 와 +8 틱에 하늘로 쏨 · 뒤지기 = 시간이 되면 끝 */
        void runAction(PmcAction a) {
            int t = mob.actionT;
            if (mob.wheel() && Wheel.run(this, mob, a, t)) return;              // 녹슨 바퀴 동작 (12/12)
            if (mob.fang() && Fang.run(this, mob, a, t)) return;                // 굶주린 송곳니 동작 (12/12)
            if (mob.vigil() && Vigil.run(this, mob, a, t)) return;              // 비질리아 기습 · 총 꺼내기 · 폭사 (12/12)
            LivingEntity tg = target;
            switch (a) {
                case GANG_CHOP, GANG_SWING, GANG_STAB, GANG_HEAVY -> {
                    if (tg != null) { mob.getLookControl().setLookAt(tg, 30, 30); if (t < a.mark) { mob.lookAt(tg, 30, 30); mob.yBodyRot = mob.getYRot(); } }
                    if (t == a.mark && tg != null && tg.isAlive()) {
                        float[] st = MELEE.getOrDefault(mob.meleeId, new float[]{4.5F, 16, 3.0F});
                        Vec3 to = tg.position().subtract(mob.position());
                        float yaw = mob.yBodyRot * Mth.DEG_TO_RAD;
                        double fwd = -Math.sin(yaw) * to.x + Math.cos(yaw) * to.z;                 // 앞쪽에 있어야 맞음
                        if (mob.distanceTo(tg) <= st[2] + 0.4 && fwd > 0) {
                            tg.hurt(mob.damageSources().mobAttack(mob), st[0]);
                            tg.knockback(a == PmcAction.GANG_HEAVY ? 0.7 : 0.3, Math.sin(yaw), -Math.cos(yaw));
                        }
                        mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.8F, 0.8F + mob.getRandom().nextFloat() * 0.3F);
                    }
                    if (tg != null && mob.distanceTo(tg) > 2) mob.getNavigation().moveTo(tg, 0.6);
                }
                case GANG_SKYSHOT -> {
                    mob.getNavigation().stop();
                    if ((t == a.mark || t == a.mark + 8) && EncroachMod.TACZ && com.example.encroach.compat.TaczPmc.isGun(mob.getMainHandItem()))
                        try { com.example.encroach.compat.TaczPmc.shoot(mob, -82F, mob.yBodyRot); } catch (Throwable ignored) {}
                }
                case GANG_THREATEN, GANG_POINT -> { mob.getNavigation().stop(); if (tg != null) { mob.lookAt(tg, 30, 30); mob.yBodyRot = mob.getYRot(); } }
                case GANG_VIGIL_WELCOME, GANG_VIGIL_PRAY, GANG_VIGIL_PREACH, GANG_VIGIL_BELL, GANG_VIGIL_UNCHAIN, GANG_VIGIL_THROW, GANG_VIGIL_BLESS, GANG_VIGIL_COLLAPSE -> {   // 비질리아 (12/12 애니메이션 단계: 동작 + 소리만, 실제 효과는 AI 단계)
                    mob.getNavigation().stop();
                    if (tg != null && a != PmcAction.GANG_VIGIL_PRAY && a != PmcAction.GANG_VIGIL_COLLAPSE) { mob.lookAt(tg, 30, 30); mob.yBodyRot = mob.getYRot(); }
                    net.minecraft.sounds.SoundEvent snd = null; float pitch = 1.0F;
                    if (a == PmcAction.GANG_VIGIL_BELL && t >= 8 && t <= 26 && (t - 8) % 6 == 0) { snd = SoundEvents.NOTE_BLOCK_BELL.value(); pitch = 0.6F; }   // 둔한 종소리
                    if (a == PmcAction.GANG_VIGIL_UNCHAIN && (t == 14 || t == 24)) snd = SoundEvents.CHAIN_HIT;
                    if (a == PmcAction.GANG_VIGIL_UNCHAIN && t == a.mark) snd = SoundEvents.CHAIN_BREAK;
                    if (a == PmcAction.GANG_VIGIL_THROW && t == a.mark) snd = SoundEvents.WITCH_THROW;
                    if (snd != null) mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), snd, SoundSource.HOSTILE, 1.0F, pitch);
                }
                case GANG_LOOT -> { mob.getNavigation().stop(); if (--lootT <= 0 || target != null && engage && mob.distanceTo(target) < 10 && mob.sees(target)) { mob.setAction(PmcAction.NONE); lootCd = 400; } return; }
                default -> {}
            }
            if (t >= a.len) mob.setAction(PmcAction.NONE);
        }

        /** 시체 뒤지기: 10칸 안 시체로 가서 쪼그려 헤집음 */
        boolean tryLoot(PmcSquad sq) {
            CorpseEntity c = null; double bd = 10 * 10;
            for (CorpseEntity x : mob.level().getEntitiesOfClass(CorpseEntity.class, mob.getBoundingBox().inflate(10))) { double dd = x.distanceToSqr(mob); if (dd < bd) { bd = dd; c = x; } }
            if (c == null) { lootCd = 100; return false; }
            mob.setGangPose(0); mob.setAimFlag(false);
            if (bd > 1.6 * 1.6) { if (--repath <= 0) { repath = 8; mob.getNavigation().moveTo(c.getX(), c.getY(), c.getZ(), 1.0); } return true; }
            mob.getNavigation().stop(); mob.getLookControl().setLookAt(c, 30, 30);
            lootT = 80 + mob.getRandom().nextInt(80);
            mob.setAction(PmcAction.GANG_LOOT);
            return true;
        }

        /** 평소: 우두머리는 거점 둘레를 어슬렁, 졸개는 우두머리 곁. 시체가 있으면 뒤짐 */
        void idle(PmcSquad sq, long now) {
            mob.setGangPose(0); mob.setAimFlag(false);
            threatSince = -1;
            if (mob.wheel() && Wheel.idle(this, mob, now)) return;              // 녹슨 바퀴: 검문소 자리 지키기
            if (lootCd <= 0 && mob.mind.t(NpcMind.GREED) >= 50 && tryLoot(sq)) return;
            if (--repath > 0) return;
            repath = 40 + mob.getRandom().nextInt(40);
            PmcEntity lead = sq == null ? null : sq.leader();
            if (lead != null && lead != mob) {
                if (mob.distanceTo(lead) > 5) {
                    double a = mob.slot * 1.3;
                    mob.getNavigation().moveTo(lead.getX() + Math.cos(a) * 2.5, lead.getY(), lead.getZ() + Math.sin(a) * 2.5, 0.9);
                }
                return;
            }
            if (mob.home == null) mob.home = mob.blockPosition();
            Vec3 g = Vec3.atBottomCenterOf(mob.home).add(mob.getRandom().nextInt(25) - 12, 0, mob.getRandom().nextInt(25) - 12);
            mob.getNavigation().moveTo(g.x, g.y, g.z, 0.8);
        }

        /** 흩어짐: 위협 반대로 20칸 넘게 전력 질주 (항복 안 함) */
        void flee(PmcSquad sq, long now) {
            mob.setGangPose(4); mob.setAimFlag(false);
            if (!fled) { fled = true; mob.voice("gt_flee"); fleeTo = null; }
            LivingEntity th = target != null && target.isAlive() ? target : mob.getLastHurtByMob();
            if (fleeTo == null || mob.position().distanceToSqr(fleeTo) < 4 || --repath <= 0) {
                repath = 30;
                Vec3 away = th == null ? new Vec3(mob.getRandom().nextDouble() - 0.5, 0, mob.getRandom().nextDouble() - 0.5) : mob.position().subtract(th.position()).multiply(1, 0, 1);
                away = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
                double a = Math.atan2(away.z, away.x) + (mob.getRandom().nextDouble() - 0.5) * 1.2;   // 사람마다 다른 쪽으로 흩어짐
                fleeTo = mob.position().add(Math.cos(a) * 22, 0, Math.sin(a) * 22);
                mob.getNavigation().moveTo(fleeTo.x, fleeTo.y, fleeTo.z, 1.4);
            }
        }
    }
}
