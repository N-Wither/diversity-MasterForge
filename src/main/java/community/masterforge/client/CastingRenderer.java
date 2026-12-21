package community.masterforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import community.masterforge.MasterForge;
import community.masterforge.smeltery.CastingEntity;
import community.masterforge.smeltery.MoltenFluids;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class CastingRenderer implements BlockEntityRenderer<CastingEntity, CastingRenderer.State> {
    static final class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        boolean basin;
        boolean basinBlock;
        float surface;
        TextureAtlasSprite cast;
        boolean formingCast;
        MoltenGeometry.Appearance liquid;
        Direction faucet;
    }

    private final BlockEntityRendererProvider.Context context;

    CastingRenderer(BlockEntityRendererProvider.Context context) { this.context = context; }

    @Override public State createRenderState() { return new State(); }

    @Override public void extractRenderState(CastingEntity table, State state, float tick, Vec3 camera, CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(table, state, tick, camera, overlay);
        state.surface = table.liquidSurface(tick);
        state.basin = table.isBasin();
        var cast = table.visibleCast();
        state.cast = null;
        state.formingCast = table.formingCast();
        if(!cast.isEmpty()) {
            var id = BuiltInRegistries.ITEM.getKey(cast.getItem());
            state.cast = context.sprites().get(new SpriteId(TextureAtlas.LOCATION_ITEMS,
                Identifier.fromNamespaceAndPath(id.getNamespace(), "item/workshop_molds/" + id.getPath())));
        }
        var fluid = table.visibleRecipeFluid();
        if(fluid.isEmpty() && table.liquid() != null) {
            fluid = new FluidStack(MoltenFluids.source(table.liquid()), table.visibleCastingAmount());
        }
        state.liquid = fluid.isEmpty() ? null : MoltenGeometry.appearance(context.sprites(), fluid);
        state.faucet = null;
        if(table.streaming() && table.getLevel() != null) {
            var above = table.getLevel().getBlockState(table.getBlockPos().above());
            if(above.is(MasterForge.FAUCET.get())) state.faucet = above.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }
        var displayed = state.cast == null ? table.displayedItem() : ItemStack.EMPTY;
        state.basinBlock = state.basin && table.cooling() == 0 && displayed.getItem() instanceof net.minecraft.world.item.BlockItem;
        context.itemModelResolver().updateForTopItem(state.item, displayed,
            state.basinBlock ? ItemDisplayContext.NONE : ItemDisplayContext.FIXED,
            table.getLevel(), null, (int) table.getBlockPos().asLong());
    }

    @Override public AABB getRenderBoundingBox(CastingEntity table) {
        return new AABB(table.getBlockPos()).expandTowards(0, 1, 0);
    }

    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        if(state.cast != null) {
            MoltenGeometry.castSurface(pose, nodes, state.cast, state.liquid, state.surface);
        } else if(state.liquid != null) {
            float inset = state.basin ? .125F : .10F;
            float width = 1F - 2F * inset;
            MoltenGeometry.rectangularSurface(pose, nodes, state.liquid, inset, state.surface, inset, width, width);
        }
        if(state.liquid != null && state.faucet != null) {
            float x = .5F - .16F * state.faucet.getStepX();
            float z = .5F - .16F * state.faucet.getStepZ();
            MoltenGeometry.trough(pose, nodes, state.liquid, state.faucet, x, z);
            MoltenGeometry.stream(pose, nodes, state.liquid, x, z, state.surface, 1.375F);
        }
        if(!state.item.isEmpty()) {
            pose.pushPose();
            pose.translate(0.5F, state.basinBlock ? 0.56F : state.basin ? 0.5F : state.formingCast ? state.surface + .012F : 0.96F, 0.5F);
            if(!state.basin) pose.rotateDegrees(Axis.XP, 90F);
            float scale = state.basinBlock ? 0.75F : 0.68F;
            pose.scale(scale, scale, scale);
            state.item.submit(pose, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }
}
