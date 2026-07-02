package dev.doctor4t.arsenal.util;

import dev.doctor4t.arsenal.cca.ArsenalComponents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.slot.Slot;

public class BackSlot extends Slot {
    private final PlayerEntity player;

    public BackSlot(Inventory inventory, int index, int x, int y, PlayerEntity player) {
        super(inventory, index, x, y);
        this.player = player;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        if (!this.player.getEntityWorld().isClient()) {
            ArsenalComponents.BACK_WEAPON_COMPONENT.sync(this.player);
        }
    }
}
