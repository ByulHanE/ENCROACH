package com.example.encroach.artifact;

import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 아티팩트 아이템. 설명은 언어 파일 item.encroach.&lt;id&gt;.tip.0, .tip.1 … (+ 로 시작 = 장점 초록, - = 부작용 빨강, 그 밖 = 회색 설명)
 */
public class ArtifactItem extends Item {
    public final Artifacts.Def def;
    public ArtifactItem(Artifacts.Def def, Properties p) { super(p); this.def = def; }

    @Override public boolean isFoil(ItemStack stack) { return def.kind() == Artifacts.Kind.BOSS; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("tooltip.encroach.artifact.kind." + def.kind().name().toLowerCase()).withStyle(
                def.kind() == Artifacts.Kind.REAL ? ChatFormatting.GRAY : def.kind() == Artifacts.Kind.BOSS ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.DARK_RED));
        Language lang = Language.getInstance();
        for (int i = 0; i < 8; i++) {
            String k = getDescriptionId() + ".tip." + i;
            if (!lang.has(k)) break;
            String s = lang.getOrDefault(k);
            ChatFormatting c = s.startsWith("+") ? ChatFormatting.GREEN : s.startsWith("-") ? ChatFormatting.RED : ChatFormatting.DARK_GRAY;
            tip.add(Component.literal(s).withStyle(c));
        }
        tip.add(Component.translatable(net.neoforged.fml.ModList.get().isLoaded("curios") ? "tooltip.encroach.artifact.slot" : "tooltip.encroach.artifact.offhand")
                .withStyle(ChatFormatting.DARK_AQUA));
    }
}
