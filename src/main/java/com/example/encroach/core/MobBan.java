package com.example.encroach.core;

import com.example.encroach.MobBanConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 바닐라 몹 스폰 영구 금지 (요구 #190). 목록은 config/encroach-mobban.toml.
 *  1) 자연 스폰 후보에서 뺌 (LevelEvent.PotentialSpawns) → 몹 한도를 다른 몹(감염체 등)이 씀
 *  2) 스폰 마무리 단계에서 취소 (FinalizeSpawnEvent: 생성기 · 시련 생성기 · 구조물 · 습격 · 순찰 · 떠돌이 상인 · 번개 함정 · 워든 소환 · 변신 · 번식 …)
 *  3) 마지막 그물: 세계에 들어오는 순간 취소 (EntityJoinLevelEvent: 벌집에서 나오는 벌 · 엔더 진주 엔더마이트 · 좀벌레 블록 · 눈 골렘 만들기 · 알 부화 · 분열 등 마무리 단계를 안 거치는 것, 저장돼 있던 것)
 *  생성 알로도 생기지 않고(요구 #191) 크리에이티브 탭에서도 그 알을 뺌. /summon 만 설정으로 허용 (허용된 몹은 표시를 달아 3) 을 통과).
 */
public final class MobBan {
    private MobBan() {}
    static final String OK = "encroach_ban_ok";
    static Set<EntityType<?>> cache = Set.of();
    static List<? extends String> cacheSrc;

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, MobBan::potential);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, MobBan::finalizeSpawn);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, MobBan::join);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> { if (eggBanned(e)) { e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL); } });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e) -> { if (eggBanned(e)) { e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL); } });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> { if (eggBanned(e)) { e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL); } });
    }
    /** 금지 몹 생성 알: 써도 아무 일 없음 (알도 줄지 않음) — 블록 · 허공 · 몹에 쓰기 모두 */
    static boolean eggBanned(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent e) {
        if (!(e.getItemStack().getItem() instanceof net.minecraft.world.item.SpawnEggItem egg) || !isBanned(egg.getType(e.getItemStack()))) return false;
        if (!e.getLevel().isClientSide()) e.getEntity().displayClientMessage(net.minecraft.network.chat.Component.translatable("message.encroach.mob_banned").withStyle(net.minecraft.ChatFormatting.GRAY), true);
        return true;
    }
    /** 크리에이티브 탭에서 금지 몹 생성 알 빼기 (모드 버스). NeoForge 버전마다 목록 이름이 달라(getEntries / getParentEntries · getSearchEntries) 있는 쪽을 찾아 씀 */
    public static void creativeTab(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e) {
        if (!MobBanConfig.ENABLED.get()) return;
        for (String name : new String[]{"getEntries", "getParentEntries", "getSearchEntries"}) {
            Object col;
            try { col = e.getClass().getMethod(name).invoke(e); } catch (ReflectiveOperationException | RuntimeException ex) { continue; }
            if (col == null) continue;
            try {
                List<Object> keys = new ArrayList<>();
                Iterable<?> it = col instanceof java.util.Map<?, ?> m ? m.keySet() : col instanceof Iterable<?> i ? i : null;
                if (it == null) continue;
                for (Object o : it) {
                    Object k = o instanceof java.util.Map.Entry<?, ?> en ? en.getKey() : o;
                    if (k instanceof net.minecraft.world.item.ItemStack st && st.getItem() instanceof net.minecraft.world.item.SpawnEggItem egg && isBanned(egg.getType(st))) keys.add(k);
                }
                for (Object k : keys) {
                    if (col instanceof java.util.Map<?, ?> m) m.remove(k);
                    else if (col instanceof java.util.Collection<?> c) c.remove(k);
                    else col.getClass().getMethod("remove", Object.class).invoke(col, k);
                }
            } catch (ReflectiveOperationException | RuntimeException ex) {
                org.slf4j.LoggerFactory.getLogger("encroach").debug("creative tab egg removal skipped: {}", ex.toString());
            }
        }
    }
    static Set<EntityType<?>> banned() {
        List<? extends String> src = MobBanConfig.BLOCKED.get();
        if (src != cacheSrc) {
            Set<EntityType<?>> s = new HashSet<>();
            for (String id : src) {
                ResourceLocation rl = ResourceLocation.tryParse(id.trim());
                if (rl != null && BuiltInRegistries.ENTITY_TYPE.containsKey(rl)) s.add(BuiltInRegistries.ENTITY_TYPE.get(rl));
            }
            cache = s; cacheSrc = src;
        }
        return cache;
    }
    public static boolean isBanned(EntityType<?> t) { return MobBanConfig.ENABLED.get() && banned().contains(t); }

    static void potential(LevelEvent.PotentialSpawns e) {
        if (!MobBanConfig.ENABLED.get()) return;
        for (MobSpawnSettings.SpawnerData d : new ArrayList<>(e.getSpawnerDataList()))
            if (banned().contains(d.type)) e.removeSpawnerData(d);
    }
    static void finalizeSpawn(FinalizeSpawnEvent e) {
        Entity ent = e.getEntity();
        if (!isBanned(ent.getType())) return;
        MobSpawnType t = e.getSpawnType();
        if (t == MobSpawnType.COMMAND && MobBanConfig.ALLOW_COMMAND.get()) { ent.getPersistentData().putBoolean(OK, true); return; }   // 생성 알은 항상 막음 (요구 #191)
        e.setSpawnCancelled(true);
        e.setCanceled(true);
    }
    static void join(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide()) return;
        Entity ent = e.getEntity();
        if (!isBanned(ent.getType())) return;
        if (ent.getPersistentData().getBoolean(OK)) return;
        if (e.loadedFromDisk() && !MobBanConfig.REMOVE_EXISTING.get()) return;
        e.setCanceled(true);
    }
}
