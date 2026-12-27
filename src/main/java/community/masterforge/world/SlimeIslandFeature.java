package community.masterforge.world;

import community.masterforge.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import community.masterforge.CommunityConfig;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

public record SlimeIslandFeature(boolean magma) implements Feature {
    public static final MapCodec<SlimeIslandFeature> CODEC = com.mojang.serialization.Codec.BOOL
        .optionalFieldOf("magma", false).xmap(SlimeIslandFeature::new, SlimeIslandFeature::magma);

    @Override public MapCodec<? extends Feature> codec() { return CODEC; }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        var center = islandCenter(level, generator, random, origin.offset(8, 0, 8));
        if(center == null) return false;
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        boolean end = level.getLevel().dimension() == net.minecraft.world.level.Level.END;
        int variation = end ? 0 : random.nextInt(10);
        var gel = magma ? ModBlocks.CONGEALED_MAGMA_SLIME_BLOCK.get().defaultBlockState()
            : (variation < 2 ? ModBlocks.CONGEALED_PURPLE_SLIME_BLOCK.get()
                : variation < 6 ? ModBlocks.CONGEALED_GREEN_SLIME_BLOCK.get()
                : ModBlocks.CONGEALED_BLUE_SLIME_BLOCK.get()).defaultBlockState();
        var crust = end ? ModBlocks.ENDER_SLIMY_MUD.get().defaultBlockState() : magma ? ModBlocks.MAGMA_SLIMY_SOIL.get().defaultBlockState()
            : ModBlocks.SLIMY_SOIL.get().defaultBlockState();
        var dirt = (end ? ModBlocks.ENDER_SLIMY_MUD.get() : magma ? ModBlocks.MAGMA_SLIMY_DIRT.get() : ModBlocks.SLIMY_DIRT.get()).defaultBlockState();
        planTerrain(blocks, center, random, gel, crust, dirt, variation);
        SlimeTreeFeature.plan(blocks, center.offset(-2, 1, 0), magma ? SlimeTreeFeature.Kind.MAGMA : SlimeTreeFeature.Kind.PURPLE, -2);
        SlimeTreeFeature.plan(blocks, center.offset(3, 1, 2), magma ? SlimeTreeFeature.Kind.MAGMA : end ? SlimeTreeFeature.Kind.PURPLE : SlimeTreeFeature.Kind.BLUE, 2);
        int lavaLine = level instanceof WorldGenRegion && magma ? center.getY() : Integer.MIN_VALUE;
        if(!placeBlocks(level, blocks, lavaLine)) return false;
        plant(level, blocks, crust, random, end);
        return true;
    }

    private BlockPos islandCenter(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos center) {
        if(!(level instanceof WorldGenRegion)) return center;
        if(!CommunityConfig.SLIME_ISLANDS.get()
            || generator instanceof FlatLevelSource && !CommunityConfig.SLIME_ISLANDS_IN_FLAT_WORLDS.get()) return null;
        if(magma) {
            center = center.atY(generator.getSeaLevel());
            return surroundedByLava(level, center.below()) ? center : null;
        }
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, center.getX(), center.getZ());
        center = center.atY(surface + 61 + random.nextInt(50));
        return level.isInsideBuildHeight(center.above(6)) ? center : null;
    }

    private void planTerrain(Map<BlockPos, BlockState> blocks, BlockPos center, RandomSource random,
                             BlockState gel, BlockState crust, BlockState dirt, int variation) {
        int radiusX = 10 + random.nextInt(6);
        int radiusZ = 10 + random.nextInt(6);
        int depth = 8 + random.nextInt(4);
        for(int x = -radiusX; x <= radiusX; x++) {
            for(int z = -radiusZ; z <= radiusZ; z++) {
                double edge = (double)(x * x) / (radiusX * radiusX) + (double)(z * z) / (radiusZ * radiusZ);
                if(edge > 1.0) continue;
                int height = Math.max(1, (int)Math.round((1.0 - edge) * depth));
                for(int y = -height; y < 0; y++) blocks.put(center.offset(x, y, z), y == -1 ? gel : dirt);
                blocks.put(center.offset(x, 0, z), crust);
            }
        }
        var pool = (magma ? net.minecraft.world.level.block.Blocks.LAVA
            : variation < 2 ? ModBlocks.PURPLE_SLIME_LIQUID.get() : ModBlocks.BLUE_SLIME_LIQUID.get()).defaultBlockState();
        for(int x = -3; x <= 2; x++) {
            for(int z = -5; z <= -1; z++) {
                if(Math.abs(x) + Math.abs(z + 3) > 4) continue;
                blocks.put(center.offset(x, 0, z), pool);
                blocks.put(center.offset(x, -1, z), gel);
            }
        }
    }

    private void plant(WorldGenLevel level, Map<BlockPos, BlockState> blocks, BlockState crust, RandomSource random, boolean end) {
        Block grass = end ? ModBlocks.PURPLE_SLIME_GRASS.get() : magma ? ModBlocks.ORANGE_SLIME_GRASS.get() : ModBlocks.BLUE_SLIME_GRASS.get();
        Block fern = magma ? ModBlocks.ORANGE_SLIME_FERN.get() : ModBlocks.PURPLE_SLIME_FERN.get();
        for(var entry : blocks.entrySet()) {
            if(entry.getValue() != crust || random.nextInt(4) != 0) continue;
            BlockPos above = entry.getKey().above();
            if(!level.isInsideBuildHeight(above) || !level.ensureCanWrite(above) || !level.getBlockState(above).isAir()) continue;
            Block plant = random.nextInt(4) == 0 ? fern : grass;
            if(!magma && !end && random.nextBoolean()) {
                plant = plant == fern ? ModBlocks.BLUE_SLIME_FERN.get() : ModBlocks.PURPLE_SLIME_GRASS.get();
            }
            level.setBlock(above, plant.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static boolean surroundedByLava(WorldGenLevel level, BlockPos center) {
        if(!level.getFluidState(center).is(FluidTags.LAVA)) return false;
        for(var direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            if(!level.getFluidState(center.relative(direction)).is(FluidTags.LAVA)) return false;
        }
        return true;
    }

    private static boolean placeBlocks(WorldGenLevel level, Map<BlockPos, BlockState> blocks, int lavaSurface) {
        for(var pos : blocks.keySet()) {
            if(!level.isInsideBuildHeight(pos) || !level.ensureCanWrite(pos)) return false;
            var existing = level.getBlockState(pos);
            if(!existing.isAir() && !(pos.getY() < lavaSurface && existing.getFluidState().is(FluidTags.LAVA))) return false;
        }
        blocks.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_CLIENTS));
        return true;
    }
}
