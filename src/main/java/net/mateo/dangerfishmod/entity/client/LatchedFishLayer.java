package net.mateo.dangerfishmod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.mateo.dangerfishmod.DangerFishMod;
import net.mateo.dangerfishmod.attachment.ModAttachments;
import net.mateo.dangerfishmod.entity.client.model.ChompyModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class LatchedFishLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DangerFishMod.MOD_ID, "textures/entity/chomper.png");

    private final ChompyModel fishModel;

    public LatchedFishLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, ModelPart fishRoot) {
        super(parent);
        this.fishModel = new ChompyModel(fishRoot);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        int count = player.getData(ModAttachments.LATCHED_FISH_COUNT);
        if (count <= 0) return;

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

        for (int i = 0; i < count; i++) {
            poseStack.pushPose();

            ModelPart bodyPart = pickBodyPart(i);
            bodyPart.translateAndRotate(poseStack);

            float angle = ((i * 137.5F) % 360.0F);
            float yOffset = ((i * 31) % 5) * 0.06F - 0.1F;

            poseStack.mulPose(Axis.YP.rotationDegrees(angle));
            poseStack.translate(0.0F, yOffset, 0.22F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
            poseStack.scale(0.45F, 0.45F, 0.45F);

            this.fishModel.root().getAllParts().forEach(ModelPart::resetPose);
            ModelPart head = this.fishModel.root().getChild("body").getChild("head");
            head.getChild("jaw").zRot += (float) Math.toRadians(-25.0);
            head.getChild("top_jaw").zRot += (float) Math.toRadians(25.0);
            this.fishModel.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);

            poseStack.popPose();
        }
    }

    private ModelPart pickBodyPart(int index) {
        PlayerModel<AbstractClientPlayer> model = this.getParentModel();
        return switch (index % 5) {
            case 0 -> model.body;
            case 1 -> model.leftLeg;
            case 2 -> model.rightLeg;
            case 3 -> model.leftArm;
            case 4 -> model.rightArm;
            default -> model.body;
        };
    }
}
