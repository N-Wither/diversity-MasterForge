package community.masterforge.client.screen;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class StationPreview extends PictureInPictureRenderer<StationPreview.State> {
    record State(ItemStackRenderState item, float yaw, float pitch, int x0, int y0, int x1, int y1,
                 float scale, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds)
        implements PictureInPictureRenderState {}

    public static void draw(GuiGraphicsExtractor g, ItemStack stack, int x, int y, int size, float zoom, float yaw, float pitch) {
        var game = Minecraft.getInstance();
        var item = new ItemStackRenderState();
        game.getItemModelResolver().updateForTopItem(item, stack, ItemDisplayContext.GUI, game.level, game.player, 0);
        var scissor = g.peekScissorStack();
        g.submitPictureInPictureRenderState(new State(item, yaw, pitch, x, y, x+size, y+size, zoom * size * .9F,
            scissor, PictureInPictureRenderState.getBounds(x, y, x+size, y+size, scissor)));
    }

    @Override public Class<State> getRenderStateClass() { return State.class; }
    @Override protected String getTextureLabel() { return "MasterForge workshop preview"; }
    @Override protected float getTranslateY(int height, int guiScale) { return height * .5F; }
    @Override protected void renderToTexture(State state, PoseStack pose, SubmitNodeCollector nodes) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        pose.scale(1,-1,-1);
        pose.rotateDegrees(Axis.XP, state.pitch());
        pose.rotateDegrees(Axis.YP, state.yaw());
        state.item().submit(pose, nodes, 15728880, OverlayTexture.NO_OVERLAY, 0);
    }
}
