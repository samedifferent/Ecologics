package samebutdifferent.ecologics.client.renderer.entity;

import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import samebutdifferent.ecologics.client.model.PenguinModel;
import samebutdifferent.ecologics.client.renderer.entity.layers.PenguinHeldItemLayer;
import samebutdifferent.ecologics.client.renderer.entity.state.PenguinRenderState;
import samebutdifferent.ecologics.entity.Penguin;

@SuppressWarnings("deprecation")
public class PenguinRenderer extends AgeableMobRenderer<Penguin, PenguinRenderState, PenguinModel> 
{
    public PenguinRenderer(EntityRendererProvider.Context context) {
        super(context, new PenguinModel(context.bakeLayer(PenguinModel.PENGUIN)), new PenguinModel(context.bakeLayer(PenguinModel.PENGUIN_BABY)), 0.4F);
        this.addLayer(new PenguinHeldItemLayer(this));
    }

    @Override
    public Identifier getTextureLocation(PenguinRenderState entity) {
        return entity.isBaby ? PenguinRenderState.PENGUIN_BABY_LOCATION : PenguinRenderState.PENGUIN_LOCATION;
    }

    @Override
    public PenguinRenderState createRenderState() {
        return new PenguinRenderState();
    }
    
    public void extractRenderState(Penguin entity, PenguinRenderState renderState, float partialTicks) {
        super.extractRenderState(entity, renderState, partialTicks);
        renderState.swimmingAnimationProgress = entity.getSwimmingAnimationProgress(partialTicks);
        renderState.slidingAnimationProgress = entity.getSlidingAnimationProgress(partialTicks);
        renderState.isPregnant = entity.isPregnant();
    }
}
