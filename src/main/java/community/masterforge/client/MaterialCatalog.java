package community.masterforge.client;

import com.mojang.blaze3d.platform.InputConstants;
import community.masterforge.registry.ModGuidebookPages;
import community.masterforge.tool.Material;
import community.masterforge.tool.MaterialTraits;
import community.masterforge.tool.PackMaterial;
import community.masterforge.tool.ProjectileMaterials;
import community.masterforge.tool.ToolPartItem.Kind;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Stream;
import net.aquiferic.diversitycore.client.screen.GuidebookScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

final class MaterialCatalog {
    private static final int ROWS = 2;
    private static final int SLOT_SIZE = 26;
    private static final int INK = 0xFF372710;
    private static final int BORDER = 0xFF896315;
    private static final int PAPER = 0xFFFFF1C8;
    private static final String KEY = "book.masterforge.material_catalog.";
    private static final Map<GuidebookScreen, MaterialCatalog> SCREENS = new WeakHashMap<>();

    private record Entry(Material material, ItemStack icon) {}
    private record Control(ScreenRectangle bounds, Runnable press) {}
    private record Cell(Component text, int color, Component tooltip) {
        Cell(Component text) {
            this(text, INK, null);
        }
    }
    private record Row(Component label, List<Cell> values) {}
    private record TextRun(FormattedCharSequence text, int x, int y, Cell cell) {}
    private record TableRow(int y, int height, List<TextRun> text) {}
    private record Table(List<TableRow> rows, int height) {}

    private final List<Entry> entries;
    private final List<Control> controls = new ArrayList<>();
    private final Map<Material, List<Row>> traitRows = new HashMap<>();
    private int selected;
    private int scroll;
    private int maxScroll;
    private ScreenRectangle detailBounds;
    private static int mouseX;
    private static int mouseY;

    private MaterialCatalog() {
        var level = Minecraft.getInstance().level;
        var packed = level == null ? Stream.<Material>empty() : PackMaterial.definitions(level.registryAccess())
            .sorted(java.util.Comparator.comparing(holder -> holder.key().identifier()))
            .map(holder -> Material.fromPack(holder.key().identifier(), holder.value()));
        entries = Stream.concat(Arrays.stream(Material.values()), packed)
            .map(material -> new Entry(material, material.ingredients().findFirst().orElse(ItemStack.EMPTY)))
            .toList();
    }

    static void register() {
        GuidebookScreen.registerPageRenderer(ModGuidebookPages.MATERIAL_CATALOG, (page, graphics, x, y, width, height) -> {
            if (Minecraft.getInstance().gui.screen() instanceof GuidebookScreen screen) {
                SCREENS.computeIfAbsent(screen, ignored -> new MaterialCatalog()).render(graphics, x, y, width, height);
            }
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Render.Pre event) -> {
            if (!(event.getScreen() instanceof GuidebookScreen screen)) return;
            var catalog = SCREENS.get(screen);
            if (catalog != null) {
                catalog.controls.clear();
                catalog.detailBounds = null;
            }
            mouseX = event.getMouseX();
            mouseY = event.getMouseY();
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.MouseButtonPressed.Pre event) -> {
            var catalog = SCREENS.get(event.getScreen());
            if (catalog == null || event.getButton() != InputConstants.MOUSE_BUTTON_LEFT) return;
            for (var control : catalog.controls) {
                if (control.bounds().containsPoint((int) Math.floor(event.getMouseX()), (int) Math.floor(event.getMouseY()))) {
                    control.press().run();
                    event.setCanceled(true);
                    break;
                }
            }
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.MouseScrolled.Pre event) -> {
            var catalog = SCREENS.get(event.getScreen());
            if (catalog == null || catalog.detailBounds == null || catalog.maxScroll == 0
                || !catalog.detailBounds.containsPoint((int) Math.floor(event.getMouseX()), (int) Math.floor(event.getMouseY()))) return;
            catalog.scroll = Math.clamp(catalog.scroll - (int) Math.round(event.getScrollDeltaY() * 18), 0, catalog.maxScroll);
            event.setCanceled(true);
        });
    }

    private void render(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        if (width < 44 || height < 25 + SLOT_SIZE * ROWS) return;
        var font = Minecraft.getInstance().font;
        int columns = width / SLOT_SIZE;
        int pageSize = columns * ROWS;
        int page = selected / pageSize;
        int pages = Math.ceilDiv(entries.size(), pageSize);
        int gridWidth = SLOT_SIZE * columns;
        int left = x + (width - gridWidth) / 2;
        arrow(graphics, x, y, "←", page - 1, pages, pageSize);
        arrow(graphics, x + width - 20, y, "→", page + 1, pages, pageSize);
        var pageLabel = Component.translatable(KEY + "page", page + 1, pages);
        graphics.text(font, pageLabel, x + (width - font.width(pageLabel)) / 2, y + 5, INK, false);

        int start = page * pageSize;
        int gridY = y + 22;
        for (int slot = 0; slot < pageSize; slot++) {
            int index = start + slot;
            int sx = left + slot % columns * SLOT_SIZE;
            int sy = gridY + slot / columns * SLOT_SIZE;
            var bounds = new ScreenRectangle(sx, sy, SLOT_SIZE, SLOT_SIZE);
            boolean filled = index < entries.size();
            boolean hovered = filled && bounds.containsPoint(mouseX, mouseY);
            box(graphics, sx, sy, SLOT_SIZE, SLOT_SIZE, index == selected ? 0xFFE1BC6C : hovered ? 0xFFF5D895 : PAPER);
            if (!filled) continue;
            var entry = entries.get(index);
            if (entry.icon().isEmpty()) {
                graphics.fill(sx + SLOT_SIZE / 4, sy + SLOT_SIZE / 4, sx + SLOT_SIZE * 3 / 4, sy + SLOT_SIZE * 3 / 4,
                    0xFF000000 | entry.material().color);
            } else {
                graphics.item(entry.icon(), sx + (SLOT_SIZE - 16) / 2, sy + (SLOT_SIZE - 16) / 2);
            }
            if (hovered) graphics.setTooltipForNextFrame(font, entry.material().displayName(), mouseX, mouseY);
            controls.add(new Control(bounds, () -> select(index)));
        }
        int detailsY = gridY + SLOT_SIZE * ROWS + 6;
        if (detailsY < y + height) {
            renderDetails(graphics, entries.get(selected).material(), x, detailsY, width, y + height - detailsY);
        }
    }

    private void arrow(GuiGraphicsExtractor graphics, int x, int y, String label, int targetPage, int pages, int pageSize) {
        var bounds = new ScreenRectangle(x, y, 20, 17);
        boolean enabled = targetPage >= 0 && targetPage < pages;
        boolean hovered = enabled && bounds.containsPoint(mouseX, mouseY);
        box(graphics, x, y, 20, 17, hovered ? 0xFFF5D895 : PAPER);
        graphics.text(Minecraft.getInstance().font, label, x + 6, y + 4, enabled ? INK : 0xFF9C8A68, false);
        if (enabled) controls.add(new Control(bounds, () -> select(targetPage * pageSize)));
    }

    private void select(int index) {
        selected = index;
        scroll = 0;
        controls.clear();
        detailBounds = null;
    }

    private void renderDetails(GuiGraphicsExtractor graphics, Material material, int x, int y, int width, int height) {
        var font = Minecraft.getInstance().font;
        int nameHeight = font.lineHeight + 4;
        graphics.text(font, font.split(material.displayName(), width).getFirst(), x, y, INK, false);
        if (height <= nameHeight) return;
        y += nameHeight;
        height -= nameHeight;

        int separatorGap = 4;
        int tablesWidth = width - 5 - (separatorGap * 2 + 1);
        int statsWidth = tablesWidth * 47 / 100;
        int traitsWidth = tablesWidth - statsWidth;
        int dividerX = x + statsWidth + separatorGap;
        var stats = layoutTable(font, statsWidth, statsWidth * 7 / 10, statsRows(material));
        var traits = layoutTable(font, traitsWidth, traitsWidth * 2 / 5,
            traitRows.computeIfAbsent(material, MaterialCatalog::traitsRows));
        int contentHeight = Math.max(stats.height(), traits.height());
        detailBounds = new ScreenRectangle(x, y, width, height);
        maxScroll = Math.max(0, contentHeight - height);
        scroll = Math.min(scroll, maxScroll);
        graphics.enableScissor(x, y, x + width, y + height);
        try {
            int top = y - scroll;
            drawTable(graphics, font, stats, x, top, statsWidth);
            graphics.fill(dividerX, top, dividerX + 1, top + contentHeight, BORDER);
            drawTable(graphics, font, traits, dividerX + separatorGap + 1, top, traitsWidth);
        } finally {
            graphics.disableScissor();
        }
        if (maxScroll > 0) {
            int thumb = Math.max(1, height * height / contentHeight);
            int top = y + (height - thumb) * scroll / maxScroll;
            graphics.fill(x + width - 3, top, x + width - 1, top + thumb, BORDER);
        }
    }

    private static List<Row> statsRows(Material material) {
        var rows = new ArrayList<Row>();
        rows.add(header("metric", "value"));
        if (material.structural()) {
            rows.add(stat("head_durability", material.headDurability));
            rows.add(stat("mining_speed", material.speed));
            rows.add(stat("attack", material.attack));
            rows.add(stat("handle_multiplier", "×" + material.handleMultiplier));
            rows.add(stat("handle_bonus", material.handleDurability));
            rows.add(stat("binding_bonus", material.extraDurability));
        }
        if (Kind.BOWSTRING.supports(material)) rows.add(stat("bowstring_efficiency", "100%"));
        if (Kind.ARROW_SHAFT.supports(material)) {
            var shaft = ProjectileMaterials.shaft(material);
            rows.add(stat("shaft_durability", Math.round(shaft.multiplier() * 100) + "%"));
            rows.add(stat("bonus_rounds", shaft.bonusRounds()));
        }
        if (Kind.FLETCHING.supports(material)) {
            var fletching = ProjectileMaterials.fletching(material);
            rows.add(stat("fletching_accuracy", Math.round(fletching.accuracy() * 100) + "%"));
            rows.add(stat("fletching_durability", Math.round(fletching.multiplier() * 100) + "%"));
        }
        return rows;
    }

    private static List<Row> traitsRows(Material material) {
        var rows = new ArrayList<Row>();
        rows.add(header("part", "trait"));
        for (var group : MaterialTraits.guideTraitsByPart(material)) {
            var values = group.traits().stream()
                .map(trait -> new Cell(trait.name(), 0xFF000000 | trait.color(), trait.description())).toList();
            if (values.isEmpty()) {
                values = List.of(new Cell(group.supported() ? Component.translatable(KEY + "no_traits") : Component.literal("—")));
            }
            rows.add(new Row(group.role().label(), values));
        }
        return rows;
    }

    private static Row header(String label, String value) {
        return new Row(Component.translatable(KEY + label).withStyle(net.minecraft.ChatFormatting.BOLD),
            List.of(new Cell(Component.translatable(KEY + value).withStyle(net.minecraft.ChatFormatting.BOLD))));
    }

    private static Row stat(String label, Object value) {
        return new Row(Component.translatable(KEY + label), List.of(new Cell(Component.literal(value.toString()))));
    }

    private static Table layoutTable(Font font, int width, int valueX, List<Row> rows) {
        int lineHeight = font.lineHeight + 2;
        int top = 0;
        var positionedRows = new ArrayList<TableRow>();
        int valueWidth = Math.max(1, width - valueX - 4);
        for (var row : rows) {
            var text = new ArrayList<TextRun>();
            var labels = font.split(row.label(), Math.max(1, valueX - 8));
            int labelY = 3;
            for (var label : labels) {
                text.add(new TextRun(label, 4, labelY, new Cell(row.label())));
                labelY += lineHeight;
            }

            int offsetX = 0;
            int valueY = 3;
            for (var cell : row.values()) {
                var lines = font.split(cell.text(), valueWidth);
                int firstWidth = font.width(lines.getFirst());
                if (offsetX > 0 && (lines.size() > 1 || offsetX + firstWidth > valueWidth)) {
                    offsetX = 0;
                    valueY += lineHeight;
                }
                for (int line = 0; line < lines.size(); line++) {
                    if (line > 0) {
                        offsetX = 0;
                        valueY += lineHeight;
                    }
                    var display = lines.get(line);
                    text.add(new TextRun(display, valueX + offsetX, valueY, cell));
                    offsetX += font.width(display) + 8;
                }
            }
            int rowHeight = Math.max(labelY, valueY + lineHeight) + 2;
            positionedRows.add(new TableRow(top, rowHeight, text));
            top += rowHeight;
        }
        return new Table(positionedRows, top);
    }

    private static void drawTable(GuiGraphicsExtractor graphics, Font font, Table table, int x, int y, int width) {
        for (int index = 0; index < table.rows().size(); index++) {
            var row = table.rows().get(index);
            int top = y + row.y();
            if (index == 0 || index % 2 == 0) {
                graphics.fill(x, top, x + width, top + row.height(), index == 0 ? 0x30896315 : 0x16896315);
            }
            for (var run : row.text()) {
                int tx = x + run.x();
                int ty = top + run.y();
                graphics.text(font, run.text(), tx, ty, run.cell().color(), false);
                var tooltip = run.cell().tooltip();
                if (tooltip != null && graphics.containsPointInScissor(mouseX, mouseY)
                    && new ScreenRectangle(tx, ty, font.width(run.text()), font.lineHeight).containsPoint(mouseX, mouseY)
                    && !tooltip.getString().isEmpty()) {
                    graphics.setTooltipForNextFrame(font.split(tooltip, 220), mouseX, mouseY);
                }
            }
        }
    }

    private static void box(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + height, BORDER);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, color);
    }
}
