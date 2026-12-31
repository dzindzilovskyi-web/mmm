package com.example.armorglow.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    private boolean armorglow$shouldHighlight() {
        Entity self = (Entity) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null
                && client.player != null
                && self instanceof PlayerEntity
                && self != client.player;
    }

    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void armorglow$glow(CallbackInfoReturnable<Boolean> cir) {
        if (armorglow$shouldHighlight()) cir.setReturnValue(true);
    }

    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void armorglow$color(CallbackInfoReturnable<Integer> cir) {
        if (armorglow$shouldHighlight()) cir.setReturnValue(0xFF0000);
    }
}
