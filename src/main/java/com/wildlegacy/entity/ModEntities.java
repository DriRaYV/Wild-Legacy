package com.wildlegacy.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {

    public static final DeferredRegister.Entities ENTITY_TYPES =
            DeferredRegister.createEntities("wildlegacy");

    public static final DeferredHolder<EntityType<?>, EntityType<ElephantEntity>> ELEPHANT =
            ENTITY_TYPES.registerEntityType(
                    "elephant",
                    ElephantEntity::new,
                    MobCategory.CREATURE,
                    builder -> builder
                            .sized(1.8F, 3.4F)
                            .passengerAttachments(3.1F)
            );

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(ModEntities::registerAttributes);
        modEventBus.addListener(ModSpawnPlacements::register);
    }

    private static void registerAttributes(
            EntityAttributeCreationEvent event
    ) {
        event.put(
                ELEPHANT.get(),
                ElephantEntity.createAttributes().build()
        );
    }
}
