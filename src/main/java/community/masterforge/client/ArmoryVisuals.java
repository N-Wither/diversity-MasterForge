package community.masterforge.client;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import community.masterforge.tool.Material;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Only palette data is cached. Stack state and client resources never enter the cache. */
final class ArmoryVisuals {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue TEXTURES, ANIMATION, GLOW, DAMAGE, ARMOR, PARTICLES, TRAILS, COMPACT;
    static final ModConfigSpec.ConfigValue<String> STYLE;
    static {
        var config = new ModConfigSpec.Builder();
        config.push("visual");
        TEXTURES = config.define("materialPatterns", true);
        ANIMATION = config.define("animatedMaterials", true);
        GLOW = config.define("emissiveTextures", true);
        DAMAGE = config.define("damageAppearance", true);
        ARMOR = config.define("armorEffects", true);
        PARTICLES = config.define("materialParticles", true);
        COMPACT = config.define("compactDistantItems", true);
        TRAILS = config.define("weaponTrails", false);
        STYLE = config.define("armorStyle", "medium", v -> "light".equals(v) || "medium".equals(v) || "heavy".equals(v));
        config.pop();
        SPEC = config.build();
    }

    enum Pattern { METAL, GRAIN, STONE, CRYSTAL, GEL, EMBER, FIBRE, BONE }
    record Finish(Pattern pattern, int shadow, int base, int highlight, int edge, int glow, int period, int opacity) {}
    private static final Map<Material, Finish> CACHE = new java.util.LinkedHashMap<>(64, .75F, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Material, Finish> entry) { return size() > 256; }
    };
    private static Map<String, Finish> overrides = Map.of();

    private static boolean classic;

    static boolean classic() { return classic; }

    static void reload(ResourceManager manager) {
        classic = false;
        var style = manager.getResource(net.minecraft.resources.Identifier.fromNamespaceAndPath("masterforge","armory/style.json"));
        if (style.isPresent()) {
            try (var reader = style.get().openAsReader()) {
                classic = JsonParser.parseReader(reader).getAsJsonObject().get("classic").getAsBoolean();
            } catch (Exception ex) {
                LogUtils.getLogger().warn("Invalid armory style", ex);
            }
        }
        var next = new HashMap<String, Finish>();
        manager.listResources("armory/materials", id -> id.getPath().endsWith(".json")).forEach((id, resource) -> {
            try(var reader = resource.openAsReader()) {
                var obj = JsonParser.parseReader(reader).getAsJsonObject();
                String path = id.getPath().substring("armory/materials/".length(), id.getPath().length()-5);
                var finish = new Finish(Pattern.valueOf(obj.get("pattern").getAsString().toUpperCase(Locale.ROOT)),
                    color(obj, "shadow"), color(obj, "base"), color(obj, "highlight"), color(obj, "edge"),
                    obj.has("glow") ? color(obj, "glow") : 0,
                    obj.has("period") ? Math.clamp(obj.get("period").getAsInt(), 8, 1200) : 60,
                    obj.has("opacity") ? Math.clamp(obj.get("opacity").getAsInt(), 128, 255) :
                        ("gel".equalsIgnoreCase(obj.get("pattern").getAsString()) ? 201 : 255));
                next.put(id.getNamespace() + ":" + path, finish);
            } catch(Exception ex) {
                LogUtils.getLogger().warn("Ignoring invalid armory palette {}", id, ex);
            }
        });
        overrides = Map.copyOf(next);
        CACHE.clear();
        ForgedShells.clear();
    }

    private static int color(com.google.gson.JsonObject obj, String field) {
        String value = obj.get(field).getAsString();
        if(!value.matches("#[a-fA-F0-9]{6}")) throw new IllegalArgumentException(field);
        return Integer.parseInt(value.substring(1), 16);
    }

    static Finish finish(Material m) {
        var finish = CACHE.get(m);
        // Data packs may replace a material while retaining its registered ID.
        if(finish == null || m.fromPack() && finish.base() != (m.color & 0xffffff) && !overrides.containsKey(m.id)) {
            finish = resolve(m);
            CACHE.put(m,finish);
        }
        return finish;
    }

    private static Finish resolve(Material m) {
        String id = m.id.contains(":") ? m.id : "masterforge:" + m.id;
        Finish exact = overrides.get(id);
        if(exact != null) return exact;
        String name = id.substring(id.indexOf(':')+1);
        Pattern pattern = name.matches(".*(wood|bamboo|plank|log).*") ? Pattern.GRAIN
            : name.matches(".*(stone|rock|flint|granite|basalt).*") ? Pattern.STONE
            : name.matches(".*(slime|gel|rubber).*") ? Pattern.GEL
            : name.matches(".*(crystal|quartz|diamond|gem|obsidian|emerald|ice).*") ? Pattern.CRYSTAL
            : name.matches(".*(fire|blaze|magma|lava).*") ? Pattern.EMBER
            : name.matches(".*(bone|ivory).*") ? Pattern.BONE
            : name.matches(".*(vine|leaf|paper|string|feather|reed|wool).*") ? Pattern.FIBRE
            : Pattern.METAL;
        int base = m.color & 0xffffff;
        return new Finish(pattern, mix(base, 0x141528, 155), base, mix(base, 0xffffff, 82),
            mix(base, 0xffffff, 156), pattern == Pattern.EMBER ? 0xff7a22 : 0, 60, pattern == Pattern.GEL ? 201 : 255);
    }

    static int mix(int a, int b, int strength) {
        int t = Math.clamp(strength, 0, 256);
        int rb = ((a & 0xff00ff)*(256-t) + (b & 0xff00ff)*t) >>> 8;
        int g = ((a & 0xff00)*(256-t) + (b & 0xff00)*t) >>> 8;
        return (rb & 0xff00ff) | (g & 0xff00);
    }

    // Classic assets multiply continuous grayscale by these finish colors.
    static int classicShade(Finish f, int mask, long tick) {
        boolean grain = (mask & 1) != 0, fleck = (mask & 2) != 0;
        boolean facet = (mask & 4) != 0, rim = (mask & 8) != 0;
        int c = switch(f.pattern) {
            case GRAIN -> grain ? f.shadow : fleck ? f.highlight : f.base;
            case STONE -> fleck ? f.shadow : facet ? f.highlight : f.base;
            case CRYSTAL -> facet ? f.highlight : grain ? f.shadow : f.base;
            case GEL -> fleck ? f.edge : grain ? f.highlight : f.base;
            case FIBRE -> grain ? f.highlight : facet ? f.shadow : f.base;
            case BONE -> fleck && grain ? f.shadow : facet ? f.highlight : f.base;
            case EMBER -> grain ? f.highlight : facet ? f.shadow : f.base;
            case METAL -> facet ? f.highlight : fleck && !rim ? mix(f.base, f.shadow, 68) : f.base;
        };
        if(rim) c = mix(c, f.edge, f.pattern == Pattern.METAL || f.pattern == Pattern.CRYSTAL ? 192 : 78);
        if(f.glow != 0 && fleck && GLOW.get()) {
            int amount = ANIMATION.get() ? 175 + (int)(75*Math.sin((tick % f.period)*Math.TAU/f.period + (grain ? 1 : 0))) : 175;
            c = mix(c, f.glow, amount);
        }
        return c;
    }

    static int surface(Finish finish, int color, int tone, long tick) {
        if (!TEXTURES.get() || tone != 2) return color | 0xff000000;
        if (finish.opacity == 255) return color | 0xff000000;
        int sheen = ANIMATION.get() ? (int)(20 + 20 * Math.sin(Math.TAU * (tick % finish.period) / finish.period)) : 0;
        return (finish.opacity << 24) | mix(color, finish.edge, sheen);
    }

    // Four tones share one outline. Texture features move pixels between tones.
    static int tone(Finish f, int mask) {
        int value = mask >> 2;
        if (value != 2 || !TEXTURES.get()) return value;
        int feature = mask & 3;
        return switch (f.pattern) {
            case GRAIN -> feature == 3 ? 1 : 2;
            case STONE -> feature == 2 ? 1 : 2;
            case CRYSTAL -> feature == 1 ? 3 : feature == 3 ? 1 : 2;
            case GEL, EMBER -> feature == 2 ? 3 : 2;
            case FIBRE -> feature == 3 ? 3 : 2;
            case BONE -> feature == 1 ? 1 : 2;
            case METAL -> feature == 1 ? 3 : 2;
        };
    }

    private static int lift(int c) {
        return Math.min(255, (c & 255) * 122 / 100 + 19);
    }

    static int shade(Finish f, int tone, long tick) {
        if (tone == 0) return 0x211c35;
        int mid = lift(f.base >> 16) << 16 | lift(f.base >> 8) << 8 | lift(f.base);
        if (tone == 1) return mix(f.shadow, mid, 112);
        if (tone == 2) return mix(mid, f.highlight, 52);
        int bright = mix(f.edge, 0xffffff, 115);
        if (f.glow == 0 || !GLOW.get()) return bright;
        int amount = ANIMATION.get() ? 88 + (int)(52*Math.sin((tick % f.period)*Math.TAU/f.period)) : 88;
        return mix(bright, f.glow, amount);
    }
}
