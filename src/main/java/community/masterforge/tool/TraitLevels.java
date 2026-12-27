package community.masterforge.tool;

/** Caps apply after adding contributions from distinct parts and equipped items. */
final class TraitLevels {
    private TraitLevels() {}

    static int limit(String id, int level) {
        int maxLevel = switch (id) {
            case "xp_mend", "collect", "vein", "autosmelt", "squeaky", "alien",
                 "hovering", "breakable", "freezing", "endspeed", "splitting" -> 1;
            case "guard_always", "guard_projectile", "guard_magic", "guard_fall",
                 "guard_explosion", "guard_melee", "guard_fire" -> 80;
            default -> Integer.MAX_VALUE;
        };
        return Math.min(level, maxLevel);
    }
}
