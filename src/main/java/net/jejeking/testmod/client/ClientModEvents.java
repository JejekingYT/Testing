package net.jejeking.testmod.client;

import net.jejeking.testmod.FirstMod;
import net.jejeking.testmod.client.render.CustomBossRenderer;
import net.jejeking.testmod.client.render.MeteorRenderer;
import net.jejeking.testmod.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = FirstMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ClientModEvents {

    // ================= RENDERER REGISTRATION =================
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {

        // Boss renderer
        event.registerEntityRenderer(
                ModEntities.CUSTOM_BOSS.get(),
                CustomBossRenderer::new
        );

        // Meteor renderer
        event.registerEntityRenderer(
                ModEntities.METEOR.get(),
                MeteorRenderer::new
        );
    }
}
