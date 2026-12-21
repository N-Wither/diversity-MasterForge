package community.masterforge.client;

import com.mojang.blaze3d.platform.InputConstants;
import static community.masterforge.smeltery.SmelteryMenu.PANEL_X;
import community.masterforge.smeltery.Metal;
import community.masterforge.smeltery.SmelteryMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.entity.player.Inventory;

final class SmelteryScreen extends AbstractContainerScreen<SmelteryMenu> {
    private static final Identifier FRAME = Identifier.fromNamespaceAndPath("masterforge", "textures/gui/generic.png");
    private static final int LIQUID_X = PANEL_X + 8, FUEL_X = PANEL_X + 71;
    private static final int SCROLL_X = 7 + SmelteryMenu.COLUMNS * 22;
    private static final int SCROLL_Y = 7;
    private static final int SCROLL_TRAVEL = SmelteryMenu.ROWS * 18 - 17;
    private static final int TOP = 16, BOTTOM = 68;
    private boolean draggingScrollbar;
    private int listOffset;
    private boolean showList;
    private int sortOrder;
    private static final int LIST_ROWS = 4;

    private List<Metal> sortedLayers() {
        var layers = new ArrayList<Metal>();
        for(int i = 0; i < Metal.values().length; i++) {
            var metal = menu.layer(i);
            if(metal == null) break;
            if(menu.amount(metal) > 0) layers.add(metal);
        }
        if(sortOrder == 1) layers.sort(java.util.Comparator.comparingInt(menu::amount).reversed());
        if(sortOrder == 2) layers.sort(java.util.Comparator.comparing(metal -> name(metal).getString()));
        listOffset = Math.clamp(listOffset, 0, Math.max(0, layers.size() - LIST_ROWS));
        return layers;
    }

    private void drawList(GuiGraphicsExtractor g) {
        var layers = sortedLayers();
        int x = leftPos + LIQUID_X, y = topPos + TOP;
        g.fill(x, y, x + 52, y + 52, 0xFF302D29);
        for(int row = 0; row < LIST_ROWS && row + listOffset < layers.size(); row++) {
            Metal metal = layers.get(row + listOffset);
            int top = y + row * 13;
            if(metal == menu.layer(0)) g.fill(x, top, x + 52, top + 13, 0xFF685533);
            g.fill(x + 1, top + 2, x + 5, top + 11, metal.color);
            String label = name(metal).getString();
            g.text(font, font.plainSubstrByWidth(label, 44), x + 7, top + 2, 0xFFFFFFFF, false);
        }
    }
    private record Segment(Metal metal, int top, int bottom) {}

    SmelteryScreen(SmelteryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, PANEL_X + 176, 166);
    }

    private List<Segment> segments() {
        List<Segment> result = new ArrayList<>();
        int total = 0;
        for(Metal metal : Metal.values()) total += menu.amount(metal);
        int scale = Math.max(menu.capacity(), total);
        int active = 0;
        for(Metal metal : Metal.values()) if(menu.amount(metal) > 0) active++;
        int minimum = Math.min(4, (BOTTOM - TOP) / Math.max(1, active));
        int proportional = (BOTTOM - TOP) - active * minimum;
        int bottom = BOTTOM, used = 0;
        for(int index = 0; index < Metal.values().length; index++) {
            Metal metal = menu.layer(index);
            if(metal == null) break;
            int amount = menu.amount(metal);
            if(amount == 0) continue;
            int previous = (int)(used * (long)proportional / scale);
            used += amount;
            int top = bottom - minimum - ((int)(used * (long)proportional / scale) - previous);
            if(top < bottom) result.add(new Segment(metal, top, bottom));
            bottom = top;
        }
        return result;
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if(event.button() == InputConstants.MOUSE_BUTTON_LEFT && isHovering(SCROLL_X, SCROLL_Y, 12, SmelteryMenu.ROWS * 18, event.x(), event.y()) && menu.maxPage() > 0) {
            draggingScrollbar = true;
            scrollTo(event.y());
            return true;
        }
        if(event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT && isHovering(FUEL_X, TOP, 12, 52, event.x(), event.y())) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, SmelteryMenu.CYCLE_FUEL);
            return true;
        }
        if(event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT && isHovering(LIQUID_X, TOP, 52, 52, event.x(), event.y())) {
            if(showList && ++sortOrder == 3) { showList = false; sortOrder = 0; }
            else if(!showList) {
                sortOrder = 0;
                showList = true;
            }
            listOffset = 0;
            return true;
        }
        Segment hit = liquidAt(event.x(), event.y());
        if(event.button() == InputConstants.MOUSE_BUTTON_LEFT && hit != null && menu.formed() && menu.getCarried().isEmpty()) {
            int id = hit.metal().ordinal();
            // The first click may have reordered the list under the pointer.
            if(doubleClick) {
                showList = false;
                return true;
            }
            if(menu.clickMenuButton(minecraft.player, id)) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void setPage(int page) {
        int id = SmelteryMenu.PAGE_BUTTON_START + Math.clamp(page, 0, menu.maxPage());
        if(id != SmelteryMenu.PAGE_BUTTON_START + menu.page()) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private void scrollTo(double y) {
        setPage((int)Math.round((y - topPos - SCROLL_Y - 8) * menu.maxPage() / SCROLL_TRAVEL));
    }

    @Override public boolean mouseScrolled(double x, double y, double sx, double sy) {
        if(sy != 0 && isHovering(LIQUID_X, TOP, 52, 52, x, y)) {
            showList = true;
            int max = Math.max(0, sortedLayers().size() - LIST_ROWS);
            listOffset = Math.clamp(listOffset + (sy < 0 ? 1 : -1), 0, max);
            return true;
        }
        if(sy != 0 && isHovering(0, 0, PANEL_X, 158, x, y)) {
            setPage(menu.page() + (sy < 0 ? 1 : -1));
            return true;
        }
        return super.mouseScrolled(x, y, sx, sy);
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if(!draggingScrollbar) return super.mouseDragged(event, dx, dy);
        scrollTo(event.y());
        return true;
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        if(!draggingScrollbar) return super.mouseReleased(event);
        draggingScrollbar = false;
        return true;
    }

    private Segment liquidAt(double x, double y) {
        if(showList) {
            if(!isHovering(LIQUID_X, TOP, 52, 52, x, y)) return null;
            var layers = sortedLayers();
            int row = (int)(y - topPos - TOP) / 13;
            if(row < 0 || row >= LIST_ROWS || listOffset + row >= layers.size()) return null;
            int top = TOP + row * 13;
            return new Segment(layers.get(listOffset + row), top, top + 13);
        }
        for(Segment segment : segments()) {
            if(x >= leftPos + LIQUID_X && x < leftPos + LIQUID_X + 52
                && y >= topPos + segment.top() && y < topPos + segment.bottom()) return segment;
        }
        return null;
    }

    @Override public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        drawInputs(g, mouseX, mouseY);
        StationArt.draw(g, "smeltery", leftPos + PANEL_X, topPos, 0, 0, 176, 166);
        for(Segment segment : segments()) {
            drawFluid(g, MoltenGeometry.still(segment.metal()), LIQUID_X, segment.top(), 52,
                segment.bottom() - segment.top(), segment.metal().color);
        }
        int fuelHeight = menu.fuel() <= 0 ? 0 : Math.clamp((int)(menu.fuel() * 52L / menu.fuelCapacity()), 2, 52);
        boolean hot = menu.fuelTemperature() >= community.masterforge.smeltery.Melting.BLAZING_BLOOD_TEMPERATURE;
        drawFluid(g, hot ? MoltenGeometry.still(Metal.BLAZING_BLOOD) : MoltenGeometry.LAVA,
            FUEL_X, BOTTOM - fuelHeight, 12, fuelHeight, hot ? Metal.BLAZING_BLOOD.color : 0xFFFFFFFF);
        StationArt.draw(g, "smeltery", leftPos + LIQUID_X, topPos + TOP, 176, 76, 52, 52);
        if(menu.formed() && showList) drawList(g);
        else if(menu.formed() && menu.layer(0) != null) {
            g.fill(leftPos + LIQUID_X - 2, topPos + BOTTOM - 4, leftPos + LIQUID_X, topPos + BOTTOM, 0xFFFFCC44);
        }
        for(int cell = 0; cell < SmelteryMenu.VISIBLE; cell++) {
            int remaining = menu.progress(cell);
            var slot = menu.getSlot(cell);
            if(menu.requiredHeat(cell) > 0) {
                g.text(font, Component.literal("!"), leftPos + slot.x - 4, topPos + slot.y, 0xFFFFAA00, true);
                continue;
            }
            if(remaining == 0) continue;
            int bar = Math.clamp(1 + (100 - remaining) * 15 / 100, 1, 16);
            StationArt.draw(g, "smeltery", leftPos + slot.x - 4, topPos + slot.y + 16 - bar,
                menu.burnTicks() == 0 ? 179 : 176, 166 - bar, 3, bar);
        }
        if(!menu.formed()) {
            g.textWithWordWrap(font, menu.diagnostic(), leftPos + LIQUID_X + 2, topPos + 18, 49, 0xFF641810, false);
            if(isHovering(LIQUID_X, TOP, 52, 52, mouseX, mouseY)) {
                g.setTooltipForNextFrame(menu.diagnostic(), mouseX, mouseY);
            }
        }
        Segment hit = liquidAt(mouseX, mouseY);
        if(hit != null) {
            int amount = menu.amount(hit.metal());
            Component label = Component.translatable("gui.masterforge.smeltery.liquid_hint", name(hit.metal()), amount);
            if(hit.metal().hasIngotCast() && (InputConstants.isKeyDown(InputConstants.KEY_LSHIFT)
                    || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT))) {
                int ingot = community.masterforge.smeltery.MoltenFluids.INGOT;
                int block = hit.metal().basinVolume();
                int nugget = ingot / 9;
                int remainder = block > 0 ? amount % block : amount;
                label = Component.translatable("gui.masterforge.smeltery.units", name(hit.metal()),
                    block > 0 ? amount / block : 0, remainder / ingot, remainder % ingot / nugget, remainder % nugget);
            }
            var hint = Component.translatable("gui.masterforge.smeltery.view_" + (showList ? sortOrder : 3));
            g.setTooltipForNextFrame(label.copy().append("\n").append(hint), mouseX, mouseY);
        } else if(menu.formed() && isHovering(LIQUID_X, TOP, 52, 52, mouseX, mouseY)) {
            int used = 0;
            for(Metal metal : Metal.values()) used += menu.amount(metal);
            g.setTooltipForNextFrame(Component.translatable("gui.masterforge.smeltery.capacity_details",
                menu.capacity(), used, Math.max(0, menu.capacity() - used)), mouseX, mouseY);
        } else if(isHovering(FUEL_X, TOP, 12, 52, mouseX, mouseY)) {
            g.setTooltipForNextFrame(Component.translatable("gui.masterforge.smeltery.fuel", menu.fuel(), menu.fuelCapacity())
                .append("\n").append(Component.translatable("gui.masterforge.smeltery.mode_" + menu.fuelMode()))
                .append("\n").append(Component.translatable("gui.masterforge.smeltery.available", menu.fuelTemperature()))
                .append("\n").append(Component.translatable("gui.masterforge.smeltery.burn_ticks", menu.burnTicks()))
                .append("\n").append(Component.translatable("gui.masterforge.smeltery.fuel_temperature",
                    community.masterforge.smeltery.Melting.LAVA_TEMPERATURE,
                    community.masterforge.smeltery.Melting.BLAZING_BLOOD_TEMPERATURE)), mouseX, mouseY);
        }
    }

    private void drawInputs(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int rows = Math.clamp(menu.inputRows(), 1, SmelteryMenu.ROWS);
        int height = rows * 18;
        int gridWidth = SCROLL_X - 7;
        boolean scroll = menu.maxPage() > 0;
        int innerWidth = gridWidth + (scroll ? 12 : 0);
        // The four-column grid occupies the same menu coordinates with or without its scrollbar.
        int edgeX = innerWidth + 7;
        frame(g, 0, 0, 0, 0, 7, 7, 7, 7);
        frame(g, 7, 0, 7, 0, innerWidth, 7, 50, 7);
        frame(g, edgeX, 0, 57, 0, 7, 7, 7, 7);
        frame(g, 0, 7, 0, 7, 7, height, 7, 50);
        frame(g, edgeX, 7, 57, 7, 7, height, 7, 50);
        frame(g, 0, height + 7, 0, 57, 7, 7, 7, 7);
        frame(g, 7, height + 7, 7, 57, innerWidth, 7, 50, 7);
        frame(g, edgeX, height + 7, 57, 57, 7, 7, 7, 7);
        for(int i = 0; i < rows * SmelteryMenu.COLUMNS; i++) {
            var slot = menu.getSlot(i);
            StationArt.draw(g, "smeltery", leftPos + slot.x - 5, topPos + slot.y - 1,
                slot.isActive() ? 0 : 22, 166, 22, 18);
        }
        if(scroll) {
            frame(g, SCROLL_X, SCROLL_Y, 43, 7, 12, 1, 12, 1);
            frame(g, SCROLL_X, SCROLL_Y + 1, 43, 8, 12, height - 2, 12, 30);
            frame(g, SCROLL_X, SCROLL_Y + height - 1, 43, 38, 12, 1, 12, 1);
            int thumb = menu.page() * SCROLL_TRAVEL / menu.maxPage();
            boolean hover = draggingScrollbar || isHovering(SCROLL_X + 1, SCROLL_Y + 1 + thumb, 10, 15, mouseX, mouseY);
            frame(g, SCROLL_X + 1, SCROLL_Y + 1 + thumb, hover ? 27 : 7, 25, 10, 15, 10, 15);
        }
    }

    private void frame(GuiGraphicsExtractor g, int x, int y, int u, int v, int width, int height, int sw, int sh) {
        g.blit(RenderPipelines.GUI_TEXTURED, FRAME, leftPos + x, topPos + y, u, v, width, height, sw, sh, 64, 64);
    }

    private void drawFluid(GuiGraphicsExtractor g, SpriteId id, int x, int y, int width, int height, int color) {
        if(height <= 0) return;
        var sprite = minecraft.getAtlasManager().get(id);
        g.enableScissor(leftPos + x, topPos + y, leftPos + x + width, topPos + y + height);
        for(int dy = height - 16; dy > -16; dy -= 16) {
            for(int dx = 0; dx < width; dx += 16) {
                g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, leftPos + x + dx, topPos + y + dy, 16, 16, color);
            }
        }
        g.disableScissor();
    }

    @Override protected void extractLabels(GuiGraphicsExtractor g, int x, int y) {
        g.text(font, title, LIQUID_X, 6, 0xFF404040, false);
        g.text(font, playerInventoryTitle, LIQUID_X, 73, 0xFF404040, false);
    }

    @Override protected void extractTooltip(GuiGraphicsExtractor g, int x, int y) {
        if(menu.getCarried().isEmpty()) {
            for(int cell = 0; cell < SmelteryMenu.VISIBLE; cell++) {
                var slot = menu.getSlot(cell);
                int required = menu.requiredHeat(cell);
                if(required > 0 && slot.hasItem() && isHovering(slot.x - 4, slot.y, 20, 16, x, y)) {
                    var tip = new ArrayList<>(getTooltipFromContainerItem(slot.getItem()));
                    tip.add(menu.fuelTemperature() == 0
                        ? Component.translatable("gui.masterforge.smeltery.no_fuel")
                        : Component.translatable("gui.masterforge.smeltery.insufficient_heat", required, menu.fuelTemperature()));
                    g.setTooltipForNextFrame(font, tip, slot.getItem().getTooltipImage(), x, y);
                    return;
                }
            }
        }
        super.extractTooltip(g, x, y);
    }

    private static Component name(Metal metal) {
        return community.masterforge.smeltery.MoltenFluids.source(metal).getFluidType().getDescription();
    }
}
