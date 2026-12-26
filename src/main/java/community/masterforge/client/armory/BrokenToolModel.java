package community.masterforge.client.armory;

import community.masterforge.registry.ModDataComponents;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

record BrokenToolModel() implements ConditionalItemModelProperty {
    static final MapCodec<BrokenToolModel> CODEC = MapCodec.unit(new BrokenToolModel());

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
        return stack.getOrDefault(ModDataComponents.BROKEN.get(), false);
    }

    @Override
    public MapCodec<BrokenToolModel> type() {
        return CODEC;
    }
}
