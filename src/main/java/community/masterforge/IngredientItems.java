package community.masterforge;

import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

public final class IngredientItems {
    private IngredientItems() {}

    public static Stream<Holder<Item>> stream(Ingredient ingredient) {
        var custom = ingredient.getCustomIngredient();
        return custom == null ? ingredient.getValues().stream() : custom.items();
    }
}
