package ru.example.nonightvision.mixin;

import net.minecraft.client.render.GameRenderer;
import ru.example.nonightvision.NoNightVisionClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    // Only change the renderer's strength calculation, not the status effect itself.
    @Inject(method = "getNightVisionStrength", at = @At("HEAD"), cancellable = true)
    private static void noNightVisionVisuals$disableBrightness(
            LivingEntity entity, float tickProgress, CallbackInfoReturnable<Float> cir) {
        if (NoNightVisionClient.isSuppressed()) {
            cir.setReturnValue(0.0F);
        }
    }
}
