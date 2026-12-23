package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** 감염체 변종 공용 렌더러: textures/entity/<이름>.png + <이름>_eyes.png(빛나는 부분) */
public class HostRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {
    private final ResourceLocation texture;

    public HostRenderer(EntityRendererProvider.Context context, M model, String name, float shadow) {
        super(context, model, shadow);
        this.texture = EncroachMod.id("textures/entity/" + name + ".png");
        this.addLayer(new GlowingEyesLayer<>(this, EncroachMod.id("textures/entity/" + name + "_eyes.png")));
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }
}
