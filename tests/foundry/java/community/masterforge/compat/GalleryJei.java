package community.masterforge.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;
import java.util.List;

@JeiPlugin
public final class GalleryJei implements IModPlugin {
    private static IJeiRuntime runtime;
    @Override public Identifier getPluginUid() { return Identifier.fromNamespaceAndPath("masterforge","gallery_test"); }
    @Override public void onRuntimeAvailable(IJeiRuntime value) { runtime=value; }
    public static void show(boolean forge) {
        if(runtime==null) throw new AssertionError("JEI runtime unavailable");
        int tested=0;
        for(var build:ToolAssemblyCategory.builds(forge)) {
            if(!(build.example().getItem() instanceof community.masterforge.tool.ModularTool tool)) continue;
            var input=build.parts().stream().map(List::getFirst).toList();
            var output=community.masterforge.tool.AssemblyRecipe.assembleAtStation(
                    net.minecraft.world.item.crafting.CraftingInput.of(input.size(),1,input),tool.type);
            if(!net.minecraft.world.item.ItemStack.isSameItemSameComponents(build.example(),output))
                throw new AssertionError("Invalid assembly "+build.id());
            tested++;
        }
        if(tested==0) throw new AssertionError("Missing tool recipes");
        System.out.println("ARMORY JEI forge="+forge+" builds="+tested);
        runtime.getRecipesGui().showTypes(List.of(forge ? ToolAssemblyCategory.FORGE : ToolAssemblyCategory.STATION));
    }
}
