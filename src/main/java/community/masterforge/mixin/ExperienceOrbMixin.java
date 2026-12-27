package community.masterforge.mixin;

import community.masterforge.tool.MendingMoss;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ExperienceOrb.class)
abstract class ExperienceOrbMixin {
    // After NeoForge accepts the pickup, before vanilla distributes XP to enchanted items.
    @ModifyArg(method = "playerTouch", index = 1, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/ExperienceOrb;repairPlayerItems(Lnet/minecraft/server/level/ServerPlayer;I)I"))
    private int masterforge$consumeEquipmentXp(ServerPlayer player, int amount) {
        return MendingMoss.consumeEquipmentXp(player, amount);
    }
}
