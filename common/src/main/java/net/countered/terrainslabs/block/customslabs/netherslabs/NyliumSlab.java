package net.countered.terrainslabs.block.customslabs.netherslabs;

import net.countered.terrainslabs.block.customslabs.CustomSlab;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.NetherFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.lighting.LightEngine;

public class NyliumSlab extends CustomSlab implements BonemealableBlock {

    public NyliumSlab(BlockBehaviour.Properties properties) {
        super(properties);
    }

    private static boolean canBeNylium(BlockState state, LevelReader reader, BlockPos pos) {
        BlockPos blockPos = pos.above();
        BlockState blockState = reader.getBlockState(blockPos);
        int i = LightEngine.getLightDampeningInto(state, Blocks.WARPED_NYLIUM.defaultBlockState(), Direction.UP, blockState.getLightDampening());
        return i < 15;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canBeNylium(state, level, pos)) {
            CustomSlab.replaceWithSlabPreserveType(level, pos, state, ModBlocksRegistry.NETHERRACK_SLAB.get());
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos abovePos = pos.above();
        return !state.getValue(WATERLOGGED)
                && level.isInsideBuildHeight(abovePos)
                && level.getBlockState(abovePos).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos abovePos = pos.above();
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        Registry<Feature> configuredFeatures = level.registryAccess().lookupOrThrow(Registries.FEATURE);

        if (state.is(ModBlocksRegistry.CRIMSON_NYLIUM_SLAB.get())) {
            this.placeSpread(configuredFeatures, NetherFeatures.CRIMSON_FOREST_VEGETATION, level, generator, random, abovePos);
        } else if (state.is(ModBlocksRegistry.WARPED_NYLIUM_SLAB.get())) {
            this.placeSpread(configuredFeatures, NetherFeatures.WARPED_FOREST_VEGETION, level, generator, random, abovePos);
            this.placeSpread(configuredFeatures, NetherFeatures.NETHER_SPROUTS, level, generator, random, abovePos);
            if (random.nextInt(8) == 0) {
                this.placeTwistingVines(level, random, abovePos);
            }
        }
    }

    private void placeSpread(
            Registry<Feature> configuredFeatures,
            ResourceKey<Feature> id,
            ServerLevel level,
            ChunkGenerator generator,
            RandomSource random,
            BlockPos origin
    ) {
        configuredFeatures.get(id).ifPresent(holder -> {
            Feature feature = holder.value();
            for (int i = 0; i < 9; i++) {
                int dx = random.nextInt(3) - random.nextInt(3);
                int dz = random.nextInt(3) - random.nextInt(3);
                BlockPos targetPos = origin.offset(dx, 0, dz);
                if (level.isInsideBuildHeight(targetPos) && level.getBlockState(targetPos).isAir()) {
                    feature.place(level, generator, random, targetPos);
                }
            }
        });
    }

    private void placeTwistingVines(ServerLevel level, RandomSource random, BlockPos origin) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 9; i++) {
            cursor.setWithOffset(
                    origin,
                    random.nextInt(7) - 3,
                    random.nextInt(3) - 1,
                    random.nextInt(7) - 3
            );
            if (!level.isInsideBuildHeight(cursor) || !level.getBlockState(cursor).isAir()) {
                continue;
            }
            int steps = 0;
            while (steps < 32 && level.isInsideBuildHeight(cursor.getY() - 1) && level.getBlockState(cursor.below()).isAir()) {
                cursor.move(Direction.DOWN);
                steps++;
            }
            BlockState belowState = level.getBlockState(cursor.below());
            if (!isTwistingVinesSupport(belowState)) {
                continue;
            }
            BlockState tipState = Blocks.TWISTING_VINES.defaultBlockState()
                    .setValue(GrowingPlantHeadBlock.AGE, 17 + random.nextInt(9));
            if (!tipState.canSurvive(level, cursor)) {
                continue;
            }
            int height = random.nextInt(15) < 2 ? 1 + random.nextInt(3) : 1 + random.nextInt(2);
            BlockPos.MutableBlockPos placePos = cursor.mutable();
            for (int h = 0; h < height; h++) {
                if (!level.isInsideBuildHeight(placePos) || !level.getBlockState(placePos).isAir()) {
                    break;
                }
                boolean isTip = h == height - 1
                        || !level.isInsideBuildHeight(placePos.getY() + 1)
                        || !level.getBlockState(placePos.above()).isAir();
                level.setBlock(placePos, isTip ? tipState : Blocks.TWISTING_VINES_PLANT.defaultBlockState(), 2);
                placePos.move(Direction.UP);
            }
        }
    }

    private static boolean isTwistingVinesSupport(BlockState state) {
        return state.is(Blocks.NETHERRACK)
                || state.is(Blocks.WARPED_NYLIUM)
                || state.is(Blocks.WARPED_WART_BLOCK)
                || state.is(ModBlocksRegistry.WARPED_NYLIUM_SLAB.get())
                || state.is(ModBlocksRegistry.NETHERRACK_SLAB.get());
    }

    @Override
    public BonemealableBlock.Type getType() {
        return BonemealableBlock.Type.NEIGHBOR_SPREADER;
    }
}
