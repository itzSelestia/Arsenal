package dev.doctor4t.arsenal.mixin.client;

import dev.doctor4t.arsenal.client.render.state.ArsenalPlayerRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerEntityRenderState.class)
public class PlayerEntityRenderStateMixin implements ArsenalPlayerRenderState {
    @Unique
    private final ItemRenderState arsenal$backWeaponRenderState = new ItemRenderState();
    @Unique
    private ItemStack arsenal$backWeaponStack = ItemStack.EMPTY;
    @Unique
    private boolean arsenal$backWeaponBig;
    @Unique
    private boolean arsenal$backWeaponShield;
    @Unique
    private boolean arsenal$hideLeftAnchorblade;
    @Unique
    private boolean arsenal$hideRightAnchorblade;

    @Override
    public ItemRenderState arsenal$getBackWeaponRenderState() {
        return this.arsenal$backWeaponRenderState;
    }

    @Override
    public ItemStack arsenal$getBackWeaponStack() {
        return this.arsenal$backWeaponStack;
    }

    @Override
    public void arsenal$setBackWeaponStack(ItemStack stack) {
        this.arsenal$backWeaponStack = stack;
    }

    @Override
    public boolean arsenal$isBackWeaponBig() {
        return this.arsenal$backWeaponBig;
    }

    @Override
    public void arsenal$setBackWeaponBig(boolean big) {
        this.arsenal$backWeaponBig = big;
    }

    @Override
    public boolean arsenal$isBackWeaponShield() {
        return this.arsenal$backWeaponShield;
    }

    @Override
    public void arsenal$setBackWeaponShield(boolean shield) {
        this.arsenal$backWeaponShield = shield;
    }

    @Override
    public boolean arsenal$hideAnchorblade(boolean leftArm) {
        return leftArm ? this.arsenal$hideLeftAnchorblade : this.arsenal$hideRightAnchorblade;
    }

    @Override
    public void arsenal$setHideAnchorblades(boolean leftArm, boolean rightArm) {
        this.arsenal$hideLeftAnchorblade = leftArm;
        this.arsenal$hideRightAnchorblade = rightArm;
    }
}
