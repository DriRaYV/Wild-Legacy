package com.wildlegacy;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import com.wildlegacy.entity.ModEntities;
import com.wildlegacy.client.renderer.ElephantRenderer;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.bus.api.IEventBus;
// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = WildLegacy.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = WildLegacy.MODID, value = Dist.CLIENT)
public class WildLegacyClient {
    public WildLegacyClient(IEventBus modEventBus, ModContainer container) {        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        RENDERERS.registerRenderer(
                ModEntities.ELEPHANT,
                ElephantRenderer::new
        );

        RENDERERS.register(modEventBus);
    }

    private static final DependentDeferredRegister.EntityRenderers RENDERERS =
            DependentDeferredRegister.createEntityRenderers("wildlegacy");

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        WildLegacy.LOGGER.info("HELLO FROM CLIENT SETUP");
        WildLegacy.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }
}
