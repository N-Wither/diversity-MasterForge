package community.masterforge.client.armory;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Use the same material layers with a thin extrusion for drops and distant players. */
record CompactToolModel() implements ConditionalItemModelProperty {
    static final MapCodec<CompactToolModel> CODEC = MapCodec.unit(new CompactToolModel());

    @Override public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner,
            int seed, ItemDisplayContext context) {
        if(!ArmoryVisuals.COMPACT.get()) return false;
        if(context == ItemDisplayContext.GROUND) return true;
        var player = Minecraft.getInstance().player;
        return owner != null && player != null && context != ItemDisplayContext.GUI
            && owner != player && player.distanceToSqr(owner) > 32*32;
    }

    @Override public MapCodec<CompactToolModel> type() { return CODEC; }
}
