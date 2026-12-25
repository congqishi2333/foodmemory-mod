package com.yu.foodmemory;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, FoodMemoryMod.MOD_ID);

    public static final DeferredHolder<Item, Item> GOLDEN_FEATHER = ITEMS.register(
            "golden_feather",
            () -> new Item(new Item.Properties().stacksTo(64))
    );

    public static final DeferredHolder<Item, PastMemoryItem> PAST_MEMORY = ITEMS.register(
            "past_memory",
            () -> new PastMemoryItem(new Item.Properties().stacksTo(16))
    );

    private ModItems() {
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
