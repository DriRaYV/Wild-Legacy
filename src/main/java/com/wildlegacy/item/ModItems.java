package com.wildlegacy.item;

import com.wildlegacy.entity.ModEntities;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.food.FoodProperties;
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

    public static final DeferredItem<Item> WILD_LEGACY_ICON =
            ITEMS.registerSimpleItem(
                    "wild_legacy_icon",
                    properties -> properties.stacksTo(1)
            );

    public static final DeferredItem<Item> ELEPHANT_BLANKET =
            ITEMS.registerSimpleItem(
                    "elephant_blanket",
                    properties -> properties.stacksTo(1)
            );

    public static final DeferredItem<StrongLeadItem> STRONG_LEAD =
            ITEMS.registerItem(
                    "strong_lead",
                    StrongLeadItem::new
            );

    public static final DeferredItem<Item> ELEPHANT_LEATHER =
            ITEMS.registerSimpleItem("elephant_leather");

    public static final DeferredItem<Item> IVORY =
            ITEMS.registerSimpleItem("ivory");

    public static final DeferredItem<Item> RAW_ELEPHANT_MEAT =
            ITEMS.registerSimpleItem(
                    "raw_elephant_meat",
                    properties -> properties.food(
                            new FoodProperties.Builder()
                                    .nutrition(2)
                                    .saturationModifier(0.2F)
                                    .build()
                    )
            );

    public static final DeferredItem<Item> COOKED_ELEPHANT_MEAT =
            ITEMS.registerSimpleItem(
                    "cooked_elephant_meat",
                    properties -> properties.food(
                            new FoodProperties.Builder()
                                    .nutrition(8)
                                    .saturationModifier(0.8F)
                                    .build()
                    )
            );

    public static final DeferredItem<ProtectorWhistleItem> PROTECTOR_WHISTLE =
            ITEMS.registerItem(
                    "protector_whistle",
                    properties -> new ProtectorWhistleItem(
                            properties.stacksTo(1).rarity(Rarity.RARE)
                    )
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
            event.accept(STRONG_LEAD.get());
            event.accept(PROTECTOR_WHISTLE.get());
        }

        if (event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) {
            event.accept(ELEPHANT_LEATHER.get());
            event.accept(IVORY.get());
        }

        if (event.getTabKey().equals(CreativeModeTabs.FOOD_AND_DRINKS)) {
            event.accept(RAW_ELEPHANT_MEAT.get());
            event.accept(COOKED_ELEPHANT_MEAT.get());
        }
    }
}
