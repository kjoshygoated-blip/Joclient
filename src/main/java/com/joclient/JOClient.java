package com.joclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class JOClient implements ClientModInitializer {
    public static KeyBinding openSettings;

    @Override
    public void onInitializeClient() {
        JOConfig.get();
        openSettings = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.joclient.settings", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.joclient"));

        HudRenderCallback.EVENT.register(HudRenderer::render);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            CpsTracker.tick(mc);

            // Swap the vanilla title screen for ours.
            if (mc.currentScreen != null && mc.currentScreen.getClass() == TitleScreen.class) {
                mc.setScreen(new JOTitleScreen());
                return;
            }

            while (openSettings.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new SettingsScreen(null));
            }
        });

        // JOClient button on the pause menu.
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof GameMenuScreen) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("JOClient"),
                        b -> client.setScreen(new SettingsScreen(screen))).dimensions(6, h - 26, 90, 20).build());
            }
        });
    }
}
