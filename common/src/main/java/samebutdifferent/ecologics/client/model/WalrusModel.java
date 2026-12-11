package samebutdifferent.ecologics.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import samebutdifferent.ecologics.Ecologics;
import samebutdifferent.ecologics.client.renderer.entity.state.WalrusRenderState;

//Made with Blockbench 5.2.2
public class WalrusModel extends EntityModel<WalrusRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "walrus"), "main");
	private final ModelPart body;
	private final ModelPart leg1;
	private final ModelPart leg2;
	private final ModelPart head;
	private final ModelPart hand2;
	private final ModelPart hand1;

	public WalrusModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.leg1 = root.getChild("leg1");
		this.leg2 = root.getChild("leg2");
		this.head = root.getChild("head");
		this.hand2 = root.getChild("hand2");
		this.hand1 = root.getChild("hand1");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(-20, -10).addBox(-8.0F, -12.0F, -13.0F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(-20, -10).addBox(-8.0F, -8.0F, -1.0F, 12.0F, 8.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 24.0F, 5.0F));

		PartDefinition leg1 = partdefinition.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(-14, -4).addBox(-11.0F, -3.0F, -1.0F, 12.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 24.0F, 14.0F));
		PartDefinition leg2 = partdefinition.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(-14, -4).addBox(-11.0F, -3.0F, -1.0F, 12.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(12.0F, 24.0F, 14.0F));

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(-18, -8).addBox(-11.0F, -11.0F, -1.0F, 12.0F, 11.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(-9, -3).addBox(-9.0F, -6.0F, -6.0F, 8.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-3.0F, 0.0F, -6.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-9.0F, 0.0F, -6.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, 21.0F, -16.0F));

		PartDefinition hand2 = partdefinition.addOrReplaceChild("hand2", CubeListBuilder.create().texOffs(-20, -10).addBox(-18.0F, -2.0F, -8.0F, 12.0F, 2.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition hand1 = partdefinition.addOrReplaceChild("hand1", CubeListBuilder.create().texOffs(-20, -10).addBox(6.0F, -2.0F, -8.0F, 12.0F, 2.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 16, 16);
	}

	@Override
	public void setupAnim(WalrusRenderState entity) {

	}
}
