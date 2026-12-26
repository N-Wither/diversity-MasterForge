package community.masterforge.client.armory;

import com.mojang.serialization.MapCodec;
import community.masterforge.tool.ModularBow;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

record BowDraw() implements RangeSelectItemModelProperty {
    static final MapCodec<BowDraw> CODEC = MapCodec.unit(new BowDraw());

    // Track both local hands independently. Never retain stacks or world references.
    private static final Motion MAIN = new Motion(), OFF = new Motion();
    private static final class Motion {
        private ModularBow bow;
        private int draw, remaining, slot;
        private boolean loaded;

        void update(net.minecraft.client.player.LocalPlayer player, net.minecraft.world.InteractionHand hand) {
            if (player == null || !(player.getItemInHand(hand).getItem() instanceof ModularBow current)) {
                bow = null;
                remaining = 0;
                return;
            }
            var stack = player.getItemInHand(hand);
            int selected = hand == net.minecraft.world.InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : -1;
            boolean charged = !stack.getOrDefault(net.minecraft.core.component.DataComponents.CHARGED_PROJECTILES,
                    net.minecraft.world.item.component.ChargedProjectiles.EMPTY).isEmpty();
            boolean using = player.getUseItem() == stack;
            if (current != bow || selected != slot || using) remaining = 0;
            else if (current.type == community.masterforge.tool.ToolType.CROSSBOW ? loaded && !charged
                    : draw > 0 && draw * 5 >= current.drawTime(stack, player)) remaining = 4;
            else if (remaining > 0) remaining--;
            draw = using ? player.getTicksUsingItem() : 0;
            loaded = charged;
            bow = current;
            slot = selected;
        }
    }

    static void tick(net.minecraft.client.Minecraft game) {
        var player = game.isPaused() || game.gui.screen() != null ? null : game.player;
        MAIN.update(player, net.minecraft.world.InteractionHand.MAIN_HAND);
        OFF.update(player, net.minecraft.world.InteractionHand.OFF_HAND);
    }

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        var entity = owner == null ? null : owner.asLivingEntity();
        if(entity == null || !(stack.getItem() instanceof ModularBow bow)) return 0;
        if(entity.getUseItem() == stack)
            return Math.clamp(entity.getTicksUsingItem() / (float)bow.drawTime(stack, entity), .01F, 1F);
        if(entity != net.minecraft.client.Minecraft.getInstance().player || !ArmoryVisuals.ANIMATION.get()) return 0;
        var motion = entity.getMainHandItem()==stack ? MAIN : entity.getOffhandItem()==stack ? OFF : null;
        if(motion == null || motion.bow != bow || motion.remaining == 0) return 0;
        return motion.remaining > 2 ? 2F : 3F;
    }

    @Override public MapCodec<BowDraw> type() { return CODEC; }
}
