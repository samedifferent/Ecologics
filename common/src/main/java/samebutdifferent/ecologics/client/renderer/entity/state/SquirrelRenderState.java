package samebutdifferent.ecologics.client.renderer.entity.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import samebutdifferent.ecologics.Ecologics;
import samebutdifferent.ecologics.entity.Squirrel;

public class SquirrelRenderState extends LivingEntityRenderState
{
    public static final Identifier DEFAULT_TEXTURE = Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "textures/entity/squirrel/squirrel.png");
    public static final Identifier RED_TEXTURE = Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "textures/entity/squirrel/squirrel_red.png");
    public static final Identifier GRAY_TEXTURE = Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "textures/entity/squirrel/squirrel_gray.png");
    public static final Identifier BLACK_TEXTURE = Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "textures/entity/squirrel/squirrel_black.png");

    public Squirrel.Variant variant = Squirrel.Variant.DEFAULT;
}
