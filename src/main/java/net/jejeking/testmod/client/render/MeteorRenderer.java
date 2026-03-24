package net.jejeking.testmod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.jejeking.testmod.entity.MeteorEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.Items;

public class MeteorRenderer extends EntityRenderer<MeteorEntity> {

    private final ItemRenderer itemRenderer;

    // ================= CONSTRUCTOR =================
    public MeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    // ================= RENDER =================
    @Override
    public void render(MeteorEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int light) {

        poseStack.pushPose();

        // size
        poseStack.scale(3.0f, 3.0f, 3.0f);

        // spin
        poseStack.mulPose(
                com.mojang.math.Axis.YP.rotationDegrees((entity.tickCount + partialTicks) * 10)
        );

        // render magma block
        itemRenderer.renderStatic(
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MAGMA_BLOCK),
                net.minecraft.world.item.ItemDisplayContext.GROUND,
                light,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                entity.level(),
                0
        );

        poseStack.popPose();

        super.render(entity, yaw, partialTicks, poseStack, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(MeteorEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
