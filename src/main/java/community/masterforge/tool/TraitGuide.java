package community.masterforge.tool;

import community.masterforge.tool.MaterialTraits.PartRole;
import community.masterforge.tool.MaterialTraits.PartTraits;
import community.masterforge.tool.MaterialTraits.Sources;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;

final class TraitGuide {
    private static final java.util.List<java.util.function.Function<Material, java.util.List<Component>>> GUIDE_TRAITS =
        new java.util.ArrayList<>();

    public static void registerGuideTraits(java.util.function.Function<Material, java.util.List<Component>> provider) {
        GUIDE_TRAITS.add(provider);
    }

    static List<GuideTrait> guideTraits(Material material) {
        var result = new ArrayList<GuideTrait>();
        var traits = new Sources(new ToolComposition(material, material, material), null, null, false);
        var source = material.traitSource();
        addBuiltin(source, traits.has(source), traits.head(source), result::add);
        addShaftTraits(candidate -> material == candidate, key -> result.add(GuideTrait.builtin(key)));
        material.packTraits().map(PackTrait::guideTrait).forEach(result::add);
        addProvidedGuideTraits(material, result);
        return result;
    }

    private static void addBuiltin(Material source, boolean standard, boolean head, Consumer<GuideTrait> output) {
        BuiltinTraits.visit(source, standard, head, (key, rank) ->
            output.accept(GuideTrait.builtin(key, rank * 5).withLevel(rank)));
    }

    public static List<PartTraits> guideTraitsByPart(Material material) {
        var shared = new ArrayList<GuideTrait>();
        addProvidedGuideTraits(material, shared);
        var rows = new ArrayList<PartTraits>();
        for (var role : PartRole.values()) {
            var supported = EnumSet.noneOf(ToolPartItem.Kind.class);
            var traits = new LinkedHashMap<GuideTrait, EnumSet<ToolPartItem.Kind>>();
            for (var type : ToolType.values()) {
                for (var part : type.parts) {
                    if (PartRole.of(type, part) != role || !part.supports(material)) continue;
                    supported.add(part);
                    addPartGuideTraits(material, type, part,
                        trait -> traits.computeIfAbsent(trait, ignored -> EnumSet.noneOf(ToolPartItem.Kind.class)).add(part));
                }
            }
            for (var part : ModularArmor.PARTS) {
                if (!part.name().equals(role.name()) || !part.supports(material)) continue;
                supported.add(part);
                addArmorTraits(material, part, t -> traits.computeIfAbsent(t,
                    ignored -> EnumSet.noneOf(ToolPartItem.Kind.class)).add(part));
            }
            var entries = new ArrayList<GuideTrait>();
            traits.forEach((trait, parts) -> {
                if (parts.equals(supported)) {
                    entries.add(trait);
                } else {
                    var partNames = ComponentUtils.formatList(parts,
                        part -> Component.translatable("part.masterforge." + part.id()));
                    var description = trait.description().copy().append("\n")
                        .append(Component.translatable("book.masterforge.material_catalog.applies_to", partNames));
                    entries.add(new GuideTrait(trait.name(), description, trait.color()));
                }
            });
            if (!supported.isEmpty()) entries.addAll(shared);
            rows.add(new PartTraits(role, !supported.isEmpty(), List.copyOf(entries)));
        }
        return rows;
    }

    private static String armorSlot(ToolPartItem.Kind part) {
        return switch(part) {
            case ARMOR_CORE -> "head";
            case ARMOR_LINING -> "handle";
            case ARMOR_PLATE -> "binding";
            default -> null;
        };
    }

    private static void addArmorTraits(Material material, ToolPartItem.Kind part, Consumer<GuideTrait> output) {
        PackTrait.on(material, armorSlot(part), part).map(PackTrait::guideTrait).forEach(output);
        boolean core = part == ToolPartItem.Kind.ARMOR_CORE;
        var source = material.traitSource();
        addBuiltin(source, !core || !Sources.overridesDefaultOnHead(source), core, output);
    }

    static void addPartNames(Material material, ToolPartItem.Kind part, Consumer<Component> output) {
        // A part can occur in several tools, or twice in the same tool.
        var names = new java.util.LinkedHashSet<Component>();
        for (var type : ToolType.values()) {
            if (type.accepts(part)) addPartGuideTraits(material, type, part, trait -> names.add(trait.coloredName()));
        }
        if (armorSlot(part) != null) addArmorTraits(material, part, trait -> names.add(trait.coloredName()));
        names.forEach(output);
    }

    private static void addPartGuideTraits(Material material, ToolType type, ToolPartItem.Kind part, Consumer<GuideTrait> output) {
        for (int index = 0; index < type.parts.size(); index++) {
            if (type.parts.get(index) == part) {
                String slot = PackTrait.slot(index);
                PackTrait.on(material, slot, part).map(PackTrait::guideTrait).forEach(output);
            }
        }
        var source = material.traitSource();
        addBuiltin(source, MaterialTraits.defaultPart(type, part, source), type.isHeadPart(part), output);
        if (part == ToolPartItem.Kind.ARROW_SHAFT) {
            addShaftTraits(candidate -> material == candidate, key -> output.accept(GuideTrait.builtin(key).withLevel(1)));
        }
    }

    private static void addProvidedGuideTraits(Material material, List<GuideTrait> output) {
        // Older providers supply a single preformatted line.
        GUIDE_TRAITS.forEach(provider -> provider.apply(material).forEach(line -> {
            var parts = line.getString().split("[:：]| · ", 2);
            String name = parts[0].strip();
            var description = parts.length > 1 ? Component.literal(parts[1].strip()) : Component.empty();
            output.add(new GuideTrait(Component.literal(name), description, GuideTrait.defaultColor(name)));
        }));
    }

    static void addShaftTraits(Predicate<Material> has, Consumer<String> output) {
        if(has.test(Material.BONE)) output.accept("splitting");
        if(has.test(Material.BLAZE)) output.accept("hovering");
        if(has.test(Material.REED)) output.accept("breakable");
        if(has.test(Material.ICE)) output.accept("freezing");
        if(has.test(Material.END_ROD)) output.accept("endspeed");
    }

}
