package community.masterforge.client;

import community.masterforge.MasterForge;
import community.masterforge.registry.ModFluids;
import community.masterforge.smeltery.Metal;
import community.masterforge.tool.ToolPartItem.Kind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "masterforge", value = Dist.CLIENT)
public final class FoundryClientSmoke {
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var game = Minecraft.getInstance();
        if(!Boolean.getBoolean("masterforge.foundryClientSmoke") || !game.isGameLoadFinished() || !game.isRunning()) return;
        if(Boolean.getBoolean("masterforge.armoryGallery")) {
            ArmoryGallery.advance(game);
            return;
        }
        verifyPaletteItems(game);
        for(var kind : Kind.values()) {
            if(!kind.castable()) continue;
            verify(game, kind.id() + "_cast");
            verify(game, kind.id() + "_clay_cast");
        }
        for(String cast : new String[]{"ingot_cast", "nugget_cast", "gem_cast", "gear_cast", "plate_cast"}) {
            verify(game, cast);
        }
        for(var metal : new Metal[]{Metal.BLAZING_BLOOD, Metal.GOLD, Metal.OSMIUM}) {
            var name = ModFluids.source(metal).getFluidType().getDescription().getString();
            if(name.contains("fluid_type.") || name.contains("masterforge:")) throw new AssertionError(name);
            System.out.println("FLUID NAME " + metal + ": " + name);
        }
        System.out.println("MASTERFORGE CLIENT ASSERTIONS PASSED: cast sprites, cavity transparency, translated fluid names");
        game.stop();
    }

    private static void verifyPaletteItems(Minecraft game) {
        // The title screen has baked models but no world-bound item components yet.
        for (var tool : community.masterforge.tool.ToolType.values()) {
            verifyPaletteModel(game, tool.id, net.minecraft.world.item.ItemDisplayContext.GUI, "item/" + tool.id + "/");
            verifyPaletteModel(game, tool.id, net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                    "item/" + tool.id + "/");
        }
        for (var kind : Kind.values()) {
            verifyPaletteModel(game, "pack_part/" + kind.id(), net.minecraft.world.item.ItemDisplayContext.GUI, "item/parts/");
        }
        verifyPaletteModel(game, "iron_axe_head", net.minecraft.world.item.ItemDisplayContext.GUI, "item/parts/axe_head");
        var colors = new java.util.HashSet<Integer>();
        for (int shade = 0; shade < 5; shade++) {
            colors.add(new ToolMaterialTint(2, -1, 0, shade).calculate(ItemStack.EMPTY, null, null));
        }
        if (colors.size() != 5) throw new AssertionError("Expected five distinct wood shades: " + colors);
        System.out.println("PALETTE ITEMS PASSED");
    }

    private static void verifyPaletteModel(Minecraft game, String id,
            net.minecraft.world.item.ItemDisplayContext context, String prefix) {
        var state = new net.minecraft.client.renderer.item.ItemStackRenderState();
        game.getModelManager().getItemModel(Identifier.fromNamespaceAndPath("masterforge", id))
                .update(state, ItemStack.EMPTY, game.getItemModelResolver(), context, null, null, 0);
        var particle = state.pickParticleMaterial(net.minecraft.util.RandomSource.create(0));
        if (particle == null || !particle.sprite().contents().name().getPath().startsWith(prefix)
                || state.getModelBoundingBox().getXsize() <= 0) {
            throw new AssertionError("Missing palette model for " + id + " in " + context + ": " + particle);
        }
    }

    private static void verify(Minecraft game, String cast) {
        var id = Identifier.fromNamespaceAndPath("masterforge", cast);
        var sprite = game.getAtlasManager().get(new SpriteId(TextureAtlas.LOCATION_ITEMS,
            Identifier.fromNamespaceAndPath(id.getNamespace(), "item/workshop_molds/" + id.getPath())));
        var mask = sprite.contents();
        int hollow = 0;
        for(int x = 0; x < mask.width(); x++) {
            for(int z = 0; z < mask.height(); z++) {
                if(mask.isTransparent(0, x, z)) hollow++;
            }
        }
        if(hollow == 0 || hollow == mask.width() * mask.height()) throw new AssertionError("Missing mask: " + id);
    }
}
