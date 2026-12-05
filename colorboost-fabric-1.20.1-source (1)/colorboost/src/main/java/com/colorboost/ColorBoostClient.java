package com.colorboost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ColorBoostClient implements ClientModInitializer {
    private static KeyBinding menuKey, toggleKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.colorboost.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.colorboost"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.colorboost.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_L, "category.colorboost"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (ColorGrade.error != null && !ColorGrade.notified && client.player != null) {
                ColorGrade.notified = true;
                client.player.sendMessage(Text.literal("[Color Boost] shader failed: " + ColorGrade.error), false);
            }
            while (menuKey.wasPressed()) {
                client.setScreen(new ConfigScreen(client.currentScreen));
            }
            while (toggleKey.wasPressed()) {
                Config.enabled = !Config.enabled;
                Config.save();
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("Color Boost: " + (Config.enabled ? "ON" : "OFF")), true);
                }
            }
        });

        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public Identifier getFabricId() {
                        return new Identifier("colorboost", "reload");
                    }

                    @Override
                    public void reload(ResourceManager manager) {
                        MinecraftClient.getInstance().execute(ColorGrade::reset);
                    }
                });
    }
}
