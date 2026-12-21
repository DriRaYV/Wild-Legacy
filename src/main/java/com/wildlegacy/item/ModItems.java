package com.wildlegacy.item;

import com.wildlegacy.entity.ModEntities;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems("wildlegacy");

    public static final DeferredItem<SpawnEggItem> ELEPHANT_SPAWN_EGG =
            ITEMS.registerItem(
                    "elephant_spawn_egg",
                    properties -> new SpawnEggItem(
                            properties.spawns(ModEntities.ELEPHANT.get())
                    )
            );

    public static final DeferredItem<Item> ELEPHANT_BLANKET =
            ITEMS.registerSimpleItem(
                    "elephant_blanket",
                    properties -> properties.stacksTo(1)
            );

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(ModItems::addCreative);
    }

    private static void addCreative(
            BuildCreativeModeTabContentsEvent event) {

        if (event.getTabKey().equals(CreativeModeTabs.SPAWN_EGGS)) {
            event.accept(ELEPHANT_SPAWN_EGG.get());
        }

        if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
            event.accept(ELEPHANT_BLANKET.get());
        }
    }
}
