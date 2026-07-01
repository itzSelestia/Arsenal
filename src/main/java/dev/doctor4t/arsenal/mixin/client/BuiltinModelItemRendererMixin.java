package dev.doctor4t.arsenal.mixin.client;

import dev.doctor4t.arsenal.util.ArsenalConfig;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.model.special.TridentModelRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TridentModelRenderer.class)
public class BuiltinModelItemRendererMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void arsenal$useCustomTridentRenderer(ItemDisplayContext displayContext, MatrixStack matrices,
                                                   OrderedRenderCommandQueue queue, int light, int overlay,
                                                   boolean glint, int outlineColor, CallbackInfo ci) {
        if (ArsenalConfig.CUSTOM_TRIDENT_RENDERING) {
            ci.cancel();
        }
    }
}
