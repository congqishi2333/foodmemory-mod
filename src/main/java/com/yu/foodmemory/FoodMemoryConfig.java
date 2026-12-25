package com.yu.foodmemory;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class FoodMemoryConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.ConfigValue<String> CONSUME_ITEM_ID;
    public static final ModConfigSpec.IntValue FOODS_PER_CONSUME;
    public static final ModConfigSpec.BooleanValue ONLY_ADD_MISSING_FOODS;
    public static final ModConfigSpec.BooleanValue CLEAR_PLAYER_RECORD_ON_CREATE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("recording");
        CONSUME_ITEM_ID = builder
                .comment("Item ID consumed from offhand when recording (default: minecraft:paper).")
                .define("consumeItemId", "minecraft:paper");
        FOODS_PER_CONSUME = builder
                .comment("How many recent eaten food record slots are stored per consumed item.")
                .defineInRange("foodsPerConsume", 1, 1, 256);
        CLEAR_PLAYER_RECORD_ON_CREATE = builder
                .comment("If true, creating a memory also clears the player's SOL Onion food record. Default false.")
                .define("clearPlayerRecordOnCreate", false);
        builder.pop();

        builder.push("restore");
        ONLY_ADD_MISSING_FOODS = builder
                .comment("If true, using a memory only adds foods the player has not recorded yet. If false, it adds all stored foods.")
                .define("onlyAddMissingFoods", true);
        builder.pop();

        SPEC = builder.build();
    }

    private FoodMemoryConfig() {
    }

    public static ResourceLocation consumeItemId() {
        ResourceLocation rl = ResourceLocation.tryParse(CONSUME_ITEM_ID.get());
        if (rl == null) {
            return ResourceLocation.parse("minecraft:paper");
        }
        return rl;
    }
}
