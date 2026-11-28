package com.example.particleform.mixin;

import com.example.particleform.client.FormState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerRendererMixin {
    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), cancellable = true)
    private void particleform$hide(AbstractClientPlayerEntity player, float yaw, float tickDelta,
                                   MatrixStack matrices, VertexConsumerProvider vcp, int light,
                                   CallbackInfo ci) {
        if (player == MinecraftClient.getInstance().player && FormState.hidesPlayer()) {
            ci.cancel();
        }
    }
}
