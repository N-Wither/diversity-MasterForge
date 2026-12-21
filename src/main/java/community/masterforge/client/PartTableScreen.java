package community.masterforge.client;

import community.masterforge.MasterForge;
import community.masterforge.parts.PartTableMenu;
import community.masterforge.parts.PartProduction;
import community.masterforge.tool.ToolPartItem.Kind;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class PartTableScreen extends AbstractContainerScreen<PartTableMenu> {
    public PartTableScreen(PartTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private final Button[] patterns = new Button[Kind.values().length];

    @Override protected void init() {
        super.init();
        for(Kind kind : Kind.values()) {
            if(!kind.patternable()) continue;
            int index = kind.ordinal();
            Button button = Button.builder(MasterForge.pattern(kind).getHoverName(), b -> {
                if(menu.clickMenuButton(minecraft.player, index)) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
                }
            }).bounds(leftPos - 83 + index % 4 * 20, topPos + 4 + index / 4 * 20, 18, 18)
                .build((builder) -> new Button(builder) {
                    @Override protected void extractContents(GuiGraphicsExtractor graphics, int x, int y, float tick) {
                        StationArt.choice(graphics, getX(), getY(), menu.selection() == index, isHoveredOrFocused(), true);
                        graphics.item(MasterForge.pattern(kind), getX() + 1, getY() + 1);
                    }
                });
            button.setTooltip(Tooltip.create(button.getMessage()));
            button.visible = menu.stencil || menu.hasBlankPattern() || menu.hasStoredPattern(kind);
            patterns[index] = addRenderableWidget(button);
        }
    }

    @Override protected void containerTick() {
        super.containerTick();
        int visible = 0;
        for(Kind kind : Kind.values()) {
            if(!kind.patternable()) continue;
            Button button = patterns[kind.ordinal()];
            if(button != null) {
                button.visible = menu.stencil || menu.hasBlankPattern() || menu.hasStoredPattern(kind);
                if(button.visible) {
                    button.setPosition(leftPos-83+visible%4*20, topPos+4+visible/4*20);
                    visible++;
                }
                button.active = menu.stencil || menu.hasBlankPattern() || !menu.getSlot(0).hasItem();
            }
        }
    }

    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return StationArt.clickTab(minecraft, menu.containerId, menu.stationTabs(), menu.stencil ? 0 : 1,
            leftPos + 4, topPos - 20, event) || super.mouseClicked(event, doubleClick);
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        StationArt.tabs(graphics, leftPos + 4, topPos - 20, menu.stationTabs(), menu.stencil ? 0 : 1, mouseX, mouseY);
        StationArt.draw(graphics, menu.stencil ? "stenciltable" : "partbuilder", leftPos, topPos, 0, 0, 176, 166);
        graphics.textWithWordWrap(font, hint(), leftPos + 8, topPos + 16, 162, 0xFF404040, false);
        if(!menu.stencil) {
            Kind kind = menu.activePattern();
            var cut = kind == null ? null : PartProduction.cut(minecraft.level.registryAccess(), kind, menu.getSlot(1).getItem());
            if(cut != null && cut.offcuts() > 0) {
                var offcuts = cut.offcutStack();
                graphics.item(offcuts, leftPos + 132, topPos + 35);
                graphics.text(font, Integer.toString(cut.offcuts()), leftPos + 138, topPos + 45, 0xFFFFFFFF, true);
                if(isHovering(132, 35, 16, 16, mouseX, mouseY)) {
                    graphics.setTooltipForNextFrame(font, offcuts, mouseX, mouseY);
                }
            }
        }
    }

    @Override protected void extractLabels(GuiGraphicsExtractor g, int x, int y) {
        g.text(font, title, 8, 6, 0xFF404040, false);
    }

    public java.util.List<net.minecraft.client.renderer.Rect2i> jeiExtraAreas() {
        return java.util.List.of(new net.minecraft.client.renderer.Rect2i(leftPos-85,topPos,85,166),
                new net.minecraft.client.renderer.Rect2i(leftPos,topPos-21,176,21));
    }

    private Component hint() {
        if(menu.stencil) {
            if(!menu.getSlot(0).hasItem()) return Component.translatable("gui.masterforge.stencil.blank");
            return menu.selection() < 0 ? Component.translatable("gui.masterforge.stencil.choose")
                : MasterForge.pattern(Kind.values()[menu.selection()]).getHoverName();
        }
        Kind kind = menu.activePattern();
        if(kind == null) return Component.translatable("gui.masterforge.builder.help");
        var material = menu.getSlot(1).getItem();
        var stock = PartProduction.stock(minecraft.level.registryAccess(), kind, material);
        if(stock == null) return Component.translatable("gui.masterforge.builder.material_slot");
        int cost = PartProduction.count(kind, stock);
        int count = material.getCount();
        var cut = PartProduction.cut(minecraft.level.registryAccess(), kind, material);
        if(cut != null && cut.offcuts() > 0) {
            return Component.translatable("gui.masterforge.builder.offcut", cost, cut.offcuts());
        }
        return count < cost ? Component.translatable("gui.masterforge.builder.need", cost)
            : Component.translatable("gui.masterforge.builder.cost", cost);
    }
}