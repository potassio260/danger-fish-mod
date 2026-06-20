package net.mateo.dangerfishmod;

import com.mojang.logging.LogUtils;
import net.mateo.dangerfishmod.attachment.ModAttachments;
import net.mateo.dangerfishmod.entity.ModEntities;
import net.mateo.dangerfishmod.item.ModItems;
import net.mateo.dangerfishmod.network.LatchedFishSyncPayload;
import net.mateo.dangerfishmod.network.ModNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

@Mod(DangerFishMod.MOD_ID)
public class DangerFishMod {
    public static final String MOD_ID = "dangerfishmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DangerFishMod(IEventBus modEventBus, ModContainer modContainer) {
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModAttachments.register(modEventBus);
        modEventBus.addListener(DangerFishMod::registerPayloads);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(LatchedFishSyncPayload.TYPE, LatchedFishSyncPayload.STREAM_CODEC,
                ModNetwork::handleLatchedFishSync);
    }
}
