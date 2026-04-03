package com.inkcapsules.mod;

import com.inkcapsules.mod.event.InkCapsuleInteractionHandler;
import com.inkcapsules.mod.registry.InkCapsuleItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(InkCapsules.MODID)
public final class InkCapsules {
    public static final String MODID = "inkcapsules";

    public InkCapsules(IEventBus modBus, ModContainer modContainer) {
        InkCapsuleItems.register(modBus);
        modBus.addListener(this::addCreativeTabEntries);
        NeoForge.EVENT_BUS.register(new InkCapsuleInteractionHandler());
    }

    private void addCreativeTabEntries(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(InkCapsuleItems.INK_CAPSULE);
            event.accept(InkCapsuleItems.FILLED_INK_CAPSULE);
        }
    }
}
