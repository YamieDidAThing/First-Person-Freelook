package com.yamieserver.firstperson_freelook;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

@Mod(FirstPersonFreelook.MOD_ID)
public class FirstPersonFreelook {
    public static final String MOD_ID = "firstperson_freelook";

    public static final KeyMapping FREE_LOOK_KEY = new KeyMapping(
            "key.freelook.hold",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_ALT,
            "key.categories.freelook");

    public FirstPersonFreelook(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, FreeLookConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(FREE_LOOK_KEY));

        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "body_dot"), CenterDot::render));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false,
                ViewportEvent.ComputeFov.class, CenterDot::captureFov);

        NeoForge.EVENT_BUS.addListener((RenderHandEvent event) -> {
            if (FreeLook.update()) event.setCanceled(true);
        });

        NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Pre event) -> {
            if (event.getName().equals(VanillaGuiLayers.CROSSHAIR) && FreeLook.update()) {
                event.setCanceled(true);
            }
        });
    }
}
