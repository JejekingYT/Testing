package net.jejeking.testmod.entity;

import net.jejeking.testmod.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.common.Mod;

public class MeteorEntity extends Entity {

    public MeteorEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    // ================= REQUIRED =================
    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    // ================= MAIN LOGIC =================
    @Override
    public void tick() {
        super.tick();

        // stronger gravity
        this.setDeltaMovement(this.getDeltaMovement().add(0, -0.12, 0));

        this.move(MoverType.SELF, this.getDeltaMovement());

        // PARTICLE TRAIL
        if (this.level().isClientSide) {

            // flame core
            this.level().addParticle(
                    ParticleTypes.FLAME,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    0, 0, 0
            );

            // 🌫 smoke trail
            this.level().addParticle(
                    ParticleTypes.LARGE_SMOKE,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    0, 0, 0
            );

            // lava sparks
            this.level().addParticle(
                    ParticleTypes.LAVA,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    0, 0, 0
            );
        }

        // IMPACT CHECK (better than onGround only)
        if (this.verticalCollision || this.onGround()) {
            explode();
        }
    }

    // ================= IMPACT =================
    private void explode() {
        if (this.level().isClientSide) return;

        var level = (net.minecraft.server.level.ServerLevel) this.level();

        int x = (int) this.getX();
        int y = (int) this.getY();
        int z = (int) this.getZ();

        var center = new net.minecraft.core.BlockPos(x, y, z);

        // 🌩 thunder sound
        level.playSound(
                null,
                center,
                net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_THUNDER,
                net.minecraft.sounds.SoundSource.WEATHER,
                10.0F,
                0.8F
        );

        // 💥 explosion (safe)
        level.explode(
                null,
                null,
                new net.minecraft.world.level.ExplosionDamageCalculator() {
                    @Override
                    public boolean shouldBlockExplode(
                            net.minecraft.world.level.Explosion explosion,
                            net.minecraft.world.level.BlockGetter world,
                            net.minecraft.core.BlockPos pos,
                            net.minecraft.world.level.block.state.BlockState state,
                            float power) {

                        return state.getBlock() != net.minecraft.world.level.block.Blocks.BEDROCK;
                    }
                },
                x, y, z,
                6.0F,
                false,
                Level.ExplosionInteraction.TNT
        );

        // ================= 🌋 CRATER =================
        int radius = 6;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -4; dy <= 2; dy++) {

                    double dist = Math.sqrt(dx * dx + dz * dz);

                    if (dist <= radius - (dy * 0.5)) {

                        var pos = center.offset(dx, dy, dz);
                        var state = level.getBlockState(pos);

                        if (!state.isAir() &&
                                state.getBlock() != net.minecraft.world.level.block.Blocks.BEDROCK) {

                            level.setBlock(pos,
                                    net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
                                    3);
                        }
                    }
                }
            }
        }

        // ================= 📦 LOOT CHEST =================
        var chestPos = center.above();

        level.setBlock(chestPos,
                net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(),
                3);

        if (level.getBlockEntity(chestPos)
                instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) {

            chest.setItem(0, new net.minecraft.world.item.ItemStack(
                    ModItems.METEOR_SHARD.get(), 5));

            if (level.random.nextFloat() < 0.3f) {
                chest.setItem(1, new net.minecraft.world.item.ItemStack(
                        ModItems.METEOR_CORE.get(), 1));
            }
        }

        // ================= 💀 BOSS SPAWN =================
        var boss = net.jejeking.testmod.registry.ModEntities.CUSTOM_BOSS.get().create(level);
        if (boss != null) {
            boss.moveTo(x, y + 1, z, level.random.nextFloat() * 360F, 0);
            level.addFreshEntity(boss);
        }

        this.discard();
    }
}
