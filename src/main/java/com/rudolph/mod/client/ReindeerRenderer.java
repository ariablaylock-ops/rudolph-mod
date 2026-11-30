package com.rudolph.mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rudolph.mod.RudolphMod;
import com.rudolph.mod.entity.ReindeerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ReindeerRenderer<T extends ReindeerEntity> extends MobRenderer<T, ReindeerModel<T>> {
    private final ResourceLocation texture;

    public ReindeerRenderer(EntityRendererProvider.Context ctx, boolean rudolph) {
        super(ctx, new ReindeerModel<>(ctx.bakeLayer(ClientEvents.REINDEER_LAYER), rudolph), 0.4F);
        this.texture = new ResourceLocation(RudolphMod.MODID,
                rudolph ? "textures/entity/rudolph.png" : "textures/entity/clarice.png");
        if (rudolph) this.addLayer(new NoseGlowLayer<>(this));
    }

    @Override public ResourceLocation getTextureLocation(T entity) { return texture; }

    @Override protected void scale(T entity, PoseStack pose, float partialTick) { pose.scale(0.7F, 0.7F, 0.7F); }
}
