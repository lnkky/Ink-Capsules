package com.inkcapsules.mod.util;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public final class PokeCapsuleEffects {
    private PokeCapsuleEffects() {
    }

    public static void playCaptureEffects(ServerLevel level, Vec3 position) {
        level.sendParticles(ParticleTypes.ENCHANT, position.x, position.y + 0.45D, position.z, 14, 0.22D, 0.30D, 0.22D, 0.01D);
        level.sendParticles(ParticleTypes.END_ROD, position.x, position.y + 0.45D, position.z, 6, 0.18D, 0.24D, 0.18D, 0.003D);
        level.playSound(null, position.x, position.y, position.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.28F, 1.65F);
    }

    public static void playReleaseEffects(ServerLevel level, Vec3 position) {
        level.sendParticles(ParticleTypes.ENCHANT, position.x, position.y + 0.65D, position.z, 10, 0.20D, 0.28D, 0.20D, 0.01D);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, position.x, position.y + 0.65D, position.z, 4, 0.16D, 0.18D, 0.16D, 0.01D);
        level.playSound(null, position.x, position.y, position.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.45F, 1.35F);
    }
}
