package com.example.particleform.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class ParticleFormClient implements ClientModInitializer {
    private static KeyBinding cycleKey;
    private static KeyBinding disguiseKey;

    @Override
    public void onInitializeClient() {
        cycleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.particleform.cycle", GLFW.GLFW_KEY_V, "key.categories.particleform"));
        disguiseKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.particleform.disguise", GLFW.GLFW_KEY_B, "key.categories.particleform"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            while (cycleKey.wasPressed()) {
                Form next = FormState.form.next();
                // Skip DISGUISED if nothing has been picked yet.
                if (next == Form.DISGUISED && FormState.disguise == null) next = next.next();
                FormState.form = next;
            }

            while (disguiseKey.wasPressed()) {
                if (client.crosshairTarget instanceof BlockHitResult hit
                        && hit.getType() == HitResult.Type.BLOCK) {
                    BlockState state = client.world.getBlockState(hit.getBlockPos());
                    if (!state.isAir()) {
                        FormState.disguise = state;
                        FormState.form = Form.DISGUISED;
                    }
                }
            }

            ParticleSpawner.tick(client);
        });

        HudRenderCallback.EVENT.register(ParticleFormClient::renderLabel);
    }

    private static void renderLabel(DrawContext ctx, net.minecraft.client.render.RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        Text label = switch (FormState.form) {
            case HUMAN -> Text.translatable("particleform.form.human");
            case SWARM -> Text.translatable("particleform.form.swarm");
            case CUBE -> Text.translatable("particleform.form.cube");
            case DISGUISED -> Text.translatable("particleform.form.disguised",
                    FormState.disguise.getBlock().getName());
        };

        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();
        ctx.drawCenteredTextWithShadow(mc.textRenderer, label, w / 2, h - 62, 0xFFFFFF);
    }
}
