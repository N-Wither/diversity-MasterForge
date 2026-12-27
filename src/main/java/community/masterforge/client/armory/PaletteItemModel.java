package community.masterforge.client.armory;

import com.mojang.math.Quadrant;
import community.masterforge.MasterForge;
import java.util.Arrays;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.cuboid.ItemModelGenerator;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateUnbakedModel;
import net.neoforged.neoforge.client.model.ExtendedUnbakedGeometry;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import org.joml.Vector3f;

/** Read grayscale layers once at resource reload. Each layer reserves five item tint indices. */
final class PaletteItemModel extends DelegateUnbakedModel {
    private static final int SIZE = 16;
    private static final int SHADES = 5;
    private static final CuboidFace.UVs UV = new CuboidFace.UVs(0, 0, 16, 16);

    private PaletteItemModel(CuboidModel model) {
        super(model);
    }

    static void register(ModelEvent.RegisterLoaders event) {
        event.register(Identifier.fromNamespaceAndPath(MasterForge.MOD_ID, "palette_item"),
            (json, context) -> new PaletteItemModel(context.deserialize(json, CuboidModel.class)));
    }

    @Override public ExtendedUnbakedGeometry geometry() {
        return PaletteItemModel::bake;
    }

    private static QuadCollection bake(TextureSlots slots, ModelBaker baker, ModelState state,
            ModelDebugName name, ContextMap properties) {
        int[] pixels = composeLayers(slots, baker, name);
        // Merge adjacent pixels on the two flat faces. Only the silhouette needs a vanilla-width rim.
        var white = baker.materials().get(slots.getMaterial("white"), name);
        var faces = new QuadCollection.Builder();
        var materials = new BakedQuad.MaterialInfo[ItemModelGenerator.LAYERS.size() * SHADES];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE;) {
                int start = x, tint = pixels[y * SIZE + x++];
                if (tint < 0) continue;
                while (x < SIZE && pixels[y * SIZE + x] == tint) x++;
                if (materials[tint] == null) {
                    materials[tint] = baker.interner().materialInfo(BakedQuad.MaterialInfo.of(
                        white, white.sprite().transparency(), tint, null, 0, false));
                }
                var material = materials[tint];
                var from = new Vector3f(start, SIZE - y - 1, 7.5f);
                var to = new Vector3f(x, SIZE - y, 8.5f);
                face(faces, baker, state, material, from, to, Direction.NORTH);
                face(faces, baker, state, material, from, to, Direction.SOUTH);
                if (start == 0 || pixels[y * SIZE + start - 1] < 0)
                    face(faces, baker, state, material, from, to, Direction.WEST);
                if (x == SIZE || pixels[y * SIZE + x] < 0)
                    face(faces, baker, state, material, from, to, Direction.EAST);
                for (int i = start; i < x; i++) {
                    from.x = i;
                    to.x = i + 1;
                    if (y == 0 || pixels[(y - 1) * SIZE + i] < 0)
                        face(faces, baker, state, material, from, to, Direction.UP);
                    if (y == SIZE - 1 || pixels[(y + 1) * SIZE + i] < 0)
                        face(faces, baker, state, material, from, to, Direction.DOWN);
                }
            }
        }
        return faces.build();
    }

    private static int[] composeLayers(TextureSlots slots, ModelBaker baker, ModelDebugName name) {
        int[] pixels = new int[SIZE * SIZE];
        Arrays.fill(pixels, -1);
        for (int layer = 0; layer < ItemModelGenerator.LAYERS.size(); layer++) {
            var texture = slots.getMaterial(ItemModelGenerator.LAYERS.get(layer));
            if (texture == null) break;
            var sprite = baker.materials().get(texture, name).sprite().contents();
            var image = sprite.getOriginalImage();
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    int color = image.getPixel(x * sprite.width() / SIZE, y * sprite.height() / SIZE);
                    if ((color >>> 24) < 128) continue;
                    int gray = ((color >> 16 & 255) * 3 + (color >> 8 & 255) * 6 + (color & 255)) / 10;
                    pixels[y * SIZE + x] = layer * SHADES + (gray + 32) / 64;
                }
            }
        }
        return pixels;
    }

    private static void face(QuadCollection.Builder faces, ModelBaker baker, ModelState state,
            BakedQuad.MaterialInfo material, Vector3f from, Vector3f to, Direction side) {
        faces.addUnculledFace(FaceBakery.bakeQuad(baker.interner(), from, to, UV, Quadrant.R0,
            material, side, state, null, ExtraFaceData.DEFAULT));
    }
}
