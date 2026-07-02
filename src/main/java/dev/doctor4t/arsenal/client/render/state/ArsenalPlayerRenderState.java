package dev.doctor4t.arsenal.client.render.state;

import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.item.ItemStack;

public interface ArsenalPlayerRenderState {
    ItemRenderState arsenal$getBackWeaponRenderState();

    ItemStack arsenal$getBackWeaponStack();

    void arsenal$setBackWeaponStack(ItemStack stack);

    boolean arsenal$isBackWeaponBig();

    void arsenal$setBackWeaponBig(boolean big);

    boolean arsenal$isBackWeaponShield();

    void arsenal$setBackWeaponShield(boolean shield);

    boolean arsenal$hideAnchorblade(boolean leftArm);

    void arsenal$setHideAnchorblades(boolean leftArm, boolean rightArm);
}
