package com.yu.foodmemory;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(FoodMemoryMod.MOD_ID)
public class FoodMemoryModMain {
    public static final Logger LOGGER = LogUtils.getLogger();

    public FoodMemoryModMain(IEventBus modBus, ModContainer container) {
        ModDataComponents.register(modBus);
        ModItems.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, FoodMemoryConfig.SPEC);
    }
}
