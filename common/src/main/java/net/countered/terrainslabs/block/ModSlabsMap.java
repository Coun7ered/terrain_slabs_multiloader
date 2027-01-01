package net.countered.terrainslabs.block;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.countered.terrainslabs.config.TSConfig;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.countered.terrainslabs.registries.SlabEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ModSlabsMap {

    private static final Map<Block, Block> SLAB_MAP = new Reference2ObjectOpenHashMap<>();
    private static final Map<Block, Optional<Block>> AUTO_SLAB_MAP = new ConcurrentHashMap<>();
    public static final Set<Block> SOIL_SLAB_BLOCKS = new ReferenceOpenHashSet<>();

    static {
        for (SlabEntry entry : ModBlocksRegistry.getAllSlabs()) {
            Block slab = entry.get();
            SLAB_MAP.put(entry.sourceBlock(), slab);
            if (entry.soilSurface()) {
                SOIL_SLAB_BLOCKS.add(slab);
            }
        }
    }

    public static @Nullable Block getSlabForBlock(Block block) {
        Block slab = SLAB_MAP.get(block);
        if (slab != null || !TSConfig.isAutomaticSlabMatchingEnabled()) {
            return slab;
        }
        return AUTO_SLAB_MAP.computeIfAbsent(block, ModSlabsMap::findMatchingSlab).orElse(null);
    }

    private static Optional<Block> findMatchingSlab(Block block) {
        Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
        Identifier slabId = Identifier.fromNamespaceAndPath(
                blockId.getNamespace(),
                blockId.getPath() + "_slab"
        );
        return BuiltInRegistries.BLOCK.getOptional(slabId)
                .filter(candidate -> candidate instanceof SlabBlock
                        && candidate.defaultBlockState().hasProperty(SlabBlock.TYPE));
    }
}
