package community.masterforge.client.armory;

import community.masterforge.MasterForge;
import community.masterforge.registry.ModItems;
import community.masterforge.registry.ModDataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import community.masterforge.tool.ToolModifiers;
import community.masterforge.registry.ModFluids;
import community.masterforge.registry.ModFluids.Metal;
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
    private static int jadeWait;
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var game = Minecraft.getInstance();
        if(!Boolean.getBoolean("masterforge.foundryClientSmoke") || !game.isGameLoadFinished() || !game.isRunning()) return;
        if(Boolean.getBoolean("masterforge.jadeWorld")) {
            if(++jadeWait > 800) throw new AssertionError("Jade world not loaded: " + game.gui.screen());
            if(game.level == null || game.player == null) return;
            community.masterforge.compat.JadeViewCheck.verify();
            game.stop();
            return;
        }
        if(Boolean.getBoolean("masterforge.armoryGallery")) {
            ArmoryGallery.advance(game);
            return;
        }
        for(var metal : Metal.values()) {
            if(metal == Metal.WATER || metal == Metal.LAVA || metal == Metal.MILK || ModFluids.isIslandSlime(metal)) continue;
            var fluid = ModFluids.source(metal);
            var model = game.getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
            for(var sprite : java.util.List.of(model.stillMaterial().sprite(), model.flowingMaterial().sprite())) {
                var sheet = sprite.contents();
                if(!sheet.isAnimated() || !sheet.name().getPath().startsWith("block/molten/" + metal.id() + "_"))
                    throw new AssertionError("Missing Chroma animation for " + metal + ": " + sheet.name());
            }
            if(model.fluidTintSource() != null && model.fluidTintSource().colorAsStack(
                    net.neoforged.neoforge.fluids.FluidStack.EMPTY) != 0xFFFFFFFF)
                throw new AssertionError("Double tint on " + metal);
        }
        System.out.println("CHROMA FLUID ATLAS PASSED");
        if(game.options.languageCode.equals("en_us")) community.masterforge.client.screen.FluidAmountCheck.verify();
        verifyPaletteItems(game);
        verifyArmorModels();
        var gui = net.minecraft.world.item.ItemDisplayContext.GUI;
        for (var id : java.util.List.of("rose_gold_ingot", "rose_gold_nugget", "raw_cobalt"))
            verifyPaletteModel(game, id, gui, "item/" + id);
        for (var id : java.util.List.of("rose_gold_block", "raw_cobalt_block"))
            verifyPaletteModel(game, id, gui, "block/" + id);
        for (var metal : Metal.values()) {
            var fluid = ModFluids.source(metal);
            var id = BuiltInRegistries.ITEM.getKey(fluid.getBucket());
            if (id.getNamespace().equals(MasterForge.MOD_ID)) verifyBucket(game, id, fluid);
        }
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

    private static void verifyArmorModels() {
        var upgrades = new java.util.EnumMap<ToolModifiers.Upgrade, Integer>(ToolModifiers.Upgrade.class);
        for(var upgrade : ToolModifiers.Upgrade.values()) upgrades.put(upgrade, 1);
        for(var slot : java.util.List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            var stack = new ItemStack(switch (slot) {
                case HEAD -> ModItems.FORGED_HELMET.get();
                case CHEST -> ModItems.FORGED_CHESTPLATE.get();
                case LEGS -> ModItems.FORGED_LEGGINGS.get();
                case FEET -> ModItems.FORGED_BOOTS.get();
                default -> throw new AssertionError(slot);
            });
            var base = ForgedShells.model(stack, slot);
            stack.set(ModDataComponents.MODIFIERS.get(), new ToolModifiers(upgrades));
            var upgraded = ForgedShells.model(stack, slot);
            if((ArmoryVisuals.ARMOR.get() && base == upgraded) || upgraded != ForgedShells.model(stack, slot))
                throw new AssertionError("Wrong armor cache key for " + slot);
        }
        System.out.println("ARMOR MODELS PASSED");
    }

    private static void verifyBucket(Minecraft game, Identifier id, net.minecraft.world.level.material.Fluid fluid) {
        // At the title screen only the model's fallback fluid is available. Inspect the actual baked faces.
        var expected = game.getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState()).stillMaterial().sprite();
        var sprites = new java.util.LinkedHashSet<Identifier>();
        var state = new net.minecraft.client.renderer.item.ItemStackRenderState() {
            @Override public LayerRenderState newLayer() {
                return new LayerRenderState() {
                    @Override public void setQuads(net.minecraft.client.resources.model.geometry.ItemQuads quads) {
                        for (var face : quads.all()) sprites.add(face.materialInfo().sprite().contents().name());
                    }
                };
            }
        };
        game.getModelManager().getItemModel(id).update(state, ItemStack.EMPTY, game.getItemModelResolver(),
            net.minecraft.world.item.ItemDisplayContext.GUI, null, null, 0);
        if (!state.isAnimated() || !sprites.contains(Identifier.withDefaultNamespace("item/bucket"))
                || !sprites.contains(expected.contents().name()))
            throw new AssertionError("Missing bucket or animated fill for " + id + ": " + sprites);
        System.out.println("BUCKET MODEL " + id + " " + sprites);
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
