package dev.doctor4t.arsenal.index;

import dev.doctor4t.arsenal.Arsenal;
import dev.doctor4t.arsenal.effect.StunStatusEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

public interface ArsenalStatusEffects {
    RegistryEntry.Reference<StatusEffect> STUN = Registry.registerReference(
            Registries.STATUS_EFFECT, Arsenal.id("stun"), new StunStatusEffect());

    static void initialize() {
    }
}
