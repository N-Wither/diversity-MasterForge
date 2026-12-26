package community.masterforge.smeltery;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import community.masterforge.MasterForge;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

/** One purchase of heat. Amount is in mB and duration is in active game ticks. */
public record SmelteryFuel(Either<TagKey<Fluid>, Fluid> fluid, int temperature, int amount, int duration) {
    public static final int MAX_DURATION = 1_000_000;
    public static final ResourceKey<Registry<SmelteryFuel>> KEY = ResourceKey.createRegistryKey(
        Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "fuel"));
    private static final Codec<SmelteryFuel> CODEC = RecordCodecBuilder.create(fields -> fields.group(
        Codec.either(TagKey.hashedCodec(Registries.FLUID), BuiltInRegistries.FLUID.byNameCodec())
            .fieldOf("fluid").forGetter(SmelteryFuel::fluid),
        Codec.intRange(1, 10000).fieldOf("temperature").forGetter(SmelteryFuel::temperature),
        Codec.intRange(1, SearedTankEntity.CAPACITY).optionalFieldOf("amount", 50).forGetter(SmelteryFuel::amount),
        Codec.intRange(1, MAX_DURATION).optionalFieldOf("duration", 400).forGetter(SmelteryFuel::duration)
    ).apply(fields, SmelteryFuel::new));

    public static void register(NewDatapackRegistryEvent event) {
        event.worldRegistry(KEY, CODEC, CODEC);
    }

    // A specific fluid overrides a broad tag. Registry IDs break ties identically on both sides.
    private static final Comparator<Holder.Reference<SmelteryFuel>> ORDER = Comparator
        .comparing((Holder.Reference<SmelteryFuel> entry) -> entry.value().fluid.left().isPresent())
        .thenComparing(entry -> entry.key().identifier().toString());

    // Keep only ordered definitions, so tag membership is still evaluated after a tag reload.
    private static final Map<HolderLookup.RegistryLookup<SmelteryFuel>, List<SmelteryFuel>> DEFINITIONS =
        java.util.Collections.synchronizedMap(new WeakHashMap<>());

    @SuppressWarnings("deprecation")
    public static SmelteryFuel find(HolderLookup.Provider registries, Fluid candidate) {
        if(candidate == Fluids.EMPTY) return null;
        var definitions = DEFINITIONS.computeIfAbsent(registries.lookupOrThrow(KEY),
            lookup -> lookup.listElements().sorted(ORDER).map(Holder::value).toList());
        for(var fuel : definitions) {
            if(fuel.fluid.map(tag -> candidate.builtInRegistryHolder().is(tag), f -> f == candidate)) return fuel;
        }
        return null;
    }
}
