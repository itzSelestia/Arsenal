package dev.doctor4t.arsenal.mixin;

import dev.doctor4t.arsenal.cca.BackWeaponComponent;
import dev.doctor4t.arsenal.util.BackSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AbstractCraftingScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerScreenHandler.class)
public abstract class PlayerScreenHandlerMixin extends AbstractCraftingScreenHandler {
    public PlayerScreenHandlerMixin(ScreenHandlerType<?> screenHandlerType, int i) {
        super(screenHandlerType, i, 2, 2);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void arsenal$init(PlayerInventory inventory, boolean onServer, PlayerEntity owner, CallbackInfo ci) {
        this.addSlot(new BackSlot(BackWeaponComponent.getBackWeaponInventory(inventory.player), 0, 77, 44, inventory.player));
    }

    @Inject(method = "quickMove", at = @At("HEAD"), cancellable = true)
    private void arsenal$quickMoveToBackSlot(PlayerEntity player, int slotIndex,
                                             CallbackInfoReturnable<ItemStack> cir) {
        if (slotIndex < PlayerScreenHandler.INVENTORY_START
                || slotIndex >= PlayerScreenHandler.HOTBAR_END
                || this.slots.size() <= PlayerScreenHandler.OFFHAND_ID + 1) {
            return;
        }

        int backSlotIndex = this.slots.size() - 1;
        if (!(this.slots.get(backSlotIndex) instanceof BackSlot backSlot) || backSlot.hasStack()) {
            return;
        }

        net.minecraft.screen.slot.Slot sourceSlot = this.slots.get(slotIndex);
        if (!sourceSlot.hasStack() || !backSlot.canInsert(sourceSlot.getStack())) {
            return;
        }

        ItemStack sourceStack = sourceSlot.getStack();
        ItemStack originalStack = sourceStack.copy();
        if (!this.insertItem(sourceStack, backSlotIndex, backSlotIndex + 1, false)) {
            return;
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.setStack(ItemStack.EMPTY, originalStack);
        } else {
            sourceSlot.markDirty();
        }
        sourceSlot.onTakeItem(player, sourceStack);
        cir.setReturnValue(originalStack);
    }
}
