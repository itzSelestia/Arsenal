package dev.doctor4t.arsenal.mixin;

import dev.doctor4t.arsenal.client.ArsenalClient;
import dev.doctor4t.arsenal.network.ArsenalPayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HandledScreen.class)
public class HandledScreenMixin<T extends ScreenHandler> {
    @Shadow
    @Nullable
    protected Slot focusedSlot;
    @Shadow
    @Final
    protected T handler;

    @Inject(method = "onMouseClick(Lnet/minecraft/client/gui/Click;)V", at = @At("HEAD"), cancellable = true)
    private void arsenal$onMouseClick(Click click, CallbackInfo ci) {
        if (this.focusedSlot != null && this.handler.getCursorStack().isEmpty()) {
            if (ArsenalClient.swapKeybind.matchesMouse(click)) {
                int slotId = this.focusedSlot.id;
                ClientPlayNetworking.send(new ArsenalPayloads.SwapInventory(slotId));
                ci.cancel();
            }
        }
    }

    @Inject(method = "handleHotbarKeyPressed", at = @At("HEAD"), cancellable = true)
    private void arsenal$handleHotbarKeyPressed(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        if (this.handler.getCursorStack().isEmpty() && this.focusedSlot != null) {
            if (ArsenalClient.swapKeybind.matchesKey(input)) {
                int slotId = this.focusedSlot.id;
                ClientPlayNetworking.send(new ArsenalPayloads.SwapInventory(slotId));
                cir.setReturnValue(true);
            }
        }
    }
}
