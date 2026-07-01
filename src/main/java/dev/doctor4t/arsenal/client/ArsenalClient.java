package dev.doctor4t.arsenal.client;

import dev.doctor4t.arsenal.Arsenal;
import dev.doctor4t.arsenal.cca.BackWeaponComponent;
import dev.doctor4t.arsenal.client.particle.contract.ColoredParticleInitialData;
import dev.doctor4t.arsenal.client.render.entity.AnchorbladeEntityRenderer;
import dev.doctor4t.arsenal.client.render.entity.ArsenalTridentEntityRenderer;
import dev.doctor4t.arsenal.client.render.entity.BloodScytheEntityRenderer;
import dev.doctor4t.arsenal.client.render.entity.WeaponRackEntityRenderer;
import dev.doctor4t.arsenal.index.ArsenalEntities;
import dev.doctor4t.arsenal.index.ArsenalParticles;
import dev.doctor4t.arsenal.network.ArsenalPayloads;
import dev.doctor4t.arsenal.util.ArsenalConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

@SuppressWarnings("unused")
public class ArsenalClient implements ClientModInitializer {
    public static ItemDisplayContext currentMode = ItemDisplayContext.NONE;
    private static final KeyBinding.Category ARSENAL_CATEGORY = KeyBinding.Category.create(Arsenal.id("keys"));

    public static KeyBinding weaponKeybind;
    public static KeyBinding swapKeybind;

    @Override
    public void onInitializeClient() {

        // Register integrated resource pack
        FabricLoader.getInstance().getModContainer(Arsenal.MOD_ID).ifPresent(modContainer -> {
            ResourceManagerHelper.registerBuiltinResourcePack(Identifier.of(Arsenal.MOD_ID, "classic"), modContainer, ResourcePackActivationType.NORMAL);
        });

        EntityRendererRegistry.register(ArsenalEntities.BLOOD_SCYTHE, BloodScytheEntityRenderer::new);
        EntityRendererRegistry.register(ArsenalEntities.ANCHORBLADE, AnchorbladeEntityRenderer::new);
        EntityRendererRegistry.register(ArsenalEntities.WEAPON_RACK, WeaponRackEntityRenderer::new);
        if (ArsenalConfig.CUSTOM_TRIDENT_RENDERING) {
            EntityRendererRegistry.register(EntityType.TRIDENT, ArsenalTridentEntityRenderer::new);
        }

        // particle renderers registration
        ArsenalParticles.registerFactories();

        // keybindings
        weaponKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.arsenal.select_weapon",
                GLFW.GLFW_KEY_R,
                ARSENAL_CATEGORY
        ));
        swapKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.arsenal.swap_weapon",
                GLFW.GLFW_KEY_G,
                ARSENAL_CATEGORY
        ));

        // client tick events
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (weaponKeybind.wasPressed() && client.player != null) {
                boolean holding = !BackWeaponComponent.isHoldingBackWeapon(client.player);
                BackWeaponComponent.setHoldingBackWeapon(client.player, holding);
            }
            if (swapKeybind.wasPressed() && client.player != null) {
                ClientPlayNetworking.send(ArsenalPayloads.SwapWeapon.INSTANCE);
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(ArsenalPayloads.Sweep.ID, (payload, context) -> {
            context.client().execute(() -> {
                var client = context.client();
                if (client.world != null) {
                    client.world.addParticleClient(ArsenalParticles.SWEEP_PARTICLE.setData(new ColoredParticleInitialData(payload.color())), payload.x(), payload.y(), payload.z(), 0, 0, 0);
                    client.world.addParticleClient(ArsenalParticles.SWEEP_SHADOW_PARTICLE.setData(new ColoredParticleInitialData(payload.shadowColor())), payload.x(), payload.y(), payload.z(), 0, 0, 0);
                }
            });
        });

    }
}
