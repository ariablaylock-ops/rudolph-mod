package com.rudolph.mod;

import com.rudolph.mod.registry.ModBlocks;
import com.rudolph.mod.registry.ModEntities;
import com.rudolph.mod.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(RudolphMod.MODID)
public class RudolphMod {
    public static final String MODID = "rudolph";

    public RudolphMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITY_TYPES.register(bus);
    }
}
