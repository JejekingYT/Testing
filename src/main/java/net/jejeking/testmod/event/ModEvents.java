package net.jejeking.testmod.event;

import net.jejeking.testmod.FirstMod;
import net.jejeking.testmod.command.TestCommands;
import net.jejeking.testmod.entity.CustomBoss;
import net.jejeking.testmod.item.custom.HammerItem;
import net.jejeking.testmod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = FirstMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        TestCommands.register(event.getDispatcher());
    }

    private static final Set<BlockPos> HARVESTED_BLOCKS = new HashSet<>();

    // Done with the help of https://github.com/CoFH/CoFHCore/blob/1.19.x/src/main/java/cofh/core/event/AreaEffectEvents.java
    @SubscribeEvent
    public static void onHammerUsage(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        ItemStack mainHandItem = player.getMainHandItem();

        if(mainHandItem.getItem() instanceof HammerItem hammer && player instanceof ServerPlayer serverPlayer) {
            BlockPos initialBlockPos = event.getPos();
            if(HARVESTED_BLOCKS.contains(initialBlockPos)) {
                return;
            }

            for(BlockPos pos : HammerItem.getBlocksToBeDestroyed(1, initialBlockPos, serverPlayer)) {
                if(pos == initialBlockPos || !hammer.isCorrectToolForDrops(mainHandItem, event.getLevel().getBlockState(pos))) {
                    continue;
                }

                HARVESTED_BLOCKS.add(pos);
                serverPlayer.gameMode.destroyBlock(pos);
                HARVESTED_BLOCKS.remove(pos);
            }
        }
    }

    private static boolean isWearingFullSet(Player player) {
        return player.getInventory().getArmor(0).getItem() instanceof EclipseArmorItem &&
                player.getInventory().getArmor(1).getItem() instanceof EclipseArmorItem &&
                player.getInventory().getArmor(2).getItem() instanceof EclipseArmorItem &&
                player.getInventory().getArmor(3).getItem() instanceof EclipseArmorItem;
    }

    private static void applyEclipseEffects(Player player) {
        boolean isNight = player.level().getDayTime() % 24000 >= 12000;

        int mode = player.getPersistentData().getInt("eclipse_mode");

        int effectiveMode;

        if (mode == 1) effectiveMode = 1; // force day
        else if (mode == 2) effectiveMode = 2; // force night
        else effectiveMode = isNight ? 2 : 1;

        if (effectiveMode == 1) {
            // ️ Day
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 220, 0, true, false));
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.REGENERATION, 220, 0, true, false));
        } else {
            // Night
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 220, 1, true, false));
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 220, 0, true, false));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Player player = event.player;

        if (player.level().isClientSide()) return;

        if (!isWearingFullSet(player)) return;

        if (player.tickCount % 20 != 0) return;

        applyEclipseEffects(player);
    }
}
