package net.countered.terrainslabs.block.customslabs.soilslabs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

public class MyceliumSlab extends SpreadingSoilSlab {

    public MyceliumSlab(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getVanillaFullBlockCounterpart() {
        return Blocks.MYCELIUM.defaultBlockState();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(10) == 0) {
            double yOffset = state.getValue(TYPE) == SlabType.BOTTOM ? 0.6 : 1.1;
            level.addParticle(ParticleTypes.MYCELIUM, pos.getX() + random.nextDouble(), pos.getY() + yOffset, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
        }
    }
}
