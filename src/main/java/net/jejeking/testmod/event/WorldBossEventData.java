package net.jejeking.testmod.event;

import net.jejeking.testmod.entity.MeteorEntity;
import net.jejeking.testmod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

public class WorldBossEventData extends SavedData {

    private int meteorTimer = -1;
    private int countdown = -1;

    private BlockPos meteorPos = null;

    // ================= GET =================
    public static WorldBossEventData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        WorldBossEventData::new,
                        WorldBossEventData::load,
                        null
                ),
                "boss_event_data"
        );
    }

    public WorldBossEventData() {}

    // ================= DEBUG COMMAND =================
    public void spawnMeteorNow(ServerLevel level) {
        spawnMeteorNearPlayer(level);
    }

    // ================= LOAD =================
    public static WorldBossEventData load(CompoundTag tag,
                                          net.minecraft.core.HolderLookup.Provider provider) {

        WorldBossEventData data = new WorldBossEventData();

        data.meteorTimer = tag.getInt("Timer");
        data.countdown = tag.getInt("Countdown");

        if (tag.contains("X")) {
            data.meteorPos = new BlockPos(
                    tag.getInt("X"),
                    tag.getInt("Y"),
                    tag.getInt("Z")
            );
        }

        return data;
    }

    // ================= SAVE =================
    @Override
    public CompoundTag save(CompoundTag tag,
                            net.minecraft.core.HolderLookup.Provider provider) {

        tag.putInt("Timer", meteorTimer);
        tag.putInt("Countdown", countdown);

        if (meteorPos != null) {
            tag.putInt("X", meteorPos.getX());
            tag.putInt("Y", meteorPos.getY());
            tag.putInt("Z", meteorPos.getZ());
        }

        return tag;
    }

    // ================= TICK =================
    public void tick(ServerLevel level) {

        // ---- TIMER ----
        if (meteorTimer > 0) {
            meteorTimer--;
            setDirty();
        }

        if (meteorTimer == 0) {
            startMeteorCountdown(level);
            meteorTimer = -1;
            setDirty();
        }

        // ---- COUNTDOWN ----
        if (countdown > 0) {

            countdown--;

            if (countdown % 20 == 0) {
                int sec = countdown / 20;

                for (ServerPlayer p : level.players()) {
                    p.sendSystemMessage(Component.literal("☄ Meteor in " + sec + "..."));
                }
            }

            if (countdown == 0) {
                spawnMeteorNearPlayer(level);
                countdown = -1;
            }

            setDirty();
        }
    }

    // ================= START TIMER =================
    public void startTimer() {
        this.meteorTimer = 72000; // 3 days
        setDirty();
    }

    // ================= START COUNTDOWN =================
    public void startMeteorCountdown(ServerLevel level) {
        this.countdown = 200; // 10 sec
        setDirty();
    }

    // ================= METEOR SPAWN =================
    private void spawnMeteorNearPlayer(ServerLevel level) {

        if (level.players().isEmpty()) return;

        ServerPlayer player =
                level.players().get(level.random.nextInt(level.players().size()));

        BlockPos pos = player.blockPosition();

        int radius = 1000;

        double angle = level.random.nextDouble() * Math.PI * 2;
        double distance = level.random.nextDouble() * radius;

        int x = pos.getX() + (int) (Math.cos(angle) * distance);
        int z = pos.getZ() + (int) (Math.sin(angle) * distance);

        int y = level.getHeight(
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,
                x,
                z
        ) + 120;

        meteorPos = new BlockPos(x, y, z);

        // 🔥 global message
        for (ServerPlayer p : level.players()) {
            p.sendSystemMessage(Component.literal("☄ A meteor is falling from the sky!"));
        }

        // spawn meteor
        MeteorEntity meteor = new MeteorEntity(ModEntities.METEOR.get(), level);
        meteor.moveTo(x, y, z, 0, 0);
        meteor.setDeltaMovement(0, -0.5, 0);

        level.addFreshEntity(meteor);
    }

    // ================= GETTER =================
    public BlockPos getMeteorPos() {
        return meteorPos;
    }
}
