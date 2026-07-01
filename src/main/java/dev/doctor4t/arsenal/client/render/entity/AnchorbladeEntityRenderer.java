package dev.doctor4t.arsenal.client.render.entity;

import dev.doctor4t.arsenal.entity.AnchorbladeEntity;
import dev.doctor4t.arsenal.index.ArsenalCosmetics;
import dev.doctor4t.arsenal.item.AnchorbladeItem;
import dev.doctor4t.arsenal.util.AnchorOwner;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.ProjectileEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public class AnchorbladeEntityRenderer extends EntityRenderer<AnchorbladeEntity, AnchorbladeEntityRenderer.State> {
    private final ItemModelManager itemModelManager;

    public AnchorbladeEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.itemModelManager = context.getItemModelManager();
    }

    @Override
    public void render(State state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        matrices.push();
        matrices.translate(0.0, 0.6, 0.0);
        matrices.scale(1.6F, 1.6F, 1.6F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.yaw + 90.0F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-state.pitch + 45.0F));
        state.itemRenderState.render(matrices, queue, state.light, OverlayTexture.DEFAULT_UV, state.outlineColor);
        matrices.pop();

        if (state.ownerOffset != null) {
            Vec3d ring = state.ringOffset;
            Vec3d owner = state.ownerOffset;
            float length = (float) ring.distanceTo(owner);
            Vec3d side = owner.subtract(ring).normalize().multiply(0.25, 0.0, 0.25)
                    .rotateY(MathHelper.HALF_PI);
            Vec3d first = ring.add(side);
            Vec3d second = owner.add(side);
            Vec3d third = owner.subtract(side);
            Vec3d fourth = ring.subtract(side);
            queue.submitCustom(matrices, RenderLayers.entitySmoothCutout(state.chainTexture), (entry, vertices) -> {
                vertex(vertices, entry, first, 0.0F, 0.0F, state.light);
                vertex(vertices, entry, second, 0.0F, length / 8.0F, state.light);
                vertex(vertices, entry, third, 1.0F, length / 8.0F, state.light);
                vertex(vertices, entry, fourth, 1.0F, 0.0F, state.light);
            });
        }
        super.render(state, matrices, queue, cameraState);
    }

    private static void vertex(net.minecraft.client.render.VertexConsumer vertices, MatrixStack.Entry entry,
                               Vec3d position, float u, float v, int light) {
        vertices.vertex(entry, (float) position.x, (float) position.y, (float) position.z)
                .color(255, 255, 255, 255)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(entry, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void updateRenderState(AnchorbladeEntity entity, State state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.yaw = entity.getLerpedYaw(tickDelta);
        state.pitch = entity.getLerpedPitch(tickDelta);
        this.itemModelManager.updateForNonLivingEntity(
                state.itemRenderState, entity.getStack(), ItemDisplayContext.FIXED, entity);

        AnchorbladeItem.Skin skin = AnchorbladeItem.Skin.fromString(ArsenalCosmetics.getSkin(entity.getStack()));
        if (skin == null) {
            skin = AnchorbladeItem.Skin.DEFAULT;
        }
        state.chainTexture = skin.chainTexture;
        state.ringOffset = new Vec3d(skin == AnchorbladeItem.Skin.AMBESSA ? 0.0 : 1.0, 0.0, 0.0)
                .rotateZ(state.pitch * MathHelper.RADIANS_PER_DEGREE)
                .rotateY((state.yaw + 90.0F) * MathHelper.RADIANS_PER_DEGREE)
                .add(0.0, entity.getHeight() / 2.0F, 0.0);
        if (entity.getOwner() instanceof LivingEntity owner) {
            Vec3d ownerPosition = owner.getLeashPos(tickDelta);
            if (owner instanceof AnchorOwner anchorOwner
                    && anchorOwner.arsenal$isAnchorActive(Hand.OFF_HAND, entity.hasReeling())
                    && anchorOwner.arsenal$getAnchor(Hand.OFF_HAND, entity.hasReeling()) == entity) {
                Vec3d left = Vec3d.fromPolar(0.0F, owner.getLerpedYaw(tickDelta) - 90.0F).multiply(0.4);
                ownerPosition = ownerPosition.add(left);
            }
            state.ownerOffset = ownerPosition.subtract(entity.getLerpedPos(tickDelta));
        } else {
            state.ownerOffset = null;
        }
    }

    public static class State extends ProjectileEntityRenderState {
        final ItemRenderState itemRenderState = new ItemRenderState();
        Identifier chainTexture = AnchorbladeItem.Skin.DEFAULT.chainTexture;
        Vec3d ringOffset = Vec3d.ZERO;
        Vec3d ownerOffset;
    }
}
