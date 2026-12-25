package com.yu.foodmemory;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> REGISTRAR =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, FoodMemoryMod.MOD_ID);

    // Stores: {Foods:[{...itemstack...}, ...]}
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> MEMORY_DATA = REGISTRAR.register(
            "memory_data",
            () -> DataComponentType.<CompoundTag>builder()
                    .persistent(CompoundTag.CODEC)
                    .networkSynchronized(ByteBufCodecs.COMPOUND_TAG)
                    .build()
    );

    private ModDataComponents() {
    }

    public static void register(IEventBus bus) {
        REGISTRAR.register(bus);
    }
}
