package net.countered.terrainslabs.mixin.ontop.render.target;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.countered.terrainslabs.util.OnTopHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.BiFunction;
import java.util.function.Function;

// Higher priority than default (1000) so @WrapOperation can inject into BlockGetter#clip
// even when optimization mods like Lithium @Overwrite clip at default priority while still delegating to traverseBlocks.
@Mixin(value = BlockGetter.class, priority = 1500)
public interface MixinRaytrace {

    /**
     * Wraps the block-testing step inside {@link BlockGetter#clip(ClipContext)} so shifted blocks sitting
     * above bottom slabs can be hit within the slab's voxel without canceling {@code clip} or conflicting
     * with other mods that mixin into {@link BlockGetter}.
     */
    @WrapOperation(
            method = "clip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/BlockGetter;traverseBlocks(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Ljava/lang/Object;Ljava/util/function/BiFunction;Ljava/util/function/Function;)Ljava/lang/Object;"
            )
    )
    private Object terrain_slabs$wrapClipTraverse(
            Vec3 from,
            Vec3 to,
            Object contextObj,
            BiFunction<ClipContext, BlockPos, BlockHitResult> blockVisitor,
            Function<ClipContext, BlockHitResult> missFactory,
            Operation<Object> original
    ) {
        BlockGetter self = (BlockGetter) this;

        BiFunction<ClipContext, BlockPos, BlockHitResult> wrappedVisitor = (ctx, blockPos) -> {
            BlockHitResult vanillaWinner = blockVisitor.apply(ctx, blockPos);

            BlockState state = self.getBlockState(blockPos);
            boolean checkAbove = false;
            boolean expectUpperDoublePlant = false;

            if (state.getBlock() instanceof SlabBlock && state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM) {
                checkAbove = true;
            } else if (state.getBlock() instanceof DoublePlantBlock
                    && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER
                    && OnTopHelper.isBottomSlab(self, blockPos.below())) {
                checkAbove = true;
                expectUpperDoublePlant = true;
            }

            if (!checkAbove) {
                return vanillaWinner;
            }

            BlockPos abovePos = blockPos.above();
            BlockState aboveState = self.getBlockState(abovePos);
            boolean aboveShifted = expectUpperDoublePlant
                    ? (aboveState.getBlock() instanceof DoublePlantBlock && aboveState.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER)
                    : OnTopHelper.isCandidate(aboveState);

            if (!aboveShifted) {
                return vanillaWinner;
            }

            Vec3 rayFrom = ctx.getFrom();
            Vec3 rayTo = ctx.getTo();
            VoxelShape aboveShape = ctx.getBlockShape(aboveState, self, abovePos);
            BlockHitResult aboveHit = self.clipWithInteractionOverride(rayFrom, rayTo, abovePos, aboveShape, aboveState);

            if (aboveHit != null) {
                if (vanillaWinner == null) {
                    return aboveHit;
                }
                double dAbove = rayFrom.distanceToSqr(aboveHit.getLocation());
                double dVanilla = rayFrom.distanceToSqr(vanillaWinner.getLocation());
                if (dAbove <= dVanilla) {
                    return aboveHit;
                }
            }

            return vanillaWinner;
        };

        return original.call(from, to, contextObj, wrappedVisitor, missFactory);
    }
}
