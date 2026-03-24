package net.jejeking.testmod.item.custom;

import net.jejeking.testmod.event.WorldBossEventData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MeteorLocatorItem extends Item {

    public MeteorLocatorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player, InteractionHand hand) {

        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {

            ServerLevel serverLevel = (ServerLevel) level;

            WorldBossEventData data = WorldBossEventData.get(serverLevel);

            BlockPos meteorPos = data.getMeteorPos();

            if (meteorPos != null) {

                int dx = meteorPos.getX() - serverPlayer.getBlockX();
                int dz = meteorPos.getZ() - serverPlayer.getBlockZ();

                double distance = Math.sqrt(dx * dx + dz * dz);

                serverPlayer.displayClientMessage(
                        Component.literal(
                                "☄ Meteor: X " + meteorPos.getX() +
                                        " Z " + meteorPos.getZ() +
                                        " (" + (int) distance + " blocks)"
                        ),
                        true
                );

            } else {
                serverPlayer.displayClientMessage(
                        Component.literal("❌ No meteor detected"),
                        true
                );
            }
        }

        return InteractionResultHolder.success(stack);
    }
}
