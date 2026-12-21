package community.masterforge.client;

import community.masterforge.registry.ModDataComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import community.masterforge.tool.Material;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

record ToolMaterialTint(int layer, int mask, int zone) implements ItemTintSource {
    static final MapCodec<ToolMaterialTint> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.intRange(0, 3).fieldOf("layer").forGetter(ToolMaterialTint::layer),
        Codec.intRange(-1, 15).optionalFieldOf("mask", -1).forGetter(ToolMaterialTint::mask),
        Codec.intRange(0, 4).optionalFieldOf("zone", 0).forGetter(ToolMaterialTint::zone)
    ).apply(instance, ToolMaterialTint::new));

    @Override public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        var composition = stack.get(ModDataComponents.COMPOSITION.get());
        Material material = composition == null ? stack.getOrDefault(ModDataComponents.PACK_PART_MATERIAL.get(), stack.getOrDefault(ModDataComponents.BOLT_SHAFT.get(), Material.WOOD)) : switch(layer) {
            case 0 -> composition.handle();
            case 1 -> composition.binding();
            case 3 -> composition.fourth().orElse(composition.binding());
            default -> composition.head();
        };
        if(layer == 2 && stack.getItem() instanceof community.masterforge.tool.ToolPartItem part)
            material = community.masterforge.tool.ToolPartItem.materialOf(stack, part.material);
        var finish = ArmoryVisuals.finish(material);
        long tick = level == null ? 0 : level.getGameTime();
        if (ArmoryVisuals.classic()) {
            if (mask < 0 || !ArmoryVisuals.TEXTURES.get()) return 0xff000000 | material.color;
            int base = ArmoryVisuals.classicShade(finish, mask, tick);
            return 0xff000000 | ArmoryInlays.apply(stack, zone, mask, base, tick);
        }
        if (mask < 0) return 0xff000000 | ArmoryVisuals.shade(finish, 2, tick);
        int tone = ArmoryVisuals.tone(finish, mask);
        int color = ArmoryVisuals.shade(finish, tone, tick);
        if (tone == 0 || zone == 0) return ArmoryVisuals.surface(finish, color, tone, tick);
        // Only one inlay color per layer and tone, including procedurally moved highlights.
        int region = layer == 2 ? (tone == 3 ? 2 : 4) : zone;
        int decorated = ArmoryInlays.indexed(stack, region, tone, color, tick);
        return ArmoryVisuals.surface(finish, decorated, tone, tick);
    }

    @Override public MapCodec<? extends ItemTintSource> type() { return CODEC; }
}
