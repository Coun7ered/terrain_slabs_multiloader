package net.countered.terrainslabs.neoforge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.countered.terrainslabs.block.customslabs.CustomSlab;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockTransformer.class)
public class BlockTransformerMixin {

    /**
     * Preserves slab TYPE, WATERLOGGED, and GENERATED properties when tools (such as hoes and shovels)
     * transform one slab into another (e.g. grass/dirt slab -> farmland/path slab).
     */
    @WrapOperation(
            method = "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/InteractionResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
            )
    )
    private boolean terrain_slabs$preserveSlabProperties(
            Level level,
            BlockPos pos,
            BlockState newState,
            int flags,
            Operation<Boolean> original
    ) {
        BlockState oldState = level.getBlockState(pos);
        if (oldState.getBlock() instanceof SlabBlock && newState.getBlock() instanceof CustomSlab) {
            newState = CustomSlab.copySlabProperties(oldState, newState);
        }
        return original.call(level, pos, newState, flags);
    }
}
