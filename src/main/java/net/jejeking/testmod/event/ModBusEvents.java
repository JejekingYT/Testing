package net.jejeking.testmod.event;

import net.jejeking.testmod.FirstMod;
import net.jejeking.testmod.command.TestCommands;
import net.jejeking.testmod.entity.CustomBoss;
import net.jejeking.testmod.registry.ModEntities;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FirstMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModBusEvents {

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {

        event.put(
                ModEntities.CUSTOM_BOSS.get(),
                CustomBoss.createAttributes().build()
        );
    }
}
