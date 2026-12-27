package community.masterforge.client;

import community.masterforge.client.screen.TinkerTankScreen;

import community.masterforge.registry.ModBlocks;
import community.masterforge.registry.ModDataComponents;
import community.masterforge.registry.ModItems;
import community.masterforge.tool.ToolStacks;
import community.masterforge.MasterForge;
import community.masterforge.smeltery.SearedFurnaceMenu;
import community.masterforge.smeltery.TinkerTankMenu;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

@EventBusSubscriber(modid = MasterForge.MOD_ID, value = Dist.CLIENT)
public final class FoundryClientCheck {
    public static final boolean ENABLED = Boolean.getBoolean("masterforge.foundry.check");
    private static final BlockPos FURNACE = new BlockPos(0, 153, 1);
    private static final BlockPos TANK = new BlockPos(4, 153, 1);
    private static final BlockPos FUEL = FURNACE.west();
    private static final BlockPos CRAFTING = new BlockPos(5, 153, -1);
    private static final BlockPos FAUCET = new BlockPos(5, 153, -3);
    private static volatile boolean prepared;
    private static ServerPlayer testPlayer;
    private static int stage, ticks, enteredBook;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if(!ENABLED) return;
        var client = Minecraft.getInstance();
        var server = client.getSingleplayerServer();
        if(server == null || client.player == null || client.level == null || client.gameMode == null) return;
        if(++ticks > 1200) throw new AssertionError("Foundry client stalled at " + stage);
        switch(stage) {
            case 0 -> {
                if(client.gui.screen() != null) return;
                var id = client.player.getUUID();
                server.execute(() -> prepare(server.getPlayerList().getPlayer(id)));
                stage++;
            }
            case 1 -> {
                if(!prepared || !client.level.getBlockState(FURNACE).is(ModBlocks.SEARED_FURNACE.get())) return;
                if(ticks % 10 == 0) open(client, FURNACE);
                if(client.player.containerMenu instanceof SearedFurnaceMenu) stage++;
            }
            case 2 -> {
                if(!(client.player.containerMenu instanceof SearedFurnaceMenu menu)
                    || menu.capacity() != 12 || menu.getSlot(0).getItem().getCount() != 2) return;
                if(menu.progress(0) <= 0 || menu.progress(0) >= 1000) return;
                grab(client, "foundry-023-batch.png");
                stage++;
            }
            case 3 -> {
                if(!(client.player.containerMenu instanceof SearedFurnaceMenu menu) || menu.progress(0) != 1000) return;
                if(!menu.getSlot(0).getItem().is(Items.IRON_INGOT)) throw new AssertionError("batch finish did not sync");
                client.player.closeContainer();
                stage++;
            }
            case 4 -> {
                if(ticks % 10 == 0) open(client, TANK);
                if(client.player.containerMenu instanceof TinkerTankMenu) stage++;
            }
            case 5 -> {
                if(!(client.player.containerMenu instanceof TinkerTankMenu menu)) return;
                if(menu.capacity() != 144000 || menu.amount(0) != 56000 || menu.amount(1) != 18000) return;
                if(menu.fluid(0) != Fluids.WATER || menu.fluid(1) != Fluids.LAVA) throw new AssertionError("liquid identity lost");
                if(!(client.gui.screen() instanceof TinkerTankScreen tank)) return;
                grab(client, "foundry-023-tank.png");
                var click = new net.minecraft.client.input.MouseButtonEvent((tank.width - 122) / 2 + 64,
                    (tank.height - 130) / 2 + 73, new net.minecraft.client.input.MouseButtonInfo(
                        com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0));
                if(!tank.mouseClicked(click, false)) throw new AssertionError("tank layer click was not handled");
                stage++;
            }
            case 6 -> {
                if(ticks % 20 != 0 || !(client.player.containerMenu instanceof TinkerTankMenu menu)
                    || menu.fluid(0) != Fluids.LAVA || menu.amount(0) != 18000 || menu.amount(1) != 56000) return;
                client.player.closeContainer();
                var id = client.player.getUUID();
                server.execute(() -> {
                    var host = server.getPlayerList().getPlayer(id);
                    host.teleportTo(host.level(), 2.15, 153, 2.5, Set.of(), -90F, 18F, false);
                });
                stage++;
            }
            case 7 -> {
                if(ticks % 20 != 0) return;
                var tank = (community.masterforge.smeltery.TinkerTankEntity)client.level.getBlockEntity(TANK);
                if(tank == null || tank.volume() == null || tank.visibleFluids().size() != 2) return;
                grab(client, "foundry-023-world.png");
                stage++;
            }
            case 8 -> {
                if(ticks % 20 != 0) return;
                var id = client.player.getUUID();
                server.execute(() -> server.getPlayerList().getPlayer(id).getInventory().setItem(8, ModItems.workshopGuide()));
                stage++;
            }
            case 9 -> {
                client.player.getInventory().setSelectedSlot(8);
                if(!net.aquiferic.diversitycore.api.datapack.DatapackCatalog.bookId(client.player.getMainHandItem()).filter(ModItems.WORKSHOP_BOOK::equals).isPresent() || ticks % 10 != 0) return;
                client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
                stage++;
            }
            case 10 -> {
                if(client.gui.screen()==null || !client.gui.screen().getClass().getSimpleName().equals("GuidebookScreen")) return;
                enteredBook = ticks;
                stage++;
            }
            case 11 -> {
                if(ticks - enteredBook < 10) return;
                grab(client, "foundry-023-guide.png");
                stage++;
            }
            case 12 -> {
                checkUpgradeModels(client);
                stage=19;
            }
            case 19 -> {
                if(ticks - enteredBook < 12 || ticks % 20 != 0) return;
                System.out.println("FOUNDRY_CLIENT_CHECK_PASSED: cooking, liquid layers, renderer data, native Core guide");
                client.gui.setScreen(null);
                var id = client.player.getUUID();
                server.execute(() -> {
                    var host = server.getPlayerList().getPlayer(id);
                    var tank = host.level().getCapability(Capabilities.Fluid.BLOCK, TANK, Direction.NORTH);
                    try(var tx = Transaction.openRoot()) {
                        if(tank.extract(0, FluidResource.of(Fluids.LAVA), 18000, tx) != 18000) {
                            throw new AssertionError("could not prepare Mantle container test");
                        }
                        tx.commit();
                    }
                    host.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                    host.teleportTo(host.level(), 4.5, 153, -.5, Set.of(), 0F, 0F, false);
                    host.getInventory().setItem(8, new ItemStack(Items.GLASS_BOTTLE));
                    host.getInventory().setItem(7, ModItems.workshopGuide());
                    var material = community.masterforge.tool.Material.ENDSTONE;
                    var wood = community.masterforge.tool.Material.WOOD;
                    var type = community.masterforge.tool.ToolType.PICKAXE;
                    host.getInventory().setItem(6, ToolStacks.createTool(type.composition(material, wood, wood), type));
                    host.getInventory().setItem(5, new ItemStack(ModItems.EXPANDER_WIDTH.get()));
                    host.getInventory().setItem(4, new ItemStack(ModItems.BLUE_SLIME_CRYSTAL.get(), 16));
                    host.getInventory().setItem(3, new ItemStack(ModItems.PIGIRON_INGOT.get(), 16));
                });
                stage++;
            }
            case 20 -> {
                if(!client.player.getMainHandItem().is(Items.GLASS_BOTTLE) || ticks % 10 != 0) return;
                open(client, TANK);
                stage++;
            }
            case 21 -> {
                if(!net.neoforged.fml.ModList.get().isLoaded("mantle")) {
                    if(!(client.player.containerMenu instanceof TinkerTankMenu menu) || !client.player.getMainHandItem().is(Items.GLASS_BOTTLE)
                        || menu.fluid(1) != Fluids.WATER || menu.amount(1) != 56000) return;
                    System.out.println("NO_MANTLE_CONTAINER_CHECK_PASSED: unhandled bottle opens the stock tank and preserves all water");
                    stage++;
                    return;
                }
                if(!client.player.getMainHandItem().is(Items.POTION)) return;
                var tank = (community.masterforge.smeltery.TinkerTankEntity)client.level.getBlockEntity(TANK);
                if(tank == null || tank.visibleFluids().stream().filter(fluid -> fluid.getFluid() == Fluids.WATER)
                    .mapToInt(net.neoforged.neoforge.fluids.FluidStack::getAmount).sum() != 55500) return;
                System.out.println("NEO_MANTLE_CONTAINER_CHECK_PASSED: glass bottle used Neo Mantle's 500 mB water transfer");
                stage++;
            }
            case 22 -> {
                client.player.closeContainer();
                server.execute(() -> {
                    var level = testPlayer.level();
                    level.setBlockAndUpdate(CRAFTING, ModBlocks.CRAFTING_STATION.get().defaultBlockState());
                    level.setBlockAndUpdate(CRAFTING.south(), Blocks.CHEST.defaultBlockState());
                    ((net.minecraft.world.level.block.entity.ChestBlockEntity)level.getBlockEntity(CRAFTING.south()))
                        .setItem(0, Items.DIAMOND.getDefaultInstance());
                    testPlayer.getInventory().setItem(8, ItemStack.EMPTY);
                });
                stage++;
            }
            case 23 -> {
                if(!client.level.getBlockState(CRAFTING).is(ModBlocks.CRAFTING_STATION.get()) || ticks % 10 != 0) return;
                if(client.player.containerMenu instanceof community.masterforge.station.CraftingStationMenu) {
                    enteredBook = ticks;
                    stage++;
                } else open(client, CRAFTING);
            }
            case 24 -> {
                if(ticks - enteredBook < 10 || !(client.player.containerMenu instanceof community.masterforge.station.CraftingStationMenu menu)) return;
                if(menu.chestSlots() != 27 || !menu.getSlot(46).getItem().is(Items.DIAMOND)) throw new AssertionError("chest data missing on client");
                grab(client, "crafting-station-029.png");
                System.out.println("CRAFTING_STATION_CLIENT_CHECK_PASSED: native screen packet opened a station with its adjacent chest");
                stage++;
            }
            case 25 -> {
                client.player.closeContainer();
                server.execute(() -> {
                    var level = testPlayer.level();
                    for(var floor : BlockPos.betweenClosed(new BlockPos(4, 152, -7), new BlockPos(7, 152, -4))) {
                        level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
                    }
                    testPlayer.teleportTo(level, 5.5, 153, -5.3, Set.of(), 0F, 35F, false);
                    level.setBlockAndUpdate(FAUCET.south(), ModBlocks.SEARED_TANK.get().defaultBlockState());
                    level.setBlockAndUpdate(FAUCET.below(), ModBlocks.CASTING_BASIN.get().defaultBlockState());
                    level.setBlockAndUpdate(FAUCET, ModBlocks.FAUCET.get().defaultBlockState());
                    var tank = level.getCapability(Capabilities.Fluid.BLOCK, FAUCET.south(), Direction.NORTH);
                    var basin = level.getCapability(Capabilities.Item.BLOCK, FAUCET.below(), Direction.UP);
                    try(var tx = Transaction.openRoot()) {
                        if(tank.insert(0, FluidResource.of(Fluids.LAVA), 1000, tx) != 1000
                            || basin.insert(0, ItemResource.of(Items.OAK_PLANKS), 1, tx) != 1) {
                            throw new AssertionError("could not fill the faucet's lavawood fixture");
                        }
                        tx.commit();
                    }
                });
                stage++;
            }
            case 26 -> {
                if(!client.level.getBlockState(FAUCET).is(ModBlocks.FAUCET.get()) || ticks % 10 != 0) return;
                open(client, FAUCET);
                stage++;
            }
            case 27 -> {
                if(!(client.level.getBlockEntity(FAUCET) instanceof community.masterforge.smeltery.FaucetEntity faucet)
                    || !(client.level.getBlockEntity(FAUCET.below()) instanceof community.masterforge.smeltery.CastingEntity basin)
                    || faucet.visibleFluid().isEmpty() || basin.fill(0) < .25F) return;
                if(!faucet.visibleFluid().is(Fluids.LAVA) || basin.fill(0) >= 1F) throw new AssertionError("partial pour not synced");
                grab(client, "faucet-flow-030.png");
                stage++;
            }
            case 28 -> {
                var faucet = (community.masterforge.smeltery.FaucetEntity)client.level.getBlockEntity(FAUCET);
                var tank = (community.masterforge.smeltery.SearedTankEntity)client.level.getBlockEntity(FAUCET.south());
                var basin = (community.masterforge.smeltery.CastingEntity)client.level.getBlockEntity(FAUCET.below());
                if(!faucet.visibleFluid().isEmpty() || basin.visibleRecipeFluid().getAmount() != 250) return;
                if(tank.amount() != 750) return;
                System.out.println("FAUCET_CLIENT_CHECK_PASSED: flowing lava, partial basin height and exact final volume synced");
                client.stop();
                stage++;
            }
            default -> {}
        }
    }

    private static void checkUpgradeModels(Minecraft client) {
        var wood = community.masterforge.tool.Material.WOOD;
        var pickaxe = community.masterforge.tool.ToolType.PICKAXE;
        var tool = ToolStacks.createTool(pickaxe.composition(wood, wood, wood), pickaxe);
        var normal = new net.minecraft.client.renderer.item.ItemStackRenderState();
        var enhanced = new net.minecraft.client.renderer.item.ItemStackRenderState();
        var broken = new net.minecraft.client.renderer.item.ItemStackRenderState();
        var resolver = client.getItemModelResolver();
        var fixed = net.minecraft.world.item.ItemDisplayContext.FIXED;
        resolver.updateForLiving(normal, tool, fixed, client.player);
        var upgraded = tool.copy();
        var modifiers = new community.masterforge.tool.ToolModifiers(java.util.Map.of(
            community.masterforge.tool.ToolModifiers.Upgrade.HASTE, 1));
        upgraded.set(ModDataComponents.MODIFIERS.get(), modifiers);
        resolver.updateForLiving(enhanced, upgraded, fixed, client.player);
        upgraded.set(ModDataComponents.BROKEN.get(), true);
        resolver.updateForLiving(broken, upgraded, fixed, client.player);
        if(normal.isEmpty() || enhanced.isEmpty() || broken.isEmpty()
            || enhanced.getModelBoundingBox().getZsize() <= normal.getModelBoundingBox().getZsize()
            || broken.getModelBoundingBox().equals(enhanced.getModelBoundingBox())) {
            throw new AssertionError("appearance did not switch among regular, upgraded, and broken tools");
        }
        System.out.println("TOOL_ART_CHECK_PASSED: item model resolved regular, upgraded and broken pickaxes");
    }

    private static void prepare(ServerPlayer player) {
        var level = player.level();
        var command = level.getServer().createCommandSourceStack().withSuppressedOutput();
        level.getServer().getCommands().performPrefixedCommand(command, "time set noon");
        level.getServer().getCommands().performPrefixedCommand(command, "weather clear");
        for(var pos : BlockPos.betweenClosed(new BlockPos(-4, 152, -3), new BlockPos(6, 152, 4))) {
            level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        }
        for(var pos : BlockPos.betweenClosed(new BlockPos(-4, 153, -3), new BlockPos(6, 156, 4))) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
        var brick = ModBlocks.SEARED_BRICKS.get().defaultBlockState();
        for(var panel : java.util.List.of(FURNACE, TANK)) {
            var center = panel.south();
            for(var pos : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
                if(!pos.equals(center)) level.setBlockAndUpdate(pos, brick);
            }
        }
        level.setBlockAndUpdate(FURNACE, ModBlocks.SEARED_FURNACE.get().defaultBlockState());
        level.setBlockAndUpdate(FUEL, ModBlocks.SEARED_TANK.get().defaultBlockState());
        level.setBlockAndUpdate(TANK, ModBlocks.TINKER_TANK.get().defaultBlockState());
        var chamber = TANK.south();
        for(var roof : BlockPos.betweenClosed(chamber.offset(-1, 2, -1), chamber.offset(1, 2, 1))) {
            level.setBlockAndUpdate(roof, brick);
        }
        level.setBlockAndUpdate(chamber.above(), Blocks.AIR.defaultBlockState());
        var glass = ModBlocks.SEARED_GLASS.get();
        var window = chamber.west();
        level.setBlockAndUpdate(window, glass.defaultBlockState()
            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.UP, true));
        level.setBlockAndUpdate(window.above(), glass.defaultBlockState()
            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOWN, true));
        level.setBlockAndUpdate(TANK.north(), ModBlocks.FLUID_CHANNEL.get().defaultBlockState().setValue(
            net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        var fuel = level.getCapability(Capabilities.Fluid.BLOCK, FUEL, Direction.NORTH);
        try(var tx = Transaction.openRoot()) {
            fuel.insert(0, FluidResource.of(Fluids.LAVA), 3000, tx);
            tx.commit();
        }
        player.getInventory().setSelectedSlot(8);
        player.getInventory().setItem(8, ItemStack.EMPTY);
        player.teleportTo(level, 1.5, 153, -.5, Set.of(), 0F, 0F, false);
        testPlayer = player;
    }

    @SubscribeEvent
    public static void seed(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if(!ENABLED || prepared || testPlayer == null) return;
        var level = testPlayer.level();
        var furnace = level.getCapability(Capabilities.Item.BLOCK, FURNACE, Direction.NORTH);
        var tank = level.getCapability(Capabilities.Fluid.BLOCK, TANK, Direction.NORTH);
        if(furnace == null || furnace.size() == 0 || tank == null
            || tank.getCapacityAsInt(0, FluidResource.of(Fluids.WATER)) == 0) return;
        try(var tx = Transaction.openRoot()) {
            if(furnace.insert(0, ItemResource.of(Items.RAW_IRON), 2, tx) != 2) throw new AssertionError("iron insert");
            if(tank.insert(0, FluidResource.of(Fluids.WATER), 56000, tx) != 56000) throw new AssertionError("water insert");
            if(tank.insert(1, FluidResource.of(Fluids.LAVA), 18000, tx) != 18000) throw new AssertionError("lava insert");
            tx.commit();
        }
        prepared = true;
    }

    private static void open(Minecraft client, BlockPos pos) {
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0, -.5), Direction.NORTH, pos, false));
    }

    private static void grab(Minecraft client, String file) {
        Screenshot.grab(client.gameDirectory, file, client.gameRenderer.mainRenderTarget(), 1,
            result -> System.out.println(result.getString()));
    }
}
