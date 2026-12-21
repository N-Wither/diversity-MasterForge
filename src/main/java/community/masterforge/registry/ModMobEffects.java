package community.masterforge.registry;

import community.masterforge.MasterForge;
import community.masterforge.tool.MagneticEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMobEffects {
    private ModMobEffects() {}

    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MasterForge.MOD_ID);
    public static final DeferredHolder<MobEffect, MobEffect> SPLINTERED =
        EFFECTS.register("splintered", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xEBE1C0) {});
    public static final DeferredHolder<MobEffect, MobEffect> MAGNETIC =
        EFFECTS.register("magnetic", MagneticEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> MOMENTUM =
        EFFECTS.register("momentum", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x2376DD) {});
    public static final DeferredHolder<MobEffect, MobEffect> INSATIABLE =
        EFFECTS.register("insatiable", () -> new MobEffect(MobEffectCategory.NEUTRAL, 0xA76CD7) {});
    public static final DeferredHolder<MobEffect, MobEffect> ENDERFERENCE =
        EFFECTS.register("enderference", () -> new MobEffect(MobEffectCategory.HARMFUL, 0x21985F) {});
}
