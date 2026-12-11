package samebutdifferent.ecologics.client.renderer.entity;

import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;
import samebutdifferent.ecologics.client.model.WalrusModel;
import samebutdifferent.ecologics.client.renderer.entity.state.WalrusRenderState;
import samebutdifferent.ecologics.entity.Walrus;

@SuppressWarnings("deprecation")
public class WalrusRenderer extends AgeableMobRenderer<Walrus, WalrusRenderState, WalrusModel> 
{
    public WalrusRenderer(Context context, WalrusModel adultModel, WalrusModel babyModel, float shadow) {
        super(context, adultModel, babyModel, shadow);
    }

    @Override
    public Identifier getTextureLocation(WalrusRenderState state) {
        return WalrusRenderState.WALRUS_LOCATION;
    }

    @Override
    public WalrusRenderState createRenderState() {
        return new WalrusRenderState();
    }

}
