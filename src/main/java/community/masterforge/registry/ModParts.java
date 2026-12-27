package community.masterforge.registry;

import static community.masterforge.registry.ModRegistries.ITEMS;

import community.masterforge.MasterForge;
import community.masterforge.parts.MaterialShardItem;
import community.masterforge.parts.PatternItem;
import community.masterforge.smeltery.CastItem;
import community.masterforge.tool.Material;
import community.masterforge.tool.ToolPartItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

public final class ModParts {
    private ModParts() {}

    static final List<DeferredItem<ToolPartItem>> PARTS = new ArrayList<>();
    static final EnumMap<ToolPartItem.Kind, DeferredItem<PatternItem>> PATTERNS =
        new EnumMap<>(ToolPartItem.Kind.class);
    static final EnumMap<ToolPartItem.Kind, DeferredItem<CastItem>> CASTS = new EnumMap<>(ToolPartItem.Kind.class);

    static final EnumMap<ToolPartItem.Kind, DeferredItem<CastItem>> CLAY_CASTS = new EnumMap<>(ToolPartItem.Kind.class);

    static {
        for(var kind : ToolPartItem.Kind.values()) {
            if(kind.castable()) {
                CASTS.put(kind, ITEMS.registerItem(kind.id() + "_cast", properties -> new CastItem(properties, kind, false)));
                CLAY_CASTS.put(kind, ITEMS.registerItem(kind.id() + "_clay_cast", properties -> new CastItem(properties, kind, true)));
            }
            PATTERNS.put(kind, ITEMS.registerItem(kind.id() + "_pattern", properties -> new PatternItem(properties, kind)));
        }
        for(Material material : Material.values()) {
            for(ToolPartItem.Kind kind : ToolPartItem.Kind.values()) {
                if(!kind.supports(material)) continue;
                String id = material.id + "_" + kind.id();
                if(kind == ToolPartItem.Kind.SHARD) {
                    if(material != Material.WOOD) PARTS.add(ITEMS.registerItem(id, properties -> new MaterialShardItem(properties, material)));
                } else {
                    PARTS.add(ITEMS.registerItem(id, properties -> new ToolPartItem(properties, material, kind)));
                }
            }
        }
    }

    public static ItemStack cast(ToolPartItem.Kind kind) {
        return CASTS.get(kind).get().getDefaultInstance();
    }

    public static ItemStack clayCast(ToolPartItem.Kind kind) {
        return CLAY_CASTS.get(kind).get().getDefaultInstance();
    }

    public static ItemStack pattern(ToolPartItem.Kind kind) {
        return PATTERNS.get(kind).get().getDefaultInstance();
    }

    public static ItemStack part(Material material, ToolPartItem.Kind kind) {
        if(material.fromPack()) {
            if(!kind.supports(material)) return ItemStack.EMPTY;
            ItemStack carrier = part(kind.defaultMaterial(Material.STONE), kind);
            if(!carrier.isEmpty()) {
                carrier.set(ModDataComponents.PACK_PART_MATERIAL.get(), material);
                carrier.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "pack_part/" + kind.id()));
            }
            return carrier;
        }
        var id = Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, material.id + "_" + kind.id());
        return kind.supports(material) ? BuiltInRegistries.ITEM.getValue(id).getDefaultInstance() : ItemStack.EMPTY;
    }

    static void init() {}
}
