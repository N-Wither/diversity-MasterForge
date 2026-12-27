package community.masterforge.tool;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ObjIntConsumer;

/** Same part eligibility, level and ordering for item tooltips, guide entries and gameplay. */
final class BuiltinTraits {
    private enum Role { STANDARD, HEAD, BOTH }
    private record Rule(Role role, String id, int headLevel) {}
    private static final Map<Material, List<Rule>> RULES = new IdentityHashMap<>();

    static {
        add(Material.WOOD, Role.STANDARD, "ecological");
        add(Material.STONE, Role.HEAD, "cheapskate");
        add(Material.STONE, Role.STANDARD, "cheap");
        add(Material.BONE, Role.STANDARD, "fractured");
        add(Material.BONE, Role.HEAD, "splintering");
        add(Material.SPONGE, Role.STANDARD, "squeaky");
        add(Material.PAPER, Role.BOTH, "writable");
        add(Material.CACTUS, Role.HEAD, "prickly");
        add(Material.CACTUS, Role.STANDARD, "spiky");
        add(Material.COPPER, Role.STANDARD, "established");
        add(Material.BRONZE, Role.STANDARD, "dense");
        add(Material.SLIME, Role.STANDARD, "slimey");
        add(Material.BLUESLIME, Role.STANDARD, "slimey");
        add(Material.MAGMASLIME, Role.HEAD, "superheat");
        add(Material.MAGMASLIME, Role.STANDARD, "flammable");
        add(Material.ENDSTONE, Role.HEAD, "alien");
        add(Material.ENDSTONE, Role.BOTH, "enderference");
        add(Material.FIREWOOD, Role.STANDARD, "autosmelt");
        add(Material.PIGIRON, Role.STANDARD, "tasty");
        add(Material.PIGIRON, Role.HEAD, "baconlicious");
        add(Material.KNIGHTSLIME, Role.STANDARD, "unnatural");
        add(Material.KNIGHTSLIME, Role.STANDARD, "duritae");
        add(Material.KNIGHTSLIME, Role.HEAD, "crumbling");
        add(Material.OBSIDIAN, Role.STANDARD, "duritos");
        add(Material.PRISMARINE, Role.STANDARD, "aquadynamic");
        add(Material.PRISMARINE, Role.HEAD, "jagged");
        add(Material.FLINT, Role.HEAD, "jagged");
        add(Material.NETHERRACK, Role.STANDARD, "hellish");
        add(Material.NETHERRACK, Role.HEAD, "aridiculous");
        add(Material.COBALT, Role.HEAD, "momentum");
        add(Material.COBALT, Role.STANDARD, "lightweight");
        add(Material.STONE, Role.HEAD, "stonebound");
        add(Material.MANYULLYN, Role.HEAD, "insatiable");
        add(Material.MANYULLYN, Role.STANDARD, "coldblooded");
        add(Material.IRON, Role.BOTH, "magnetic");
        add(Material.FLINT, Role.BOTH, "crude");
        RULES.replaceAll((material, rules) -> List.copyOf(rules));
    }

    private static void add(Material material, Role role, String id) {
        int headLevel = switch(id) {
            case "magnetic", "crude", "writable" -> 2;
            default -> 1;
        };
        RULES.computeIfAbsent(material, ignored -> new ArrayList<>()).add(new Rule(role, id, headLevel));
    }

    static void visit(Material material, boolean standard, boolean head, ObjIntConsumer<String> output) {
        var rules = RULES.get(material);
        if(rules == null) return;
        for(var rule : rules) {
            boolean applies = switch(rule.role) {
                case STANDARD -> standard;
                case HEAD -> head;
                case BOTH -> standard || head;
            };
            if(applies) output.accept(rule.id, head ? rule.headLevel : 1);
        }
    }
}
