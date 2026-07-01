package dev.doctor4t.arsenal.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.doctor4t.arsenal.cca.BackWeaponComponent;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Shadow private static Identifier HOTBAR_SELECTION_TEXTURE;
    @Shadow private static Identifier HOTBAR_OFFHAND_LEFT_TEXTURE;
    @Shadow private static Identifier HOTBAR_OFFHAND_RIGHT_TEXTURE;

    @Shadow
    private ItemStack currentStack;

    @Shadow
    protected abstract PlayerEntity getCameraPlayer();

    @Shadow
    protected abstract void renderHotbarItem(DrawContext context, int x, int y, RenderTickCounter tickCounter, PlayerEntity player, ItemStack stack, int seed);

    @Inject(method = "renderHotbar", at = @At("TAIL"))
    private void arsenal$renderWeaponSlot(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        PlayerEntity player = this.getCameraPlayer();
        if (player == null) return;
        ItemStack stack = BackWeaponComponent.getBackWeapon(player);
        if (!stack.isEmpty()) {
            int scaledHeight = context.getScaledWindowHeight();
            int i = context.getScaledWindowWidth() / 2;
            if (BackWeaponComponent.isHoldingBackWeapon(player)) {
                context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, HOTBAR_SELECTION_TEXTURE, i - 12, scaledHeight - 23 - 70, 24, 23);

                int o = i - 90 + 4 * 20 + 2;
                int p = scaledHeight - 19 - 70;
                this.renderHotbarItem(context, o, p, tickCounter, player, stack, 1);
            } else {
                Arm arm = player.getMainArm().getOpposite();
                if (arm == Arm.RIGHT) {
                    context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, HOTBAR_OFFHAND_LEFT_TEXTURE, i - 91 - 29, scaledHeight - 23, 29, 24);
                } else {
                    context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, HOTBAR_OFFHAND_RIGHT_TEXTURE, i + 91, scaledHeight - 23, 29, 24);
                }

                int n = scaledHeight - 16 - 3;
                if (arm == Arm.RIGHT) {
                    this.renderHotbarItem(context, i - 91 - 26, n, tickCounter, player, stack, 0);
                } else {
                    this.renderHotbarItem(context, i + 91 + 10, n, tickCounter, player, stack, 0);
                }
            }
        }
    }

    @WrapOperation(method = "renderHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V", ordinal = 1))
    private void arsenal$selection(DrawContext instance, RenderPipeline pipeline, Identifier texture, int x, int y, int width, int height, Operation<Void> original) {
        if (this.getCameraPlayer() != null && BackWeaponComponent.isHoldingBackWeapon(this.getCameraPlayer())) {
            return;
        }
        original.call(instance, pipeline, texture, x, y, width, height);
    }
}
