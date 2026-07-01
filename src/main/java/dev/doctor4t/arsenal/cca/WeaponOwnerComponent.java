package dev.doctor4t.arsenal.cca;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Uuids;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class WeaponOwnerComponent {
    private static final String OWNER = "arsenal_owner";
    private final ItemStack stack;

    public WeaponOwnerComponent(ItemStack stack) {
        this.stack = stack;
    }

    public @Nullable UUID getOwner() {
        UUID owner = this.stack.get(ArsenalComponents.WEAPON_OWNER);
        if (owner != null) {
            return owner;
        }

        // Preserve owner data written by development builds during the 1.21.11 port.
        NbtComponent data = this.stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        return data.copyNbt().get(OWNER, Uuids.CODEC).orElse(null);
    }

    public void setOwner(UUID uuid) {
        this.stack.set(ArsenalComponents.WEAPON_OWNER, uuid);
    }

    public static final class Accessor {
        public WeaponOwnerComponent get(ItemStack stack) {
            return new WeaponOwnerComponent(stack);
        }
    }
}
