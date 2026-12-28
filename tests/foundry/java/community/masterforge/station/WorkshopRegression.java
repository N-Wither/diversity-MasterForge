package community.masterforge.station;

import community.masterforge.registry.ModBlocks;
import community.masterforge.registry.ModItems;
import community.masterforge.tool.Material;
import community.masterforge.tool.ToolComposition;
import community.masterforge.tool.ToolStacks;
import community.masterforge.tool.ToolType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.TagValueInput;

public final class WorkshopRegression {
    static void run(GameTestHelper helper, ServerPlayer player) {
        var registry = helper.getLevel().registryAccess();
        for(int missing = 0; missing < 3; missing++) {
            var station = new CraftingStationEntity(BlockPos.ZERO, ModBlocks.CRAFTING_STATION.get().defaultBlockState());
            var items = java.util.List.of(Items.STONE, Items.GOLD_INGOT, Items.DIAMOND);
            for(int i = 0; i < 3; i++) station.grid.setItem(i * 4, new ItemStack(items.get(i), i + 1));
            var saved = station.saveWithoutMetadata(registry);
            if (missing == 0) {
                var legacy = new net.minecraft.nbt.CompoundTag();
                legacy.store("grid", ItemStack.OPTIONAL_CODEC.listOf(),
                    registry.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), station.grid.getItems());
                var migrated = new CraftingStationEntity(BlockPos.ZERO, station.getBlockState());
                migrated.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registry, legacy));
                for(int slot = 0; slot < 9; slot++)
                    helper.assertTrue(ItemStack.matches(station.grid.getItem(slot), migrated.grid.getItem(slot)),
                        "Legacy grid changed at slot " + slot);
            }
            saved.getListOrEmpty("items").getCompoundOrEmpty(missing).remove("stack");
            station.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registry, saved));
            var second = new CraftingStationEntity(BlockPos.ZERO, station.getBlockState());
            second.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registry, station.saveWithoutMetadata(registry)));
            for(int i = 0; i < 9; i++) {
                var stack = second.grid.getItem(i);
                helper.assertTrue(i % 4 != 0 || i / 4 == missing ? stack.isEmpty()
                    : stack.is(items.get(i / 4)) && stack.getCount() == i / 4 + 1, "Ingredient changed at slot " + i);
            }
        }

        var inventory = player.getInventory();
        var menu = new ToolStationMenu(63, inventory);
        menu.getSlot(0).set(new ItemStack(ModItems.MOMS_SPAGHETTI.get()));
        menu.getSlot(1).set(new ItemStack(Items.BEETROOT_SOUP));
        for(int i = 0; i < 36; i++) inventory.setItem(i, new ItemStack(Items.DIRT, 64));
        helper.assertTrue(menu.quickMoveStack(player, menu.inputCount()).isEmpty()
            && menu.getSlot(1).getItem().is(Items.BEETROOT_SOUP), "Full inventory consumed an input");
        inventory.clearContent();
        var output = menu.quickMoveStack(player, menu.inputCount());
        helper.assertTrue(output.is(ModItems.MOMS_SPAGHETTI.get()) && inventory.countItem(Items.BOWL) == 1
            && inventory.countItem(ModItems.MOMS_SPAGHETTI.get()) == 1 && menu.getSlot(1).getItem().isEmpty()
            && menu.quickMoveStack(player, menu.inputCount()).isEmpty(), "Wrong quick-move remainder");

        menu.getSlot(0).set(new ItemStack(ModItems.MOMS_SPAGHETTI.get()));
        menu.getSlot(1).set(new ItemStack(Items.BEETROOT_SOUP));
        var result = menu.getSlot(menu.inputCount());
        var taken = result.remove(1);
        result.onTake(player, taken);
        helper.assertTrue(taken.is(ModItems.MOMS_SPAGHETTI.get()) && inventory.countItem(Items.BOWL) == 2
            && menu.getSlot(1).getItem().isEmpty() && result.getItem().isEmpty(), "Wrong ordinary-click remainder");

        for(var handle : java.util.List.of(Material.STONE, Material.WOOD)) {
            var pick = ToolStacks.createTool(new ToolComposition(Material.STONE, handle, Material.STONE), ToolType.PICKAXE);
            helper.assertValueEqual(pick.getMaxDamage(), handle == Material.STONE ? 465 : 520, "Guide durability");
            pick.set(DataComponents.CUSTOM_NAME, Component.literal("Workshop"));
            var ops = registry.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
            var encoded = ItemStack.CODEC.encodeStart(ops, pick).getOrThrow();
            helper.assertTrue(ItemStack.isSameItemSameComponents(pick, ItemStack.CODEC.parse(ops, encoded).getOrThrow()),
                "Equipped tool lost data on reload");
        }
    }
}
