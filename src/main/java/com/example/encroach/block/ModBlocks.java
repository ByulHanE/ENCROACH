package com.example.encroach.block;

import com.example.encroach.EncroachMod;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 감염 지역 블록. 감염된 잔디가 주변 흙·잔디를 천천히 먹어 들어간다. */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);

    /** 반려 그릇: 사료 칸 · 물 칸 (각 0~4회분) */
    public static final DeferredBlock<com.example.encroach.entity.pet.PetBowlBlock> PET_BOWL = BLOCKS.register("pet_bowl",
            () -> new com.example.encroach.entity.pet.PetBowlBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.8f).sound(SoundType.LANTERN).noOcclusion().pushReaction(PushReaction.DESTROY)));

    /** 감염된 흙: 피에 젖은 흙. 위가 트이고 옆에 감염된 잔디가 있으면 잔디로 변한다. */
    public static final DeferredBlock<InfestedDirtBlock> INFESTED_DIRT = BLOCKS.register("infested_dirt",
            () -> new InfestedDirtBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)
                    .mapColor(MapColor.TERRACOTTA_BROWN).sound(SoundType.ROOTED_DIRT).randomTicks()));
    /** 감염된 잔디: 균사 이끼와 살덩이로 뒤덮인 땅. 감염을 퍼뜨리는 본체. */
    public static final DeferredBlock<InfestedGrassBlock> INFESTED_GRASS = BLOCKS.register("infested_grass",
            () -> new InfestedGrassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK)
                    .mapColor(MapColor.WARPED_NYLIUM).sound(SoundType.MOSS).randomTicks()));
    /** 살점 풀: 잔디 대신 자라는 살덩이 줄기. */
    public static final DeferredBlock<InfestedPlantBlock> FLESH_GRASS = BLOCKS.register("flesh_grass",
            () -> new InfestedPlantBlock(plant(MapColor.COLOR_RED), false));
    /** 촉수 풀: 지나가는 생물을 휘감아 느리게 한다(감염체는 영향 없음). */
    public static final DeferredBlock<InfestedPlantBlock> TENDRIL_GRASS = BLOCKS.register("tendril_grass",
            () -> new InfestedPlantBlock(plant(MapColor.CRIMSON_STEM), true));
    /** 살덩이 혹: 땅에서 솟은 낭종 덩어리. 군데군데 무리 지어 자란다(장식). */
    public static final DeferredBlock<InfestedPlantBlock> BIOMASS_LUMP = BLOCKS.register("biomass_lump",
            () -> new InfestedPlantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_HYPHAE).noCollission()
                    .strength(0.2f).sound(SoundType.SLIME_BLOCK).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY), false));
    /** 포자 꽃: 가까이 가면 터지며 포자를 뿜는다. 시간이 지나면 다시 부푼다. */
    public static final DeferredBlock<SporeBloomBlock> SPORE_BLOOM = BLOCKS.register("spore_bloom",
            () -> new SporeBloomBlock(plant(MapColor.COLOR_PINK).sound(SoundType.HONEY_BLOCK)
                    .lightLevel(s -> s.getValue(SporeBloomBlock.CHARGED) ? 6 : 0)));
    /** 고름 웅덩이: 밟으면 발이 묶이고 균사가 스며든다. 감염체는 오히려 회복한다. */
    public static final DeferredBlock<PusPuddleBlock> PUS_PUDDLE = BLOCKS.register("pus_puddle",
            () -> new PusPuddleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.1f).sound(SoundType.HONEY_BLOCK).noOcclusion().pushReaction(PushReaction.DESTROY)));

    /** 감염 알: 자라서 맥박이 뛰다가, 가까이 오면 터지며 감염체가 기어 나온다. */
    public static final DeferredBlock<InfestedEggBlock> INFESTED_EGG = BLOCKS.register("infested_egg",
            () -> new InfestedEggBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.5f)
                    .sound(SoundType.SLIME_BLOCK).noOcclusion().randomTicks().pushReaction(PushReaction.DESTROY)
                    .lightLevel(s -> s.getValue(InfestedEggBlock.STAGE) == 2 ? 5 : 0)));

    /** 방역 단말기 (의뢰 게시판 컴퓨터) */
    public static final DeferredBlock<QuestTerminalBlock> QUEST_TERMINAL = BLOCKS.register("quest_terminal",
            () -> new QuestTerminalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(2.5f, 6.0f)
                    .sound(SoundType.METAL).noOcclusion().lightLevel(s -> 7)));

    private static BlockBehaviour.Properties plant(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).replaceable().noCollission().instabreak()
                .sound(SoundType.ROOTS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY);
    }

    private ModBlocks() {}
}
