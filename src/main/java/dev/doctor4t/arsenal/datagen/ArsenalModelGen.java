package dev.doctor4t.arsenal.datagen;

import com.google.gson.JsonObject;
import dev.doctor4t.arsenal.Arsenal;
import dev.doctor4t.arsenal.index.ArsenalItems;
import dev.doctor4t.arsenal.item.AnchorbladeItem;
import dev.doctor4t.arsenal.item.ScytheItem;
import dev.doctor4t.arsenal.util.ArsenalConfig;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.DataOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ArsenalModelGen implements DataProvider {
    private final DataOutput.PathResolver models;
    private final DataOutput.PathResolver itemDefinitions;

    public ArsenalModelGen(FabricDataOutput output) {
        this.models = output.getResolver(DataOutput.OutputType.RESOURCE_PACK, "models");
        this.itemDefinitions = output.getResolver(DataOutput.OutputType.RESOURCE_PACK, "items");
    }

    @Override
    public CompletableFuture<?> run(DataWriter writer) {
        List<CompletableFuture<?>> writes = new ArrayList<>();

        Identifier scythe = Registries.ITEM.getId(ArsenalItems.SCYTHE);
        writeBuiltin(writes, writer, scythe);
        writeDisplayContextItemDefinition(writes, writer, scythe,
                itemModelId(scythe).withSuffixedPath("_inventory"),
                itemModelId(scythe).withSuffixedPath("_in_hand"),
                skinNames(ScytheItem.Skin.values()));
        for (ScytheItem.Skin skin : ScytheItem.Skin.values()) {
            writeWeapon(writes, writer, scythe, skin == ScytheItem.Skin.DEFAULT ? null : skin.getName(),
                    Arsenal.id("item/template_big_weapon_in_hand"));
        }

        Identifier anchorblade = Registries.ITEM.getId(ArsenalItems.ANCHORBLADE);
        writeBuiltin(writes, writer, anchorblade);
        writeDisplayContextItemDefinition(writes, writer, anchorblade,
                itemModelId(anchorblade).withSuffixedPath("_inventory"),
                itemModelId(anchorblade).withSuffixedPath("_in_hand"),
                skinNames(AnchorbladeItem.Skin.values()));
        for (AnchorbladeItem.Skin skin : AnchorbladeItem.Skin.values()) {
            String name = skin == AnchorbladeItem.Skin.DEFAULT ? null : skin.getName();
            if (skin != AnchorbladeItem.Skin.AMBESSA) {
                writeHandModel(writes, writer, anchorblade, name, Arsenal.id("item/template_big_weapon_in_hand"));
            }
            writeInventoryModel(writes, writer, anchorblade, name, null);
        }

        Identifier trident = Arsenal.id("trident");
        writeHandModel(writes, writer, trident, null, Arsenal.id("item/template_trident_in_hand"));
        writeInventoryModel(writes, writer, trident, null, Identifier.ofVanilla("item/trident"));
        writeDisplayContextItemDefinition(writes, writer, trident,
                Arsenal.id("item/trident_inventory"), Arsenal.id("item/trident_in_hand"), List.of());
        if (ArsenalConfig.CUSTOM_TRIDENT_RENDERING) {
            writeDisplayContextItemDefinition(writes, writer, Identifier.ofVanilla("trident"),
                    Arsenal.id("item/trident_inventory"), Arsenal.id("item/trident_in_hand"), List.of());
        }

        writeModel(writes, writer, itemModelId(Registries.ITEM.getId(ArsenalItems.WEAPON_RACK)),
                Identifier.ofVanilla("item/generated"), itemModelId(Registries.ITEM.getId(ArsenalItems.WEAPON_RACK)));
        Identifier weaponRack = Registries.ITEM.getId(ArsenalItems.WEAPON_RACK);
        Identifier weaponRackEntityModel = itemModelId(weaponRack).withSuffixedPath("_entity");
        writeParentModel(writes, writer, weaponRackEntityModel, Arsenal.id("block/weapon_rack"));
        writeCustomModelDataItemDefinition(writes, writer, weaponRack,
                itemModelId(weaponRack), "entity", weaponRackEntityModel);
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private void writeWeapon(List<CompletableFuture<?>> writes, DataWriter writer, Identifier itemId,
                             String name, Identifier handParent) {
        writeHandModel(writes, writer, itemId, name, handParent);
        writeInventoryModel(writes, writer, itemId, name, null);
    }

    private void writeHandModel(List<CompletableFuture<?>> writes, DataWriter writer, Identifier itemId,
                                String name, Identifier parent) {
        String suffix = name == null ? "" : "_" + name;
        writeModel(writes, writer, itemModelId(itemId).withSuffixedPath(suffix + "_in_hand"), parent,
                itemModelId(itemId).withSuffixedPath(suffix));
    }

    private void writeInventoryModel(List<CompletableFuture<?>> writes, DataWriter writer, Identifier itemId,
                                     String name, Identifier textureOverride) {
        String suffix = name == null ? "" : "_" + name;
        Identifier texture = textureOverride != null ? textureOverride : itemModelId(itemId).withSuffixedPath(suffix + "_inventory");
        writeModel(writes, writer, itemModelId(itemId).withSuffixedPath(suffix + "_inventory"),
                Identifier.ofVanilla("item/handheld"), texture);
    }

    private void writeBuiltin(List<CompletableFuture<?>> writes, DataWriter writer, Identifier itemId) {
        JsonObject json = new JsonObject();
        json.addProperty("parent", "minecraft:builtin/entity");
        writes.add(DataProvider.writeToPath(writer, json, models.resolveJson(itemModelId(itemId))));
    }

    private void writeSimpleItemDefinition(List<CompletableFuture<?>> writes, DataWriter writer, Identifier itemId,
                                           Identifier modelId) {
        JsonObject json = new JsonObject();
        json.add("model", model(modelId));
        writes.add(DataProvider.writeToPath(writer, json, itemDefinitions.resolveJson(itemId)));
    }

    private void writeCustomModelDataItemDefinition(List<CompletableFuture<?>> writes, DataWriter writer,
                                                    Identifier itemId, Identifier fallbackModel,
                                                    String value, Identifier selectedModel) {
        JsonObject caseEntry = new JsonObject();
        caseEntry.addProperty("when", value);
        caseEntry.add("model", model(selectedModel));

        com.google.gson.JsonArray cases = new com.google.gson.JsonArray();
        cases.add(caseEntry);

        JsonObject select = new JsonObject();
        select.addProperty("type", "minecraft:select");
        select.addProperty("property", "minecraft:custom_model_data");
        select.addProperty("index", 0);
        select.add("cases", cases);
        select.add("fallback", model(fallbackModel));

        JsonObject json = new JsonObject();
        json.add("model", select);
        writes.add(DataProvider.writeToPath(writer, json, itemDefinitions.resolveJson(itemId)));
    }

    private void writeDisplayContextItemDefinition(List<CompletableFuture<?>> writes, DataWriter writer, Identifier itemId,
                                                   Identifier inventoryModel, Identifier handModel, List<String> skins) {
        JsonObject caseEntry = new JsonObject();
        caseEntry.add("model", skinSelect(itemId, inventoryModel, "_inventory", skins));
        caseEntry.add("when", com.google.gson.JsonParser.parseString("[\"gui\",\"ground\",\"on_shelf\"]"));

        com.google.gson.JsonArray caseArray = new com.google.gson.JsonArray();
        caseArray.add(caseEntry);

        JsonObject select = new JsonObject();
        select.addProperty("type", "minecraft:select");
        select.addProperty("property", "minecraft:display_context");
        select.add("cases", caseArray);
        select.add("fallback", skinSelect(itemId, handModel, "_in_hand", skins));

        JsonObject json = new JsonObject();
        json.add("model", select);
        writes.add(DataProvider.writeToPath(writer, json, itemDefinitions.resolveJson(itemId)));
    }

    private static JsonObject skinSelect(Identifier itemId, Identifier fallbackModel, String suffix,
                                         List<String> skins) {
        if (skins.isEmpty()) {
            return model(fallbackModel);
        }

        com.google.gson.JsonArray cases = new com.google.gson.JsonArray();
        for (String skin : skins) {
            JsonObject caseEntry = new JsonObject();
            caseEntry.addProperty("when", skin);
            caseEntry.add("model", model(itemModelId(itemId).withSuffixedPath("_" + skin + suffix)));
            cases.add(caseEntry);
        }

        JsonObject select = new JsonObject();
        select.addProperty("type", "minecraft:select");
        select.addProperty("property", "minecraft:custom_model_data");
        select.addProperty("index", 0);
        select.add("cases", cases);
        select.add("fallback", model(fallbackModel));
        return select;
    }

    private static List<String> skinNames(ScytheItem.Skin[] skins) {
        return java.util.Arrays.stream(skins)
                .filter(skin -> skin != ScytheItem.Skin.DEFAULT)
                .map(ScytheItem.Skin::getName)
                .toList();
    }

    private static List<String> skinNames(AnchorbladeItem.Skin[] skins) {
        return java.util.Arrays.stream(skins)
                .filter(skin -> skin != AnchorbladeItem.Skin.DEFAULT)
                .map(AnchorbladeItem.Skin::getName)
                .toList();
    }

    private void writeModel(List<CompletableFuture<?>> writes, DataWriter writer, Identifier id,
                            Identifier parent, Identifier texture) {
        JsonObject json = new JsonObject();
        json.addProperty("parent", parent.toString());
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", texture.toString());
        json.add("textures", textures);
        writes.add(DataProvider.writeToPath(writer, json, models.resolveJson(id)));
    }

    private void writeParentModel(List<CompletableFuture<?>> writes, DataWriter writer, Identifier id,
                                  Identifier parent) {
        JsonObject json = new JsonObject();
        json.addProperty("parent", parent.toString());
        writes.add(DataProvider.writeToPath(writer, json, models.resolveJson(id)));
    }

    private static JsonObject model(Identifier modelId) {
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", modelId.toString());
        return model;
    }

    private static Identifier itemModelId(Identifier itemId) {
        return itemId.withPrefixedPath("item/");
    }

    @Override
    public String getName() {
        return "Arsenal item models";
    }
}
