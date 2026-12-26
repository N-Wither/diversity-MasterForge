package community.masterforge.client;

import community.masterforge.MasterForge;
import community.masterforge.registry.ModBlockEntities;
import community.masterforge.registry.ModEntities;
import community.masterforge.registry.ModFluids;
import community.masterforge.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = MasterForge.MOD_ID, dist = Dist.CLIENT)
public final class ClientEvents {
    private static final net.minecraft.client.KeyMapping NIGHT_VISION = new net.minecraft.client.KeyMapping(
        "key.masterforge.night_vision", com.mojang.blaze3d.platform.InputConstants.KEY_N,
        net.minecraft.client.KeyMapping.Category.GAMEPLAY);

    public ClientEvents(IEventBus bus, net.neoforged.fml.ModContainer container) {
        MaterialCatalog.register();
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, ArmoryVisuals.SPEC);
        bus.addListener((net.neoforged.neoforge.client.event.AddClientReloadListenersEvent event) ->
            event.addListener(net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "armory"),
                (net.minecraft.server.packs.resources.ResourceManagerReloadListener) ArmoryVisuals::reload));
        community.masterforge.tool.ModularTool.setTooltipDetails(() ->
            com.mojang.blaze3d.platform.InputConstants.isKeyDown(com.mojang.blaze3d.platform.InputConstants.KEY_LSHIFT)
            || com.mojang.blaze3d.platform.InputConstants.isKeyDown(com.mojang.blaze3d.platform.InputConstants.KEY_RSHIFT));
        bus.addListener((net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) -> event.register(NIGHT_VISION));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post event) -> {
            BowDraw.tick(net.minecraft.client.Minecraft.getInstance());
            ArmoryParticles.tick(net.minecraft.client.Minecraft.getInstance());
            if (net.minecraft.client.Minecraft.getInstance().getConnection() == null) return;
            while (NIGHT_VISION.consumeClick()) {
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(community.masterforge.tool.ArmorVisionPayload.TOGGLE);
            }
        });
        bus.addListener((net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent event) ->
            event.register(StationPreview.State.class, StationPreview::new));
        bus.addListener(this::screens);
        bus.addListener(this::renderers);
        bus.addListener(this::fluidModels);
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

    private void fluidModels(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent event) {
        var still = new net.minecraft.client.resources.model.sprite.Material(
            net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "block/molten_metal"));
        var flowing = new net.minecraft.client.resources.model.sprite.Material(
            net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "block/molten_metal_flow"));
        for(var metal : community.masterforge.smeltery.Metal.values()) {
            if(metal == community.masterforge.smeltery.Metal.WATER || metal == community.masterforge.smeltery.Metal.LAVA
                || metal == community.masterforge.smeltery.Metal.MILK) continue;
            var tint = net.neoforged.neoforge.client.fluid.FluidTintSources.constant(metal.color);
            boolean slime = ModFluids.isIslandSlime(metal);
            var model = new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                slime ? slimeTexture("slime_liquid") : still, slime ? slimeTexture("slime_liquid_flow") : flowing, null, tint);
            event.register(model, ModFluids.source(metal),
                ModFluids.flowing(metal));
        }
    }

    private static net.minecraft.client.resources.model.sprite.Material slimeTexture(String name) {
        return new net.minecraft.client.resources.model.sprite.Material(
            net.minecraft.resources.Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "block/" + name));
    }

    private void renderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.PIGGYBACK_CARRIER.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.FANCY_FRAME_ENTITY.get(), FancyFrameRenderer::new);
        event.registerEntityRenderer(ModEntities.MODULAR_PROJECTILE.get(), ModularProjectileRenderer::new);
        event.registerEntityRenderer(ModEntities.GLOWBALL_PROJECTILE.get(),
            context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context, .8F, true));
        event.registerEntityRenderer(ModEntities.BLUE_SLIME.get(), ctx -> new IslandSlimeRenderer(ctx, "sky_slime", "steel_slime"));
        event.registerEntityRenderer(ModEntities.ENDER_SLIME.get(), ctx -> new IslandSlimeRenderer(ctx, "ender_slime", "knightmetal_slime"));
        event.registerEntityRenderer(ModEntities.TERRACUBE.get(), ctx -> new IslandSlimeRenderer(ctx, "terracube", null));
        event.registerBlockEntityRenderer(ModBlockEntities.CASTING_ENTITY.get(), CastingRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FAUCET_ENTITY.get(), FaucetRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.RACK_ENTITY.get(), RackRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SMELTERY_ENTITY.get(), SmelteryRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SEARED_TANK_ENTITY.get(), SearedTankRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TINKER_TANK_ENTITY.get(), TinkerTankRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLUID_CHANNEL_ENTITY.get(), FluidChannelRenderer::new);
    }
    private void screens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.WOODEN_HOPPER_MENU.get(), WoodenHopperScreen::new);
        event.register(ModMenus.PATTERN_CHEST_MENU.get(), PartStorageScreen::new);
        event.register(ModMenus.PART_CHEST_MENU.get(), PartStorageScreen::new);
        event.register(ModMenus.SMELTERY_MENU.get(), SmelteryScreen::new);
        event.register(ModMenus.SEARED_FURNACE_MENU.get(), SearedFurnaceScreen::new);
        event.register(ModMenus.TINKER_TANK_MENU.get(), TinkerTankScreen::new);
        event.register(ModMenus.STENCIL_MENU.get(), PartTableScreen::new);
        event.register(ModMenus.PART_BUILDER_MENU.get(), PartTableScreen::new);
        event.register(ModMenus.CRAFTING_STATION_MENU.get(), CraftingStationScreen::new);
        event.register(ModMenus.TOOL_STATION_MENU.get(), ToolStationScreen::new);
        event.register(ModMenus.TOOL_FORGE_MENU.get(), ToolStationScreen::new);
        event.register(ModMenus.ARMOR_FORGE_MENU.get(), ToolStationScreen::new);
    }
}
