package community.masterforge.tool;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public record GuideTrait(Component name, Component description, int color) {
    private static final int[] DEFAULT_COLORS = {
        0x735011, 0x94362B, 0x634289, 0x255C89, 0x246B63, 0x396724, 0x8B3E68, 0x504C64
    };

    static GuideTrait builtin(String id, Object... arguments) {
        int color = switch (id) {
            case "ecological" -> 0x38642C;
            case "cheap" -> 0x61594B;
            case "cheapskate" -> 0x78643C;
            case "crude" -> 0x8B3E32;
            case "fractured" -> 0x736039;
            case "splintering" -> 0x885631;
            case "magnetic" -> 0x3F5B75;
            case "squeaky" -> 0x77600C;
            case "writable" -> 0x54536D;
            case "prickly" -> 0x426617;
            case "spiky" -> 0x236848;
            case "established" -> 0x9C491E;
            case "dense" -> 0x80541C;
            case "slimey" -> 0x407326;
            case "superheat" -> 0xA43D16;
            case "flammable" -> 0xA23027;
            case "alien" -> 0x68538C;
            case "enderference" -> 0x51366E;
            case "autosmelt" -> 0x994416;
            case "tasty" -> 0x97475A;
            case "baconlicious" -> 0x9D3C46;
            case "unnatural" -> 0x6A438A;
            case "duritae" -> 0x584584;
            case "crumbling" -> 0x81576E;
            case "duritos" -> 0x554271;
            case "aquadynamic" -> 0x246773;
            case "jagged" -> 0x526058;
            case "hellish" -> 0x8C302E;
            case "aridiculous" -> 0x86551B;
            case "momentum" -> 0x2B558C;
            case "lightweight" -> 0x1D6488;
            case "stonebound" -> 0x72513A;
            case "insatiable" -> 0x773B80;
            case "coldblooded" -> 0x593D90;
            case "splitting" -> 0x726237;
            case "hovering" -> 0x976019;
            case "breakable" -> 0x5C682A;
            case "freezing" -> 0x245F7B;
            case "endspeed" -> 0x635774;
            default -> defaultColor(id);
        };
        String key = "trait.masterforge." + id;
        return new GuideTrait(Component.translatable(key + ".name"),
            Component.translatable(key + ".description", arguments), color);
    }

    static int defaultColor(String name) {
        return DEFAULT_COLORS[Math.floorMod(name.hashCode(), DEFAULT_COLORS.length)];
    }

    GuideTrait withLevel(int level) {
        return new GuideTrait(leveledName(name, level), description, color);
    }

    MutableComponent coloredName() {
        return name.copy().withColor(color);
    }

    MutableComponent tooltip() {
        var coloredName = coloredName();
        if (description.equals(Component.empty())) return coloredName;
        return Component.translatable("tooltip.masterforge.trait_description", coloredName, description)
            .withStyle(ChatFormatting.GRAY);
    }

    static MutableComponent leveledName(Component name, int level) {
        var label = name.copy();
        if (level > 10) return label.append(" " + level);
        if (level > 1) label.append(" ").append(Component.translatable("enchantment.level." + level));
        return label;
    }
}
