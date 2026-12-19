package community.masterforge;

import community.masterforge.smeltery.Metal;
import java.util.List;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

final class MFMetalForms {
    static List<DeferredItem<Item>> register(DeferredRegister.Items registry) {
        var items = new java.util.ArrayList<DeferredItem<Item>>();
        for(var metal : Metal.values()) {
            if(!metal.canForge()) continue;
            items.add(registry.registerSimpleItem(metal.id() + "_plate"));
            items.add(registry.registerSimpleItem(metal.id() + "_gear"));
            switch(metal) {
                case TIN, BRONZE, PIGIRON, KNIGHTSLIME, ALUMINUM, ALUBRASS ->
                    items.add(registry.registerSimpleItem(metal.id() + "_nugget"));
                default -> { }
            }
        }
        return List.copyOf(items);
    }
}
