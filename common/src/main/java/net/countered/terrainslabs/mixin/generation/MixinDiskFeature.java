package net.countered.terrainslabs.mixin.generation;

import com.llamalad7.mixinextras.sugar.Local;
import net.countered.terrainslabs.block.ModSlabsMap;
import net.countered.terrainslabs.block.customslabs.CustomSlab;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.DiskFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DiskFeature.class)
public class MixinDiskFeature {

    /**
     * After placing a disk feature, check the blocks above and below it. If they are slabs that don't match the disk's material, replace them with the correct slab type.
     */
    @Inject(
            method = "placeColumn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/WorldGenLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
            )
    )
    private void countered$updateSlabsAroundDisk(
            WorldGenLevel level, RandomSource random, int maxY, int minY, BlockPos.MutableBlockPos pos,
            CallbackInfoReturnable<Boolean> cir,
            @Local(ordinal = 0) BlockState blockState
    ) {
        Block diskBlock = blockState.getBlock();
        Block newSlab = ModSlabsMap.getSlabForBlock(diskBlock);

        if (newSlab != null) {
            // Check ABOVE (y + 1)
            countered$checkAndReplaceDiskSlab(level, pos.above(), newSlab);
            // Check BELOW (y - 1)
            countered$checkAndReplaceDiskSlab(level, pos.below(), newSlab);
        }
    }

    @Unique
    private void countered$checkAndReplaceDiskSlab(WorldGenLevel level, BlockPos targetPos, Block newSlabBlock) {
        if (level.isOutsideBuildHeight(targetPos.getY())) return;

        BlockState currentState = level.getBlockState(targetPos);

        if (currentState.getBlock() instanceof SlabBlock
                && !currentState.is(newSlabBlock)
                && currentState.hasProperty(SlabBlock.TYPE)) {
            BlockState defaultNewState = newSlabBlock.defaultBlockState();
            if (!defaultNewState.hasProperty(SlabBlock.TYPE)) return;

            BlockState newState = CustomSlab.markGenerated(CustomSlab.copySlabProperties(currentState, defaultNewState));
            level.setBlock(targetPos, newState, 2);
        }
    }
}
