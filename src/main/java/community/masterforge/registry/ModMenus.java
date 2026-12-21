package community.masterforge.registry;

import community.masterforge.MasterForge;
import community.masterforge.gadget.WoodenHopperMenu;
import community.masterforge.parts.PartStorageMenu;
import community.masterforge.parts.PartTableMenu;
import community.masterforge.smeltery.SearedFurnaceMenu;
import community.masterforge.smeltery.SmelteryMenu;
import community.masterforge.smeltery.TinkerTankMenu;
import community.masterforge.station.CraftingStationMenu;
import community.masterforge.station.ToolStationMenu;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    private ModMenus() {}

    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MasterForge.MOD_ID);
    public static final Supplier<MenuType<CraftingStationMenu>> CRAFTING_STATION_MENU =
        MENUS.register("crafting_station", () -> IMenuTypeExtension.create(
            CraftingStationMenu::new));
    public static final Supplier<MenuType<ToolStationMenu>> TOOL_STATION_MENU = MENUS.register("tool_station",
        () -> new MenuType<>(ToolStationMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<ToolStationMenu>> TOOL_FORGE_MENU = MENUS.register("tool_forge",
        () -> new MenuType<>((id, inventory) -> new ToolStationMenu(id, inventory,
            ContainerLevelAccess.NULL, true), FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<ToolStationMenu>> ARMOR_FORGE_MENU = MENUS.register("armor_forge",
        () -> new MenuType<>((id, inventory) -> new ToolStationMenu(id, inventory,
            ContainerLevelAccess.NULL, false, true), FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<PartTableMenu>> STENCIL_MENU = MENUS.register("stencil_table",
        () -> new MenuType<>((id, inv) -> new PartTableMenu(id, inv, ContainerLevelAccess.NULL, true), FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<PartTableMenu>> PART_BUILDER_MENU = MENUS.register("part_builder",
        () -> new MenuType<>((id, inv) -> new PartTableMenu(id, inv, ContainerLevelAccess.NULL, false), FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<PartStorageMenu>> PATTERN_CHEST_MENU = MENUS.register("pattern_chest",
        () -> new MenuType<>((id, inv) -> new PartStorageMenu(id, inv, new SimpleContainer(27), true), FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<PartStorageMenu>> PART_CHEST_MENU = MENUS.register("part_chest",
        () -> new MenuType<>((id, inv) -> new PartStorageMenu(id, inv, new SimpleContainer(27), false), FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<TinkerTankMenu>> TINKER_TANK_MENU =
        MENUS.register("tinker_tank", () -> new MenuType<>(TinkerTankMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<SearedFurnaceMenu>> SEARED_FURNACE_MENU =
        MENUS.register("seared_furnace", () -> new MenuType<>(SearedFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<SmelteryMenu>> SMELTERY_MENU = MENUS.register("smeltery",
        () -> new MenuType<>(SmelteryMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<WoodenHopperMenu>> WOODEN_HOPPER_MENU =
        MENUS.register("wooden_hopper", () -> new MenuType<>(WoodenHopperMenu::new, FeatureFlags.DEFAULT_FLAGS));
}
