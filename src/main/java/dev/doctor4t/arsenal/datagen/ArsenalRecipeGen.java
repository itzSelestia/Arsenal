package dev.doctor4t.arsenal.datagen;

import dev.doctor4t.arsenal.index.ArsenalItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class ArsenalRecipeGen extends FabricRecipeProvider {
    public ArsenalRecipeGen(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registryLookup, RecipeExporter exporter) {
        return new RecipeGenerator(registryLookup, exporter) {
            @Override
            public void generate() {
                createShaped(RecipeCategory.DECORATIONS, ArsenalItems.WEAPON_RACK)
                        .input('S', Items.STICK)
                        .input('I', Items.IRON_INGOT)
                        .input('L', Items.LEATHER)
                        .pattern("SSS")
                        .pattern("ILI")
                        .pattern("SSS")
                        .criterion("has_stick", conditionsFromItem(Items.STICK))
                        .criterion("has_iron_ingot", conditionsFromItem(Items.IRON_INGOT))
                        .criterion("has_leather", conditionsFromItem(Items.LEATHER))
                        .offerTo(exporter);
            }
        };
    }

    @Override
    public String getName() {
        return "Arsenal recipes";
    }
}
