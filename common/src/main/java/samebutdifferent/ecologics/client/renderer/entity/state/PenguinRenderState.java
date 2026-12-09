package samebutdifferent.ecologics.client.renderer.entity.state;

import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.resources.Identifier;
import samebutdifferent.ecologics.Ecologics;

public class PenguinRenderState extends HoldingEntityRenderState
{
    public static final Identifier PENGUIN_LOCATION = Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "textures/entity/penguin/penguin.png");
    public static final Identifier PENGUIN_BABY_LOCATION = Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "textures/entity/penguin/penguin_baby.png");

    public float slidingAnimationProgress = 0;
    public float swimmingAnimationProgress = 0;
    public boolean isPregnant;
}
