package community.masterforge.smeltery;

import com.mojang.serialization.MapCodec;
import community.masterforge.registry.ModBlocks;
import community.masterforge.registry.ModDataComponents;
import community.masterforge.registry.ModFluids;
import community.masterforge.registry.ModItems;
import community.masterforge.registry.ModParts;
import community.masterforge.tool.Material;
import community.masterforge.tool.ModularBow;
import community.masterforge.tool.ToolModifiers.Upgrade;
import community.masterforge.tool.ToolModifiers;
import community.masterforge.tool.ToolStacks;
import community.masterforge.tool.ToolType;
import community.masterforge.tool.AssemblyRecipe;
import community.masterforge.tool.ToolPartItem.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

@EventBusSubscriber(modid = "masterforge")
public final class FoundrySmoke {
    private static final net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler PORTABLE =
        new net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler(1, 8000);

    @SubscribeEvent
    public static void registerContainer(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerItem(net.neoforged.neoforge.capabilities.Capabilities.Fluid.ITEM, (stack, access) -> PORTABLE, Items.PAPER);
    }

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        if(!net.neoforged.neoforge.server.loading.ServerModLoader.isGameTestServer()) return;
        var env = event.registerEnvironment(id("foundry_smoke"));
        event.registerTest(id("foundry_smoke"), new GameTestInstance(new TestData<>(env, id("foundry_smoke"), 120, 0, true)) {
            @Override public void run(GameTestHelper helper) { test(helper); }
            @Override public MapCodec<? extends GameTestInstance> codec() { return FunctionGameTestInstance.CODEC; }
            @Override protected net.minecraft.network.chat.MutableComponent typeDescription() {
                return Component.literal("Foundry integration");
            }
        });
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("masterforge", path);
    }

    private static void plant(GameTestHelper helper, BlockPos controller, BlockPos tank, BlockPos drain) {
        var bricks = ModBlocks.SEARED_BRICKS.get().defaultBlockState();
        var level = helper.getLevel();
        for (int x = 1; x <= 8; x++) {
            for (int z = 1; z <= 8; z++) {
                level.setBlock(helper.absolutePos(new BlockPos(x, 1, z)), bricks, 2);
                if (x == 1 || x == 8 || z == 1 || z == 8)
                    level.setBlock(helper.absolutePos(new BlockPos(x, 2, z)), bricks, 2);
            }
        }
        level.setBlock(controller, ModBlocks.SMELTERY_CONTROLLER.get().defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), 2);
        level.setBlock(tank, ModBlocks.SEARED_TANK.get().defaultBlockState(), 2);
        level.setBlock(drain, ModBlocks.SMELTERY_DRAIN.get().defaultBlockState(), 2);
    }

    private static void insert(GameTestHelper helper, ResourceHandler<FluidResource> handler, Metal fluid, int amount) {
        try (var tx = Transaction.openRoot()) {
            helper.assertValueEqual(handler.insert(fluid.ordinal() < handler.size() ? fluid.ordinal() : 0,
                ModFluids.resource(fluid), amount, tx), amount, "Fluid insertion");
            tx.commit();
        }
    }

    private static void verifyRanged(GameTestHelper helper) {
        var level=helper.getLevel();
        var player=helper.makeMockServerPlayer(GameType.SURVIVAL);
        player.setPos(net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(new BlockPos(2,2,2))));
        for(var type : new ToolType[]{ToolType.SHORTBOW,ToolType.LONGBOW,ToolType.CROSSBOW}) {
            boolean crossbow=type==ToolType.CROSSBOW;
            var weapon=ToolStacks.createTool(type.composition(Material.IRON,Material.WOOD,Material.STRING),type);
            var ammoType=crossbow?ToolType.BOLT:ToolType.ARROW;
            var ammo=ToolStacks.createTool(ammoType.composition(Material.IRON,Material.WOOD,Material.FEATHER),ammoType);
            player.setItemInHand(InteractionHand.MAIN_HAND,weapon);
            player.setItemInHand(InteractionHand.OFF_HAND,ammo);
            var bow=(ModularBow)weapon.getItem();
            int duration=bow.getUseDuration(weapon,player);
            helper.assertTrue(!bow.releaseUsing(weapon,level,player,duration),"Zero draw");
            bow.use(level,player,InteractionHand.MAIN_HAND);
            helper.assertTrue(bow.releaseUsing(weapon,level,player,duration-bow.drawTime(weapon)),type+" release");
            player.stopUsingItem();
            if(crossbow) {
                var charge=net.minecraft.core.component.DataComponents.CHARGED_PROJECTILES;
                helper.assertTrue(weapon.has(charge),"Crossbow loaded");
                bow.use(level,player,InteractionHand.MAIN_HAND);
                helper.assertTrue(!weapon.has(charge),"Crossbow discharged");
            }
            var shots=level.getEntitiesOfClass(AbstractArrow.class,player.getBoundingBox().inflate(4),s->s.getOwner()==player);
            helper.assertValueEqual(shots.size(),1,type+" projectile count");
            helper.assertTrue(shots.getFirst().getDeltaMovement().length()>.1,type+" launch speed");
            shots.getFirst().discard();
        }
        System.out.println("ARMORY RANGED PASSED");
    }

    private static void verifySword(GameTestHelper helper) {
        var handle = ModParts.part(Material.WOOD, Kind.HANDLE);
        var blade = ModParts.part(Material.IRON, Kind.SMALL_BLADE);
        var second = ModParts.part(Material.BONE, Kind.HANDLE);
        var sword = CraftingInput.of(3, 1, java.util.List.of(handle, blade, second));
        var rapier = CraftingInput.of(3, 1, java.util.List.of(handle, blade, ModParts.part(Material.BONE, Kind.CROSS_GUARD)));
        var recipe = new AssemblyRecipe();
        helper.assertTrue(recipe.assemble(sword).is(ModItems.SWORD.get()), "Two handles produce a sword");
        helper.assertTrue(recipe.assemble(rapier).is(ModItems.RAPIER.get()), "Cross guard produces a rapier");
        helper.assertTrue(AssemblyRecipe.assembleAtStation(rapier, ToolType.SWORD).isEmpty(), "No cross guard on swords");
        var parts = AssemblyRecipe.assembleAtStation(sword, ToolType.SWORD).get(ModDataComponents.COMPOSITION.get());
        helper.assertTrue(parts != null && parts.handle() == Material.WOOD && parts.binding() == Material.BONE
                && parts.head() == Material.IRON, "Sword preserves both handle materials");
        helper.assertTrue(ToolType.KATANA.parts.contains(Kind.CROSS_GUARD), "Katana keeps its cross guard");
    }

    private static void verifyWorkshop(GameTestHelper helper) {
        var player=helper.makeMockServerPlayer(GameType.SURVIVAL);
        var registry=helper.getLevel().registryAccess();
        var level=helper.getLevel();
        var grid=CraftingInput.of(2,1,java.util.List.of(new ItemStack(Items.BOOK),new ItemStack(ModItems.GROUT.get())));
        var book=level.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,grid,level)
            .orElseThrow().value().assemble(grid);
        helper.assertTrue(book.is(ModItems.WORKSHOP_GUIDE.get()), "Recipe must produce masterforge:workshop_guide");
        helper.assertTrue(ItemStack.isSameItemSameComponents(book,
            net.aquiferic.diversitycore.api.datapack.DatapackCatalog.createBookStack(ModItems.WORKSHOP_BOOK)),
            "Core must resolve the dedicated workshop guide");
        helper.assertTrue(ItemStack.isSameItemSameComponents(book,ModItems.workshopGuide()),"Crafted and issued guides differ");
        helper.assertTrue(net.aquiferic.diversitycore.api.datapack.DatapackCatalog.bookId(book)
            .filter(ModItems.WORKSHOP_BOOK::equals).isPresent(),"Expected native guidebook");
        var definition = net.aquiferic.diversitycore.api.datapack.DatapackCatalog
            .book(level.getServer(), ModItems.WORKSHOP_BOOK).orElseThrow();
        helper.assertValueEqual(definition.icon(), ModItems.WORKSHOP_GUIDE.getId(), "Workshop icon");
        helper.assertTrue(definition.accent() == 0x896315 && definition.theme().headingColor().orElseThrow() == 0x735011,
            "Workshop guide must load its dark gold stylesheet");
        var previews = definition.chapters().stream().flatMap(chapter -> chapter.entries().stream())
                .flatMap(entry -> entry.pages().stream()).flatMap(page -> page.elements().stream())
                .flatMap(element -> element.structure().stream()).toList();
        helper.assertValueEqual(previews.size(), 3, "Workshop structure previews");
        helper.assertValueEqual(previews.stream().filter(p -> p.width() == 5 && p.depth() == 5 && p.height() == 2).count(),
                1L, "Open smeltery preview");
        helper.assertValueEqual(previews.stream().filter(p -> p.width() == 3 && p.depth() == 3 && p.height() == 3).count(),
                2L, "Closed furnace and tank previews");
        System.out.println("WORKSHOP GUIDE PASSED");
        var granite=community.masterforge.tool.PackMaterial.find(registry,new ItemStack(Items.GRANITE)).orElseThrow();
        var blackstone=community.masterforge.tool.PackMaterial.find(registry,new ItemStack(Items.BLACKSTONE)).orElseThrow();
        helper.assertTrue(granite.key().equals(blackstone.key()) && granite.value().allTraits().count()==2,"Scrap stone grouping");
        helper.assertTrue(community.masterforge.tool.PackMaterial.find(registry,new ItemStack(Items.HEART_OF_THE_SEA)).isEmpty(),"Heart must be upgrade only");
        var pos=new BlockPos(1,1,1);
        helper.setBlock(pos,ModBlocks.STENCIL_TABLE.get());
        var access=net.minecraft.world.inventory.ContainerLevelAccess.create(helper.getLevel(),helper.absolutePos(pos));
        var menu=new community.masterforge.parts.PartTableMenu(1,player.getInventory(),access,true);
        menu.getSlot(0).set(new ItemStack(ModItems.BLANK_PATTERN.get(),28));
        menu.removed(player);
        var again=new community.masterforge.parts.PartTableMenu(2,player.getInventory(),access,true);
        helper.assertTrue(again.getSlot(0).getItem().getCount()==28,"Stencil storage on reopen");
        again.getSlot(0).set(ItemStack.EMPTY);
        again.removed(player);
        helper.setBlock(pos,net.minecraft.world.level.block.Blocks.AIR);
        var tool=ToolStacks.createTool(ToolType.PICKAXE.composition(Material.IRON,Material.WOOD,Material.IRON),ToolType.PICKAXE);
        tool.set(ModDataComponents.MODIFIERS.get(),new ToolModifiers(java.util.Map.of(Upgrade.BEHEADING,3,Upgrade.SILKTOUCH,1)));
        java.util.function.BiFunction<ItemStack,net.minecraft.world.item.Item,CraftingInput> input =
            (item,mat)->CraftingInput.of(2,1,java.util.List.of(item,new ItemStack(mat)));
        var errors=new java.util.ArrayList<net.minecraft.network.chat.Component>();
        helper.assertTrue(ToolModifiers.assemble(input.apply(tool,Items.DIAMOND),errors::add).isEmpty() && errors.size()==1,"Missing upgrade warning");
        helper.assertTrue(ToolModifiers.assemble(input.apply(tool,Items.HEART_OF_THE_SEA),errors::add).isEmpty() && errors.size()==2,"Missing ability warning");
        for(var item : java.util.List.of(Items.ECHO_SHARD,Items.DIAMOND,Items.DRAGON_BREATH,Items.HEART_OF_THE_SEA)) {
            tool=ToolModifiers.assemble(input.apply(tool,item));
            helper.assertTrue(!tool.isEmpty(),"Cannot upgrade with "+item);
        }
        helper.assertTrue(ToolModifiers.of(tool).points(Upgrade.OCEAN)==1,"Ocean ability");
    }

    private static void test(GameTestHelper helper) {
        verifyWorkshop(helper);
        verifySword(helper);
        // Three-part sword with distinct handle materials and no fourth component.
        var oldSword=com.google.gson.JsonParser.parseString("""
            {"id":"masterforge:sword","count":1,"components":{"masterforge:composition":{
              "head":"iron","handle":"wood","binding":"bronze"}}}
            """);
        var ops=helper.getLevel().registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        var decoded=ItemStack.CODEC.parse(ops,oldSword).getOrThrow();
        var parts=decoded.get(ModDataComponents.COMPOSITION.get());
        helper.assertTrue(parts!=null && parts.head()==Material.IRON && parts.handle()==Material.WOOD
                && parts.binding()==Material.BRONZE && parts.fourth().isEmpty(),"Legacy sword composition");
        var encodedSword=ItemStack.CODEC.encodeStart(ops,decoded).getOrThrow();
        helper.assertTrue(ItemStack.isSameItemSameComponents(decoded,ItemStack.CODEC.parse(ops,encodedSword).getOrThrow()),
                "Legacy equipment round trip");
        System.out.println("ARMORY LEGACY STACK PASSED");
        verifyRanged(helper);
        community.masterforge.station.StationTabCheck.run(helper);
        var level = helper.getLevel();
        var controller = helper.absolutePos(new BlockPos(2, 2, 1));
        var tankPos = helper.absolutePos(new BlockPos(3, 2, 1));
        var drainPos = helper.absolutePos(new BlockPos(4, 2, 1));
        plant(helper, controller, tankPos, drainPos);
        var furnace = (SmelteryEntity) level.getBlockEntity(controller);
        var tank = (SearedTankEntity) level.getBlockEntity(tankPos);
        var drain = (FoundryDrainEntity) level.getBlockEntity(drainPos);
        furnace.refreshStructure(level, controller);
        helper.assertValueEqual(furnace.inputCount(), 36, "6x6 chamber");
        helper.assertTrue(drain.controller() == furnace, "Drain resolves the actual controller");
        helper.assertTrue(FoundryPortBlock.fluidAt(level, drainPos) == furnace.liquids(), "Drain exposes controller liquid");
        Player player = helper.makeMockServerPlayer(GameType.SURVIVAL);
        var ironInput = net.neoforged.neoforge.transfer.item.ItemResource.of(Items.IRON_INGOT);
        try (var tx = Transaction.openRoot()) {
            helper.assertValueEqual(furnace.items().insert(0, ironInput, 64, tx), 1, "One item per automation slot");
        }
        helper.assertTrue(furnace.displayedInput(0).isEmpty(), "Aborted insertion restores slot");
        int speed = 1000;
        for(int kelvin = 1300; kelvin <= 10000; kelvin++) {
            int next = Melting.workPerThousand(kelvin);
            helper.assertTrue(next >= speed && next <= 3000, "Monotonic bounded heat curve");
            speed = next;
        }
        var copy = new SmelteryEntity(controller, furnace.getBlockState());
        copy.input().setItem(35, new ItemStack(Items.IRON_INGOT, 7));
        var saved = copy.saveWithoutMetadata(level.registryAccess());
        helper.assertValueEqual(saved.getIntArray("occupied_inputs").orElseThrow().length, 1, "Sparse index");
        for (boolean legacy : new boolean[]{false, true}) {
            if (legacy) saved.remove("occupied_inputs");
            var restored = new SmelteryEntity(controller, furnace.getBlockState());
            restored.loadWithComponents(net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), saved));
            helper.assertValueEqual(restored.input().getItem(35).getCount(), 7, "Preserve queued stacks, legacy=" + legacy);
        }
        var menu = new SmelteryMenu(1, player.getInventory(), ContainerLevelAccess.create(level, controller), furnace);
        var small = new ItemStack(Items.IRON_INGOT);
        helper.assertTrue(furnace.insertInputs(small, 4), "Scrolled view can insert");
        helper.assertTrue(furnace.displayedInput(0).isEmpty() && furnace.displayedInput(4).is(Items.IRON_INGOT),
            "Visible cells receive inputs before hidden cells above");
        furnace.takeInput(4, 1);
        int playerSlot = SmelteryMenu.VISIBLE;
        menu.getSlot(playerSlot).set(new ItemStack(Items.IRON_INGOT, 64));
        helper.assertTrue(!menu.quickMoveStack(player, playerSlot).isEmpty(), "Shift-click moves items");
        helper.assertValueEqual(menu.getSlot(playerSlot).getItem().getCount(), 28, "Exactly 36 items sent");
        helper.assertValueEqual(furnace.displayedInput(35).getCount(), 1, "Hidden cell populated");
        helper.assertTrue(furnace.displayedInput(36).isEmpty(), "No insertion beyond structure");
        helper.assertTrue(menu.quickMoveStack(player, playerSlot).isEmpty(), "Full furnace rejects shift click");
        helper.assertValueEqual(furnace.takeInput(0, 1).getCount(), 1, "Original input recoverable");
        furnace.input().setItem(0, new ItemStack(Items.SUGAR));
        helper.assertTrue(furnace.canMelt(new ItemStack(Items.SUGAR)), "External osmium dust tag loaded");
        helper.assertTrue(furnace.canMelt(new ItemStack(Items.CLAY_BALL)), "Existing clay recipe loads");
        helper.assertTrue(furnace.canMelt(new ItemStack(ModItems.LEAD_INGOT.get())), "Native lead ingot remelts");
        helper.assertTrue(furnace.canMelt(new ItemStack(Items.FERN)), "External silver ore tag loaded");
        insert(helper, tank.fluids(), Metal.LAVA, 1000);
        menu.broadcastChanges();
        helper.assertValueEqual(menu.requiredHeat(0), 1500, "Osmium shows insufficient temperature on lava");
        helper.assertValueEqual(menu.requiredHeat(1), 0, "Iron is compatible with lava");
        furnace.tickStructure(level, controller);
        helper.runAfterDelay(4, () -> {
            helper.assertTrue(furnace.progress(1) > 0 && furnace.progress(0) == 0, "Cold fuel blocks only the hot recipe");
            int before = furnace.progress(1);
            try (var tx = Transaction.openRoot()) {
                var fluid = ModFluids.resource(Metal.LAVA);
                tank.fluids().extract(0, fluid, tank.amount(), tx);
                tx.commit();
            }
            insert(helper, tank.fluids(), Metal.BLAZING_BLOOD, 1000);
            menu.broadcastChanges();
            helper.assertValueEqual(menu.requiredHeat(0), 0, "Hot fuel clears osmium warning");
            helper.runAfterDelay(4, () -> {
                helper.assertTrue(furnace.progress(0) > 0, "Osmium starts with blazing blood");
                helper.assertValueEqual(before - furnace.progress(1), 6, "Four hot ticks perform six work ticks");
                insert(helper, furnace.liquids(), Metal.GOLD, 1000);
                insert(helper, furnace.liquids(), Metal.LEAD, 1000);
                furnace.select(Metal.LEAD);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
                var state = level.getBlockState(drainPos);
                var hit = new BlockHitResult(Vec3.atCenterOf(drainPos), Direction.NORTH, drainPos, false);
                ((FoundryPortBlock) state.getBlock()).useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND),
                    state, level, drainPos, player, InteractionHand.MAIN_HAND, hit);
                helper.assertValueEqual(furnace.amountMb(Metal.LEAD), 0, "Drain transfers a full bucket to the hand");
                helper.assertValueEqual(furnace.amountMb(Metal.GOLD), 1000, "Drain respects selected metal");
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PAPER));
                insert(helper, PORTABLE, Metal.LEAD, 5000);
                var port = (FoundryPortBlock) state.getBlock();
                port.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), state, level, drainPos, player, InteractionHand.MAIN_HAND, hit);
                helper.assertValueEqual(furnace.amountMb(Metal.LEAD), 5000, "One click deposits five buckets' worth");
                furnace.select(Metal.LEAD);
                helper.assertValueEqual(PORTABLE.getAmountAsInt(0), 0, "Portable source emptied exactly once");
                port.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), state, level, drainPos, player, InteractionHand.MAIN_HAND, hit);
                helper.assertValueEqual(PORTABLE.getAmountAsInt(0), 5000, "One click retrieves five buckets' worth");
                helper.assertValueEqual(furnace.amountMb(Metal.LEAD), 0, "Furnace source emptied exactly once");
                try (var tx = Transaction.openRoot()) {
                    PORTABLE.extract(0, ModFluids.resource(Metal.LEAD), 5000, tx);
                    tank.fluids().extract(0, ModFluids.resource(Metal.BLAZING_BLOOD), tank.amount(), tx);
                    tx.commit();
                }
                insert(helper, PORTABLE, Metal.LAVA, 3500);
                var tankBlock = level.getBlockState(tankPos);
                var tankHit = new BlockHitResult(Vec3.atCenterOf(tankPos), Direction.NORTH, tankPos, false);
                ((FoundryPortBlock) tankBlock.getBlock()).useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND),
                    tankBlock, level, tankPos, player, InteractionHand.MAIN_HAND, tankHit);
                helper.assertValueEqual(tank.amount(), 3500, "Fuel tank takes large container fluid");
                ((FoundryPortBlock) tankBlock.getBlock()).useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND),
                    tankBlock, level, tankPos, player, InteractionHand.MAIN_HAND, tankHit);
                helper.assertValueEqual(PORTABLE.getAmountAsInt(0), 3500, "Fuel tank fills large container");
                helper.assertValueEqual(ModItems.INGOT_CAST.get().getDefaultInstance().getMaxStackSize(), 64, "Reusable cast stack limit");
                helper.assertValueEqual(ModParts.clayCast(community.masterforge.tool.ToolPartItem.Kind.HEAD).getMaxStackSize(),
                    16, "Clay cast stack limit");
                var castPos = helper.absolutePos(new BlockPos(4, 2, 0));
                level.setBlock(castPos, ModBlocks.CASTING_TABLE.get().defaultBlockState(), 2);
                var table = (CastingEntity) level.getBlockEntity(castPos);
                var cast = ModParts.clayCast(community.masterforge.tool.ToolPartItem.Kind.HEAD);
                helper.assertTrue(table.place(cast.copyWithCount(16)), "Place one clay cast from a stack");
                helper.assertValueEqual(table.visibleCast().getCount(), 1, "Display a single clay cast");
                var fluid = table.fluids(Direction.UP);
                try (var tx = Transaction.openRoot()) {
                    var iron = ModFluids.resource(Metal.IRON);
                    int volume = (int) fluid.getCapacityAsLong(0, iron);
                    helper.assertTrue(volume > 0, "Clay cast accepts iron");
                    helper.assertValueEqual(fluid.insert(0, iron, volume, tx), volume, "Fill mold");
                    tx.commit();
                }
                table.tick();
                helper.assertTrue(table.cooling() > 0 && table.visibleCast().is(cast.getItem()),
                    "Consumed cast stays visible while cooling");
                for (int tick = 0; tick < 120 && table.cooling() > 0; tick++) table.tick();
                helper.assertTrue(table.visibleCast().isEmpty() && table.hasCooledResult(),
                    "Consumed mold stays consumed and the cast product remains");
                var master=table.take();
                helper.assertTrue(table.place(master.copy()),"Place casting master");
                try(var tx=Transaction.openRoot()) {
                    var gold=ModFluids.resource(Metal.GOLD);
                    int volume=(int)fluid.getCapacityAsLong(0,gold);
                    helper.assertTrue(volume>0 && fluid.insert(0,gold,volume,tx)==volume,"Gold around master");
                    tx.commit();
                }
                table.tick();
                helper.assertTrue(table.formingCast() && table.displayedItem().is(master.getItem()),"Master must remain visible during cooling");
                helper.succeed();
            });
        });
    }
}
