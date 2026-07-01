package dev.doctor4t.arsenal.mixin.client;

import dev.doctor4t.arsenal.cca.BackWeaponComponent;
import dev.doctor4t.arsenal.client.render.feature.BackWeaponFeatureRenderer;
import dev.doctor4t.arsenal.client.render.state.ArsenalPlayerRenderState;
import dev.doctor4t.arsenal.index.ArsenalEnchantments;
import dev.doctor4t.arsenal.index.ArsenalItems;
import dev.doctor4t.arsenal.index.ArsenalTags;
import dev.doctor4t.arsenal.util.AnchorOwner;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin extends LivingEntityRenderer<AbstractClientPlayerEntity, PlayerEntityRenderState, PlayerEntityModel> {
    public PlayerEntityRendererMixin(EntityRendererFactory.Context context, PlayerEntityModel model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void arsenal$addBackWeaponFeature(EntityRendererFactory.Context context, boolean slim, CallbackInfo ci) {
        this.addFeature(new BackWeaponFeatureRenderer(this));
    }

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V", at = @At("TAIL"))
    private void arsenal$updateFeatureState(PlayerLikeEntity renderedPlayer, PlayerEntityRenderState state,
                                            float tickDelta, CallbackInfo ci) {
        ArsenalPlayerRenderState arsenalState = (ArsenalPlayerRenderState) state;
        if (!(renderedPlayer instanceof AbstractClientPlayerEntity player)) {
            arsenalState.arsenal$setBackWeaponStack(ItemStack.EMPTY);
            arsenalState.arsenal$getBackWeaponRenderState().clear();
            arsenalState.arsenal$setHideAnchorblades(false, false);
            return;
        }
        ItemStack backWeapon = BackWeaponComponent.isHoldingBackWeapon(player)
                ? ItemStack.EMPTY
                : BackWeaponComponent.getBackWeapon(player).copy();
        arsenalState.arsenal$setBackWeaponStack(backWeapon);
        arsenalState.arsenal$setBackWeaponBig(backWeapon.isIn(ArsenalTags.BIG_WEAPONS));
        arsenalState.arsenal$setBackWeaponShield(backWeapon.isIn(ArsenalTags.SHIELDS));

        if (backWeapon.isEmpty()) {
            arsenalState.arsenal$getBackWeaponRenderState().clear();
        } else {
            MinecraftClient.getInstance().getItemModelManager().updateForLivingEntity(
                    arsenalState.arsenal$getBackWeaponRenderState(), backWeapon, ItemDisplayContext.FIXED, player);
            state.field_53536 = Math.min(state.field_53536, 0.0F);
            state.field_53537 = Math.min(state.field_53537, 40.0F);
        }

        boolean hideMain = arsenal$hasActiveAnchor(player, Hand.MAIN_HAND);
        boolean hideOff = arsenal$hasActiveAnchor(player, Hand.OFF_HAND);
        boolean leftIsMain = player.getMainArm() == Arm.LEFT;
        arsenalState.arsenal$setHideAnchorblades(
                leftIsMain ? hideMain : hideOff,
                leftIsMain ? hideOff : hideMain);
    }

    private static boolean arsenal$hasActiveAnchor(AbstractClientPlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!stack.isOf(ArsenalItems.ANCHORBLADE) || !(player instanceof AnchorOwner owner)) {
            return false;
        }
        return owner.arsenal$isAnchorActive(hand, ArsenalEnchantments.hasReeling(stack));
    }
}
