package net.mateo.dangerfishmod.event;

import net.mateo.dangerfishmod.DangerFishMod;
import net.mateo.dangerfishmod.entity.ModEntities;
import net.mateo.dangerfishmod.entity.client.ChompyRenderer;
import net.mateo.dangerfishmod.entity.client.LatchedFishLayer;
import net.mateo.dangerfishmod.entity.client.ModModelLayers;
import net.mateo.dangerfishmod.entity.client.model.ChompyModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = DangerFishMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModEventBusClientEvents {

    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.CHOMPY, ChompyModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CHOMPY.get(), ChompyRenderer::new);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new LatchedFishLayer(renderer,
                        event.getEntityModels().bakeLayer(ModModelLayers.CHOMPY)));
            }
        }
    }
}
