package dev.doctor4t.arsenal.index;

import dev.doctor4t.arsenal.Arsenal;
import dev.doctor4t.arsenal.item.AnchorbladeItem;
import dev.doctor4t.arsenal.item.ScytheItem;
import dev.doctor4t.arsenal.item.WeaponRackItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public interface ArsenalItems {
    Map<Item, Identifier> ITEMS = new LinkedHashMap<>();

    Item SCYTHE = create("scythe", settings -> new ScytheItem(ArsenalToolMaterials.SCYTHE, 5.0f, -3.0f, settings.rarity(Rarity.COMMON)));
    Item ANCHORBLADE = create("anchorblade", settings -> new AnchorbladeItem(ArsenalToolMaterials.ANCHORBLADE, 5, -3.0f, settings.rarity(Rarity.COMMON)));
    Item WEAPON_RACK = create("weapon_rack", WeaponRackItem::new);

    static <T extends Item> T create(String name, Function<Item.Settings, T> factory) {
        Identifier id = Arsenal.id(name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        T item = factory.apply(new Item.Settings().registryKey(key));
        ITEMS.put(item, id);

        return item;
    }

    static void initialize() {
        ITEMS.forEach((item, id) -> Registry.register(Registries.ITEM, id, item));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(ArsenalItems::addCombatEntries);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(ArsenalItems::addFunctionalEntries);
    }

    private static void addCombatEntries(FabricItemGroupEntries fabricItemGroupEntries) {
        fabricItemGroupEntries.addAfter(Items.TRIDENT, SCYTHE);
        fabricItemGroupEntries.addAfter(SCYTHE, ANCHORBLADE);
    }

    private static void addFunctionalEntries(FabricItemGroupEntries fabricItemGroupEntries) {
        fabricItemGroupEntries.addAfter(Items.GLOW_ITEM_FRAME, WEAPON_RACK);
    }
}
