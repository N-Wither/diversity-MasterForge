package community.masterforge.registry;

import static community.masterforge.registry.ModRegistries.BLOCKS;
import static community.masterforge.registry.ModRegistries.ITEMS;

import community.masterforge.building.BrownstoneMasonry;
import community.masterforge.building.MasonryShapes;
import community.masterforge.gadget.FancyFrameSurface;
import community.masterforge.gadget.PunjiBlock;
import community.masterforge.gadget.RackBlock;
import community.masterforge.gadget.SlimeChannelBlock;
import community.masterforge.gadget.WoodenHopperBlock;
import community.masterforge.parts.PartStorageBlock;
import community.masterforge.parts.PartTableBlock;
import community.masterforge.parts.StencilTableBlock;
import community.masterforge.power.PowerCell;
import community.masterforge.smeltery.FluidChannelBlock;
import community.masterforge.smeltery.FoundryBlock;
import community.masterforge.smeltery.FoundryPortBlock;
import community.masterforge.smeltery.Metal;
import community.masterforge.smeltery.SearedFurnaceBlock;
import community.masterforge.smeltery.SearedGlassBlock;
import community.masterforge.smeltery.SearedMasonry;
import community.masterforge.smeltery.TinkerTankBlock;
import community.masterforge.station.CraftingStationBlock;
import community.masterforge.station.ToolStationBlock;
import community.masterforge.station.ToolStationForgeBlock;
import community.masterforge.tool.ModifierGlowBlock;
import community.masterforge.tool.UndeadSoilBlock;
import community.masterforge.world.SlimeSaplingBlock;
import community.masterforge.world.SlimeTreeFeature;
import community.masterforge.world.SlimeVineBlock;
import community.masterforge.world.SlimyMudBlock;
import community.masterforge.world.SlimyPlantBlock;
import community.masterforge.world.SlimyTurfBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredBlock<CraftingStationBlock> CRAFTING_STATION =
        BLOCKS.registerBlock("crafting_station", CraftingStationBlock::new,
            properties -> properties.strength(2.5F).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredBlock<ToolStationBlock> ARMOR_FORGE = BLOCKS.registerBlock("armor_forge",
        properties -> new ToolStationBlock(properties, false, true),
        properties -> properties.mapColor(MapColor.METAL).strength(5F).requiresCorrectToolForDrops().noOcclusion());

    public static final DeferredBlock<ToolStationForgeBlock> TOOL_FORGE = BLOCKS.registerBlock("tool_forge",
        ToolStationForgeBlock::new,
        properties -> properties.mapColor(MapColor.METAL).strength(5F).requiresCorrectToolForDrops());
    public static final DeferredBlock<ToolStationBlock> TOOL_STATION = BLOCKS.registerBlock("tool_station", ToolStationBlock::new,
        properties -> properties.mapColor(MapColor.WOOD).strength(2.5F));

    public static final DeferredBlock<PartTableBlock> STENCIL_TABLE = BLOCKS.registerBlock("stencil_table",
        StencilTableBlock::new, properties -> properties.mapColor(MapColor.WOOD).strength(2.5F).noOcclusion());
    public static final DeferredBlock<PartTableBlock> PART_BUILDER = BLOCKS.registerBlock("part_builder",
        properties -> new PartTableBlock(properties, false), properties -> properties.mapColor(MapColor.WOOD).strength(2.5F).noOcclusion());

    public static final DeferredBlock<PartStorageBlock> PATTERN_CHEST = BLOCKS.registerBlock("pattern_chest",
        PartStorageBlock::new, properties -> properties.mapColor(MapColor.WOOD).strength(2.5F));
    public static final DeferredBlock<PartStorageBlock> PART_CHEST = BLOCKS.registerBlock("part_chest",
        PartStorageBlock::new, properties -> properties.mapColor(MapColor.WOOD).strength(2.5F));

    // TEXTURE_REWORK[masterforge:grout]: replace provisional artwork; preserve registry ID.
    public static final DeferredBlock<Block> GROUT_BLOCK = BLOCKS.registerSimpleBlock("grout",
        props -> props.mapColor(MapColor.TERRACOTTA_GRAY).strength(.6F).sound(SoundType.GRAVEL));
    public static final DeferredBlock<Block> SEARED_BRICKS = BLOCKS.registerSimpleBlock("seared_bricks",
        properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3.0F, 20.0F).requiresCorrectToolForDrops());

    static final SearedMasonry MASONRY =
        new SearedMasonry(BLOCKS, ITEMS, SEARED_BRICKS);

    public static final DeferredBlock<SearedGlassBlock> SEARED_GLASS =
        BLOCKS.registerBlock("seared_glass", SearedGlassBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3F, 20F).requiresCorrectToolForDrops()
                .sound(SoundType.METAL).noOcclusion().randomTicks()
                .isRedstoneConductor((state, level, pos) -> false));

    public static final DeferredBlock<TransparentBlock> CLEAR_GLASS =
        BLOCKS.registerBlock("clear_glass", TransparentBlock::new,
            properties -> properties.strength(.3F).sound(SoundType.GLASS)
                .noOcclusion().isRedstoneConductor((state, level, pos) -> false));

    // TEXTURE_REWORK[masterforge:white_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:orange_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:magenta_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:light_blue_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:yellow_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:lime_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:pink_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:gray_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:light_gray_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:cyan_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:purple_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:blue_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:brown_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:green_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:red_clear_stained_glass]: review the glass tint in builds.
    // TEXTURE_REWORK[masterforge:black_clear_stained_glass]: review the glass tint in builds.
    static final List<DeferredItem<BlockItem>> CLEAR_GLASS_COLORS = registerClearGlassColors();

    private static List<DeferredItem<BlockItem>> registerClearGlassColors() {
        var items = new ArrayList<DeferredItem<BlockItem>>();
        for(var color : DyeColor.values()) {
            var id = color.getSerializedName() + "_clear_stained_glass";
            var glass = BLOCKS.registerBlock(id, props -> new StainedGlassBlock(color, props),
                props -> props.mapColor(color.getMapColor()).strength(.3F).sound(SoundType.GLASS)
                    .noOcclusion().isRedstoneConductor((state, level, pos) -> false));
            items.add(ITEMS.registerSimpleBlockItem(glass));
        }
        return List.copyOf(items);
    }
    public static final DeferredBlock<Block> MUD_BRICKS = BLOCKS.registerSimpleBlock("mud_bricks",
        properties -> properties.mapColor(MapColor.COLOR_BROWN).strength(1.5F).requiresCorrectToolForDrops());

    public static final DeferredBlock<FoundryBlock> SMELTERY_CONTROLLER = BLOCKS.registerBlock("smeltery_controller",
        properties -> new FoundryBlock(properties, false), properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3F));
    public static final DeferredBlock<FoundryBlock> CASTING_TABLE = BLOCKS.registerBlock("casting_table",
        properties -> new FoundryBlock(properties, true), properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3F).noOcclusion());
    public static final DeferredBlock<FoundryBlock> CASTING_BASIN = BLOCKS.registerBlock("casting_basin",
        properties -> new FoundryBlock(properties, true), properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3F).noOcclusion());
    public static final DeferredBlock<FoundryPortBlock> SMELTERY_DRAIN = BLOCKS.registerBlock("smeltery_drain",
        FoundryPortBlock::new, properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3F));
    public static final DeferredBlock<FoundryPortBlock> SEARED_TANK = BLOCKS.registerBlock("seared_tank",
        FoundryPortBlock::new, properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3F).noOcclusion());
    public static final DeferredBlock<FoundryPortBlock> SEARED_GAUGE = BLOCKS.registerBlock("seared_gauge",
        FoundryPortBlock::new, properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3F).noOcclusion());
    public static final DeferredBlock<FoundryPortBlock> SEARED_WINDOW = BLOCKS.registerBlock("seared_window",
        FoundryPortBlock::new, properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3F).noOcclusion());
    public static final DeferredBlock<FoundryPortBlock> FAUCET = BLOCKS.registerBlock("faucet",
        FoundryPortBlock::new, properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(2F).noOcclusion());

    public static final DeferredBlock<FluidChannelBlock> FLUID_CHANNEL =
        BLOCKS.registerBlock("fluid_channel", FluidChannelBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(2F).noOcclusion().requiresCorrectToolForDrops());
    static final List<DeferredItem<BlockItem>> SLIME_CHANNELS = List.of(
        // TEXTURE_REWORK[masterforge:slime_channel_green]: refine the green slime and flow arrows.
        slimeChannel("green", MapColor.COLOR_LIGHT_GREEN),
        // TEXTURE_REWORK[masterforge:slime_channel_blue]: refine the blue slime and flow arrows.
        slimeChannel("blue", MapColor.COLOR_CYAN),
        // TEXTURE_REWORK[masterforge:slime_channel_purple]: refine the purple slime and flow arrows.
        slimeChannel("purple", MapColor.COLOR_PURPLE),
        // TEXTURE_REWORK[masterforge:slime_channel_blood]: refine the red slime and flow arrows.
        slimeChannel("blood", MapColor.COLOR_RED),
        // TEXTURE_REWORK[masterforge:slime_channel_magma]: refine the magma slime and flow arrows.
        slimeChannel("magma", MapColor.COLOR_ORANGE));

    private static DeferredItem<BlockItem> slimeChannel(String color, MapColor mapColor) {
        String name = "slime_channel_" + color;
        var block = BLOCKS.registerBlock(name, SlimeChannelBlock::new, props -> props.mapColor(mapColor)
            .strength(.4F).noOcclusion().noCollision().sound(SoundType.SLIME_BLOCK));
        return ITEMS.registerSimpleBlockItem(block);
    }

    public static final DeferredBlock<TinkerTankBlock> TINKER_TANK =
        BLOCKS.registerBlock("tinker_tank_controller", TinkerTankBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3F, 20F).requiresCorrectToolForDrops());

    public static final DeferredBlock<SearedFurnaceBlock> SEARED_FURNACE =
        BLOCKS.registerBlock("seared_furnace_controller", SearedFurnaceBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3F, 20F).requiresCorrectToolForDrops()
                .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 13 : 0));

    public static final DeferredBlock<Block> TIN_ORE = BLOCKS.registerSimpleBlock("tin_ore",
        properties -> properties.mapColor(MapColor.STONE).strength(3F).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> TIN_BLOCK = BLOCKS.registerSimpleBlock("tin_block",
        properties -> properties.mapColor(MapColor.METAL).strength(4F).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> ALUMINUM_ORE = BLOCKS.registerSimpleBlock("aluminum_ore",
        properties -> properties.mapColor(MapColor.STONE).strength(3F).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> ALUMINUM_BLOCK = metalBlock("aluminum_block");
    public static final DeferredBlock<Block> ALUBRASS_BLOCK = metalBlock("alubrass_block");
    public static final DeferredBlock<Block> BRONZE_BLOCK = BLOCKS.registerSimpleBlock("bronze_block",
        properties -> properties.mapColor(MapColor.METAL).strength(4F).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> COBALT_ORE = netherOre("cobalt_ore");
    public static final DeferredBlock<Block> ARDITE_ORE = netherOre("ardite_ore");
    public static final DeferredBlock<Block> COBALT_BLOCK = metalBlock("cobalt_block");
    public static final DeferredBlock<Block> ARDITE_BLOCK = metalBlock("ardite_block");
    public static final DeferredBlock<Block> MANYULLYN_BLOCK = metalBlock("manyullyn_block");
    public static final DeferredBlock<Block> PIGIRON_BLOCK = metalBlock("pigiron_block");
    public static final DeferredBlock<Block> KNIGHTSLIME_BLOCK = metalBlock("knightslime_block");

    private static DeferredBlock<Block> netherOre(String id) {
        return BLOCKS.registerSimpleBlock(id, properties -> properties.mapColor(MapColor.NETHER)
            .strength(3F).requiresCorrectToolForDrops());
    }

    private static DeferredBlock<Block> metalBlock(String id) {
        return BLOCKS.registerSimpleBlock(id, properties -> properties.mapColor(MapColor.METAL)
            .strength(4F).requiresCorrectToolForDrops());
    }
    public static final DeferredBlock<PowerCell> POWER_CELL = BLOCKS.registerBlock("power_cell",
        PowerCell::new, properties -> properties.strength(4F));
    public static final DeferredBlock<Block> FIREWOOD = BLOCKS.registerSimpleBlock("firewood",
        properties -> properties.strength(2F).sound(SoundType.WOOD));
    public static final DeferredBlock<Block> LAVAWOOD = BLOCKS.registerSimpleBlock("lavawood",
        properties -> properties.strength(2F).sound(SoundType.WOOD));
    // TEXTURE_REWORK[masterforge:mud_brick_slab], TEXTURE_REWORK[masterforge:mud_brick_stairs]: review alongside the full brick.
    static final List<DeferredItem<BlockItem>> MUD_BRICK_SHAPES = MasonryShapes.register(
        BLOCKS, ITEMS, "mud_brick", MUD_BRICKS, props -> props.mapColor(MapColor.COLOR_BROWN).strength(1.5F)
            .requiresCorrectToolForDrops());
    // TEXTURE_REWORK[masterforge:firewood_slab], TEXTURE_REWORK[masterforge:firewood_stairs]: review the animated surface.
    static final List<DeferredItem<BlockItem>> FIREWOOD_SHAPES = MasonryShapes.register(
        BLOCKS, ITEMS, "firewood", FIREWOOD, props -> props.strength(2F).sound(SoundType.WOOD));
    // TEXTURE_REWORK[masterforge:lavawood_slab], TEXTURE_REWORK[masterforge:lavawood_stairs]: review the lava-soaked surface.
    static final List<DeferredItem<BlockItem>> LAVAWOOD_SHAPES = MasonryShapes.register(
        BLOCKS, ITEMS, "lavawood", LAVAWOOD, props -> props.strength(2F).sound(SoundType.WOOD));
    // TEXTURE_REWORK[masterforge:modifier_glow]: revise the light patch placed by the Glowing modifier.
    public static final DeferredBlock<ModifierGlowBlock> MODIFIER_GLOW = BLOCKS.registerBlock(
        "modifier_glow", ModifierGlowBlock::new,
        properties -> properties.noCollision().noOcclusion().instabreak().noLootTable().lightLevel(state -> 14));
    public static final DeferredBlock<PunjiBlock> PUNJI_BLOCK = BLOCKS.registerBlock("punji_sticks", PunjiBlock::new,
        properties -> properties.mapColor(MapColor.PLANT).strength(3F).noCollision().noOcclusion()
            .sound(SoundType.BAMBOO));
    public static final DeferredBlock<LadderBlock> STONE_LADDER = BLOCKS.registerBlock(
        "stone_ladder", LadderBlock::new,
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.LADDER)
            .strength(.1F).sound(SoundType.STONE));
    public static final DeferredBlock<TorchBlock> STONE_TORCH = BLOCKS.registerBlock(
        "stone_torch", props -> new TorchBlock(ParticleTypes.FLAME, props),
        ModBlocks::stoneTorchProperties);
    public static final DeferredBlock<WallTorchBlock> WALL_STONE_TORCH = BLOCKS.registerBlock(
        "wall_stone_torch", props -> new WallTorchBlock(ParticleTypes.FLAME, props),
        props -> stoneTorchProperties(props).overrideLootTable(STONE_TORCH.get().getLootTable()));

    private static BlockBehaviour.Properties stoneTorchProperties(
            BlockBehaviour.Properties props) {
        return props.noCollision().instabreak().lightLevel(state -> 14).sound(SoundType.STONE)
            .pushReaction(PushReaction.POPPED);
    }
    public static final DeferredBlock<RackBlock> DRYING_RACK = rack("drying_rack");
    public static final DeferredBlock<RackBlock> ITEM_RACK = rack("item_rack");
    public static final DeferredBlock<WoodenHopperBlock> WOODEN_HOPPER = BLOCKS.registerBlock("wooden_hopper", WoodenHopperBlock::new,
        props -> props.mapColor(MapColor.WOOD).strength(2F).noOcclusion().sound(SoundType.WOOD));
    public static final DeferredBlock<RailBlock> WOOD_RAIL = woodenRail("wood_rail");
    public static final DeferredBlock<RailBlock> WOOD_RAIL_TRAPDOOR = woodenRail("wood_rail_trapdoor");
    public static final DeferredBlock<FancyFrameSurface> FANCY_FRAME_SURFACE = BLOCKS.registerBlock("fancy_frame_surface",
        FancyFrameSurface::new, properties -> properties.noCollision().noOcclusion().noLootTable());

    private static DeferredBlock<RailBlock> woodenRail(String name) {
        return BLOCKS.registerBlock(name, RailBlock::new,
            props -> props.noCollision().strength(.2F).sound(SoundType.WOOD));
    }
    static final DeferredBlock<Block> DRIED_CLAY =
        BLOCKS.registerSimpleBlock("dried_clay", properties -> properties.mapColor(MapColor.CLAY).strength(.6F));
    static final BrownstoneMasonry BROWNSTONE_MASONRY = new BrownstoneMasonry(BLOCKS, ITEMS, DRIED_CLAY);

    private static DeferredBlock<RackBlock> rack(String name) {
        return BLOCKS.registerBlock(name, RackBlock::new,
            properties -> properties.mapColor(MapColor.WOOD).strength(1.5F).noOcclusion()
                .sound(SoundType.WOOD));
    }
    public static final DeferredBlock<UndeadSoilBlock> GRAVEYARD_SOIL = BLOCKS.registerBlock("graveyard_soil",
        properties -> new UndeadSoilBlock(properties, false), properties -> properties.strength(0.5F));
    public static final DeferredBlock<UndeadSoilBlock> CONSECRATED_SOIL = BLOCKS.registerBlock("consecrated_soil",
        properties -> new UndeadSoilBlock(properties, true), properties -> properties.strength(0.5F));
    // TEXTURE_REWORK[masterforge:green_slimy_mud]: replace the temporary tinted item.
    public static final DeferredBlock<? extends Block> GREEN_SLIMY_MUD_BLOCK = BLOCKS.registerBlock("green_slimy_mud", SlimyMudBlock::new,
        props -> props.mapColor(MapColor.COLOR_LIGHT_GREEN).strength(.6F).sound(SoundType.MUD));
    // TEXTURE_REWORK[masterforge:blue_slimy_mud]: replace the temporary tinted item.
    public static final DeferredBlock<? extends Block> BLUE_SLIMY_MUD_BLOCK = BLOCKS.registerBlock("blue_slimy_mud", SlimyMudBlock::new,
        props -> props.mapColor(MapColor.COLOR_BLUE).strength(.6F).sound(SoundType.MUD));
    // TEXTURE_REWORK[masterforge:magma_slimy_mud]: replace the temporary tinted item.
    public static final DeferredBlock<? extends Block> MAGMA_SLIMY_MUD_BLOCK = BLOCKS.registerSimpleBlock("magma_slimy_mud",
        props -> props.mapColor(MapColor.COLOR_ORANGE).strength(.6F).sound(SoundType.MUD));
    // TEXTURE_REWORK[masterforge:congealed_blue_slime]: replace the temporary tinted item.
    public static final DeferredBlock<SlimeBlock> CONGEALED_BLUE_SLIME_BLOCK =
        slimeGel("congealed_blue_slime", MapColor.COLOR_CYAN);
    // TEXTURE_REWORK[masterforge:slimy_soil]: revise the provisional island surface.
    public static final DeferredBlock<SlimyTurfBlock> SLIMY_SOIL = slimyTurf("slimy_soil", false);
    // TEXTURE_REWORK[masterforge:congealed_purple_slime]: refine gel texture.
    public static final DeferredBlock<SlimeBlock> CONGEALED_PURPLE_SLIME_BLOCK =
        slimeGel("congealed_purple_slime", MapColor.COLOR_PURPLE);
    // TEXTURE_REWORK[masterforge:congealed_magma_slime]: refine warm gel texture.
    public static final DeferredBlock<SlimeBlock> CONGEALED_MAGMA_SLIME_BLOCK =
        slimeGel("congealed_magma_slime", MapColor.COLOR_ORANGE);
    public static final DeferredBlock<SlimeBlock> CONGEALED_GREEN_SLIME_BLOCK =
        slimeGel("congealed_green_slime", MapColor.COLOR_LIGHT_GREEN);
    public static final DeferredBlock<SlimeBlock> CONGEALED_BLOOD_SLIME_BLOCK =
        slimeGel("congealed_blood_slime", MapColor.COLOR_RED);
    static final List<DeferredItem<BlockItem>> FULL_SLIME_BLOCKS = List.of(
        // TEXTURE_REWORK[masterforge:blue_slime_block]: compare the smooth gel with congealed blue slime.
        fullSlimeBlock("blue_slime_block", MapColor.COLOR_CYAN),
        // TEXTURE_REWORK[masterforge:purple_slime_block]: compare the smooth gel with congealed purple slime.
        fullSlimeBlock("purple_slime_block", MapColor.COLOR_PURPLE),
        // TEXTURE_REWORK[masterforge:magma_slime_block]: compare the smooth gel with congealed magma slime.
        fullSlimeBlock("magma_slime_block", MapColor.COLOR_ORANGE),
        // TEXTURE_REWORK[masterforge:blood_slime_block]: compare the smooth gel with congealed blood slime.
        fullSlimeBlock("blood_slime_block", MapColor.COLOR_RED));

    private static DeferredItem<BlockItem> fullSlimeBlock(String id, MapColor color) {
        return ITEMS.registerSimpleBlockItem(slimeGel(id, color));
    }
    // TEXTURE_REWORK[masterforge:magma_slimy_soil]: replace the island surface.
    public static final DeferredBlock<SlimyTurfBlock> MAGMA_SLIMY_SOIL = slimyTurf("magma_slimy_soil", true);
    // TEXTURE_REWORK[masterforge:slimy_dirt]: refine the bare blue soil.
    public static final DeferredBlock<Block> SLIMY_DIRT = BLOCKS.registerSimpleBlock("slimy_dirt",
        properties -> properties.mapColor(MapColor.COLOR_CYAN).strength(.5F).sound(SoundType.GRAVEL));
    // TEXTURE_REWORK[masterforge:magma_slimy_dirt]: refine the bare magma soil.
    public static final DeferredBlock<Block> MAGMA_SLIMY_DIRT = BLOCKS.registerSimpleBlock("magma_slimy_dirt",
        properties -> properties.mapColor(MapColor.COLOR_ORANGE).strength(.5F).sound(SoundType.GRAVEL));

    private static DeferredBlock<SlimyTurfBlock> slimyTurf(String id, boolean magma) {
        return BLOCKS.registerBlock(id, properties -> new SlimyTurfBlock(properties, magma),
            properties -> properties.mapColor(magma ? MapColor.COLOR_ORANGE : MapColor.COLOR_CYAN).strength(.5F).randomTicks()
                .sound(SoundType.GRASS));
    }

    // TEXTURE_REWORK[masterforge:purple_slime_foliage]: revise leaves and fruit sprites.
    public static final DeferredBlock<LeavesBlock> PURPLE_SLIME_FOLIAGE = slimeLeaves("purple_slime_foliage", MapColor.COLOR_PURPLE);
    // TEXTURE_REWORK[masterforge:blue_slime_foliage]: revise the temporary foliage art.
    public static final DeferredBlock<LeavesBlock> BLUE_SLIME_FOLIAGE = slimeLeaves("blue_slime_foliage", MapColor.COLOR_CYAN);
    // TEXTURE_REWORK[masterforge:orange_slime_foliage]: revise the temporary foliage art.
    public static final DeferredBlock<LeavesBlock> ORANGE_SLIME_FOLIAGE = slimeLeaves("orange_slime_foliage", MapColor.COLOR_ORANGE);
    // TEXTURE_REWORK[masterforge:blue_slime_sapling]: replace the preliminary stem and tips.
    public static final DeferredBlock<SlimeSaplingBlock> BLUE_SLIME_SAPLING = slimeSapling(
        "blue_slime_sapling", SlimeTreeFeature.Kind.BLUE);
    // TEXTURE_REWORK[masterforge:purple_slime_sapling]: replace the preliminary stem and tips.
    public static final DeferredBlock<SlimeSaplingBlock> PURPLE_SLIME_SAPLING = slimeSapling(
        "purple_slime_sapling", SlimeTreeFeature.Kind.PURPLE);
    // TEXTURE_REWORK[masterforge:magma_slime_sapling]: replace the preliminary stem and tips.
    public static final DeferredBlock<SlimeSaplingBlock> MAGMA_SLIME_SAPLING = slimeSapling(
        "magma_slime_sapling", SlimeTreeFeature.Kind.MAGMA);

    // TEXTURE_REWORK[masterforge:blue_slime_liquid]: revise pale-blue pool surface.
    public static final DeferredBlock<LiquidBlock> BLUE_SLIME_LIQUID = slimeLiquid(
        "blue_slime_liquid", Metal.BLUE_SLIME, MapColor.COLOR_CYAN);
    // TEXTURE_REWORK[masterforge:purple_slime_liquid]: revise purple pool surface.
    public static final DeferredBlock<LiquidBlock> PURPLE_SLIME_LIQUID = slimeLiquid(
        "purple_slime_liquid", Metal.PURPLE_SLIME, MapColor.COLOR_PURPLE);

    private static DeferredBlock<LiquidBlock> slimeLiquid(String id,
            Metal material, MapColor color) {
        return BLOCKS.registerBlock(id, properties -> new LiquidBlock(
            (FlowingFluid)ModFluids.source(material), properties),
            properties -> properties.mapColor(color).replaceable().noCollision().strength(100F).noLootTable().liquid()
                .pushReaction(PushReaction.POPPED).sound(SoundType.EMPTY));
    }

    private static DeferredBlock<SlimeBlock> slimeGel(String id, MapColor color) {
        return BLOCKS.registerBlock(id, SlimeBlock::new,
            properties -> properties.mapColor(color).strength(.5F).friction(.8F).bounceRestitution(1F)
                .sound(SoundType.SLIME_BLOCK));
    }

    private static DeferredBlock<LeavesBlock> slimeLeaves(String id, MapColor color) {
        return BLOCKS.registerBlock(id, properties -> new LeavesBlock(
            AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties),
            properties -> properties.mapColor(color).strength(.25F).noOcclusion().randomTicks()
                .sound(SoundType.GRASS));
    }

    private static DeferredBlock<SlimeSaplingBlock> slimeSapling(String id,
            SlimeTreeFeature.Kind kind) {
        return BLOCKS.registerBlock(id, properties -> new SlimeSaplingBlock(properties, kind),
            properties -> properties.noCollision().strength(0F).randomTicks().sound(SoundType.GRASS));
    }

    // TEXTURE_REWORK[masterforge:blue_slime_grass]: review the foliage palette with the other island plants.
    public static final DeferredBlock<SlimyPlantBlock> BLUE_SLIME_GRASS =
        slimyPlant("blue_slime_grass", MapColor.COLOR_CYAN);
    // TEXTURE_REWORK[masterforge:blue_slime_fern]: review the foliage palette with the other island plants.
    public static final DeferredBlock<SlimyPlantBlock> BLUE_SLIME_FERN =
        slimyPlant("blue_slime_fern", MapColor.COLOR_CYAN);
    // TEXTURE_REWORK[masterforge:purple_slime_grass]: review the foliage palette with the other island plants.
    public static final DeferredBlock<SlimyPlantBlock> PURPLE_SLIME_GRASS =
        slimyPlant("purple_slime_grass", MapColor.COLOR_PURPLE);
    // TEXTURE_REWORK[masterforge:purple_slime_fern]: review the foliage palette with the other island plants.
    public static final DeferredBlock<SlimyPlantBlock> PURPLE_SLIME_FERN =
        slimyPlant("purple_slime_fern", MapColor.COLOR_PURPLE);
    // TEXTURE_REWORK[masterforge:orange_slime_grass]: review the foliage palette with the other island plants.
    public static final DeferredBlock<SlimyPlantBlock> ORANGE_SLIME_GRASS =
        slimyPlant("orange_slime_grass", MapColor.COLOR_ORANGE);
    // TEXTURE_REWORK[masterforge:orange_slime_fern]: review the foliage palette with the other island plants.
    public static final DeferredBlock<SlimyPlantBlock> ORANGE_SLIME_FERN =
        slimyPlant("orange_slime_fern", MapColor.COLOR_ORANGE);

    private static DeferredBlock<SlimyPlantBlock> slimyPlant(String id, MapColor color) {
        return BLOCKS.registerBlock(id, SlimyPlantBlock::new,
            properties -> properties.mapColor(color).noCollision().replaceable().instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED));
    }

    // TEXTURE_REWORK[masterforge:blue_slime_vine]: refine the hanging vine texture.
    public static final DeferredBlock<SlimeVineBlock> BLUE_SLIME_VINE =
        BLOCKS.registerBlock("blue_slime_vine", SlimeVineBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_CYAN).strength(.2F).noCollision().replaceable()
                .randomTicks().sound(SoundType.VINE));
    // TEXTURE_REWORK[masterforge:purple_slime_vine]: refine the hanging vine texture.
    public static final DeferredBlock<SlimeVineBlock> PURPLE_SLIME_VINE =
        BLOCKS.registerBlock("purple_slime_vine", SlimeVineBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_PURPLE).strength(.2F).noCollision().replaceable()
                .randomTicks().sound(SoundType.VINE));

    static void init() {}
}
