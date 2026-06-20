package net.mateo.dangerfishmod.item;

import net.mateo.dangerfishmod.DangerFishMod;
import net.mateo.dangerfishmod.entity.ModEntities;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(DangerFishMod.MOD_ID);

    public static final DeferredItem<Item> CHOMPY_SPAWN_EGG = ITEMS.register("chompy_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CHOMPY, 0x010101, 0x01F301, new Item.Properties()));
    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
