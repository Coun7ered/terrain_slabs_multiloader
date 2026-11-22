package net.countered.terrainslabs.registries;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.countered.terrainslabs.TerrainSlabs;
import net.countered.terrainslabs.block.ModBlockTags;
import net.countered.terrainslabs.block.customslabs.CustomSlab;
import net.countered.terrainslabs.block.customslabs.GravityAffectedSlab;
import net.countered.terrainslabs.block.customslabs.netherslabs.NetherrackSlab;
import net.countered.terrainslabs.block.customslabs.netherslabs.NyliumSlab;
import net.countered.terrainslabs.block.customslabs.nonfullslabs.FarmlandSlab;
import net.countered.terrainslabs.block.customslabs.nonfullslabs.MudSlab;
import net.countered.terrainslabs.block.customslabs.nonfullslabs.PathSlab;
import net.countered.terrainslabs.block.customslabs.nonfullslabs.SoulSandSlab;
import net.countered.terrainslabs.block.customslabs.soilslabs.GrassSlab;
import net.countered.terrainslabs.block.customslabs.soilslabs.MyceliumSlab;
import net.countered.terrainslabs.block.customslabs.soilslabs.SoilSlab;
import net.countered.terrainslabs.registries.SlabEntry.SlabLoot;
import net.countered.terrainslabs.registries.SlabEntry.SlabModel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class ModBlocksRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger(TerrainSlabs.MOD_ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(TerrainSlabs.MOD_ID, Registries.BLOCK);
    private static final List<SlabEntry> ALL_SLABS = new ArrayList<>();

    // SOIL, DIRT & ORGANIC SLABS
    public static final SlabEntry DIRT_SLAB = slab("dirt_slab", Blocks.DIRT)
            .shovel()
            .tags(
                    ModBlockTags.DIRT_SLABS,
                    BlockTags.CONVERTIBLE_TO_MUD,
                    BlockTags.SCULK_REPLACEABLE,
                    BlockTags.AZALEA_ROOT_REPLACEABLE,
                    BlockTags.SNIFFER_DIGGABLE_BLOCK,
                    BlockTags.BENEATH_TREE_PODZOL_REPLACEABLE
            )
            .register();

    public static final SlabEntry MUD_SLAB = slab("mud_slab", Blocks.MUD)
            .nonFull()
            .factory(MudSlab::new)
            .shovel()
            .tags(
                    ModBlockTags.DIRT_SLABS,
                    BlockTags.SNIFFER_DIGGABLE_BLOCK,
                    BlockTags.MANGROVE_LOGS_CAN_GROW_THROUGH,
                    BlockTags.MANGROVE_ROOTS_CAN_GROW_THROUGH,
                    BlockTags.FROGS_SPAWNABLE_ON,
                    BlockTags.BENEATH_TREE_PODZOL_REPLACEABLE
            )
            .register();

    public static final SlabEntry FARMLAND_SLAB = slab("farmland_slab", Blocks.FARMLAND)
            .nonFull()
            .factory(FarmlandSlab::new)
            .shovel()
            .tags(BlockTags.SUPPORTS_VEGETATION, BlockTags.SUPPORTS_CROPS)
            .loot(SlabLoot.otherSlab(DIRT_SLAB, Blocks.DIRT))
            .customModel()
            .register();

    public static final SlabEntry COARSE_SLAB = slab("coarse_slab", Blocks.COARSE_DIRT)
            .shovel()
            .tags(
                    ModBlockTags.DIRT_SLABS,
                    BlockTags.CONVERTIBLE_TO_MUD,
                    BlockTags.SNIFFER_DIGGABLE_BLOCK,
                    BlockTags.WOLVES_SPAWNABLE_ON,
                    BlockTags.FOXES_SPAWNABLE_ON
            )
            .register();

    public static final SlabEntry ROOTED_DIRT_SLAB = slab("rooted_dirt_slab", Blocks.ROOTED_DIRT)
            .shovel()
            .tags(ModBlockTags.DIRT_SLABS, BlockTags.CONVERTIBLE_TO_MUD)
            .register();

    public static final SlabEntry GRASS_SLAB = slab("grass_slab", Blocks.GRASS_BLOCK)
            .factory(GrassSlab::new)
            .shovel()
            .soilSurface()
            .tags(
                    ModBlockTags.DIRT_SLABS,
                    BlockTags.PARROTS_SPAWNABLE_ON,
                    BlockTags.ANIMALS_SPAWNABLE_ON,
                    BlockTags.VALID_SPAWN,
                    BlockTags.RABBITS_SPAWNABLE_ON,
                    BlockTags.SNIFFER_DIGGABLE_BLOCK,
                    BlockTags.WOLVES_SPAWNABLE_ON,
                    BlockTags.FOXES_SPAWNABLE_ON,
                    BlockTags.FROGS_SPAWNABLE_ON,
                    BlockTags.BENEATH_TREE_PODZOL_REPLACEABLE
            )
            .loot(SlabLoot.otherSlab(DIRT_SLAB, Blocks.DIRT))
            .customModel()
            .register();

    public static final SlabEntry MYCELIUM_SLAB = slab("mycelium_slab", Blocks.MYCELIUM)
            .factory(MyceliumSlab::new)
            .shovel()
            .soilSurface()
            .tags(ModBlockTags.DIRT_SLABS, BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT)
            .loot(SlabLoot.otherSlab(DIRT_SLAB, Blocks.DIRT))
            .customModel()
            .register();

    public static final SlabEntry PODZOL_SLAB = slab("podzol_slab", Blocks.PODZOL)
            .factory(SoilSlab::new)
            .shovel()
            .soilSurface()
            .tags(
                    ModBlockTags.DIRT_SLABS,
                    BlockTags.VALID_SPAWN,
                    BlockTags.SNIFFER_DIGGABLE_BLOCK,
                    BlockTags.WOLVES_SPAWNABLE_ON,
                    BlockTags.FOXES_SPAWNABLE_ON,
                    BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT
            )
            .loot(SlabLoot.otherSlab(DIRT_SLAB, Blocks.DIRT))
            .customModel()
            .register();

    public static final SlabEntry PATH_SLAB = slab("path_slab", Blocks.DIRT_PATH)
            .nonFull()
            .factory(PathSlab::new)
            .shovel()
            .soilSurface()
            .loot(SlabLoot.otherSlab(DIRT_SLAB, Blocks.DIRT))
            .customModel()
            .register();

    public static final SlabEntry MOSS_SLAB = slab("moss_slab", Blocks.MOSS_BLOCK)
            .hoe()
            .tags(
                    ModBlockTags.DIRT_SLABS,
                    BlockTags.SNIFFER_DIGGABLE_BLOCK,
                    BlockTags.BENEATH_TREE_PODZOL_REPLACEABLE
            )
            .register();

    public static final SlabEntry CLAY_SLAB = slab("clay_slab", Blocks.CLAY)
            .shovel()
            .tags(
                    BlockTags.LUSH_GROUND_REPLACEABLE,
                    BlockTags.AXOLOTLS_SPAWNABLE_ON,
                    BlockTags.SCULK_REPLACEABLE,
                    BlockTags.AZALEA_ROOT_REPLACEABLE
            )
            .loot(SlabLoot.parts(Items.CLAY_BALL))
            .register();

    public static final SlabEntry PACKED_MUD_SLAB = slab("packed_mud_slab", Blocks.PACKED_MUD)
            .pickaxe()
            .register();

    // GRAVITY SLABS (SAND & GRAVEL)
    public static final SlabEntry GRAVEL_SLAB = slab("gravel_slab", Blocks.GRAVEL)
            .factory(props -> new GravityAffectedSlab(new ColorRGBA(-8356741), Blocks.GRAVEL, props))
            .shovel()
            .tags(
                    BlockTags.LUSH_GROUND_REPLACEABLE,
                    BlockTags.GOATS_SPAWNABLE_ON,
                    BlockTags.SCULK_REPLACEABLE,
                    BlockTags.AZALEA_ROOT_REPLACEABLE
            )
            .loot(SlabLoot.gravel(Blocks.GRAVEL, Items.FLINT))
            .register();

    public static final SlabEntry SAND_SLAB = slab("sand_slab", Blocks.SAND)
            .factory(props -> new GravityAffectedSlab(new ColorRGBA(14406560), Blocks.SAND, props))
            .shovel()
            .tags(
                    ModBlockTags.MOD_SAND_SLABS,
                    BlockTags.LUSH_GROUND_REPLACEABLE,
                    BlockItemTags.SMELTS_TO_GLASS.block(),
                    BlockTags.RABBITS_SPAWNABLE_ON,
                    BlockTags.SCULK_REPLACEABLE,
                    BlockTags.AZALEA_ROOT_REPLACEABLE
            )
            .register();

    public static final SlabEntry RED_SAND_SLAB = slab("red_sand_slab", Blocks.RED_SAND)
            .factory(props -> new GravityAffectedSlab(new ColorRGBA(11098145), Blocks.RED_SAND, props))
            .shovel()
            .tags(
                    ModBlockTags.MOD_SAND_SLABS,
                    BlockItemTags.SMELTS_TO_GLASS.block(),
                    BlockTags.SCULK_REPLACEABLE,
                    BlockTags.AZALEA_ROOT_REPLACEABLE
            )
            .register();

    // SNOW & ICE SLABS
    public static final SlabEntry SNOW_SLAB = slab("snow_slab", Blocks.SNOW_BLOCK)
            .shovel()
            .tags(
                    BlockTags.RABBITS_SPAWNABLE_ON,
                    BlockTags.GOATS_SPAWNABLE_ON,
                    BlockTags.SNOW,
                    BlockTags.AZALEA_ROOT_REPLACEABLE,
                    BlockTags.WOLVES_SPAWNABLE_ON,
                    BlockTags.FOXES_SPAWNABLE_ON
            )
            .loot(SlabLoot.parts(Items.SNOWBALL))
            .customModel()
            .register();

    public static final SlabEntry ICE_SLAB = slab("ice_slab", Blocks.ICE)
            .pickaxe()
            .tags(BlockTags.CANNOT_SUPPORT_SNOW_LAYER)
            .register();

    public static final SlabEntry PACKED_ICE_SLAB = slab("packed_ice_slab", Blocks.PACKED_ICE)
            .pickaxe()
            .tags(BlockTags.CANNOT_SUPPORT_SNOW_LAYER, BlockTags.GOATS_SPAWNABLE_ON)
            .loot(SlabLoot.onlySilkTouch())
            .register();

    public static final SlabEntry BLUE_ICE_SLAB = slab("blue_ice_slab", Blocks.BLUE_ICE)
            .pickaxe()
            .register();

    // OVERWORLD STONE & MINERAL SLABS
    public static final SlabEntry DEEPSLATE_SLAB = slab("deepslate_slab", Blocks.DEEPSLATE)
            .pickaxe()
            .tags(ModBlockTags.MOD_BASE_STONE_SLABS_OVERWORLD)
            .loot(SlabLoot.standard(Blocks.COBBLED_DEEPSLATE))
            .customModel()
            .register();

    public static final SlabEntry CALCITE_SLAB = slab("calcite_slab", Blocks.CALCITE)
            .pickaxe()
            .register();

    public static final SlabEntry SMOOTH_BASALT_SLAB = slab("smooth_basalt_slab", Blocks.SMOOTH_BASALT)
            .pickaxe()
            .register();

    // TERRACOTTA SLABS
    public static final SlabEntry TERRACOTTA_SLAB = slab("terracotta_slab", Blocks.TERRACOTTA)
            .pickaxe()
            .tags(ModBlockTags.TERRACOTTA_SLABS, BlockTags.SCULK_REPLACEABLE, BlockTags.AZALEA_ROOT_REPLACEABLE)
            .register();

    public static final SlabEntry RED_TERRACOTTA_SLAB = slab("red_terracotta_slab", Blocks.DYED_TERRACOTTA.red())
            .pickaxe()
            .tags(ModBlockTags.TERRACOTTA_SLABS)
            .register();

    public static final SlabEntry ORANGE_TERRACOTTA_SLAB = slab("orange_terracotta_slab", Blocks.DYED_TERRACOTTA.orange())
            .pickaxe()
            .tags(ModBlockTags.TERRACOTTA_SLABS)
            .register();

    public static final SlabEntry LIGHT_GRAY_TERRACOTTA_SLAB = slab("light_gray_terracotta_slab", Blocks.DYED_TERRACOTTA.lightGray())
            .pickaxe()
            .tags(ModBlockTags.TERRACOTTA_SLABS)
            .register();

    public static final SlabEntry WHITE_TERRACOTTA_SLAB = slab("white_terracotta_slab", Blocks.DYED_TERRACOTTA.white())
            .pickaxe()
            .tags(ModBlockTags.TERRACOTTA_SLABS)
            .register();

    public static final SlabEntry BROWN_TERRACOTTA_SLAB = slab("brown_terracotta_slab", Blocks.DYED_TERRACOTTA.brown())
            .pickaxe()
            .tags(ModBlockTags.TERRACOTTA_SLABS)
            .register();

    public static final SlabEntry YELLOW_TERRACOTTA_SLAB = slab("yellow_terracotta_slab", Blocks.DYED_TERRACOTTA.yellow())
            .pickaxe()
            .tags(ModBlockTags.TERRACOTTA_SLABS)
            .register();

    public static final SlabEntry LIGHT_BLUE_TERRACOTTA_SLAB = slab("light_blue_terracotta_slab", Blocks.DYED_TERRACOTTA.lightBlue())
            .pickaxe()
            .tags(ModBlockTags.TERRACOTTA_SLABS)
            .register();

    public static final SlabEntry CYAN_TERRACOTTA_SLAB = slab("cyan_terracotta_slab", Blocks.DYED_TERRACOTTA.cyan())
            .pickaxe()
            .tags(ModBlockTags.TERRACOTTA_SLABS)
            .register();

    public static final SlabEntry BLACK_TERRACOTTA_SLAB = slab("black_terracotta_slab", Blocks.DYED_TERRACOTTA.black())
            .pickaxe()
            .tags(ModBlockTags.TERRACOTTA_SLABS)
            .register();

    // TERRAIN WRAPPERS FOR BLOCKS WITH VANILLA SLABS
    public static final SlabEntry CUSTOM_STONE_SLAB = slab("terrain_stone_slab", Blocks.STONE)
            .vanillaSlab(Blocks.STONE_SLAB, Blocks.COBBLESTONE)
            .tags(
                    ModBlockTags.MOD_BASE_STONE_SLABS_OVERWORLD,
                    BlockTags.GOATS_SPAWNABLE_ON,
                    BlockTags.SCULK_REPLACEABLE,
                    BlockTags.AZALEA_ROOT_REPLACEABLE
            )
            .register();

    public static final SlabEntry CUSTOM_TUFF_SLAB = slab("terrain_tuff_slab", Blocks.TUFF)
            .vanillaSlab(Blocks.TUFF_SLAB)
            .propertiesFrom(Blocks.TUFF)
            .tags(ModBlockTags.MOD_BASE_STONE_SLABS_OVERWORLD)
            .register();

    public static final SlabEntry CUSTOM_SANDSTONE_SLAB = slab("terrain_sandstone_slab", Blocks.SANDSTONE)
            .vanillaSlab(Blocks.SANDSTONE_SLAB)
            .model(SlabModel.vanillaRedirect(Blocks.SANDSTONE_SLAB))
            .tags(BlockTags.SCULK_REPLACEABLE)
            .register();

    public static final SlabEntry CUSTOM_RED_SANDSTONE_SLAB = slab("terrain_red_sandstone_slab", Blocks.RED_SANDSTONE)
            .vanillaSlab(Blocks.RED_SANDSTONE_SLAB)
            .model(SlabModel.vanillaRedirect(Blocks.RED_SANDSTONE_SLAB))
            .tags(BlockTags.SCULK_REPLACEABLE)
            .register();

    public static final SlabEntry CUSTOM_ANDESITE_SLAB = slab("terrain_andesite_slab", Blocks.ANDESITE)
            .vanillaSlab(Blocks.ANDESITE_SLAB)
            .tags(ModBlockTags.MOD_BASE_STONE_SLABS_OVERWORLD)
            .register();

    public static final SlabEntry CUSTOM_DIORITE_SLAB = slab("terrain_diorite_slab", Blocks.DIORITE)
            .vanillaSlab(Blocks.DIORITE_SLAB)
            .tags(ModBlockTags.MOD_BASE_STONE_SLABS_OVERWORLD)
            .register();

    public static final SlabEntry CUSTOM_GRANITE_SLAB = slab("terrain_granite_slab", Blocks.GRANITE)
            .vanillaSlab(Blocks.GRANITE_SLAB)
            .tags(ModBlockTags.MOD_BASE_STONE_SLABS_OVERWORLD)
            .register();

    public static final SlabEntry CUSTOM_CINNABAR_SLAB = slab("terrain_cinnabar_slab", Blocks.CINNABAR)
            .vanillaSlab(Blocks.CINNABAR_SLAB)
            .tags(BlockTags.SCULK_REPLACEABLE)
            .register();

    public static final SlabEntry CUSTOM_SULFUR_SLAB = slab("terrain_sulfur_slab", Blocks.SULFUR)
            .vanillaSlab(Blocks.SULFUR_SLAB)
            .tags(BlockTags.SCULK_REPLACEABLE)
            .register();

    public static final SlabEntry CUSTOM_COBBLESTONE_SLAB = slab("terrain_cobblestone_slab", Blocks.COBBLESTONE)
            .vanillaSlab(Blocks.COBBLESTONE_SLAB)
            .register();

    public static final SlabEntry CUSTOM_MOSSY_COBBLESTONE_SLAB = slab("terrain_mossy_cobblestone_slab", Blocks.MOSSY_COBBLESTONE)
            .vanillaSlab(Blocks.MOSSY_COBBLESTONE_SLAB)
            .register();

    public static final SlabEntry CUSTOM_COBBLED_DEEPSLATE_SLAB = slab("terrain_cobbled_deepslate_slab", Blocks.COBBLED_DEEPSLATE)
            .vanillaSlab(Blocks.COBBLED_DEEPSLATE_SLAB)
            .register();

    public static final SlabEntry CUSTOM_BLACKSTONE_SLAB = slab("terrain_blackstone_slab", Blocks.BLACKSTONE)
            .propertiesFrom(Blocks.BLACKSTONE_SLAB)
            .pickaxe()
            .noRecipe()
            .register();

    public static final SlabEntry CUSTOM_PRISMARINE_SLAB = slab("terrain_prismarine_slab", Blocks.PRISMARINE)
            .propertiesFrom(Blocks.PRISMARINE_SLAB)
            .pickaxe()
            .noRecipe()
            .register();

    // NETHER SLABS
    public static final SlabEntry SOUL_SAND_SLAB = slab("soul_sand_slab", Blocks.SOUL_SAND)
            .nonFull()
            .factory(SoulSandSlab::new)
            .shovel()
            .tags(BlockTags.SOUL_SPEED_BLOCKS)
            .register();

    public static final SlabEntry SOUL_SOIL_SLAB = slab("soul_soil_slab", Blocks.SOUL_SOIL)
            .shovel()
            .tags(BlockTags.SOUL_SPEED_BLOCKS)
            .register();

    public static final SlabEntry NETHERRACK_SLAB = slab("netherrack_slab", Blocks.NETHERRACK)
            .factory(NetherrackSlab::new)
            .pickaxe()
            .tags(BlockTags.INFINIBURN_OVERWORLD)
            .register();

    public static final SlabEntry WARPED_NYLIUM_SLAB = slab("warped_nylium_slab", Blocks.WARPED_NYLIUM)
            .factory(NyliumSlab::new)
            .pickaxe()
            .tags(BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT, BlockTags.NYLIUM)
            .loot(SlabLoot.standard(Blocks.NETHERRACK))
            .customModel()
            .register();

    public static final SlabEntry CRIMSON_NYLIUM_SLAB = slab("crimson_nylium_slab", Blocks.CRIMSON_NYLIUM)
            .factory(NyliumSlab::new)
            .pickaxe()
            .tags(BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT, BlockTags.NYLIUM)
            .loot(SlabLoot.standard(Blocks.NETHERRACK))
            .customModel()
            .register();

    public static final SlabEntry BASALT_SLAB = slab("basalt_slab", Blocks.BASALT)
            .pickaxe()
            .customModel()
            .register();

    // END SLABS
    public static final SlabEntry ENDSTONE_SLAB = slab("endstone_slab", Blocks.END_STONE)
            .pickaxe()
            .tags(BlockTags.DRAGON_IMMUNE)
            .register();

    public static List<SlabEntry> getAllSlabs() {
        return Collections.unmodifiableList(ALL_SLABS);
    }

    public static void registerModBlocks() {
        LOGGER.info("Registering Mod Blocks & Items for " + TerrainSlabs.MOD_ID);
        BLOCKS.register();
    }

    private static SlabBuilder slab(String id, Block sourceBlock) {
        return new SlabBuilder(id, sourceBlock);
    }

    private static final class SlabBuilder {
        private final String id;
        private final Block sourceBlock;
        private Block propertiesSource;
        private boolean nonFull = false;
        private Function<BlockBehaviour.Properties, ? extends Block> factory = CustomSlab::new;
        private @Nullable TagKey<Block> mineableTag = null;
        private final List<TagKey<Block>> extraTags = new ArrayList<>();
        private SlabLoot loot = SlabLoot.standard();
        private SlabModel model = SlabModel.cube();
        private boolean hasRecipe = true;
        private boolean soilSurface = false;

        private SlabBuilder(String id, Block sourceBlock) {
            this.id = id;
            this.sourceBlock = sourceBlock;
            this.propertiesSource = sourceBlock;
        }

        public SlabBuilder propertiesFrom(Block block) {
            this.propertiesSource = block;
            return this;
        }

        public SlabBuilder nonFull() {
            this.nonFull = true;
            return this;
        }

        public SlabBuilder factory(Function<BlockBehaviour.Properties, ? extends Block> factory) {
            this.factory = factory;
            return this;
        }

        public SlabBuilder shovel() {
            this.mineableTag = BlockTags.MINEABLE_WITH_SHOVEL;
            return this;
        }

        public SlabBuilder pickaxe() {
            this.mineableTag = BlockTags.MINEABLE_WITH_PICKAXE;
            return this;
        }

        public SlabBuilder hoe() {
            this.mineableTag = BlockTags.MINEABLE_WITH_HOE;
            return this;
        }

        @SafeVarargs
        public final SlabBuilder tags(TagKey<Block>... tags) {
            Collections.addAll(this.extraTags, tags);
            return this;
        }

        public SlabBuilder loot(SlabLoot loot) {
            this.loot = loot;
            return this;
        }

        public SlabBuilder model(SlabModel model) {
            this.model = model;
            return this;
        }

        public SlabBuilder customModel() {
            this.model = SlabModel.custom();
            return this;
        }

        public SlabBuilder noRecipe() {
            this.hasRecipe = false;
            return this;
        }

        public SlabBuilder soilSurface() {
            this.soilSurface = true;
            return this;
        }

        /**
         * Configures a terrain wrapper for a block that already has a vanilla slab counterpart:
         * copies properties from {@code vanillaSlab}, sets pickaxe mining, disables crafting recipe,
         * and drops {@code vanillaSlab} when player-placed / Silk Touched.
         */
        public SlabBuilder vanillaSlab(Block vanillaSlab) {
            return vanillaSlab(vanillaSlab, null);
        }

        public SlabBuilder vanillaSlab(Block vanillaSlab, @Nullable Block naturalDrop) {
            this.propertiesSource = vanillaSlab;
            this.mineableTag = BlockTags.MINEABLE_WITH_PICKAXE;
            this.loot = SlabLoot.vanillaSlab(vanillaSlab, naturalDrop);
            this.hasRecipe = false;
            return this;
        }

        public SlabEntry register() {
            ResourceKey<Block> key = ResourceKey.create(
                    Registries.BLOCK,
                    Identifier.fromNamespaceAndPath(TerrainSlabs.MOD_ID, id)
            );
            BlockBehaviour.Properties props = BlockBehaviour.Properties.ofFullCopy(propertiesSource);
            if (nonFull) {
                props = props
                        .isViewBlocking((state, level, pos, aabb) -> false)
                        .isSuffocating((state, level, pos) -> false);
            }
            BlockBehaviour.Properties finalProps = props;
            RegistrySupplier<Block> blockSupplier = BLOCKS.register(id, () -> factory.apply(finalProps.setId(key)));
            RegistrySupplier<Item> itemSupplier = ModItemsRegistry.registerBlockItem(id, blockSupplier);

            SlabEntry entry = new SlabEntry(
                    id,
                    sourceBlock,
                    blockSupplier,
                    itemSupplier,
                    mineableTag,
                    List.copyOf(extraTags),
                    loot,
                    model,
                    hasRecipe,
                    soilSurface
            );
            ALL_SLABS.add(entry);
            return entry;
        }
    }
}
