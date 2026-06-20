package net.mateo.dangerfishmod.entity;

import net.mateo.dangerfishmod.DangerFishMod;
import net.mateo.dangerfishmod.entity.custom.ChompyEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, DangerFishMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ChompyEntity>> CHOMPY =
            ENTITY_TYPES.register("chompy",
                    () -> EntityType.Builder.<ChompyEntity>of(ChompyEntity::new, MobCategory.MONSTER)
                            .sized(0.8F, 0.6F)
                            .clientTrackingRange(8)
                            .build("chompy"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
