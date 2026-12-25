package com.yu.foodmemory;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import team.creative.solonion.api.FoodPlayerData;
import team.creative.solonion.api.SOLOnionAPI;
import team.creative.solonion.common.SOLOnion;

import java.util.List;

public class PastMemoryItem extends Item {
    public static final String FOODS_KEY = "Foods";

    public PastMemoryItem(Properties properties) {
        super(properties);
    }

    public static ItemStack createMemory(List<ItemStack> foods, net.minecraft.core.HolderLookup.Provider provider) {
        ItemStack stack = new ItemStack(ModItems.PAST_MEMORY.get());
        CompoundTag root = new CompoundTag();
        ListTag list = new ListTag();
        for (ItemStack food : foods) {
            if (food == null || food.isEmpty()) continue;
            list.add(food.copyWithCount(1).save(provider));
        }
        root.put(FOODS_KEY, list);
        stack.set(ModDataComponents.MEMORY_DATA.get(), root);
        return stack;
    }

    public static ListTag getFoodsTag(ItemStack stack) {
        CompoundTag root = stack.get(ModDataComponents.MEMORY_DATA.get());
        if (root == null || !root.contains(FOODS_KEY, Tag.TAG_LIST)) {
            return new ListTag();
        }
        return root.getList(FOODS_KEY, Tag.TAG_COMPOUND);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        InteractionResult result = restoreMemory(stack, player);
        if (result == InteractionResult.FAIL) {
            return InteractionResultHolder.fail(stack);
        }
        if (result == InteractionResult.CONSUME || result == InteractionResult.SUCCESS) {
            return InteractionResultHolder.sidedSuccess(stack, false);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        // Let bookshelf-recording logic handle golden-feather case in event; this is for memory use.
        if (context.getLevel().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return restoreMemory(context.getItemInHand(), player);
    }

    private static InteractionResult restoreMemory(ItemStack stack, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }

        ListTag foods = getFoodsTag(stack);
        if (foods.isEmpty()) {
            serverPlayer.displayClientMessage(Component.translatable("message.foodmemory.memory_empty").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }

        FoodPlayerData foodData = SOLOnionAPI.getFoodCapability(serverPlayer);
        boolean onlyMissing = FoodMemoryConfig.ONLY_ADD_MISSING_FOODS.get();
        int added = 0;
        for (int i = 0; i < foods.size(); i++) {
            CompoundTag tag = foods.getCompound(i);
            ItemStack food = ItemStack.parseOptional(serverPlayer.registryAccess(), tag);
            if (food.isEmpty()) continue;
            // restore by adding food record to regain diversity (not milestone/progress snapshot)
            if (onlyMissing && hasEquivalentRecorded(serverPlayer, foodData, food)) {
                continue;
            }
            foodData.eat(serverPlayer, food);
            added++;
        }

        if (added <= 0) {
            serverPlayer.displayClientMessage(Component.translatable("message.foodmemory.familiar_taste").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.FAIL;
        }

        // refresh benefits/diversity side effects and sync
        SOLOnion.EVENT.updatePlayerBenefits(serverPlayer);
        SOLOnionAPI.syncFoodList(serverPlayer);

        if (!serverPlayer.getAbilities().instabuild) {
            stack.shrink(1);
        }
        serverPlayer.level().playSound(null, serverPlayer.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.6F, 1.2F);
        serverPlayer.displayClientMessage(Component.translatable("message.foodmemory.restored", added).withStyle(ChatFormatting.GOLD), true);
        return InteractionResult.SUCCESS;
    }

    private static boolean hasEquivalentRecorded(LivingEntity player, FoodPlayerData foodData, ItemStack candidate) {
        for (ItemStack recorded : foodData) {
            if (recorded == null || recorded.isEmpty()) continue;
            if (recorded.getItem() != candidate.getItem()) continue;
            // Mirror SOL Onion's "same food" logic (item + same diversity bucket)
            double a = SOLOnion.CONFIG.getDiversity(player, recorded);
            double b = SOLOnion.CONFIG.getDiversity(player, candidate);
            if (Double.compare(a, b) == 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        ListTag foods = getFoodsTag(stack);
        tooltipComponents.add(Component.translatable("tooltip.foodmemory.count", foods.size()).withStyle(ChatFormatting.GRAY));

        int shown = Math.min(3, foods.size());
        for (int i = 0; i < shown; i++) {
            ItemStack food = ItemStack.parseOptional(context.registries(), foods.getCompound(i));
            if (!food.isEmpty()) {
                tooltipComponents.add(Component.literal("- ").append(food.getHoverName()).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        if (foods.size() > shown) {
            tooltipComponents.add(Component.translatable("tooltip.foodmemory.more", foods.size() - shown).withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltipComponents.add(Component.translatable("tooltip.foodmemory.use").withStyle(ChatFormatting.GOLD));
    }
}
