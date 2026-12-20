package community.masterforge.station;

import community.masterforge.MasterForge;
import community.masterforge.parts.PartStorageEntity;
import community.masterforge.parts.PartStorageMenu;
import community.masterforge.parts.PartTableMenu;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class StationTabs {
    public static final int FIRST_BUTTON = 100;
    public static final int TOOL_STATION = 2;
    public static final int TOOL_FORGE = 5;
    public static final int CRAFTING_STATION = 6;
    private StationTabs() {}

    public static MenuProvider menu(Player player, MenuConstructor factory, Component title) {
        var current = player.containerMenu;
        if(current instanceof PartTableMenu || current instanceof PartStorageMenu
                || current instanceof ToolStationMenu || current instanceof CraftingStationMenu) {
            return new LinkedMenu(factory, title);
        }
        return factory instanceof MenuProvider provider ? provider : new SimpleMenuProvider(factory, title);
    }

    private record LinkedMenu(MenuConstructor factory, Component title) implements MenuProvider {
        @Override public Component getDisplayName() { return title; }

        @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
            return factory.createMenu(id, inventory, player);
        }

        // 让服务端正常清理旧容器，客户端直接换页，避免短暂回到游戏视角导致鼠标居中。
        @Override public boolean shouldTriggerClientSideContainerClosingOnOpen() { return false; }
    }

    public static List<Block> blocks() {
        return List.of(MasterForge.STENCIL_TABLE.get(), MasterForge.PART_BUILDER.get(), MasterForge.TOOL_STATION.get(),
            MasterForge.PATTERN_CHEST.get(), MasterForge.PART_CHEST.get(), MasterForge.TOOL_FORGE.get(), MasterForge.CRAFTING_STATION.get());
    }

    public static int mask(ContainerLevelAccess access) {
        return access.evaluate((level, origin) -> {
            int mask = 0;
            var found = find(level, origin);
            for(int i = 0; i < found.length; i++) if(found[i] != null) mask |= 1 << i;
            return mask;
        }, 0);
    }

    public static boolean open(ContainerLevelAccess access, Player player, int tab) {
        if(tab < 0 || tab >= blocks().size() || player.level().isClientSide()) return false;
        return access.evaluate((level, origin) -> {
            BlockPos target = find(level, origin)[tab];
            if(target == null || target.equals(origin) || !player.isWithinBlockInteractionRange(target, 4)) return false;
            // 在替换旧菜单前检查锁，否则新菜单创建失败时客户端会停留在已失效的旧菜单。
            if(level.getBlockEntity(target) instanceof PartStorageEntity storage && !storage.canOpen(player)) {
                BaseContainerBlockEntity.sendChestLockedNotifications(Vec3.atCenterOf(target), player, storage.getDisplayName());
                return false;
            }
            level.getBlockState(target).useWithoutItem(level, player,
                new BlockHitResult(Vec3.atCenterOf(target), Direction.UP, target, false));
            // The clicked menu has been replaced; there is nothing to broadcast from it.
            return true;
        }, false);
    }

    private static BlockPos[] find(Level level, BlockPos origin) {
        var blocks = blocks();
        var result = new BlockPos[blocks.size()];
        var visited = new HashSet<BlockPos>();
        var queue = new ArrayDeque<BlockPos>();
        visited.add(origin);
        queue.add(origin);
        while(!queue.isEmpty()) {
            BlockPos pos = queue.removeFirst();
            int index = blocks.indexOf(level.getBlockState(pos).getBlock());
            if(index < 0) continue;
            if(result[index] == null) result[index] = pos;
            for(Direction direction : Direction.Plane.HORIZONTAL) {
                var next = pos.relative(direction);
                if(next.distManhattan(origin) <= 4 && level.hasChunkAt(next) && visited.add(next)) queue.add(next);
            }
        }
        return result;
    }
}
