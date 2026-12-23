package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.SmokeConfig;
import com.example.encroach.item.ModItems;
import com.example.encroach.smoke.SmokeTimeline;
import com.example.encroach.smoke.Smoking;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.inventory.InventoryMenu;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 담배 클라 연출 (시간표: SmokeTimeline, 서버 진행: Smoking).
 *  1인칭: 바닐라 손 대신 직접 그림 — 갑을 털어 한 개비를 입술로 뽑음 → 라이터(뚜껑 · 부싯돌 · 불꽃) / 성냥을 불 끝에 댐 → 집어넣음
 *         → 입에서 손가락으로 옮겨 잡고 천천히 3~4 모금 (들이마실 때 입으로, 내뿜을 때 연기) → 손끝으로 튕겨 버림
 *         팔 = 바닐라 renderPlayerArm 과 같은 변환 + PlayerRenderer.renderRightHand, 소품 = 손에 든 아이템과 같은 변환 + 소품 모델
 *  손 = 바닐라 손(팔 상자 끝 = 주먹, 스킨 그대로) — 소품은 바닐라 아이템처럼 주먹 끝에서 나옴 (담배는 손끝 사이로 위 · 손등 쪽, 갑 · 라이터 · 성냥갑은 세워 쥠, 성냥은 엄지 쪽 모서리)
 *  팔 = 관절 팔: 위팔(어깨 → 팔꿈치) + 아래팔(팔꿈치 → 손끝, 손과 한 몸), 스킨 팔 위 · 아래 반을 나눠 씀
 *  3인칭: 1인칭 소품의 맞출 점(필터 · 불꽃 · 성냥 머리 …)을 입술 기준으로 몸에 옮겨 그 자리에 손 · 아래팔 · 소품을 두고, 위팔이 어깨에서 팔꿈치로 이어짐 (PlayerModelMixin · ItemInHandLayerMixin)
 *  불: 바닐라 불 텍스처(block/fire_0) 십자 판 · 연기: 흰 연기만(불 끝 · 내뿜을 때)
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class SmokeClient {
    private SmokeClient() {}

    private record Sess(long st, int n, boolean m, int x, long o) {}
    private static final Map<Integer, Sess> SESS = new HashMap<>();

    public static void receive(CompoundTag t) {
        int id = t.getInt("id");
        if (t.getBoolean("end")) { SESS.remove(id); Smoking.CLIENT_BUSY.remove(id); return; }
        SESS.put(id, new Sess(t.getLong("st"), t.getInt("n"), t.getBoolean("m"), t.getInt("x"), t.getLong("o")));
        Smoking.CLIENT_BUSY.add(id);
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) { SESS.clear(); Smoking.CLIENT_BUSY.clear(); }

    // ================================================================ 소품 모델 (models/item/smoke_*.json, 따로 불러옴)
    private static final String[] PROPS;
    static {
        java.util.List<String> l = new java.util.ArrayList<>();
        for (int i = 0; i < 5; i++) { l.add("smoke_cig_" + i); l.add("smoke_ember_" + i); l.add("smoke_ash_" + i); }
        for (int i = 0; i < 3; i++) l.add("smoke_packcig_" + i);
        for (int i = 0; i < 3; i++) l.add("smoke_tray_" + i);
        l.addAll(java.util.List.of("smoke_butt", "smoke_lighter", "smoke_lighter_open", "smoke_flame", "smoke_match", "smoke_match_flame", "smoke_match_burnt", "smoke_matchbox", "smoke_pack"));
        PROPS = l.toArray(String[]::new);
    }
    private static final Map<String, ModelResourceLocation> MRL = new HashMap<>();
    private static ModelResourceLocation mrl(String n) { return MRL.computeIfAbsent(n, k -> ModelResourceLocation.standalone(EncroachMod.id("item/" + k))); }
    public static void registerModels(Consumer<ModelResourceLocation> reg) { for (String n : PROPS) reg.accept(mrl(n)); }

    private static ItemStack stack;
    /** 소품 하나 그리기 (모델 JSON 의 display 변환 적용 → -0.5 이동은 ItemRenderer 가 함) */
    public static void drawProp(PoseStack ps, MultiBufferSource buf, String name, ItemDisplayContext ctx, boolean left, int light) {
        Minecraft mc = Minecraft.getInstance();
        if (stack == null) stack = new ItemStack(ModItems.CIGARETTE_PACK.get());
        mc.getItemRenderer().render(stack, ctx, left, ps, buf, light, OverlayTexture.NO_OVERLAY, mc.getModelManager().getModel(mrl(name)));
    }

    // ================================================================ 지금 상태
    /** ph: 0 꺼내기·불붙이기 · 1 모금 · 2 버리기 · 3 끝남. r/l = 손 자세, ri/li = 손에 든 소품, cig = 담배 자리(none/pack/mouth/R),
     *  rIt/lIt + gt = 쥐는 모양을 고를 소품 바뀜 목록과 그 시각 */
    private record St(int ph, float t, float lt, boolean lit, int L, float[] r, float[] l, String ri, String li, String cig, SmokeTimeline.Intro in,
                      List<SmokeTimeline.Ev> rIt, List<SmokeTimeline.Ev> lIt, float gt) {}

    private static St state(Sess s, float now) {
        SmokeTimeline tl = SmokeTimeline.get();
        SmokeTimeline.Intro in = tl.intro(s.m);
        long os = tl.outroStart(s.st, s.n, s.m, s.x, s.o);
        float burn = tl.burn(s.st, s.n, s.m, s.x, s.o, now);
        float raw = now - s.st;
        float loop = in.loopLocal(raw, s.x);                                     // 헛긋기 중이면 그 안 시간
        float t = in.map(raw, s.x);                                              // 시간표 시간
        float[] off = tl.poses.get("OFF");
        if (now >= os + tl.outroLen) return new St(3, t, 0, true, 4, off, off, "none", "none", "none", in, SmokeTimeline.NONE, SmokeTimeline.NONE, 0);
        if (now >= os) {
            float lt = now - os;
            boolean held = lt < tl.release;
            return new St(2, t, lt, true, lvl(burn), tl.track(tl.outroR, lt), off, held ? "cig" : "none", "none", held ? "R" : "none", in,
                    tl.outroItems(), SmokeTimeline.NONE, lt);
        }
        if (t < in.len) {
            boolean lit = t >= in.lit;
            float[] r = loop >= 0 ? tl.track(in.restrikeR, loop) : tl.track(in.r, t);
            return new St(0, t, t, lit, lit ? lvl(burn) : 0, r, tl.track(in.l, t),
                    SmokeTimeline.step(in.ritem, t), SmokeTimeline.step(in.litem, t), SmokeTimeline.step(in.cig, t), in, in.ritem, in.litem, t);
        }
        float lt = (t - in.len) % tl.puffLen;
        return new St(1, t, lt, true, lvl(burn), tl.track(tl.puffR, lt), off, "cig", "none", "R", in, SmokeTimeline.CIG_ONLY, SmokeTimeline.NONE, lt);
    }
    private static int lvl(float burn) { return Math.min(4, (int) (burn * 4.999F)); }

    /** 입에 대고 있는가 (연기 위치 · 대신 계산용) */
    private static boolean atMouth(St st) {
        SmokeTimeline tl = SmokeTimeline.get();
        if (st.ph == 0) return st.t >= 34 && st.t < 46;
        return st.ph == 1 && st.lt >= tl.inhale[0] - 6 && st.lt <= tl.inhale[1] + 6;
    }
    private static boolean exhaling(St st) {
        SmokeTimeline tl = SmokeTimeline.get();
        int[] fe = st.in.firstExhale;
        if (st.ph < 2 && st.t >= fe[0] && st.t < fe[1]) return true;           // 첫 모금 (불붙인 뒤)
        return st.ph == 1 && st.lt >= tl.exhale[0] && st.lt < tl.exhale[1];
    }
    /** 피우는 동안 손에 든 아이템(갑)은 그리지 않음 — 손 · 소품을 직접 그림 (ItemInHandLayerMixin) */
    public static boolean hidesHeld(LivingEntity e) { return SESS.containsKey(e.getId()); }

    // ================================================================ 1인칭: 손 기준 틀
    private static final Matrix4f MX = new Matrix4f().scaling(-1, 1, 1);
    /** 기본 방향 C: 손가락 위(+y) · 손바닥이 화면 가운데(-x) · 손 앞(-z 엄지 쪽)이 나를 봄 */
    private static final Matrix4f C = new Matrix4f(-1, 0, 0, 0, 0, 1, 0, 0, 0, 0, -1, 0, 0, 0, 0, 1);

    /** 손 자세 → 주먹 틀 (시점 공간). f = 1 오른손, -1 왼손(거울) */
    private static Matrix4f hand(float[] k, int f) {
        Matrix4f m = new Matrix4f().translation(k[0], k[1], k[2])
                .rotateY(k[4] * Mth.DEG_TO_RAD).rotateX(k[3] * Mth.DEG_TO_RAD).rotateZ(k[5] * Mth.DEG_TO_RAD).mul(C);
        return f > 0 ? m : new Matrix4f(MX).mul(m).mul(MX);
    }
    /** 주먹 틀 → 소품 자리 (anim_build.py 의 grip, 이름 앞부분이 가장 길게 맞는 것) */
    private static Matrix4f grip(String name, int f) {
        SmokeTimeline tl = SmokeTimeline.get();
        float[] g = null; int best = -1;
        for (var en : tl.grip.entrySet()) if (name.startsWith(en.getKey()) && en.getKey().length() > best) { g = en.getValue(); best = en.getKey().length(); }
        if (g == null) return new Matrix4f();
        Matrix4f m = new Matrix4f().translation(g[0] / 16F, g[1] / 16F, g[2] / 16F)
                .rotateY(g[4] * Mth.DEG_TO_RAD).rotateX(g[3] * Mth.DEG_TO_RAD).rotateZ(g[5] * Mth.DEG_TO_RAD).scale(g[6]);
        return f > 0 ? m : new Matrix4f(MX).mul(m).mul(MX);
    }
    /** 주먹 틀 H 에 소품 하나 */
    private static void prop(PoseStack ps, MultiBufferSource buf, Matrix4f h, String name, int f, int light) {
        ps.pushPose();
        ps.mulPose(h);
        ps.mulPose(grip(name, f));
        drawProp(ps, buf, name, ItemDisplayContext.NONE, false, light);
        ps.popPose();
    }

    // ================================================================ 관절 팔 (요구 #174): 위팔(어깨 → 팔꿈치) + 아래팔(팔꿈치 → 손끝, 손과 한 몸) — 스킨 팔 위 · 아래 반을 나눠 씀
    /** 주먹 틀에서 팔꿈치 (px) · 1인칭 어깨 (시점 공간, 오른손 기준, 화면 밖) */
    private static final float ELBOW_Y = -4.5F;
    private static final Vector3f SHOULDER_FP = new Vector3f(0.55F, -0.8F, 0.1F);
    /** [왼손?][얇은 팔?] → {위팔, 아래팔, 위 소매, 아래 소매} (위팔 상자 y -2..5, 아래팔 상자 y -5..+1) */
    private static final ModelPart[][][] JOINT = new ModelPart[2][2][];
    private static ModelPart[] joint(boolean left, boolean slim) {
        ModelPart[] j = JOINT[left ? 1 : 0][slim ? 1 : 0];
        if (j != null) return j;
        int w = slim ? 3 : 4, au = left ? 32 : 40, av = left ? 48 : 16, su = left ? 48 : 40, sv = left ? 48 : 32;
        float x0 = -w / 2F;
        MeshDefinition mesh = new MeshDefinition(); PartDefinition r = mesh.getRoot();
        r.addOrReplaceChild("upper", CubeListBuilder.create().texOffs(au, av).addBox(x0, -2, -2, w, 7, 4), PartPose.ZERO);
        r.addOrReplaceChild("lower", CubeListBuilder.create().texOffs(au, av + 6).addBox(x0, -5, -2, w, 6, 4), PartPose.ZERO);
        r.addOrReplaceChild("upperS", CubeListBuilder.create().texOffs(su, sv).addBox(x0, -2, -2, w, 7, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25F)), PartPose.ZERO);
        r.addOrReplaceChild("lowerS", CubeListBuilder.create().texOffs(su, sv + 6).addBox(x0, -5, -2, w, 6, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25F)), PartPose.ZERO);
        ModelPart root = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        j = new ModelPart[]{root.getChild("upper"), root.getChild("lower"), root.getChild("upperS"), root.getChild("lowerS")};
        JOINT[left ? 1 : 0][slim ? 1 : 0] = j;
        return j;
    }
    /** 아래팔 + 손: 주먹 틀 h 에 그대로 */
    private static void lowerArm(PoseStack ps, MultiBufferSource buf, Matrix4f h, int f, AbstractClientPlayer p, int light) {
        ModelPart[] j = joint(f < 0, p.getSkin().model() == PlayerSkin.Model.SLIM);
        ResourceLocation skin = p.getSkin().texture();
        ps.pushPose();
        ps.mulPose(h);
        j[1].render(ps, buf.getBuffer(RenderType.entitySolid(skin)), light, OverlayTexture.NO_OVERLAY);
        if (p.isModelPartShown(f > 0 ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE))
            j[3].render(ps, buf.getBuffer(RenderType.entityTranslucent(skin)), light, OverlayTexture.NO_OVERLAY);
        ps.popPose();
    }
    /** 위팔: 틀 u(원점 = 어깨, +y = 팔꿈치 쪽) 에 길이 len(px) 로 늘이거나 줄여 (상자 -2..5 → -2..len+1) */
    private static void upperArm(PoseStack ps, MultiBufferSource buf, Matrix4f u, float len, int f, AbstractClientPlayer p, int light) {
        ModelPart[] j = joint(f < 0, p.getSkin().model() == PlayerSkin.Model.SLIM);
        ResourceLocation skin = p.getSkin().texture();
        ps.pushPose();
        ps.mulPose(u);
        ps.translate(0, -2 / 16F, 0); ps.scale(1, (len + 3) / 7F, 1); ps.translate(0, 2 / 16F, 0);
        j[0].render(ps, buf.getBuffer(RenderType.entitySolid(skin)), light, OverlayTexture.NO_OVERLAY);
        if (p.isModelPartShown(f > 0 ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE))
            j[2].render(ps, buf.getBuffer(RenderType.entityTranslucent(skin)), light, OverlayTexture.NO_OVERLAY);
        ps.popPose();
    }
    /** 어깨 s → 팔꿈치 e 위팔 틀 (x 축은 손 x 축 xref 를 맞춤) */
    private static Matrix3f upperRot(Vector3f s, Vector3f e, Vector3f xref) {
        Vector3f y = new Vector3f(e).sub(s).normalize();
        Vector3f x = new Vector3f(xref).sub(new Vector3f(y).mul(xref.dot(y))).normalize();
        return new Matrix3f(x, y, new Vector3f(x).cross(y));
    }
    /** 1인칭 관절 팔: 아래팔은 주먹 틀 그대로, 위팔은 팔꿈치에서 화면 밖 어깨로 */
    private static void arm(PoseStack ps, MultiBufferSource buf, Matrix4f h, int f, AbstractClientPlayer p, int light) {
        lowerArm(ps, buf, h, f, p, light);
        Vector3f e = h.transformPosition(new Vector3f(0, ELBOW_Y / 16F, 0));
        Vector3f s = new Vector3f(SHOULDER_FP.x * f, SHOULDER_FP.y, SHOULDER_FP.z);
        Matrix4f u = new Matrix4f(upperRot(s, e, h.getColumn(0, new Vector3f()).normalize())).setTranslation(s.x, s.y, s.z);
        upperArm(ps, buf, u, new Vector3f(e).sub(s).length() * 16, f, p, light);
    }
    /** 팔 ModelPart 를 지금 틀에 그대로(회전 · 위치 0) 그리고 되돌림 */
    private static void renderPart(PoseStack ps, MultiBufferSource buf, ModelPart a, ModelPart sl, AbstractClientPlayer p, int f, int light) {
        float x = a.x, y = a.y, z = a.z, xr = a.xRot, yr = a.yRot, zr = a.zRot;
        float sx = sl.x, sy = sl.y, sz = sl.z, sxr = sl.xRot, syr = sl.yRot, szr = sl.zRot;
        boolean av = a.visible, sv = sl.visible;
        a.setPos(0, 0, 0); a.setRotation(0, 0, 0); a.visible = true;
        sl.setPos(0, 0, 0); sl.setRotation(0, 0, 0); sl.visible = true;
        ModelPart alo = PlayerJoints.lower(a), slo = PlayerJoints.lower(sl);                // 팔꿈치는 곧게 (관절 모델)
        float ae = alo == null ? 0 : alo.xRot, se = slo == null ? 0 : slo.xRot;
        if (alo != null) alo.xRot = 0;
        if (slo != null) slo.xRot = 0;
        ResourceLocation skin = p.getSkin().texture();
        a.render(ps, buf.getBuffer(RenderType.entitySolid(skin)), light, OverlayTexture.NO_OVERLAY);
        if (p.isModelPartShown(f > 0 ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE))
            sl.render(ps, buf.getBuffer(RenderType.entityTranslucent(skin)), light, OverlayTexture.NO_OVERLAY);
        a.setPos(x, y, z); a.setRotation(xr, yr, zr); a.visible = av;
        sl.setPos(sx, sy, sz); sl.setRotation(sxr, syr, szr); sl.visible = sv;
        if (alo != null) alo.xRot = ae;
        if (slo != null) slo.xRot = se;
    }

    // ================================================================ 불: 바닐라 불 텍스처(block/fire_0, 움직임 그대로)를 십자 판 두 장으로
    private static final ResourceLocation FIRE = ResourceLocation.withDefaultNamespace("block/fire_0");
    /** 소품 name 의 모델 좌표(px) x0~x1 · y0~y1 에 불꽃 (가운데 z/x = 8) */
    private static void flame(PoseStack ps, MultiBufferSource buf, Matrix4f h, String name, int f, float x0, float x1, float y0, float y1, float time) {
        TextureAtlasSprite sp = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(FIRE);
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        float flick = 0.88F + 0.12F * Mth.sin(time * 1.7F) * Mth.sin(time * 0.63F + 1.3F);     // 일렁임
        float top = y0 + (y1 - y0) * flick, half = (x1 - x0) / 2 * (0.94F + 0.06F * Mth.sin(time * 2.3F));
        ps.pushPose();
        ps.mulPose(h);
        ps.mulPose(grip(name, f));
        ps.translate(-0.5F, -0.5F, -0.5F);
        PoseStack.Pose pose = ps.last();
        float u0 = sp.getU0(), u1 = sp.getU1(), v0 = sp.getV0(), v1 = sp.getV1();
        float c = 8 / 16F, a = (8 - half) / 16F, b = (8 + half) / 16F, lo = y0 / 16F, hi = top / 16F;
        fv(vc, pose, a, lo, c, u0, v1); fv(vc, pose, b, lo, c, u1, v1); fv(vc, pose, b, hi, c, u1, v0); fv(vc, pose, a, hi, c, u0, v0);
        fv(vc, pose, c, lo, a, u0, v1); fv(vc, pose, c, lo, b, u1, v1); fv(vc, pose, c, hi, b, u1, v0); fv(vc, pose, c, hi, a, u0, v0);
        ps.popPose();
    }
    private static void fv(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v) {
        vc.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    // ================================================================ 한 손 그리기 (1인칭 · 3인칭 공용): 손 + 든 소품
    /** 담배 불 끝 (연기 나는 곳) — 그릴 때마다 세계 좌표로 적어 둠 */
    private static final Map<Integer, Vec3> TIP = new HashMap<>();
    private static final Map<Integer, Long> TIP_AT = new HashMap<>();
    private static final Vector3f CIG_TIP = new Vector3f(13.2F / 16F - 0.5F, 0, 0);

    private static void drawSide(PoseStack ps, MultiBufferSource buf, Matrix4f h, int f, St st, String item, int light, float time) {
        SmokeTimeline tl = SmokeTimeline.get();
        SmokeTimeline.Intro in = st.in;
        float tt = st.t;
        switch (item) {
            case "pack" -> {
                prop(ps, buf, h, "smoke_pack", f, light);
                if ("pack".equals(st.cig)) prop(ps, buf, h, "smoke_packcig_" + Math.min(2, (int) tl.track(in.out, tt)[0]), f, light);
            }
            case "lighter" -> {
                boolean open = in.lid != null && tl.track(in.lid, tt)[0] > 0.5F;
                prop(ps, buf, h, open ? "smoke_lighter_open" : "smoke_lighter", f, light);
                if (tl.track(in.flame, tt)[0] > 0.5F) flame(ps, buf, h, "smoke_flame", f, 6.4F, 9.6F, 9.3F, 14.2F, time);
            }
            case "match" -> {
                prop(ps, buf, h, "smoke_match", f, light);
                if (tl.track(in.flame, tt)[0] > 0.5F) flame(ps, buf, h, "smoke_match_flame", f, 6.6F, 9.4F, 11.3F, 15.6F, time);
            }
            case "match_burnt" -> prop(ps, buf, h, "smoke_match_burnt", f, light);
            case "matchbox" -> {
                prop(ps, buf, h, "smoke_matchbox", f, light);
                int d = in.tray == null ? 0 : Math.min(2, (int) (tl.track(in.tray, tt)[0] + 0.5F));
                prop(ps, buf, h, "smoke_tray_" + d, f, light);
            }
            case "cig" -> cig(ps, buf, h, f, st, light);
            default -> {}
        }
    }
    private static void cig(PoseStack ps, MultiBufferSource buf, Matrix4f h, int f, St st, int light) {
        prop(ps, buf, h, "smoke_cig_" + st.L, f, light);
        if (st.lit) {
            prop(ps, buf, h, "smoke_ember_" + st.L, f, LightTexture.FULL_BRIGHT);
            prop(ps, buf, h, "smoke_ash_" + st.L, f, light);
        }
    }
    /** 담배 불 끝: 지금 PoseStack 기준 위치 */
    private static Vector3f tipLocal(PoseStack ps, Matrix4f h, int f) {
        return new Matrix4f(ps.last().pose()).mul(h).mul(grip("smoke_cig", f)).transformPosition(new Vector3f(CIG_TIP));
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return;
        Sess s = SESS.get(p.getId());
        if (s == null) return;
        e.setCanceled(true);                                                     // 두 손 모두 바닐라 대신
        if (e.getHand() != InteractionHand.MAIN_HAND) return;
        float now = mc.level.getGameTime() + e.getPartialTick();
        St st = state(s, now);
        if (st.ph == 3 || !(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) return;
        SmokeTimeline tl = SmokeTimeline.get();
        PoseStack ps = e.getPoseStack();
        MultiBufferSource buf = e.getMultiBufferSource();
        int light = e.getPackedLight();
        int main = p.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;                // 왼손잡이면 좌우를 통째로 바꿈
        ResourceLocation skin = p.getSkin().texture();
        Vector3f tip = null;

        for (int side = 0; side < 2; side++) {
            float[] k = side == 0 ? st.r : st.l;
            if (k[1] < -1.2F) continue;                                           // 화면 밖
            String item = side == 0 ? st.ri : st.li;
            int f = side == 0 ? main : -main;
            Matrix4f h = hand(k, f);
            arm(ps, buf, h, f, p, light);
            drawSide(ps, buf, h, f, st, item, light, now);
            if ("cig".equals(item)) tip = tipLocal(ps, h, f);
        }
        if ("mouth".equals(st.cig)) {                                             // 입술에 문 담배 (손 없음)
            Matrix4f h = hand(tl.poses.get("MOUTH_CIG"), main);
            cig(ps, buf, h, main, st, light);
            tip = tipLocal(ps, h, main);
        }
        if (tip != null) {                                                        // 시점 공간 → 세계
            Camera cam = mc.gameRenderer.getMainCamera();
            Vector3f lk = cam.getLookVector(), up = cam.getUpVector(), lf = cam.getLeftVector();
            Vec3 w = cam.getPosition().add(-lf.x * tip.x + up.x * tip.y - lk.x * tip.z, -lf.y * tip.x + up.y * tip.y - lk.y * tip.z, -lf.z * tip.x + up.z * tip.y - lk.z * tip.z);
            TIP.put(p.getId(), w); TIP_AT.put(p.getId(), mc.level.getGameTime());
        }
    }

    /** 피우는 동안 공격 · 사용 막음 (손이 바쁨) */
    @SubscribeEvent
    public static void interact(InputEvent.InteractionKeyMappingTriggered e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null && SESS.containsKey(p.getId())) { e.setCanceled(true); e.setSwingHand(false); }
    }

    // ================================================================ 연기 (흰 연기만) · 정리
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        long now = mc.level.getGameTime();
        SmokeTimeline tl = SmokeTimeline.get();
        var it = SESS.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            Sess s = en.getValue();
            if (now > tl.end(s.st, s.n, s.m, s.x, s.o) + 100) { Smoking.CLIENT_BUSY.remove(en.getKey()); TIP.remove(en.getKey()); it.remove(); continue; }   // 끝 소식을 못 받았을 때
            if (!(mc.level.getEntity(en.getKey()) instanceof Player p)) continue;
            St st = state(s, now);
            if (st.ph == 3) continue;
            Vec3 look = p.getViewVector(1);
            Vec3 right = new Vec3(-look.z, 0, look.x).normalize().scale(p.getMainArm() == HumanoidArm.RIGHT ? 1 : -1);
            Vec3 mouth = p.getEyePosition().add(look.scale(0.3)).add(0, -0.13, 0);
            boolean showCig = "mouth".equals(st.cig) || "R".equals(st.cig);
            int every = SmokeConfig.TIP_EVERY.get();
            if (st.lit && showCig && every > 0 && now % every == 0) {           // 불 끝에서 가늘게 피어오름
                Long at = TIP_AT.get(p.getId());
                Vec3 tip = at != null && now - at <= 2 ? TIP.get(p.getId())       // 방금 그린 담배 끝
                        : atMouth(st) || "mouth".equals(st.cig) ? mouth.add(look.scale(0.2)) : p.getEyePosition().add(look.scale(0.5)).add(right.scale(0.3)).add(0, -0.1, 0);
                var r = p.getRandom();
                mc.level.addParticle(ParticleTypes.WHITE_SMOKE, tip.x, tip.y, tip.z, (r.nextFloat() - 0.5) * 0.004, 0.012 + r.nextFloat() * 0.006, (r.nextFloat() - 0.5) * 0.004);
            }
            if (exhaling(st)) {                                                   // 내뿜음: 입 앞에서 앞 · 위로 흘러가며 퍼짐 (영상처럼 고개 들고 위로)
                int[] fe = st.in.firstExhale;
                boolean first = st.t >= fe[0] && st.t < fe[1];
                float u = first ? (st.t - fe[0]) / (float) (fe[1] - fe[0]) : (st.lt - tl.exhale[0]) / (float) (tl.exhale[1] - tl.exhale[0]);
                double sp = 0.07 * (1 - u) + 0.01;
                for (int i = 0; i < SmokeConfig.EXHALE_PER_TICK.get(); i++) {
                    Vec3 o = mouth.add(look.scale(0.15));
                    var r = p.getRandom();
                    mc.level.addParticle(ParticleTypes.WHITE_SMOKE, o.x, o.y, o.z,
                            look.x * sp + (r.nextFloat() - 0.5) * 0.02, look.y * sp + 0.02 + r.nextFloat() * 0.012, look.z * sp + (r.nextFloat() - 0.5) * 0.02);
                }
            }
        }
    }

    // ================================================================ 3인칭: 1인칭과 같은 소품 자리를 몸에 옮김 (바닐라 관절 팔 IK, preview3p 와 같은 계산)
    /** 1인칭 입술 · 3인칭에서 그 점(시점 공간 단위), 입술 기준으로 줄이는 배율 x · y · z */
    private static final Vector3f MOUTH_FP = new Vector3f(0, -0.16F, -0.2F), MOUTH_TP = new Vector3f(0, -0.13F, -0.25F), SQ = new Vector3f(0.85F, 0.8F, 0.5F);
    /** 입에 문 담배 끝 가까이(블록)는 줄이지 않음 — 라이터 · 성냥 불이 담배 끝에 닿게 */
    private static final float TIP_R = 0.15F, S_PX = 16 / 0.9375F, EYE_Y = -3.65F;
    private static final Matrix3f MV = new Matrix3f().scaling(-1, -1, 1);
    private static Vector3f tipFp, tipTp;
    /** 손에 든 소품의 맞출 점: 소품 이름 · 모델 점(px) */
    private static final Map<String, Object[]> ANCHOR = Map.of(
            "cig", new Object[]{"smoke_cig_0", new Vector3f(3.3F, 8, 8)}, "lighter", new Object[]{"smoke_flame", new Vector3f(8, 10.6F, 8)},
            "match", new Object[]{"smoke_match", new Vector3f(8, 11.6F, 8)}, "match_burnt", new Object[]{"smoke_match", new Vector3f(8, 11.6F, 8)},
            "pack", new Object[]{"smoke_packcig_2", new Vector3f(7.9F, 13.4F, 8.1F)}, "matchbox", new Object[]{"smoke_matchbox", new Vector3f(8, 8, 8)});
    /** 소품 모델 점 → 주먹 틀 (블록) */
    private static Vector3f anchorAt(String name, Vector3f p, int f) {
        return grip(name, f).transformPosition(new Vector3f(p).div(16).sub(0.5F, 0.5F, 0.5F));
    }
    private static Vector3f anchorLocal(String item, int f) {
        Object[] a = ANCHOR.get(item);
        return a == null ? new Vector3f() : anchorAt((String) a[0], (Vector3f) a[1], f);
    }
    /** 1인칭 시점 공간 점(블록) → 3인칭 머리 틀 모델 px */
    private static Vector3f tpPoint(Vector3f v) {
        if (tipFp == null) {
            Matrix4f hm = hand(SmokeTimeline.get().poses.get("MOUTH_CIG"), 1);
            Vector3f fil = hm.transformPosition(anchorAt("smoke_cig_0", new Vector3f(3.3F, 8, 8), 1));
            tipFp = hm.transformPosition(anchorAt("smoke_cig_0", new Vector3f(13.2F, 8, 8), 1));
            tipTp = new Vector3f(fil).sub(MOUTH_FP).mul(SQ).add(MOUTH_TP).add(new Vector3f(tipFp).sub(fil));
        }
        Vector3f q = new Vector3f(v).sub(MOUTH_FP).mul(SQ).add(MOUTH_TP);
        float w = Math.max(0, 1 - new Vector3f(v).sub(tipFp).length() / TIP_R);
        if (w > 0) q.mul(1 - w).add(new Vector3f(v).sub(tipFp).add(tipTp).mul(w));
        return new Vector3f(-q.x * S_PX, -q.y * S_PX + EYE_Y, q.z * S_PX);
    }

    /** 3인칭 팔 = PlayerJoints 로 나눈 바닐라 팔 (어깨 회전 중심 → 팔꿈치 4px, 팔꿈치 → 주먹 가운데 5px) */
    private static final float L1 = 4F, L2 = 5F;
    /** fist = 손 · 소품 틀(모델 단위 = px/16, 회전 = 아래팔), ru = 위팔 회전, rl = 아래팔(손) 회전 */
    private record Third(Matrix4f fist, Matrix3f ru, Matrix3f rl) {}

    /** 두 마디 팔 IK (요구 #176, preview3p.tp_ik 와 같은 계산). 바닐라 팔은 손목이 없어 손 회전 = 아래팔 회전:
     *  팔꿈치는 어깨(4px) · 주먹(5px) 두 구가 만나는 원 위에서 1인칭 아래팔 방향에 가장 가까운 점(+ 아래 · 바깥으로 조금),
     *  아래팔 회전은 1인칭 손 회전을 그 방향으로 가장 작게 돌린 것 — 소품도 같은 회전으로 그려 손에 붙고, 맞출 점(불 · 필터)은 반복으로 다시 맞춤 */
    private static Third third(PlayerModel<?> m, float[] k, int f, String item, boolean slim) {
        Matrix4f hf = hand(k, f);
        Vector3f a16 = anchorLocal(item, f);
        Matrix3f head = new Matrix3f().rotationZYX(m.head.zRot, m.head.yRot, m.head.xRot);
        Vector3f at = head.transform(tpPoint(hf.transformPosition(new Vector3f(a16)))).add(m.head.x, m.head.y, m.head.z);
        Matrix3f R = new Matrix3f(head).mul(MV).mul(hf.get3x3(new Matrix3f()));
        Vector3f a = new Vector3f(a16).mul(16), yR = R.getColumn(1, new Vector3f());
        ModelPart arm = f > 0 ? m.rightArm : m.leftArm;
        Vector3f S = new Vector3f(arm.x, arm.y, arm.z), c = new Vector3f(-f * (slim ? 0.5F : 1F), 0, 0);
        Vector3f pole = new Vector3f(-0.6F * f, 1, 0.45F).normalize();                 // 팔꿈치 자연 방향: 아래 · 바깥 · 조금 뒤 (요구 #192)
        Vector3f dflt = new Vector3f(0, 0.55F, -0.85F).normalize();                   // 주먹이 어깨에 붙을 때 기준 방향: 앞 · 조금 아래
        Matrix3f Rl = new Matrix3f(R);
        Vector3f E = new Vector3f(), Tb = new Vector3f();
        for (int it = 0; it < 8; it++) {
            Vector3f T = new Vector3f(at).sub(Rl.transform(new Vector3f(a))).sub(Rl.transform(new Vector3f(c)));   // 주먹 높이의 뼈 줄 점
            Vector3f dn = new Vector3f(T).sub(S);
            float D = dn.length();
            if (D < DMIN + 2) dn.add(new Vector3f(dflt).mul(DMIN + 2 - D));          // 어깨 가까이선 방향이 흔들리지 않게 앞 · 아래로 밂
            dn.normalize();
            D = Mth.clamp(D, DMIN, L1 + L2 - 0.05F);                                   // 팔을 130° 넘게 접지 않음
            Tb.set(dn).mul(D).add(S);
            float ah = (L1 * L1 - L2 * L2 + D * D) / (2 * D), h = (float) Math.sqrt(Math.max(0, L1 * L1 - ah * ah));
            Vector3f C = new Vector3f(dn).mul(ah).add(S);
            Vector3f want = new Vector3f(T).sub(Rl.getColumn(1, new Vector3f()).mul(L2)).sub(C);
            want.sub(new Vector3f(dn).mul(want.dot(dn)));
            Vector3f pl = new Vector3f(pole).sub(new Vector3f(dn).mul(pole.dot(dn)));
            Vector3f v = new Vector3f(nz(want)).mul(0.30F).add(nz(pl));                  // 자연 방향을 주로, 1인칭 아래팔 방향은 조금만
            if (v.dot(v) < 1e-8F) v.set(nz(pl));
            v.normalize();
            E.set(v).mul(h).add(C);
            Vector3f dir = new Vector3f(Tb).sub(E).normalize();
            Rl = new Matrix3f().rotation(new Quaternionf().rotationTo(yR, dir)).mul(R);
        }
        Matrix3f Ru = upperArm(new Vector3f(E).sub(S), new Vector3f(Tb).sub(E), Rl.getColumn(0, new Vector3f()));
        Vector3f fist = Rl.transform(new Vector3f(c)).add(Tb);
        return new Third(new Matrix4f(Rl).setTranslation(fist.x / 16F, fist.y / 16F, fist.z / 16F), Ru, forearm(Ru, Rl));
    }
    /** 팔에 매이지 않은 소품 틀 (입에 문 담배): 1인칭 손 회전 그대로, 맞출 점만 3인칭 자리로 */
    private static Matrix4f ideal(PlayerModel<?> m, float[] k, int f, String item) {
        Matrix4f hf = hand(k, f);
        Vector3f a16 = anchorLocal(item, f);
        Matrix3f head = new Matrix3f().rotationZYX(m.head.zRot, m.head.yRot, m.head.xRot);
        Vector3f at = head.transform(tpPoint(hf.transformPosition(new Vector3f(a16)))).add(m.head.x, m.head.y, m.head.z);
        Matrix3f R = new Matrix3f(head).mul(MV).mul(hf.get3x3(new Matrix3f()));
        Vector3f o = at.sub(R.transform(new Vector3f(a16).mul(16)));
        return new Matrix4f(R).setTranslation(o.x / 16F, o.y / 16F, o.z / 16F);
    }
    /** 아래팔(손 포함) 상자 틀 (요구 #194): 방향은 손 회전 그대로, 비틀림은 팔꿈치 경첩축에서 ±35° 까지만 → 팔꿈치에서 아래팔이 꺾여 돌아간 것처럼 보이지 않음. 소품은 손 회전 그대로 */
    private static final float TWIST_MAX = (float) Math.toRadians(35);
    private static Matrix3f forearm(Matrix3f Ru, Matrix3f Rl) {
        Vector3f fo = Rl.getColumn(1, new Vector3f()).normalize();
        Vector3f xh = Ru.getColumn(0, new Vector3f());
        xh.sub(new Vector3f(fo).mul(xh.dot(fo)));
        if (xh.dot(xh) < 1e-8F) return new Matrix3f(Rl);
        xh.normalize();
        Vector3f xl = Rl.getColumn(0, new Vector3f());
        float tw = (float) Math.atan2(new Vector3f(xh).cross(xl).dot(fo), xh.dot(xl));
        tw = Mth.clamp(tw, -TWIST_MAX, TWIST_MAX);
        Vector3f x = new Vector3f(xh).mul(Mth.cos(tw)).add(new Vector3f(fo).cross(xh).mul(Mth.sin(tw))).normalize();
        return new Matrix3f(x, fo, new Vector3f(x).cross(fo));
    }
    /** 어깨 ~ 주먹 최소 거리 (px) — 팔꿈치 최대 약 130° */
    private static final float DMIN = 3.9F;
    /** 위팔 틀 (요구 #192): y = 어깨→팔꿈치, x = 팔꿈치 경첩축 (아래팔이 위팔 앞면 쪽으로 굽게). 거의 펴졌을 땐 손 쪽 x 로 이어 줌 → 소매가 휙 돌지 않음 */
    private static Matrix3f upperArm(Vector3f upv, Vector3f fov, Vector3f xref) {
        Vector3f up = new Vector3f(upv).normalize(), fo = new Vector3f(fov).normalize();
        Vector3f xr = new Vector3f(xref).sub(new Vector3f(up).mul(xref.dot(up)));
        if (xr.dot(xr) < 1e-8F) return frame(upv, xref);
        xr.normalize();
        Vector3f xh = new Vector3f(up).cross(fo);
        float sn = xh.length();
        Vector3f x;
        if (sn > 1e-4F) {
            xh.div(sn);
            if (new Vector3f(xh).cross(up).negate().dot(fo) < 0) xh.negate();
            if (xr.dot(xh) < 0) xr.negate();
            float w = Mth.clamp(((float) Math.toDegrees(Math.asin(Math.min(1, sn))) - 4) / 12F, 0, 1);
            x = new Vector3f(xh).mul(w).add(new Vector3f(xr).mul(1 - w)).normalize();
        } else x = xr;
        return new Matrix3f(x, up, new Vector3f(x).cross(up));
    }
    private static Vector3f nz(Vector3f v) { float l = v.length(); return l < 1e-6F ? new Vector3f() : new Vector3f(v).div(l); }
    /** y 축 = y, x 축 = xref 를 y 에 수직으로 */
    private static Matrix3f frame(Vector3f y, Vector3f xref) {
        Vector3f yy = new Vector3f(y).normalize();
        Vector3f x = new Vector3f(xref).sub(new Vector3f(yy).mul(xref.dot(yy)));
        if (x.dot(x) < 1e-8F) x.set(Math.abs(yy.x) < 0.9F ? 1 : 0, Math.abs(yy.x) < 0.9F ? 0 : 1, 0).sub(new Vector3f(yy).mul(Math.abs(yy.x) < 0.9F ? yy.x : yy.y));
        x.normalize();
        return new Matrix3f(x, yy, new Vector3f(x).cross(yy));
    }

    /** PlayerModelMixin: setupAnim 끝에서 — 피우는 중이면 바닐라 관절 팔(위팔 + 아래 마디)을 IK 로 굽혀 손을 소품 자리에 (3인칭에서만 보임) */
    public static void poseThird(PlayerModel<?> m, LivingEntity e, float age) {
        if (!(e instanceof AbstractClientPlayer p)) return;
        Sess s = SESS.get(e.getId());
        if (s == null) return;
        St st = state(s, e.level().getGameTime() + (age - Mth.floor(age)));
        if (st.ph == 3) return;
        int main = p.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        boolean slim = p.getSkin().model() == PlayerSkin.Model.SLIM;
        for (int side = 0; side < 2; side++) {
            float[] k = side == 0 ? st.r : st.l;
            if (k[1] < -1.2F) continue;                                           // 내린 손 = 바닐라 팔 그대로
            int f = side == 0 ? main : -main;
            ModelPart arm = f > 0 ? m.rightArm : m.leftArm, sl = f > 0 ? m.rightSleeve : m.leftSleeve;
            ModelPart alo = PlayerJoints.lower(arm), slo = PlayerJoints.lower(sl);
            if (!PlayerJoints.active() || alo == null) {                          // 1인칭 손 그리기 등: 바닐라 팔은 숨김 (1인칭 팔은 따로 그림)
                arm.visible = false; sl.visible = false;
                continue;
            }
            Third t = third(m, k, f, side == 0 ? st.ri : st.li, slim);
            float[] eu = zyx(t.ru), lu = zyx(new Matrix3f(t.ru).transpose().mul(t.rl));
            arm.setRotation(eu[0], eu[1], eu[2]); sl.copyFrom(arm);
            alo.setRotation(lu[0], lu[1], lu[2]);
            if (slo != null) slo.setRotation(lu[0], lu[1], lu[2]);
            arm.visible = true;
        }
    }
    /** 회전 행렬 → ModelPart 각 (R = Rz·Ry·Rx) */
    private static float[] zyx(Matrix3f r) {
        float b = (float) Math.asin(Mth.clamp(-r.get(0, 2), -1, 1));
        return new float[]{(float) Math.atan2(r.get(1, 2), r.get(2, 2)), b, (float) Math.atan2(r.get(0, 1), r.get(0, 0))};
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers e) {
        for (var skin : e.getSkins()) {
            if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new CigLayer(r));
        }
    }

    public static final class CigLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        public CigLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }
        @Override
        public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p, float limb, float limbAmt, float pt, float age, float yaw, float pitch) {
            Sess s = SESS.get(p.getId());
            if (s == null) return;
            float now = p.level().getGameTime() + pt;
            St st = state(s, now);
            if (st.ph == 3) return;
            SmokeTimeline tl = SmokeTimeline.get();
            PlayerModel<AbstractClientPlayer> m = this.getParentModel();
            int main = p.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
            boolean slim = p.getSkin().model() == PlayerSkin.Model.SLIM;
            ResourceLocation skin = p.getSkin().texture();
            Vector3f tip = null;
            for (int side = 0; side < 2; side++) {
                float[] k = side == 0 ? st.r : st.l;
                if (k[1] < -1.2F) continue;
                int f = side == 0 ? main : -main;
                String item = side == 0 ? st.ri : st.li;
                Third t = third(m, k, f, item, slim);                                // 팔은 바닐라 관절 팔(poseThird), 여기선 소품만
                drawSide(ps, buf, t.fist, f, st, item, light, now);
                if ("cig".equals(item)) tip = tipLocal(ps, t.fist, f);
            }
            if ("mouth".equals(st.cig)) {                                         // 입술에 문 담배
                Matrix4f mc = ideal(m, tl.poses.get("MOUTH_CIG"), main, "cig");   // 손에 매이지 않음: 1인칭 회전 그대로
                cig(ps, buf, mc, main, st, light);
                tip = tipLocal(ps, mc, main);
            }
            if (tip != null) {                                                    // 카메라 기준 → 세계
                Vec3 c = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                TIP.put(p.getId(), c.add(tip.x, tip.y, tip.z)); TIP_AT.put(p.getId(), p.level().getGameTime());
            }
        }
    }
}
