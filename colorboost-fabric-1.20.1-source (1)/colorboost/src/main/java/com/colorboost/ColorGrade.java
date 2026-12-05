package com.colorboost;

import com.colorboost.mixin.PostEffectProcessorAccessor;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.JsonEffectShaderProgram;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.util.Identifier;

public final class ColorGrade {
    private static final Identifier POST = new Identifier("colorboost", "shaders/post/colorgrade.json");

    private static PostEffectProcessor processor;
    private static int width = -1, height = -1;
    private static boolean failed = false;
    public static String error = null;
    public static boolean notified = false;

    private ColorGrade() {}

    /** Called after the world (and hand) is drawn, before the HUD. */
    public static void render(float tickDelta) {
        if (!Config.enabled || Config.isNeutral() || failed) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        try {
            if (processor == null) {
                processor = new PostEffectProcessor(
                        mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(), POST);
                width = -1;
            }
            int fw = mc.getWindow().getFramebufferWidth();
            int fh = mc.getWindow().getFramebufferHeight();
            if (fw != width || fh != height) {
                processor.setupDimensions(fw, fh);
                width = fw;
                height = fh;
            }

            for (PostEffectPass pass : ((PostEffectProcessorAccessor) processor).colorboost$getPasses()) {
                JsonEffectShaderProgram p = pass.getProgram();
                p.getUniformByNameOrDummy("Saturation").set((float) Config.saturation);
                p.getUniformByNameOrDummy("Contrast").set((float) Config.contrast);
                p.getUniformByNameOrDummy("Brightness").set((float) Config.brightness);
                p.getUniformByNameOrDummy("Hue").set((float) Config.hue);
            }

            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            processor.render(tickDelta);
            mc.getFramebuffer().beginWrite(true);
        } catch (Exception e) {
            failed = true;
            error = String.valueOf(e);
            System.err.println("[ColorBoost] Shader failed, effect disabled: " + e);
            e.printStackTrace();
        }
    }

    /** Called on resource reload (F3+T) so the shader is rebuilt. */
    public static void reset() {
        if (processor != null) {
            processor.close();
            processor = null;
        }
        failed = false;
        error = null;
        notified = false;
        width = -1;
        height = -1;
    }
}
