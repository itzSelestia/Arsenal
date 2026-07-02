package dev.doctor4t.arsenal.mixin.client;

import dev.doctor4t.arsenal.Arsenal;
import dev.doctor4t.arsenal.util.BackSlot;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.RecipeBookScreen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends RecipeBookScreen<PlayerScreenHandler> {
    @Unique
    private static final Identifier ARSENAL$SLOT_TEXTURE = Arsenal.id("textures/item/weapon_slot.png");

    public InventoryScreenMixin(PlayerScreenHandler screenHandler, RecipeBookWidget<?> recipeBook,
                                PlayerInventory playerInventory, Text text) {
        super(screenHandler, recipeBook, playerInventory, text);
    }

    @Inject(method = "drawBackground", at = @At(value = "TAIL"))
    private void arsenal$drawSlots(DrawContext context, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        int i = this.x + 76;
        int j = this.y + 43;
        context.drawTexture(RenderPipelines.GUI_TEXTURED, HandledScreen.BACKGROUND_TEXTURE, i, j, 76, 61, 18, 18, 256, 256);
        this.handler.slots.stream()
                .filter(BackSlot.class::isInstance)
                .findFirst()
                .filter(slot -> !slot.hasStack())
                .ifPresent(slot -> context.drawTexture(RenderPipelines.GUI_TEXTURED, ARSENAL$SLOT_TEXTURE,
                        i + 1, j + 1, 0, 0, 16, 16, 16, 16));
    }
}
