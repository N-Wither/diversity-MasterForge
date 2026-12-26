package community.masterforge.client.armory;

import community.masterforge.MasterForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;

public final class ArmoryClient {
    private ArmoryClient() {}

    public static void register(IEventBus bus, ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, ArmoryVisuals.SPEC);
        bus.addListener((net.neoforged.neoforge.client.event.AddClientReloadListenersEvent event) ->
            event.addListener(net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "armory"),
                (net.minecraft.server.packs.resources.ResourceManagerReloadListener) ArmoryVisuals::reload));
        bus.addListener(ArmorLayerTints::register);
        bus.addListener(PaletteItemModel::register);
        bus.addListener((net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent event) ->
            event.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "part_skin"), PartSkin.TYPE));
        bus.addListener((net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent event) ->
            {
                event.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "bow_draw"), BowDraw.CODEC);
                event.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "armory_state"), ArmoryState.CODEC);
            });
        bus.addListener((net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent event) -> {
            event.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "broken_tool"), BrokenToolModel.CODEC);
            event.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "compact_tool"), CompactToolModel.CODEC);
            event.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "tool_modifier"), ToolModifierModel.CODEC);
        });
        bus.addListener((net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.ItemTintSources event) ->
            event.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "tool_material"), ToolMaterialTint.CODEC));
    }

    public static void tick() {
        var client = net.minecraft.client.Minecraft.getInstance();
        BowDraw.tick(client);
        ArmoryParticles.tick(client);
    }
}
