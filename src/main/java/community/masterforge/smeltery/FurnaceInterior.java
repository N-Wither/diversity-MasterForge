package community.masterforge.smeltery;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/** A read-only view of one inspection. Never retain chunk pointers across ticks. */
final class FurnaceInterior {
    private record Slice(LevelChunk chunk, int x0, int z0, int x1, int z1) {
        boolean clear(int sectionIndex, int localY) {
            var section = chunk.getSection(sectionIndex);
            if(section.hasOnlyAir()) return true;
            for(int z = z0; z <= z1; z++) {
                for(int x = x0; x <= x1; x++) {
                    if(!section.getBlockState(x, localY, z).isAir()) return false;
                }
            }
            return true;
        }
    }

    private final List<Slice> slices = new ArrayList<>();

    FurnaceInterior(Level level, BlockPos origin, int width, int depth) {
        if(width * depth <= 49 || level.isDebug()) return;
        int x0 = origin.getX(), x1 = x0 + width - 1;
        int z0 = origin.getZ(), z1 = z0 + depth - 1;
        for(int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
            for(int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if(chunk == null) {
                    slices.clear();
                    return;
                }
                int x = cx << 4, z = cz << 4;
                slices.add(new Slice(chunk, Math.max(0, x0 - x), Math.max(0, z0 - z),
                    Math.min(15, x1 - x), Math.min(15, z1 - z)));
            }
        }
    }

    // Any uncertainty falls back to the ordered scan for the exact diagnostic and score.
    boolean knownEmpty(Level level, int y) {
        if(slices.isEmpty() || level.isOutsideBuildHeight(y)) return false;
        int sectionIndex = level.getSectionIndex(y);
        for(var slice : slices) if(!slice.clear(sectionIndex, y & 15)) return false;
        return true;
    }
}
