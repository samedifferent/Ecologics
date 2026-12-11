package samebutdifferent.ecologics.neoforge.client;

import java.util.List;

import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.model.object.boat.BoatModel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.registries.RegisterEvent;
import samebutdifferent.ecologics.Ecologics;
import samebutdifferent.ecologics.client.EcologicsClient;
import samebutdifferent.ecologics.client.MapleSapCauldronTintSource;
import samebutdifferent.ecologics.client.gui.ModConfigScreen;
import samebutdifferent.ecologics.client.model.CoconutCrabModel;
import samebutdifferent.ecologics.client.model.PenguinModel;
import samebutdifferent.ecologics.client.model.SquirrelModel;
import samebutdifferent.ecologics.neoforge.registry.ModParticleProviders;
import samebutdifferent.ecologics.registry.ModBlocks;

@Mod(value = "ecologics", dist = Dist.CLIENT)
@EventBusSubscriber(modid = Ecologics.MOD_ID, value = Dist.CLIENT)
public class EcologicsNeoForgeClient 
{
    public EcologicsNeoForgeClient(IEventBus bus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (_, parentScreen) -> new ModConfigScreen(parentScreen));
        ModParticleProviders.PARTICLE_PROVIDERS.register(bus);
        bus.addListener(this::registerRenderers);
    }

	@SubscribeEvent
    public static void init(FMLClientSetupEvent event) {
        //event.enqueueWork(EcologicsClient::init);
    }
	
    private void registerRenderers(RegisterEvent event) {
		if (event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER)) {
            event.register(ClientRegistries.ENTITY_RENDERER, _ -> { EcologicsClient.registerEntityRenderers(); });
		}
		if (event.getRegistryKey().equals(ClientRegistries.BLOCK_ENTITY_RENDERER)) {
            event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, _ -> { EcologicsClient.registerBlockEntityRenderers(); });
		}
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(BlockTintSources.foliage()), ModBlocks.COCONUT_LEAVES);
        event.register(List.of(BlockTintSources.foliage()), ModBlocks.GREEN_MAPLE_LEAVES);
        event.register(List.of(new MapleSapCauldronTintSource()), ModBlocks.MAPLE_SAP_CAULDRON);
        event.register(List.of(BlockTintSources.constant(0xC0FFD6AD)), ModBlocks.SPILE);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CoconutCrabModel.COCONUT_CRAB, CoconutCrabModel::createBodyLayer);
        event.registerLayerDefinition(CoconutCrabModel.COCONUT_CRAB_BABY, CoconutCrabModel::createBaby);
        event.registerLayerDefinition(SquirrelModel.SQUIRREL, SquirrelModel::createBodyLayer);
        event.registerLayerDefinition(SquirrelModel.SQUIRREL_BABY, SquirrelModel::createBaby);
        event.registerLayerDefinition(PenguinModel.PENGUIN, PenguinModel::createBodyLayer);
        event.registerLayerDefinition(PenguinModel.PENGUIN_BABY, PenguinModel::createBaby);
        
        event.registerLayerDefinition(EcologicsClient.AZALEA_BOAT, BoatModel::createBoatModel);
        event.registerLayerDefinition(EcologicsClient.AZALEA_CHEST_BOAT, BoatModel::createChestBoatModel);
        event.registerLayerDefinition(EcologicsClient.FLOWERING_AZALEA_BOAT, BoatModel::createBoatModel);
        event.registerLayerDefinition(EcologicsClient.FLOWERING_AZALEA_CHEST_BOAT, BoatModel::createChestBoatModel);
        event.registerLayerDefinition(EcologicsClient.COCONUT_BOAT, BoatModel::createBoatModel);
        event.registerLayerDefinition(EcologicsClient.COCONUT_CHEST_BOAT, BoatModel::createChestBoatModel);
        event.registerLayerDefinition(EcologicsClient.MAPLE_BOAT, BoatModel::createBoatModel);
        event.registerLayerDefinition(EcologicsClient.MAPLE_CHEST_BOAT, BoatModel::createChestBoatModel);
        event.registerLayerDefinition(EcologicsClient.WALNUT_BOAT, BoatModel::createBoatModel);
        event.registerLayerDefinition(EcologicsClient.WALNUT_CHEST_BOAT, BoatModel::createChestBoatModel);
    }
}
