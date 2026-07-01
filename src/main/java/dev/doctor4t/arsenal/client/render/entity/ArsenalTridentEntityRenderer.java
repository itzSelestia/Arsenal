package dev.doctor4t.arsenal.client.render.entity;

import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.ProjectileEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.math.RotationAxis;

public class ArsenalTridentEntityRenderer extends EntityRenderer<TridentEntity, ArsenalTridentEntityRenderer.State> {
    private final ItemModelManager itemModelManager;

    public ArsenalTridentEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.itemModelManager = context.getItemModelManager();
    }

    @Override
    public void render(State state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        matrices.push();
        matrices.scale(1.6F, 1.6F, 1.6F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.yaw + 90.0F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-state.pitch + 45.0F));
        matrices.translate(0.3, -0.3, 0.0);
        state.itemRenderState.render(matrices, queue, state.light, OverlayTexture.DEFAULT_UV, state.outlineColor);
        matrices.pop();
        super.render(state, matrices, queue, cameraState);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void updateRenderState(TridentEntity entity, State state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.yaw = entity.getLerpedYaw(tickDelta);
        state.pitch = entity.getLerpedPitch(tickDelta);
        this.itemModelManager.updateForNonLivingEntity(
                state.itemRenderState, entity.getItemStack(), ItemDisplayContext.FIXED, entity);
    }

    public static class State extends ProjectileEntityRenderState {
        final ItemRenderState itemRenderState = new ItemRenderState();
    }
}
