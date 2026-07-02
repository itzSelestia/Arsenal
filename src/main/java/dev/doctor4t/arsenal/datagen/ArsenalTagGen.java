package dev.doctor4t.arsenal.datagen;

import dev.doctor4t.arsenal.index.ArsenalDamageTypes;
import dev.doctor4t.arsenal.index.ArsenalItems;
import dev.doctor4t.arsenal.index.ArsenalTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.ItemTags;

import java.util.concurrent.CompletableFuture;

public class ArsenalTagGen {
    public static class ArsenalDamageTagGen extends FabricTagProvider<DamageType> {
        public ArsenalDamageTagGen(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
            super(output, RegistryKeys.DAMAGE_TYPE, registriesFuture);
        }

        @Override
        protected void configure(RegistryWrapper.WrapperLookup arg) {
            this.builder(DamageTypeTags.IS_PROJECTILE)
                    .addOptional(ArsenalDamageTypes.ANCHOR)
                    .addOptional(ArsenalDamageTypes.BLOOD_SCYTHE);

            this.builder(DamageTypeTags.BYPASSES_ENCHANTMENTS)
                    .addOptional(ArsenalDamageTypes.SPEWING);

            this.builder(DamageTypeTags.BYPASSES_ARMOR)
                    .addOptional(ArsenalDamageTypes.SPEWING);

        }
    }

    public static class ArsenalItemTagGen extends FabricTagProvider.ItemTagProvider {
        public ArsenalItemTagGen(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> completableFuture) {
            super(output, completableFuture);
        }

        @Override
        protected void configure(RegistryWrapper.WrapperLookup arg) {
            this.valueLookupBuilder(ArsenalTags.DISPLAYABLE)
                    .addOptionalTag(ItemTags.SWORDS)
                    .addOptionalTag(ItemTags.AXES)
                    .addOptionalTag(ItemTags.PICKAXES)
                    .addOptionalTag(ItemTags.SHOVELS)
                    .addOptionalTag(ItemTags.HOES)
                    .addTag(ArsenalTags.BIG_WEAPONS)
                    .addTag(ArsenalTags.SHIELDS)
                    .addTag(ArsenalTags.RANGED_WEAPONS)
                    .addTag(ArsenalTags.TRIDENTS)
            ;

            this.valueLookupBuilder(ArsenalTags.BIG_WEAPONS)
                    .add(ArsenalItems.SCYTHE)
                    .add(ArsenalItems.ANCHORBLADE)
                    .addTag(ArsenalTags.TRIDENTS)
            ;

            this.valueLookupBuilder(ArsenalTags.TRIDENTS)
                    .add(Items.TRIDENT)
            ;

            this.valueLookupBuilder(ArsenalTags.SHIELDS)
                    .add(Items.SHIELD)
            ;

            this.valueLookupBuilder(ArsenalTags.RANGED_WEAPONS)
                    .add(Items.BOW)
                    .add(Items.CROSSBOW)
            ;

            this.valueLookupBuilder(ItemTags.HOES)
                    .add(ArsenalItems.SCYTHE);

            this.valueLookupBuilder(ItemTags.PICKAXES)
                    .add(ArsenalItems.ANCHORBLADE);
        }
    }
}
