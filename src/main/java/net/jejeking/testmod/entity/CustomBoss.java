package net.jejeking.testmod.entity;

import com.mojang.blaze3d.platform.Lighting;
import net.jejeking.testmod.client.ClientModEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class CustomBoss extends Monster {

    private final ServerBossEvent bossEvent =
            new ServerBossEvent(
                    Component.translatable("entity.snujemods.custom_boss"),
                    BossEvent.BossBarColor.PURPLE,
                    BossEvent.BossBarOverlay.PROGRESS
            );

    private int abilityCooldown = 0;
    private int dashCooldown = 0;

    private boolean introDone = false;
    private boolean phase2 = false;
    public boolean isPhase2() {
        return this.phase2;
    }
    private boolean phase3 = false;

    public CustomBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public void handleEntityEvent(byte id) {
        super.handleEntityEvent(id);

        if (id == 66) {
            // client-side screen shake trigger
            net.jejeking.testmod.client.ScreenShake.trigger(20);
        }
    }


    // ================= ATTRIBUTES =================
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    // ================= AI =================
    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    // ================= MAIN TICK =================
    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {

            // 🎬 INTRO
            if (!introDone) {
                introDone = true;
                playIntro();
                this.setNoAi(true);
            }

            // unfreeze after ~2 sec
            if (introDone && this.tickCount > 40) {
                this.setNoAi(false);
            }

            // boss bar
            bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

            // cooldowns
            if (abilityCooldown > 0) abilityCooldown--;
            if (dashCooldown > 0) dashCooldown--;

            // abilities
            handleExplosion();
            handleDash();

            // ================= PHASE 2 =================
            if (!phase2 && this.getHealth() <= this.getMaxHealth() * 0.5f) {
                phase2 = true;

                // FULL HEAL
                this.setHealth(this.getMaxHealth());

                // ligntning
                LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(this.level());

                if (lightning != null) {
                    lightning.moveTo(this.getX(), this.getY(), this.getZ());

                    lightning.setVisualOnly(true);

                    this.level().addFreshEntity(lightning);
                }

                // screen shake
                this.level();

                // boosts
                this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.35D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(18.0D);

                abilityCooldown = 0;
                dashCooldown = 0;

                bossEvent.setName(Component.translatable("entity.snujemods.custom_boss.phase2"));

                this.level().broadcastEntityEvent(this, (byte) 61);

                this.level().explode(
                        this,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        2.5F,
                        Level.ExplosionInteraction.NONE
                );
            }

            // ================= PHASE 3 =================
            if (!phase3 && this.getHealth() <= this.getMaxHealth() * 0.25f) {
                phase3 = true;

                // FULL HEAL
                this.setHealth(this.getMaxHealth());

                // lightning
                LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(this.level());

                if (lightning != null) {
                    lightning.moveTo(this.getX(), this.getY(), this.getZ());

                    lightning.setVisualOnly(true);

                    this.level().addFreshEntity(lightning);
                }

                // stronger boosts
                this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.45D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(25.0D);

                abilityCooldown = 0;
                dashCooldown = 0;

                bossEvent.setName(Component.translatable("entity.snujemods.custom_boss.phase3"));

                this.level().explode(
                        this,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        4.0F,
                        Level.ExplosionInteraction.NONE
                );

                this.level().broadcastEntityEvent(this, (byte) 61);
            }
        }
    }

    // ================= INTRO =================
    private void playIntro() {

        // explosion
        this.level().explode(
                this,
                this.getX(),
                this.getY(),
                this.getZ(),
                2.0F,
                Level.ExplosionInteraction.NONE
        );

        // sound
        this.level().playSound(
                null,
                this.blockPosition(),
                net.minecraft.sounds.SoundEvents.WITHER_SPAWN,
                net.minecraft.sounds.SoundSource.HOSTILE,
                3.0F,
                1.0F
        );

        // message to nearby players
        if (this.level() instanceof ServerLevel serverLevel) {
            for (Player player : serverLevel.players()) {

                if (player.distanceTo(this) < 50) {

                    player.displayClientMessage(
                            Component.literal("§5☠ A Powerful Boss Has Awakened... ☠"),
                            true
                    );
                }
            }
        }
    }

    // ================= EXPLOSION =================
    private void handleExplosion() {
        if (this.getTarget() == null) return;
        if (abilityCooldown > 0) return;

        double distance = this.distanceTo(this.getTarget());

        if (distance < 5) {
            abilityCooldown = 100;

            float power = phase3 ? 5.0F : (phase2 ? 3.5F : 3.0F);

            this.level().explode(
                    this,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    power,
                    Level.ExplosionInteraction.MOB
            );
        }
    }

    // ================= DASH =================
    private void handleDash() {
        if (this.getTarget() == null) return;
        if (dashCooldown > 0) return;

        double distance = this.distanceTo(this.getTarget());

        if (distance > 6 && distance < 18) {

            dashCooldown = phase3 ? 30 : (phase2 ? 45 : 60);

            double dx = this.getTarget().getX() - this.getX();
            double dz = this.getTarget().getZ() - this.getZ();

            double length = Math.sqrt(dx * dx + dz * dz);
            if (length == 0) return;

            double speedMultiplier = phase3 ? 2.5 : (phase2 ? 2.0 : 1.6);

            this.setDeltaMovement(
                    dx / length * speedMultiplier,
                    0.3,
                    dz / length * speedMultiplier
            );

            this.hasImpulse = true;
        }
    }

    // ================= BOSS BAR =================
    @Override
    public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    // ================= DEATH =================
    @Override
    public void die(DamageSource source) {
        super.die(source);
        bossEvent.removeAllPlayers();
    }
}
