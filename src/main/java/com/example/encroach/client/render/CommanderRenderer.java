package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.CommanderModel;
import com.example.encroach.entity.infected.CommanderEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CommanderRenderer extends MobRenderer<CommanderEntity, CommanderModel<CommanderEntity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/commander.png");
    public CommanderRenderer(EntityRendererProvider.Context c) { super(c, new CommanderModel<>(c.bakeLayer(CommanderModel.LAYER_LOCATION)), 1.0F); }
    @Override public ResourceLocation getTextureLocation(CommanderEntity e) { return TEXTURE; }
    @Override protected float getFlipDegrees(CommanderEntity e) { return 0.0F; }
}
