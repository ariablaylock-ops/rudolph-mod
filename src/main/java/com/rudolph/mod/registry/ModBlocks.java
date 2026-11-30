package com.rudolph.mod.registry;

import com.rudolph.mod.RudolphMod;
import com.rudolph.mod.block.NoseLightBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, RudolphMod.MODID);
    /** Invisible, non-solid light source that follows Rudolph's glowing nose and removes itself. */
    public static final RegistryObject<Block> NOSE_LIGHT = BLOCKS.register("nose_light", NoseLightBlock::new);
}
