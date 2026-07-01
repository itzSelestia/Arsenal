package dev.doctor4t.arsenal;

import dev.doctor4t.arsenal.cca.BackWeaponComponent;
import dev.doctor4t.arsenal.cca.ArsenalComponents;
import dev.doctor4t.arsenal.index.*;
import dev.doctor4t.arsenal.network.ArsenalPayloads;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

public class Arsenal implements ModInitializer {
    public static final String MOD_ID = "arsenal";

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ArsenalComponents.initialize();
        ArsenalEntities.initialize();
        ArsenalItems.initialize();
        ArsenalEnchantments.initialize();
        ArsenalSounds.initialize();
        ArsenalParticles.initialize();
        ArsenalStatusEffects.initialize();

        PayloadTypeRegistry.playC2S().register(ArsenalPayloads.HoldWeapon.ID, ArsenalPayloads.HoldWeapon.CODEC);
        PayloadTypeRegistry.playC2S().register(ArsenalPayloads.SwapWeapon.ID, ArsenalPayloads.SwapWeapon.CODEC);
        PayloadTypeRegistry.playC2S().register(ArsenalPayloads.SwapInventory.ID, ArsenalPayloads.SwapInventory.CODEC);
        PayloadTypeRegistry.playS2C().register(ArsenalPayloads.Sweep.ID, ArsenalPayloads.Sweep.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ArsenalPayloads.HoldWeapon.ID, (payload, context) ->
                BackWeaponComponent.setHoldingBackWeapon(context.player(), payload.holding()));

        ServerPlayNetworking.registerGlobalReceiver(ArsenalPayloads.SwapWeapon.ID, (payload, context) -> {
            var player = context.player();
            if (!player.isSpectator()) {
                boolean toggled = BackWeaponComponent.isHoldingBackWeapon(player);
                BackWeaponComponent.setHoldingBackWeapon(player, false);
                ItemStack itemStack = BackWeaponComponent.getBackWeapon(player);
                boolean success = BackWeaponComponent.setBackWeapon(player, player.getStackInHand(Hand.MAIN_HAND));
                if (success) {
                    player.setStackInHand(Hand.MAIN_HAND, itemStack);
                }
                player.clearActiveItem();
                BackWeaponComponent.setHoldingBackWeapon(player, toggled);
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(ArsenalPayloads.SwapInventory.ID, (payload, context) -> {
            var player = context.player();
            int slotId = payload.slotId();
            if (!player.isSpectator()) {
                if (!player.currentScreenHandler.isValid(slotId)) {
                    return;
                }
                Slot slot = player.currentScreenHandler.getSlot(slotId);
                ItemStack itemStack = BackWeaponComponent.getBackWeapon(player);
                boolean success = BackWeaponComponent.setBackWeapon(player, slot.getStack());
                if (success) {
                    slot.setStack(itemStack);
                }
            }
        });
    }
}
