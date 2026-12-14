package com.example.encroach.client.render;

import com.example.encroach.client.model.TsuchikorobiModel;
import com.example.encroach.entity.infected.land.TsuchikorobiEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** 츠치코로비 v2: 모델(공 회전 · 다리 디딤 포함)을 그대로 그림. 흡수 성장은 SCALE 속성으로 자동. 그림자 1.4, 정면 머리 오른눈 1픽셀 발광 */
public class TsuchikorobiRenderer extends SeaRenderer<TsuchikorobiEntity, TsuchikorobiModel<TsuchikorobiEntity>> {
    public TsuchikorobiRenderer(EntityRendererProvider.Context c) { super(c, new TsuchikorobiModel<>(c.bakeLayer(TsuchikorobiModel.LAYER_LOCATION)), "tsuchikorobi", 1.4F); }
}
