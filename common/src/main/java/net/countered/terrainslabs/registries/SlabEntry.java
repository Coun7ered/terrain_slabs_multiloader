package net.countered.terrainslabs.registries;

import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * Unified definition for a terrain slab, holding its registered block, item, worldgen source block,
 * tags, loot table rule, model rule, and recipe flag.
 */
public record SlabEntry(
        String id,
        Block sourceBlock,
        RegistrySupplier<Block> block,
        RegistrySupplier<Item> item,
        @Nullable TagKey<Block> mineableTag,
        List<TagKey<Block>> extraTags,
        SlabLoot loot,
        SlabModel model,
        boolean hasRecipe,
        boolean soilSurface
) implements Supplier<Block> {

    @Override
    public Block get() {
        return block.get();
    }

    public ResourceKey<Block> getKey() {
        return block.getKey();
    }

    public sealed interface SlabLoot {

        /** Drops {@code naturalDrop} (or {@link SlabEntry#sourceBlock()} if null) when generated, self otherwise. */
        record Standard(@Nullable Block naturalDrop) implements SlabLoot {}

        /** Drops {@code naturalDrop} (or {@link SlabEntry#sourceBlock()} if null) when generated, {@code vanillaSlab} otherwise. */
        record VanillaSlab(Block vanillaSlab, @Nullable Block naturalDrop) implements SlabLoot {}

        /** Drops self on Silk Touch, {@code naturalDrop} when generated, {@code artificialDrop} when player-placed. */
        record OtherSlab(Supplier<Block> artificialDrop, Block naturalDrop) implements SlabLoot {}

        /** Drops self on Silk Touch or when player-placed; drops nothing when generated without Silk Touch. */
        record OnlySilkTouch() implements SlabLoot {}

        /** Drops 4 (or 8 for double) {@code partDrop} items when generated, self when player-placed or Silk Touch. */
        record Parts(Item partDrop) implements SlabLoot {}

        /** Drops flint (with Fortune) or {@code gravelDrop} when generated, self when player-placed or Silk Touch. */
        record Gravel(Block gravelDrop, Item flintDrop) implements SlabLoot {}

        static SlabLoot standard() {
            return new Standard(null);
        }

        static SlabLoot standard(Block naturalDrop) {
            return new Standard(naturalDrop);
        }

        static SlabLoot vanillaSlab(Block vanillaSlab) {
            return new VanillaSlab(vanillaSlab, null);
        }

        static SlabLoot vanillaSlab(Block vanillaSlab, Block naturalDrop) {
            return new VanillaSlab(vanillaSlab, naturalDrop);
        }

        static SlabLoot otherSlab(Supplier<Block> artificialDrop, Block naturalDrop) {
            return new OtherSlab(artificialDrop, naturalDrop);
        }

        static SlabLoot onlySilkTouch() {
            return new OnlySilkTouch();
        }

        static SlabLoot parts(Item partDrop) {
            return new Parts(partDrop);
        }

        static SlabLoot gravel(Block gravelDrop, Item flintDrop) {
            return new Gravel(gravelDrop, flintDrop);
        }
    }

    public sealed interface SlabModel {

        /** Standard cube-all slab using {@link SlabEntry#sourceBlock()}'s textures and full-block model. */
        record Cube() implements SlabModel {}

        /** Reuses an existing vanilla slab's bottom/top models and {@link SlabEntry#sourceBlock()}'s full model. */
        record VanillaRedirect(Block vanillaSlab) implements SlabModel {}

        /** Handled explicitly by custom model generation logic in {@code ModModelProvider}. */
        record Custom() implements SlabModel {}

        static SlabModel cube() {
            return new Cube();
        }

        static SlabModel vanillaRedirect(Block vanillaSlab) {
            return new VanillaRedirect(vanillaSlab);
        }

        static SlabModel custom() {
            return new Custom();
        }
    }
}
