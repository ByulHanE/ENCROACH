package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.block.InfestedEggBlock;
import com.example.encroach.block.InfestedEggBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Quaternionf;

/**
 * 감염 알 애니메이션: 둥근 OBJ 껍질 4장 + 빛나는 체액 덩어리 + 웅크린 새끼.
 *  - 자라는 중: 크기가 단계별로 커짐, 천천히 숨 쉬듯 부풂
 *  - 다 자람: 심장 박동처럼 두 번씩 쿵쿵 부풀어 오름
 *  - 몸부림(터지기 직전 1.5초): 격하게 흔들리고 비틀림
 *  - 터짐: 껍질 4장이 꽃잎처럼 바깥으로 찢겨 벌어지고(살짝 튕김), 새끼가 솟아올랐다가 빠져나감, 체액 덩어리는 꺼져 내려앉음
 */
public class InfestedEggRenderer implements BlockEntityRenderer<InfestedEggBlockEntity> {
    private static final float R = 0.27F;
    public static final ModelResourceLocation[] PETALS = new ModelResourceLocation[4];
    public static final ModelResourceLocation CORE = ModelResourceLocation.standalone(EncroachMod.id("block/egg_core"));
    public static final ModelResourceLocation EMBRYO = ModelResourceLocation.standalone(EncroachMod.id("block/egg_embryo"));
    public static final ModelResourceLocation ROOTS = ModelResourceLocation.standalone(EncroachMod.id("block/egg_roots"));
    static {
        for (int i = 0; i < 4; i++) PETALS[i] = ModelResourceLocation.standalone(EncroachMod.id("block/egg_petal_" + i));
    }

    public InfestedEggRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override public int getViewDistance() { return com.example.encroach.client.BeLod.viewDistance(); }

    @Override
    public void render(InfestedEggBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        BlockState state = be.getBlockState();
        if (!(state.getBlock() instanceof InfestedEggBlock)) return;
        int stage = state.getValue(InfestedEggBlock.STAGE);
        long seed = be.getBlockPos().asLong();
        float now = be.getLevel().getGameTime() + partial;
        float age = now + (seed & 255);

        float agit = 0.0F;
        if (stage == 2 && be.agitateStart >= 0) agit = Mth.clamp((now - be.agitateStart) / 6.0F, 0.0F, 1.0F);
        float burst = stage == 3 ? (be.burstTime >= 0 ? Mth.clamp((now - be.burstTime) / 10.0F, 0.0F, 1.0F) : 1.0F) : 0.0F;
        float ob = Math.min(1.0F, burst * 1.6F);
        float open = ob + Mth.sin(ob * Mth.PI) * 0.25F;

        float sb = Math.max(0.0F, Mth.sin(age * 0.33F)), sb2 = Math.max(0.0F, Mth.sin(age * 0.33F - 0.7F));
        float beat = sb * sb * sb * sb * sb * sb, beat2 = sb2 * sb2 * sb2 * sb2 * sb2 * sb2;
        float ripe = stage >= 2 ? 1.0F : 0.0F;
        float grow = stage == 0 ? 0.45F : stage == 1 ? 0.72F : 1.0F;
        float breath = Mth.sin(age * 0.08F) * 0.025F;
        float sxz = grow * (1.0F + ripe * (beat * 0.08F + beat2 * 0.04F) + breath + agit * 0.05F * Mth.sin(age * 2.7F));
        // 다 자란 알은 크기 0.66블록 — 블록 안에 들어가게 전체를 0.95배
        float sy = grow * (1.0F + ripe * (beat * 0.05F - beat2 * 0.02F) + breath * 0.8F);

        var dispatcher = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        var models = Minecraft.getInstance().getModelManager();
        VertexConsumer vc = buffers.getBuffer(Sheets.cutoutBlockSheet());

        pose.pushPose();
        pose.translate(0.5, 0.03, 0.5);                                         // 살 둔덕 위
        pose.mulPose(new Quaternionf().rotateY((seed % 360) * Mth.DEG_TO_RAD));
        pose.mulPose(new Quaternionf().rotateZ(agit * (0.12F * Mth.sin(age * 3.1F) + 0.05F * Mth.sin(age * 5.3F))));
        pose.mulPose(new Quaternionf().rotateX(agit * 0.10F * Mth.sin(age * 2.6F + 1.0F)));
        pose.scale(sxz, sy, sxz);

        draw(dispatcher, models.getModel(ROOTS), pose, vc, state, light, overlay);     // 밑동의 촉수 발

        for (int q = 0; q < 4; q++) {                                         // 껍질 4장
            pose.pushPose();
            if (open > 0.0F) {
                float phi = q * Mth.HALF_PI + Mth.PI / 4.0F;
                float px = Mth.cos(phi) * R * 0.6F, pz = Mth.sin(phi) * R * 0.6F;
                pose.translate(px, 0, pz);
                pose.mulPose(new Quaternionf().rotateAxis(-open * 1.2F, -Mth.sin(phi), 0.0F, Mth.cos(phi)));
                pose.translate(-px, 0, -pz);
            } else if (agit > 0.0F) {                                         // 몸부림: 껍질 조각이 따로따로 들썩임
                pose.translate(0, Math.max(0.0F, Mth.sin(age * 4.0F + q * 1.7F)) * 0.012F * agit, 0);
            }
            draw(dispatcher, models.getModel(PETALS[q]), pose, vc, state, light, overlay);
            pose.popPose();
        }

        pose.pushPose();                                                       // 빛나는 체액 덩어리: 터지면 꺼져 내려앉음
        pose.scale(1.0F - open * 0.2F, 1.0F - open * 0.55F, 1.0F - open * 0.2F);
        draw(dispatcher, models.getModel(CORE), pose, vc, state, LightTexture.FULL_BRIGHT, overlay);
        pose.popPose();

        float es = stage == 3 ? Math.max(0.0F, 1.0F - Math.max(0.0F, burst - 0.35F) * 1.6F) : 1.0F;
        if (es > 0.01F) {                                                      // 새끼: 꿈틀대다가 솟아올라 빠져나감
            pose.pushPose();
            pose.translate(0, 0.2F + open * 0.25F, 0);
            pose.mulPose(new Quaternionf().rotateY(Mth.sin(age * 0.05F) * 0.3F + agit * Mth.sin(age * 2.0F) * 0.6F));
            pose.scale(es, es, es);
            pose.translate(0, -0.2F, 0);
            draw(dispatcher, models.getModel(EMBRYO), pose, vc, state, light, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    private static void draw(net.minecraft.client.renderer.block.ModelBlockRenderer r, BakedModel model, PoseStack pose, VertexConsumer vc,
                             BlockState state, int light, int overlay) {
        r.renderModel(pose.last(), vc, state, model, 1.0F, 1.0F, 1.0F, light, overlay, ModelData.EMPTY, RenderType.cutout());
    }

    @Override
    public AABB getRenderBoundingBox(InfestedEggBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1.0);
    }
}
