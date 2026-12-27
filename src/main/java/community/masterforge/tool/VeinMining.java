package community.masterforge.tool;

import community.masterforge.MasterForge;
import community.masterforge.registry.ModDataComponents;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Small veins finish inline. Expensive drop callbacks yield between blocks, never mid-break. */
@EventBusSubscriber(modid = MasterForge.MOD_ID)
final class VeinMining {
    static final int LIMIT = 320;
    private static final long SLICE_NANOS = 2_000_000;
    private static final Direction[] SIDES = Direction.values();
    private static final Map<ServerPlayer, VeinMining> JOBS = new WeakHashMap<>();

    private final ServerLevel level;
    private record Seed(BlockPos pos, Block block) {}
    private final ArrayDeque<Seed> pending = new ArrayDeque<>();
    private Block block;
    private final ItemStack tool;
    private final ArrayDeque<BlockPos> frontier = new ArrayDeque<>();
    private final LongOpenHashSet seen = new LongOpenHashSet();
    private int remaining;
    private long lastTick = Long.MIN_VALUE;
    private boolean breaking;

    private VeinMining(ServerPlayer player, BlockPos origin, Block block) {
        this.level = player.level();
        this.tool = player.getMainHandItem();
        begin(origin, block);
    }

    private void begin(BlockPos origin, Block target) {
        block = target;
        remaining = LIMIT;
        frontier.clear();
        seen.clear();
        seen.add(origin.asLong());
        expand(origin);
    }

    private void expand(BlockPos pos) {
        for(var side : SIDES) {
            var next = pos.relative(side);
            if(seen.add(next.asLong())) frontier.addLast(next);
        }
    }

    static void start(LivingEntity owner, BlockDropsEvent event) {
        if(!(owner instanceof ServerPlayer player) || !player.isShiftKeyDown() || player.isCreative()) return;
        var existing = JOBS.get(player);
        if(existing != null && existing.breaking) return;
        var held = player.getMainHandItem();
        if(held != event.getTool() && !held.is(event.getTool().getItem())) return;
        if(existing != null && existing.valid(player)) {
            existing.pending.addLast(new Seed(event.getPos().immutable(), event.getState().getBlock()));
        } else {
            JOBS.put(player, new VeinMining(player, event.getPos(), event.getState().getBlock()));
        }
        resume(player, player.level().getGameTime());
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if(event.getEntity() instanceof ServerPlayer player) resume(player, player.level().getGameTime());
    }

    @SubscribeEvent
    public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if(event.getEntity() instanceof ServerPlayer player) JOBS.remove(player);
    }

    static void resume(ServerPlayer player, long tick) {
        var job = JOBS.get(player);
        if(job == null || job.lastTick == tick) return;
        job.lastTick = tick;
        job.advance(player);
    }

    private boolean valid(ServerPlayer player) {
        return player.level() == level && player.isAlive() && !player.isSpectator() && !player.isCreative()
            && player.getMainHandItem() == tool && !tool.getOrDefault(ModDataComponents.BROKEN.get(), false);
    }

    private void advance(ServerPlayer player) {
        long start = System.nanoTime();
        breaking = true;
        try {
            while(valid(player)) {
                if(remaining == 0 || frontier.isEmpty()) {
                    var next = pending.pollFirst();
                    if(next == null) break;
                    begin(next.pos, next.block);
                }
                var pos = frontier.removeFirst();
                if(breakMatching(player, pos)) {
                    remaining--;
                    if(remaining > 0) expand(pos);
                }
                if(System.nanoTime() - start >= SLICE_NANOS) break;
            }
        } finally {
            breaking = false;
            if(!valid(player) || (pending.isEmpty() && (remaining == 0 || frontier.isEmpty()))) JOBS.remove(player);
        }
    }

    private boolean breakMatching(ServerPlayer player, BlockPos pos) {
        if(!level.isLoaded(pos)) return false;
        var state = level.getBlockState(pos);
        return state.is(block) && level.mayInteract(player, pos) && state.canHarvestBlock(level, pos, player)
            && state.getDestroySpeed(level, pos) >= 0 && player.gameMode.destroyBlock(pos)
            && !level.getBlockState(pos).is(block);
    }
}
