package community.masterforge.client.armory;

import community.masterforge.tool.ToolModifiers;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;

import static community.masterforge.tool.ToolModifiers.Upgrade.*;

/** Vanilla pose hierarchy and slot masks, with a dedicated UV island for raised plates. */
final class ForgedShells {
    private static final Map<EquipmentSlot, java.util.List<ToolModifiers.Upgrade>> DETAILS = Map.of(
        EquipmentSlot.HEAD, java.util.List.of(NIGHT_VISION, RESPIRATION, AQUA_AFFINITY),
        EquipmentSlot.CHEST, java.util.List.of(PROTECTION, FIRE_PROTECTION, BLAST_PROTECTION, PROJECTILE_PROTECTION),
        EquipmentSlot.LEGS, java.util.List.of(SWIFTNESS),
        EquipmentSlot.FEET, java.util.List.of(HIGH_STEP, FALL_CUSHION, DEPTH_STRIDER, FROST_WALKER));

    private record Key(EquipmentSlot slot, String style, int upgrades) {
        boolean light() { return style.equals("light"); }
        boolean heavy() { return style.equals("heavy"); }

        boolean has(ToolModifiers.Upgrade upgrade) {
            int index = DETAILS.get(slot).indexOf(upgrade);
            return index >= 0 && (upgrades & (1 << index)) != 0;
        }
    }

    private static final Map<Key, HumanoidModel<HumanoidRenderState>> MODELS = new HashMap<>();

    static void clear() { MODELS.clear(); }

    static HumanoidModel<HumanoidRenderState> model(ToolModifiers mods, EquipmentSlot slot) {
        int flags = 0;
        var details = DETAILS.get(slot);
        if(details != null && ArmoryVisuals.ARMOR.get()) {
            for(int i = 0; i < details.size(); i++) if(mods.points(details.get(i)) > 0) flags |= 1 << i;
        }
        return MODELS.computeIfAbsent(new Key(slot, ArmoryVisuals.STYLE.get(), flags), ForgedShells::bake);
    }

    private static void plate(PartDefinition parent, String name, float x, float y, float z, int w, int h, int d) {
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(32, 0).addBox(x,y,z,w,h,d), PartPose.ZERO);
    }

    private static HumanoidModel<HumanoidRenderState> bake(Key key) {
        var mesh = HumanoidModel.createArmorMeshSet(new CubeDeformation(.5F), new CubeDeformation(1F)).get(key.slot);
        var root = mesh.getRoot();
        switch(key.slot) {
            case HEAD -> helmet(root, key);
            case CHEST -> chest(root, key);
            case LEGS, FEET -> legs(root, key);
            default -> throw new IllegalArgumentException(key.slot.toString());
        }
        return new HumanoidModel<>(LayerDefinition.create(mesh,64,32).bakeRoot());
    }

    private static void helmet(PartDefinition root, Key key) {
        var head = root.getChild("head");
        head.clearChild("hat");
        plate(head, "brow", -5, -7.7F, -5.5F, 10, 1, 1);
        if(!key.light()) plate(head, "ridge", -.5F, -9.1F, -4, 1, 1, 8);
        if(key.heavy()) plate(head, "neck_guard", -5, -3, 4.6F, 10, 4, 1);
        if(key.has(NIGHT_VISION)) for(int x : new int[]{-4, 1}) plate(head, "lens"+x, x,-5.4F,-5.6F,3,1,1);
        if(key.has(AQUA_AFFINITY)) for(int x : new int[]{-5, 4}) plate(head,"gill"+x,x,-4,-5.7F,1,3,2);
        if(key.has(RESPIRATION)) plate(head, "filter",-1.5F,-2.5F,-5.6F,3,2,1);
    }

    private static void chest(PartDefinition root, Key key) {
        var body = root.getChild("body");
        if(!key.light() || key.has(PROTECTION)) plate(body, "cuirass", -4, 2,-3.55F,8,4,1);
        plate(body, "clasp", -1,3,-3.9F,2,2,1);
        if(key.has(BLAST_PROTECTION)) for(int y : new int[]{6,8,10}) plate(body,"rib"+y,-4,y,-3.45F,8,1,1);
        if(key.has(FIRE_PROTECTION)) plate(body, "heat_shield", -3,2,2.6F,6,6,1);
        for(boolean left : new boolean[]{true,false}) {
            var arm = root.getChild(left ? "left_arm" : "right_arm");
            if(!key.light()) plate(arm,"pauldron",left ? -2 : -5,key.heavy() ? -4 : -3.5F,-3.5F,7,key.heavy() ? 4 : 3,7);
            if(key.has(PROJECTILE_PROTECTION)) plate(arm,"deflector",left ? 4 : -5,0,-2.5F,1,5,5);
            if(key.heavy() || key.has(PROTECTION)) plate(arm,"vambrace",left ? -1.5F : -4.5F,5,-3.4F,6,3,1);
        }
    }

    private static void legs(PartDefinition root, Key key) {
        for(String side : new String[]{"left_leg","right_leg"}) {
            var leg = root.getChild(side);
            boolean left=side.equals("left_leg");
            if(key.slot == EquipmentSlot.LEGS) {
                if(key.has(SWIFTNESS)) for(int y : new int[]{2,4}) plate(leg,"wing"+y,left?2.3F:-3.3F,y,0,1,1,4);
                if(!key.light()) plate(leg, "knee", -2,5,-3,4,3,1);
                if(key.heavy()) plate(leg, "tasset", -2,1,-2.9F,4,3,1);
            } else {
                plate(leg, "toe", -2.5F,10,-3.65F,5,2,1);
                if(key.has(HIGH_STEP) || key.heavy()) plate(leg,"heel",-2.5F,10,2.45F,5,3,1);
                if(key.has(FALL_CUSHION)) plate(leg,"cushion",-2.5F,12.25F,-3,5,1,6);
                if(key.has(DEPTH_STRIDER)) plate(leg,"fin",left?2.65F:-3.65F,9,-1,1,2,6);
                if(key.has(FROST_WALKER)) for(int x : new int[]{-2,1}) plate(leg,"cleat"+x,x,12.5F,-3.5F,1,1,7);
            }
        }
    }
}
