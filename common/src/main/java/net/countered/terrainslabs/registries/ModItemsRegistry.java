package net.countered.terrainslabs.registries;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.countered.terrainslabs.TerrainSlabs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;
import java.util.function.Supplier;

@SuppressWarnings("UnstableApiUsage")
public class ModItemsRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger(TerrainSlabs.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(TerrainSlabs.MOD_ID, Registries.ITEM);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(TerrainSlabs.MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> TERRAIN_SLABS_TAB = TABS.register(
            "terrain_slabs",
            () -> CreativeTabRegistry.create(
                    Component.translatable("itemGroup.terrain_slabs"),
                    () -> new ItemStack(ModBlocksRegistry.GRASS_SLAB.get())
            )
    );

    public static <T extends Item> RegistrySupplier<T> registerItem(
            String name,
            Function<Item.Properties, T> factory
    ) {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(TerrainSlabs.MOD_ID, name)
        );

        RegistrySupplier<T> item = ITEMS.register(name, () -> factory.apply(new Item.Properties().setId(key)));
        CreativeTabRegistry.append(TERRAIN_SLABS_TAB, item);
        return item;
    }

    static RegistrySupplier<Item> registerBlockItem(String name, Supplier<? extends Block> block) {
        return registerItem(name, props -> new BlockItem(block.get(), props));
    }

    public static void registerModItems() {
        LOGGER.info("Registering Mod Items for " + TerrainSlabs.MOD_ID);
        TABS.register();
        ITEMS.register();
    }
}
