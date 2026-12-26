package community.masterforge.smeltery;

import community.masterforge.MasterForge;
import community.masterforge.registry.ModBlocks;
import community.masterforge.registry.ModDataComponents;
import community.masterforge.registry.ModFluids;
import community.masterforge.registry.ModItems;
import community.masterforge.registry.ModParts;
import community.masterforge.registry.ModRecipes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class MetalFormCheck {
    private MetalFormCheck() {}

    private record Form(String name, Item template, Item cast, Item productItem, int volume) {}

    public static void run(ServerLevel level) {
        var pos = new BlockPos(8, 160, 12);
        level.setBlockAndUpdate(pos, ModBlocks.CASTING_TABLE.get().defaultBlockState());
        var table = (CastingEntity)level.getBlockEntity(pos);
        var fill = level.getCapability(Capabilities.Fluid.BLOCK, pos, Direction.UP);
        var gold = ModFluids.resource(Metal.GOLD);
        var molten = ModFluids.resource(Metal.MANYULLYN);
        var forms = List.of(new Form("nugget", Items.IRON_NUGGET, ModItems.NUGGET_CAST.get(), item("manyullyn_nugget"), 10),
            new Form("plate", item("cobalt_plate"), ModItems.PLATE_CAST.get(), item("manyullyn_plate"), 90),
            new Form("gear", item("cobalt_gear"), ModItems.GEAR_CAST.get(), item("manyullyn_gear"), 360));
        var cobalt = new SingleRecipeInput(ModItems.COBALT_INGOT.get().getDefaultInstance());
        var recipes = level.getServer().getRecipeManager();
        check(recipes.getRecipeFor(RecipeType.STONECUTTING, cobalt, level).orElseThrow().value().assemble(cobalt).is(item("cobalt_plate")),
            "cobalt plate bootstrap missing");
        for(var form : forms) {
            check(table.place(form.template().getDefaultInstance()), "template refused: " + form.name());
            check(insert(fill, gold, 1000) == 90, "gold template did not cap at one ingot");
            finish(table);
            var goldCast = table.take();
            check(goldCast.is(form.cast()) && table.take().isEmpty(), "template did not create exactly one cast and consume master");
            check(table.place(goldCast), "mold refused: " + form.name());
            for(int repetition = 0; repetition < 2; repetition++) {
                check(insert(fill, molten, form.volume() - 1) == form.volume() - 1, "partial metal rejected");
                table.tick();
                check(table.cooling() == 0 && table.take().isEmpty(), "incomplete volume released the mold or product");
                check(insert(fill, molten, 999) == 1, "exact final mB was not accepted");
                finish(table);
                check(table.take().is(form.productItem()) && table.displayedItem().is(form.cast()), "product or reusable cast missing");
            }
            check(table.take().is(form.cast()) && table.take().isEmpty(), "cast could not be removed safely");
            var product = new SingleRecipeInput(form.productItem().getDefaultInstance());
            check(recipes.getRecipeFor(ModRecipes.MELTING.type().get(), product, level).orElseThrow().value().result().amount() == form.volume(),
                "remelting did not conserve metal volume for " + form.name());
        }
        check(table.place(Items.DIAMOND.getDefaultInstance()), "gem template refused diamond");
        check(insert(fill, gold, 1000) == 90, "gem template did not cap at one ingot");
        finish(table);
        check(table.take().is(ModItems.GEM_CAST.get()) && table.take().isEmpty(), "gem cast did not consume the template");
        check(insert(fill, gold, 1000) == 90, "blank cast did not cap at one ingot");
        finish(table);
        check(table.take().is(ModItems.BLANK_GOLD_CAST.get()) && table.take().isEmpty(),
            "empty table did not yield one blank gold cast");
        System.out.println("METAL_FORMS_CHECK_PASSED: gold masters, exact 10/90/360 mB, reusable molds and conserved remelting");
    }

    static void checkRoseGold(ServerLevel level, SmelteryEntity foundry) {
        var table = new CastingEntity(foundry.getBlockPos(), ModBlocks.CASTING_TABLE.get().defaultBlockState());
        table.setLevel(level);
        try (var tx = Transaction.openRoot()) {
            for (var metal : List.of(Metal.GOLD, Metal.COPPER)) {
                check(foundry.liquids().insert(metal.ordinal(), ModFluids.resource(metal), 90, tx) == 90,
                    "rose gold fixture could not insert " + metal);
            }
            tx.commit();
        }
        check(foundry.alloy() && foundry.amountMb(Metal.ROSE_GOLD) == 180
            && foundry.amountMb(Metal.GOLD) == 0 && foundry.amountMb(Metal.COPPER) == 0, "rose gold alloy did not conserve volume");
        var headCast = ModParts.cast(community.masterforge.tool.ToolPartItem.Kind.HEAD);
        foundry.select(Metal.ROSE_GOLD);
        check(table.place(headCast) && table.pour(foundry), "rose gold part casting failed");
        finish(table);
        var head = table.take();
        var material = head.get(ModDataComponents.PACK_PART_MATERIAL.get());
        check(material != null && material.id.equals("masterforge:rose_gold") && table.take().is(headCast.getItem()),
            "rose gold part composition or reusable cast was lost");
        var composition = new community.masterforge.tool.ToolComposition(material, community.masterforge.tool.Material.WOOD, material);
        check(community.masterforge.tool.ToolModifiers.capacity(composition) == 4,
            "rose gold must grant one extra upgrade slot even when used twice");
        foundry.input().setItem(0, head);
        for (int ticks = 0; ticks < 2000 && foundry.amountMb(Metal.ROSE_GOLD) < 180; ticks++) {
            foundry.tickStructure(level, foundry.getBlockPos());
        }
        check(foundry.amountMb(Metal.ROSE_GOLD) == 180 && foundry.input().getItem(0).isEmpty(),
            "recycling a rose gold part did not restore its exact casting volume");
    }

    private static int insert(ResourceHandler<FluidResource> handler, FluidResource fluid, int amount) {
        try(var tx = Transaction.openRoot()) {
            int inserted = handler.insert(0, fluid, amount, tx);
            tx.commit();
            return inserted;
        }
    }

    private static void finish(CastingEntity table) {
        table.tick();
        check(table.cooling() > 0 && table.take().isEmpty(), "form did not start a locked casting cycle");
        int cooling = table.cooling();
        for(int tick = 0; tick < cooling; tick++) table.tick();
    }

    private static Item item(String name) {
        return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, name));
    }

    private static void check(boolean valid, String message) {
        if(!valid) throw new AssertionError(message);
    }
}
