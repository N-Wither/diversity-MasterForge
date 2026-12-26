package community.masterforge.tool;

import community.masterforge.registry.ModDataComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

public record PackTrait(Identifier id, List<String> parts, int level) {
    private static final Identifier XP_MEND = Identifier.parse("masterforge:xp_mend");

    public PackTrait {
        level = TraitLevels.limit(id.getPath(), level);
    }

    private record Behavior(String trigger, String condition, String effect) {}

    private static final Map<Identifier, Behavior> BEHAVIORS = Map.ofEntries(
        Map.entry(XP_MEND, new Behavior("passive", "always", "xp_mend")),
        Map.entry(Identifier.parse("masterforge:collect"), new Behavior("mine", "always", "collect")),
        Map.entry(Identifier.parse("masterforge:speedup"), new Behavior("speed", "always", "speedup")),
        Map.entry(Identifier.parse("masterforge:vein"), new Behavior("mine", "always", "vein")),
        Map.entry(Identifier.parse("masterforge:guard_projectile"), new Behavior("guard", "#minecraft:is_projectile", "guard")),
        Map.entry(Identifier.parse("masterforge:heal"), new Behavior("kill", "always", "heal")),
        Map.entry(Identifier.parse("masterforge:repair"), new Behavior("mine", "always", "repair")),
        Map.entry(Identifier.parse("masterforge:guard_always"), new Behavior("guard", "always", "guard")),
        Map.entry(Identifier.parse("masterforge:shockwave"), new Behavior("hit", "always", "shockwave")),
        Map.entry(Identifier.parse("masterforge:siphon"), new Behavior("hit", "always", "siphon")),
        Map.entry(Identifier.parse("masterforge:guard_magic"), new Behavior("guard", "magic", "guard")),
        Map.entry(Identifier.parse("masterforge:launch"), new Behavior("hit", "always", "launch")),
        Map.entry(Identifier.parse("masterforge:guard_fall"), new Behavior("guard", "#minecraft:is_fall", "guard")),
        Map.entry(Identifier.parse("masterforge:guard_explosion"), new Behavior("guard", "#minecraft:is_explosion", "guard")),
        Map.entry(Identifier.parse("masterforge:guard_melee"), new Behavior("guard", "melee", "guard")),
        Map.entry(Identifier.parse("masterforge:xp"), new Behavior("mine", "always", "xp")),
        Map.entry(Identifier.parse("masterforge:guard_fire"), new Behavior("guard", "#minecraft:is_fire", "guard")),
        Map.entry(Identifier.parse("masterforge:energy_capacity"), new Behavior("passive", "always", "energy_capacity"))
    );

    private static final Codec<String> PART = Codec.STRING.validate(part ->
        java.util.Set.of("all", "head", "handle", "binding", "fourth", "bow_limb", "bowstring", "bow_grip",
            "armor_core", "armor_plate", "armor_lining", "extra").contains(part)
            ? com.mojang.serialization.DataResult.success(part)
            : com.mojang.serialization.DataResult.error(() -> "Unknown trait part " + part));

    public static final Codec<PackTrait> CODEC = RecordCodecBuilder.create(fields -> fields.group(
        Identifier.CODEC.validate(id -> BEHAVIORS.containsKey(id)
            ? com.mojang.serialization.DataResult.success(id)
            : com.mojang.serialization.DataResult.error(() -> "Unknown trait " + id)).fieldOf("id").forGetter(PackTrait::id),
        PART.listOf(1, 12).fieldOf("parts").forGetter(PackTrait::parts),
        Codec.intRange(1, 100).optionalFieldOf("level", 1).forGetter(PackTrait::level)
    ).apply(fields, PackTrait::new));

    private Behavior behavior() { return BEHAVIORS.get(id); }
    static String slot(int index) {
        return switch (index) {
            case 0 -> "handle";
            case 1 -> "head";
            case 2 -> "binding";
            case 3 -> "fourth";
            default -> throw new IllegalArgumentException("Invalid tool slot " + index);
        };
    }

    boolean applies(String part) { return parts.contains("all") || parts.contains(part); }

    public net.minecraft.network.chat.MutableComponent tooltip() { return guideTrait().tooltip(); }

    GuideTrait guideTrait() {
        String key = id.toLanguageKey("trait");
        var name = Component.translatable(key + ".name");
        return new GuideTrait(GuideTrait.leveledName(name, level),
            Component.translatable(key + ".description", level, VEIN_LIMIT), GuideTrait.defaultColor(key));
    }

    private static final Identifier CAPACITOR = Identifier.parse("masterforge:energy_capacity");

    boolean matches(String slot, ToolPartItem.Kind kind) {
        return applies(slot) || parts.contains(kind.id()) || slot.equals("binding")
            && kind != ToolPartItem.Kind.BOWSTRING && kind != ToolPartItem.Kind.ARMOR_PLATE && parts.contains("extra");
    }

    static Stream<PackTrait> on(Material material, String slot, ToolPartItem.Kind kind) {
        if (!material.fromPack()) return Stream.empty();
        // A part may match both an exact kind and a general role. Count it only once per id.
        return strongestPerPart(material.packTraits().filter(trait -> trait.matches(slot, kind)));
    }

    private static Stream<PackTrait> strongestPerPart(Stream<PackTrait> traits) {
        return traits.collect(java.util.stream.Collectors.toMap(PackTrait::id, t -> t,
                (a, b) -> a.level >= b.level ? a : b, java.util.LinkedHashMap::new)).values().stream();
    }

    static Stream<PackTrait> of(ToolComposition parts) {
        return combined(Stream.of(on(parts.head(), "head", ToolPartItem.Kind.ARMOR_CORE),
            on(parts.handle(), "handle", ToolPartItem.Kind.ARMOR_LINING),
            on(parts.binding(), "binding", ToolPartItem.Kind.ARMOR_PLATE)).flatMap(stream -> stream));
    }

    private static Stream<PackTrait> at(ToolComposition parts, ToolType type, int index) {
        Material material = switch(index) {
            case 0 -> parts.handle();
            case 1 -> parts.head();
            case 2 -> parts.binding();
            default -> parts.fourth().orElse(null);
        };
        return material == null ? Stream.empty() : on(material, slot(index), type.parts.get(index));
    }

    public static int energyLevel(ToolComposition parts, ToolType type) {
        return energyLevel(ItemStack.EMPTY, parts, type);
    }

    public static int energyLevel(ItemStack stack, ToolComposition parts, ToolType type) {
        if (parts == null) return 0;
        return contributions(stack, parts, type).filter(t -> t.id.equals(CAPACITOR)).mapToInt(PackTrait::level).sum();
    }

    private static Stream<PackTrait> held(ToolComposition parts, LivingEntity owner) {
        var stack = owner.getMainHandItem();
        return stack.getItem() instanceof ModularTool tool ? forTool(stack, parts, tool.type) : Stream.empty();
    }

    private static Stream<PackTrait> contributions(ItemStack stack, ToolComposition parts, ToolType type) {
        var installed = java.util.stream.IntStream.range(0, type.parts.size()).boxed().flatMap(i -> at(parts, type, i));
        var donor = stack.get(ModDataComponents.EMBOSSMENT.get());
        if (donor == null || !donor.material().fromPack()) return installed;
        // Repeated kinds (handles, limbs) still contribute just one embossed part.
        var extra = java.util.stream.IntStream.range(0, type.parts.size())
            .filter(i -> type.parts.get(i) == donor.part()).boxed()
            .flatMap(i -> on(donor.material(), slot(i), donor.part()));
        return Stream.concat(installed, strongestPerPart(extra));
    }

    static Stream<PackTrait> forTool(ItemStack stack, ToolComposition parts, ToolType type) {
        return combined(contributions(stack, parts, type));
    }

    private static Stream<PackTrait> worn(LivingEntity owner) {
        return java.util.Arrays.stream(ModularArmor.SLOTS).map(owner::getItemBySlot)
            .filter(stack -> stack.getItem() instanceof ModularArmor
                && !stack.getOrDefault(ModDataComponents.BROKEN.get(), false))
            .map(stack -> stack.get(ModDataComponents.COMPOSITION.get())).filter(java.util.Objects::nonNull)
            .flatMap(PackTrait::of);
    }

    private static Stream<PackTrait> combined(Stream<PackTrait> traits) {
        return traits.collect(java.util.stream.Collectors.toMap(PackTrait::id, t -> t,
            (a, b) -> new PackTrait(a.id, a.parts, a.level + b.level), java.util.LinkedHashMap::new)).values().stream();
    }

    static void guard(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (event.getAmount() <= 0 || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        var wearer = event.getEntity();
        var held = wearer.getMainHandItem();
        var parts = held.get(ModDataComponents.COMPOSITION.get());
        var equipped = parts == null || !(held.getItem() instanceof ModularTool) || held.getOrDefault(ModDataComponents.BROKEN.get(), false)
            ? worn(wearer) : Stream.concat(worn(wearer), held(parts, wearer));
        var applicable = combined(equipped).filter(trait -> trait.behavior().trigger.equals("guard"))
            .filter(trait -> trait.matchesDamage(event)).toList();
        int protection = applicable.stream().filter(trait -> trait.behavior().effect.equals("guard"))
            .mapToInt(PackTrait::level).sum();
        int boundedProtection = Math.clamp(protection, 0, 80);
        if (boundedProtection > 0) event.setAmount(event.getAmount() * (1F - boundedProtection / 100F));
    }

    private boolean matchesDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        String condition = behavior().condition;
        var damage = event.getSource();
        if (condition.startsWith("#")) {
            return damage.is(TagKey.create(Registries.DAMAGE_TYPE, Identifier.parse(condition.substring(1))));
        }
        if (condition.equals("melee")) {
            return damage.isDirect() && damage.getEntity() instanceof LivingEntity;
        }
        if (condition.equals("magic")) {
            return damage.is(net.minecraft.world.damagesource.DamageTypes.MAGIC)
                || damage.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC);
        }
        return condition.equals("always");
    }

    static float efficiencyBonus(ToolComposition parts, Player owner) {
        int rank = Stream.concat(held(parts, owner), worn(owner))
            .filter(trait -> trait.behavior().trigger.equals("speed"))
            .mapToInt(PackTrait::level).sum();
        return rank == 0 ? 0 : .8F * (rank * rank + 1);
    }

    static boolean repairsWithXp(ItemStack stack) {
        if (!stack.isDamaged() || stack.getOrDefault(ModDataComponents.BROKEN.get(), false)) return false;
        var parts = stack.get(ModDataComponents.COMPOSITION.get());
        if (parts == null) return false;
        return (stack.getItem() instanceof ModularTool tool ? forTool(stack, parts, tool.type) : of(parts))
            .anyMatch(t -> t.id.equals(XP_MEND));
    }

    // Only pre-migration items with our marker received a free enchantment.
    static void removeLegacyMending(ItemStack stack, ServerLevel level) {
        var marker = ModDataComponents.TRAIT_MENDING.get();
        if (!stack.getOrDefault(marker, false)) return;
        stack.remove(marker);
        var mending = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MENDING);
        if (stack.getTagEnchantments().getLevel(mending) == 1)
            EnchantmentHelper.updateEnchantments(stack, enchants -> enchants.removeIf(mending::equals));
    }

    private static final int VEIN_LIMIT = 320;
    private static final ThreadLocal<Boolean> BREAKING_VEIN = ThreadLocal.withInitial(() -> false);

    private static void vein(LivingEntity owner, BlockDropsEvent event) {
        int limit = VEIN_LIMIT;
        if (!(owner instanceof net.minecraft.server.level.ServerPlayer player) || !player.isShiftKeyDown()
            || BREAKING_VEIN.get() || player.isCreative()) return;
        var level = event.getLevel();
        var block = event.getState().getBlock();
        var held = owner.getMainHandItem();
        if (held != event.getTool() && !held.is(event.getTool().getItem())) return;
        var frontier = new java.util.ArrayDeque<net.minecraft.core.BlockPos>();
        var visited = new java.util.HashSet<net.minecraft.core.BlockPos>();
        frontier.add(event.getPos());
        visited.add(event.getPos());
        BREAKING_VEIN.set(true);
        try {
            while (!frontier.isEmpty() && limit > 0) {
                var pos = frontier.removeFirst();
                for (var direction : Direction.values()) {
                    if (limit == 0 || held != owner.getMainHandItem() || held.getOrDefault(ModDataComponents.BROKEN.get(), false)) return;
                    var next = pos.relative(direction);
                    if (!visited.add(next) || !level.isLoaded(next) || !level.mayInteract(player, next)) continue;
                    var state = level.getBlockState(next);
                    if (!state.is(block) || !state.canHarvestBlock(level, next, player)
                        || state.getDestroySpeed(level, next) < 0) continue;
                    if (player.gameMode.destroyBlock(next) && !level.getBlockState(next).is(block)) {
                        limit--;
                        frontier.addLast(next);
                    }
                }
            }
        } finally {
            BREAKING_VEIN.remove();
        }
    }

    static void mined(ToolComposition parts, LivingEntity owner, BlockDropsEvent event) {
        if (event.getState().requiresCorrectToolForDrops() && !event.getTool().isCorrectToolForDrops(event.getState())) return;
        var applicable = combined(Stream.concat(held(parts, owner), worn(owner)))
            .filter(trait -> trait.behavior().trigger.equals("mine")).toList();
        applicable.forEach(trait -> {
            switch (trait.behavior().effect) {
                case "vein" -> { }
                case "collect" -> {
                    if (owner instanceof Player player) {
                        for (var drop : event.getDrops()) player.getInventory().add(drop.getItem());
                        event.getDrops().removeIf(drop -> drop.getItem().isEmpty());
                    }
                }
                case "repair" -> {
                    var held = owner.getMainHandItem();
                    if (held.is(event.getTool().getItem()) && parts.equals(held.get(ModDataComponents.COMPOSITION.get()))
                        && !held.getOrDefault(ModDataComponents.BROKEN.get(), false)
                        && owner.getRandom().nextInt(5) == 0) {
                        held.setDamageValue(Math.max(0, held.getDamageValue() - trait.level));
                    }
                }
                case "xp" -> {
                    if (event.getDroppedExperience() > 0 && owner.getRandom().nextInt(4) == 0)
                        event.setDroppedExperience(event.getDroppedExperience() + trait.level);
                }
            }
        });
        if (applicable.stream().anyMatch(trait -> trait.behavior().effect.equals("vein"))) vein(owner, event);
    }

    static void hit(ToolComposition parts, LivingEntity attacker, LivingEntity target) {
        hit(held(parts, attacker), attacker, target);
    }

    static void hit(Stream<PackTrait> attacks, LivingEntity attacker, LivingEntity target) {
        combined(Stream.concat(attacks, worn(attacker))).filter(trait -> trait.behavior().trigger.equals(target.isAlive() ? "hit" : "kill"))
            .forEach(trait -> trait.apply(attacker, target));
    }

    private void apply(LivingEntity owner, LivingEntity target) {
        String effect = behavior().effect;
        if (target.isAlive() && effect.equals("launch")) {
            target.knockback(level / 10D, owner.getX() - target.getX(), owner.getZ() - target.getZ(),
                owner.damageSources().mobAttack(owner), 0F);
        }
        if (target.isAlive() && effect.equals("siphon") && owner.getHealth() < owner.getMaxHealth()) {
            owner.heal(level / 2F);
        }
        if (effect.equals("shockwave") && target.level() instanceof net.minecraft.server.level.ServerLevel level) {
            var center = net.minecraft.world.phys.Vec3.atCenterOf(target.blockPosition());
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 30, .8, .45, .8, .1);
            level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3),
                other -> other != owner && other != target && other.isAlive()
                    && other instanceof net.minecraft.world.entity.monster.Enemy && !owner.isAlliedTo(other))
                .forEach(other -> MaterialTraits.traitDamage(owner, other, this.level));
        }
        if (effect.equals("heal")) owner.heal(level);
    }
}
