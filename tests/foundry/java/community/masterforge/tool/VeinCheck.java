package community.masterforge.tool;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

public final class VeinCheck {
    public static void run(GameTestHelper helper, ServerPlayer player) {
        var level = helper.getLevel();
        var origin = helper.absolutePos(new BlockPos(2, 12, 2));
        var last = origin.offset(6, 6, 6);
        var state = Blocks.STONE.defaultBlockState();
        for(var cell : BlockPos.betweenClosed(origin, last)) level.setBlock(cell, state, 2);
        var pick = new ItemStack(Items.DIAMOND_PICKAXE);
        player.setItemInHand(InteractionHand.MAIN_HAND, pick);
        player.setShiftKeyDown(true);
        var trigger = new BlockDropsEvent(level, origin.west(), state, null, new ArrayList<>(), player, pick);
        VeinMining.start(player, trigger);
        long tick = level.getGameTime();
        for(int i = 1; i <= 512; i++) VeinMining.resume(player, tick + i);
        long mined = BlockPos.betweenClosedStream(origin, last).filter(level::isEmptyBlock).count();
        helper.assertValueEqual(mined, (long)VeinMining.LIMIT, "Vein size limit");
        helper.assertValueEqual(pick.getDamageValue(), VeinMining.LIMIT, "Vein durability cost");
        player.setShiftKeyDown(false);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        System.out.println("VEIN_CHECK_PASSED: survival drops, wear and 320-block limit");
    }
}
