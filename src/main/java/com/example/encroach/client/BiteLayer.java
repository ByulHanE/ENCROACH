package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.body.Bite;
import com.example.encroach.body.BodyPart;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/**
 * 물린 상처를 플레이어 몸에 그림 (12/11). 스킨 겉 레이어 자리(모자 · 재킷 · 소매 · 바지 — 살짝 부푼 상자라 피부와 겹쳐 깜빡이지 않음)에
 * 부위별 상처 그림(textures/entity/bite/부위_단계.png)을 덧그림. 그 부위 장비 칸(머리 · 가슴 · 다리)에 무언가 입고 있으면 가려져 안 보임.
 * 스킨 설정에서 겉 레이어를 꺼 둔 사람도 상처는 보이게, 그릴 때만 잠깐 켬.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public class BiteLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final java.util.Map<Integer, Integer> MAP = new java.util.HashMap<>();
    static final String[] STAGE = {"fresh", "scab", "scar", "bandage"};
    private static final ResourceLocation[][] TEX = new ResourceLocation[BodyPart.N][4];
    static {
        for (BodyPart p : BodyPart.ALL) for (int k = 0; k < 4; k++)
            TEX[p.ordinal()][k] = EncroachMod.id("textures/entity/bite/" + p.key() + "_" + STAGE[k] + ".png");
    }

    public static void set(int entity, int packed) { if (packed == 0) MAP.remove(entity); else MAP.put(entity, packed); }
    public static int get(int entity) { return MAP.getOrDefault(entity, 0); }
    @SubscribeEvent static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) { MAP.clear(); }

    public BiteLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> p) { super(p); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible()) return;
        int v = MAP.getOrDefault(e.getId(), 0);
        if (v == 0) return;
        PlayerModel<AbstractClientPlayer> m = this.getParentModel();
        int overlay = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        for (BodyPart p : BodyPart.ALL) {
            int i = p.ordinal(), st = Bite.stageOf(v, i);
            if (st == Bite.NONE || Bite.covered(e, p)) continue;
            ModelPart base = switch (p) {
                case HEAD -> m.head; case THORAX, STOMACH -> m.body; case RIGHT_ARM -> m.rightArm; case LEFT_ARM -> m.leftArm;
                case RIGHT_LEG -> m.rightLeg; case LEFT_LEG -> m.leftLeg;
            };
            ModelPart outer = switch (p) {
                case HEAD -> m.hat; case THORAX, STOMACH -> m.jacket; case RIGHT_ARM -> m.rightSleeve; case LEFT_ARM -> m.leftSleeve;
                case RIGHT_LEG -> m.rightPants; case LEFT_LEG -> m.leftPants;
            };
            if (!base.visible) continue;
            ResourceLocation tex = TEX[i][Bite.bandOf(v, i) ? 3 : st - 1];
            boolean was = outer.visible;
            outer.visible = true;
            outer.render(pose, buf.getBuffer(RenderType.entityTranslucent(tex)), light, overlay);
            outer.visible = was;
        }
    }
}
