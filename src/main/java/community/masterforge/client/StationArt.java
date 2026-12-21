package community.masterforge.client;

import com.mojang.blaze3d.platform.InputConstants;
import community.masterforge.MasterForge;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

final class StationArt {
    private StationArt() {}

    static void draw(GuiGraphicsExtractor g, String name, int x, int y, int u, int v, int width, int height) {
        g.blit(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "textures/gui/" + name + ".png"),
            x, y, u, v, width, height, 256, 256);
    }

    static void slot(GuiGraphicsExtractor g, int x, int y) {
        draw(g, "blank", x - 1, y - 1, 7, 83, 18, 18);
    }
    static void choice(GuiGraphicsExtractor g, int x, int y, boolean pressed, boolean hovered, boolean stencil) {
        choiceAt(g, x, y, pressed, hovered, stencil ? 234 : 216);
    }

    static void choiceAt(GuiGraphicsExtractor g, int x, int y, boolean pressed, boolean hovered, int row) {
        draw(g, "icons", x, y, pressed ? 144 : hovered ? 216 : 180, row, 18, 18);
    }

    static void infoPanel(GuiGraphicsExtractor g, int x, int y, int width, boolean forge) {
        int sourceX = 126;
        int sourceY = forge ? 84 : 0;
        draw(g, "panel", x, y, sourceX, sourceY, width - 4, 82);
        draw(g, "panel", x + width - 4, y, sourceX + 122, sourceY, 4, 82);
    }

    private static long switchDeadline;
    private static double cursorX,cursorY;
    private static int destination;
    private static final String[] TABS={"stencil","parts","tools","patterns","storage","forge","crafting"};

    static void tabs(GuiGraphicsExtractor g, int x, int y, int mask, int selected, int mx, int my) {
        if(switchDeadline!=0 && selected==destination) {
            if(System.nanoTime()<switchDeadline) {
                var mc=net.minecraft.client.Minecraft.getInstance();
                org.lwjgl.sdl.SDLMouse.SDL_WarpMouseInWindow(mc.getWindow().handle(),(float)cursorX,(float)cursorY);
                mc.mouseHandler.resyncMousePosition();
            }
            switchDeadline=0;
        }
        var blocks = community.masterforge.station.StationTabs.blocks();
        int left = x;
        for(int i = 0; i < blocks.size(); i++) {
            if((mask & (1 << i)) == 0) continue;
            g.fill(left, y, left + 22, y + 21, i == selected ? 0xFFC6C6C6 : 0xFF8B8B8B);
            g.outline(left, y, 22, 21, 0xFF555555);
            g.item(new net.minecraft.world.item.ItemStack(blocks.get(i)), left + 3, y + 3);
            if(mx>=left && mx<left+22 && my>=y && my<y+21) {
                g.setComponentTooltipForNextFrame(net.minecraft.client.Minecraft.getInstance().font, java.util.List.of(
                    blocks.get(i).getName(),net.minecraft.network.chat.Component.translatable("gui.masterforge.tab."+TABS[i])
                        .withStyle(net.minecraft.ChatFormatting.GRAY)),mx,my);
            }
            left += 23;
        }
    }

    static boolean clickTab(net.minecraft.client.Minecraft minecraft, int container, int mask, int selected,
            int left, int top, net.minecraft.client.input.MouseButtonEvent event) {
        if(event.button() != InputConstants.MOUSE_BUTTON_LEFT || event.y() < top || event.y() >= top + 21 || event.x() < left) return false;
        int visible = (int)(event.x() - left) / 23;
        for(int index = 0; index < community.masterforge.station.StationTabs.blocks().size(); index++) {
            if((mask & (1 << index)) == 0) continue;
            if(visible-- != 0) continue;
            if(index == selected) return false;
            destination=index;
            cursorX=minecraft.mouseHandler.xpos();
            cursorY=minecraft.mouseHandler.ypos();
            switchDeadline=System.nanoTime()+2_000_000_000L;
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK,1F));
            minecraft.gameMode.handleInventoryButtonClick(container, community.masterforge.station.StationTabs.FIRST_BUTTON + index);
            return true;
        }
        return false;
    }
}
