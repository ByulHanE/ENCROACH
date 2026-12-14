package com.example.encroach.compat.create.machine;

import com.example.encroach.compat.create.machine.Machines.Kind;
import com.example.encroach.core.Contamination;
import com.example.encroach.core.EncroachEvents;
import com.example.encroach.food.Foods;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.WeakHashMap;

/**
 * Create 기계 블록 엔티티 (12/8). 회전(속도 · 과부하 · 최소 속도)을 Create 가 계산하고, 여기서는 종류별로 일만 함.
 * 처리 속도 = |RPM| / 64 (64 RPM 이 기준 시간, 256 RPM 이면 4배).
 */
public class MachineBE extends KineticBlockEntity implements MenuProvider, com.example.encroach.compat.create.electric.ElecHolder {
    public final Kind kind;
    /** 칸 순서: 넣는 칸(ins) → 나오는 칸(outs) → 보관 칸(store) */
    public final ItemStackHandler inv;
    public final FluidTank tank;
    /** 깔때기 · 벨트 · 슈트용: 넣는 칸/보관 칸에만 넣고, 나오는 칸/보관 칸에서만 뺌 */
    public final IItemHandler automation;

    float progress; int need;                        // 처리 진행 (틱 단위, need = 지금 일의 기준 시간)
    int biomass;                                     // 바이오 연료 점수
    public int signal, count;                        // 레이더 신호 · 본 감염체 수 (포탑: 남은 탄)
    int cooldown;
    public int targetId = -1;                        // 포탑 · 탐조등 표적 (클라 그림용)
    int lastSentTarget = -2, lastSentCount = -1, lastSentFluid = -1;
    public float cYaw = Float.NaN, cPitch; public long cLast;          // 클라: 포탑 머리 지금 각도
    /** 잠식 전기 (12/8): 뒤 빨간 단자로 전기를 받으면 회전 없이도 64 RPM 처럼 돎 */
    public final com.example.encroach.compat.create.electric.ElecNode node;
    public boolean elecRun;
    static final int ELEC_RPM = 64;
    /** 감시 탐조등 · 작물 생장등 전구 (12/8) — 처음엔 새 전구 */
    public ItemStack bulb = ItemStack.EMPTY;
    public boolean usesBulb() { return kind == Kind.SEARCHLIGHT; }
    void setBulb(ItemStack b) { bulb = b; setChanged(); sendData(); }

    public MachineBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        kind = state.getBlock() instanceof MachineBlock mb ? mb.kind : Kind.REFRIGERATOR;
        node = new com.example.encroach.compat.create.electric.ElecNode(this, kind.spec());
        if (usesBulb()) bulb = com.example.encroach.compat.create.electric.BulbItem.fresh();
        inv = new ItemStackHandler(Math.max(1, kind.slots())) {
            @Override protected void onContentsChanged(int slot) { setChanged(); }
            @Override public boolean isItemValid(int slot, ItemStack s) {
                if (slot < kind.ins) return Recipes.accepts(kind, slot, s);
                if (slot < kind.ins + kind.outs) return true;
                return Recipes.accepts(kind, slot, s);
            }
        };
        tank = new FluidTank(Math.max(1, kind.fluid), this::fluidOk) {
            @Override protected void onContentsChanged() { setChanged(); }
        };
        automation = new IItemHandler() {
            @Override public int getSlots() { return inv.getSlots(); }
            @Override public ItemStack getStackInSlot(int i) { return inv.getStackInSlot(i); }
            @Override public ItemStack insertItem(int i, ItemStack s, boolean sim) {
                if (isOut(i)) return s;
                return inv.insertItem(i, s, sim);
            }
            @Override public ItemStack extractItem(int i, int n, boolean sim) {
                if (i < kind.ins) return ItemStack.EMPTY;
                return inv.extractItem(i, n, sim);
            }
            @Override public int getSlotLimit(int i) { return inv.getSlotLimit(i); }
            @Override public boolean isItemValid(int i, ItemStack s) { return !isOut(i) && inv.isItemValid(i, s); }
        };
    }
    boolean isOut(int i) { return i >= kind.ins && i < kind.ins + kind.outs; }
    boolean fluidOk(FluidStack f) {
        return switch (kind) {
            case CANNING_MACHINE -> Recipes.water(f);
            default -> false;
        };
    }
    @Override public void addBehaviours(List<BlockEntityBehaviour> b) {}

    public Direction facing() { return getBlockState().getValue(MachineBlock.FACING); }
    /** Create 회전으로 돌고 있는가 */
    public boolean turning() { return getSpeed() != 0 && !isOverStressed() && isSpeedRequirementFulfilled(); }
    /** 실제 속도: 회전이 있으면 그 속도, 없고 전기로 돌면 64 */
    public float effSpeed() { if (kind.both()) return turning() && elecRun ? getSpeed() : 0; return turning() ? getSpeed() : elecRun ? ELEC_RPM : 0; }
    /** 그림용 (클라): 회전 속도 또는 전기로 돌 때 64 */
    public float visSpeed() { if (kind.both()) return elecRun ? getSpeed() : 0; return getSpeed() != 0 ? getSpeed() : elecRun ? ELEC_RPM : 0; }
    public int rpm() { return Math.round(Math.abs(effSpeed())); }
    /** 포탑 · 탐조등 · 레이더: 회전과 전기가 둘 다 있어야 함 (12/8) — 다른 기계: 둘 중 하나 */
    public boolean running() { return kind.both() ? turning() && elecRun : turning() || elecRun; }
    float rate() { return Math.abs(effSpeed()) / 64F; }

    // ElecHolder
    @Override public com.example.encroach.compat.create.electric.ElecNode node() { return node; }
    @Override public BlockPos pos() { return worldPosition; }
    @Override public void changed() { setChanged(); sendData(); }
    @Override public void initialize() { super.initialize(); if (level != null && level.isClientSide) com.example.encroach.compat.create.electric.ElecClientHooks.track(this); }
    @Override public void remove() { super.remove(); if (level != null && level.isClientSide) com.example.encroach.compat.create.electric.ElecClientHooks.untrack(this); }

    // ================================================================== 틱
    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;
        boolean wasElec = elecRun;
        if (kind.both()) elecRun = turning() && node.use(kind.elecCost() * (daylight() ? 2 : 1));             // 회전 + 전기 둘 다: 돌 때 전기도 씀
        else elecRun = !turning() && wantsPower() && node.use(kind.elecCost());          // 회전이 없으면 전기로 (할 일이 있을 때만)
        node.tick(level, kind == Kind.POWER_METER);                                     // 계량기는 받은 전기를 내보냄
        if (elecRun != wasElec || (node.dirty && level.getGameTime() % 40 == 0)) { node.dirty = false; setChanged(); sendData(); }
        boolean run = running();
        if (usesBulb()) {                                                               // 전구가 없거나 타면 꺼짐, 켜진 동안 닳음
            run = run && com.example.encroach.compat.create.electric.BulbItem.works(bulb);
            if (run && level.getGameTime() % 20 == 0) {
                ItemStack n = com.example.encroach.compat.create.electric.BulbItem.wear(level, worldPosition, bulb, kind == Kind.SEARCHLIGHT ? (daylight() ? 4 : 2) : 1);
                if (n != bulb) { boolean dead = !com.example.encroach.compat.create.electric.BulbItem.works(n); bulb = n; setChanged(); if (dead) sendData(); }
            }
        }
        boolean active = switch (kind) {
            case REFRIGERATOR -> { fridge(run); yield run; }
            case SENTRY_TURRET -> turret(run);
            case SEARCHLIGHT -> { searchlight(run); yield run; }
            case INFECTED_RADAR -> { radar(run); yield run; }
            case BIOFUEL_REFINERY -> refinery(run);
            case ELECTRIC_PUMP -> pump(run);
            case POWER_METER -> { count = node.lastOut; yield node.lastOut > 0; }
            default -> process(run);
        };
        BlockState s = getBlockState();
        if (s.getValue(MachineBlock.ACTIVE) != active) level.setBlock(worldPosition, s.setValue(MachineBlock.ACTIVE, active), 3);
        int fl = tank.getFluidAmount();
        if (targetId != lastSentTarget || count != lastSentCount || Math.abs(fl - lastSentFluid) >= 250 || (fl == 0) != (lastSentFluid == 0)) {
            lastSentTarget = targetId; lastSentCount = count; lastSentFluid = fl;
            sendData();
        }
    }

    /** 전기를 쓸 일이 있는가 — 놀 때는 안 씀 */
    boolean wantsPower() {
        if (usesBulb() && !com.example.encroach.compat.create.electric.BulbItem.works(bulb)) return false;
        return switch (kind) {
            case POWER_METER -> false;
            case ELECTRIC_PUMP -> pumpWork;
            case BIOFUEL_REFINERY -> true;
            default -> !kind.processes() || (cur != null && need > 0);
        };
    }

    // ---------------------------------------------------------------- 처리 기계
    private Recipes.Match cur;
    boolean process(boolean run) {
        if (level.getGameTime() % 5 == 0 || cur == null) cur = Recipes.find(kind, this);
        if (cur == null || !fits(cur.out(), true)) { progress = 0; need = 0; return false; }
        need = cur.ticks();
        if (!run) return false;
        progress += rate();
        if (progress >= need) {
            Recipes.Match m = Recipes.find(kind, this);                                  // 결과를 새로 뽑음 (분석기 · 분해기 · 맷돌 무작위)
            if (m != null && fits(m.out(), true)) {
                for (int i = 0; i < m.take().length && i < kind.ins; i++) if (m.take()[i] > 0) inv.extractItem(i, m.take()[i], false);
                if (m.fluid() > 0) tank.drain(m.fluid(), IFluidHandler.FluidAction.EXECUTE);
                fits(m.out(), false);
                done();
            }
            progress = 0; cur = null;
        }
        return true;
    }
    void done() {
        var snd = switch (kind) {
            case CANNING_MACHINE -> SoundEvents.ANVIL_LAND;
            case SCRAP_RECYCLER -> SoundEvents.GRINDSTONE_USE;
            case TISSUE_ANALYZER -> SoundEvents.NOTE_BLOCK_CHIME.value();
            case MEAT_GRINDER, COMPOST_PRESS -> SoundEvents.SLIME_SQUISH;
            case DOUGH_MIXER -> SoundEvents.BREWING_STAND_BREW;
            case ICE_MAKER -> SoundEvents.GLASS_PLACE;
            default -> SoundEvents.FIRE_EXTINGUISH;
        };
        level.playSound(null, worldPosition, snd, SoundSource.BLOCKS, kind == Kind.CANNING_MACHINE ? 0.25F : 0.5F, kind == Kind.CANNING_MACHINE ? 1.8F : 1.0F);
    }
    /** 나오는 칸에 다 들어가는가 (exec 면 실제로 넣음) */
    boolean fits(List<ItemStack> outs, boolean sim) {
        if (kind.outs == 0) return false;
        ItemStackHandler t = sim ? copyOuts() : inv;
        int o0 = kind.ins, o1 = kind.ins + kind.outs;
        for (ItemStack s : outs) {
            ItemStack left = s.copy();
            for (int i = o0; i < o1 && !left.isEmpty(); i++) left = t.insertItem(sim ? i - o0 : i, left, false);
            if (!left.isEmpty()) return false;
        }
        return true;
    }
    ItemStackHandler copyOuts() {
        ItemStackHandler h = new ItemStackHandler(kind.outs);
        for (int i = 0; i < kind.outs; i++) h.setStackInSlot(i, inv.getStackInSlot(kind.ins + i).copy());
        return h;
    }

    // ---------------------------------------------------------------- 지하수 펌프: 돌리는 만큼 물 (64 RPM 에 8 mB/틱)
    boolean groundwater(boolean run) {
        if (!run || tank.getFluidAmount() >= kind.fluid) return false;
        tank.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, Math.max(1, rpm() / 8)), IFluidHandler.FluidAction.EXECUTE);
        return true;
    }


    // ---------------------------------------------------------------- 전기 펌프: 뒤 칸 저장소(또는 물 원천)에서 빨아 앞 칸 저장소로 (250 mB/틱)
    boolean pumpWork;
    boolean pump(boolean run) {
        Direction f = facing();
        BlockPos back = worldPosition.relative(f.getOpposite()), front = worldPosition.relative(f);
        IFluidHandler src = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, back, f);
        IFluidHandler dst = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, front, f.getOpposite());
        boolean waterSrc = src == null && com.example.encroach.water.FiniteWater.has(level, back, 2) && level.getFluidState(back).getType().isSame(net.minecraft.world.level.material.Fluids.WATER);   // 유한한 물: 2칸(250 mB) 이상 (12/10 · 70)
        pumpWork = (tank.getFluidAmount() < kind.fluid && (src != null || waterSrc)) || (dst != null && !tank.isEmpty());
        if (!run) return false;
        boolean moved = false;
        if (src != null) moved |= !FluidUtil.tryFluidTransfer(tank, src, 250, true).isEmpty();
        else if (waterSrc && tank.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 250), IFluidHandler.FluidAction.SIMULATE) >= 250) {   // 유한한 물: 250 mB = 2칸을 덜어 냄 (12/10 · 70)
            com.example.encroach.water.FiniteWater.take(level, back, 2);
            moved |= tank.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 250), IFluidHandler.FluidAction.EXECUTE) > 0;
        }
        if (dst != null) moved |= !FluidUtil.tryFluidTransfer(dst, tank, 250, true).isEmpty();
        return moved;
    }


    // ---------------------------------------------------------------- 냉장고 (12/8): 앞에서 봐서 왼쪽 문 = 냉동실 (안 묵음), 오른쪽 문 = 냉장실 (4배 느리게 묵음)
    /** 냉동실 칸인가 — 0~17 냉동실, 18~35 냉장실 (각 18칸, 누른 문에 따라 그 칸만 열림) */
    public static boolean freezerSlot(int i) { return i < ROOM; }
    public static final int ROOM = 18;
    static final float FRIDGE_RATE = 0.25F;
    void fridge(boolean run) {
        if (level.getGameTime() % 20 != 0) return;
        long now = level.getGameTime();
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (!Foods.perishable(s)) continue;
            Foods.Fresh f = s.get(Contamination.FRESH.get());
            ItemStack n = s.copy();
            if (run) {
                float age = f == null ? 0 : Foods.age(s, now);
                if (!freezerSlot(i)) { long life = Foods.lifeTicks(s); if (life > 0) age += 20F / life * FRIDGE_RATE; }   // 냉장: 조금씩 묵음
                if (f == null || f.made() >= 0 || !freezerSlot(i)) n.set(Contamination.FRESH.get(), new Foods.Fresh(-1, f == null ? 0 : f.bonus(), age));
            } else Foods.stamp(n, now, 0);
            if (Foods.age(n, now) >= 1F) n = Foods.spoil(n);
            if (!ItemStack.isSameItemSameComponents(n, s)) inv.setStackInSlot(i, n);
        }
    }

    // ---------------------------------------------------------------- 자동 포탑
    static final double TURRET_RANGE = 18;
    /** 탄 1발 위력 (0 = 탄 아님): TaCZ 탄(구경 · 등급) · 화살 */
    public static float ammo(ItemStack s) {
        if (s.isEmpty()) return 0;
        if (s.is(Items.ARROW)) return 5F;
        if (s.is(Items.SPECTRAL_ARROW) || s.is(Items.TIPPED_ARROW)) return 5.5F;
        if (!"tacz:ammo".equals(BuiltInRegistries.ITEM.getKey(s.getItem()).toString())) return 0;
        var cd = s.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        String id = cd == null ? "" : cd.copyTag().getString("AmmoId");
        String g = cd == null ? "" : cd.copyTag().getString("EncroachGrade");
        float base = 7F;
        if (id.contains("12g")) base = 12F;
        else if (id.matches(".*(308|30_06|762x54|338|50bmg|50_bmg|300wm|7mm).*")) base = 11F;
        else if (id.matches(".*(556|545|762x39|300blk|58|68).*")) base = 8.5F;
        else if (id.matches(".*(9mm|45acp|45_acp|22|57|46|40sw|10mm|357|44).*")) base = 6F;
        float m = switch (g) { case "crude" -> 1.15F; case "fmj" -> 0.92F; case "ap" -> 0.85F; default -> 1F; };
        return base * m;
    }
    int ammoLeft() { int n = 0; for (int i = 0; i < inv.getSlots(); i++) if (ammo(inv.getStackInSlot(i)) > 0) n += inv.getStackInSlot(i).getCount(); return n; }
    Vec3 muzzle() { return Vec3.atBottomCenterOf(worldPosition).add(0, 0.72, 0); }
    boolean sees(Vec3 from, Entity e) {
        Vec3 to = e.getBoundingBox().getCenter().add(0, e.getBbHeight() * 0.2, 0);
        if (seesPoint(from, to)) return true;
        return seesPoint(from, e.getEyePosition());
    }
    /** 기계 자신의 칸은 빼고 봄 — 예전엔 광선이 기계 몸에 먼저 막혀 아무것도 못 봤음 */
    boolean seesPoint(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        double len = d.length();
        if (len < 0.8) return true;
        Vec3 start = from.add(d.scale(0.85 / len));
        var hit = level.clip(new ClipContext(start, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext_empty()));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(worldPosition);
    }
    static net.minecraft.world.phys.shapes.CollisionContext CollisionContext_empty() { return net.minecraft.world.phys.shapes.CollisionContext.empty(); }
    /** 노릴 대상: 감염체 + 적대 몹 (사람 · 길들인 동물 · NPC · 갑옷 거치대 제외) */
    static boolean target(Entity e) {
        if (!(e instanceof LivingEntity le) || !le.isAlive() || le.isRemoved() || e instanceof Player) return false;
        if (e instanceof net.minecraft.world.entity.TamableAnimal t && t.isTame()) return false;
        if (e instanceof net.minecraft.world.entity.decoration.ArmorStand) return false;
        return EncroachEvents.isInfected(e) || e instanceof net.minecraft.world.entity.monster.Enemy;
    }
    /** 레이더용: 탐지기에 안 잡히는 감염체(나흐체러 등)는 빼고 */
    static boolean radarTarget(Entity e) { return target(e) && !e.getType().is(com.example.encroach.core.ModTags.DETECTOR_IMMUNE); }

    boolean turret(boolean run) {
        if (level.getGameTime() % 10 == 0) count = ammoLeft();
        if (!run) { targetId = -1; return false; }
        if (cooldown > 0) cooldown--;
        Vec3 m = muzzle();
        Entity t = targetId >= 0 ? level.getEntity(targetId) : null;
        if (t != null && (!target(t) || t.distanceToSqr(m) > TURRET_RANGE * TURRET_RANGE || (level.getGameTime() % 10 == 0 && !sees(m, t)))) t = null;
        if (t == null && level.getGameTime() % 10 == 0) {
            double best = Double.MAX_VALUE;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(TURRET_RANGE), MachineBE::target)) {
                double d = e.distanceToSqr(m);
                if (d < best && d <= TURRET_RANGE * TURRET_RANGE && sees(m, e)) { best = d; t = e; }
            }
        }
        targetId = t == null ? -1 : t.getId();
        if (t == null || cooldown > 0) return t != null;
        int slot = -1;
        for (int i = 0; i < inv.getSlots(); i++) if (ammo(inv.getStackInSlot(i)) > 0) { slot = i; break; }
        if (slot < 0) return true;
        ItemStack round = inv.extractItem(slot, 1, false);
        float dmg = ammo(round);
        cooldown = Mth.clamp(Math.round(1280F / Math.max(1, rpm())), 4, 40);
        LivingEntity le = (LivingEntity) t;
        le.invulnerableTime = 0;
        boolean arrow = round.is(Items.ARROW) || round.is(Items.SPECTRAL_ARROW) || round.is(Items.TIPPED_ARROW);
        le.hurt(level.damageSources().source(arrow ? net.minecraft.world.damagesource.DamageTypes.ARROW : net.minecraft.world.damagesource.DamageTypes.MOB_PROJECTILE), dmg);
        Vec3 to = t.getEyePosition().add(0, -t.getBbHeight() * 0.25, 0);
        ServerLevel sl = (ServerLevel) level;
        Vec3 dir = to.subtract(m).normalize();
        sl.sendParticles(ParticleTypes.SMOKE, m.x + dir.x * 0.55, m.y + dir.y * 0.55, m.z + dir.z * 0.55, 3, 0.03, 0.03, 0.03, 0.01);
        if (!arrow) sl.sendParticles(ParticleTypes.FLASH, m.x + dir.x * 0.6, m.y + dir.y * 0.6, m.z + dir.z * 0.6, 1, 0, 0, 0, 0);
        double len = to.distanceTo(m);
        for (double d = 1.0; d < len; d += 1.2) sl.sendParticles(ParticleTypes.CRIT, m.x + dir.x * d, m.y + dir.y * d, m.z + dir.z * d, 1, 0, 0, 0, 0);
        level.playSound(null, worldPosition, arrow ? SoundEvents.CROSSBOW_SHOOT : SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, arrow ? 0.7F : 1.4F, arrow ? 1.1F : 0.55F);
        count = ammoLeft();
        return true;
    }

    // ---------------------------------------------------------------- 감시 탐조등: 쓸고 지나간 감염체를 빛나게
    static final double LIGHT_RANGE = 32, DAY_RANGE = 12;
    /** 탐조등 (12/8): 하늘이 보이는 낮에 켜 두면 전기 · 전구를 2배로 먹고 빛이 묻혀 12칸밖에 못 비춤 */
    public boolean daylight() { return kind == Kind.SEARCHLIGHT && level != null && level.isDay() && level.canSeeSky(worldPosition.above()); }
    public double lightRange() { return daylight() ? DAY_RANGE : LIGHT_RANGE; }
    /** 지금 빛이 가리키는 방향 (가로 각도, 앞 기준 ±60°) — 클라와 같은 식 */
    public float sweep(float pt) {
        float t = (level == null ? 0 : level.getGameTime()) + pt;
        return Mth.sin(t * Math.max(8, Math.abs(visSpeed())) * 0.0006F) * 60F;
    }
    BlockPos lightAt;                                                            // 빛이 닿은 자리에 놓은 보이지 않는 빛 블록
    /** 빛줄기 방향 (기계 위 렌즈에서, 아래로 8°) */
    public Vec3 beamDir(float pt) { return Vec3.directionFromRotation(8, facing().toYRot() + sweep(pt)); }
    public Vec3 lensPos() { return Vec3.atBottomCenterOf(worldPosition).add(0, 0.66, 0); }
    void searchlight(boolean run) {
        if (!run) { clearLight(); count = 0; return; }
        if (level.getGameTime() % 4 == 0) {                                          // 빛이 닿는 곳을 실제로 밝힘 (빛 블록을 옮겨 놓음)
            Vec3 o = lensPos(), dir = beamDir(0);
            Vec3 start = o.add(dir.scale(0.8)), end = o.add(dir.scale(lightRange()));
            var hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, CollisionContext_empty()));
            BlockPos spot = hit.getType() == HitResult.Type.MISS ? BlockPos.containing(end) : BlockPos.containing(hit.getLocation().subtract(dir.scale(0.3)));
            if (!spot.equals(lightAt)) {
                clearLight();
                if (!spot.equals(worldPosition) && level.getBlockState(spot).isAir()) {
                    level.setBlock(spot, Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, daylight() ? 8 : 13), 3);
                    lightAt = spot;
                }
            }
        }
        if (level.getGameTime() % 10 != 0) return;
        Vec3 dir = beamDir(0);
        Vec3 o = lensPos();
        Vec3 df = new Vec3(dir.x, 0, dir.z).normalize();
        int n = 0;
        double range = lightRange();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(range, 12, range), MachineBE::target)) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(o);
            double dist = to.length();
            if (dist > range) continue;
            Vec3 flat = new Vec3(to.x, 0, to.z);
            if (flat.lengthSqr() < 1e-4) continue;
            double cone = Math.toRadians(dist < 6 ? 30 : 20);                         // 가까우면 빛이 넓게 퍼져 보임
            if (flat.normalize().dot(df) < Math.cos(cone) || !sees(o, e)) continue;
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, false, false));
            n++;
        }
        count = n;
    }
    void clearLight() {
        if (lightAt != null && level != null && level.getBlockState(lightAt).is(Blocks.LIGHT)) level.setBlock(lightAt, Blocks.AIR.defaultBlockState(), 3);
        lightAt = null;
    }

    // ---------------------------------------------------------------- 감염체 레이더: 범위 안 감염체 수 → 레드스톤 (최대 15)
    public int radarRange() { return Math.min(64, 8 + rpm() / 4); }
    void radar(boolean run) {
        if (level.getGameTime() % 20 != 0) return;
        int n = 0;
        if (run) {
            int r = radarRange();
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(r, r / 2.0, r), MachineBE::radarTarget))
                if (e.distanceToSqr(Vec3.atCenterOf(worldPosition)) <= (double) r * r) n++;
        }
        count = n;
        int sig = Math.min(15, n);
        if (sig != signal) { signal = sig; level.updateNeighborsAt(worldPosition, getBlockState().getBlock()); }
    }

    // ---------------------------------------------------------------- 바이오 연료 정제기: 유기물 → 점수, 16 점 + 빈 깡통 → 휘발유 통
    boolean refinery(boolean run) {
        if (run && biomass < Recipes.FUEL_POINTS * 2 && level.getGameTime() % 20 == 0) {
            int pts = Recipes.biomass(inv.getStackInSlot(0));
            if (pts > 0) { inv.extractItem(0, 1, false); biomass += pts; }
        }
        ItemStack fuel = new ItemStack(com.example.encroach.compat.create.electric.Electric.GASOLINE.get());
        boolean can = biomass >= Recipes.FUEL_POINTS && Recipes.is(inv.getStackInSlot(1), "empty_can") && fits(List.of(fuel), true);
        need = 900; count = biomass;
        if (!can) { progress = 0; return run && Recipes.biomass(inv.getStackInSlot(0)) > 0; }
        if (!run) return false;
        progress += rate();
        if (progress >= need) {
            progress = 0; biomass -= Recipes.FUEL_POINTS;
            inv.extractItem(1, 1, false);
            fits(List.of(fuel), false);
            level.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.6F, 0.6F);
        }
        return true;
    }

    // ================================================================== 손 · 떨구기 · 창
    boolean handInsert(Player p, InteractionHand h, ItemStack st) {
        if (kind.fluid > 0 && FluidUtil.getFluidHandler(st).isPresent()) return FluidUtil.interactWithFluidHandler(p, h, tank);
        if (kind.slots() == 0) return false;
        ItemStack left = ItemHandlerHelper.insertItem(automation, st.copy(), false);
        if (left.getCount() == st.getCount()) return false;
        p.setItemInHand(h, left);
        level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.3F, 1.4F);
        return true;
    }
    void dropAll() {
        node.removeAll(level);
        if (!bulb.isEmpty()) Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, bulb);
        for (int i = 0; i < inv.getSlots(); i++) Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, inv.getStackInSlot(i));
        clearLight();
    }

    /** 창에 보낼 숫자: 0 진행(0~1000) · 1 유체 mB · 2 탱크 mB · 3 RPM · 4 상태(1 돎 · 2 과부하 · 4 느림) · 5 종류별 값 · 6 유체(1 물 · 2 정수) */
    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> need > 0 ? Math.min(1000, Math.round(progress * 1000 / need)) : 0;
                case 1 -> tank.getFluidAmount();
                case 2 -> kind.fluid;
                case 3 -> rpm();
                case 4 -> (running() ? 1 : 0) | (isOverStressed() ? 2 : 0) | (getSpeed() != 0 && !isSpeedRequirementFulfilled() ? 4 : 0) | (elecRun && !kind.both() ? 8 : 0) | (kind.both() && turning() && !elecRun ? 16 : 0) | (kind.both() && !turning() && node.energy > 0 ? 32 : 0);
                case 5 -> kind == Kind.SENTRY_TURRET ? ammoLeft() : kind == Kind.INFECTED_RADAR ? Math.min(300, count) * 100 + radarRange()
                        : kind == Kind.BIOFUEL_REFINERY ? biomass : count;
                case 6 -> tank.isEmpty() ? 0 : Recipes.clean(tank.getFluid()) ? 2 : 1;
                case 7 -> Math.min(32000, node.energy);
                case 8 -> usesBulb() ? com.example.encroach.compat.create.electric.BulbItem.percent(bulb) : -2;
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 9; }
    };
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory pi, Player p) { return new MachineMenu(id, pi, this, data); }

    // ================================================================== 고글
    @Override
    public boolean addToGoggleTooltip(List<Component> tip, boolean sneaking) {
        super.addToGoggleTooltip(tip, sneaking);
        String k = "goggles.encroach.machine.";
        tip.add(Component.literal("    ").append(Component.translatable(k + "title")).withStyle(ChatFormatting.GOLD));
        boolean on = getBlockState().getValue(MachineBlock.ACTIVE);
        tip.add(Component.literal("    ").append(Component.translatable(k + (on ? "on" : "off"))).withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        switch (kind) {
            case SENTRY_TURRET -> tip.add(line(k + "ammo", count));
            case INFECTED_RADAR -> tip.add(line(k + "radar", count, radarRange()));
            case SEARCHLIGHT -> { tip.add(line(k + "light", (int) lightRange())); if (daylight()) tip.add(line(k + "daylight")); tip.add(com.example.encroach.compat.create.electric.BulbItem.goggleLine(bulb)); }
            case BIOFUEL_REFINERY -> tip.add(line(k + "biomass", biomass, Recipes.FUEL_POINTS));
            case REFRIGERATOR -> tip.add(line(k + (on ? "cold" : "warm")));
            case POWER_METER -> tip.add(line(k + "meter", node.lastIn, node.lastOut));
            default -> { if (need > 0) tip.add(line(k + "progress", Math.round(progress * 100 / need))); }
        }
        if (kind.fluid > 0) tip.add(line(k + "fluid", tank.getFluidAmount(), kind.fluid));
        com.example.encroach.compat.create.electric.Electric.goggle(tip, getBlockState().getBlock().getName(), node);       // 전기 (뒤 빨간 단자)
        if (kind.elec) { if (kind.elecCost() > 0) tip.add(line(k + "elec_use", kind.elecCost())); }
        else if (kind.both()) tip.add(line(k + (turning() && elecRun ? "both_on" : turning() ? "both_no_elec" : "both_no_turn"), kind.elecCost()));
        else tip.add(line(k + (elecRun ? "elec_on" : "elec_off"), kind.elecCost()));
        return true;
    }
    static Component line(String key, Object... a) { return Component.literal("    ").append(Component.translatable(key, a)).withStyle(ChatFormatting.GRAY); }

    // ================================================================== 저장
    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean client) {
        super.write(t, r, client);
        if (!client) { t.put("Inv", inv.serializeNBT(r)); t.putFloat("Progress", progress); t.putInt("Biomass", biomass); if (lightAt != null) t.putLong("LightAt", lightAt.asLong()); }
        if (kind.fluid > 0) t.put("Tank", tank.writeToNBT(r, new CompoundTag()));
        t.putInt("Target", targetId); t.putInt("Count", count); t.putInt("Signal", signal); t.putBoolean("Elec", elecRun);
        if (usesBulb()) { if (bulb.isEmpty()) t.putBoolean("NoBulb", true); else t.put("Bulb", bulb.save(r)); }
        node.save(t);
    }
    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean client) {
        super.read(t, r, client);
        if (!client) { if (t.contains("Inv")) inv.deserializeNBT(r, t.getCompound("Inv")); progress = t.getFloat("Progress"); biomass = t.getInt("Biomass"); lightAt = t.contains("LightAt") ? BlockPos.of(t.getLong("LightAt")) : null; }
        if (kind.fluid > 0 && t.contains("Tank")) tank.readFromNBT(r, t.getCompound("Tank"));
        targetId = t.contains("Target") ? t.getInt("Target") : -1; count = t.getInt("Count"); signal = t.getInt("Signal"); elecRun = t.getBoolean("Elec");
        if (t.getBoolean("NoBulb")) bulb = ItemStack.EMPTY; else if (t.contains("Bulb")) bulb = ItemStack.parseOptional(r, t.getCompound("Bulb"));
        node.load(t);
    }

    @Override protected AABB createRenderBoundingBox() { return new AABB(worldPosition).inflate(kind == Kind.SEARCHLIGHT ? 34 : kind.big() ? 2 : 1); }
}
