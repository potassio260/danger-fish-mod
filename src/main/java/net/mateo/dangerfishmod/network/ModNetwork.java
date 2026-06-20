package net.mateo.dangerfishmod.network;

import net.mateo.dangerfishmod.attachment.ModAttachments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ModNetwork {

    public static void handleLatchedFishSync(LatchedFishSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            Entity entity = player.level().getEntity(payload.playerId());
            if (entity instanceof Player target) {
                target.setData(ModAttachments.LATCHED_FISH_COUNT, payload.fishCount());
            }
        });
    }
}
