package net.mateo.dangerfishmod.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mateo.dangerfishmod.entity.animations.ChompyAnimation;
import net.mateo.dangerfishmod.entity.custom.ChompyEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class ChompyModel extends HierarchicalModel<ChompyEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart top_jaw;
    private final ModelPart jaw;
    private final ModelPart section;
    private final ModelPart tail;

    public ChompyModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.top_jaw = this.head.getChild("top_jaw");
        this.jaw = this.head.getChild("jaw");
        this.section = root.getChild("section");
        this.tail = this.section.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(6.75F, 16.1875F, 0.375F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 73).addBox(-7.75F, -7.1875F, -5.375F, 7.0F, 13.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition top_jaw = head.addOrReplaceChild("top_jaw", CubeListBuilder.create().texOffs(34, 33).addBox(-11.5F, -5.5F, -6.0F, 7.0F, 6.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(42, 0).addBox(-11.5F, 0.5F, -6.0F, 7.0F, 4.0F, 12.0F, new CubeDeformation(-0.001F))
                .texOffs(42, 25).addBox(-11.5F, -9.5F, 0.0F, 12.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
                .texOffs(66, 25).addBox(-9.5F, -4.5F, -7.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(18, 61).addBox(-9.5F, -4.5F, 4.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(42, 16).addBox(-10.5F, -6.5F, -4.0F, 5.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.25F, -2.6875F, -0.375F));

        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -3.0F, -9.0F, 9.0F, 5.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(0, 17).addBox(-8.0F, -8.0F, -9.0F, 9.0F, 5.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.75F, 3.8125F, 2.625F, 0.0F, 0.0F, -0.2618F));

        PartDefinition section = partdefinition.addOrReplaceChild("section", CubeListBuilder.create().texOffs(34, 51).addBox(3.25F, -6.0F, -4.0F, 9.0F, 11.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(18, 56).addBox(4.25F, -10.0F, 0.0F, 8.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(1.75F, 16.0F, 0.0F));

        PartDefinition tail = section.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 56).addBox(3.5F, -5.5F, 0.0F, 9.0F, 11.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(5.75F, -0.5F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(ChompyEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        this.animate(entity.swimAnimationState, ChompyAnimation.SWIM, ageInTicks);
        this.animate(entity.openMouthAnimationState, ChompyAnimation.OPEN_MOUTH, ageInTicks);
        this.animate(entity.closeMouthAnimationState, ChompyAnimation.CLOSE_MOUTH, ageInTicks);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
                               int packedOverlay, int color) {
        body.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        section.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    @Override
    public ModelPart root() {
        return root;
    }
}
