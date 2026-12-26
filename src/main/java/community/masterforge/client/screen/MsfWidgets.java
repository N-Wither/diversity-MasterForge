package community.masterforge.client.screen;

import net.aquiferic.diversitycore.client.screen.GuiDrawing;
import net.aquiferic.diversitycore.client.screen.GuiSprites;
import net.aquiferic.diversitycore.client.screen.GuiSprites.Region;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Shared MasterForge atlas. Positions are the top-left corner in GUI coordinates. */
public final class MsfWidgets {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("masterforge", "textures/gui/widgets.png");
    public static final Region MELTING = new Region(0, 128, 3, 16);
    public static final Region NO_SPACE = new Region(3, 128, 3, 16);
    public static final Region TOO_COLD = new Region(6, 128, 3, 16);
    public static final Region UNMELTABLE = new Region(9, 128, 3, 16);
    public static final Region PROGRESS_FRAME = new Region(12, 128, 5, 18);
    public static final Region TANK = new Region(32, 128, 16, 16);
    public static final Region LIST = new Region(48, 128, 16, 16);
    public static final Region ALLOY_ON = new Region(64, 128, 16, 16);
    public static final Region ALLOY_OFF = new Region(80, 128, 16, 16);
    public static final Region CYCLE_FUEL = new Region(96, 128, 16, 16);
    public static final Region SORT_AMOUNT = new Region(112, 128, 16, 16);
    public static final Region SORT_NAME = new Region(128, 128, 16, 16);

    private MsfWidgets() {}

    public static void slice(GuiGraphicsExtractor g, GuiSprites.NineSlice sprite, int x, int y, int w, int h) {
        GuiDrawing.drawStretchedNineSlice(g, TEXTURE, sprite, x, y, w, h);
    }

    public static void region(GuiGraphicsExtractor g, Region sprite, int x, int y) {
        drawBottom(g, sprite, x, y, sprite.height());
    }

    private static void drawBottom(GuiGraphicsExtractor g, Region sprite, int x, int y, int height) {
        if(height <= 0) return;
        int offset = sprite.height() - height;
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y + offset, sprite.x(), sprite.y() + offset,
            sprite.width(), height, GuiSprites.TEXTURE_WIDTH, GuiSprites.TEXTURE_HEIGHT);
    }

    /** Draws the frame and reveals the original gradient from bottom to top. */
    public static void progress(GuiGraphicsExtractor g, Region fill, int x, int y, int percent) {
        region(g, PROGRESS_FRAME, x, y);
        int height = Math.ceilDiv(Math.clamp(percent, 0, 100) * fill.height(), 100);
        drawBottom(g, fill, x + 1, y + 1, height);
    }
}
