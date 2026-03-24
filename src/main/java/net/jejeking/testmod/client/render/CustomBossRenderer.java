package net.jejeking.testmod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.jejeking.testmod.FirstMod;
import net.jejeking.testmod.entity.CustomBoss;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;

public class CustomBossRenderer extends MobRenderer<CustomBoss, PlayerModel<CustomBoss>> {

    public CustomBossRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true),
                0.7f
        );
    }
    @Override
    public void render(CustomBoss entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {

        boolean phase2 = entity.isPhase2();

        this.model.rightArm.visible = true;
        this.model.leftArm.visible = true;
        this.model.jacket.visible = true;

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }


    @Override
    public ResourceLocation getTextureLocation(CustomBoss entity) {
        return ResourceLocation.fromNamespaceAndPath(
                FirstMod.MOD_ID,
                "textures/entity/custom_boss.png"
        );
    }
}