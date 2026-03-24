package net.jejeking.testmod.event;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class MeteorAnnouncement {

    public static void sendSpawnWarning(ServerLevel level) {

        for (ServerPlayer player : level.players()) {
            player.sendSystemMessage(
                    Component.literal("[News] ")
                            .withStyle(ChatFormatting.GOLD)
                            .append(Component.literal("A meteor is approaching!")
                                    .withStyle(ChatFormatting.WHITE))
            );
        }
    }
}
