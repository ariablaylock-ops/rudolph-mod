package com.rudolph.mod.client;

import com.rudolph.mod.RudolphMod;
import com.rudolph.mod.entity.ClariceEntity;
import com.rudolph.mod.entity.RudolphEntity;
import com.rudolph.mod.registry.ModEntities;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RudolphMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
    public static final ModelLayerLocation REINDEER_LAYER =
            new ModelLayerLocation(new ResourceLocation(RudolphMod.MODID, "reindeer"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(REINDEER_LAYER, ReindeerModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.RUDOLPH.get(), ctx -> new ReindeerRenderer<RudolphEntity>(ctx, true));
        e.registerEntityRenderer(ModEntities.CLARICE.get(), ctx -> new ReindeerRenderer<ClariceEntity>(ctx, false));
    }
}
