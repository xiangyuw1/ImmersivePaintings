package net.conczin.immersive_paintings.mixin;

import net.conczin.immersive_paintings.client.PaintingWorkers;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "close", at = @At("HEAD"))
    private void immersivePaintings$stopWorkers(CallbackInfo callback) {
        PaintingWorkers.shutdown();
    }
}
