package community.masterforge.station;

import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class StationTabCheck {
    public static void run(GameTestHelper helper) {
        var connection = new Connection(PacketFlow.SERVERBOUND);
        var channel = new EmbeddedChannel(connection);
        try {
            verify(helper, connection);
        } finally {
            channel.finishAndReleaseAll();
        }
    }

    private static void verify(GameTestHelper helper, Connection connection) {
        var level = helper.getLevel();
        var player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        // 只记录关闭包，不建立真实连接。切换页面时客户端收到此包就会重新抓取鼠标。
        var listener = new ServerGamePacketListenerImpl(level.getServer(), connection,
                player, CommonListenerCookie.createInitial(player.getGameProfile(), false)) {
            int closes;
            @Override public void send(Packet<?> packet) {
                if(packet instanceof ClientboundContainerClosePacket) closes++;
            }
        };
        var blocks = StationTabs.blocks();
        var start = helper.absolutePos(new BlockPos(3, 1, 3));
        for(int i = 0; i < blocks.size(); i++) {
            level.setBlock(start.offset(i % 3, 0, i / 3), blocks.get(i).defaultBlockState(), 2);
        }
        player.setPos(Vec3.atCenterOf(start.offset(1, 1, 1)));
        level.getBlockState(start).useWithoutItem(level, player,
            new BlockHitResult(Vec3.atCenterOf(start), Direction.UP, start, false));
        helper.assertTrue(player.containerMenu != player.inventoryMenu, "First station opens");
        player.containerMenu.setCarried(new ItemStack(Items.EMERALD, 3));
        for(int i = 1; i <= blocks.size(); i++) {
            var old = player.containerMenu;
            int tab = i % blocks.size();
            helper.assertTrue(old.clickMenuButton(player, StationTabs.FIRST_BUTTON + tab)
                && player.containerMenu != old && player.containerMenu != player.inventoryMenu, "Switch to tab " + tab);
            helper.assertValueEqual(listener.closes, 0, "No intermediate close on tab " + tab);
        }
        helper.assertValueEqual(player.getInventory().countItem(Items.EMERALD), 3, "Return carried stack once");
        player.closeContainer();
        WorkshopRegression.run(helper, player);
        community.masterforge.tool.VeinCheck.run(helper, player);
        helper.assertValueEqual(listener.closes, 1, "Normal close still sends a close packet");
    }
}
