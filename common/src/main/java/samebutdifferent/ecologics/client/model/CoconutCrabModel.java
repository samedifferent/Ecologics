package samebutdifferent.ecologics.client.model;

import java.util.Set;

import net.minecraft.client.model.BabyModelTransform;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import samebutdifferent.ecologics.Ecologics;
import samebutdifferent.ecologics.client.renderer.entity.state.CoconutCrabRenderState;

public class CoconutCrabModel extends EntityModel<CoconutCrabRenderState> {
    public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(false, 2.0F, 2.0F, Set.of("head"));
    public static final ModelLayerLocation COCONUT_CRAB = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "coconut_crab"), "main");
    public static final ModelLayerLocation COCONUT_CRAB_BABY = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "coconut_crab_baby"), "main");
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart shell;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftMiddleLeg;
    private final ModelPart rightMiddleLeg;
    private final ModelPart rightClaw;
    private final ModelPart leftClaw;

    public CoconutCrabModel(ModelPart root) {
        super(root);
        this.root = root.getChild("root");
        this.head = this.root.getChild("head");
        this.shell = this.root.getChild("shell");
        this.leftHindLeg = this.root.getChild("leftHindLeg");
        this.rightHindLeg = this.root.getChild("rightHindLeg");
        this.leftFrontLeg = this.root.getChild("leftFrontLeg");
        this.rightFrontLeg = this.root.getChild("rightFrontLeg");
        this.leftMiddleLeg = this.root.getChild("leftMiddleLeg");
        this.rightMiddleLeg = this.root.getChild("rightMiddleLeg");
        this.rightClaw = this.root.getChild("rightClaw");
        this.leftClaw = this.root.getChild("leftClaw");
    }

    @SuppressWarnings("unused")
    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create().texOffs(0, 24).addBox(-3.5F, -9.0F, -4.0F, 7.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition shell = root.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -6.0F, -8.0F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -8.4F, 6.0F, -0.7854F, 0.0F, 0.0F));
        PartDefinition leftClaw = root.addOrReplaceChild("leftClaw", CubeListBuilder.create(), PartPose.offset(3.2277F, -4.1522F, -5.5809F));
        PartDefinition cube_r1 = leftClaw.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(31, 36).addBox(-3.0F, -4.0F, -3.0F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.2723F, 2.1522F, 0.5809F, 0.0F, -0.3054F, -0.5236F));
        PartDefinition rightClaw = root.addOrReplaceChild("rightClaw", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition cube_r2 = rightClaw.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(34, 28).addBox(-2.3986F, -2.0F, -3.9074F, 6.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.9345F, -3.4055F, -4.2544F, 0.0F, 0.3054F, 0.5236F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(36, 0).addBox(-2.5F, -2.25F, -4.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.25F, -4.0F));
        PartDefinition eyes = head.addOrReplaceChild("eyes", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -1.5F, 0.0F, 5.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.75F, -4.0F));
        PartDefinition rightMiddleLeg = root.addOrReplaceChild("rightMiddleLeg", CubeListBuilder.create().texOffs(24, 24).addBox(-15.0F, -2.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -6.0F, -1.0F, 0.0F, 0.0F, -0.3927F));
        PartDefinition leftMiddleLeg = root.addOrReplaceChild("leftMiddleLeg", CubeListBuilder.create().texOffs(24, 24).mirror().addBox(5.0F, -2.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.0F, -6.0F, -1.0F, 0.0F, 0.0F, 0.3927F));
        PartDefinition rightFrontLeg = root.addOrReplaceChild("rightFrontLeg", CubeListBuilder.create().texOffs(24, 24).addBox(-15.0F, -2.0F, -2.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -6.0F, -1.0F, 0.0F, -0.2618F, -0.3927F));
        PartDefinition leftFrontLeg = root.addOrReplaceChild("leftFrontLeg", CubeListBuilder.create().texOffs(24, 24).mirror().addBox(5.0F, -2.0F, -2.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.0F, -6.0F, -1.0F, 0.0F, 0.2618F, 0.3927F));
        PartDefinition rightHindLeg = root.addOrReplaceChild("rightHindLeg", CubeListBuilder.create().texOffs(24, 24).addBox(-15.0F, -2.0F, 0.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -6.0F, -1.0F, 0.0F, 0.2618F, -0.3927F));
        PartDefinition leftHindLeg = root.addOrReplaceChild("leftHindLeg", CubeListBuilder.create().texOffs(24, 24).mirror().addBox(5.0F, -2.0F, 0.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.0F, -6.0F, -1.0F, 0.0F, -0.2618F, 0.3927F));
        return LayerDefinition.create(meshdefinition, 64, 64);
    }
    
    public static LayerDefinition createBaby() {
        return createBodyLayer().apply(BABY_TRANSFORMER);
    }

    @Override
    public void setupAnim(CoconutCrabRenderState entity) { // , float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.head.xRot = entity.xRot * Mth.DEG_TO_RAD;
        this.head.yRot = entity.yRot * Mth.DEG_TO_RAD;
        this.shell.visible = entity.hasCoconut;
        float swingSlowdownFactor = 0.2F;
        this.shell.xRot += Mth.cos((float) (Math.toRadians(-360) + entity.walkAnimationPos)) * swingSlowdownFactor * entity.walkAnimationSpeed;
        this.shell.zRot += Mth.cos((float) (Math.toRadians(-60) + entity.walkAnimationPos)) * swingSlowdownFactor * entity.walkAnimationSpeed;

        float legLimbSwingAmount = Math.min(entity.walkAnimationSpeed, 0.6F);
        this.leftHindLeg.yRot += -Mth.cos((float) (Math.toRadians(-80) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.leftHindLeg.zRot += Mth.cos((float) (Math.toRadians(-40) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.rightHindLeg.yRot += -Mth.cos((float) (Math.toRadians(-80) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.rightHindLeg.zRot += Mth.cos((float) (Math.toRadians(-40) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;

        this.leftFrontLeg.yRot += Mth.sin((float) (Math.toRadians(-80) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.leftFrontLeg.zRot += -Mth.sin((float) (Math.toRadians(-40) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.rightFrontLeg.yRot += Mth.sin((float) (Math.toRadians(-80) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.rightFrontLeg.zRot += -Mth.sin((float) (Math.toRadians(-40) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;

        this.leftMiddleLeg.yRot += Mth.cos((float) (Math.toRadians(-120) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.leftMiddleLeg.zRot += -Mth.cos((float) (Math.toRadians(-80) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.rightMiddleLeg.yRot += Mth.cos((float) (Math.toRadians(-120) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.rightMiddleLeg.zRot += -Mth.cos((float) (Math.toRadians(-80) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;

        this.leftClaw.xRot += -Mth.cos((float) (Math.toRadians(-20) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.leftClaw.zRot += -Mth.cos((float) (Math.toRadians(-20) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.rightClaw.xRot += Mth.cos((float) (Math.toRadians(-40) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
        this.rightClaw.zRot += Mth.cos((float) (Math.toRadians(-40) + entity.walkAnimationPos)) * swingSlowdownFactor * legLimbSwingAmount;
    }
}