package dev.doctor4t.arsenal.mixin.client;

import dev.doctor4t.arsenal.client.render.state.ArsenalPlayerRenderState;
import dev.doctor4t.arsenal.index.ArsenalItems;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.state.ArmedEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemFeatureRenderer.class)
public abstract class HeldItemFeatureRendererMixin {
    @Inject(method = "renderItem", at = @At(value = "HEAD"), cancellable = true)
    private void arsenal$thrown(ArmedEntityRenderState state, ItemRenderState itemState, ItemStack stack, Arm arm, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        if (stack.isOf(ArsenalItems.ANCHORBLADE)
                && state instanceof ArsenalPlayerRenderState arsenalState
                && arsenalState.arsenal$hideAnchorblade(arm == Arm.LEFT)) {
            ci.cancel();
        }
    }
}
