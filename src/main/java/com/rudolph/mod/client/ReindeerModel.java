package com.rudolph.mod.client;

import com.rudolph.mod.entity.ReindeerEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

/**
 * Custom 64x64 reindeer model (not a vanilla horse). UV offsets here must match generate_textures.py.
 * Y is down in model space, ground is y = 24, the entity faces -Z.
 */
public class ReindeerModel<T extends ReindeerEntity> extends HierarchicalModel<T> {
    private final ModelPart root, body, neck, head, tail, earL, earR, nose, antL, antR, bowK, bowL, bowR;
    private final ModelPart legFL, legFR, legHL, legHR;

    public ReindeerModel(ModelPart root, boolean rudolph) {
        this.root = root;
        body = root.getChild("body");
        tail = body.getChild("tail");
        neck = body.getChild("neck");
        head = neck.getChild("head");
        earL = head.getChild("ear_left");  earR = head.getChild("ear_right");
        nose = head.getChild("nose");
        antL = head.getChild("antler_left"); antR = head.getChild("antler_right");
        bowK = head.getChild("bow_knot"); bowL = head.getChild("bow_left"); bowR = head.getChild("bow_right");
        legFL = root.getChild("leg_front_left");  legFR = root.getChild("leg_front_right");
        legHL = root.getChild("leg_hind_left");   legHR = root.getChild("leg_hind_right");
        nose.visible = rudolph; antL.visible = rudolph; antR.visible = rudolph;   // Rudolph: nose + stud antlers
        bowK.visible = !rudolph; bowL.visible = !rudolph; bowR.visible = !rudolph; // Clarice: polka-dot bow
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -3.5F, -7F, 8F, 7F, 14F), PartPose.offset(0F, 13.5F, 0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(14, 36).addBox(-1F, -1F, 0F, 2F, 3F, 1F), PartPose.offsetAndRotation(0F, -2.5F, 7F, 0.3F, 0F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(36, 22).addBox(-2F, -6F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(0F, -1.5F, -6F, 0.5F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 22).addBox(-3F, -4F, -5F, 6F, 6F, 6F), PartPose.offsetAndRotation(0F, -6F, 0F, -0.5F, 0F, 0F));
        head.addOrReplaceChild("snout",
                CubeListBuilder.create().texOffs(24, 22).addBox(-1.5F, -1F, -8F, 3F, 3F, 3F), PartPose.ZERO);
        head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(20, 36).addBox(-1.5F, -1F, -10F, 3F, 3F, 2F), PartPose.ZERO);

        CubeListBuilder earL = CubeListBuilder.create().texOffs(8, 36).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F);
        CubeListBuilder earR = CubeListBuilder.create().texOffs(8, 36).mirror().addBox(-1F, -3F, -0.5F, 2F, 3F, 1F);
        head.addOrReplaceChild("ear_left", earL, PartPose.offsetAndRotation(2.5F, -4F, -1F, 0F, 0F, 0.6F));
        head.addOrReplaceChild("ear_right", earR, PartPose.offsetAndRotation(-2.5F, -4F, -1F, 0F, 0F, -0.6F));

        // stud antlers (Rudolph): short beam + one forward tine
        PartDefinition aL = head.addOrReplaceChild("antler_left",
                CubeListBuilder.create().texOffs(30, 36).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F), PartPose.offsetAndRotation(1.5F, -4F, -1.5F, 0F, 0F, 0.25F));
        aL.addOrReplaceChild("tine",
                CubeListBuilder.create().texOffs(34, 36).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F), PartPose.offsetAndRotation(0F, -3F, 0F, 0.4F, 0F, 0.5F));
        PartDefinition aR = head.addOrReplaceChild("antler_right",
                CubeListBuilder.create().texOffs(30, 36).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F), PartPose.offsetAndRotation(-1.5F, -4F, -1.5F, 0F, 0F, -0.25F));
        aR.addOrReplaceChild("tine",
                CubeListBuilder.create().texOffs(34, 36).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F), PartPose.offsetAndRotation(0F, -3F, 0F, 0.4F, 0F, -0.5F));

        // Clarice's red polka-dot bow
        head.addOrReplaceChild("bow_knot",
                CubeListBuilder.create().texOffs(16, 48).addBox(-1F, -1F, -0.5F, 2F, 2F, 1F), PartPose.offset(0F, -4.5F, -2F));
        head.addOrReplaceChild("bow_left",
                CubeListBuilder.create().texOffs(0, 48).addBox(-4F, -1.5F, -0.5F, 3F, 3F, 1F), PartPose.offsetAndRotation(0F, -4.5F, -2F, 0F, 0F, 0.25F));
        head.addOrReplaceChild("bow_right",
                CubeListBuilder.create().texOffs(8, 48).addBox(1F, -1.5F, -0.5F, 3F, 3F, 1F), PartPose.offsetAndRotation(0F, -4.5F, -2F, 0F, 0F, -0.25F));

        CubeListBuilder legL = CubeListBuilder.create().texOffs(0, 36).addBox(-1F, 0F, -1F, 2F, 7F, 2F);
        CubeListBuilder legR = CubeListBuilder.create().texOffs(0, 36).mirror().addBox(-1F, 0F, -1F, 2F, 7F, 2F);
        root.addOrReplaceChild("leg_front_left", legL, PartPose.offset(2.8F, 17F, -5F));
        root.addOrReplaceChild("leg_front_right", legR, PartPose.offset(-2.8F, 17F, -5F));
        root.addOrReplaceChild("leg_hind_left", legL, PartPose.offset(2.8F, 17F, 5F));
        root.addOrReplaceChild("leg_hind_right", legR, PartPose.offset(-2.8F, 17F, 5F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    private static float smooth(float t) { return t * t * (3F - 2F * t); }

    private static float twitch(float age, float phase) {
        float s = Math.max(0F, Mth.sin(age * 0.045F + phase) - 0.85F) / 0.15F;
        return s * s;
    }

    @Override
    public void setupAnim(T e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float pt = age - e.tickCount;
        float sit = smooth(Mth.lerp(pt, e.sitAnimO, e.sitAnim));
        float fly = smooth(Mth.lerp(pt, e.flyAnimO, e.flyAnim));
        float glow = Mth.lerp(pt, e.noseGlowO, e.noseGlow);
        float vy = (float) e.getDeltaMovement().y;
        float amp = limbSwingAmount;
        float run = Mth.clamp((amp - 0.62F) / 0.3F, 0F, 1F);
        float ls = limbSwing * 0.6662F;
        float land = Mth.clamp((e.landTicks - pt) / 12F, 0F, 1F);
        float et = Mth.clamp((e.eatTicks - pt) / 40F, 0F, 1F);
        float eat = Mth.clamp(Mth.sin(et * Mth.PI) * 2.2F, 0F, 1F) * (1F - sit) * (1F - fly);

        // ---- ground gait: trot when walking, gallop when running ----
        float trotA = Mth.cos(ls) * 1.1F * amp, trotB = Mth.cos(ls + Mth.PI) * 1.1F * amp;
        float galF = Mth.cos(ls) * 1.5F * amp, galH = Mth.cos(ls + 0.6F) * 1.5F * amp;
        float fl = Mth.lerp(run, trotB, galF), fr = Mth.lerp(run, trotA, galF);
        float hl = Mth.lerp(run, trotA, galH), hr = Mth.lerp(run, trotB, galH);
        float bodyY = -Mth.abs(Mth.cos(ls)) * run * amp + Mth.sin(age * 0.08F) * 0.25F * (1F - amp);
        float bodyPitch = -0.06F * run;

        // ---- jump: legs tuck on the way up, reach on the way down ----
        if (e.getAirTicks() > 2 && !e.isFlying()) {
            float up = Mth.clamp(0.5F + vy * 1.4F, 0F, 1F);
            fl = fr = Mth.lerp(up, -0.45F, -0.95F);
            hl = hr = Mth.lerp(up, -0.2F, 0.85F);
            bodyPitch = Mth.lerp(up, 0.12F, -0.2F);
        }
        // ---- landing crouch ----
        fl += -0.35F * land; fr += -0.35F * land; hl += 0.35F * land; hr += 0.35F * land;
        bodyY += 0.7F * land;

        // ---- blend towards sitting, then towards flying ----
        float sy = 4.4F;
        float flapF = Mth.sin(age * 0.35F) * 0.22F, flapH = Mth.sin(age * 0.35F + 1F) * 0.22F;
        float bodyYF = Mth.lerp(sit, bodyY, sy);
        float bodyPF = Mth.lerp(sit, bodyPitch, -0.12F);
        bodyYF = Mth.lerp(fly, bodyYF, Mth.sin(age * 0.15F) * 0.8F);
        bodyPF = Mth.lerp(fly, bodyPF, Mth.clamp(-vy * 1.4F, -0.5F, 0.5F) - 0.08F);
        body.y += bodyYF;
        body.xRot += bodyPF + 0.15F * eat;

        float legY = 17F + 5.2F * sit * (1F - fly);
        float[] legs = {
                Mth.lerp(fly, Mth.lerp(sit, fl, -1.45F), -1.15F + flapF),
                Mth.lerp(fly, Mth.lerp(sit, fr, -1.45F), -1.15F - flapF),
                Mth.lerp(fly, Mth.lerp(sit, hl, -1.45F), 1.05F + flapH),
                Mth.lerp(fly, Mth.lerp(sit, hr, -1.45F), 1.05F - flapH)};
        legFL.y = legY; legFR.y = legY; legHL.y = legY; legHR.y = legY;
        legFL.xRot = legs[0]; legFR.xRot = legs[1]; legHL.xRot = legs[2]; legHR.xRot = legs[3];

        // ---- neck & head (head stays level, follows look direction, dips to graze) ----
        float neckX = Mth.lerp(fly, Mth.lerp(sit, 0.5F, 0.2F), 0.35F);
        neckX = Mth.lerp(eat, neckX, 2.15F);
        neck.xRot = neckX;
        neck.y += 1.5F * eat;
        float look = headPitch * Mth.DEG_TO_RAD * (1F - eat);
        float chew = Mth.sin(age * 1.1F) * 0.1F * eat;
        head.xRot = -neckX + look + 0.08F + eat * 1.0F + chew;
        head.yRot = Mth.clamp(netHeadYaw * Mth.DEG_TO_RAD, -0.9F, 0.9F) * (1F - 0.5F * eat);
        head.zRot = Mth.sin(age * 0.05F) * 0.02F;

        // ---- ears: idle twitch, pinned back when running / flying ----
        float back = Mth.lerp(fly, -0.15F - run * 0.35F, -0.9F);
        earL.xRot = back + Mth.sin(age * 0.05F) * 0.05F;
        earR.xRot = back + Mth.sin(age * 0.05F + 1.7F) * 0.05F;
        earL.zRot += twitch(age, 0F) * 0.35F * Mth.sin(age * 1.6F);
        earR.zRot -= twitch(age, 2.3F) * 0.35F * Mth.sin(age * 1.6F + 1F);

        // ---- tail: gentle wag, white flag up when running, streams back in flight ----
        float tailX = Mth.lerp(fly, 0.3F + run * 1.9F, 1.35F);
        tail.xRot = tailX;
        tail.zRot = Mth.sin(age * 0.4F) * 0.25F * (0.5F + amp);

        // ---- Rudolph's nose pulses with its glow; Clarice's bow wobbles ----
        float s = 0.95F + 0.15F * glow;
        nose.xScale = s; nose.yScale = s; nose.zScale = s;
        float wob = Mth.sin(age * 0.1F) * 0.04F;
        bowL.zRot += wob; bowR.zRot -= wob;
    }
}
