package community.masterforge.smeltery;

import community.masterforge.registry.ModFluids;
import community.masterforge.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStackTemplate;

public record Melting(Ingredient ingredient, FluidStackTemplate result, int ticks, int temperature) implements Recipe<SingleRecipeInput> {
    static final int INHERIT_TEMPERATURE = -1;
    public static final int STANDARD_TICKS = 100;
    public static final int LAVA_TEMPERATURE = 1300;
    public static final int BLAZING_BLOOD_TEMPERATURE = 1800;
    private static final int HEATING_INTERVAL = 4;
    private static final int MAX_TICKS = 12000;
    static final Codec<Integer> TICKS = Codec.intRange(1, MAX_TICKS);
    public static final MapCodec<Melting> CODEC = RecordCodecBuilder.mapCodec(fields -> fields.group(
        Ingredient.CODEC.fieldOf("ingredient").forGetter(Melting::ingredient),
        FluidStackTemplate.CODEC.fieldOf("result").forGetter(Melting::result),
        TICKS.optionalFieldOf("time", STANDARD_TICKS).forGetter(Melting::ticks),
        Codec.intRange(0, 10000).optionalFieldOf("temperature", INHERIT_TEMPERATURE).forGetter(Melting::temperature)
    ).apply(fields, Melting::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Melting> STREAM_CODEC = StreamCodec.composite(
        Ingredient.CONTENTS_STREAM_CODEC, Melting::ingredient, FluidStackTemplate.STREAM_CODEC, Melting::result,
        ByteBufCodecs.VAR_INT, Melting::ticks, ByteBufCodecs.VAR_INT, Melting::temperature, Melting::new
    );

    public static int workPerThousand(int temperature) {
        // Calibrate the curve to 1.5x at blazing blood and approach 3x monotonically.
        return (int)Math.round(1000 + 2000 * (1 - Math.exp(-Math.max(0, temperature - LAVA_TEMPERATURE) * Math.log(4D / 3D) / (BLAZING_BLOOD_TEMPERATURE - LAVA_TEMPERATURE))));
    }

    public int requiredTemperature(net.minecraft.core.HolderLookup.Provider registries) {
        return temperature >= 0 ? temperature : MeltingPoint.resolve(registries, result.fluid().value());
    }

    public int heatingTicks(int temperature) {
        if(temperature == 0) return ticks;
        // MSF temperatures already include the 300 K offset. Each time unit is four ticks.
        double factor = Math.sqrt(result.amount() / (double) ModFluids.INGOT);
        long units = Math.round(Math.pow(temperature, 0.585) * factor);
        return Math.clamp(units, 1, MAX_TICKS / HEATING_INTERVAL) * HEATING_INTERVAL;
    }

    public boolean accepts(ItemStack stack) { return ingredient.test(stack); }
    @Override public boolean matches(SingleRecipeInput input, Level level) { return accepts(input.item()); }
    @Override public ItemStack assemble(SingleRecipeInput input) { return ItemStack.EMPTY; }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean showNotification() { return false; }
    @Override public String group() { return ""; }
    @Override public RecipeSerializer<Melting> getSerializer() { return ModRecipes.MELTING.serializer().get(); }
    @Override public RecipeType<Melting> getType() { return ModRecipes.MELTING.type().get(); }
    @Override public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }
    @Override public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.FURNACE_MISC; }
}
