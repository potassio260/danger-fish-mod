package net.mateo.dangerfishmod.event;

import net.mateo.dangerfishmod.DangerFishMod;
import net.mateo.dangerfishmod.entity.ModEntities;
import net.mateo.dangerfishmod.entity.custom.ChompyEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Comparator;
import java.util.List;

@EventBusSubscriber(modid = DangerFishMod.MOD_ID)
public class OceanWatcherEvent {

    private static final int CHECK_INTERVAL = 20;
    private static final int CHOMPY_SQUAD_SIZE = 10;
    private static final double SEARCH_RANGE = 128.0;
    private static final double SPAWN_RANGE_MIN = 8.0;
    private static final double SPAWN_RANGE_MAX = 16.0;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        if (player.isCreative() || player.isSpectator()) return;
        if (player.tickCount % CHECK_INTERVAL != 0) return;

        ServerLevel level = (ServerLevel) player.level();
        boolean inWater = player.isInWater();
        boolean onBoat = player.getVehicle() instanceof Boat;
        boolean inOceanOrRiver = level.getBiome(player.blockPosition()).is(BiomeTags.IS_OCEAN)
                || level.getBiome(player.blockPosition()).is(BiomeTags.IS_RIVER);

        if (!inOceanOrRiver) return;
        if (!inWater && !onBoat) return;

        // Player is in ocean water — assign a squad of 10
        AABB searchBox = player.getBoundingBox().inflate(SEARCH_RANGE);
        List<ChompyEntity> nearbyChompys = level.getEntitiesOfClass(ChompyEntity.class, searchBox);

        long alreadyTargeting = nearbyChompys.stream()
                .filter(c -> player.equals(c.getTarget()))
                .count();

        if (alreadyTargeting >= CHOMPY_SQUAD_SIZE) return;

        // Reassign idle ones first (closest first)
        List<ChompyEntity> untargeted = nearbyChompys.stream()
                .filter(c -> c.getTarget() == null || !c.getTarget().isAlive())
                .sorted(Comparator.comparingDouble(c -> c.distanceToSqr(player)))
                .toList();

        int toAssign = (int) (CHOMPY_SQUAD_SIZE - alreadyTargeting);

        int assigned = 0;
        for (ChompyEntity chompy : untargeted) {
            if (assigned >= toAssign) break;
            chompy.setTarget(player);
            assigned++;
        }

        // Spawn the rest underwater around the player
        int toSpawn = toAssign - assigned;
        for (int i = 0; i < toSpawn; i++) {
            ChompyEntity chompy = ModEntities.CHOMPY.get().create(level);
            if (chompy == null) continue;

            double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
            double dist = SPAWN_RANGE_MIN + level.getRandom().nextDouble() * (SPAWN_RANGE_MAX - SPAWN_RANGE_MIN);
            double spawnX = player.getX() + Math.cos(angle) * dist;
            double spawnZ = player.getZ() + Math.sin(angle) * dist;

            // Find a water block at roughly player depth
            double spawnY = player.getY() - 3 + level.getRandom().nextInt(6);

            // Make sure the spawn position is actually in water
            BlockPos spawnPos = BlockPos.containing(spawnX, spawnY, spawnZ);
            if (!level.getFluidState(spawnPos).is(FluidTags.WATER)) {
                // Try sea level as fallback
                spawnY = level.getSeaLevel() - 3 - level.getRandom().nextInt(5);
                spawnPos = BlockPos.containing(spawnX, spawnY, spawnZ);
                if (!level.getFluidState(spawnPos).is(FluidTags.WATER)) {
                    continue;
                }
            }

            chompy.setPos(spawnX, spawnY, spawnZ);
            chompy.setTarget(player);
            level.addFreshEntity(chompy);
        }
    }
}
