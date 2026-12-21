package community.masterforge.registry;

import community.masterforge.MasterForge;
import community.masterforge.gadget.RackEntity;
import community.masterforge.gadget.WoodenHopperEntity;
import community.masterforge.parts.PartStorageEntity;
import community.masterforge.parts.StencilTableBlock;
import community.masterforge.power.PowerCell;
import community.masterforge.smeltery.CastingEntity;
import community.masterforge.smeltery.FaucetEntity;
import community.masterforge.smeltery.FluidChannelEntity;
import community.masterforge.smeltery.FoundryDrainEntity;
import community.masterforge.smeltery.SearedFurnaceEntity;
import community.masterforge.smeltery.SearedTankEntity;
import community.masterforge.smeltery.SmelteryEntity;
import community.masterforge.smeltery.TinkerTankEntity;
import community.masterforge.station.CraftingStationEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    private ModBlockEntities() {}

    static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MasterForge.MOD_ID);
    public static final Supplier<BlockEntityType<CraftingStationEntity>> CRAFTING_STATION_ENTITY =
        BLOCK_ENTITIES.register("crafting_station", () -> new BlockEntityType<>(
            CraftingStationEntity::new, ModBlocks.CRAFTING_STATION.get()));
    public static final Supplier<BlockEntityType<StencilTableBlock.Storage>> STENCIL_STORAGE =
        BLOCK_ENTITIES.register("stencil_table", () -> new BlockEntityType<>(StencilTableBlock.Storage::new, ModBlocks.STENCIL_TABLE.get()));
    public static final Supplier<BlockEntityType<PartStorageEntity>> PART_STORAGE_ENTITY = BLOCK_ENTITIES.register("part_storage",
        () -> new BlockEntityType<>(PartStorageEntity::new, ModBlocks.PATTERN_CHEST.get(), ModBlocks.PART_CHEST.get()));
    public static final Supplier<BlockEntityType<FluidChannelEntity>> FLUID_CHANNEL_ENTITY =
        BLOCK_ENTITIES.register("fluid_channel", () -> new BlockEntityType<>(FluidChannelEntity::new, ModBlocks.FLUID_CHANNEL.get()));
    public static final Supplier<BlockEntityType<TinkerTankEntity>> TINKER_TANK_ENTITY =
        BLOCK_ENTITIES.register("tinker_tank", () -> new BlockEntityType<>(TinkerTankEntity::new, ModBlocks.TINKER_TANK.get()));
    public static final Supplier<BlockEntityType<SearedFurnaceEntity>> SEARED_FURNACE_ENTITY =
        BLOCK_ENTITIES.register("seared_furnace", () -> new BlockEntityType<>(SearedFurnaceEntity::new, ModBlocks.SEARED_FURNACE.get()));
    public static final Supplier<BlockEntityType<SmelteryEntity>> SMELTERY_ENTITY = BLOCK_ENTITIES.register("smeltery",
        () -> new BlockEntityType<>(SmelteryEntity::new, ModBlocks.SMELTERY_CONTROLLER.get()));
    public static final Supplier<BlockEntityType<FoundryDrainEntity>> SMELTERY_DRAIN_ENTITY =
        BLOCK_ENTITIES.register("smeltery_drain", () -> new BlockEntityType<>(
            FoundryDrainEntity::new, ModBlocks.SMELTERY_DRAIN.get()));
    public static final Supplier<BlockEntityType<SearedTankEntity>> SEARED_TANK_ENTITY =
        BLOCK_ENTITIES.register("seared_tank", () -> new BlockEntityType<>(
            SearedTankEntity::new, ModBlocks.SEARED_TANK.get(), ModBlocks.SEARED_GAUGE.get(), ModBlocks.SEARED_WINDOW.get()));
    public static final Supplier<BlockEntityType<FaucetEntity>> FAUCET_ENTITY =
        BLOCK_ENTITIES.register("faucet", () -> new BlockEntityType<>(FaucetEntity::new, ModBlocks.FAUCET.get()));
    public static final Supplier<BlockEntityType<CastingEntity>> CASTING_ENTITY = BLOCK_ENTITIES.register("casting_table",
        () -> new BlockEntityType<>(CastingEntity::new, ModBlocks.CASTING_TABLE.get(), ModBlocks.CASTING_BASIN.get()));
    public static final Supplier<BlockEntityType<PowerCell.Storage>> POWER_CELL_ENTITY =
        BLOCK_ENTITIES.register("power_cell", () -> new BlockEntityType<>(PowerCell.Storage::new, ModBlocks.POWER_CELL.get()));
    public static final Supplier<BlockEntityType<RackEntity>> RACK_ENTITY =
        BLOCK_ENTITIES.register("rack", () -> new BlockEntityType<>(RackEntity::new, ModBlocks.DRYING_RACK.get(), ModBlocks.ITEM_RACK.get()));
    public static final Supplier<BlockEntityType<WoodenHopperEntity>> WOODEN_HOPPER_ENTITY =
        BLOCK_ENTITIES.register("wooden_hopper", () -> new BlockEntityType<>(WoodenHopperEntity::new, ModBlocks.WOODEN_HOPPER.get()));
}
