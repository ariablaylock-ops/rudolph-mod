package com.rudolph.mod.registry;

import com.rudolph.mod.RudolphMod;
import com.rudolph.mod.entity.ClariceEntity;
import com.rudolph.mod.entity.RudolphEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, RudolphMod.MODID);

    public static final RegistryObject<EntityType<RudolphEntity>> RUDOLPH = ENTITY_TYPES.register("rudolph",
            () -> EntityType.Builder.of(RudolphEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 0.9F).clientTrackingRange(10).build("rudolph"));

    public static final RegistryObject<EntityType<ClariceEntity>> CLARICE = ENTITY_TYPES.register("clarice",
            () -> EntityType.Builder.of(ClariceEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 0.9F).clientTrackingRange(10).build("clarice"));
}
