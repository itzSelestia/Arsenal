package dev.doctor4t.arsenal.index;

import dev.doctor4t.arsenal.Arsenal;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public interface ArsenalEnchantments {
    RegistryKey<Enchantment> SPEWING = key("spewing");
    RegistryKey<Enchantment> REELING = key("reeling");
    RegistryKey<Enchantment> HEFT = key("heft");

    private static RegistryKey<Enchantment> key(String path) {
        return RegistryKey.of(RegistryKeys.ENCHANTMENT, Arsenal.id(path));
    }

    private static boolean has(ItemStack stack, RegistryKey<Enchantment> key) {
        ItemEnchantmentsComponent enchantments = EnchantmentHelper.getEnchantments(stack);
        return enchantments.getEnchantments().stream().anyMatch(entry -> entry.matchesKey(key));
    }

    static boolean hasReeling(ItemStack stack) {
        return has(stack, REELING);
    }

    static boolean hasSpewing(LivingEntity entity) {
        return has(entity.getMainHandStack(), SPEWING);
    }

    static void initialize() {
        // Data-driven enchantments are loaded from data/arsenal/enchantment.
    }
}
