package net.jejeking.testmod.registry;

import net.jejeking.testmod.FirstMod;
import net.jejeking.testmod.entity.CustomBoss;
import net.jejeking.testmod.entity.MeteorEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, FirstMod.MOD_ID);

    public static final RegistryObject<EntityType<CustomBoss>> CUSTOM_BOSS =
            ENTITY_TYPES.register("custom_boss",
                    () -> EntityType.Builder.of(CustomBoss::new, MobCategory.MONSTER)
                            .sized(1.5f, 3.5f)
                            .build("custom_boss"));

    public static final RegistryObject<EntityType<MeteorEntity>> METEOR =
            ENTITY_TYPES.register("meteor", () ->
                    EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MISC)
                            .sized(1.5F, 1.5F)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build("meteor"));

}
