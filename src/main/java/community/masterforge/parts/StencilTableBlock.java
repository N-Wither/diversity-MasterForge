package community.masterforge.parts;

import community.masterforge.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class StencilTableBlock extends PartTableBlock implements EntityBlock {
    public StencilTableBlock(Properties properties) { super(properties, true); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Storage(pos,state); }

    public static final class Storage extends BlockEntity {
        final SimpleContainer blanks = new SimpleContainer(1) {
            @Override public void setChanged() {
                super.setChanged();
                Storage.this.setChanged();
            }
        };
        public Storage(BlockPos pos, BlockState state) { super(ModBlockEntities.STENCIL_STORAGE.get(),pos,state); }
        @Override protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            blanks.clearContent();
            ContainerHelper.loadAllItems(in,blanks.getItems());
        }
        @Override protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            ContainerHelper.saveAllItems(out,blanks.getItems());
        }
        @Override public void preRemoveSideEffects(BlockPos pos, BlockState state) {
            if(level!=null && !level.isClientSide())
                net.minecraft.world.Containers.dropContents(level,pos,blanks);
            super.preRemoveSideEffects(pos,state);
        }
    }
}
