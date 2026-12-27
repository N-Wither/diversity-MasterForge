package community.masterforge.smeltery;

import community.masterforge.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import org.jspecify.annotations.Nullable;

public final class FoundryDrainEntity extends BlockEntity {
    private @Nullable BlockPos controller;

    public FoundryDrainEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SMELTERY_DRAIN_ENTITY.get(), pos, state);
    }

    void link(@Nullable BlockPos pos) {
        controller = pos;
        if(level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public @Nullable BlockEntity controller() {
        if(level == null) return null;
        if(!level.isClientSide()) return FoundryDrainLinks.controllerAt(level, worldPosition);
        return controller != null && level.isLoaded(controller) ? level.getBlockEntity(controller) : null;
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        var linked = controller();
        if(linked != null) tag.putLong("controller", linked.getBlockPos().asLong());
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        var previous = controller;
        controller = input.getLong("controller").map(BlockPos::of).orElse(null);
        if(level != null && level.isClientSide() && !java.util.Objects.equals(previous, controller)) {
            level.invalidateCapabilities(worldPosition);
        }
    }
}
