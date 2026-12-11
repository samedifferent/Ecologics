package samebutdifferent.ecologics.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.ShelfRenderer;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import samebutdifferent.ecologics.Ecologics;
import samebutdifferent.ecologics.client.renderer.entity.CoconutCrabRenderer;
import samebutdifferent.ecologics.client.renderer.entity.PenguinRenderer;
import samebutdifferent.ecologics.client.renderer.entity.SquirrelRenderer;
import samebutdifferent.ecologics.registry.ModBlockEntityTypes;
import samebutdifferent.ecologics.registry.ModEntityTypes;
public class EcologicsClient {
    public static final ModelLayerLocation AZALEA_BOAT = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "boat/azalea"), "main");
    public static final ModelLayerLocation AZALEA_CHEST_BOAT = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "chest_boat/azalea"), "main");
    public static final ModelLayerLocation FLOWERING_AZALEA_BOAT = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "boat/flowering_azalea"), "main");
    public static final ModelLayerLocation FLOWERING_AZALEA_CHEST_BOAT = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "chest_boat/flowering_azalea"), "main");
    public static final ModelLayerLocation COCONUT_BOAT = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "boat/coconut"), "main");
    public static final ModelLayerLocation COCONUT_CHEST_BOAT = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "chest_boat/coconut"), "main");
    public static final ModelLayerLocation WALNUT_BOAT = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "boat/walnut"), "main");
    public static final ModelLayerLocation WALNUT_CHEST_BOAT = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "chest_boat/walnut"), "main");
    public static final ModelLayerLocation MAPLE_BOAT = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "boat/maple"), "main");
    public static final ModelLayerLocation MAPLE_CHEST_BOAT = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "chest_boat/maple"), "main");
    
    public static void init() {
    	registerEntityRenderers();
    	registerBlockEntityRenderers();
    }
    
    public static void registerEntityRenderers() {
        // Entity Renderers
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.COCONUT_CRAB, CoconutCrabRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.PENGUIN, PenguinRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.SQUIRREL, SquirrelRenderer::new);

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.AZALEA_BOAT, context -> new BoatRenderer(context, AZALEA_BOAT));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.AZALEA_CHEST_BOAT, context -> new BoatRenderer(context, AZALEA_CHEST_BOAT));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.FLOWERING_AZALEA_BOAT, context -> new BoatRenderer(context, FLOWERING_AZALEA_BOAT));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.FLOWERING_AZALEA_CHEST_BOAT, context -> new BoatRenderer(context, FLOWERING_AZALEA_CHEST_BOAT));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.COCONUT_BOAT, context -> new BoatRenderer(context, COCONUT_BOAT));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.COCONUT_CHEST_BOAT, context -> new BoatRenderer(context, COCONUT_CHEST_BOAT));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.WALNUT_BOAT, context -> new BoatRenderer(context, WALNUT_BOAT));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.WALNUT_CHEST_BOAT, context -> new BoatRenderer(context, WALNUT_CHEST_BOAT));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.MAPLE_BOAT, context -> new BoatRenderer(context, MAPLE_BOAT));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.MAPLE_CHEST_BOAT, context -> new BoatRenderer(context, MAPLE_CHEST_BOAT));    	
    }
    
    public static void registerBlockEntityRenderers() {
        // Block Entity Renderers
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>)BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ModBlockEntityTypes.SIGN, StandingSignRenderer::new);
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>)BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ModBlockEntityTypes.HANGING_SIGN, HangingSignRenderer::new);
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>)BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ModBlockEntityTypes.SHELF, ShelfRenderer::new);
    }
}
