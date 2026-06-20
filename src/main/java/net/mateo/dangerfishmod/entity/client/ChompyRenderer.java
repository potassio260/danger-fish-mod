package net.mateo.dangerfishmod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mateo.dangerfishmod.DangerFishMod;
import net.mateo.dangerfishmod.entity.client.model.ChompyModel;
import net.mateo.dangerfishmod.entity.custom.ChompyEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ChompyRenderer extends MobRenderer<ChompyEntity, ChompyModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DangerFishMod.MOD_ID, "textures/entity/chomper.png");

    public ChompyRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ChompyModel(pContext.bakeLayer(ModModelLayers.CHOMPY)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(ChompyEntity pEntity) {
        return TEXTURE;
    }

    @Override
    public void render(ChompyEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack,
                       MultiBufferSource pBuffer, int pPackedLight) {
        pPoseStack.pushPose();
        pPoseStack.scale(0.6F, 0.6F, 0.6F);
        super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
        pPoseStack.popPose();
    }

    @Override
    protected void setupRotations(ChompyEntity pEntity, PoseStack pPoseStack, float pAgeInTicks,
                                  float pRotationYaw, float pPartialTicks, float pScale) {
        super.setupRotations(pEntity, pPoseStack, pAgeInTicks, pRotationYaw, pPartialTicks, pScale);
        pPoseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        if (!pEntity.isInWater()) {
            pPoseStack.translate(0.0F, 0.5F, 0.0F);
            pPoseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            pPoseStack.translate(0.0F, -0.5F, 0.0F);
        }
    }
}
