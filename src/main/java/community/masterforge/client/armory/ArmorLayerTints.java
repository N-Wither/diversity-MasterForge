package community.masterforge.client.armory;

import community.masterforge.tool.ToolModifiers;
import community.masterforge.registry.ModDataComponents;
import community.masterforge.registry.ModItems;
import community.masterforge.MasterForge;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

final class ArmorLayerTints implements IClientItemExtensions {
    static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(new ArmorLayerTints(), ModItems.FORGED_HELMET.get(), ModItems.FORGED_CHESTPLATE.get(),
            ModItems.FORGED_LEGGINGS.get(), ModItems.FORGED_BOOTS.get());
    }

    @Override
    @SuppressWarnings("rawtypes") // NeoForge declares both model types as raw Model.
    public net.minecraft.client.model.Model getHumanoidArmorModel(ItemStack stack, EquipmentClientInfo.LayerType type,
            net.minecraft.client.model.Model original) {
        var equip = stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        if(equip == null || !(original instanceof net.minecraft.client.model.HumanoidModel<?>)
                || type != EquipmentClientInfo.LayerType.HUMANOID && type != EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS)
            return original;
        return switch(equip.slot()) {
            case HEAD, CHEST, LEGS, FEET -> ForgedShells.model(ToolModifiers.of(stack), equip.slot());
            default -> original;
        };
    }

    private static int color(community.masterforge.tool.Material material, int mask) {
        return 0xff000000 | (ArmoryVisuals.TEXTURES.get()
            ? ArmoryVisuals.classic() ? ArmoryVisuals.classicShade(ArmoryVisuals.finish(material), mask, 0)
                : ArmoryVisuals.shade(ArmoryVisuals.finish(material), mask == 8 ? 3 : 2, 0) : material.color);
    }

    @Override
    public int getArmorLayerTintColor(ItemStack stack, EquipmentClientInfo.Layer layer, int index, int fallbackColor) {
        var parts = stack.get(ModDataComponents.COMPOSITION.get());
        if (parts != null && layer.textureId().getNamespace().equals(MasterForge.MOD_ID)) {
            return switch (layer.textureId().getPath()) {
                case "forged_core" -> color(parts.head(), 0);
                case "forged_plate" -> color(parts.binding(), 8);
                case "forged_trim" -> color(parts.handle(), 4);
                default -> IClientItemExtensions.super.getArmorLayerTintColor(stack, layer, index, fallbackColor);
            };
        }
        return IClientItemExtensions.super.getArmorLayerTintColor(stack, layer, index, fallbackColor);
    }
}
