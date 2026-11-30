package com.rudolph.mod.registry;

import com.rudolph.mod.RudolphMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RudolphMod.MODID);

    public static final RegistryObject<Item> RUDOLPH_SPAWN_EGG = ITEMS.register("rudolph_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.RUDOLPH, 0xA0622F, 0xE8191C, new Item.Properties()));
    public static final RegistryObject<Item> CLARICE_SPAWN_EGG = ITEMS.register("clarice_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CLARICE, 0xD4B286, 0xD01A32, new Item.Properties()));
}
