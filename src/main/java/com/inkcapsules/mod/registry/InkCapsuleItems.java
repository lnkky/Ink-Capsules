package com.inkcapsules.mod.registry;

import com.inkcapsules.mod.InkCapsules;
import com.inkcapsules.mod.item.FilledInkCapsuleItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class InkCapsuleItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(InkCapsules.MODID);

    public static final DeferredItem<Item> INK_CAPSULE = ITEMS.registerItem(
            "ink_capsule",
            properties -> new Item(properties.stacksTo(64))
    );

    public static final DeferredItem<Item> FILLED_INK_CAPSULE = ITEMS.registerItem(
            "filled_ink_capsule",
            properties -> new FilledInkCapsuleItem(properties.stacksTo(1))
    );

    private InkCapsuleItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
