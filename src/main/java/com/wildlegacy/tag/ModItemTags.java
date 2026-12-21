package com.wildlegacy.tag;

import com.wildlegacy.WildLegacy;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModItemTags {

    public static final TagKey<Item> ELEPHANT_FOOD = TagKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(WildLegacy.MODID, "elephant_food")
    );

    private ModItemTags() {
    }
}
