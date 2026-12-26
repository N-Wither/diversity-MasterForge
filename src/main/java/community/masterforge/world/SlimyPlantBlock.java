package community.masterforge.world;

import community.masterforge.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class SlimyPlantBlock extends VegetationBlock {
    public SlimyPlantBlock(Properties properties) {
        super(properties);
    }

    @Override protected boolean mayPlaceOn(BlockState soil, BlockGetter level, BlockPos pos) {
        return soil.is(ModBlocks.SLIMY_SOIL.get()) || soil.is(ModBlocks.SLIMY_DIRT.get()) || soil.is(ModBlocks.ENDER_SLIMY_MUD.get())
            || soil.is(ModBlocks.MAGMA_SLIMY_SOIL.get()) || soil.is(ModBlocks.MAGMA_SLIMY_DIRT.get())
            || soil.getBlock() instanceof SlimyMudBlock;
    }

    @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, BlockGetter level,
            BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return column(12, 0, 13);
    }
}
