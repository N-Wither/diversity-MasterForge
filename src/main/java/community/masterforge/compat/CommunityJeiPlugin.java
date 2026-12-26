package community.masterforge.compat;

import community.masterforge.IngredientItems;
import community.masterforge.MasterForge;
import community.masterforge.parts.PartProduction;
import community.masterforge.registry.ModDataComponents;
import community.masterforge.registry.ModFluids;
import community.masterforge.registry.ModItems;
import community.masterforge.registry.ModMenus;
import community.masterforge.registry.ModParts;
import community.masterforge.smeltery.Metal;
import community.masterforge.tool.Material;
import community.masterforge.tool.ToolModifiers;
import community.masterforge.tool.ToolPartItem.Kind;
import community.masterforge.tool.ToolStacks;
import community.masterforge.tool.ToolType;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;

@JeiPlugin
public final class CommunityJeiPlugin implements IModPlugin {
    @Override public Identifier getPluginUid() { return Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "recipes"); }

    @Override public void registerGuiHandlers(mezz.jei.api.registration.IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(community.masterforge.client.screen.PartTableScreen.class,
            new mezz.jei.api.gui.handlers.IGuiContainerHandler<community.masterforge.client.screen.PartTableScreen>() {
                @Override public List<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas(
                        community.masterforge.client.screen.PartTableScreen screen) { return screen.jeiExtraAreas(); }
            });
        registration.addGuiContainerHandler(community.masterforge.client.screen.ToolStationScreen.class,
            new mezz.jei.api.gui.handlers.IGuiContainerHandler<community.masterforge.client.screen.ToolStationScreen>() {
                @Override public List<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas(
                        community.masterforge.client.screen.ToolStationScreen screen) {
                    return screen.jeiExtraAreas();
                }
            });
    }

    @Override public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerFromDataComponentTypes(ModItems.TOOL_FORGE_ITEM.get(), net.minecraft.core.component.DataComponents.BLOCK_STATE);
        // Pack materials share a carrier item. Include their component in JEI's subtype key.
        for (var kind : Kind.values()) {
            var carrier = ModParts.part(kind.defaultMaterial(Material.STONE), kind);
            registration.registerFromDataComponentTypes(carrier.getItem(), ModDataComponents.PACK_PART_MATERIAL.get());
        }
        for(ToolType type : ToolType.values()) {
            registration.registerSubtypeInterpreter(ToolStacks.toolItem(type), (stack, context) -> {
                var composition = stack.get(ModDataComponents.COMPOSITION.get());
                return composition == null ? type.head.defaultMaterial(Material.WOOD) : composition.head();
            });
        }
    }

    @Override public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new ProductionCategory(gui, true), new ProductionCategory(gui, false),
            new ProductionCategory(gui, ProductionCategory.CAST_MAKE, ModItems.CASTING_TABLE_ITEM.get(),
                "jei.masterforge.cast_make_title"),
            new ProductionCategory(gui, ProductionCategory.CAST_USE, ModItems.CASTING_TABLE_ITEM.get(),
                "jei.masterforge.cast_use_title"),
            new ProductionCategory(gui, ProductionCategory.BASIN, ModItems.CASTING_BASIN_ITEM.get(),
                "jei.masterforge.basin_title"),
            new ProductionCategory(gui, ProductionCategory.UPGRADE, ModItems.TOOL_STATION_ITEM.get(),
                "jei.masterforge.upgrades"),
            new ProductionCategory(gui, ProductionCategory.ARMOR, ModItems.ARMOR_FORGE_ITEM.get(),
                "block.masterforge.armor_forge"),
            new ToolAssemblyCategory(gui, false), new ToolAssemblyCategory(gui, true), new DryingCategory(gui), new TableCastingCategory(gui, false), new TableCastingCategory(gui, true),
            new SmelteryFuelCategory(gui),
            new ProductionCategory(gui, ProductionCategory.MELTING, ModItems.SMELTERY_CONTROLLER_ITEM.get(),
                "jei.masterforge.melting_title"),
            new ProductionCategory(gui, ProductionCategory.ALLOY, ModItems.SMELTERY_CONTROLLER_ITEM.get(),
                "jei.masterforge.alloy_title"));
    }

    @Override public void registerRecipeTransferHandlers(mezz.jei.api.registration.IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(community.masterforge.station.CraftingStationMenu.class,
            ModMenus.CRAFTING_STATION_MENU.get(), mezz.jei.api.constants.RecipeTypes.CRAFTING, 1, 9, 10, 36);
    }

    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(mezz.jei.api.constants.RecipeTypes.CRAFTING, ModItems.CRAFTING_STATION_ITEM.get());
        registration.addCraftingStation(mezz.jei.api.constants.RecipeTypes.SMELTING, ModItems.SEARED_FURNACE_ITEM.get());
        registration.addCraftingStation(ProductionCategory.UPGRADE, ModItems.TOOL_STATION_ITEM.get());
        registration.addCraftingStation(DryingCategory.TYPE, ModItems.DRYING_RACK_ITEM.get());
        registration.addCraftingStation(TableCastingCategory.TYPE, ModItems.CASTING_TABLE_ITEM.get());
        registration.addCraftingStation(TableCastingCategory.BASIN_TYPE, ModItems.CASTING_BASIN_ITEM.get());
        var forges = java.util.Arrays.stream(Metal.values())
            .filter(Metal::canForge).map(community.masterforge.station.ToolStationForgeBlock::stack).toArray(ItemStack[]::new);
        registration.addCraftingStation(ProductionCategory.UPGRADE, forges);
        registration.addCraftingStation(ToolAssemblyCategory.STATION, ModItems.TOOL_STATION_ITEM.get());
        registration.addCraftingStation(ToolAssemblyCategory.FORGE, forges);
        registration.addCraftingStation(ProductionCategory.MELTING, ModItems.SMELTERY_CONTROLLER_ITEM.get());
        registration.addCraftingStation(SmelteryFuelCategory.TYPE, ModItems.SMELTERY_CONTROLLER_ITEM.get(),
            ModItems.SEARED_TANK_ITEM.get(), ModItems.SEARED_FURNACE_ITEM.get());
        registration.addCraftingStation(ProductionCategory.ALLOY, ModItems.SMELTERY_CONTROLLER_ITEM.get());
        registration.addCraftingStation(ProductionCategory.BASIN, ModItems.CASTING_BASIN_ITEM.get(), ModItems.FAUCET_ITEM.get());
        registration.addCraftingStation(ProductionCategory.CAST_MAKE, ModItems.CASTING_TABLE_ITEM.get(), ModItems.SMELTERY_CONTROLLER_ITEM.get());
        registration.addCraftingStation(ProductionCategory.CAST_USE, ModItems.CASTING_TABLE_ITEM.get(), ModItems.SMELTERY_CONTROLLER_ITEM.get());
        registration.addCraftingStation(ProductionCategory.ARMOR, ModItems.ARMOR_FORGE_ITEM.get());
        registration.addCraftingStation(ProductionCategory.UPGRADE, ModItems.ARMOR_FORGE_ITEM.get());
        registration.addCraftingStation(ProductionCategory.STENCIL, ModItems.STENCIL_TABLE_ITEM.get());
        registration.addCraftingStation(ProductionCategory.BUILDER, ModItems.PART_BUILDER_ITEM.get());
    }

    private void registerCasting(IRecipeRegistration registration) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        var registries = level == null ? null : level.registryAccess();
        var materials = Material.available(registries);
        List<ProductionCategory.Entry> casts = new ArrayList<>();
        List<ProductionCategory.Entry> products = new ArrayList<>();
        for(Kind kind : Kind.values()) {
            if(!kind.castable()) continue;
            for(Material material : materials) {
                if(!kind.supports(material)) continue;
                var sample = ModParts.part(material, kind);
                String path = "cast/" + material.id.replace(':', '/') + "_" + kind.id();
                addCastRecipes(casts, path, sample, ModParts.cast(kind));
                if(community.masterforge.CommunityConfig.CLAY_CASTS.get()) {
                    casts.add(new ProductionCategory.Entry(id(path + "/clay"), sample, metalInputs(Metal.CLAY, 2),
                        ModParts.clayCast(kind), ItemStack.EMPTY)
                        .pouring(Metal.CLAY, community.masterforge.smeltery.CastItem.CLAY_VOLUME));
                }
            }
            int volume = PartProduction.castingVolume(kind);
            int cost = Math.ceilDiv(volume, ModFluids.INGOT);
            for(Metal metal : Metal.values()) {
                var material = metal == Metal.OBSIDIAN ? Material.OBSIDIAN : metal.toolMaterial(registries);
                if(material == null || !kind.supports(material)) continue;
                var result = ModParts.part(material, kind);
                if(metal != Metal.OBSIDIAN || kind == Kind.SHARD) {
                    products.add(new ProductionCategory.Entry(id(metal.id() + "_cast/" + kind.id()), ModParts.cast(kind),
                        metalInputs(metal, cost), result, ItemStack.EMPTY).pouring(metal, metal.partVolume(kind)));
                }
                products.add(new ProductionCategory.Entry(id(metal.id() + "_clay_cast/" + kind.id()), ModParts.clayCast(kind),
                    metalInputs(metal, cost), result, ItemStack.EMPTY).pouring(metal, metal.partVolume(kind)));
            }
        }
        var basins = new ArrayList<ProductionCategory.Entry>();
        var melting = new ArrayList<ProductionCategory.Entry>();
        for(Metal metal : Metal.values()) {
            var ingotCast = ModItems.INGOT_CAST.get().getDefaultInstance();
            if(metal.hasIngotCast()) {
                addCastRecipes(casts, "ingot_cast/" + metal.id(), new ItemStack(metal.ingot()), ingotCast);
                products.add(new ProductionCategory.Entry(id("ingot/" + metal.id()), ingotCast,
                    metalInputs(metal, 1), new ItemStack(metal.castingIngot()), ItemStack.EMPTY).pouring(metal, metal.ingotCastVolume()));
            }
            if(metal.basinVolume() > 0) {
                basins.add(new ProductionCategory.Entry(id("basin/" + metal.id()), ItemStack.EMPTY,
                    metalInputs(metal, metal.basinVolume() / metal.unitVolume()), new ItemStack(metal.block()), ItemStack.EMPTY).pouring(metal, metal.basinVolume()));
            }
        }
        products.add(new ProductionCategory.Entry(id("blood_slimeball"), ItemStack.EMPTY,
            List.of(new ItemStack(Items.ROTTEN_FLESH, 4)), ModItems.BLOOD_SLIMEBALL.get().getDefaultInstance(), ItemStack.EMPTY)
            .pouring(Metal.BLOOD, 160));
        for(var holder : community.masterforge.client.recipe.FoundryRecipeView.melting()) {
            var recipe = holder.value();
            var output = recipe.result();
            var metal = ModFluids.metal(output.fluid().value());
            if(metal == null) continue;
            var inputs = IngredientItems.stream(recipe.ingredient()).map(ItemStack::new).toList();
            melting.add(new ProductionCategory.Entry(holder.id().identifier(), ItemStack.EMPTY,
                inputs, ItemStack.EMPTY, ItemStack.EMPTY).melting(metal, output.amount(), recipe.heatingTicks(recipe.requiredTemperature(registries))));
        }
        registration.addRecipes(ProductionCategory.MELTING, melting);
        registration.addRecipes(ProductionCategory.BASIN, basins);
        registerAlloys(registration);
        registration.addRecipes(ProductionCategory.CAST_MAKE, casts);
        registration.addRecipes(ProductionCategory.CAST_USE, products);
    }

    private static void addCastRecipes(List<ProductionCategory.Entry> casts, String path, ItemStack sample, ItemStack cast) {
        for(var metal : List.of(Metal.GOLD, Metal.ALUBRASS)) {
            int volume = metal.castMetalVolume();
            casts.add(new ProductionCategory.Entry(id(path + "/" + metal.id()), sample,
                metalInputs(metal, volume / ModFluids.INGOT), cast, ItemStack.EMPTY).pouring(metal, volume));
        }
    }

    private static void registerAlloys(IRecipeRegistration registration) {
        var recipes = community.masterforge.client.recipe.FoundryRecipeView.alloys();
        var examples = new ArrayList<ProductionCategory.Entry>();
        for(var holder : recipes) {
            var recipe = holder.value();
            var output = recipe.result();
            var result = ModFluids.metal(output.fluid().value());
            if(result == null) continue;
            List<ProductionCategory.Liquid> inputs = new ArrayList<>();
            for(var ingredient : recipe.ingredients()) {
                var options = ingredient.ingredient().fluids().stream().map(fluid -> ModFluids.metal(fluid.value()))
                    .filter(java.util.Objects::nonNull).distinct().toList();
                if(!options.isEmpty()) inputs.add(new ProductionCategory.Liquid(options, ingredient.amount()));
            }
            if(inputs.size() != recipe.ingredients().size()) continue;
            var first = inputs.getFirst();
            var alternatives = inputs.stream().skip(1).map(liquid -> new ItemStack(
                liquid.metal().hasIngotCast() ? liquid.metal().ingot() : liquid.metal().raw(),
                Math.ceilDiv(liquid.amount(), liquid.metal().unitVolume()))).toList();
            examples.add(new ProductionCategory.Entry(holder.id().identifier(),
                new ItemStack(first.metal().ingot(), Math.ceilDiv(first.amount(), first.metal().unitVolume())), alternatives,
                new ItemStack(result.ingot(), Math.ceilDiv(output.amount(), result.unitVolume())), ItemStack.EMPTY)
                .alloy(inputs, new ProductionCategory.Liquid(result, output.amount())));
        }
        registration.addRecipes(ProductionCategory.ALLOY, examples);
    }

    private static List<ItemStack> metalInputs(Metal metal, int cost) {
        if(!metal.hasIngotCast()) return List.of();
        var alternatives = new ArrayList<ItemStack>();
        alternatives.add(new ItemStack(metal.ingot(), cost));
        for(var holder : community.masterforge.client.recipe.FoundryRecipeView.melting()) {
            var recipe = holder.value();
            if(recipe.result().fluid().value() != ModFluids.source(metal)) continue;
            int count = Math.ceilDiv(cost * metal.unitVolume(), recipe.result().amount());
            IngredientItems.stream(recipe.ingredient()).filter(item -> item.value() != metal.ingot())
                .map(item -> new ItemStack(item, count)).forEach(alternatives::add);
        }
        return alternatives;
    }

    private void registerPartProduction(IRecipeRegistration registration) {
        var stencils = new ArrayList<ProductionCategory.Entry>();
        var parts = new ArrayList<ProductionCategory.Entry>();
        var candidates = new ArrayList<ItemStack>();
        for(var material : Material.available()) {
            if(PartProduction.availableForBuilder(material)) {
                material.ingredients().forEach(candidates::add);
                if(material.structural()) candidates.add(ModParts.part(material, Kind.SHARD));
            }
        }
        BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.LOGS).forEach(item -> candidates.add(new ItemStack(item)));
        candidates.add(new ItemStack(Items.STICK));
        var level = net.minecraft.client.Minecraft.getInstance().level;
        var registries = level == null ? null : level.registryAccess();
        if (registries != null) {
            community.masterforge.tool.PackMaterial.definitions(registries).forEach(entry -> {
                var material = Material.fromPack(entry.key().identifier(), entry.value());
                if (PartProduction.availableForBuilder(material)) {
                    IngredientItems.stream(entry.value().ingredient()).map(ItemStack::new).forEach(candidates::add);
                    if (material.structural()) candidates.add(ModParts.part(material, Kind.SHARD));
                }
            });
        }
        for(Kind kind : Kind.values()) {
            var pattern = ModParts.pattern(kind);
            var blank = ModItems.BLANK_PATTERN.get().getDefaultInstance();
            stencils.add(new ProductionCategory.Entry(id("stencil/" + kind.id()), ItemStack.EMPTY, List.of(blank), pattern, ItemStack.EMPTY));
            // Group ingredients only when they yield the same part and the same offcut.
            var options = new java.util.LinkedHashMap<ProductionKey, List<ItemStack>>();
            for(ItemStack candidate : candidates) {
                PartProduction.Stock stock = registries == null ? PartProduction.stock(kind, candidate)
                    : PartProduction.stock(registries, kind, candidate);
                if(stock == null) continue;
                ItemStack ingredient = candidate.copyWithCount(PartProduction.count(kind, stock));
                PartProduction.Cut cut = registries == null ? PartProduction.cut(kind, ingredient)
                    : PartProduction.cut(registries, kind, ingredient);
                if (cut == null || ingredient.getCount() > ingredient.getMaxStackSize()) continue;
                var key = new ProductionKey(stock.material(), cut.offcuts());
                options.computeIfAbsent(key, unused -> new ArrayList<>()).add(ingredient);
            }
            options.forEach((key, inputs) -> {
                var offcut = key.offcuts() == 0 ? ItemStack.EMPTY : ModParts.part(key.material(), Kind.SHARD).copyWithCount(key.offcuts());
                parts.add(new ProductionCategory.Entry(id("part_builder/" + key.material().id.replace(':', '/') + "_" + kind.id() + "_" + key.offcuts()),
                    pattern, inputs, ModParts.part(key.material(), kind), offcut));
                parts.add(new ProductionCategory.Entry(id("direct_part/" + key.material().id.replace(':', '/') + "_" + kind.id() + "_" + key.offcuts()),
                    blank, inputs, ModParts.part(key.material(), kind), offcut));
            });
        }
        registration.addRecipes(ProductionCategory.STENCIL, stencils);
        registration.addRecipes(ProductionCategory.BUILDER, parts);
    }

    private record ProductionKey(Material material, int offcuts) {}

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, path);
    }

    private void registerUpgrades(IRecipeRegistration registration) {
        var examples = new ArrayList<ProductionCategory.Entry>();
        var reagents = community.masterforge.tool.Embossment.ingredients().stream().map(ItemStack::new).toList();
        for(ToolType type : ToolType.values()) {
            var tool = ToolStacks.createTool(type.composition(Material.IRON, Material.WOOD, Material.WOOD), type);
            for(var upgrade : ToolModifiers.Upgrade.values()) {
                var ingredient = new ItemStack(upgrade.ingredient.get());
                var catalyst = upgrade == ToolModifiers.Upgrade.FINS ? ingredient.copy()
                    : upgrade.catalyst == null ? ItemStack.EMPTY : new ItemStack(upgrade.catalyst.get());
                addUpgradeExample(examples, type, upgrade.id, tool, ingredient, catalyst);
                if(upgrade.block != null) {
                    addUpgradeExample(examples, type, upgrade.id + "_block", tool, new ItemStack(upgrade.block.get()), catalyst);
                }
            }
            addRawUpgradeExample(examples, type, "glowing_direct", tool,
                Items.ENDER_EYE.getDefaultInstance(), Items.GLOWSTONE_DUST.getDefaultInstance());
            addRawUpgradeExample(examples, type, "blasting_direct", tool,
                Items.TNT.getDefaultInstance(), Items.TNT.getDefaultInstance());
            for(var kind : new java.util.LinkedHashSet<>(type.parts)) {
                for(var material : kind.materials()) {
                    var donor = ModParts.part(material, kind);
                    var inputs = new ArrayList<>(List.of(tool, donor));
                    inputs.addAll(reagents);
                    var result = community.masterforge.tool.Embossment.assemble(CraftingInput.of(inputs.size(), 1, inputs));
                    if(!result.isEmpty()) examples.add(new ProductionCategory.Entry(
                        id("embossment/" + type.id + "/" + material.id + "_" + kind.id()), tool, List.of(donor), result, ItemStack.EMPTY)
                        .requiring(reagents));
                }
            }
            if(type.mineable != null) {
                var stoneTool = ToolStacks.createTool(type.composition(Material.STONE, Material.WOOD, Material.WOOD), type);
                for(var material : List.of(Material.IRON, Material.COPPER, Material.OBSIDIAN)) {
                    addUpgradeExample(examples, type, "fortify_" + material.id, stoneTool,
                        ModParts.part(material, Kind.REPAIR_KIT), new ItemStack(Items.FLINT));
                }
            }
        }
        var armorRecipes = new ArrayList<ProductionCategory.Entry>();
        for (int slot = 0; slot < 4; slot++) {
            var pattern = ModItems.armorPattern(slot);
            var components = List.of(ModParts.part(Material.IRON, Kind.ARMOR_CORE),
                ModParts.part(Material.IRON, Kind.ARMOR_PLATE), ModParts.part(Material.WOOD, Kind.ARMOR_LINING));
            var armor = community.masterforge.tool.ModularArmor.assembleAtStation(CraftingInput.of(3, 1, components), slot);
            if (armor.isEmpty()) continue;
            armorRecipes.add(new ProductionCategory.Entry(id("armor/assembly/" + slot), pattern,
                List.of(components.getFirst()), armor, ItemStack.EMPTY).requiring(components.subList(1, 3)));
            for (var reagent : List.of(Items.RABBIT_FOOT, Items.FEATHER, Items.GOLDEN_CARROT, Items.TURTLE_SCUTE,
                    Items.PRISMARINE_SHARD, Items.PRISMARINE_CRYSTALS, Items.SUGAR, Items.IRON_BLOCK, Items.BLAZE_POWDER,
                    Items.OBSIDIAN, Items.ARROW, Items.DIAMOND, Items.EMERALD, Items.PACKED_ICE)) {
                var input = reagent.getDefaultInstance();
                var upgraded = community.masterforge.tool.ModularArmor.applyArmorUpgrade(CraftingInput.of(2, 1, List.of(armor, input)));
                if (!upgraded.isEmpty()) {
                    String path = BuiltInRegistries.ITEM.getKey(reagent).getPath();
                    examples.add(new ProductionCategory.Entry(id("armor/upgrade/" + slot + "/" + path), armor,
                        List.of(input), upgraded, ItemStack.EMPTY));
                }
            }
            var ingot = Items.NETHERITE_INGOT.getDefaultInstance();
            var template = Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE.getDefaultInstance();
            var netherite = community.masterforge.tool.ModularArmor.applyArmorUpgrade(CraftingInput.of(3, 1,
                List.of(armor, ingot, template)));
            if (!netherite.isEmpty()) {
                examples.add(new ProductionCategory.Entry(id("armor/netherite/" + slot), armor,
                    List.of(ingot), netherite, ItemStack.EMPTY, template));
            }
            var star = Items.NETHER_STAR.getDefaultInstance();
            var soulbound = community.masterforge.tool.ModularArmor.applySoulbound(CraftingInput.of(2, 1, List.of(armor, star)));
            if (!soulbound.isEmpty()) {
                examples.add(new ProductionCategory.Entry(id("armor/soulbound/" + slot), armor,
                    List.of(star), soulbound, ItemStack.EMPTY));
            }
        }
        registration.addRecipes(ProductionCategory.ARMOR, armorRecipes);
        registration.addRecipes(ProductionCategory.UPGRADE, examples);
    }

    private static void addRawUpgradeExample(List<ProductionCategory.Entry> examples, ToolType type,
            String name, ItemStack tool, ItemStack main, ItemStack repeated) {
        var extras = List.of(repeated, repeated.copy());
        var output = ToolModifiers.assemble(CraftingInput.of(4, 1, List.of(tool, main, repeated, extras.getLast())));
        if(!output.isEmpty()) examples.add(new ProductionCategory.Entry(id("upgrade/" + type.id + "/" + name),
            tool, List.of(main), output, ItemStack.EMPTY).requiring(extras));
    }

    private static void addUpgradeExample(List<ProductionCategory.Entry> examples, ToolType type, String name,
                                          ItemStack tool, ItemStack ingredient, ItemStack catalyst) {
        var result = ToolModifiers.assemble(CraftingInput.of(3, 1, List.of(tool, ingredient, catalyst)));
        if(!result.isEmpty()) examples.add(new ProductionCategory.Entry(id("upgrade/" + type.id + "/" + name), tool,
            List.of(ingredient), result, ItemStack.EMPTY, catalyst));
    }

    @Override public void registerRecipes(IRecipeRegistration registration) {
        var connection = net.minecraft.client.Minecraft.getInstance().getConnection();
        if(connection != null) registration.addRecipes(SmelteryFuelCategory.TYPE,
            SmelteryFuelCategory.entries(connection.registryAccess()));
        registerPartProduction(registration);
        registerCasting(registration);
        registerUpgrades(registration);
        registration.addRecipes(ToolAssemblyCategory.STATION, ToolAssemblyCategory.builds(false));
        registration.addRecipes(ToolAssemblyCategory.FORGE, ToolAssemblyCategory.builds(true));
        var castingRecipes = community.masterforge.client.recipe.FoundryRecipeView.tableCasting().stream()
            .map(net.minecraft.world.item.crafting.RecipeHolder::value).toList();
        registration.addRecipes(TableCastingCategory.TYPE, castingRecipes.stream().filter(recipe -> !recipe.basin()).toList());
        registration.addRecipes(TableCastingCategory.BASIN_TYPE, castingRecipes.stream().filter(recipe -> recipe.basin()).toList());
        registration.addRecipes(DryingCategory.TYPE, community.masterforge.client.recipe.FoundryRecipeView.drying().stream()
            .map(net.minecraft.world.item.crafting.RecipeHolder::value).toList());
    }

}
