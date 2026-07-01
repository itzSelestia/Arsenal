package dev.doctor4t.arsenal.client.render.entity;

import dev.doctor4t.arsenal.entity.WeaponRackEntity;
import dev.doctor4t.arsenal.index.ArsenalItems;
import dev.doctor4t.arsenal.index.ArsenalTags;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class WeaponRackEntityRenderer extends EntityRenderer<WeaponRackEntity, WeaponRackEntityRenderer.State> {
    private final ItemModelManager itemModelManager;

    public WeaponRackEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.itemModelManager = context.getItemModelManager();
    }

    @Override
    public void render(State state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        super.render(state, matrices, queue, cameraState);
        matrices.push();
        Vec3d offset = this.getPositionOffset(state);
        matrices.translate(-offset.x, -offset.y, -offset.z);
        matrices.translate(
                state.facing.getOffsetX() * 0.46875,
                state.facing.getOffsetY() * 0.46875,
                state.facing.getOffsetZ() * 0.46875
        );

        if (state.facing.getAxis().isHorizontal()) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(
                    180.0F - state.facing.getPositiveHorizontalDegrees()));
        } else {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(
                    -90.0F * state.facing.getDirection().offset()));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        }
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(state.rotation * 360.0F / 8.0F));

        if (!state.invisible) {
            matrices.push();
            state.rackRenderState.render(
                    matrices, queue, state.light, OverlayTexture.DEFAULT_UV, state.outlineColor);
            matrices.pop();
        }

        if (!state.heldItemRenderState.isEmpty()) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(state.itemRotation));
            float depthOffset = MathHelper.hashCode(state.blockX, state.blockY, state.blockZ)
                    * 0.00000000000000001F;
            matrices.translate(depthOffset, depthOffset,
                    (state.invisible ? 0.4375F : 0.3F) + depthOffset);
            matrices.scale(state.itemScale, state.itemScale, state.itemScale);
            state.heldItemRenderState.render(
                    matrices, queue, state.light, OverlayTexture.DEFAULT_UV, state.outlineColor);
        }
        matrices.pop();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void updateRenderState(WeaponRackEntity entity, State state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.facing = entity.getHorizontalFacing();
        state.rotation = entity.getRotation();
        state.blockX = entity.getBlockX();
        state.blockY = entity.getBlockY();
        state.blockZ = entity.getBlockZ();

        ItemStack rack = new ItemStack(ArsenalItems.WEAPON_RACK);
        rack.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(
                List.of(), List.of(), List.of("entity"), List.of()));
        this.itemModelManager.updateForNonLivingEntity(
                state.rackRenderState, rack, ItemDisplayContext.FIXED, entity);

        ItemStack held = entity.getHeldItemStack();
        this.itemModelManager.updateForNonLivingEntity(
                state.heldItemRenderState, held, ItemDisplayContext.FIXED, entity);
        state.itemRotation = 135.0F;
        state.itemScale = 0.85F;
        if (held.isIn(ArsenalTags.BIG_WEAPONS)) {
            state.itemScale = 1.6F;
        }
        if (held.isIn(ArsenalTags.RANGED_WEAPONS)) {
            state.itemRotation = 45.0F;
        }
        if (held.isIn(ArsenalTags.SHIELDS)) {
            state.itemScale = 1.8F;
            state.itemRotation = 0.0F;
        }
        if (held.isIn(ArsenalTags.TRIDENTS)) {
            state.itemRotation = -45.0F;
        }
    }

    @Override
    public Vec3d getPositionOffset(State state) {
        return new Vec3d(
                state.facing.getOffsetX() * 0.3F,
                -0.25,
                state.facing.getOffsetZ() * 0.3F
        );
    }

    @Override
    protected boolean hasLabel(WeaponRackEntity entity, double squaredDistanceToCamera) {
        return false;
    }

    public static class State extends EntityRenderState {
        final ItemRenderState rackRenderState = new ItemRenderState();
        final ItemRenderState heldItemRenderState = new ItemRenderState();
        Direction facing = Direction.NORTH;
        int rotation;
        int blockX;
        int blockY;
        int blockZ;
        float itemRotation;
        float itemScale;
    }
}
