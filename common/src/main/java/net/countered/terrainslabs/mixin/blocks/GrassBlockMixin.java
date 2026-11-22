package net.countered.terrainslabs.mixin.blocks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.countered.terrainslabs.config.TSConfig;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GrassBlock.class)
public class GrassBlockMixin {

    /**
     * Allows bonemealing a vanilla grass block to spread grass and flowers onto adjacent grass slabs.
     */
    @WrapOperation(
            method = "stopBonemealSpread",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"
            )
    )
    private boolean terrain_slabs$allowBonemealSpreadOntoGrassSlabs(
            BlockState belowState,
            Object targetBlock,
            Operation<Boolean> original
    ) {
        if (original.call(belowState, targetBlock)) {
            return true;
        }
        return TSConfig.isVegetationOnSlabsEnabled()
                && belowState.is(ModBlocksRegistry.GRASS_SLAB.get())
                && (!belowState.hasProperty(SlabBlock.WATERLOGGED) || !belowState.getValue(SlabBlock.WATERLOGGED));
    }
}
