package community.masterforge.tool;

import community.masterforge.registry.ModDataComponents;
import community.masterforge.registry.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.util.StringRepresentable;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.crafting.CraftingInput;

public record ToolModifiers(Map<Upgrade, Integer> progress) {
    public ToolModifiers {
        var active = new EnumMap<Upgrade, Integer>(Upgrade.class);
        progress.forEach((upgrade, points) -> {
            if(points > 0) active.put(upgrade, points);
        });
        progress = Map.copyOf(active);
    }

    public static final ToolModifiers EMPTY = new ToolModifiers(Map.of());
    public static final Codec<ToolModifiers> CODEC = Codec.unboundedMap(
        StringRepresentable.fromEnum(Upgrade::values), Codec.INT
    ).comapFlatMap(values -> {
        for(var entry : values.entrySet()) {
            if(entry.getValue() < 0 || entry.getValue() > entry.getKey().maximum()) {
                return DataResult.error(() -> "Invalid progress for " + entry.getKey().id);
            }
        }
        return DataResult.success(new ToolModifiers(values));
    }, ToolModifiers::progress);

    public enum Upgrade implements StringRepresentable {
        DIAMOND("diamond", 1, 1, () -> Items.DIAMOND, null, 0),
        EMERALD("emerald", 1, 1, () -> Items.EMERALD, null, 0),
        NETHERITE("netherite", 1, 1, () -> Items.NETHERITE_INGOT, null, 0, () -> Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
        HASTE("haste", 50, 5, () -> Items.REDSTONE, () -> Items.REDSTONE_BLOCK, 9),
        SHARPNESS("sharpness", 72, 5, () -> Items.QUARTZ, () -> Items.QUARTZ_BLOCK, 4),
        REINFORCED("reinforced", 1, 5, () -> ModItems.REINFORCEMENT.get(), null, 0),
        FIERY("fiery", 25, 5, () -> Items.BLAZE_POWDER, null, 0),
        WEBBED("webbed", 1, 3, () -> Items.COBWEB, null, 0),
        SHULKING("shulking", 50, 1, () -> Items.POPPED_CHORUS_FRUIT, null, 0),
        KNOCKBACK("knockback", 10, 99, () -> Items.PISTON, () -> Items.STICKY_PISTON, 1),
        NECROTIC("necrotic", 1, 10, () -> ModItems.NECROTIC_BONE.get(), null, 0),
        LUCK("luck", 60, 3, () -> Items.LAPIS_LAZULI, () -> Items.LAPIS_BLOCK, 9),
        SILKTOUCH("silktouch", 1, 1, () -> ModItems.SILKY_JEWEL.get(), null, 0),
        MENDING_MOSS("mending_moss", 1, 3, () -> ModItems.MENDING_MOSS.get(), null, 0),
        BANE("bane_of_arthopods", 24, 5, () -> Items.FERMENTED_SPIDER_EYE, null, 0),
        SMITE("smite", 24, 5, () -> ModItems.CONSECRATED_SOIL_ITEM.get(), null, 0),
        BEHEADING("beheading", 1, 10, () -> Items.ENDER_PEARL, null, 0, () -> Items.OBSIDIAN),
        GLOWING("glowing", 1, 1, () -> ModItems.GLOWING_INGREDIENT.get(), null, 0),
        SOULBOUND("soulbound", 1, 1, () -> Items.NETHER_STAR, null, 0),
        BLASTING("blasting", 1, 3, () -> ModItems.BLASTING_CHARGE.get(), null, 0),
        FINS("fins", 2, 1, () -> Items.COD, null, 0),
        HARVEST_WIDTH("harvestwidth", 1, 1, () -> ModItems.EXPANDER_WIDTH.get(), null, 0),
        HARVEST_HEIGHT("harvestheight", 1, 1, () -> ModItems.EXPANDER_HEIGHT.get(), null, 0),
        HIGH_STEP("high_step", 1, 1, () -> Items.RABBIT_FOOT, null, 0),
        FALL_CUSHION("fall_cushion", 1, 3, () -> Items.FEATHER, null, 0),
        NIGHT_VISION("night_vision", 1, 1, () -> Items.GOLDEN_CARROT, null, 0),
        RESPIRATION("respiration", 1, 3, () -> Items.TURTLE_SCUTE, null, 0),
        AQUA_AFFINITY("aqua_affinity", 1, 1, () -> Items.PRISMARINE_SHARD, null, 0),
        DEPTH_STRIDER("depth_strider", 1, 3, () -> Items.PRISMARINE_CRYSTALS, null, 0),
        SWIFTNESS("swiftness", 1, 3, () -> Items.SUGAR, null, 0),
        PROTECTION("protection", 1, 3, () -> Items.IRON_BLOCK, null, 0),
        FIRE_PROTECTION("fire_protection", 1, 3, () -> Items.BLAZE_POWDER, null, 0),
        BLAST_PROTECTION("blast_protection", 1, 3, () -> Items.OBSIDIAN, null, 0),
        PROJECTILE_PROTECTION("projectile_protection", 1, 3, () -> Items.ARROW, null, 0),
        FROST_WALKER("frost_walker", 1, 2, () -> Items.PACKED_ICE, null, 0),
        SOCKET("socket", 1, 2, () -> Items.ECHO_SHARD, null, 0),
        ABILITY("ability", 1, 1, () -> Items.DRAGON_BREATH, null, 0),
        OCEAN("ocean", 1, 1, () -> Items.HEART_OF_THE_SEA, null, 0),
        CREATIVE("creative", 1, 99, () -> ModItems.CREATIVE_MODIFIER.get(), null, 0);

        public final String id;
        public final int perLevel;
        final int levels;
        public final Supplier<Item> ingredient;
        public final Supplier<Item> block;
        final int blockValue;
        public final Supplier<Item> catalyst;

        Upgrade(String id, int perLevel, int levels, Supplier<Item> ingredient, Supplier<Item> block, int blockValue) {
            this(id, perLevel, levels, ingredient, block, blockValue, null);
        }

        Upgrade(String id, int perLevel, int levels, Supplier<Item> ingredient, Supplier<Item> block, int blockValue,
                Supplier<Item> catalyst) {
            this.catalyst = catalyst;
            this.id = id;
            this.perLevel = perLevel;
            this.levels = levels;
            this.ingredient = ingredient;
            this.block = block;
            this.blockValue = blockValue;
        }

        @Override public String getSerializedName() { return id; }
        public int maximum() { return this == LUCK ? 360 : perLevel * levels; }
        public int slots(int points) {
            return switch(this) {
                case SOCKET, ABILITY, OCEAN, SOULBOUND, CREATIVE, HARVEST_WIDTH, HARVEST_HEIGHT, SILKTOUCH, BLASTING, GLOWING, HIGH_STEP, NIGHT_VISION -> 0;
                case LUCK -> points > 0 ? 1 : 0;
                default -> level(points);
            };
        }
        public int abilitySlots(int points) {
            return switch (this) {
                case OCEAN, SILKTOUCH, BLASTING, GLOWING, HIGH_STEP, NIGHT_VISION -> points > 0 ? 1 : 0;
                default -> 0;
            };
        }

        boolean armorOnly() {
            return switch (this) {
                case HIGH_STEP, FALL_CUSHION, NIGHT_VISION, RESPIRATION, AQUA_AFFINITY, DEPTH_STRIDER, SWIFTNESS, PROTECTION, FIRE_PROTECTION,
                    BLAST_PROTECTION, PROJECTILE_PROTECTION, FROST_WALKER -> true;
                default -> false;
            };
        }

        int level(int points) { return Math.ceilDiv(points, perLevel); }

        int value(ItemStack stack) {
            if(this == FINS) {
                return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.PUFFERFISH)
                    || stack.is(Items.TROPICAL_FISH) ? 1 : 0;
            }
            if(stack.is(ingredient.get())) return 1;
            return block != null && stack.is(block.get()) ? blockValue : 0;
        }
    }

    public static ToolModifiers of(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.MODIFIERS.get(), EMPTY);
    }

    public static int capacity(ToolComposition composition) {
        return writableSlots(MaterialTraits.sources(ItemStack.EMPTY, composition)) + enhancedSlots(composition);
    }

    public int points(Upgrade upgrade) { return progress.getOrDefault(upgrade, 0); }

    public int used() {
        int used = 0;
        for(var entry : progress.entrySet()) used += entry.getKey().slots(entry.getValue());
        return used;
    }

    private ToolModifiers with(Upgrade upgrade, int points) {
        var next = new EnumMap<Upgrade, Integer>(Upgrade.class);
        next.putAll(progress);
        next.put(upgrade, points);
        return new ToolModifiers(next);
    }

    public static ItemStack assemble(CraftingInput input) {
        return assemble(input, ignored -> {});
    }

    public static ItemStack assemble(CraftingInput input, Consumer<Component> warning) {
        ItemStack fortified = fortify(input);
        if(!fortified.isEmpty()) return fortified;
        var recipe = new UpgradeIngredients();
        for(var stack : input.items()) {
            if(!stack.isEmpty() && !recipe.accept(stack)) return ItemStack.EMPTY;
        }
        if(!recipe.complete()) return ItemStack.EMPTY;
        ItemStack tool = recipe.tool;
        ItemStack catalyst = recipe.catalyst;
        var added = recipe.added;
        var composition = tool.get(ModDataComponents.COMPOSITION.get());
        if(composition == null) return ItemStack.EMPTY;
        var old = of(tool);
        var updated = new EnumMap<Upgrade, Integer>(Upgrade.class);
        updated.putAll(old.progress);
        boolean matchedCatalyst = false;
        ToolType type = ((ModularTool)tool.getItem()).type;
        for(var entry : added.entrySet()) {
            Upgrade upgrade = entry.getKey();
            int points = entry.getValue();
            if(!supports(upgrade, type, points)) return ItemStack.EMPTY;
            if(upgrade.catalyst != null) {
                if(matchedCatalyst || points != 1 || !catalyst.is(upgrade.catalyst.get())) return ItemStack.EMPTY;
                matchedCatalyst = true;
            }
            int total = old.points(upgrade) + points;
            if(total > upgrade.maximum()) return ItemStack.EMPTY;
            updated.put(upgrade, total);
        }
        if(!catalyst.isEmpty() && !matchedCatalyst) return ItemStack.EMPTY;
        var next = new ToolModifiers(updated);
        next.checkRoom(tool, composition, warning);
        if(!next.fits(tool, composition) || !next.enchantmentsCompatible(tool)
            || MaterialTraits.has(tool, composition, Material.FIREWOOD) && hasSilkTouch(tool)) return ItemStack.EMPTY;
        ItemStack result = tool.copy();
        result.set(ModDataComponents.MODIFIERS.get(), next);
        ToolStacks.applyComposition(result, composition);
        return result;
    }

    private static boolean supports(Upgrade upgrade, ToolType type, int points) {
        return switch(upgrade) {
            case FINS -> type.isAmmo() && points == 2;
            case LUCK -> !type.isBow();
            case HASTE -> !type.isAmmo();
            case HARVEST_WIDTH, HARVEST_HEIGHT, BLASTING -> type.mineable != null;
            default -> true;
        };
    }

    private static final class UpgradeIngredients {
        private static final Upgrade[] TOOL_UPGRADES = java.util.Arrays.stream(Upgrade.values())
            .filter(upgrade -> !upgrade.armorOnly()).toArray(Upgrade[]::new);
        private final EnumMap<Upgrade, Integer> added = new EnumMap<>(Upgrade.class);
        private ItemStack tool = ItemStack.EMPTY, catalyst = ItemStack.EMPTY;
        private int glowstone, eyes, tnt;

        boolean accept(ItemStack stack) {
            if(stack.getItem() instanceof ModularTool) {
                if(!tool.isEmpty() || stack.getCount() != 1) return false;
                tool = stack;
            } else if(stack.is(Items.GLOWSTONE_DUST)) glowstone++;
            else if(stack.is(Items.ENDER_EYE)) eyes++;
            else if(stack.is(Items.TNT)) tnt++;
            else {
                for(var candidate : TOOL_UPGRADES) {
                    int value = candidate.value(stack);
                    if(value <= 0) continue;
                    added.merge(candidate, value, Integer::sum);
                    return true;
                }
                if(!catalyst.isEmpty()) return false;
                catalyst = stack;
            }
            return true;
        }

        boolean complete() {
            if(tool.isEmpty() || tnt % 3 != 0) return false;
            if(glowstone > 0 || eyes > 0) {
                if(glowstone != 2 || eyes != 1) return false;
                added.merge(Upgrade.GLOWING, 1, Integer::sum);
            }
            if(tnt > 0) added.merge(Upgrade.BLASTING, tnt / 3, Integer::sum);
            return !added.isEmpty();
        }
    }

    private static ItemStack fortify(CraftingInput input) {
        ItemStack tool = ItemStack.EMPTY;
        Material material = null;
        boolean flint = false;
        for(ItemStack stack : input.items()) {
            if(stack.isEmpty()) continue;
            if(stack.getItem() instanceof ModularTool modular && modular.type.mineable != null && stack.getCount() == 1 && tool.isEmpty()) {
                tool = stack;
            } else if(stack.getItem() instanceof ToolPartItem part && part.kind == ToolPartItem.Kind.REPAIR_KIT && material == null) {
                material = ToolPartItem.materialOf(stack, part.material);
            } else if(stack.is(Items.FLINT) && !flint) {
                flint = true;
            } else return ItemStack.EMPTY;
        }
        if(!flint || material == null || tool.isEmpty() || tool.get(ModDataComponents.FORTIFIED_MATERIAL.get()) == material) return ItemStack.EMPTY;
        var composition = tool.get(ModDataComponents.COMPOSITION.get());
        if(composition == null || harvestRank(material.harvestMaterial) <= harvestRank(harvestLevel(tool, composition))) {
            return ItemStack.EMPTY;
        }
        ItemStack result = tool.copy();
        result.set(ModDataComponents.FORTIFIED_MATERIAL.get(), material);
        ToolStacks.applyComposition(result, composition);
        return result;
    }

    public static int harvestRank(ToolMaterial material) {
        if(material == ToolMaterial.NETHERITE) return 4;
        if(material == ToolMaterial.DIAMOND) return 3;
        if(material == ToolMaterial.IRON) return 2;
        return material == ToolMaterial.STONE ? 1 : 0;
    }

    public static ToolMaterial harvestLevel(ItemStack stack, ToolComposition composition) {
        return harvestLevel(stack, composition.head());
    }

    public static ToolMaterial harvestLevel(ItemStack stack, Material head) {
        var base = of(stack).harvest(head.harvestMaterial);
        var fortified = stack.get(ModDataComponents.FORTIFIED_MATERIAL.get());
        return fortified != null && harvestRank(fortified.harvestMaterial) > harvestRank(base) ? fortified.harvestMaterial : base;
    }

    void checkRoom(ItemStack stack, ToolComposition parts, Consumer<Component> warning) {
        var old = of(stack);
        int free = totalSlots(stack, parts) - old.used();
        int abilities = Math.max(baseAbilities(stack),old.usedAbilities()) - old.usedAbilities();
        if(used() > totalSlots(stack,parts))
            warning.accept(Component.translatable("gui.masterforge.need_upgrade",used()-old.used(),Math.max(0,free)));
        else if(usedAbilities()-old.usedAbilities()>abilities)
            warning.accept(Component.translatable("gui.masterforge.need_ability",usedAbilities()-old.usedAbilities(),abilities));
    }

    public boolean fits(ToolComposition composition) {
        return fits(ItemStack.EMPTY, composition);
    }

    public boolean fits(ItemStack stack, ToolComposition composition) {
        var traits = MaterialTraits.sources(stack, composition);
        int exclusive = Integer.signum(points(Upgrade.SILKTOUCH)) + Integer.signum(points(Upgrade.LUCK))
            + Integer.signum(points(Upgrade.BLASTING));
        return used() <= totalSlots(stack, composition)
            && usedAbilities() <= Math.max(baseAbilities(stack), of(stack).usedAbilities())
            && damageModifierTypes() <= Math.max(1, of(stack).damageModifierTypes())
            && exclusive <= 1
            && (exclusive == 0 || !traits.has(Material.SPONGE))
            && (!traits.has(Material.FIREWOOD) || !traits.has(Material.SPONGE)
                && points(Upgrade.SILKTOUCH) == 0 && points(Upgrade.BLASTING) == 0);
    }

    private int damageModifierTypes() {
        return Integer.signum(points(Upgrade.SHARPNESS)) + Integer.signum(points(Upgrade.SMITE))
            + Integer.signum(points(Upgrade.BANE));
    }

    boolean enchantmentsCompatible(ItemStack tool) {
        var enchantments = tool.getTagEnchantments();
        if((points(Upgrade.LUCK) > 0 || points(Upgrade.BLASTING) > 0) && enchantments.keySet().stream().anyMatch(e ->
            e.is(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH))) return false;
        return points(Upgrade.SILKTOUCH) == 0 && points(Upgrade.BLASTING) == 0 || enchantments.keySet().stream().noneMatch(e ->
            e.is(net.minecraft.world.item.enchantment.Enchantments.FORTUNE) || e.is(net.minecraft.world.item.enchantment.Enchantments.LOOTING));
    }

    static boolean hasSilkTouch(ItemStack tool) {
        return tool.getTagEnchantments().keySet().stream().anyMatch(e -> e.is(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH))
            && !tool.getOrDefault(ModDataComponents.SPONGE_SILK_TOUCH.get(), false);
    }

    int fortuneLevel() {
        int points = points(Upgrade.LUCK);
        return points >= 360 ? 3 : points >= 180 ? 2 : points >= 60 ? 1 : 0;
    }

    static void rewardLuck(ItemStack tool, net.minecraft.util.RandomSource random, int attempts) {
        var modifiers = of(tool);
        int points = modifiers.points(Upgrade.LUCK);
        if(points <= 0) return;
        int start = points;
        for(int i = 0; i < attempts && points < Upgrade.LUCK.maximum(); i++) {
            if(random.nextFloat() < 0.03F) points++;
        }
        if(points != start) tool.set(ModDataComponents.MODIFIERS.get(), modifiers.with(Upgrade.LUCK, points));
    }

    public int durability(int base) {
        long result = (long) base + points(Upgrade.DIAMOND) * 500L + points(Upgrade.EMERALD) * (base / 2L)
            + points(Upgrade.NETHERITE) * (base / 5L);
        return (int) Math.clamp(result, 1L, Integer.MAX_VALUE);
    }

    public ToolMaterial harvest(ToolMaterial base) {
        if (points(Upgrade.NETHERITE) > 0) return ToolMaterial.NETHERITE;
        int level = harvestRank(base);
        if(points(Upgrade.EMERALD) > 0 && level < 2) level++;
        if(points(Upgrade.DIAMOND) > 0 && level < 3) level++;
        return switch(level) {
            case 4 -> ToolMaterial.NETHERITE;
            case 3 -> ToolMaterial.DIAMOND;
            case 2 -> ToolMaterial.IRON;
            case 1 -> ToolMaterial.STONE;
            default -> base;
        };
    }

    public float miningSpeed(float base) {
        float speed = base * (1F + 0.25F * points(Upgrade.NETHERITE)) + points(Upgrade.DIAMOND) * 0.5F;
        int haste = points(Upgrade.HASTE);
        for(int i = 0; i < haste; i++) {
            speed += speed <= 15F ? 0.15F - 0.05F * speed / 15F
                : speed <= 25F ? 0.1F - 0.05F * (speed - 15F) / 10F : 0.05F;
        }
        speed += (haste / Upgrade.HASTE.perLevel) * 0.5F;
        return points(Upgrade.SILKTOUCH) > 0 ? Math.max(1F, speed - 3F) : speed;
    }

    public float attack(float base) {
        float damage = base * (1F + 0.2F * points(Upgrade.NETHERITE));
        int sharpness = points(Upgrade.SHARPNESS);
        for(int i = 0; i < sharpness; i++) {
            damage += damage <= 10F ? 0.05F - 0.025F * damage / 10F
                : damage <= 20F ? 0.025F - 0.01F * damage / 20F : 0.015F;
        }
        damage += (sharpness / Upgrade.SHARPNESS.perLevel) * 0.25F + points(Upgrade.DIAMOND);
        return points(Upgrade.SILKTOUCH) > 0 ? Math.max(1F, damage - 3F) : damage;
    }

    public void applyNetheriteItemResistance(ItemStack equipment) {
        if (points(Upgrade.NETHERITE) > 0) {
            var component = net.minecraft.core.component.DataComponents.DAMAGE_RESISTANT;
            var resistance = Items.NETHERITE_INGOT.getDefaultInstance().get(component);
            if (resistance != null) equipment.set(component, resistance);
        }
    }

    public float attackSpeed(ToolType type) {
        return type.attackSpeed * (type == ToolType.AXE || type == ToolType.SWORD ? 1F + 0.004F * points(Upgrade.HASTE) : 1F);
    }

    int additionalWidth(ToolType type) {
        return type == ToolType.MATTOCK ? points(Upgrade.HARVEST_WIDTH) + points(Upgrade.HARVEST_HEIGHT)
            : points(Upgrade.HARVEST_WIDTH) * (type.miningDepth > 0 ? 2 : 1);
    }

    int additionalHeight(ToolType type) {
        return type == ToolType.MATTOCK ? points(Upgrade.HARVEST_WIDTH) + points(Upgrade.HARVEST_HEIGHT)
            : points(Upgrade.HARVEST_HEIGHT) * (type.miningDepth > 0 ? 2 : 1);
    }

    private int totalSlots(ItemStack stack, ToolComposition composition) {
        return writableSlots(MaterialTraits.sources(stack, composition)) + enhancedSlots(composition) + points(Upgrade.CREATIVE) + points(Upgrade.SOCKET);
    }

    private static int enhancedSlots(ToolComposition composition) {
        return java.util.stream.Stream.concat(
            java.util.stream.Stream.of(composition.head(), composition.handle(), composition.binding()),
            composition.fourth().stream()).distinct().mapToInt(Material::extraUpgradeSlots).sum();
    }

    private static int writableSlots(MaterialTraits.Sources traits) {
        return 3 + traits.weighted(Material.PAPER);
    }

    private int usedAbilities() {
        return progress.entrySet().stream().mapToInt(entry -> entry.getKey().abilitySlots(entry.getValue())).sum();
    }

    private int baseAbilities(ItemStack stack) {
        return (stack.getItem() instanceof ModularTool tool && tool.type.requiresForge() ? 2 : 1) + points(Upgrade.ABILITY);
    }

    public Component abilitySlots(ItemStack stack) {
        int used = usedAbilities();
        int total = Math.max(baseAbilities(stack), used);
        return Component.translatable("tooltip.masterforge.ability_slots", total - used, total);
    }

    public Component slots(ItemStack stack, ToolComposition composition) {
        int total = totalSlots(stack, composition);
        return Component.translatable("tooltip.masterforge.modifier_slots", total - used(), total);
    }

    public void addTooltips(Consumer<Component> output) {
        for(Upgrade upgrade : Upgrade.values()) {
            int points = points(upgrade);
            if(points == 0 || upgrade == Upgrade.CREATIVE) continue;
            if(upgrade == Upgrade.LUCK) {
                int level = fortuneLevel();
                int next = level == 3 ? 360 : 30 * (level + 1) * (level + 2);
                output.accept(Component.translatable("tooltip.masterforge.modifier_progress",
                    Component.translatable("modifier.masterforge.luck"), level, points, next));
            } else if(upgrade == Upgrade.REINFORCED && points == 5) {
                output.accept(Component.translatable("modifier.masterforge.unbreakable"));
            } else {
                var name = Component.translatable("modifier.masterforge." + upgrade.id);
                int level = upgrade.level(points);
                output.accept(upgrade.perLevel == 1 && upgrade.levels == 1 ? name
                    : upgrade.perLevel == 1 ? Component.translatable("tooltip.masterforge.modifier_level", name, level)
                    : Component.translatable("tooltip.masterforge.modifier_progress", name, level, points % upgrade.perLevel == 0
                        ? upgrade.perLevel : points % upgrade.perLevel, upgrade.perLevel));
            }
        }
    }
}