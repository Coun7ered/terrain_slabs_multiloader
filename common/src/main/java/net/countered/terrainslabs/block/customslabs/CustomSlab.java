package net.countered.terrainslabs.block.customslabs;


import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.SlabType;

public class CustomSlab extends SlabBlock {
    public static final BooleanProperty GENERATED;

    static {
        GENERATED = BooleanProperty.create("generated");
    }

    public CustomSlab(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(TYPE, SlabType.BOTTOM)
                .setValue(WATERLOGGED, false)
                .setValue(GENERATED, false));
    }

    public static BlockState markGenerated(BlockState state) {
        return state.hasProperty(GENERATED) ? state.setValue(GENERATED, true) : state;
    }

    /**
     * Copies shared slab state properties (TYPE, WATERLOGGED, GENERATED) from {@code sourceState} onto {@code targetState}.
     */
    public static BlockState copySlabProperties(BlockState sourceState, BlockState targetState) {
        if (sourceState.hasProperty(TYPE) && targetState.hasProperty(TYPE)) {
            targetState = targetState.setValue(TYPE, sourceState.getValue(TYPE));
        }
        if (sourceState.hasProperty(WATERLOGGED) && targetState.hasProperty(WATERLOGGED)) {
            targetState = targetState.setValue(WATERLOGGED, sourceState.getValue(WATERLOGGED));
        }
        if (sourceState.hasProperty(GENERATED) && targetState.hasProperty(GENERATED)) {
            targetState = targetState.setValue(GENERATED, sourceState.getValue(GENERATED));
        }
        return targetState;
    }

    /**
     * Copies shared slab state properties (TYPE, WATERLOGGED, GENERATED) from {@code sourceState} onto {@code targetSlab}'s default state.
     */
    public static BlockState copySlabProperties(BlockState sourceState, Block targetSlab) {
        return copySlabProperties(sourceState, targetSlab.defaultBlockState());
    }

    /**
     * Replace the slab at the given position with another slab block while preserving TYPE, WATERLOGGED, and GENERATED.
     */
    protected static void replaceWithSlabPreserveType(Level level, BlockPos pos, BlockState currentState, Block targetSlab) {
        level.setBlockAndUpdate(pos, copySlabProperties(currentState, targetSlab));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TYPE, WATERLOGGED, GENERATED);
    }
}
