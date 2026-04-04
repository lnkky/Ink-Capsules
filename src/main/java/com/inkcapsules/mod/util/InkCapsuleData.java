package com.inkcapsules.mod.util;

import com.cobblemon.mod.common.api.abilities.Ability;
import com.cobblemon.mod.common.api.pokemon.stats.Stat;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.inkcapsules.mod.registry.InkCapsuleItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class InkCapsuleData {
    public static final String STORED_POKEMON_KEY = "inkcapsules:stored_pokemon";
    public static final String FORMAT_VERSION_KEY = "inkcapsules:format_version";
    public static final String DISPLAY_NAME_KEY = "inkcapsules:display_name";
    public static final String SPECIES_NAME_KEY = "inkcapsules:species_name";
    public static final String LEVEL_KEY = "inkcapsules:level";
    public static final String GENDER_KEY = "inkcapsules:gender";
    public static final String NATURE_KEY = "inkcapsules:nature";
    public static final String ABILITY_KEY = "inkcapsules:ability";
    public static final String VARIANT_KEY = "inkcapsules:variant";
    public static final String SHINY_KEY = "inkcapsules:shiny";
    public static final String IVS_KEY = "inkcapsules:ivs";
    public static final String EVS_KEY = "inkcapsules:evs";
    public static final String CURRENT_HEALTH_KEY = "inkcapsules:current_health";
    public static final String CAPTURE_TICK_KEY = "inkcapsules:capture_tick";
    public static final int FORMAT_VERSION = 2;
    public static final int RELEASE_DELAY_TICKS = 15;

    private InkCapsuleData() {
    }

    public static ItemStack createFilledCapsule(Pokemon pokemon, RegistryAccess registryAccess, long captureTick) {
        ItemStack stack = new ItemStack(InkCapsuleItems.FILLED_INK_CAPSULE.get());
        CompoundTag root = new CompoundTag();
        CompoundTag storedPokemon = pokemon.saveToNBT(registryAccess, new CompoundTag());

        root.putInt(FORMAT_VERSION_KEY, FORMAT_VERSION);
        root.put(STORED_POKEMON_KEY, storedPokemon);
        root.putString(DISPLAY_NAME_KEY, pokemon.getDisplayName(true).getString());
        root.putString(SPECIES_NAME_KEY, pokemon.getSpecies().getTranslatedName().getString());
        root.putInt(LEVEL_KEY, pokemon.getLevel());
        root.putString(GENDER_KEY, formatGender(pokemon.getGender()));
        root.putString(NATURE_KEY, cleanText(pokemon.getNature().getDisplayName()));
        Ability ability = pokemon.getAbility();
        root.putString(ABILITY_KEY, ability == null ? "Unknown" : cleanText(ability.getDisplayName()));
        root.putString(VARIANT_KEY, formatVariant(pokemon.getAspects()));
        root.putBoolean(SHINY_KEY, pokemon.getShiny());
        root.put(IVS_KEY, writeStatsCompound(pokemon, true));
        root.put(EVS_KEY, writeStatsCompound(pokemon, false));
        root.putInt(CURRENT_HEALTH_KEY, pokemon.getCurrentHealth());
        root.putLong(CAPTURE_TICK_KEY, captureTick);

        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
        stack.set(
                DataComponents.CUSTOM_NAME,
                Component.translatable("item.inkcapsules.named_ink_capsule", pokemon.getDisplayName(true))
                        .withStyle(style -> style.withItalic(false))
        );
        return stack;
    }

    public static boolean hasStoredPokemon(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return stack.is(InkCapsuleItems.FILLED_INK_CAPSULE.get()) && customData != null && customData.copyTag().contains(STORED_POKEMON_KEY);
    }

    public static Pokemon readPokemon(ItemStack stack, RegistryAccess registryAccess) {
        try {
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            if (customData == null) {
                return null;
            }

            CompoundTag root = customData.copyTag();
            if (!root.contains(STORED_POKEMON_KEY)) {
                return null;
            }

            CompoundTag storedPokemon = root.getCompound(STORED_POKEMON_KEY);
            Pokemon pokemon = new Pokemon().loadFromNBT(registryAccess, storedPokemon);
            applyBackupData(root, pokemon);
            normalizeForPartyTransfer(pokemon);
            return pokemon;
        } catch (Exception ignored) {
            return null;
        }
    }

    public static void appendTooltip(ItemStack stack, List<Component> tooltip) {
        try {
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            if (customData == null) {
                return;
            }

            CompoundTag root = customData.copyTag();
            if (!root.contains(STORED_POKEMON_KEY)) {
                return;
            }

            tooltip.add(Component.literal(root.getString(DISPLAY_NAME_KEY)).withStyle(ChatFormatting.AQUA));
            addLabeledLine(tooltip, "Species", root.getString(SPECIES_NAME_KEY));
            addLabeledLine(tooltip, "Level", String.valueOf(root.getInt(LEVEL_KEY)));
            addLabeledLine(tooltip, "Gender", root.getString(GENDER_KEY));
            addLabeledLine(tooltip, "Nature", root.getString(NATURE_KEY));
            addLabeledLine(tooltip, "Ability", root.getString(ABILITY_KEY));
            addLabeledLine(tooltip, "Shiny", root.getBoolean(SHINY_KEY) ? "Yes" : "No");

            String variant = root.getString(VARIANT_KEY);
            if (!variant.isBlank() && !variant.equals("None")) {
                addLabeledLine(tooltip, "Variant", variant);
            }

            CompoundTag ivs = root.getCompound(IVS_KEY);
            tooltip.add(statLine("IVs", ivs.getInt("hp"), ivs.getInt("atk"), ivs.getInt("def"), ivs.getInt("spa"), ivs.getInt("spd"), ivs.getInt("spe"), ChatFormatting.GRAY, ChatFormatting.WHITE));

            CompoundTag evs = root.getCompound(EVS_KEY);
            tooltip.add(statLine("EVs", evs.getInt("hp"), evs.getInt("atk"), evs.getInt("def"), evs.getInt("spa"), evs.getInt("spd"), evs.getInt("spe"), ChatFormatting.DARK_GRAY, ChatFormatting.GRAY));
        } catch (Exception ignored) {
        }
    }

    public static void consumeOneEmptyGiveFilled(ServerPlayer player, InteractionHand hand, ItemStack heldStack, ItemStack filledCapsule) {
        if (heldStack.getCount() == 1) {
            player.setItemInHand(hand, filledCapsule);
            return;
        }

        heldStack.shrink(1);
        if (!player.getInventory().add(filledCapsule)) {
            player.drop(filledCapsule, false);
        }
    }

    public static long getCaptureTick(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return Long.MIN_VALUE;
        }

        CompoundTag root = customData.copyTag();
        return root.contains(CAPTURE_TICK_KEY) ? root.getLong(CAPTURE_TICK_KEY) : Long.MIN_VALUE;
    }

    private static void applyBackupData(CompoundTag root, Pokemon pokemon) {
        applyStats(pokemon, root.getCompound(IVS_KEY), true);
        applyStats(pokemon, root.getCompound(EVS_KEY), false);
        if (root.contains(CURRENT_HEALTH_KEY)) {
            pokemon.setCurrentHealth(root.getInt(CURRENT_HEALTH_KEY));
        }
    }

    private static void normalizeForPartyTransfer(Pokemon pokemon) {
        pokemon.recall();
        pokemon.getStoreCoordinates().set(null);
    }

    private static void applyStats(Pokemon pokemon, CompoundTag values, boolean ivs) {
        applyStat(pokemon, Stats.HP, values.getInt("hp"), ivs);
        applyStat(pokemon, Stats.ATTACK, values.getInt("atk"), ivs);
        applyStat(pokemon, Stats.DEFENCE, values.getInt("def"), ivs);
        applyStat(pokemon, Stats.SPECIAL_ATTACK, values.getInt("spa"), ivs);
        applyStat(pokemon, Stats.SPECIAL_DEFENCE, values.getInt("spd"), ivs);
        applyStat(pokemon, Stats.SPEED, values.getInt("spe"), ivs);
    }

    private static void applyStat(Pokemon pokemon, Stat stat, int value, boolean ivs) {
        if (ivs) {
            pokemon.getIvs().set(stat, value);
            return;
        }
        pokemon.getEvs().set(stat, value);
    }

    private static CompoundTag writeStatsCompound(Pokemon pokemon, boolean ivs) {
        CompoundTag stats = new CompoundTag();
        if (ivs) {
            stats.putInt("hp", pokemon.getIvs().getOrDefault(Stats.HP));
            stats.putInt("atk", pokemon.getIvs().getOrDefault(Stats.ATTACK));
            stats.putInt("def", pokemon.getIvs().getOrDefault(Stats.DEFENCE));
            stats.putInt("spa", pokemon.getIvs().getOrDefault(Stats.SPECIAL_ATTACK));
            stats.putInt("spd", pokemon.getIvs().getOrDefault(Stats.SPECIAL_DEFENCE));
            stats.putInt("spe", pokemon.getIvs().getOrDefault(Stats.SPEED));
            return stats;
        }

        stats.putInt("hp", pokemon.getEvs().getOrDefault(Stats.HP));
        stats.putInt("atk", pokemon.getEvs().getOrDefault(Stats.ATTACK));
        stats.putInt("def", pokemon.getEvs().getOrDefault(Stats.DEFENCE));
        stats.putInt("spa", pokemon.getEvs().getOrDefault(Stats.SPECIAL_ATTACK));
        stats.putInt("spd", pokemon.getEvs().getOrDefault(Stats.SPECIAL_DEFENCE));
        stats.putInt("spe", pokemon.getEvs().getOrDefault(Stats.SPEED));
        return stats;
    }

    private static void addLabeledLine(List<Component> tooltip, String label, String value) {
        tooltip.add(Component.literal(label + ": ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(value).withStyle(ChatFormatting.WHITE)));
    }

    private static Component statLine(String label, int hp, int atk, int def, int spa, int spd, int spe, ChatFormatting labelColor, ChatFormatting valueColor) {
        return Component.literal(label + ": ").withStyle(labelColor)
                .append(shortStat("HP", hp, valueColor))
                .append(Component.literal("  "))
                .append(shortStat("Atk", atk, valueColor))
                .append(Component.literal("  "))
                .append(shortStat("Def", def, valueColor))
                .append(Component.literal("  "))
                .append(shortStat("SpA", spa, valueColor))
                .append(Component.literal("  "))
                .append(shortStat("SpD", spd, valueColor))
                .append(Component.literal("  "))
                .append(shortStat("Spe", spe, valueColor));
    }

    private static Component shortStat(String label, int value, ChatFormatting valueColor) {
        return Component.literal(label + " ").withStyle(ChatFormatting.DARK_GRAY)
                .append(Component.literal(String.valueOf(value)).withStyle(valueColor));
    }

    private static String formatGender(Gender gender) {
        if (gender == null) {
            return "Unknown";
        }

        return switch (gender) {
            case MALE -> "Male";
            case FEMALE -> "Female";
            case GENDERLESS -> "Genderless";
        };
    }

    private static String formatVariant(Set<String> aspects) {
        if (aspects == null || aspects.isEmpty()) {
            return "None";
        }

        List<String> cleaned = new ArrayList<>(aspects);
        cleaned.removeIf(value -> value == null || value.isBlank() || value.equalsIgnoreCase("base") || value.equalsIgnoreCase("shiny"));
        if (cleaned.isEmpty()) {
            return "None";
        }

        return cleaned.stream().map(InkCapsuleData::cleanText).sorted().collect(Collectors.joining(", "));
    }

    private static String cleanText(String value) {
        if (value == null || value.isBlank()) {
            return "Unknown";
        }
        String text = value;
        int lastDot = text.lastIndexOf('.');
        if (lastDot >= 0 && lastDot < text.length() - 1) {
            text = text.substring(lastDot + 1);
        }
        text = text.replace('_', ' ').replace('-', ' ').trim();
        int braceIndex = text.indexOf('{');
        if (braceIndex >= 0) {
            text = text.substring(0, braceIndex).trim();
        }
        if (text.isBlank()) {
            return "Unknown";
        }
        return java.util.Arrays.stream(text.split("\\s+"))
                .filter(part -> !part.isBlank())
                .map(part -> part.substring(0, 1).toUpperCase(Locale.ROOT) + part.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" "));
    }
}
