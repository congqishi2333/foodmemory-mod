package com.yu.foodmemory;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import team.creative.solonion.api.FoodPlayerData;
import team.creative.solonion.api.SOLOnionAPI;
import team.creative.solonion.common.SOLOnion;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = FoodMemoryMod.MOD_ID)
public final class FoodMemoryEvents {
    private FoodMemoryEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.isShiftKeyDown()) return;

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        if (!main.is(ModItems.GOLDEN_FEATHER.get())) return;

        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!isBookshelf(state)) return;

        ResourceLocation consumeId = FoodMemoryConfig.consumeItemId();
        if (!isExpectedConsumeItem(off, consumeId)) {
            // Only intervene when golden feather + bookshelf sneak-use is attempted; show hint.
            Component itemName = getConsumeItemName(consumeId);
            player.displayClientMessage(Component.translatable("message.foodmemory.need_offhand", itemName).withStyle(ChatFormatting.RED), true);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }

        FoodPlayerData foodData = SOLOnionAPI.getFoodCapability(player);
        int perConsume = Math.max(1, FoodMemoryConfig.FOODS_PER_CONSUME.get());
        int consumeCount = Math.max(1, off.getCount());
        int want = Math.max(1, perConsume * consumeCount);
        List<ItemStack> recent = collectRecentFoods(player, foodData, want);
        if (recent.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.foodmemory.no_recorded_food").withStyle(ChatFormatting.RED), true);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }

        if (!player.getAbilities().instabuild) {
            off.shrink(consumeCount); // consume all at once
        }

        ItemStack memory = PastMemoryItem.createMemory(recent, player.registryAccess());
        if (!player.addItem(memory)) {
            player.drop(memory, false);
        }

        if (FoodMemoryConfig.CLEAR_PLAYER_RECORD_ON_CREATE.get()) {
            foodData.clearAll();
            SOLOnion.EVENT.updatePlayerBenefits(player);
            SOLOnionAPI.syncFoodList(player);
        }

        event.getLevel().playSound(null, event.getPos(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.9F, 1.2F);
        player.displayClientMessage(Component.translatable("message.foodmemory.recorded", recent.size(), consumeCount).withStyle(ChatFormatting.GOLD), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static boolean isBookshelf(BlockState state) {
        return state.is(Blocks.BOOKSHELF) || state.is(Blocks.CHISELED_BOOKSHELF) || state.is(BlockTags.ENCHANTMENT_POWER_PROVIDER);
    }

    private static boolean isExpectedConsumeItem(ItemStack off, ResourceLocation consumeId) {
        if (off.isEmpty()) return false;
        return BuiltInRegistries.ITEM.getKey(off.getItem()).equals(consumeId);
    }

    private static Component getConsumeItemName(ResourceLocation consumeId) {
        Item item = BuiltInRegistries.ITEM.get(consumeId);
        if (item == null || item == net.minecraft.world.item.Items.AIR) {
            return Component.literal(consumeId.toString());
        }
        return item.getDescription();
    }

    private static List<ItemStack> collectRecentFoods(ServerPlayer player, FoodPlayerData foodData, int limit) {
        List<ItemStack> result = new ArrayList<>();
        for (ItemStack stack : foodData) {
            if (stack == null || stack.isEmpty()) continue;
            if (stack.getFoodProperties(player) == null) continue;
            result.add(stack.copyWithCount(1));
            if (result.size() >= limit) break;
        }
        return result;
    }
}
