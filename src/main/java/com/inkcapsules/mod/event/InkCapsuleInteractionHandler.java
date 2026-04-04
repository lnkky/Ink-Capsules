package com.inkcapsules.mod.event;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.inkcapsules.mod.registry.InkCapsuleItems;
import com.inkcapsules.mod.util.InkCapsuleData;
import com.inkcapsules.mod.util.PokeCapsuleEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class InkCapsuleInteractionHandler {
    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }

        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        if (!(event.getTarget() instanceof PokemonEntity pokemonEntity)) {
            return;
        }

        InteractionHand hand = event.getHand();
        ItemStack heldStack = player.getItemInHand(hand);
        if (!heldStack.is(InkCapsuleItems.INK_CAPSULE.get())) {
            return;
        }

        InteractionResult result = tryCapture(serverPlayer, hand, heldStack, pokemonEntity);
        event.setCancellationResult(result);
        event.setCanceled(true);
    }

    private InteractionResult tryCapture(ServerPlayer serverPlayer, InteractionHand hand, ItemStack heldStack, PokemonEntity pokemonEntity) {
        Pokemon pokemon = pokemonEntity.getPokemon();
        if (pokemon == null) {
            serverPlayer.displayClientMessage(Component.translatable("message.inkcapsules.capture_missing"), true);
            return InteractionResult.FAIL;
        }

        if (!pokemon.belongsTo(serverPlayer)) {
            serverPlayer.displayClientMessage(Component.translatable("message.inkcapsules.capture_not_owner"), true);
            return InteractionResult.FAIL;
        }

        if (pokemonEntity.isBattling()) {
            serverPlayer.displayClientMessage(Component.translatable("message.inkcapsules.capture_battling"), true);
            return InteractionResult.FAIL;
        }

        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(serverPlayer);
        Vec3 effectPosition = pokemonEntity.position();
        if (!party.remove(pokemon)) {
            serverPlayer.displayClientMessage(Component.translatable("message.inkcapsules.capture_missing"), true);
            return InteractionResult.FAIL;
        }

        ItemStack filledCapsule = InkCapsuleData.createFilledCapsule(pokemon, serverPlayer.registryAccess(), serverPlayer.level().getGameTime());
        PokeCapsuleEffects.playCaptureEffects(serverPlayer.serverLevel(), effectPosition);
        InkCapsuleData.consumeOneEmptyGiveFilled(serverPlayer, hand, heldStack, filledCapsule);
        serverPlayer.getCooldowns().addCooldown(InkCapsuleItems.FILLED_INK_CAPSULE.get(), InkCapsuleData.RELEASE_DELAY_TICKS);
        serverPlayer.displayClientMessage(Component.translatable("message.inkcapsules.capture_success", pokemon.getDisplayName(true)), true);
        return InteractionResult.SUCCESS;
    }
}
