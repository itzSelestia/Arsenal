package dev.doctor4t.arsenal.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.arsenal.cca.ArsenalComponents;
import dev.doctor4t.arsenal.cca.BackWeaponComponent;
import dev.doctor4t.arsenal.util.ProjectileSlotHolder;
import dev.doctor4t.arsenal.util.WeaponSlotHolder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.TridentItem;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TridentItem.class)
public class TridentItemMixin {
    @WrapOperation(method = "onStoppedUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/ProjectileEntity;spawnWithVelocity(Lnet/minecraft/entity/projectile/ProjectileEntity$ProjectileCreator;Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/LivingEntity;FFF)Lnet/minecraft/entity/projectile/ProjectileEntity;"))
    private ProjectileEntity arsenal$spawnEntity(ProjectileEntity.ProjectileCreator creator, ServerWorld world, ItemStack projectileStack, LivingEntity user, float roll, float speed, float divergence, Operation<ProjectileEntity> operation, @Local(argsOnly = true, ordinal = 0) ItemStack stack) {
        ProjectileEntity entity = operation.call(creator, world, projectileStack, user, roll, speed, divergence);
        if (user instanceof PlayerEntity player) {
            BackWeaponComponent backWeaponComponent = ArsenalComponents.BACK_WEAPON_COMPONENT.get(player);
            if (backWeaponComponent.getBackWeapon().isOf(Items.TRIDENT)) { // clear trident
                backWeaponComponent.getBackWeapon().decrement(1);
            }

            if (player.getInventory() instanceof WeaponSlotHolder holder && entity instanceof ProjectileSlotHolder slotHolder) {


                int index = holder.arsenal$getSlotHolding(stack);
                if (index != -1) {
                    slotHolder.arsenal$setOwnedSlot(index);
                }
            }
        }
        return entity;
    }
}
