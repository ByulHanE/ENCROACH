package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Spider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * 편의 설정 (플레이어마다, 클라이언트에만 저장 — config/encroach-comfort.properties)
 *
 * 거미 공포증 완화: 거미처럼 생긴 것의 다리를 그리지 않음 (바닐라 거미·동굴 거미, 머리 기생체, 나흐체러), 거미 발소리 끔.
 * 멀미 완화:
 *  - 이 모드와 다른 모드가 더하는 화면 흔들림(카메라 각도)을 모두 지움 — 떨림 효과, 주사·칩 찌르는 순간 등
 *  - 시야각(FOV)이 늘었다 줄었다 하지 않게 고정 (달리기·약물 터널 시야)
 *  - 바닐라 설정을 함께 바꿈: 화면 흔들기(걸을 때 출렁임) 끔, 왜곡 효과 0(멀미·차원문 일렁임 → 고정된 옅은 무늬), 시야 효과 0, 어둠 맥동 0, 피격 기울임 0
 *    → 끄면 켜기 전 값으로 되돌림
 *  - 붙잡힘 버티기 막대가 흔들리지 않음
 * 버튼: 일시 정지 화면 · 설정 화면 왼쪽 위 '편의 설정'
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class Comfort {
    private Comfort() {}

    private static Path FILE;
    private static final Properties P = new Properties();
    private static boolean loaded, arachno, motion;

    private static void load() {
        if (loaded) return;
        loaded = true;
        FILE = Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("encroach-comfort.properties");
        try { if (Files.exists(FILE)) try (Reader r = Files.newBufferedReader(FILE)) { P.load(r); } } catch (Exception ignored) {}
        arachno = Boolean.parseBoolean(P.getProperty("arachnophobia", "false"));
        motion = Boolean.parseBoolean(P.getProperty("motionSickness", "false"));
    }
    private static void save() {
        P.setProperty("arachnophobia", Boolean.toString(arachno));
        P.setProperty("motionSickness", Boolean.toString(motion));
        try { Files.createDirectories(FILE.getParent()); } catch (Exception ignored) {}
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "Encroach comfort settings (client)"); } catch (Exception ignored) {}
    }

    public static boolean arachno() { load(); return arachno; }
    public static boolean motion() { load(); return motion; }

    public static void setArachno(boolean on) { load(); arachno = on; save(); }

    public static void setMotion(boolean on) {
        load();
        if (motion == on) return;
        motion = on;
        Options o = Minecraft.getInstance().options;
        if (on) {                                                                       // 켜기 전 값을 기억해 둠
            P.setProperty("prev.bobView", Boolean.toString(o.bobView().get()));
            P.setProperty("prev.screenEffectScale", Double.toString(o.screenEffectScale().get()));
            P.setProperty("prev.fovEffectScale", Double.toString(o.fovEffectScale().get()));
            P.setProperty("prev.darknessEffectScale", Double.toString(o.darknessEffectScale().get()));
            P.setProperty("prev.damageTiltStrength", Double.toString(o.damageTiltStrength().get()));
            o.bobView().set(false);
            o.screenEffectScale().set(0.0);
            o.fovEffectScale().set(0.0);
            o.darknessEffectScale().set(0.0);
            o.damageTiltStrength().set(0.0);
        } else {                                                                        // 되돌림
            if (P.containsKey("prev.bobView")) o.bobView().set(Boolean.parseBoolean(P.getProperty("prev.bobView")));
            o.screenEffectScale().set(num("prev.screenEffectScale", 1.0));
            o.fovEffectScale().set(num("prev.fovEffectScale", 1.0));
            o.darknessEffectScale().set(num("prev.darknessEffectScale", 1.0));
            o.damageTiltStrength().set(num("prev.damageTiltStrength", 1.0));
        }
        o.save();
        save();
    }
    private static double num(String k, double d) {
        try { return Math.max(0.0, Math.min(1.0, Double.parseDouble(P.getProperty(k, Double.toString(d))))); } catch (Exception e) { return d; }
    }

    // ---------------------------------------------------------------- 멀미 완화: 화면 흔들림 · 시야각
    private static float baseYaw, basePitch, baseRoll;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void cameraBase(ViewportEvent.ComputeCameraAngles e) { baseYaw = e.getYaw(); basePitch = e.getPitch(); baseRoll = e.getRoll(); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void cameraCalm(ViewportEvent.ComputeCameraAngles e) {
        if (!motion()) return;
        e.setYaw(baseYaw); e.setPitch(basePitch); e.setRoll(baseRoll);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fovCalm(ComputeFovModifierEvent e) { if (motion()) e.setNewFovModifier(1.0F); }

    // ---------------------------------------------------------------- 거미 공포증 완화: 바닐라 거미 다리 · 발소리
    private static final String[] SPIDER_LEGS = {"right_hind_leg", "left_hind_leg", "right_middle_hind_leg", "left_middle_hind_leg",
            "right_middle_front_leg", "left_middle_front_leg", "right_front_leg", "left_front_leg"};

    @SubscribeEvent
    public static void spiderPre(RenderLivingEvent.Pre<?, ?> e) {
        if (!(e.getEntity() instanceof Spider) || !(e.getRenderer().getModel() instanceof SpiderModel<?> m)) return;
        boolean show = !arachno();
        for (String n : SPIDER_LEGS) {
            try { ModelPart leg = m.root().getChild(n); leg.visible = show; } catch (Exception ignored) {}
        }
    }

    private static final ResourceLocation SPIDER_STEP = ResourceLocation.withDefaultNamespace("entity.spider.step");

    @SubscribeEvent
    public static void sound(PlaySoundEvent e) {
        if (e.getSound() != null && arachno() && SPIDER_STEP.equals(e.getSound().getLocation())) e.setSound(null);
    }

    // ---------------------------------------------------------------- 버튼: 일시 정지 화면 · 설정 화면 왼쪽 위
    @SubscribeEvent
    public static void addButton(ScreenEvent.Init.Post e) {
        Screen s = e.getScreen();
        if (!(s instanceof PauseScreen ps && ps.showsPauseMenu()) && !(s instanceof OptionsScreen)) return;
        e.addListener(Button.builder(Component.translatable("comfort.encroach.button"), b -> Minecraft.getInstance().setScreen(new ComfortScreen(s)))
                .bounds(6, 6, 90, 20).tooltip(Tooltip.create(Component.translatable("comfort.encroach.button.tip"))).build());
    }

    /** 편의 설정 화면: 두 가지를 각각 켬/끔 */
    public static final class ComfortScreen extends Screen {
        private final Screen parent;
        public ComfortScreen(Screen parent) { super(Component.translatable("comfort.encroach.title")); this.parent = parent; }

        private static Component label(String key, boolean on) {
            return Component.translatable(key).append(": ").append(on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
        }

        @Override
        protected void init() {
            int x = this.width / 2 - 125, y = this.height / 2 - 40;
            this.addRenderableWidget(Button.builder(label("comfort.encroach.arachno", arachno()), b -> {
                setArachno(!arachno()); b.setMessage(label("comfort.encroach.arachno", arachno()));
            }).bounds(x, y, 250, 20).tooltip(Tooltip.create(Component.translatable("comfort.encroach.arachno.tip"))).build());
            this.addRenderableWidget(Button.builder(label("comfort.encroach.motion", motion()), b -> {
                setMotion(!motion()); b.setMessage(label("comfort.encroach.motion", motion()));
            }).bounds(x, y + 26, 250, 20).tooltip(Tooltip.create(Component.translatable("comfort.encroach.motion.tip"))).build());
            this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).bounds(this.width / 2 - 100, y + 66, 200, 20).build());
        }

        @Override
        public void render(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float pt) {
            super.render(g, mx, my, pt);
            g.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 70, 0xFFFFFF);
            g.drawCenteredString(this.font, Component.translatable("comfort.encroach.note"), this.width / 2, this.height / 2 - 56, 0xA0A0A0);
        }

        @Override public void onClose() { Minecraft.getInstance().setScreen(parent); }
    }
}
