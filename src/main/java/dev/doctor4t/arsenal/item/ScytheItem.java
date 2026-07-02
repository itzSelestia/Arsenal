package dev.doctor4t.arsenal.item;

import dev.doctor4t.arsenal.Arsenal;
import dev.doctor4t.arsenal.entity.BloodScytheEntity;
import dev.doctor4t.arsenal.index.ArsenalCosmetics;
import dev.doctor4t.arsenal.index.ArsenalDamageTypes;
import dev.doctor4t.arsenal.index.ArsenalEnchantments;
import dev.doctor4t.arsenal.index.ArsenalSounds;
import dev.doctor4t.arsenal.util.SweepParticleUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.WeaponComponent;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Item;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.Locale;

public class ScytheItem extends Item implements ArsenalWeaponItem {

    public ScytheItem(ToolMaterial material, float damage, float speed, Settings settings) {
        super(configureSettings(material, damage, speed, settings));
    }

    private static Settings configureSettings(ToolMaterial material, float damage, float speed, Settings settings) {
        return settings
                .tool(
                        material,
                        BlockTags.HOE_MINEABLE,
                        damage,
                        speed,
                        WeaponComponent.AXE_DISABLE_BLOCKING_FOR_SECONDS
                )
                .attributeModifiers(AttributeModifiersComponent.builder()
                        .add(
                                EntityAttributes.ATTACK_DAMAGE,
                                new EntityAttributeModifier(
                                        Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,
                                        damage + material.attackDamageBonus(),
                                        EntityAttributeModifier.Operation.ADD_VALUE
                                ),
                                AttributeModifierSlot.MAINHAND
                        )
                        .add(
                                EntityAttributes.ATTACK_SPEED,
                                new EntityAttributeModifier(
                                        Item.BASE_ATTACK_SPEED_MODIFIER_ID,
                                        speed,
                                        EntityAttributeModifier.Operation.ADD_VALUE
                                ),
                                AttributeModifierSlot.MAINHAND
                        )
                        .add(
                                EntityAttributes.ENTITY_INTERACTION_RANGE,
                                new EntityAttributeModifier(
                                        Arsenal.id("scythe_reach"),
                                        0.5,
                                        EntityAttributeModifier.Operation.ADD_VALUE
                                ),
                                AttributeModifierSlot.MAINHAND
                        )
                        .build()
                );
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        BlockState blockStateClicked = context.getWorld().getBlockState(context.getBlockPos());
        PlayerEntity user = context.getPlayer();
        if (user != null && user.isSneaking() && (blockStateClicked.isIn(BlockTags.ANVIL) || blockStateClicked.isOf(Blocks.SMITHING_TABLE))) {
            if (!context.getWorld().isClient()) {
                Skin currentSkin = Skin.fromString(ArsenalCosmetics.getSkin(context.getStack()));

                if (currentSkin == null) {
                    currentSkin = Skin.DEFAULT;
                }

                ArsenalCosmetics.setSkin(context.getStack(), Skin.getNext(currentSkin).getName());

                context.getWorld().playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.BLOCK_SMITHING_TABLE_USE, SoundCategory.PLAYERS, 0.5f, 1.0f);
            }

            return ActionResult.SUCCESS;
        }
        return super.useOnBlock(context);
    }

    @Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
        if (ArsenalEnchantments.hasSpewing(player)) {
            float f = 1.0f;

            if (!world.isClient()) {
                BloodScytheEntity bloodScythe = new BloodScytheEntity(world, player);
                bloodScythe.setOwner(player);
                bloodScythe.setVelocity(player, player.getPitch(), player.getYaw(), 0.0f, f * 3.0f, 1.0f);
                bloodScythe.setDamage(12.0);
                player.getStackInHand(hand).damage(1, player, hand);
                bloodScythe.pickupType = PersistentProjectileEntity.PickupPermission.CREATIVE_ONLY;

                ArrayList<StatusEffectInstance> statusEffectsHalved = new ArrayList<>();
                float absorption = player.getAbsorptionAmount();
                for (StatusEffectInstance statusEffect : player.getStatusEffects()) {
                    StatusEffectInstance statusHalved = new StatusEffectInstance(statusEffect.getEffectType(), statusEffect.getDuration() / 2, statusEffect.getAmplifier(), statusEffect.isAmbient(), statusEffect.shouldShowParticles(), statusEffect.shouldShowIcon());
                    bloodScythe.addEffect(statusHalved);
                    statusEffectsHalved.add(statusHalved);
                }
                player.clearStatusEffects();
                for (StatusEffectInstance statusEffectInstance : statusEffectsHalved) {
                    player.addStatusEffect(statusEffectInstance);
                }
                player.setAbsorptionAmount(absorption);

                ServerWorld serverWorld = (ServerWorld) world;
                player.damage(serverWorld, world.getDamageSources().create(ArsenalDamageTypes.SPEWING), 3f);
                player.getItemCooldownManager().set(player.getStackInHand(hand), 20);

                world.spawnEntity(bloodScythe);

                Skin skin = Skin.DEFAULT;
                Skin toSkin = Skin.fromString(ArsenalCosmetics.getSkin(player.getMainHandStack()));
                if (toSkin != null) {
                    skin = toSkin;
                }

                Pair<Integer, Integer> colorPair = new Pair<>(skin.color, skin.shadowColor);
                SweepParticleUtil.sendSweepPacketToClient(serverWorld, colorPair, player.getX() + -MathHelper.sin((float) (player.getYaw() * (Math.PI / 180F))), player.getBodyY(0.5D), player.getZ() + MathHelper.cos((float) (player.getYaw() * (Math.PI / 180F))));
                serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ArsenalSounds.ITEM_SCYTHE_SPEWING, SoundCategory.PLAYERS, 1.0f, 1.0f);
            }
            return ActionResult.SUCCESS;
        }
        return super.use(world, player, hand);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent display, Consumer<Text> tooltip, TooltipType type) {
        Skin skin = Skin.fromString(ArsenalCosmetics.getSkin(stack));

        if (skin != null && skin != Skin.DEFAULT) {
            tooltip.accept(Text.literal(skin.tooltipName != null ? skin.tooltipName : skin.getName()).styled(style -> style.withColor(skin.color)));
            if (skin.lore != null) {
                if (InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                        || InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT)) {
                    MutableText translatable = Text.translatable(skin.lore);
                    for (String line : translatable.getString().split("\n")) {
                        tooltip.accept(Text.literal(line).styled(style -> style.withColor(Formatting.DARK_GRAY)));
                    }
                } else {
                    tooltip.accept(Text.translatable("tooltip.arsenal.hidden").styled(style -> style.withColor(Formatting.DARK_GRAY)));
                }
            }
        }

        super.appendTooltip(stack, context, display, tooltip, type);
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHit(stack, target, attacker);
        if (attacker instanceof PlayerEntity player) {
            this.spawnHitParticles(player, stack);
            this.playHitSound(player);
        }
    }

    public void spawnHitParticles(PlayerEntity player, ItemStack stack) {
        if (player.getEntityWorld() instanceof ServerWorld serverWorld) {

            Skin skin = Skin.DEFAULT;
            Skin toSkin = Skin.fromString(ArsenalCosmetics.getSkin(stack));
            if (toSkin != null) {
                skin = toSkin;
            }

            Pair<Integer, Integer> colorPair = new Pair<>(skin.color, skin.shadowColor);
            SweepParticleUtil.sendSweepPacketToClient(serverWorld, colorPair, player.getX() + -MathHelper.sin((float) (player.getYaw() * (Math.PI / 180F))), player.getBodyY(0.5D), player.getZ() + MathHelper.cos((float) (player.getYaw() * (Math.PI / 180F))));
        }
    }

    public void playHitSound(PlayerEntity player) {
        if (player.getEntityWorld() instanceof ServerWorld serverWorld) {
            serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ArsenalSounds.ITEM_SCYTHE_HIT, SoundCategory.PLAYERS, 1.0F,
                    (float) (1.0F + player.getRandom().nextGaussian() / 10f));
        }
    }

    @Override
    public boolean canMine(ItemStack stack, BlockState state, World world, BlockPos pos, net.minecraft.entity.LivingEntity miner) {
        return !miner.isInCreativeMode();
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerWorld world, Entity entity, net.minecraft.entity.EquipmentSlot slot) {
        super.inventoryTick(stack, world, entity, slot);

        if (entity instanceof PlayerEntity) {
            ArsenalCosmetics.updateSkinModelData(stack);
        }
    }

    public enum Skin {
        DEFAULT(0xFFD9D9D9, 0xFF7F8885, null, null),
        CLOWN(0xFFD90420, 0xFF8C0420, null, "tooltip.arsenal.scythe_clown"),
        CARRION(0xFFE9DFB8, 0xFF9D806E, null, null),
        GILDED(0xFFF1BC5A, 0xFFE28634, null, null),
        ROZE(0xFFB70066, 0xFF710949, null, null),
        FOLLY(0xFFFF005A, 0xFFBC0045, "Folly Tree Branch", null),
        SCISSORS(0xFFB9B1AF, 0xFF6F686F, null, null);

        public final int color;
        public final int shadowColor;
        public final @Nullable String lore;
        public final @Nullable String tooltipName;

        Skin(int color, int shadowColor, @Nullable String tooltipName, @Nullable String lore) {
            this.color = color;
            this.shadowColor = shadowColor;
            this.lore = lore;
            this.tooltipName = tooltipName;
        }

        public String getName() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        @Nullable
        public static Skin fromString(String name) {
            for (Skin skin : Skin.values()) if (skin.getName().equalsIgnoreCase(name)) return skin;
            return null;
        }

        public static Skin getNext(Skin skin) {
            Skin[] values = Skin.values();
            return values[(skin.ordinal() + 1) % values.length];
        }
    }
}
