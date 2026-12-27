package community.masterforge.tool;

import community.masterforge.registry.ModDataComponents;
import community.masterforge.registry.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.item.Item;
import com.mojang.serialization.DataResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;

/** A permanent additional part's traits, independent of the installed parts. */
public record Embossment(Material material, ToolPartItem.Kind part) {
    public static final Codec<Embossment> CODEC = RecordCodecBuilder.<Embossment>create(fields -> fields.group(
        Material.CODEC.fieldOf("material").forGetter(Embossment::material),
        ToolPartItem.Kind.CODEC.fieldOf("part").forGetter(Embossment::part)
    ).apply(fields, Embossment::new)).validate(embossment ->
        eligible(embossment.part(), embossment.material())
            ? DataResult.success(embossment) : DataResult.error(() -> "Invalid embossment material and part"));

    private static boolean eligible(ToolPartItem.Kind kind, Material material) {
        return kind.supports(material) && (kind == ToolPartItem.Kind.ARROW_SHAFT ? material != Material.WOOD : material.structural());
    }

    public static List<Item> ingredients() {
        return List.of(ModItems.GREEN_SLIME_CRYSTAL.get(), ModItems.BLUE_SLIME_CRYSTAL.get(),
            ModItems.MAGMA_SLIME_CRYSTAL.get(), Items.GOLD_BLOCK);
    }

    public static ItemStack assemble(CraftingInput input) {
        ItemStack tool = ItemStack.EMPTY;
        ToolPartItem donor = null;
        Material material = null;
        var ingredients = ingredients();
        int reagents = 0;
        for(ItemStack stack : input.items()) {
            if(stack.isEmpty()) continue;
            if(stack.getItem() instanceof ModularTool) {
                if(stack.getCount() != 1 || !tool.isEmpty() || stack.has(ModDataComponents.EMBOSSMENT.get())) return ItemStack.EMPTY;
                tool = stack;
            } else if(stack.getItem() instanceof ToolPartItem part) {
                if(donor != null) return ItemStack.EMPTY;
                donor = part;
                material = ToolPartItem.materialOf(stack, part.material);
            } else {
                int index = ingredients.indexOf(stack.getItem());
                if(index < 0 || (reagents & (1 << index)) != 0) return ItemStack.EMPTY;
                reagents |= 1 << index;
            }
        }
        if(reagents != (1 << ingredients.size()) - 1 || donor == null || !(tool.getItem() instanceof ModularTool modular)
            || !modular.type.parts.contains(donor.kind) || !eligible(donor.kind, material)) return ItemStack.EMPTY;
        var composition = tool.get(ModDataComponents.COMPOSITION.get());
        if(composition == null) return ItemStack.EMPTY;
        var result = tool.copy();
        result.set(ModDataComponents.EMBOSSMENT.get(), new Embossment(material, donor.kind));
        if(!ToolModifiers.of(result).fits(result, composition)
            || MaterialTraits.has(result, composition, Material.FIREWOOD) && ToolModifiers.hasSilkTouch(tool)
            || result.getDamageValue() >= modular.durability(result, composition)) return ItemStack.EMPTY;
        if(MaterialTraits.has(result, composition, Material.SPONGE)
            && tool.getTagEnchantments().keySet().stream().anyMatch(enchantment ->
                enchantment.is(net.minecraft.world.item.enchantment.Enchantments.FORTUNE)
                    || enchantment.is(net.minecraft.world.item.enchantment.Enchantments.LOOTING))) return ItemStack.EMPTY;
        ToolStacks.applyComposition(result, composition);
        return result;
    }
}
