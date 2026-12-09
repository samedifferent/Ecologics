package samebutdifferent.ecologics.client.renderer.entity;

import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import samebutdifferent.ecologics.client.model.SquirrelModel;
import samebutdifferent.ecologics.client.renderer.entity.state.SquirrelRenderState;
import samebutdifferent.ecologics.entity.Squirrel;

@SuppressWarnings("deprecation")
public class SquirrelRenderer extends AgeableMobRenderer<Squirrel, SquirrelRenderState, SquirrelModel> {

    public SquirrelRenderer(EntityRendererProvider.Context context) {
        super(context, new SquirrelModel(context.bakeLayer(SquirrelModel.SQUIRREL)), new SquirrelModel(context.bakeLayer(SquirrelModel.SQUIRREL_BABY)), 0.4F);
    }

    @Override
    public Identifier getTextureLocation(SquirrelRenderState entity) {
        switch(entity.variant) {
            case Squirrel.Variant.RED:
                return SquirrelRenderState.RED_TEXTURE;
            case Squirrel.Variant.GRAY:
                return SquirrelRenderState.GRAY_TEXTURE;
            case Squirrel.Variant.BLACK:
                return SquirrelRenderState.BLACK_TEXTURE;
            case Squirrel.Variant.BROWN:
            default:
                return SquirrelRenderState.DEFAULT_TEXTURE;
        }
    }

    @Override
    public SquirrelRenderState createRenderState() {
        return new SquirrelRenderState();
    }
    
    @Override
    public void extractRenderState(Squirrel entity, SquirrelRenderState renderState, float partialTicks) {
        super.extractRenderState(entity, renderState, partialTicks);
        renderState.variant = entity.getVariant();
    }
}