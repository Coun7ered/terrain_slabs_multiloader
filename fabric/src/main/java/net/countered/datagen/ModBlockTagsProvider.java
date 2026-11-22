package net.countered.datagen;

import net.countered.terrainslabs.block.ModBlockTags;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.countered.terrainslabs.registries.SlabEntry;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends FabricTagsProvider.BlockTagsProvider {

    public ModBlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider arg) {
        for (SlabEntry entry : ModBlocksRegistry.getAllSlabs()) {
            this.builder(BlockTags.SLABS).add(entry.getKey());
            if (entry.mineableTag() != null) {
                this.builder(entry.mineableTag()).add(entry.getKey());
            }
            for (TagKey<Block> tag : entry.extraTags()) {
                this.builder(tag).add(entry.getKey());
            }
        }

        // Tag-to-tag relationships
        this.builder(BlockTags.DRIPSTONE_REPLACEABLE)
                .addTag(ModBlockTags.MOD_BASE_STONE_SLABS_OVERWORLD);

        this.builder(BlockTags.MOSS_REPLACEABLE)
                .addTag(ModBlockTags.MOD_BASE_STONE_SLABS_OVERWORLD)
                .addTag(ModBlockTags.DIRT_SLABS);

        this.builder(BlockTags.LUSH_GROUND_REPLACEABLE)
                .addTag(BlockTags.MOSS_REPLACEABLE);

        this.builder(BlockTags.SUPPORTS_VEGETATION)
                .addTag(ModBlockTags.DIRT_SLABS);

        this.builder(BlockTags.SUPPORTS_DRY_VEGETATION)
                .addTag(ModBlockTags.MOD_SAND_SLABS)
                .addTag(ModBlockTags.TERRACOTTA_SLABS)
                .addTag(BlockTags.SUPPORTS_VEGETATION);

        this.builder(BlockTags.SUPPORT_OVERRIDE_SNOW_LAYER)
                .addTag(BlockTags.SLABS);
    }
}
