package com.rudolph.mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rudolph.mod.RudolphMod;
import com.rudolph.mod.entity.ReindeerEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws only the nose pixels of rudolph_glow.png at full brightness, pulsing with the entity's glow value. */
public class NoseGlowLayer<T extends ReindeerEntity> extends RenderLayer<T, ReindeerModel<T>> {
    private static final RenderType GLOW =
            RenderType.eyes(new ResourceLocation(RudolphMod.MODID, "textures/entity/rudolph_glow.png"));

    public NoseGlowLayer(RenderLayerParent<T, ReindeerModel<T>> parent) { super(parent); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, T e, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float netHeadYaw, float headPitch) {
        if (!e.hasGlowingNose() || e.isInvisible()) return;
        float a = Mth.clamp(Mth.lerp(partialTick, e.noseGlowO, e.noseGlow), 0F, 1F);
        VertexConsumer vc = buffer.getBuffer(GLOW);
        this.getParentModel().renderToBuffer(pose, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, a);
    }
}
