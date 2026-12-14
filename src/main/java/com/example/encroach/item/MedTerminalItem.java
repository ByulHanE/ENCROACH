package com.example.encroach.item;

import com.example.encroach.core.Contamination;
import com.example.encroach.skill.Skill;
import com.example.encroach.skill.SkillConfig;
import com.example.encroach.skill.Skills;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 의료용 스마트 워치 (Curios 손목 칸): 워치 자체로는 상호작용 없음 — 잠식 측정기 [F2] 생체 정보의 버튼으로만 의료 화면(진단 / 의약품 안내 / 질병 정보 / 기술)을 연다.
 *  보이는 정보는 내 의료 지식(진단·감염학·독성학·약리학 레벨, 읽은 데이터칩)에 따라 단계적으로 풀림 — 모르는 건 깨진 글자·????
 *  이상이 있을 때 열면 '자가 진단'으로 진단 경험치 (1분에 한 번)
 */
public class MedTerminalItem extends Item {
    public MedTerminalItem(Properties props) { super(props); }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, java.util.List<net.minecraft.network.chat.Component> t, net.minecraft.world.item.TooltipFlag f) {
        t.add(net.minecraft.network.chat.Component.translatable("item.encroach.med_terminal.desc").withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    /** 잠식 측정기 [F2] 생체 정보의 '의료 정밀 진단' 버튼으로 열 때 (워치 자체는 상호작용 없음): 이상이 있으면 자가 진단 경험치 (1분에 한 번) */
    public static void openFromGauge(ServerPlayer sp) {
        long now = sp.level().getGameTime(), last = sp.getPersistentData().getLong("encroach_diag_t");
        if (now - last >= 1200) {
            int n = 0;
            for (MobEffectInstance e : sp.getActiveEffects()) if (!e.getEffect().value().isBeneficial()) n++;
            if (Contamination.poison(sp).sick()) n++;
            if (sp.getHealth() < sp.getMaxHealth() * 0.5F) n++;
            if (n > 0) { sp.getPersistentData().putLong("encroach_diag_t", now); Skills.xp(sp, Skill.DIAGNOSIS, SkillConfig.XP_DIAG.get() * n); }
        }
        com.example.encroach.core.MedData.send(sp, true, 0);
    }

    /** 손목에 차고 있는지 (요구 #195: 측정기 [F2] 생체 신호 표시 조건). Curios 가 없으면 몸에 지니고 있으면 착용으로 봄 */
    public static boolean worn(net.minecraft.world.entity.player.Player p) {
        if (com.example.encroach.compat.CuriosSlots.loaded()) return com.example.encroach.compat.CuriosSlots.has(p, ModItems.MED_TERMINAL.get());
        return has(p);
    }
    /** 손목 칸(Curios) · 인벤토리 · 손에 의료용 스마트 워치가 있는지 */
    public static boolean has(net.minecraft.world.entity.player.Player p) {
        if (com.example.encroach.compat.CuriosSlots.has(p, ModItems.MED_TERMINAL.get())) return true;
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof MedTerminalItem) return true;
        for (ItemStack s : p.getInventory().offhand) if (s.getItem() instanceof MedTerminalItem) return true;
        return false;
    }
}
