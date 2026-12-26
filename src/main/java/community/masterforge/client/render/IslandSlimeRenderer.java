package community.masterforge.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import community.masterforge.MasterForge;
import community.masterforge.world.IslandSlime;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.MagmaCubeModel;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractCubeMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAssets;
import community.masterforge.tool.ModularArmor;

final class IslandSlimeRenderer extends AbstractCubeMobRenderer<Slime, IslandSlimeRenderer.State, EntityModel<? super IslandSlimeRenderer.State>> {
    static final class State extends SlimeRenderState {
        boolean metal;
        ItemStack helmet = ItemStack.EMPTY;
    }

    private final Identifier normal;
    private final Identifier metal;

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "textures/entity/" + name + ".png");
    }

    IslandSlimeRenderer(EntityRendererProvider.Context context, String name, String metalName) {
        super(context, metalName == null ? new MagmaCubeModel(context.bakeLayer(ModelLayers.MAGMA_CUBE))
            : new SlimeModel(context.bakeLayer(ModelLayers.SLIME)));
        normal = texture(name);
        metal = metalName == null ? normal : texture(metalName);
        var shell = metalName == null ? null : new SlimeModel(context.bakeLayer(ModelLayers.SLIME_OUTER));
        var helmet = new EntityModel<State>(context.bakeLayer(ModelLayers.PLAYER_ARMOR.get(EquipmentSlot.HEAD))) {};
        var equipment = context.getEquipmentRenderer();
        addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yaw, float pitch) {
                if (state.isInvisible && !state.appearsGlowing()) return;
                if (shell != null) {
                    var surface = getTextureLocation(state);
                    var pipeline = state.isInvisible ? RenderTypes.outline(surface) : RenderTypes.entityTranslucent(surface);
                    nodes.order(1).submitModel(shell, state, pose, pipeline, light, getOverlayCoords(state, 0F), state.outlineColor);
                }
                var wearable = state.helmet.get(DataComponents.EQUIPPABLE);
                if (wearable != null && wearable.assetId().isPresent()) {
                    pose.pushPose();
                    pose.translate(0, 1.375, 0);
                    // The forged player texture has a closed visor that hides a slime's entire face.
                    var asset = state.helmet.getItem() instanceof ModularArmor ? EquipmentAssets.LEATHER : wearable.assetId().get();
                    equipment.renderLayers(EquipmentClientInfo.LayerType.HUMANOID, asset, helmet,
                        state, state.helmet, pose, nodes, light, state.outlineColor);
                    pose.popPose();
                }
            }
        });
    }

    @Override public void extractRenderState(Slime entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.metal = entity instanceof IslandSlime slime && slime.isMetal();
        state.helmet = entity.getItemBySlot(EquipmentSlot.HEAD).copy();
    }

    @Override public Identifier getTextureLocation(State state) { return state.metal ? metal : normal; }
    @Override public State createRenderState() { return new State(); }
}
