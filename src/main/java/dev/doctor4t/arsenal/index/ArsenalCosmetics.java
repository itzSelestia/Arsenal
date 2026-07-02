package dev.doctor4t.arsenal.index;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;

public interface ArsenalCosmetics {
    static String getSkin(ItemStack itemStack) {
        CustomModelDataComponent modelData = itemStack.getOrDefault(
                DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelDataComponent.DEFAULT);
        return modelData.strings().isEmpty() ? "default" : modelData.strings().get(0);
    }

    static void setSkin(ItemStack itemStack, String skinName) {
        applySkinModelData(itemStack, skinName);
    }

    static void updateSkinModelData(ItemStack itemStack) {
        applySkinModelData(itemStack, getSkin(itemStack));
    }

    private static void applySkinModelData(ItemStack itemStack, String skinName) {
        CustomModelDataComponent current = itemStack.getOrDefault(
                DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelDataComponent.DEFAULT);
        ArrayList<String> strings = new ArrayList<>(current.strings());
        if (strings.isEmpty()) {
            strings.add(skinName);
        } else {
            strings.set(0, skinName);
        }
        itemStack.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(
                current.floats(), current.flags(), strings, current.colors()));
    }

}
