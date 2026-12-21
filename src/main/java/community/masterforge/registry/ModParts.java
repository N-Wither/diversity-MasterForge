package community.masterforge.registry;

import static community.masterforge.registry.ModRegistries.ITEMS;

import community.masterforge.MasterForge;
import community.masterforge.parts.MaterialShardItem;
import community.masterforge.parts.PatternItem;
import community.masterforge.smeltery.CastItem;
import community.masterforge.tool.Material;
import community.masterforge.tool.ToolPartItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

public final class ModParts {
    private ModParts() {}

    // TEXTURE_REWORK[masterforge:wood_shovel_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:wood_sword_blade]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:wood_wide_guard]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:stone_shovel_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:stone_sword_blade]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:stone_wide_guard]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:iron_shovel_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:iron_sword_blade]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:iron_wide_guard]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:flint_shovel_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:flint_sword_blade]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:flint_wide_guard]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:bone_shovel_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:bone_sword_blade]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:bone_wide_guard]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:wood_axe_head]: replace provisional tinted axe head.
    // TEXTURE_REWORK[masterforge:stone_axe_head]: replace provisional tinted axe head.
    // TEXTURE_REWORK[masterforge:iron_axe_head]: replace provisional tinted axe head.
    // TEXTURE_REWORK[masterforge:flint_axe_head]: replace provisional tinted axe head.
    // TEXTURE_REWORK[masterforge:bone_axe_head]: replace provisional tinted axe head.
    // TEXTURE_REWORK[masterforge:wood_head]: replace tinted prototype part artwork.
    // TEXTURE_REWORK[masterforge:wood_handle]: replace tinted prototype part artwork.
    // TEXTURE_REWORK[masterforge:wood_binding]: replace tinted prototype part artwork.
    // TEXTURE_REWORK[masterforge:stone_head]: replace tinted prototype part artwork.
    // TEXTURE_REWORK[masterforge:stone_handle]: replace tinted prototype part artwork.
    // TEXTURE_REWORK[masterforge:stone_binding]: replace tinted prototype part artwork.
    // TEXTURE_REWORK[masterforge:iron_head]: replace tinted prototype part artwork.
    // TEXTURE_REWORK[masterforge:iron_handle]: replace tinted prototype part artwork.
    // TEXTURE_REWORK[masterforge:iron_binding]: replace tinted prototype part artwork.
    // TEXTURE_REWORK[masterforge:flint_head]: replace tinted prototype artwork.
    // TEXTURE_REWORK[masterforge:flint_handle]: replace tinted prototype artwork.
    // TEXTURE_REWORK[masterforge:flint_binding]: replace tinted prototype artwork.
    // TEXTURE_REWORK[masterforge:bone_head]: replace tinted prototype artwork.
    // TEXTURE_REWORK[masterforge:bone_handle]: replace tinted prototype artwork.
    // TEXTURE_REWORK[masterforge:bone_binding]: replace tinted prototype artwork.
    // TEXTURE_REWORK[masterforge:cactus_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:cactus_handle]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:cactus_binding]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:cactus_axe_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:cactus_shovel_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:cactus_sword_blade]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:cactus_wide_guard]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:paper_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:paper_handle]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:paper_binding]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:paper_axe_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:paper_shovel_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:paper_sword_blade]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:paper_wide_guard]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:sponge_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:sponge_handle]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:sponge_binding]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:sponge_axe_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:sponge_shovel_head]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:sponge_sword_blade]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:sponge_wide_guard]: replace provisional tinted part artwork.
    // TEXTURE_REWORK[masterforge:wood_sharpening_kit]: replace provisional repair kit sprite.
    // TEXTURE_REWORK[masterforge:stone_sharpening_kit]: replace provisional repair kit sprite.
    // TEXTURE_REWORK[masterforge:flint_sharpening_kit]: replace provisional repair kit sprite.
    // TEXTURE_REWORK[masterforge:bone_sharpening_kit]: replace provisional repair kit sprite.
    // TEXTURE_REWORK[masterforge:iron_sharpening_kit]: replace provisional repair kit sprite.
    // TEXTURE_REWORK[masterforge:cactus_sharpening_kit]: replace provisional repair kit sprite.
    // TEXTURE_REWORK[masterforge:paper_sharpening_kit]: replace provisional repair kit sprite.
    // TEXTURE_REWORK[masterforge:sponge_sharpening_kit]: replace provisional repair kit sprite.
    static final List<DeferredItem<ToolPartItem>> PARTS = new ArrayList<>();
    // TEXTURE_REWORK[masterforge:head_pattern]: replace the silhouette for this stencil.
    // TEXTURE_REWORK[masterforge:handle_pattern]: replace the silhouette for this stencil.
    // TEXTURE_REWORK[masterforge:binding_pattern]: replace the silhouette for this stencil.
    // TEXTURE_REWORK[masterforge:axe_head_pattern]: replace the silhouette for this stencil.
    // TEXTURE_REWORK[masterforge:shovel_head_pattern]: replace the silhouette for this stencil.
    // TEXTURE_REWORK[masterforge:sword_blade_pattern]: replace the silhouette for this stencil.
    // TEXTURE_REWORK[masterforge:wide_guard_pattern]: replace the silhouette for this stencil.
    // TEXTURE_REWORK[masterforge:sharpening_kit_pattern]: replace repair kit stencil silhouette.
    static final EnumMap<ToolPartItem.Kind, DeferredItem<PatternItem>> PATTERNS =
        new EnumMap<>(ToolPartItem.Kind.class);
    // TEXTURE_REWORK[masterforge:copper_head]: revise copper pickaxe head.
    // TEXTURE_REWORK[masterforge:copper_handle]: revise copper handle.
    // TEXTURE_REWORK[masterforge:copper_binding]: revise copper binding.
    // TEXTURE_REWORK[masterforge:copper_axe_head]: revise copper axe head.
    // TEXTURE_REWORK[masterforge:copper_shovel_head]: revise copper shovel head.
    // TEXTURE_REWORK[masterforge:copper_sword_blade]: revise copper sword blade.
    // TEXTURE_REWORK[masterforge:copper_wide_guard]: revise copper wide guard.
    // TEXTURE_REWORK[masterforge:copper_sharpening_kit]: revise copper sharpening kit.
    // TEXTURE_REWORK[masterforge:bronze_head]: revise bronze pickaxe head.
    // TEXTURE_REWORK[masterforge:bronze_handle]: revise bronze handle.
    // TEXTURE_REWORK[masterforge:bronze_binding]: revise bronze binding.
    // TEXTURE_REWORK[masterforge:bronze_axe_head]: revise bronze axe head.
    // TEXTURE_REWORK[masterforge:bronze_shovel_head]: revise bronze shovel head.
    // TEXTURE_REWORK[masterforge:bronze_sword_blade]: revise bronze sword blade.
    // TEXTURE_REWORK[masterforge:bronze_wide_guard]: revise bronze wide guard.
    // TEXTURE_REWORK[masterforge:bronze_sharpening_kit]: revise bronze sharpening kit.
    // TEXTURE_REWORK[masterforge:obsidian_head]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:obsidian_handle]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:obsidian_binding]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:obsidian_axe_head]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:obsidian_shovel_head]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:obsidian_sword_blade]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:obsidian_wide_guard]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:obsidian_sharpening_kit]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:prismarine_head]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:prismarine_handle]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:prismarine_binding]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:prismarine_axe_head]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:prismarine_shovel_head]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:prismarine_sword_blade]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:prismarine_wide_guard]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:prismarine_sharpening_kit]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:netherrack_head]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:netherrack_handle]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:netherrack_binding]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:netherrack_axe_head]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:netherrack_shovel_head]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:netherrack_sword_blade]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:netherrack_wide_guard]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:netherrack_sharpening_kit]: revise this tinted tool part.
    // TEXTURE_REWORK[masterforge:firewood_head]: revise the firewood tool-part sprite.
    // TEXTURE_REWORK[masterforge:firewood_handle]: revise the firewood tool-part sprite.
    // TEXTURE_REWORK[masterforge:firewood_binding]: revise the firewood tool-part sprite.
    // TEXTURE_REWORK[masterforge:firewood_axe_head]: revise the firewood tool-part sprite.
    // TEXTURE_REWORK[masterforge:firewood_shovel_head]: revise the firewood tool-part sprite.
    // TEXTURE_REWORK[masterforge:firewood_sword_blade]: revise the firewood tool-part sprite.
    // TEXTURE_REWORK[masterforge:firewood_wide_guard]: revise the firewood tool-part sprite.
    // TEXTURE_REWORK[masterforge:firewood_sharpening_kit]: revise the firewood tool-part sprite.
    // TEXTURE_REWORK[masterforge:hammer_head_pattern]: revise the template silhouette.
    // TEXTURE_REWORK[masterforge:hammer_head_cast]: revise the cast silhouette.
    // TEXTURE_REWORK[masterforge:bone_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_hammer_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:tough_tool_rod_pattern]: revise the template silhouette.
    // TEXTURE_REWORK[masterforge:tough_tool_rod_cast]: revise the cast silhouette.
    // TEXTURE_REWORK[masterforge:bone_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_tough_tool_rod]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:large_plate_pattern]: revise the template silhouette.
    // TEXTURE_REWORK[masterforge:large_plate_cast]: revise the cast silhouette.
    // TEXTURE_REWORK[masterforge:bone_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_large_plate]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:excavator_head_pattern]: revise the template silhouette.
    // TEXTURE_REWORK[masterforge:excavator_head_cast]: revise the cast silhouette.
    // TEXTURE_REWORK[masterforge:bone_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_excavator_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:tough_binding_pattern]: revise the template silhouette.
    // TEXTURE_REWORK[masterforge:tough_binding_cast]: revise the cast silhouette.
    // TEXTURE_REWORK[masterforge:bone_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_tough_binding]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:broad_axe_head_pattern]: revise the template silhouette.
    // TEXTURE_REWORK[masterforge:broad_axe_head_cast]: revise the cast silhouette.
    // TEXTURE_REWORK[masterforge:bone_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_broad_axe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:large_sword_blade_pattern]: revise the template silhouette.
    // TEXTURE_REWORK[masterforge:large_sword_blade_cast]: revise the cast silhouette.
    // TEXTURE_REWORK[masterforge:bone_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_large_sword_blade]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:kama_head_pattern]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:kama_head_cast]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:bone_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_kama_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:scythe_head_pattern]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:scythe_head_cast]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:bone_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_scythe_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:hand_guard_pattern]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:hand_guard_cast]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:bone_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_hand_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cross_guard_pattern]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:cross_guard_cast]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:bone_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_cross_guard]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sign_head_pattern]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:sign_head_cast]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:bone_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_sign_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:pan_head_pattern]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:pan_head_cast]: revise the silhouette.
    // TEXTURE_REWORK[masterforge:bone_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bronze_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:cactus_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:copper_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:firewood_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:flint_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:iron_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:netherrack_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:obsidian_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:paper_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:prismarine_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:sponge_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:stone_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:wood_pan_head]: revise the material-specific part sprite.
    // TEXTURE_REWORK[masterforge:bone_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:bow_limb_cast]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:bow_limb_pattern]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:bowstring_pattern]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:bronze_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:cactus_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:copper_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:firewood_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:flint_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:iron_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:netherrack_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:obsidian_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:paper_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:prismarine_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:sponge_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:stone_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:wood_bow_limb]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:string_bowstring]: revise the ranged part silhouette.
    // TEXTURE_REWORK[masterforge:arrow_head_cast]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:arrow_head_pattern]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:arrow_shaft_pattern]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:bone_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:bone_arrow_shaft]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:bone_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:bronze_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:bronze_bolt_core]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:bronze_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:cactus_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:cactus_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:copper_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:copper_bolt_core]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:copper_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:feather_fletching]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:firewood_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:firewood_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:fletching_pattern]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:flint_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:flint_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:iron_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:iron_bolt_core]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:iron_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:knife_blade_cast]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:knife_blade_pattern]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:netherrack_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:netherrack_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:obsidian_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:obsidian_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:paper_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:paper_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:prismarine_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:prismarine_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:sponge_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:sponge_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:stone_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:stone_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:wood_arrow_head]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:wood_arrow_shaft]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:wood_knife_blade]: revise the projectile part silhouette.
    // TEXTURE_REWORK[masterforge:vine_bowstring]: revise material-specific ranged part.
    // TEXTURE_REWORK[masterforge:leaf_fletching]: revise material-specific ranged part.
    // TEXTURE_REWORK[masterforge:blaze_arrow_shaft]: revise material-specific ranged part.
    // TEXTURE_REWORK[masterforge:reed_arrow_shaft]: revise material-specific ranged part.
    // TEXTURE_REWORK[masterforge:ice_arrow_shaft]: revise material-specific ranged part.
    // TEXTURE_REWORK[masterforge:end_rod_arrow_shaft]: revise material-specific ranged part.
    // TEXTURE_REWORK[masterforge:ardite_arrow_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_axe_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_binding]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_bolt_core]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_bow_limb]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_broad_axe_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_cross_guard]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_excavator_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_hammer_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_hand_guard]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_handle]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_kama_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_knife_blade]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_large_plate]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_large_sword_blade]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_pan_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_scythe_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_sharpening_kit]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_shovel_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_sign_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_sword_blade]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_tough_binding]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_tough_tool_rod]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:ardite_wide_guard]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_arrow_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_axe_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_binding]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_bolt_core]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_bow_limb]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_broad_axe_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_cross_guard]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_excavator_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_hammer_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_hand_guard]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_handle]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_kama_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_knife_blade]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_large_plate]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_large_sword_blade]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_pan_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_scythe_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_sharpening_kit]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_shovel_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_sign_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_sword_blade]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_tough_binding]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_tough_tool_rod]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:cobalt_wide_guard]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_arrow_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_axe_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_binding]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_bolt_core]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_bow_limb]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_broad_axe_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_cross_guard]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_excavator_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_hammer_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_hand_guard]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_handle]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_kama_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_knife_blade]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_large_plate]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_large_sword_blade]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_pan_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_scythe_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_sharpening_kit]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_shovel_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_sign_head]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_sword_blade]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_tough_binding]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_tough_tool_rod]: revise Nether metal part sprite.
    // TEXTURE_REWORK[masterforge:manyullyn_wide_guard]: revise Nether metal part sprite.
    static final EnumMap<ToolPartItem.Kind, DeferredItem<CastItem>> CASTS = new EnumMap<>(ToolPartItem.Kind.class);

    // TEXTURE_REWORK[masterforge:head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:handle_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:binding_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:axe_head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:shovel_head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:sword_blade_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:wide_guard_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:sharpening_kit_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:hammer_head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:tough_tool_rod_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:large_plate_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:excavator_head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:tough_binding_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:broad_axe_head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:large_sword_blade_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:kama_head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:scythe_head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:hand_guard_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:cross_guard_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:sign_head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:pan_head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:bow_limb_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:arrow_head_clay_cast]: refine the single-use clay impression.
    // TEXTURE_REWORK[masterforge:knife_blade_clay_cast]: refine the single-use clay impression.
    static final EnumMap<ToolPartItem.Kind, DeferredItem<CastItem>> CLAY_CASTS = new EnumMap<>(ToolPartItem.Kind.class);

    // TEXTURE_REWORK[masterforge:shard_pattern]: refine the half-unit part silhouette.
    // TEXTURE_REWORK[masterforge:shard_cast]: refine the half-unit gold cast.
    // TEXTURE_REWORK[masterforge:shard_clay_cast]: refine the half-unit clay cast.
    // TEXTURE_REWORK[masterforge:stone_shard]: refine the stone material shard.
    // TEXTURE_REWORK[masterforge:flint_shard]: refine the flint material shard.
    // TEXTURE_REWORK[masterforge:bone_shard]: refine the bone material shard.
    // TEXTURE_REWORK[masterforge:iron_shard]: refine the iron material shard.
    // TEXTURE_REWORK[masterforge:cactus_shard]: refine the cactus material shard.
    // TEXTURE_REWORK[masterforge:paper_shard]: refine the paper material shard.
    // TEXTURE_REWORK[masterforge:sponge_shard]: refine the sponge material shard.
    // TEXTURE_REWORK[masterforge:copper_shard]: refine the copper material shard.
    // TEXTURE_REWORK[masterforge:bronze_shard]: refine the bronze material shard.
    // TEXTURE_REWORK[masterforge:obsidian_shard]: refine the obsidian material shard.
    // TEXTURE_REWORK[masterforge:prismarine_shard]: refine the prismarine material shard.
    // TEXTURE_REWORK[masterforge:netherrack_shard]: refine the netherrack material shard.
    // TEXTURE_REWORK[masterforge:endstone_shard]: refine the endstone material shard.
    // TEXTURE_REWORK[masterforge:slime_shard]: refine the slime material shard.
    // TEXTURE_REWORK[masterforge:blueslime_shard]: refine the blueslime material shard.
    // TEXTURE_REWORK[masterforge:magmaslime_shard]: refine the magmaslime material shard.
    // TEXTURE_REWORK[masterforge:firewood_shard]: refine the firewood material shard.
    // TEXTURE_REWORK[masterforge:cobalt_shard]: refine the cobalt material shard.
    // TEXTURE_REWORK[masterforge:ardite_shard]: refine the ardite material shard.
    // TEXTURE_REWORK[masterforge:manyullyn_shard]: refine the manyullyn material shard.
    // TEXTURE_REWORK[masterforge:pigiron_shard]: refine the pigiron material shard.
    // TEXTURE_REWORK[masterforge:knightslime_shard]: refine the knightslime material shard.
    static {
        for(var kind : ToolPartItem.Kind.values()) {
            if(kind.castable()) {
                CASTS.put(kind, ITEMS.registerItem(kind.id() + "_cast", properties -> new CastItem(properties, kind, false)));
                CLAY_CASTS.put(kind, ITEMS.registerItem(kind.id() + "_clay_cast", properties -> new CastItem(properties, kind, true)));
            }
            if(kind.patternable()) PATTERNS.put(kind, ITEMS.registerItem(kind.id() + "_pattern", properties -> new PatternItem(properties, kind)));
        }
        for(Material material : Material.values()) {
            for(ToolPartItem.Kind kind : ToolPartItem.Kind.values()) {
                if(!kind.supports(material)) continue;
                String id = material.id + "_" + kind.id();
                // TEXTURE_REWORK[masterforge:endstone_*]: revise the tint and part surface.
                // TEXTURE_REWORK[masterforge:slime_*]: replace green slime part surfaces.
                // TEXTURE_REWORK[masterforge:blueslime_*]: replace blue slime part surfaces.
                // TEXTURE_REWORK[masterforge:magmaslime_*]: replace magma slime part surfaces.
                // TEXTURE_REWORK[masterforge:pigiron_*]: replace pig iron part surfaces.
                // TEXTURE_REWORK[masterforge:knightslime_*]: replace knightslime part surfaces.
                // TEXTURE_REWORK[masterforge:slimevine_blue_bowstring]: revise blue vine fiber.
                // TEXTURE_REWORK[masterforge:slimevine_purple_bowstring]: revise purple vine fiber.
                // TEXTURE_REWORK[masterforge:slimeleaf_blue_fletching]: revise blue leaf fletching.
                // TEXTURE_REWORK[masterforge:slimeleaf_orange_fletching]: revise magma leaf fletching.
                // TEXTURE_REWORK[masterforge:slimeleaf_purple_fletching]: revise purple leaf fletching.
                if(kind == ToolPartItem.Kind.SHARD) {
                    if(material != Material.WOOD) PARTS.add(ITEMS.registerItem(id, properties -> new MaterialShardItem(properties, material)));
                } else {
                    PARTS.add(ITEMS.registerItem(id, properties -> new ToolPartItem(properties, material, kind)));
                }
            }
        }
    }

    public static ItemStack boltCore(Material tip, Material shaft) {
        var core = part(tip, ToolPartItem.Kind.BOLT_CORE);
        core.set(ModDataComponents.BOLT_SHAFT.get(), ToolPartItem.Kind.ARROW_SHAFT.defaultMaterial(shaft));
        return core;
    }

    public static ItemStack cast(ToolPartItem.Kind kind) {
        return CASTS.get(kind).get().getDefaultInstance();
    }

    public static ItemStack clayCast(ToolPartItem.Kind kind) {
        return CLAY_CASTS.get(kind).get().getDefaultInstance();
    }

    public static ItemStack pattern(ToolPartItem.Kind kind) {
        return PATTERNS.get(kind).get().getDefaultInstance();
    }

    public static ItemStack part(Material material, ToolPartItem.Kind kind) {
        if(material.fromPack()) {
            if(!kind.supports(material)) return ItemStack.EMPTY;
            ItemStack carrier = part(kind.defaultMaterial(Material.STONE), kind);
            if(!carrier.isEmpty()) {
                carrier.set(ModDataComponents.PACK_PART_MATERIAL.get(), material);
                carrier.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "pack_part/" + kind.id()));
            }
            return carrier;
        }
        var id = Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, material.id + "_" + kind.id());
        return kind.supports(material) ? BuiltInRegistries.ITEM.getValue(id).getDefaultInstance() : ItemStack.EMPTY;
    }

    static void init() {}
}
