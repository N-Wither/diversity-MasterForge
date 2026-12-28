package community.masterforge.smeltery;

import community.masterforge.registry.ModFluids.Metal;
import community.masterforge.registry.ModDataComponents;
import community.masterforge.tool.Material;
import community.masterforge.tool.ModularTool;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import community.masterforge.tool.ToolComposition;
import community.masterforge.tool.ToolStacks;
import community.masterforge.tool.ToolType;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class CapacitorCheck {
    private CapacitorCheck() {}

    private static void checkPartName(Material material, community.masterforge.tool.ToolPartItem.Kind kind,
                                      String trait, int rank) {
        var part = community.masterforge.registry.ModParts.part(material, kind);
        var lines = new java.util.ArrayList<net.minecraft.network.chat.Component>();
        part.getItem().appendHoverText(part, net.minecraft.world.item.Item.TooltipContext.EMPTY,
            net.minecraft.world.item.component.TooltipDisplay.DEFAULT, lines::add, net.minecraft.world.item.TooltipFlag.NORMAL);
        var expected = Component.translatable("trait.masterforge." + trait + ".name");
        if (rank > 1) expected.append(" ").append(Component.translatable("enchantment.level." + rank));
        if (lines.size() != 1 || !lines.getFirst().getString().equals(expected.getString()))
            throw new AssertionError("Expected only " + expected + " on " + kind + ", got " + lines);
    }

    private static void checkTooltip(ItemStack stack, int rank) {
        var expected = Component.translatable("trait.masterforge.energy_capacity.name");
        if (rank > 1) expected.append(" ").append(Component.translatable("enchantment.level." + rank));
        try {
            for (boolean shift : new boolean[]{false, true}) {
                ModularTool.setTooltipDetails(() -> shift);
                for (var flag : new TooltipFlag[]{TooltipFlag.NORMAL, TooltipFlag.ADVANCED}) {
                    var lines = new java.util.ArrayList<Component>();
                    stack.getItem().appendHoverText(stack, Item.TooltipContext.EMPTY, TooltipDisplay.DEFAULT, lines::add, flag);
                    long matches = lines.stream().filter(line -> line.getString().equals(expected.getString())).count();
                    if (matches != (shift ? 0 : 1))
                        throw new AssertionError("Unexpected trait display for shift=" + shift + ", flag=" + flag + ": " + lines);
                }
            }
        } finally {
            ModularTool.setTooltipDetails(() -> false);
        }
    }

    public static void run(ServerLevel level) {
        var fixture = community.masterforge.tool.PackMaterial.find(level.registryAccess(),
            net.minecraft.world.item.Items.GRANITE.getDefaultInstance()).orElseThrow();
        var scoped = Material.fromPack(fixture.key().identifier(), fixture.value());
        if (community.masterforge.tool.PackTrait.energyLevel(new ToolComposition(scoped, Material.WOOD, Material.STONE), ToolType.PICKAXE) != 0
            || community.masterforge.tool.PackTrait.energyLevel(new ToolComposition(Material.IRON, scoped, Material.STONE), ToolType.PICKAXE) != 2)
            throw new AssertionError("Trait slot or level not respected");
        var material = Metal.ENERGIZED_ELECTRUM.toolMaterial(level.registryAccess());
        if (material == null) throw new AssertionError("Missing energized electrum material");
        checkPartName(material, community.masterforge.tool.ToolPartItem.Kind.HEAD, "energy_capacity", 2);
        checkPartName(Material.IRON, community.masterforge.tool.ToolPartItem.Kind.HEAD, "magnetic", 2);
        checkPartName(Material.IRON, community.masterforge.tool.ToolPartItem.Kind.LARGE_PLATE, "magnetic", 1);
        checkPartName(scoped, community.masterforge.tool.ToolPartItem.Kind.HANDLE, "energy_capacity", 2);
        var stack = ToolStacks.createTool(new ToolComposition(material, Material.WOOD, Material.STONE), ToolType.PICKAXE);
        var pair = ToolStacks.createTool(new ToolComposition(material, material, Material.STONE), ToolType.PICKAXE);
        var pan = ToolStacks.createTool(ToolType.FRY_PAN.composition(material, material, material), ToolType.FRY_PAN);
        var hammer = ToolStacks.createTool(ToolType.HAMMER.composition(material, material, material), ToolType.HAMMER);
        // The primary part contributes two levels, each additional capacitor one.
        int headCapacity = 2 * 10_000;
        if (ItemAccess.forStack(pair).getCapability(Capabilities.Energy.ITEM).getCapacityAsLong() != headCapacity + 10_000
            || ItemAccess.forStack(pan).getCapability(Capabilities.Energy.ITEM).getCapacityAsLong() != headCapacity + 10_000
            || ItemAccess.forStack(hammer).getCapability(Capabilities.Energy.ITEM).getCapacityAsLong() != headCapacity + 30_000)
            throw new AssertionError("Incorrect physical capacitor count");
        checkTooltip(stack, 2);
        checkTooltip(pair, 3);
        pair.set(ModDataComponents.CAPACITOR_ENERGY.get(), headCapacity + 8_000);
        ToolStacks.applyComposition(pair, new ToolComposition(material, Material.WOOD, Material.STONE));
        if (pair.getOrDefault(ModDataComponents.CAPACITOR_ENERGY.get(), 0) != headCapacity)
            throw new AssertionError("Removing a capacitor must clamp stored energy");
        if (!pair.isBarVisible() || pair.getBarWidth() != 13 || pair.getBarColor() != 0xFF3030)
            throw new AssertionError("Full charge should show a red bar on an undamaged tool");
        pair.setDamageValue(pair.getMaxDamage() / 2);
        pair.set(ModDataComponents.CAPACITOR_ENERGY.get(), 50);
        if (pair.getBarWidth() != 1 || pair.getBarColor() != 0xFF3030)
            throw new AssertionError("50 FE should still show the energy bar");
        pair.set(ModDataComponents.CAPACITOR_ENERGY.get(), 49);
        stack.setDamageValue(pair.getDamageValue());
        if (!pair.isBarVisible() || pair.getBarWidth() != stack.getBarWidth() || pair.getBarColor() != stack.getBarColor()
                || pair.getBarWidth() < 6 || pair.getBarColor() == 0xFF3030)
            throw new AssertionError("49 FE should show durability");
        pair.setDamageValue(0);
        if (pair.isBarVisible() || pair.getOrDefault(ModDataComponents.CAPACITOR_ENERGY.get(), 0) != 49)
            throw new AssertionError("Residual charge must be retained without showing a bar on pristine tools");
        stack.setDamageValue(0);
        if (stack.isBarVisible()) throw new AssertionError("Uncharged pristine tool should hide the bar");
        var tab = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getValue(
            net.minecraft.resources.Identifier.parse("masterforge:main"));
        tab.buildContents(new net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters(
            level.enabledFeatures(), true, level.registryAccess()));
        var displayed = tab.getDisplayItems();
        if (displayed.stream().noneMatch(item -> item.is(stack.getItem())
                && item.get(ModDataComponents.COMPOSITION.get()).head().equals(material))
            || displayed.stream().noneMatch(item -> material.equals(item.get(ModDataComponents.PACK_PART_MATERIAL.get()))))
            throw new AssertionError("Missing energized electrum tools or parts in creative tab");
        var access = ItemAccess.forStack(stack);
        var handler = access.getCapability(Capabilities.Energy.ITEM);
        if (handler == null || handler.getCapacityAsLong() != headCapacity) throw new AssertionError("Missing capacitor");
        try (var tx = Transaction.openRoot()) {
            if (handler.insert(headCapacity + 2_000, tx) != headCapacity) throw new AssertionError("Capacity exceeded");
        }
        if (handler.getAmountAsLong() != 0) throw new AssertionError("Aborted charge persisted");
        try (var tx = Transaction.openRoot()) {
            if (handler.insert(125, tx) != 125) throw new AssertionError("Charge failed");
            tx.commit();
        }
        var charged = access.getResource().toStack();
        var tool = ToolStacks.toolItem(ToolType.PICKAXE);
        if (tool.damageItem(charged, 1, null, ignored -> {}) != 0
                || tool.damageItem(charged, 3, null, ignored -> {}) != 2
                || charged.getOrDefault(ModDataComponents.CAPACITOR_ENERGY.get(), 0) != 25)
            throw new AssertionError("Incorrect energy payment or durability fallback");
        ToolStacks.applyComposition(charged, new ToolComposition(Material.IRON, Material.WOOD, Material.STONE));
        if (charged.has(ModDataComponents.CAPACITOR_ENERGY.get())) throw new AssertionError("Orphaned charge");
        System.out.println("CAPACITOR_CHECK_PASSED");
    }
}
