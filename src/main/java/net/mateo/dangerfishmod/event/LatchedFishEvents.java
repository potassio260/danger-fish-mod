package net.mateo.dangerfishmod.event;

import net.mateo.dangerfishmod.DangerFishMod;
import net.mateo.dangerfishmod.attachment.ModAttachments;
import net.mateo.dangerfishmod.entity.ModEntities;
import net.mateo.dangerfishmod.entity.custom.ChompyEntity;
import net.mateo.dangerfishmod.network.LatchedFishSyncPayload;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = DangerFishMod.MOD_ID)
public class LatchedFishEvents {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        int count = player.getData(ModAttachments.LATCHED_FISH_COUNT);
        if (count <= 0) return;

        if (player.tickCount % 40 == 0) {
            DamageSource source = new DamageSource(
                    player.level().registryAccess()
                            .registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(ChompyEntity.CHOMPY_BITE)
            );
            player.hurt(source, count * 1.0F);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide) return;

        int count = player.getData(ModAttachments.LATCHED_FISH_COUNT);
        if (count <= 0) return;

        ServerLevel level = (ServerLevel) player.level();
        for (int i = 0; i < count; i++) {
            ChompyEntity chompy = ModEntities.CHOMPY.get().create(level);
            if (chompy == null) continue;

            double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = 1.0 + level.getRandom().nextDouble();
            chompy.setPos(
                    player.getX() + Math.cos(angle) * radius,
                    player.getY() + 0.5,
                    player.getZ() + Math.sin(angle) * radius
            );
            level.addFreshEntity(chompy);
        }

        player.setData(ModAttachments.LATCHED_FISH_COUNT, 0);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                player, new LatchedFishSyncPayload(player.getId(), 0));
    }
}
