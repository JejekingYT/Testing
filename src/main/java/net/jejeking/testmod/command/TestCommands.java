package net.jejeking.testmod.command;

import com.mojang.brigadier.CommandDispatcher;
import net.jejeking.testmod.event.WorldBossEventData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;

public class TestCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {

        dispatcher.register(
                Commands.literal("spawnmeteor")
                        .requires(source -> source.hasPermission(2)) // OP only
                        .executes(context -> {

                            ServerLevel level = context.getSource().getLevel();

                            WorldBossEventData.get(level).spawnMeteorNow(level);

                            context.getSource().sendSuccess(
                                    () -> net.minecraft.network.chat.Component.literal("Meteor spawned!"),
                                    true
                            );

                            return 1;
                        })
        );
    }
}
