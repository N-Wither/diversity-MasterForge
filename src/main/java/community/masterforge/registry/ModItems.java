package community.masterforge.registry;

import static community.masterforge.registry.ModRegistries.ITEMS;

import community.masterforge.gadget.FancyFrame;
import community.masterforge.gadget.Glowball;
import community.masterforge.gadget.MomsSpaghetti;
import community.masterforge.gadget.PiggybackCarrier;
import community.masterforge.gadget.SlimeGadgets;
import community.masterforge.parts.MaterialShardItem;
import community.masterforge.power.PowerCell;
import community.masterforge.smeltery.Metal;
import community.masterforge.smeltery.SearedTankItem;
import community.masterforge.station.ToolStationForgeBlock;
import community.masterforge.tool.Material;
import community.masterforge.tool.MendingMoss;
import community.masterforge.tool.ModularAmmo;
import community.masterforge.tool.ModularArmor;
import community.masterforge.tool.ModularBow;
import community.masterforge.tool.ModularTool;
import community.masterforge.tool.ToolType;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.aquiferic.diversitycore.content.item.GuidebookItem;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.registries.DeferredItem;

public final class ModItems {
    private ModItems() {}

    // TEXTURE_REWORK[masterforge:crafting_station]: review the grid and wooden table legs together.
    public static final DeferredItem<BlockItem> CRAFTING_STATION_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.CRAFTING_STATION);
    public static final DeferredItem<BlockItem> ARMOR_FORGE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ARMOR_FORGE);
    // TEXTURE_REWORK[masterforge:tool_forge]: revise forge work surface and metal supports.
    public static final DeferredItem<BlockItem> TOOL_FORGE_ITEM = ITEMS.registerItem("tool_forge",
        properties -> new ToolStationForgeBlock.Item(ModBlocks.TOOL_FORGE.get(), properties.useBlockDescriptionPrefix()));
    // TEXTURE_REWORK[masterforge:tool_station]: replace provisional artwork; preserve registry ID.
    public static final DeferredItem<BlockItem> TOOL_STATION_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.TOOL_STATION);
    // TEXTURE_REWORK[masterforge:stencil_table]: replace stencil work surface and table sides.
    public static final DeferredItem<BlockItem> STENCIL_TABLE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.STENCIL_TABLE);
    // TEXTURE_REWORK[masterforge:part_builder]: replace component work surface and table sides.
    public static final DeferredItem<BlockItem> PART_BUILDER_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.PART_BUILDER);
    // TEXTURE_REWORK[masterforge:wood_shard]: replace provisional wooden offcut icon.
    public static final DeferredItem<MaterialShardItem> WOOD_SHARD = ITEMS.registerItem("wood_shard",
        properties -> new MaterialShardItem(properties, Material.WOOD));
    // TEXTURE_REWORK[masterforge:blank_pattern]: replace blank stencil sprite.
    public static final DeferredItem<Item> BLANK_PATTERN = ITEMS.registerSimpleItem("blank_pattern");
    // TEXTURE_REWORK[masterforge:pattern_chest]: replace template storage box artwork.
    public static final DeferredItem<BlockItem> PATTERN_CHEST_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.PATTERN_CHEST);
    // TEXTURE_REWORK[masterforge:part_chest]: replace part storage box artwork.
    public static final DeferredItem<BlockItem> PART_CHEST_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.PART_CHEST);
    public static final DeferredItem<BlockItem> GROUT = ITEMS.registerSimpleBlockItem(ModBlocks.GROUT_BLOCK);
    // TEXTURE_REWORK[masterforge:seared_brick]: replace provisional artwork; preserve registry ID.
    public static final DeferredItem<Item> SEARED_BRICK = ITEMS.registerSimpleItem("seared_brick");
    // TEXTURE_REWORK[masterforge:seared_bricks]: replace provisional artwork; preserve registry ID.
    public static final DeferredItem<BlockItem> SEARED_BRICKS_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.SEARED_BRICKS);
    // TEXTURE_REWORK[masterforge:seared_glass]: revise the frame and its connected faces.
    public static final DeferredItem<BlockItem> SEARED_GLASS_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.SEARED_GLASS);
    // TEXTURE_REWORK[masterforge:clear_glass]: review the clear glass border in connected walls.
    public static final DeferredItem<BlockItem> CLEAR_GLASS_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.CLEAR_GLASS);

    // TEXTURE_REWORK[masterforge:mud_brick]: review the mud brick sprite with the block surface.
    public static final DeferredItem<Item> MUD_BRICK = ITEMS.registerSimpleItem("mud_brick");
    // TEXTURE_REWORK[masterforge:mud_bricks]: review the fired mud block surface.
    public static final DeferredItem<BlockItem> MUD_BRICKS_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.MUD_BRICKS);
    // TEXTURE_REWORK[masterforge:smeltery_controller]: replace provisional controller panel.
    public static final DeferredItem<BlockItem> SMELTERY_CONTROLLER_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.SMELTERY_CONTROLLER);
    // TEXTURE_REWORK[masterforge:casting_table]: replace provisional casting surface.
    public static final DeferredItem<BlockItem> CASTING_TABLE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.CASTING_TABLE);
    // TEXTURE_REWORK[masterforge:seared_gauge]: revise the measuring frame and its glass faces.
    public static final DeferredItem<SearedTankItem> SEARED_GAUGE_ITEM = ITEMS.registerItem("seared_gauge",
        properties -> new SearedTankItem(ModBlocks.SEARED_GAUGE.get(), properties.useBlockDescriptionPrefix()));
    // TEXTURE_REWORK[masterforge:seared_window]: revise the tall glass window and surrounding bricks.
    public static final DeferredItem<SearedTankItem> SEARED_WINDOW_ITEM = ITEMS.registerItem("seared_window",
        properties -> new SearedTankItem(ModBlocks.SEARED_WINDOW.get(), properties.useBlockDescriptionPrefix()));
    // TEXTURE_REWORK[masterforge:casting_basin]: revise rim, inner faces and basin surfaces.
    public static final DeferredItem<BlockItem> CASTING_BASIN_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.CASTING_BASIN);
    // TEXTURE_REWORK[masterforge:smeltery_drain]: revise drain inlet and outlet.
    public static final DeferredItem<BlockItem> SMELTERY_DRAIN_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.SMELTERY_DRAIN);
    // TEXTURE_REWORK[masterforge:seared_tank]: revise fuel tank frame and glass.
    public static final DeferredItem<SearedTankItem> SEARED_TANK_ITEM = ITEMS.registerItem("seared_tank",
        properties -> new SearedTankItem(ModBlocks.SEARED_TANK.get(), properties.useBlockDescriptionPrefix()));
    // TEXTURE_REWORK[masterforge:faucet]: revise spout surfaces and outlet.
    public static final DeferredItem<BlockItem> FAUCET_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.FAUCET);

    // TEXTURE_REWORK[masterforge:workshop_guide]: keep the item and cover artwork in sync.
    public static final DeferredItem<GuidebookItem> WORKSHOP_GUIDE = ITEMS.registerItem("workshop_guide", GuidebookItem::new);
    public static final Identifier WORKSHOP_BOOK = WORKSHOP_GUIDE.getId();

    public static ItemStack workshopGuide() {
        return WORKSHOP_GUIDE.get().getDefaultInstance();
    }

    // TEXTURE_REWORK[masterforge:fluid_channel]: revise the channel walls and flow arrow.
    public static final DeferredItem<BlockItem> FLUID_CHANNEL_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.FLUID_CHANNEL);
    // TEXTURE_REWORK[masterforge:tinker_tank_controller]: revise the fluid controller frame.
    public static final DeferredItem<BlockItem> TINKER_TANK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.TINKER_TANK);
    // TEXTURE_REWORK[masterforge:seared_furnace_controller]: revise heated and cold control panels.
    public static final DeferredItem<BlockItem> SEARED_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.SEARED_FURNACE);
    // TEXTURE_REWORK[masterforge:tin_ore]: replace temporary iron ore sprite with tin ore artwork.
    public static final DeferredItem<BlockItem> TIN_ORE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.TIN_ORE);
    // TEXTURE_REWORK[masterforge:raw_tin]: replace temporary raw metal sprite.
    public static final DeferredItem<Item> RAW_TIN = ITEMS.registerSimpleItem("raw_tin");
    // TEXTURE_REWORK[masterforge:tin_ingot]: replace tinted ingot artwork.
    public static final DeferredItem<Item> TIN_INGOT = ITEMS.registerSimpleItem("tin_ingot");
    // TEXTURE_REWORK[masterforge:tin_block]: replace provisional metal block artwork.
    public static final DeferredItem<BlockItem> TIN_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.TIN_BLOCK);
    // TEXTURE_REWORK[masterforge:aluminum_ore]: refine the pale ore flecks.
    public static final DeferredItem<BlockItem> ALUMINUM_ORE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ALUMINUM_ORE);
    // TEXTURE_REWORK[masterforge:raw_aluminum]: refine the raw aluminum profile.
    public static final DeferredItem<Item> RAW_ALUMINUM = ITEMS.registerSimpleItem("raw_aluminum");
    // TEXTURE_REWORK[masterforge:aluminum_ingot]: refine the aluminum finish.
    public static final DeferredItem<Item> ALUMINUM_INGOT = ITEMS.registerSimpleItem("aluminum_ingot");
    // TEXTURE_REWORK[masterforge:alubrass_ingot]: refine the aluminum brass finish.
    public static final DeferredItem<Item> ROSE_GOLD_INGOT = ITEMS.registerSimpleItem("rose_gold_ingot");
    public static final DeferredItem<Item> ALUBRASS_INGOT = ITEMS.registerSimpleItem("alubrass_ingot");
    // TEXTURE_REWORK[masterforge:aluminum_block]: refine the fore-edge and metal surface.
    public static final DeferredItem<BlockItem> ALUMINUM_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ALUMINUM_BLOCK);
    // TEXTURE_REWORK[masterforge:alubrass_block]: refine the fore-edge and alloy surface.
    public static final DeferredItem<BlockItem> ALUBRASS_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ALUBRASS_BLOCK);

    // TEXTURE_REWORK[masterforge:bronze_ingot]: replace tinted ingot artwork.
    public static final DeferredItem<Item> BRONZE_INGOT = ITEMS.registerSimpleItem("bronze_ingot");
    // TEXTURE_REWORK[masterforge:bronze_block]: replace provisional metal block artwork.
    public static final DeferredItem<BlockItem> BRONZE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.BRONZE_BLOCK);
    // TEXTURE_REWORK[masterforge:cobalt_ore]: revise the Nether ore sprite.
    public static final DeferredItem<BlockItem> COBALT_ORE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.COBALT_ORE);
    // TEXTURE_REWORK[masterforge:ardite_ore]: revise the Nether ore sprite.
    public static final DeferredItem<BlockItem> ARDITE_ORE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ARDITE_ORE);
    // TEXTURE_REWORK[masterforge:cobalt_ingot]: revise the ingot sprite.
    public static final DeferredItem<Item> COBALT_INGOT = ITEMS.registerSimpleItem("cobalt_ingot");
    // TEXTURE_REWORK[masterforge:ardite_ingot]: revise the ingot sprite.
    public static final DeferredItem<Item> ARDITE_INGOT = ITEMS.registerSimpleItem("ardite_ingot");
    // TEXTURE_REWORK[masterforge:manyullyn_ingot]: revise the ingot sprite.
    public static final DeferredItem<Item> MANYULLYN_INGOT = ITEMS.registerSimpleItem("manyullyn_ingot");
    // TEXTURE_REWORK[masterforge:cobalt_block]: revise the block sprite.
    public static final DeferredItem<BlockItem> COBALT_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.COBALT_BLOCK);
    // TEXTURE_REWORK[masterforge:ardite_block]: revise the block sprite.
    public static final DeferredItem<BlockItem> ARDITE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ARDITE_BLOCK);
    // TEXTURE_REWORK[masterforge:manyullyn_block]: revise the block sprite.
    public static final DeferredItem<BlockItem> MANYULLYN_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.MANYULLYN_BLOCK);

    // TEXTURE_REWORK[masterforge:pigiron_ingot]: replace provisional ingot tint.
    public static final DeferredItem<Item> PIGIRON_INGOT = ITEMS.registerSimpleItem("pigiron_ingot");
    // TEXTURE_REWORK[masterforge:pigiron_block]: replace provisional storage block texture.
    public static final DeferredItem<BlockItem> PIGIRON_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.PIGIRON_BLOCK);
    // TEXTURE_REWORK[masterforge:knightslime_ingot]: replace provisional ingot tint.
    public static final DeferredItem<Item> KNIGHTSLIME_INGOT = ITEMS.registerSimpleItem("knightslime_ingot");
    // TEXTURE_REWORK[masterforge:knightslime_block]: replace provisional storage block texture.
    public static final DeferredItem<BlockItem> KNIGHTSLIME_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.KNIGHTSLIME_BLOCK);
    public static final DeferredItem<BlockItem> SEARED_LAMP = ITEMS.registerSimpleBlockItem(ModBlocks.SEARED_LAMP);
    public static final DeferredItem<Item> STEEL_SHARD = ITEMS.registerSimpleItem("steel_shard");
    public static final DeferredItem<Item> KNIGHTMETAL_SHARD = ITEMS.registerSimpleItem("knightmetal_shard");
    public static final DeferredItem<Item> ENDER_SLIME_CRYSTAL = ITEMS.registerSimpleItem("ender_slime_crystal");
    public static final DeferredItem<BlockItem> ENDER_SLIMY_MUD = ITEMS.registerSimpleBlockItem(ModBlocks.ENDER_SLIMY_MUD);
    public static final DeferredItem<Item> STEEL_NUGGET = ITEMS.registerSimpleItem("steel_nugget");
    public static final DeferredItem<Item> KNIGHTMETAL_NUGGET = ITEMS.registerSimpleItem("knightmetal_nugget");
    public static final DeferredItem<Item> KNIGHTMETAL_INGOT = ITEMS.registerSimpleItem("knightmetal_ingot");
    public static final DeferredItem<Item> SKY_EGG = egg("sky_slime_spawn_egg", ModEntities.BLUE_SLIME);
    public static final DeferredItem<Item> ENDER_EGG = egg("ender_slime_spawn_egg", ModEntities.ENDER_SLIME);
    public static final DeferredItem<Item> TERRA_EGG = egg("terracube_spawn_egg", ModEntities.TERRACUBE);

    private static DeferredItem<Item> egg(String name, java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<?>> type) {
        return ITEMS.registerItem(name, props -> new net.minecraft.world.item.SpawnEggItem(props.spawnEgg(type.get())));
    }

    // TEXTURE_REWORK[masterforge:purple_slimeball]: replace provisional tint.
    public static final DeferredItem<Item> PURPLE_SLIMEBALL = ITEMS.registerSimpleItem("purple_slimeball");
    // TEXTURE_REWORK[masterforge:bacon]: replace temporary porkchop icon.
    public static final DeferredItem<Item> BACON = ITEMS.registerSimpleItem("bacon",
        properties -> properties.food(new FoodProperties.Builder().nutrition(3).saturationModifier(.5F).build()));
    public static final DeferredItem<BlockItem> POWER_CELL_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.POWER_CELL);
    public static final DeferredItem<PowerCell.Portable> PORTABLE_POWER_CELL = ITEMS.registerItem("portable_power_cell",
        PowerCell.Portable::new);
    public static final DeferredItem<Item> CERTUS_UPGRADE = ITEMS.registerSimpleItem("certus_upgrade");
    public static final DeferredItem<Item> FLUIX_UPGRADE = ITEMS.registerSimpleItem("fluix_upgrade");
    // TEXTURE_REWORK[masterforge:hard_spaghetti]: refine the raw noodle bundle.
    public static final DeferredItem<Item> HARD_SPAGHETTI = ITEMS.registerSimpleItem("hard_spaghetti");
    // TEXTURE_REWORK[masterforge:wet_spaghetti]: refine the soaked noodles.
    public static final DeferredItem<Item> WET_SPAGHETTI = ITEMS.registerSimpleItem("wet_spaghetti");
    // TEXTURE_REWORK[masterforge:cold_spaghetti]: refine the dried noodle plate.
    public static final DeferredItem<Item> COLD_SPAGHETTI = ITEMS.registerSimpleItem("cold_spaghetti");
    // TEXTURE_REWORK[masterforge:moms_spaghetti]: refine the finished dish.
    public static final DeferredItem<MomsSpaghetti> MOMS_SPAGHETTI = ITEMS.registerItem("moms_spaghetti", MomsSpaghetti::new);
    // TEXTURE_REWORK[masterforge:firewood]: revise the blazing wood block material.
    public static final DeferredItem<BlockItem> FIREWOOD_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.FIREWOOD);
    // TEXTURE_REWORK[masterforge:lavawood]: revise the lava-soaked wood block material.
    public static final DeferredItem<BlockItem> LAVAWOOD_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.LAVAWOOD);
    // TEXTURE_REWORK[masterforge:glowing_ingredient]: revise the luminous eye asset.
    public static final DeferredItem<Item> GLOWING_INGREDIENT = ITEMS.registerSimpleItem("glowing_ingredient");
    // TEXTURE_REWORK[masterforge:glowball]: revise the luminous orb and glints.
    public static final DeferredItem<Glowball.ThrowableItem> GLOWBALL = ITEMS.registerItem("glowball", Glowball.ThrowableItem::new);
    // TEXTURE_REWORK[masterforge:punji_sticks]: revise tip shading and tied base.
    public static final DeferredItem<BlockItem> PUNJI_STICKS = ITEMS.registerSimpleBlockItem(ModBlocks.PUNJI_BLOCK);
    // TEXTURE_REWORK[masterforge:stone_stick]: replace the provisional stone rod.
    public static final DeferredItem<Item> STONE_STICK = ITEMS.registerSimpleItem("stone_stick");
    // TEXTURE_REWORK[masterforge:stone_ladder]: refine the stone rungs and side rails.
    public static final DeferredItem<BlockItem> STONE_LADDER_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.STONE_LADDER);
    // TEXTURE_REWORK[masterforge:stone_torch]: refine the stone handle and lit coal.
    public static final DeferredItem<StandingAndWallBlockItem> STONE_TORCH_ITEM = ITEMS.registerItem(
        "stone_torch", props -> new StandingAndWallBlockItem(ModBlocks.STONE_TORCH.get(), ModBlocks.WALL_STONE_TORCH.get(),
            Direction.DOWN, props.useBlockDescriptionPrefix()));
    // TEXTURE_REWORK[masterforge:drying_rack]: replace the provisional oak rails.
    public static final DeferredItem<BlockItem> DRYING_RACK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.DRYING_RACK);
    // TEXTURE_REWORK[masterforge:item_rack]: replace the provisional oak rails.
    public static final DeferredItem<BlockItem> ITEM_RACK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ITEM_RACK);
    // TEXTURE_REWORK[masterforge:wooden_hopper]: refine the funnel rim and spout.
    public static final DeferredItem<BlockItem> WOODEN_HOPPER_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.WOODEN_HOPPER);
    // TEXTURE_REWORK[masterforge:wood_rail]: refine the wooden tracks and sleepers.
    public static final DeferredItem<BlockItem> WOOD_RAIL_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.WOOD_RAIL);
    // TEXTURE_REWORK[masterforge:wood_rail_trapdoor]: make the unloading hatch more distinct.
    public static final DeferredItem<BlockItem> WOOD_RAIL_TRAPDOOR_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.WOOD_RAIL_TRAPDOOR);
    static final EnumMap<FancyFrame.Style, DeferredItem<FancyFrame.FrameItem>> FRAME_ITEMS = new EnumMap<>(FancyFrame.Style.class);
    static {
        // TEXTURE_REWORK[masterforge:fancy_frame_jewel]: refine the inset gems and inset tile.
        registerFrame(FancyFrame.Style.JEWEL);
        // TEXTURE_REWORK[masterforge:fancy_frame_cobalt]: refine the blue metal border.
        registerFrame(FancyFrame.Style.COBALT);
        // TEXTURE_REWORK[masterforge:fancy_frame_ardite]: refine the orange metal border.
        registerFrame(FancyFrame.Style.ARDITE);
        // TEXTURE_REWORK[masterforge:fancy_frame_manyullyn]: refine the violet metal border.
        registerFrame(FancyFrame.Style.MANYULLYN);
        // TEXTURE_REWORK[masterforge:fancy_frame_gold]: refine the gilt edges.
        registerFrame(FancyFrame.Style.GOLD);
        // TEXTURE_REWORK[masterforge:fancy_frame_clear]: refine the glass corners.
        registerFrame(FancyFrame.Style.CLEAR);
        // TEXTURE_REWORK[masterforge:fancy_frame_alubrass]: refine the brass border.
        registerFrame(FancyFrame.Style.ALUBRASS);
    }
    // TEXTURE_REWORK[masterforge:cobalt_nugget]: distinguish the cobalt granule from other nuggets.
    public static final DeferredItem<Item> COBALT_NUGGET = ITEMS.registerSimpleItem("cobalt_nugget");
    // TEXTURE_REWORK[masterforge:ardite_nugget]: distinguish the ardite granule from other nuggets.
    public static final DeferredItem<Item> ARDITE_NUGGET = ITEMS.registerSimpleItem("ardite_nugget");
    // TEXTURE_REWORK[masterforge:manyullyn_nugget]: distinguish the manyullyn granule from other nuggets.
    public static final DeferredItem<Item> MANYULLYN_NUGGET = ITEMS.registerSimpleItem("manyullyn_nugget");
    // TEXTURE_REWORK[masterforge:nugget_cast]: revise the narrow cast depression.
    public static final DeferredItem<Item> NUGGET_CAST = ITEMS.registerSimpleItem("nugget_cast");
    // TEXTURE_REWORK[masterforge:plate_cast]: revise the wide cast depression.
    public static final DeferredItem<Item> PLATE_CAST = ITEMS.registerSimpleItem("plate_cast");
    // TEXTURE_REWORK[masterforge:gear_cast]: revise the ring-shaped cast depression.
    public static final DeferredItem<Item> GEAR_CAST = ITEMS.registerSimpleItem("gear_cast");
    public static final DeferredItem<Item> OSMIUM_INGOT = ITEMS.registerSimpleItem("osmium_ingot");
    public static final DeferredItem<Item> LEAD_INGOT = ITEMS.registerSimpleItem("lead_ingot");
    public static final DeferredItem<Item> SILVER_INGOT = ITEMS.registerSimpleItem("silver_ingot");
    public static final DeferredItem<Item> NICKEL_INGOT = ITEMS.registerSimpleItem("nickel_ingot");
    public static final DeferredItem<Item> ZINC_INGOT = ITEMS.registerSimpleItem("zinc_ingot");
    public static final DeferredItem<Item> STEEL_INGOT = ITEMS.registerSimpleItem("steel_ingot");
    static final List<DeferredItem<Item>> METAL_FORMS = ModMetalForms.register(ITEMS);

    private static void registerFrame(FancyFrame.Style style) {
        FRAME_ITEMS.put(style, ITEMS.registerItem("fancy_frame_" + style.getSerializedName(), props -> new FancyFrame.FrameItem(props, style)));
    }

    public static FancyFrame.FrameItem frameItem(FancyFrame.Style style) {
        return FRAME_ITEMS.get(style).get();
    }
    // TEXTURE_REWORK[masterforge:dried_clay]: refine the provisional clay surface.
    static final DeferredItem<BlockItem> DRIED_CLAY_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.DRIED_CLAY);
    // TEXTURE_REWORK[masterforge:dried_brick]: replace the provisional dried-clay brick.
    static final DeferredItem<Item> DRIED_BRICK = ITEMS.registerSimpleItem("dried_brick");

    static final List<DeferredItem<Item>> DRIED_FOODS = List.of(
        // TEXTURE_REWORK[masterforge:jerky_monster]: revise the irregular strip.
        driedFood("jerky_monster", 4, .4F),
        // TEXTURE_REWORK[masterforge:jerky_beef]: revise the cured beef strip.
        driedFood("jerky_beef", 8, 1F),
        // TEXTURE_REWORK[masterforge:jerky_chicken]: revise the pale cured strip.
        driedFood("jerky_chicken", 6, .8F),
        // TEXTURE_REWORK[masterforge:jerky_pork]: revise the cured pork strip.
        driedFood("jerky_pork", 8, 1F),
        // TEXTURE_REWORK[masterforge:jerky_mutton]: revise the cured mutton strip.
        driedFood("jerky_mutton", 6, 1F),
        // TEXTURE_REWORK[masterforge:jerky_rabbit]: revise the cured rabbit strip.
        driedFood("jerky_rabbit", 5, .8F),
        // TEXTURE_REWORK[masterforge:jerky_fish]: revise the dried cod silhouette.
        driedFood("jerky_fish", 5, .8F),
        // TEXTURE_REWORK[masterforge:jerky_salmon]: revise the dried salmon silhouette.
        driedFood("jerky_salmon", 6, 1F),
        // TEXTURE_REWORK[masterforge:jerky_clownfish]: revise the dried tropical fish silhouette.
        driedFood("jerky_clownfish", 3, .8F),
        // TEXTURE_REWORK[masterforge:jerky_pufferfish]: revise the dried pufferfish silhouette.
        driedFood("jerky_pufferfish", 3, .8F),
        // TEXTURE_REWORK[masterforge:slimedrop_green]: refine the solid green candy.
        slimeDrop("green", 1, 1F, MobEffects.SPEED, 2),
        // TEXTURE_REWORK[masterforge:slimedrop_blue]: refine the solid blue candy.
        slimeDrop("blue", 3, 1F, MobEffects.JUMP_BOOST, 2),
        // TEXTURE_REWORK[masterforge:slimedrop_purple]: refine the solid violet candy.
        slimeDrop("purple", 3, 2F, MobEffects.LUCK, 0),
        // TEXTURE_REWORK[masterforge:slimedrop_magma]: refine the solid orange candy.
        slimeDrop("magma", 6, 1F, MobEffects.FIRE_RESISTANCE, 0));

    private static DeferredItem<Item> driedFood(String name, int nutrition, float saturation) {
        return ITEMS.registerSimpleItem(name, properties -> properties.food(driedNutrition(nutrition, saturation)));
    }

    private static DeferredItem<Item> slimeDrop(String color, int nutrition, float saturation,
            Holder<MobEffect> effect, int amplifier) {
        var consumable = Consumable.builder().onConsume(
            new ApplyStatusEffectsConsumeEffect(
                new MobEffectInstance(effect, 1800, amplifier))).build();
        return ITEMS.registerSimpleItem("slimedrop_" + color,
            properties -> properties.food(driedNutrition(nutrition, saturation), consumable));
    }

    private static FoodProperties driedNutrition(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }
    // TEXTURE_REWORK[masterforge:graveyard_soil]: revise the soil and bones texture.
    public static final DeferredItem<BlockItem> GRAVEYARD_SOIL_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.GRAVEYARD_SOIL);
    // TEXTURE_REWORK[masterforge:consecrated_soil]: revise the consecrated soil texture.
    public static final DeferredItem<BlockItem> CONSECRATED_SOIL_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.CONSECRATED_SOIL);
    // TEXTURE_REWORK[masterforge:piggyback_pack]: refine the provisional straps and leather pouch.
    public static final DeferredItem<PiggybackCarrier.PackItem> PIGGYBACK_PACK =
        ITEMS.registerItem("piggyback_pack", PiggybackCarrier.PackItem::new);
    // TEXTURE_REWORK[masterforge:blasting_charge]: revise the bundled explosive sprite.
    // TEXTURE_REWORK[masterforge:green_slime_crystal]: replace the temporary tinted item.
    public static final DeferredItem<Item> GREEN_SLIME_CRYSTAL = ITEMS.registerSimpleItem("green_slime_crystal");
    // TEXTURE_REWORK[masterforge:blue_slime_crystal]: replace the temporary tinted item.
    public static final DeferredItem<Item> BLUE_SLIME_CRYSTAL = ITEMS.registerSimpleItem("blue_slime_crystal");
    // TEXTURE_REWORK[masterforge:magma_slime_crystal]: replace the temporary tinted item.
    public static final DeferredItem<Item> MAGMA_SLIME_CRYSTAL = ITEMS.registerSimpleItem("magma_slime_crystal");
    public static final DeferredItem<BlockItem> GREEN_SLIMY_MUD = ITEMS.registerSimpleBlockItem(ModBlocks.GREEN_SLIMY_MUD_BLOCK);
    public static final DeferredItem<BlockItem> BLUE_SLIMY_MUD = ITEMS.registerSimpleBlockItem(ModBlocks.BLUE_SLIMY_MUD_BLOCK);
    public static final DeferredItem<BlockItem> MAGMA_SLIMY_MUD = ITEMS.registerSimpleBlockItem(ModBlocks.MAGMA_SLIMY_MUD_BLOCK);
    // TEXTURE_REWORK[masterforge:blue_slimeball]: replace the temporary tinted item.
    public static final DeferredItem<Item> BLUE_SLIMEBALL = ITEMS.registerSimpleItem("blue_slimeball");
    // TEXTURE_REWORK[masterforge:magma_slimeball]: replace the temporary tinted item.
    public static final DeferredItem<Item> MAGMA_SLIMEBALL = ITEMS.registerSimpleItem("magma_slimeball");
    public static final DeferredItem<BlockItem> CONGEALED_BLUE_SLIME =
        ITEMS.registerSimpleBlockItem(ModBlocks.CONGEALED_BLUE_SLIME_BLOCK);
    public static final DeferredItem<BlockItem> SLIMY_SOIL_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.SLIMY_SOIL);
    public static final DeferredItem<BlockItem> CONGEALED_PURPLE_SLIME =
        ITEMS.registerSimpleBlockItem(ModBlocks.CONGEALED_PURPLE_SLIME_BLOCK);
    public static final DeferredItem<BlockItem> CONGEALED_MAGMA_SLIME =
        ITEMS.registerSimpleBlockItem(ModBlocks.CONGEALED_MAGMA_SLIME_BLOCK);
    // TEXTURE_REWORK[masterforge:congealed_green_slime]: refine the clumped gel surface.
    static final DeferredItem<BlockItem> CONGEALED_GREEN_SLIME =
        ITEMS.registerSimpleBlockItem(ModBlocks.CONGEALED_GREEN_SLIME_BLOCK);

    public static final DeferredItem<ModularArmor> FORGED_HELMET = forgedArmor("forged_helmet", ArmorType.HELMET);
    public static final DeferredItem<ModularArmor> FORGED_CHESTPLATE = forgedArmor("forged_chestplate", ArmorType.CHESTPLATE);
    public static final DeferredItem<ModularArmor> FORGED_LEGGINGS = forgedArmor("forged_leggings", ArmorType.LEGGINGS);
    public static final DeferredItem<ModularArmor> FORGED_BOOTS = forgedArmor("forged_boots", ArmorType.BOOTS);

    private static final List<DeferredItem<ModularArmor.Pattern>> ARMOR_PATTERNS =
        Stream.of(ArmorType.HELMET,
            ArmorType.CHESTPLATE, ArmorType.LEGGINGS,
            ArmorType.BOOTS)
            .map(type -> ITEMS.registerItem(type.getName() + "_forge_pattern", props -> new ModularArmor.Pattern(props, type)))
            .toList();

    public static ItemStack armorPattern(int index) {
        return ARMOR_PATTERNS.get(index).get().getDefaultInstance();
    }

    private static DeferredItem<ModularArmor> forgedArmor(String id, ArmorType type) {
        return ITEMS.registerItem(id, properties -> new ModularArmor(properties, type));
    }

    static final List<DeferredItem<? extends Item>> SLIME_GADGETS = List.of(
        // TEXTURE_REWORK[masterforge:slime_sling_green]: refine the green pouch and cords.
        ITEMS.registerItem("slime_sling_green", SlimeGadgets.Sling::new),
        // TEXTURE_REWORK[masterforge:slime_sling_blue]: refine the blue pouch and cords.
        ITEMS.registerItem("slime_sling_blue", SlimeGadgets.Sling::new),
        // TEXTURE_REWORK[masterforge:slime_sling_purple]: refine the purple pouch and cords.
        ITEMS.registerItem("slime_sling_purple", SlimeGadgets.Sling::new),
        // TEXTURE_REWORK[masterforge:slime_sling_magma]: refine the magma pouch and cords.
        ITEMS.registerItem("slime_sling_magma", SlimeGadgets.Sling::new),
        ITEMS.registerItem("slime_sling_terracube", SlimeGadgets.Sling::new),
        // TEXTURE_REWORK[masterforge:slime_boots_green]: refine the green icon and armor layer.
        ITEMS.registerItem("slime_boots_green", props -> new SlimeGadgets.Boots(props, "green")),
        // TEXTURE_REWORK[masterforge:slime_boots_blue]: refine the blue icon and armor layer.
        ITEMS.registerItem("slime_boots_blue", props -> new SlimeGadgets.Boots(props, "blue")),
        // TEXTURE_REWORK[masterforge:slime_boots_purple]: refine the purple icon and armor layer.
        ITEMS.registerItem("slime_boots_purple", props -> new SlimeGadgets.Boots(props, "purple")),
        // TEXTURE_REWORK[masterforge:slime_boots_magma]: refine the magma icon and armor layer.
        ITEMS.registerItem("slime_boots_magma", props -> new SlimeGadgets.Boots(props, "magma")),
        ITEMS.registerItem("slime_boots_terracube", props -> new SlimeGadgets.Boots(props, "terracube")));
    public static final DeferredItem<BlockItem> MAGMA_SLIMY_SOIL_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.MAGMA_SLIMY_SOIL);
    public static final DeferredItem<BlockItem> SLIMY_DIRT_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.SLIMY_DIRT);
    public static final DeferredItem<BlockItem> MAGMA_SLIMY_DIRT_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.MAGMA_SLIMY_DIRT);
    public static final DeferredItem<BlockItem> PURPLE_SLIME_FOLIAGE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.PURPLE_SLIME_FOLIAGE);
    public static final DeferredItem<BlockItem> BLUE_SLIME_FOLIAGE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.BLUE_SLIME_FOLIAGE);
    public static final DeferredItem<BlockItem> ORANGE_SLIME_FOLIAGE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ORANGE_SLIME_FOLIAGE);
    public static final DeferredItem<BlockItem> BLUE_SLIME_SAPLING_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.BLUE_SLIME_SAPLING);
    public static final DeferredItem<BlockItem> PURPLE_SLIME_SAPLING_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.PURPLE_SLIME_SAPLING);
    public static final DeferredItem<BlockItem> MAGMA_SLIME_SAPLING_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.MAGMA_SLIME_SAPLING);
    // TEXTURE_REWORK[masterforge:blue_slime_bucket]: refine the provisional bucket icon.
    public static final DeferredItem<BucketItem> BLUE_SLIME_BUCKET = slimeBucket(
        "blue_slime_bucket", Metal.BLUE_SLIME);
    // TEXTURE_REWORK[masterforge:purple_slime_bucket]: refine the provisional bucket icon.
    public static final DeferredItem<BucketItem> PURPLE_SLIME_BUCKET = slimeBucket(
        "purple_slime_bucket", Metal.PURPLE_SLIME);

    private static DeferredItem<BucketItem> slimeBucket(String id, Metal fluid) {
        return ITEMS.registerItem(id, properties -> new BucketItem(
            ModFluids.source(fluid), properties.stacksTo(1).craftRemainder(Items.BUCKET)));
    }
    public static final DeferredItem<BlockItem> BLUE_SLIME_GRASS_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.BLUE_SLIME_GRASS);
    public static final DeferredItem<BlockItem> BLUE_SLIME_FERN_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.BLUE_SLIME_FERN);
    public static final DeferredItem<BlockItem> PURPLE_SLIME_GRASS_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.PURPLE_SLIME_GRASS);
    public static final DeferredItem<BlockItem> PURPLE_SLIME_FERN_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.PURPLE_SLIME_FERN);
    public static final DeferredItem<BlockItem> ORANGE_SLIME_GRASS_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ORANGE_SLIME_GRASS);
    public static final DeferredItem<BlockItem> ORANGE_SLIME_FERN_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ORANGE_SLIME_FERN);
    public static final DeferredItem<BlockItem> BLUE_SLIME_VINE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.BLUE_SLIME_VINE);
    public static final DeferredItem<BlockItem> PURPLE_SLIME_VINE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.PURPLE_SLIME_VINE);
    // TEXTURE_REWORK[masterforge:expander_width]: replace temporary piston art.
    public static final DeferredItem<Item> EXPANDER_WIDTH = ITEMS.registerSimpleItem("expander_width");
    // TEXTURE_REWORK[masterforge:expander_height]: replace temporary piston art.
    public static final DeferredItem<Item> EXPANDER_HEIGHT = ITEMS.registerSimpleItem("expander_height");
    // TEXTURE_REWORK[masterforge:creative_modifier]: replace the temporary palette icon.
    public static final DeferredItem<Item> CREATIVE_MODIFIER = ITEMS.registerSimpleItem("creative_modifier");
    public static final DeferredItem<Item> BLASTING_CHARGE = ITEMS.registerSimpleItem("blasting_charge");
    // TEXTURE_REWORK[masterforge:reinforcement]: revise the obsidian reinforcement plate sprite.
    public static final DeferredItem<Item> REINFORCEMENT = ITEMS.registerSimpleItem("reinforcement");
    // TEXTURE_REWORK[masterforge:necrotic_bone]: revise the withered bone sprite.
    public static final DeferredItem<Item> NECROTIC_BONE = ITEMS.registerSimpleItem("necrotic_bone");
    // TEXTURE_REWORK[masterforge:silky_cloth]: revise the silk wrapping sprite.
    public static final DeferredItem<Item> SILKY_CLOTH = ITEMS.registerSimpleItem("silky_cloth");
    // TEXTURE_REWORK[masterforge:silky_jewel]: revise the silk-wrapped emerald sprite.
    public static final DeferredItem<Item> SILKY_JEWEL = ITEMS.registerSimpleItem("silky_jewel");
    // TEXTURE_REWORK[masterforge:ball_of_moss]: revise the raw moss wrapping.
    public static final DeferredItem<MendingMoss> BALL_OF_MOSS = ITEMS.registerItem("ball_of_moss",
        MendingMoss::new);
    // TEXTURE_REWORK[masterforge:mending_moss]: revise the experience-infused moss sprite.
    public static final DeferredItem<Item> MENDING_MOSS = ITEMS.registerSimpleItem("mending_moss");
    // TEXTURE_REWORK[masterforge:pickaxe]: replace provisional artwork; preserve registry ID.
    public static final DeferredItem<ModularTool> PICKAXE = ITEMS.registerItem("pickaxe",
        properties -> new ModularTool(properties.pickaxe(ToolMaterial.WOOD, 1F, -2.8F), ToolType.PICKAXE));
    // TEXTURE_REWORK[masterforge:axe]: replace provisional layered hatchet artwork.
    public static final DeferredItem<ModularTool> AXE = ITEMS.registerItem("axe",
        properties -> new ModularTool(properties.axe(ToolMaterial.WOOD, 6F, -3.2F), ToolType.AXE));
    // TEXTURE_REWORK[masterforge:shovel]: replace provisional layered shovel artwork.
    public static final DeferredItem<ModularTool> SHOVEL = ITEMS.registerItem("shovel",
        properties -> new ModularTool(properties.shovel(ToolMaterial.WOOD, 1.5F, -3F), ToolType.SHOVEL));
    // TEXTURE_REWORK[masterforge:sword]: replace provisional layered sword artwork.
    public static final DeferredItem<ModularTool> SWORD = ITEMS.registerItem("sword",
        properties -> new ModularTool(properties.sword(ToolMaterial.WOOD, 3F, -2.4F), ToolType.SWORD));
    // TEXTURE_REWORK[masterforge:head_cast]: replace provisional gold cast silhouette.
    // TEXTURE_REWORK[masterforge:handle_cast]: replace provisional gold cast silhouette.
    // TEXTURE_REWORK[masterforge:binding_cast]: replace provisional gold cast silhouette.
    // TEXTURE_REWORK[masterforge:axe_head_cast]: replace provisional gold cast silhouette.
    // TEXTURE_REWORK[masterforge:shovel_head_cast]: replace provisional gold cast silhouette.
    // TEXTURE_REWORK[masterforge:small_blade_cast]: replace provisional gold cast silhouette.
    // TEXTURE_REWORK[masterforge:repair_kit_cast]: replace provisional gold cast silhouette.
    // TEXTURE_REWORK[masterforge:ingot_cast]: revise the gold ingot mold sprite.
    public static final DeferredItem<Item> INGOT_CAST = ITEMS.registerSimpleItem("ingot_cast");
    // TEXTURE_REWORK[masterforge:gem_cast]: review the gem recess alongside ingot molds.
    public static final DeferredItem<Item> BLANK_GOLD_CAST = ITEMS.registerSimpleItem("blank_gold_cast");
    public static final DeferredItem<Item> BLAZE_HEAD = ITEMS.registerSimpleItem("blaze_head");
    public static final DeferredItem<Item> GEM_CAST = ITEMS.registerSimpleItem("gem_cast");

    // TEXTURE_REWORK[masterforge:hammer]: revise the handle, hammer head and both plates together.
    public static final DeferredItem<ModularTool> HAMMER = ITEMS.registerItem("hammer",
        properties -> new ModularTool(properties.pickaxe(ToolMaterial.WOOD, 1F, -3.2F), ToolType.HAMMER));

    // TEXTURE_REWORK[masterforge:excavator]: revise tool handle, plate, shovel head and binding layers.
    public static final DeferredItem<ModularTool> EXCAVATOR = ITEMS.registerItem("excavator",
        properties -> new ModularTool(properties.shovel(ToolMaterial.WOOD, 1F, -3.3F), ToolType.EXCAVATOR));

    // TEXTURE_REWORK[masterforge:lumberaxe]: revise the axe head, binding, shaft and large plate.
    public static final DeferredItem<ModularTool> LUMBERAXE = ITEMS.registerItem("lumberaxe",
        properties -> new ModularTool(properties.axe(ToolMaterial.WOOD, 1F, -3.2F), ToolType.LUMBERAXE));

    // TEXTURE_REWORK[masterforge:cleaver]: revise the blade, plate and both handle sprites.
    public static final DeferredItem<ModularTool> CLEAVER = ITEMS.registerItem("cleaver",
        properties -> new ModularTool(properties.sword(ToolMaterial.WOOD, 5F, -3.3F), ToolType.CLEAVER));

    // TEXTURE_REWORK[masterforge:kama]: revise the sickle blade, binding and handle sprites.
    public static final DeferredItem<ModularTool> KAMA = ITEMS.registerItem("kama",
        properties -> new ModularTool(properties.stacksTo(1).durability(100), ToolType.KAMA));

    // TEXTURE_REWORK[masterforge:scythe]: revise the blade, tough binding and both handle sprites.
    public static final DeferredItem<ModularTool> SCYTHE = ITEMS.registerItem("scythe",
        properties -> new ModularTool(properties.stacksTo(1).durability(100), ToolType.SCYTHE));

    // TEXTURE_REWORK[masterforge:mattock]: revise axe head, shovel head and handle layers.
    public static final DeferredItem<ModularTool> MATTOCK = ITEMS.registerItem("mattock",
        properties -> new ModularTool(properties.hoe(ToolMaterial.WOOD, 1F, -3.1F), ToolType.MATTOCK));

    public static final DeferredItem<ModularTool> KATANA = ITEMS.registerItem("katana",
        properties -> new ModularTool(properties.sword(ToolMaterial.WOOD, 3F, -2.2F), ToolType.KATANA));

    // TEXTURE_REWORK[masterforge:rapier]: revise handle, thin blade and cross guard layers.
    public static final DeferredItem<ModularTool> RAPIER = ITEMS.registerItem("rapier",
        properties -> new ModularTool(properties.sword(ToolMaterial.WOOD, 2F, -1F), ToolType.RAPIER));

    // TEXTURE_REWORK[masterforge:battle_sign]: revise shield face and handle layers.
    public static final DeferredItem<ModularTool> BATTLE_SIGN = ITEMS.registerItem("battle_sign",
        properties -> new ModularTool(properties.sword(ToolMaterial.WOOD, 1F, -2.8F)
            .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(
                0.25F, 1F, List.of(new BlocksAttacks.DamageReduction(90F, Optional.empty(), 0F, 0.65F)),
                new BlocksAttacks.ItemDamageFunction(0F, 0F, 0.5F),
                Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                Optional.of(SoundEvents.SHIELD_BLOCK),
                Optional.of(SoundEvents.SHIELD_BREAK))), ToolType.BATTLE_SIGN));

    // TEXTURE_REWORK[masterforge:fry_pan]: revise the shaped pan head and handle layers.
    public static final DeferredItem<ModularTool> FRY_PAN = ITEMS.registerItem("fry_pan",
        properties -> new ModularTool(properties.sword(ToolMaterial.WOOD, 1F, -2.6F), ToolType.FRY_PAN));

    // TEXTURE_REWORK[masterforge:shortbow]: revise limbs and all string draw stages together.
    public static final DeferredItem<ModularTool> SHORTBOW = ITEMS.registerItem("shortbow",
        properties -> new ModularBow(properties.durability(60)
            .component(DataComponents.USE_EFFECTS, new UseEffects(false, true, .5F)), ToolType.SHORTBOW));

    // TEXTURE_REWORK[masterforge:longbow]: revise limbs, plate and all draw stages together.
    public static final DeferredItem<ModularTool> LONGBOW = ITEMS.registerItem("longbow",
        properties -> new ModularBow(properties.durability(80), ToolType.LONGBOW));

    // TEXTURE_REWORK[masterforge:crossbow]: revise stock, limb and loaded sprites together.
    public static final DeferredItem<ModularTool> CROSSBOW = ITEMS.registerItem("crossbow",
        properties -> new ModularBow(properties.durability(70)
            .component(DataComponents.USE_EFFECTS, new UseEffects(false, true, .195F)), ToolType.CROSSBOW));

    // TEXTURE_REWORK[masterforge:arrow]: revise head, shaft and fletching layers.
    public static final DeferredItem<ModularTool> MODULAR_ARROW = ITEMS.registerItem("arrow",
        properties -> new ModularAmmo(properties.durability(80), ToolType.ARROW));

    // TEXTURE_REWORK[masterforge:shuriken]: revise each individually tinted blade.
    public static final DeferredItem<ModularTool> SHURIKEN = ITEMS.registerItem("shuriken",
        properties -> new ModularAmmo(properties.durability(80), ToolType.SHURIKEN));

    // TEXTURE_REWORK[masterforge:bolt]: revise shaft, cast tip and fletching layers.
    public static final DeferredItem<ModularTool> BOLT = ITEMS.registerItem("bolt",
        properties -> new ModularAmmo(properties.durability(80), ToolType.BOLT));

    static void init() {}
}
