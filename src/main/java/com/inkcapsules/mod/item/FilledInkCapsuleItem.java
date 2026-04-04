package com.inkcapsules.mod.item;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.inkcapsules.mod.registry.InkCapsuleItems;
import com.inkcapsules.mod.util.InkCapsuleData;
import com.inkcapsules.mod.util.PokeCapsuleEffects;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class FilledInkCapsuleItem extends Item {
    public FilledInkCapsuleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (!InkCapsuleData.hasStoredPokemon(stack)) {
            return InteractionResultHolder.pass(stack);
        }

        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.fail(stack);
        }

        long captureTick = InkCapsuleData.getCaptureTick(stack);
        if (level.getGameTime() - captureTick < InkCapsuleData.RELEASE_DELAY_TICKS) {
            return InteractionResultHolder.fail(stack);
        }

        Pokemon restored = InkCapsuleData.readPokemon(stack, serverPlayer.registryAccess());
        if (restored == null) {
            serverPlayer.displayClientMessage(Component.translatable("message.inkcapsules.release_missing"), true);
            return InteractionResultHolder.fail(stack);
        }

        boolean added = Cobblemon.INSTANCE.getStorage().getParty(serverPlayer).add(restored);
        if (!added) {
            serverPlayer.displayClientMessage(Component.translatable("message.inkcapsules.release_failed"), true);
            return InteractionResultHolder.fail(stack);
        }

        ItemStack emptyCapsule = new ItemStack(InkCapsuleItems.INK_CAPSULE.get());
        player.setItemInHand(usedHand, emptyCapsule);
        PokeCapsuleEffects.playReleaseEffects(serverPlayer.serverLevel(), player.position());
        serverPlayer.displayClientMessage(Component.translatable("message.inkcapsules.release_success", restored.getDisplayName(true)), true);
        return InteractionResultHolder.sidedSuccess(emptyCapsule, false);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return InkCapsuleData.hasStoredPokemon(stack) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        InkCapsuleData.appendTooltip(stack, tooltip);
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
