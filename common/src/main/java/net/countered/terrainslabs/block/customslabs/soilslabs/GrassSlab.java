package net.countered.terrainslabs.block.customslabs.soilslabs;

import net.countered.terrainslabs.config.TSConfig;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;
import java.util.Optional;

public class GrassSlab extends SpreadingSoilSlab implements BonemealableBlock {

    private static final int ATTEMPT_COUNT = 128;
    private static final float GROW_TALL_GRASS_CHANCE = 0.1F;
    private static final float PLACE_FLOWER_CHANCE = 0.125F;

    public GrassSlab(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getVanillaFullBlockCounterpart() {
        return Blocks.GRASS_BLOCK.defaultBlockState();
    }

    @Override
    public void spawnDestroyParticles(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(TYPE) == SlabType.DOUBLE) {
            super.spawnDestroyParticles(level, pos, Blocks.DIRT.defaultBlockState());
        } else if (state.getValue(TYPE) == SlabType.TOP) {
            super.spawnDestroyParticles(level, pos, ModBlocksRegistry.DIRT_SLAB.get().defaultBlockState().setValue(TYPE, SlabType.TOP));
        } else {
            super.spawnDestroyParticles(level, pos, ModBlocksRegistry.DIRT_SLAB.get().defaultBlockState());
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos abovePos = pos.above();
        return TSConfig.isVegetationOnSlabsEnabled()
                && !state.getValue(WATERLOGGED)
                && level.isInsideBuildHeight(abovePos)
                && level.getBlockState(abovePos).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos above = pos.above();

        label24:
        for (int attempt = 0; attempt < ATTEMPT_COUNT; attempt++) {
            BlockPos testPos = above;
            int randomizeCount = attempt / 16;

            for (int i = 0; i < randomizeCount; i++) {
                int dx = random.nextIntBetweenInclusive(-1, 1);
                int dy = random.nextIntBetweenInclusive(-1, 1) * random.nextInt(3) / 2;
                int dz = random.nextIntBetweenInclusive(-1, 1);
                testPos = testPos.offset(dx, dy, dz);
                if (this.stopBonemealSpread(level, testPos)) {
                    continue label24;
                }
            }

            placeBonemealEffect(level, random, testPos, source);
        }
    }

    private static void placeBonemealEffect(ServerLevel level, RandomSource random, BlockPos testPos, BonemealSource source) {
        BlockState grass = Blocks.SHORT_GRASS.defaultBlockState();
        Optional<Holder.Reference<PlacedFeature>> grassFeature = level.registryAccess()
                .lookupOrThrow(Registries.PLACED_FEATURE)
                .get(VegetationPlacements.GRASS_BONEMEAL);
        BlockState testState = level.getBlockState(testPos);
        if (testState.is(grass.getBlock()) && random.nextFloat() < GROW_TALL_GRASS_CHANCE) {
            BonemealableBlock bonemealableBlock = (BonemealableBlock) grass.getBlock();
            if (bonemealableBlock.isValidBonemealTarget(level, testPos, testState, source)) {
                bonemealableBlock.performBonemeal(level, random, testPos, testState, source);
            }
        }

        if (testState.isAir() && !level.isOutsideBuildHeight(testPos)) {
            if (random.nextFloat() < PLACE_FLOWER_CHANCE) {
                List<Feature> features = level.getBiome(testPos).value().getGenerationSettings().getBoneMealFeatures();
                if (features.isEmpty()) {
                    return;
                }

                Feature placementFeature = Util.getRandom(features, random);
                placementFeature.place(level, level.getChunkSource().getGenerator(), random, testPos);
            } else if (grassFeature.isPresent()) {
                grassFeature.get().value().place(level, level.getChunkSource().getGenerator(), random, testPos);
            }
        }
    }

    private boolean stopBonemealSpread(ServerLevel level, BlockPos testPos) {
        BlockState belowState = level.getBlockState(testPos.below());
        boolean isGrassSurface = belowState.is(this) || belowState.is(Blocks.GRASS_BLOCK);
        return !isGrassSurface || level.getBlockState(testPos).isCollisionShapeFullBlock(level, testPos);
    }

    @Override
    public BonemealableBlock.Type getType() {
        return BonemealableBlock.Type.NEIGHBOR_SPREADER;
    }
}
