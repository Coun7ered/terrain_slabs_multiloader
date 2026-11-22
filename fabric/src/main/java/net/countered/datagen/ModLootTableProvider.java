package net.countered.datagen;


import net.countered.terrainslabs.block.customslabs.CustomSlab;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.countered.terrainslabs.registries.SlabEntry;
import net.countered.terrainslabs.registries.SlabEntry.SlabLoot;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;

import java.util.concurrent.CompletableFuture;

public class ModLootTableProvider extends FabricBlockLootSubProvider {

    public ModLootTableProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(packOutput, registriesFuture);
    }

    @Override
    public void generate() {
        for (SlabEntry entry : ModBlocksRegistry.getAllSlabs()) {
            Block slab = entry.get();
            this.add(slab, block -> switch (entry.loot()) {
                case SlabLoot.Standard(Block naturalDrop) ->
                        silkSlabDrops(block, naturalDrop != null ? naturalDrop : entry.sourceBlock());
                case SlabLoot.VanillaSlab(Block vanillaSlab, Block naturalDrop) ->
                        silkDropsVanilla(block, vanillaSlab, naturalDrop != null ? naturalDrop : entry.sourceBlock());
                case SlabLoot.OtherSlab(var artificialDrop, Block naturalDrop) ->
                        silkDropsOther(block, artificialDrop.get(), naturalDrop);
                case SlabLoot.OnlySilkTouch() ->
                        onlySilkSlabDrops(block);
                case SlabLoot.Parts(Item partDrop) ->
                        silkSlabDropsParts(block, partDrop);
                case SlabLoot.Gravel(Block gravelDrop, Item flintDrop) ->
                        gravelSlabDrops(block, gravelDrop, flintDrop, this.enchantments);
            });
        }
    }

    /**
     * Adds a loot table entry that makes the slab drop its base block instead of itself.
     */
    private LootTable.Builder gravelSlabDrops(Block slab, Block gravelDrop, Item flintDrop, HolderGetter<Enchantment> enc) {
        return LootTable.lootTable()
                .withPool(
                        LootPool.lootPool()
                                .setRolls(Holder.direct(new ConstantValue(1)))
                                .add(
                                        AlternativesEntry.alternatives(
                                                // 1. Silk Touch returns 1 or 2 slabs
                                                LootItem.lootTableItem(slab)
                                                        .when(hasSilkTouch())
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties().hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        ),

                                                // 2. No Silk Touch + GENERATED=true -> Flint
                                                LootItem.lootTableItem(flintDrop)
                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties().hasProperty(CustomSlab.GENERATED, true)))
                                                        .when(BonusLevelTableCondition.bonusLevelFlatChance(enc.getOrThrow(Enchantments.FORTUNE),
                                                                0.1F, 0.14285715F, 0.25F, 1.0F // Fortune levels for flint drops
                                                        ))
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties().hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        ),

                                                // 3. No Silk Touch + GENERATED=true + No Flint -> Gravel Block
                                                LootItem.lootTableItem(gravelDrop)
                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties().hasProperty(CustomSlab.GENERATED, true)))
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties().hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        ),

                                                // 4. Fallback (GENERATED=false): Drop the slab item itself
                                                LootItem.lootTableItem(slab)
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties().hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        )
                                        )
                                )
                );
    }

    public LootTable.Builder silkSlabDrops(Block artificial, Block natural) {
        return getBuilder(artificial, artificial, natural);
    }

    public LootTable.Builder silkDropsVanilla(Block originalSlab, Block artificial, Block natural) {
        return getBuilder(originalSlab, artificial, natural);
    }

    private LootTable.Builder getBuilder(Block originalSlab, Block artificial, Block natural) {
        return getBuilder(artificial, artificial, natural, originalSlab);
    }

    private LootTable.Builder silkDropsOther(Block originalSlab, Block artificial, Block natural) {
        return getBuilder(originalSlab, artificial, natural, originalSlab);
    }

    private LootTable.Builder getBuilder(Block originalSlab, Block artificial, Block natural, Block conditionBlock) {
        return LootTable.lootTable()
                .withPool(
                        LootPool.lootPool()
                                .setRolls(Holder.direct(new ConstantValue(1)))
                                .add(
                                        AlternativesEntry.alternatives(
                                                // 1. Primary: Silk Touch always drops the slab item
                                                LootItem.lootTableItem(originalSlab)
                                                        .when(hasSilkTouch())
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, conditionBlock, StatePropertiesPredicate.Builder.properties()
                                                                                        .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        ),

                                                // 2. Secondary: If GENERATED=true (and no Silk Touch), drop the base block (e.g., Dirt)
                                                LootItem.lootTableItem(natural)
                                                        .when(MatchBlock.blockMatches(this.blocks, conditionBlock, StatePropertiesPredicate.Builder.properties()
                                                                        .hasProperty(CustomSlab.GENERATED, true)))
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, conditionBlock, StatePropertiesPredicate.Builder.properties()
                                                                                        .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        ),

                                                // 3. Fallback: If GENERATED=false, drop the slab item itself
                                                LootItem.lootTableItem(artificial)
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, conditionBlock, StatePropertiesPredicate.Builder.properties()
                                                                                        .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        )
                                        )
                                )
                );
    }

    public LootTable.Builder silkSlabDropsParts(Block slab, Item drop) {
        return LootTable.lootTable()
                .withPool(
                        LootPool.lootPool()
                                .setRolls(Holder.direct(new ConstantValue(1)))
                                .add(
                                        AlternativesEntry.alternatives(
                                                // 1. Silk Touch: Always returns the slab item (1 or 2)
                                                LootItem.lootTableItem(slab)
                                                        .when(hasSilkTouch())
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties()
                                                                                        .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        ),

                                                // 2. No Silk Touch + GENERATED=true: Returns parts (4 for single, 8 for double)
                                                LootItem.lootTableItem(drop)
                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties()
                                                                        .hasProperty(CustomSlab.GENERATED, true)))
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(8)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties()
                                                                                        .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        )
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(4)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties()
                                                                                        .hasProperty(SlabBlock.TYPE, SlabType.BOTTOM)))
                                                        )
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(4)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties()
                                                                                        .hasProperty(SlabBlock.TYPE, SlabType.TOP)))
                                                        ),

                                                // 3. Fallback (GENERATED=false): Drop the slab item normally
                                                LootItem.lootTableItem(slab)
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties()
                                                                                        .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        )
                                        )
                                )
                );
    }

    public LootTable.Builder onlySilkSlabDrops(Block slab) {
        return LootTable.lootTable()
                .withPool(
                        LootPool.lootPool()
                                .setRolls(Holder.direct(new ConstantValue(1)))
                                .add(
                                        AlternativesEntry.alternatives(
                                                // 1. Drop slab if Silk Touch is used
                                                LootItem.lootTableItem(slab)
                                                        .when(hasSilkTouch())
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties()
                                                                                        .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        ),

                                                // 2. Drop slab if it was NOT naturally generated (player-placed fallback)
                                                LootItem.lootTableItem(slab)
                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties()
                                                                        .hasProperty(CustomSlab.GENERATED, false)))
                                                        .apply(
                                                                SetItemCountFunction.setCount(Holder.direct(new ConstantValue(2)))
                                                                        .when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties()
                                                                                        .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))
                                                        )
                                        )
                                )
                );
    }
}
