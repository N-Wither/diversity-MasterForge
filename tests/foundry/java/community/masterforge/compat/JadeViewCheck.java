package community.masterforge.compat;

import java.util.List;
import net.minecraft.world.level.material.Fluids;
import snownee.jade.api.fluid.JadeFluidObject;
import snownee.jade.api.view.FluidView;
import snownee.jade.api.view.ViewGroup;

public final class JadeViewCheck {
    public static void verify() {
        var tank = new FluidView.Data(List.of(JadeFluidObject.of(Fluids.WATER, 250),
            JadeFluidObject.of(Fluids.LAVA, 500)), 1000);
        var group = new ViewGroup<>(List.of(tank));
        group.getExtraData().putBoolean("ordered", true);
        var panel = FoundryJadePlugin.StorageClient.INSTANCE.getClientGroups(null, List.of(group)).getFirst();
        if(panel.views.size() != 2 || !panel.title.getString().equals("750/1000 mB")
            || panel.views.getFirst().ratio != 0.25F || panel.views.getLast().ratio != 0.5F
            || !panel.views.getFirst().overrideText.getString().startsWith("▶ ")
            || panel.views.getLast().overrideText.getString().startsWith("▶ "))
            throw new AssertionError("Jade shared capacity or output order");
        var empty = FoundryJadePlugin.StorageClient.INSTANCE.getClientGroups(null,
            FoundryJadePlugin.shared(List.of(), 1000, true)).getFirst();
        if(empty.views.size() != 1 || empty.views.getFirst().ratio != 0) throw new AssertionError("Empty tank");
        System.out.println("JADE SHARED FLUID VIEWS PASSED");
    }
}
