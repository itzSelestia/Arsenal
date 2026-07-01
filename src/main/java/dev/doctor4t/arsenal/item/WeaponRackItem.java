package dev.doctor4t.arsenal.item;

import dev.doctor4t.arsenal.entity.WeaponRackEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.TypedEntityData;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class WeaponRackItem extends Item {
    public WeaponRackItem(Item.Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        BlockPos blockPos = context.getBlockPos();
        Direction direction = context.getSide();
        BlockPos blockPos2 = blockPos.offset(direction);
        PlayerEntity playerEntity = context.getPlayer();
        ItemStack itemStack = context.getStack();
        if (playerEntity != null && !this.canPlaceOn(playerEntity, direction, itemStack, blockPos2)) {
            return ActionResult.FAIL;
        } else {
            World world = context.getWorld();
            AbstractDecorationEntity abstractDecorationEntity;
            abstractDecorationEntity = new WeaponRackEntity(world, blockPos2, direction);

            TypedEntityData<EntityType<?>> entityData = itemStack.get(DataComponentTypes.ENTITY_DATA);
            if (entityData != null) {
                entityData.applyToEntity(abstractDecorationEntity);
            }

            if (abstractDecorationEntity.canStayAttached()) {
                if (!world.isClient()) {
                    abstractDecorationEntity.onPlace();
                    world.emitGameEvent(playerEntity, GameEvent.ENTITY_PLACE, abstractDecorationEntity.getEntityPos());
                    world.spawnEntity(abstractDecorationEntity);
                }

                itemStack.decrement(1);
                return world.isClient() ? ActionResult.SUCCESS : ActionResult.SUCCESS_SERVER;
            } else {
                return ActionResult.CONSUME;
            }
        }
    }

    protected boolean canPlaceOn(PlayerEntity player, Direction side, ItemStack stack, BlockPos pos) {
        return !player.getEntityWorld().isOutOfHeightLimit(pos) && player.canPlaceOn(pos, side, stack);
    }
}
