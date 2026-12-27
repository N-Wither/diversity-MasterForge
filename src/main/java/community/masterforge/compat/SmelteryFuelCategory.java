package community.masterforge.compat;

import community.masterforge.MasterForge;
import community.masterforge.registry.ModItems;
import community.masterforge.smeltery.Melting;
import community.masterforge.smeltery.SmelteryFuel;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;

final class SmelteryFuelCategory implements IRecipeCategory<SmelteryFuelCategory.Entry> {
    record Entry(Fluid fluid, SmelteryFuel fuel) {}
    static final IRecipeType<Entry> TYPE = IRecipeType.create(MasterForge.MOD_ID, "fuel", Entry.class);
    private final IDrawable icon;

    SmelteryFuelCategory(IGuiHelper gui) {
        icon = gui.createDrawableItemLike(ModItems.SEARED_TANK_ITEM.get());
    }

    static List<Entry> entries(HolderLookup.Provider registries) {
        return BuiltInRegistries.FLUID.stream()
            .map(fluid -> new Entry(fluid, SmelteryFuel.find(registries, fluid)))
            .filter(entry -> entry.fuel() != null)
            .filter(entry -> !(entry.fluid() instanceof FlowingFluid flowing) || flowing.getSource() == flowing
                || SmelteryFuel.find(registries, flowing.getSource()) != entry.fuel())
            .toList();
    }

    @Override public IRecipeType<Entry> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("jei.masterforge.fuel_title"); }
    @Override public int getWidth() { return 166; }
    @Override public int getHeight() { return 48; }
    @Override public IDrawable getIcon() { return icon; }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, Entry entry, IFocusGroup focuses) {
        int amount = entry.fuel().amount();
        var slot = builder.addInputSlot(4, 4);
        slot.setFluidRenderer(amount, false, 16, 40);
        slot.add(entry.fluid(), amount);
        var bucket = entry.fluid().getBucket();
        if(bucket != Items.AIR) builder.addInputSlot(26, 16).setStandardSlotBackground().add(bucket.getDefaultInstance());
    }

    @Override public void draw(Entry entry, IRecipeSlotsView slots, GuiGraphicsExtractor g, double x, double y) {
        var font = Minecraft.getInstance().font;
        var fuel = entry.fuel();
        var speed = java.math.BigDecimal.valueOf(Melting.workPerThousand(fuel.temperature()), 3).stripTrailingZeros().toPlainString();
        g.text(font, Component.translatable("jei.masterforge.fuel_amount", fuel.amount()), 49, 3, 0xFF404040, false);
        g.text(font, Component.translatable("jei.masterforge.fuel_heat", fuel.temperature()), 49, 14, 0xFF404040, false);
        g.text(font, Component.translatable("jei.masterforge.fuel_duration", fuel.duration()), 49, 25, 0xFF404040, false);
        g.text(font, Component.translatable("jei.masterforge.fuel_speed", speed), 49, 36, 0xFF404040, false);
    }
}
