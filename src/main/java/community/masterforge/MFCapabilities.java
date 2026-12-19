package community.masterforge;

import static community.masterforge.MasterForge.*;
import community.masterforge.smeltery.CastingEntity;
import community.masterforge.smeltery.FoundryPortBlock;

final class MFCapabilities {
    static void register(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK,
            POWER_CELL_ENTITY.get(), (cell, side) -> cell.handler);
        var capability = net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK;
        event.registerBlockEntity(capability, SEARED_FURNACE_ENTITY.get(), (furnace, side) -> furnace.items());
        event.registerBlockEntity(capability, SMELTERY_ENTITY.get(), (furnace, side) -> furnace.items());
        event.registerBlockEntity(capability, CASTING_ENTITY.get(), CastingEntity::items);
        event.registerBlockEntity(capability, RACK_ENTITY.get(), (rack, side) -> rack.automation());
        event.registerBlockEntity(capability, WOODEN_HOPPER_ENTITY.get(), (hopper, side) -> hopper.items());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK,
            SEARED_TANK_ENTITY.get(), (tank, side) -> tank.fluids());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK,
            TINKER_TANK_ENTITY.get(), (tank, side) -> tank.fluids());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK,
            FLUID_CHANNEL_ENTITY.get(), community.masterforge.smeltery.FluidChannelEntity::fluids);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK,
            CASTING_ENTITY.get(), CastingEntity::fluids);
        event.registerBlock(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK,
            (level, pos, state, entity, side) -> FoundryPortBlock.fluidAt(level, pos),
            SMELTERY_DRAIN.get());
    }
}
