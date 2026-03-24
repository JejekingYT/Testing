package net.jejeking.testmod.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.jejeking.testmod.FirstMod;

@Mod.EventBusSubscriber(modid = FirstMod.MOD_ID, value = Dist.CLIENT)
public class ScreenShake {

    private static int shakeTime = 0;

    public static void trigger(int ticks) {
        shakeTime = ticks;
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        if (shakeTime > 0) {
            shakeTime--;

            float strength = 0.4f;

            event.setYaw(event.getYaw() + (float)(Math.random() - 0.5) * strength);
            event.setPitch(event.getPitch() + (float)(Math.random() - 0.5) * strength);
            event.setRoll(event.getRoll() + (float)(Math.random() - 0.5) * strength);
        }
    }
}
