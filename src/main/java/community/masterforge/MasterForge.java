package community.masterforge;

import community.masterforge.registry.ModRegistries;
import community.masterforge.registry.ModGuidebookPages;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(MasterForge.MOD_ID)
public final class MasterForge {
    public static final String MOD_ID = "masterforge";

    public MasterForge(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SYNCED, CommunityConfig.SPEC);
        ModRegistries.register(bus);
        ModGuidebookPages.register();
    }
}
