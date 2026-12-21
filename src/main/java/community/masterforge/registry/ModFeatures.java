package community.masterforge.registry;

import com.mojang.serialization.MapCodec;
import community.masterforge.MasterForge;
import community.masterforge.world.SlimeIslandFeature;
import community.masterforge.world.SlimeTreeFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    private ModFeatures() {}

    static final DeferredRegister<MapCodec<? extends Feature>> FEATURES =
        DeferredRegister.create(Registries.FEATURE_TYPE, MasterForge.MOD_ID);
    static {
        FEATURES.register("slime_tree", () -> SlimeTreeFeature.CODEC);
        FEATURES.register("slime_island", () -> SlimeIslandFeature.CODEC);
    }
}
