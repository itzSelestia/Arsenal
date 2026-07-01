package dev.doctor4t.arsenal.client.render.feature;

import dev.doctor4t.arsenal.client.render.state.ArsenalPlayerRenderState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

public class BackWeaponFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public BackWeaponFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        ArsenalPlayerRenderState arsenalState = (ArsenalPlayerRenderState) state;
        if (arsenalState.arsenal$getBackWeaponRenderState().isEmpty()) {
            return;
        }

        matrices.push();
        matrices.translate(0.0F, 0.0F,
                0.05F + (state.capeVisible ? 0.05F : 0.0F) + (!state.equippedChestStack.isEmpty() ? 0.05F : 0.0F));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6.0F + state.field_53537 / 2.0F + state.field_53536));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(state.field_53538 / 2.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - state.field_53538 / 2.0F));

        float scale = 0.85F;
        if (arsenalState.arsenal$isBackWeaponBig()) {
            scale = 1.6F;
            matrices.translate(0.0, 0.2, -0.15);
        } else {
            matrices.translate(0.0, 0.3, -0.1);
        }
        if (arsenalState.arsenal$isBackWeaponShield()) {
            scale = 1.8F;
            matrices.translate(0.0, 0.2, 0.0);
        }
        matrices.scale(scale, scale, scale);
        arsenalState.arsenal$getBackWeaponRenderState().render(
                matrices, queue, light, OverlayTexture.DEFAULT_UV, state.outlineColor);
        matrices.pop();
    }
}
