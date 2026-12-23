package com.example.encroach.block;

import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EncroachMod.MOD_ID);

    /** 감염 알: 맥박·몸부림·터지는 애니메이션을 위해 상태(언제 몸부림/터짐이 시작됐는지)를 저장 */

    private ModBlockEntities() {}
}
