package com.example.encroach.voice;

import com.example.encroach.voice.core.VoiceMap;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * 서버 명령(권한 2):
 * /encroachvoice say &lt;대상&gt; &lt;화자&gt; &lt;상황&gt;   — 대상이 그 상황 대사를 강제로 말함(시험용)
 * /encroachvoice situations &lt;화자&gt;            — 상황 목록
 * /encroachvoice reloadmaps                    — 상황 연결표 다시 읽기
 */
final class VoiceCommands {
    private VoiceCommands() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("encroachvoice").requires(s -> s.hasPermission(2))
                .then(Commands.literal("say").then(Commands.argument("target", EntityArgument.entity())
                        .then(Commands.argument("speaker", StringArgumentType.word()).then(Commands.argument("situation", StringArgumentType.word())
                                .executes(ctx -> {
                                    Entity e = EntityArgument.getEntity(ctx, "target");
                                    String sp = StringArgumentType.getString(ctx, "speaker"), si = StringArgumentType.getString(ctx, "situation");
                                    if (!(e instanceof LivingEntity le)) { ctx.getSource().sendFailure(Component.literal("살아 있는 엔티티만 말할 수 있음")); return 0; }
                                    var line = VoiceLines.say(le, sp, si, true);
                                    if (line.isEmpty()) { ctx.getSource().sendFailure(Component.literal("그 화자 · 상황이 없음: " + sp + " / " + si)); return 0; }
                                    ctx.getSource().sendSuccess(() -> Component.literal("말함: " + line.get().voiceId() + " · 동작 " + line.get().motions()), false);
                                    return 1;
                                })))))
                .then(Commands.literal("situations").then(Commands.argument("speaker", StringArgumentType.word()).executes(ctx -> {
                    String sp = StringArgumentType.getString(ctx, "speaker");
                    VoiceMap m = VoiceLines.map(sp).orElse(null);
                    if (m == null) { ctx.getSource().sendFailure(Component.literal("화자 없음: " + sp)); return 0; }
                    StringBuilder b = new StringBuilder();
                    for (String k : m.keys()) b.append(k).append('(').append(m.get(k).label()).append(", ").append(m.get(k).lines().size()).append(") ");
                    ctx.getSource().sendSuccess(() -> Component.literal(b.toString().trim()), false);
                    return 1;
                })))
                .then(Commands.literal("reloadmaps").executes(ctx -> {
                    VoiceLines.reloadMaps();
                    ctx.getSource().sendSuccess(() -> Component.literal("상황 연결표를 다시 읽음"), true);
                    return 1;
                })));
    }
}
