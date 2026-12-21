package community.masterforge.client;

import community.masterforge.registry.ModDataComponents;
import community.masterforge.tool.ToolStacks;
import community.masterforge.MasterForge;
import community.masterforge.station.ToolStationMenu;
import community.masterforge.tool.ToolType;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.Rect2i;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;

public final class ToolStationScreen extends AbstractContainerScreen<ToolStationMenu> {
    private int selectorHeight;
    private float yaw, pitch, zoom = 1;
    private boolean rotating;

    private boolean previewHit(double x, double y) {
        return isHovering(179, 94, panelWidth(), 76, x, y) && (menu.mode()>0 || !previewTool().isEmpty());
    }

    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
        if(!rotating) return super.mouseDragged(event, dx, dy);
        yaw = (yaw + (float)dx * 2.5F) % 360;
        pitch = Math.clamp(pitch - (float)dy * 2, -90, 90);
        return true;
    }

    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        if(!rotating) return super.mouseReleased(event);
        rotating = false;
        return true;
    }

    @Override public boolean mouseScrolled(double x, double y, double sx, double sy) {
        if(!previewHit(x,y)) return super.mouseScrolled(x,y,sx,sy);
        zoom = Math.clamp(zoom + (float)sy*.12F, .55F, 2.5F);
        return true;
    }

    public ToolStationScreen(ToolStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 174);
    }

    @Override protected void init() {
        super.init();
        var name = new net.minecraft.client.gui.components.EditBox(font, leftPos + 70, topPos + 7, 98, 12,
            Component.translatable("gui.masterforge.station.name"));
        name.setBordered(false);
        name.setMaxLength(50);
        name.setResponder(value -> net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
            new community.masterforge.station.StationNamePayload(menu.containerId, value)));
        addRenderableWidget(name);
        if (menu.armorForge()) return;
        var types = ToolType.values();
        int visible = 0;
        for(int i = 0; i <= ToolStationMenu.LAST_ARMOR_MODE; i++) {
            if(i > 0 && i <= types.length && types[i - 1].requiresForge() && !menu.forge()) continue;
            int mode = i;
            int position = visible++;
            var stack = i == 0 ? Items.IRON_INGOT.getDefaultInstance() : i >= ToolStationMenu.FIRST_ARMOR_MODE
                ? ToolStationMenu.armorIcon(i) : ToolStacks.toolItem(types[i - 1]).getDefaultInstance();
            var icon = stack.copy();
            if(i>0) icon.set(ModDataComponents.COMPOSITION.get(), new community.masterforge.tool.ToolComposition(
                community.masterforge.tool.Material.IRON, community.masterforge.tool.Material.COBALT,
                community.masterforge.tool.Material.BRONZE));
            Component label = i == 0 ? Component.translatable("gui.masterforge.station.repair") : stack.getHoverName();
            var button = Button.builder(label, b -> {
                if(menu.clickMenuButton(minecraft.player, mode)) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, mode);
            }).bounds(leftPos - 108 + position % 5 * 22,
                topPos + 9 + position / 5 * 22, 18, 18).build(builder -> new Button(builder) {
                @Override protected void extractContents(GuiGraphicsExtractor g, int x, int y, float tick) {
                    int row = menu.forge() ? 198 : 180;
                    StationArt.choiceAt(g, getX(), getY(), menu.mode() == mode, isHoveredOrFocused(), row);
                    StationArt.draw(g, "toolstation", getX(), getY() - 2, menu.forge() ? 36 : 18, 176, 18, 2);
                    if(mode == 0) StationArt.draw(g, "icons", getX(), getY(), 54, 0, 18, 18);
                    else g.item(icon, getX() + 1, getY() + 1);
                }
            });
            button.setTooltip(Tooltip.create(label));
            addRenderableWidget(button);
        }
        selectorHeight = 27 + ((visible - 1) / 5) * 22;
    }

    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if(previewHit(event.x(),event.y()) && menu.getCarried().isEmpty()) {
            if(event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT || doubleClick) {
                zoom = 1; yaw = pitch = 0; rotating = false;
            } else if(event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) rotating = true;
            return true;
        }
        return (!menu.armorForge() && StationArt.clickTab(minecraft, menu.containerId, menu.stationTabs(), menu.activeTab(),
            leftPos + 4, topPos - 20, event)) || super.mouseClicked(event, doubleClick);
    }

    @Override public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
        super.extractBackground(g, mouseX, mouseY, tick);
        if (!menu.armorForge()) StationArt.tabs(g, leftPos + 4, topPos - 20, menu.stationTabs(), menu.activeTab(), mouseX, mouseY);
        StationArt.draw(g, "toolstation", leftPos, topPos, 0, 0, 176, 174);
        for(int i = 0; i < menu.visibleInputCount(); i++) {
            var slot = menu.getSlot(i);
            if (menu.mode()==0 && i==0)
                g.fill(leftPos+slot.x-3,topPos+slot.y-3,leftPos+slot.x+19,topPos+slot.y+19,0xFF8A672D);
            StationArt.slot(g, leftPos + slot.x, topPos + slot.y);
        }
        int beamY = menu.forge() ? 187 : 180;
        if (!menu.armorForge()) StationArt.draw(g, "toolstation", leftPos - 110, topPos, 0, beamY, 110, 7);
        var stack = previewTool();
        if(stack.getItem() instanceof community.masterforge.tool.ModularTool) {
            StationArt.infoPanel(g, leftPos + 179, topPos + 8, panelWidth(), menu.forge());
            StationArt.draw(g, "toolstation", leftPos + 179, topPos, 0, beamY, panelWidth(), 7);
            g.textWithWordWrap(font, stack.getHoverName(), leftPos + 186, topPos + 17, panelWidth() - 14, 0xFFF4DB9A, false);
            g.text(font, Component.translatable("tooltip.masterforge.durability",
                stack.getMaxDamage() - stack.getDamageValue(), stack.getMaxDamage()),
                leftPos + 186, topPos + 30, 0xFFFFFFFF, false);
            var composition = stack.get(ModDataComponents.COMPOSITION.get());
            if(composition != null) {
                var modifiers = community.masterforge.tool.ToolModifiers.of(stack);
                g.textWithWordWrap(font, modifiers.slots(stack, composition), leftPos + 186, topPos + 44, panelWidth() - 14, 0xFFFFFFFF, false);
                g.text(font, modifiers.abilitySlots(stack), leftPos + 186, topPos + 55, 0xFF91E8FF, false);
                var details = new java.util.ArrayList<Component>();
                if(menu.slotWarning()!=null) details.add(menu.slotWarning().copy().withStyle(net.minecraft.ChatFormatting.RED));
                modifiers.addTooltips(details::add);
                community.masterforge.tool.MaterialTraits.addTooltips(stack, composition, details::add);
                if(!details.isEmpty()) {
                    g.textWithWordWrap(font, details.getFirst(), leftPos + 186, topPos + 66, panelWidth() - 14, 0xFFFFFFFF, false);
                    if(isHovering(179, 44, panelWidth(), 40, mouseX, mouseY)) {
                        details.add(Component.translatable("gui.masterforge.slot_help"));
                        g.setComponentTooltipForNextFrame(font, details, mouseX, mouseY);
                    }
                }
            }
        }
        if (menu.armorForge() || menu.armorMode() || stack.getItem() instanceof community.masterforge.tool.ModularArmor) {
            StationArt.infoPanel(g, leftPos + 179, topPos + 8, panelWidth(), true);
            StationArt.draw(g, "toolstation", leftPos + 179, topPos, 0, beamY, panelWidth(), 7);
            var label = stack.isEmpty() && menu.armorMode() ? ToolStationMenu.armorIcon(menu.mode()).getHoverName()
                : stack.isEmpty() ? Component.translatable("screen.masterforge.forge_armor") : stack.getHoverName();
            g.textWithWordWrap(font, label, leftPos + 186, topPos + 17, panelWidth() - 14, 0xFFF4DB9A, false);
            var armorParts = stack.get(ModDataComponents.COMPOSITION.get());
            if (armorParts!=null) {
                var mods=community.masterforge.tool.ToolModifiers.of(stack);
                g.text(font,mods.slots(stack,armorParts),leftPos+186,topPos+34,0xFFFFFFFF,false);
                g.text(font,mods.abilitySlots(stack),leftPos+186,topPos+46,0xFF91E8FF,false);
                if(menu.slotWarning()!=null) g.textWithWordWrap(font,menu.slotWarning(),leftPos+186,topPos+60,panelWidth()-14,0xFFFF7777,false);
            } else g.textWithWordWrap(font, Component.translatable(menu.armorMode() ? "screen.masterforge.armor_parts_hint" : "screen.masterforge.forge_armor_hint"),
                leftPos + 186, topPos + 46, panelWidth() - 14, 0xFFFFFFFF, false);
        }
        boolean draft = stack.isEmpty() && menu.mode()>0;
        if(draft) stack = draftPreview();
        if(!stack.isEmpty()) {
            int x = leftPos + 179, y = topPos + 94;
            g.fill(x,y,x+panelWidth(),y+76,0xff745332);
            g.fill(x+1,y+1,x+panelWidth()-1,y+75,0xff25222a);
            StationPreview.draw(g,stack,x+(panelWidth()-72)/2,y+2,72,zoom,yaw,pitch);
            if(previewHit(mouseX,mouseY) && !rotating) {
                var lines = new java.util.ArrayList<Component>();
                lines.add(Component.translatable("gui.masterforge.preview.controls"));
                if(draft) lines.add(Component.translatable("gui.masterforge.preview.draft").withStyle(net.minecraft.ChatFormatting.GRAY));
                var composition = stack.get(ModDataComponents.COMPOSITION.get());
                if(composition!=null && !draft) {
                    var materials = Component.empty().append(composition.head().displayName()).append(" / ")
                        .append(composition.handle().displayName()).append(" / ").append(composition.binding().displayName());
                    composition.fourth().ifPresent(fourth -> materials.append(" / ").append(fourth.displayName()));
                    lines.add(materials);
                }
                for(int k=0;k<menu.visibleInputCount();k++) {
                    var old = menu.getSlot(k).getItem();
                    if(old.isEmpty() || old.getItem()!=stack.getItem() || old==stack) continue;
                    lines.add(Component.translatable("gui.masterforge.preview.compare"));
                    compare(lines, Component.translatable("gui.masterforge.preview.durability"), old.getMaxDamage(), stack.getMaxDamage());
                    if(stack.getItem() instanceof community.masterforge.tool.ModularTool tool) {
                        var a = old.get(ModDataComponents.COMPOSITION.get());
                        var b = stack.get(ModDataComponents.COMPOSITION.get());
                        if(a!=null && b!=null) {
                            var before = community.masterforge.tool.ToolModifiers.of(old);
                            var after = community.masterforge.tool.ToolModifiers.of(stack);
                            compare(lines,Component.translatable("gui.masterforge.preview.attack"),before.attack(tool.type.attack(a)),after.attack(tool.type.attack(b)));
                            compare(lines,Component.translatable("gui.masterforge.preview.mining"),before.miningSpeed(tool.type.miningSpeed(a)),after.miningSpeed(tool.type.miningSpeed(b)));
                            compare(lines,Component.translatable("gui.masterforge.preview.speed"),before.attackSpeed(tool.type),after.attackSpeed(tool.type));
                        }
                    } else if(stack.getItem() instanceof community.masterforge.tool.ModularArmor) {
                        for(var attr : java.util.List.of(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR,
                                net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS,
                                net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)) {
                            compare(lines,Component.translatable(attr.value().getDescriptionId()),
                                    armorValue(old,attr),armorValue(stack,attr));
                        }
                    }
                    break;
                }
                g.setComponentTooltipForNextFrame(font,lines,mouseX,mouseY);
            }
        }
        if(menu.mode() > 0) {
            ToolType type = menu.armorMode() ? null : ToolType.values()[menu.mode() - 1];
            if(draft && type != null) {
                StationArt.infoPanel(g, leftPos + 179, topPos + 8, panelWidth(), menu.forge());
                StationArt.draw(g, "toolstation", leftPos + 179, topPos, 0, beamY, panelWidth(), 7);
                g.text(font, ToolStacks.toolItem(type).getDefaultInstance().getHoverName(), leftPos + 186, topPos + 17, 0xFFF4DB9A, false);
                g.textWithWordWrap(font, Component.translatable("gui.masterforge.station.tool." + type.id),
                    leftPos + 186, topPos + 34, panelWidth() - 14, 0xFFFFFFFF, false);
            }
            var kinds = type == null ? community.masterforge.tool.ModularArmor.PARTS : type.parts;
            for(int i = 0; i < menu.visibleInputCount(); i++) {
                var slot = menu.getSlot(i);
                if(!slot.hasItem()) {
                    var texture = Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "textures/gui/parts/" + kinds.get(i).id() + ".png");
                    g.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos + slot.x, topPos + slot.y,
                        0, 0, 16, 16, 16, 16, 0xBFFFFFFF);
                }
            }
        }
    }

    // Drafts are client-only stacks. Never write a hypothetical composition to a menu slot.
    private net.minecraft.world.item.ItemStack draftPreview() {
        var type = menu.armorMode() ? null : ToolType.values()[menu.mode()-1];
        var kinds = type==null ? community.masterforge.tool.ModularArmor.PARTS : type.parts;
        var materials = new community.masterforge.tool.Material[kinds.size()];
        for(int i=0;i<menu.visibleInputCount();i++) {
            var stack = menu.getSlot(i).getItem();
            if(!(stack.getItem() instanceof community.masterforge.tool.ToolPartItem part)) continue;
            for(int k=0;k<materials.length;k++) {
                if(kinds.get(k)!=part.kind || materials[k]!=null) continue;
                materials[k]=community.masterforge.tool.ToolPartItem.materialOf(stack,part.material);
                break;
            }
        }
        for(int k=0;k<materials.length;k++) if(materials[k]==null) materials[k]=community.masterforge.tool.Material.STONE;
        var preview = type==null ? ToolStationMenu.armorIcon(menu.mode()) : ToolStacks.toolItem(type).getDefaultInstance();
        var parts = type==null ? new community.masterforge.tool.ToolComposition(materials[0],materials[2],materials[1])
            : type==ToolType.BOLT ? type.composition(materials[1],community.masterforge.tool.Material.WOOD,materials[0])
            : new community.masterforge.tool.ToolComposition(materials[1],materials[0],materials.length>2?materials[2]:materials[0]);
        if(materials.length>3) parts=parts.withFourth(materials[3]);
        preview.set(ModDataComponents.COMPOSITION.get(),parts);
        return preview;
    }

    private static float armorValue(net.minecraft.world.item.ItemStack stack,
            net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
        var modifiers = stack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
                net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        return (float) modifiers.modifiers().stream().filter(entry -> entry.attribute().equals(attribute))
                .mapToDouble(entry -> entry.modifier().amount()).sum();
    }

    private static void compare(List<Component> lines, Component stat, float a, float b) {
        var fmt = net.minecraft.world.item.component.ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT;
        lines.add(stat.copy().append("  " + fmt.format(a) + " → " + fmt.format(b))
            .withStyle(b>a ? net.minecraft.ChatFormatting.GREEN : b<a ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.GRAY));
    }

    public List<Rect2i> jeiExtraAreas() {
        var areas = new java.util.ArrayList<Rect2i>();
        if (!menu.armorForge()) areas.add(new Rect2i(leftPos - 110, topPos, 110, selectorHeight));
        if(menu.armorForge() || menu.mode() != 0 || !previewTool().isEmpty()) {
            areas.add(new Rect2i(leftPos + 179, topPos, panelWidth(), 171));
        }
        return areas;
    }

    private int panelWidth() { return Math.clamp(width - leftPos - 179, 80, 125); }

    private net.minecraft.world.item.ItemStack previewTool() {
        var output = menu.getSlot(menu.inputCount()).getItem();
        if(!output.isEmpty() || menu.mode() != 0) return output;
        for(int slot = 0; slot < menu.visibleInputCount(); slot++) {
            var input = menu.getSlot(slot).getItem();
            if(input.getItem() instanceof community.masterforge.tool.ModularTool
                || input.getItem() instanceof community.masterforge.tool.ModularArmor) return input;
        }
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    @Override protected void extractLabels(GuiGraphicsExtractor g, int x, int y) {
        g.text(font, title, 8, 7, 0xFF404040, false);
        g.text(font, playerInventoryTitle, 8, 80, 0xFF404040, false);
    }
}
