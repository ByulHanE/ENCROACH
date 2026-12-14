package com.example.encroach.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;

/** 수중 감염체 2세대 렌더러: 죽을 때 바닐라처럼 옆으로 쓰러지지 않음 (모델이 자기 사망 동작을 함) */
public class SeaRenderer<T extends Mob, M extends EntityModel<T>> extends HostRenderer<T, M> {
    public SeaRenderer(EntityRendererProvider.Context context, M model, String name, float shadow) { super(context, model, name, shadow); }
    @Override protected float getFlipDegrees(T entity) { return 0.0F; }
}
