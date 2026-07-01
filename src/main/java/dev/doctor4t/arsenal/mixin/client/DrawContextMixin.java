package dev.doctor4t.arsenal.mixin.client;

import dev.doctor4t.arsenal.client.ArsenalClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrawContext.class)
public abstract class DrawContextMixin {

    @Inject(method = "drawItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;III)V", at = @At("HEAD"))
    private void arsenal$modelCheck(LivingEntity entity, World world, ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
        ArsenalClient.currentMode = ItemDisplayContext.GUI;
    }

}
