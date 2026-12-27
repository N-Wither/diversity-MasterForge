package community.masterforge.smeltery;

import community.masterforge.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public record FurnaceStructure(BlockPos center, BlockPos controller, List<BlockPos> tanks, List<BlockPos> drains, int height, int width, int depth) {
    public static final int MAX_HEIGHT = 256;
    static final int MAX_WIDTH = 60;
    private static final int DIAGNOSTIC_WIDTH = 7;
    public enum Problem { FLOOR, INTERIOR, WALL, FACING, CONTROLLER, DUPLICATE_CONTROLLER, TANK, DUPLICATE_TANK }
    public record Check(FurnaceStructure structure, Problem problem, BlockPos position, int errors) {}

    public BlockPos tank() { return tanks.getFirst(); }

    public static FurnaceStructure find(Level level, BlockPos port) { return inspect(level, port).structure(); }

    public static Check inspect(Level level, BlockPos port) {
        var state = level.getBlockState(port);
        var fallback = new Check(null, Problem.FLOOR, port.below(), Integer.MAX_VALUE);
        if(!state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) return fallback;
        boolean isController = state.is(ModBlocks.SMELTERY_CONTROLLER.get());
        if(!isController && !SearedTankEntity.isTank(state) && !state.is(ModBlocks.SMELTERY_DRAIN.get())) return fallback;
        Direction inward = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite();
        if(isController) {
            var quick = inspectFromController(level, port, inward);
            if(quick != null && quick.structure() != null && quick.structure().controller().equals(port)) return quick;
        }
        return diagnose(level, port, isController, inward, fallback);
    }

    private static Check inspectFromController(Level level, BlockPos port, Direction inward) {
        var first = port.relative(inward);
        int down = 0;
        while (down < MAX_HEIGHT && level.isLoaded(first.below(down + 1))
            && level.isEmptyBlock(first.below(down + 1))) down++;
        var base = first.below(down);
        var left = inward.getCounterClockWise();
        var right = inward.getClockWise();
        if (brick(level, base.below())) {
            int sideBefore = airRun(level, base, left);
            int sideAfter = airRun(level, base, right);
            int forward = airRun(level, base, inward);
            int span = 1 + sideBefore + sideAfter;
            if (span <= MAX_WIDTH && forward < MAX_WIDTH) {
                var a = base.relative(left, sideBefore);
                var b = base.relative(right, sideAfter).relative(inward, forward);
                int minX = Math.min(a.getX(), b.getX()), minZ = Math.min(a.getZ(), b.getZ());
                var quick = validate(level, new BlockPos(minX, base.getY(), minZ),
                    1 + Math.abs(a.getX() - b.getX()), 1 + Math.abs(a.getZ() - b.getZ()), down + 1);
                return quick;
            }
        }
        return null;
    }

    private static Check diagnose(Level level, BlockPos port, boolean isController, Direction inward, Check fallback) {
        Check best = fallback;
        for(Direction facing : isController ? new Direction[]{inward, inward.getOpposite()} : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            Direction side = facing.getClockWise();
            for(int drop = 0; drop < MAX_HEIGHT; drop++) {
                for(int offset = 0; offset < DIAGNOSTIC_WIDTH; offset++) {
                    BlockPos corner = port.below(drop).relative(facing).relative(side, -offset);
                    if(!brick(level, corner.below())) continue;
                    for(int width = DIAGNOSTIC_WIDTH; width > offset; width--) {
                        for(int depth = DIAGNOSTIC_WIDTH; depth >= 1; depth--) {
                            BlockPos far = corner.relative(side, width - 1).relative(facing, depth - 1);
                            int minX = Math.min(corner.getX(), far.getX()), minZ = Math.min(corner.getZ(), far.getZ());
                            int sizeX = Math.abs(corner.getX() - far.getX()) + 1, sizeZ = Math.abs(corner.getZ() - far.getZ()) + 1;
                            var check = validate(level, new BlockPos(minX, corner.getY(), minZ), sizeX, sizeZ, drop + 1);
                            if(check.structure() != null && (!isController || facing == inward)) return check;
                            if(check.problem() != null && check.errors() < best.errors()) best = check;
                        }
                    }
                }
            }
        }
        return best;
    }

    private static int airRun(Level level, BlockPos origin, Direction direction) {
        for (int i = 1; i <= MAX_WIDTH; i++) {
            var next = origin.relative(direction, i);
            if (!level.isLoaded(next) || !level.isEmptyBlock(next)) return i - 1;
        }
        return MAX_WIDTH;
    }

    private static boolean brick(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(SearedMasonry.FULL_BLOCKS);
    }

    static boolean chunksLoaded(Level level, BlockPos origin, int width, int depth) {
        for (int cx = (origin.getX() - 1) >> 4; cx <= (origin.getX() + width) >> 4; cx++) {
            for (int cz = (origin.getZ() - 1) >> 4; cz <= (origin.getZ() + depth) >> 4; cz++) {
                if (!level.isLoaded(new BlockPos(cx << 4, origin.getY(), cz << 4))) return false;
            }
        }
        return true;
    }

    private static Check validate(Level level, BlockPos origin, int width, int depth, int requiredHeight) {
        if (!chunksLoaded(level, origin, width, depth)) {
            return new Check(null, Problem.WALL, origin, Integer.MAX_VALUE);
        }
        var interior = new FurnaceInterior(level, origin, width, depth);
        var scan = new Inspection();
        int height = 0;
        for(int y = -1; y < MAX_HEIGHT; y++) {
            int tankCount = scan.tanks.size(), drainCount = scan.drains.size();
            var previousController = scan.controller;
            boolean empty = y >= 0 && interior.knownEmpty(level, origin.getY() + y);
            scan.layer(level, origin, width, depth, y, empty);
            if(scan.errors > 0 && y >= requiredHeight) {
                // The first incomplete upper ring is outside the furnace. Discard all ports on it.
                scan.tanks.subList(tankCount, scan.tanks.size()).clear();
                scan.drains.subList(drainCount, scan.drains.size()).clear();
                scan.controller = previousController;
                scan.errors = 0;
                break;
            }
            if(y >= 0) height++;
            if(y + 1 >= requiredHeight && scan.errors > 0) return scan.failure();
        }
        return scan.finish(origin, width, depth, height);
    }

    private static final class Inspection {
        final List<BlockPos> tanks = new ArrayList<>();
        final List<BlockPos> drains = new ArrayList<>();
        BlockPos controller;
        Problem first;
        BlockPos bad;
        int errors;
        int wallMatches;

        void layer(Level level, BlockPos origin, int width, int depth, int y, boolean empty) {
            boolean floor = y == -1;
            int border = floor ? 0 : 1;
            for(int x = -border; x < width + border; x++) {
                boolean edgeX = x == -1 || x == width;
                for(int z = -border; z < depth + border; z++) {
                    if(empty && !edgeX && z == 0) z = depth;
                    boolean edgeZ = z == -1 || z == depth;
                    if(edgeX && edgeZ) continue;
                    var pos = origin.offset(x, y, z);
                    var state = level.getBlockState(pos);
                    if(floor) {
                        if(!state.is(SearedMasonry.FULL_BLOCKS)) error(Problem.FLOOR, pos);
                    } else if(edgeX || edgeZ) {
                        var issue = wall(state, pos, outward(x, z, edgeX));
                        if(issue != null) error(issue, pos);
                        else if(y == 0) wallMatches++;
                    } else if(!state.isAir()) error(Problem.INTERIOR, pos);
                }
            }
        }

        private static Direction outward(int x, int z, boolean edgeX) {
            if(edgeX) return x == -1 ? Direction.WEST : Direction.EAST;
            return z == -1 ? Direction.NORTH : Direction.SOUTH;
        }

        private Problem wall(BlockState state, BlockPos pos, Direction outward) {
            if(state.is(SearedMasonry.FULL_BLOCKS) || state.is(ModBlocks.SEARED_GLASS.get())) return null;
            if(state.is(ModBlocks.SMELTERY_CONTROLLER.get())) {
                if(controller != null) return Problem.DUPLICATE_CONTROLLER;
                controller = pos;
                if(state.getValue(BlockStateProperties.HORIZONTAL_FACING) != outward) return Problem.FACING;
            } else if(SearedTankEntity.isTank(state)) tanks.add(pos);
            else if(state.is(ModBlocks.SMELTERY_DRAIN.get())) drains.add(pos);
            else return Problem.WALL;
            return null;
        }

        private void error(Problem issue, BlockPos pos) {
            if(errors++ == 0) {
                first = issue;
                bad = pos;
            }
        }

        Check failure() { return new Check(null, first, bad, errors * 4 - wallMatches); }

        Check finish(BlockPos origin, int width, int depth, int height) {
            if(controller == null) return new Check(null, Problem.CONTROLLER, origin, 8 - wallMatches);
            if(tanks.isEmpty()) return new Check(null, Problem.TANK, origin, 4 - wallMatches);
            return new Check(new FurnaceStructure(origin, controller, List.copyOf(tanks),
                List.copyOf(drains), height, width, depth), null, origin, 0);
        }
    }
}
