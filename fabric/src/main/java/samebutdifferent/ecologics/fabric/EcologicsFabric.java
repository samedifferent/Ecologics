package samebutdifferent.ecologics.fabric;

import java.util.HashMap;
import java.util.Map;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.CavePlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import oshi.util.tuples.Quartet;
import samebutdifferent.ecologics.Ecologics;
import samebutdifferent.ecologics.block.FloweringAzaleaLogBlock;
import samebutdifferent.ecologics.block.PotBlock;
import samebutdifferent.ecologics.block.interaction.MapleSapCauldronInteraction;
import samebutdifferent.ecologics.config.ConfigCommon;
import samebutdifferent.ecologics.entity.Penguin;
import samebutdifferent.ecologics.entity.data.CamelChestDataHelper;
//import samebutdifferent.ecologics.fabric.integration.RusticDelightCompat;
//import samebutdifferent.ecologics.fabric.integration.farmersdelight.FarmersDelightCompat;
import samebutdifferent.ecologics.fabric.registry.CamelChestDataHelperFabric;
import samebutdifferent.ecologics.fabric.registry.ModDataAttachments;
import samebutdifferent.ecologics.registry.ModBlocks;
import samebutdifferent.ecologics.registry.ModCreativeModeTabContents;
import samebutdifferent.ecologics.registry.ModEntityTypes;
import samebutdifferent.ecologics.registry.ModItems;

public class EcologicsFabric implements ModInitializer 
{ 
    @Override
    public void onInitialize() {
        ConfigCommon.initializeConfigs();
        registerAdditionalModSupport();
        Ecologics.init();
        ModDataAttachments.init();
        registerEntityAttributes();
        registerEvents();
        if (shouldModifyBiomesLegacy()) {
            addFeatures();
            replaceFeatures();
            addSpawns();
        }
        addChestLoot();
        Ecologics.commonSetup();
        registerBlockTransforms();
        registerCreativeTab();
        MapleSapCauldronInteraction.registerCauldronInteractions();
        Ecologics.FLAMMABLES.forEach((block, pair) -> { FlammableBlockRegistry.getInstance(Blocks.FIRE).add(block, pair.getA(), pair.getB()); }); // A: Encouragement, B: Flammability
        CamelChestDataHelper.registerHandler(new CamelChestDataHelperFabric());
        setupCreativeTabs();
        registerAliases();
    }

    private void registerAdditionalModSupport() {
    	/*if (FabricLoader.getInstance().isModLoaded("farmersdelight")) {
    		Ecologics.farmersDelight = new FarmersDelightCompat();
    	}
    	if (FabricLoader.getInstance().isModLoaded("rusticdelight")) {
    		Ecologics.rusticDelight = new RusticDelightCompat();
    	}*/
    }
    
    private void registerCreativeTab() {
    	Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ModCreativeModeTabContents.ECOLOGICS_TAB.identifier(), FabricCreativeModeTab.builder().title(Component.translatable("itemGroup.ecologics.tab")).icon(() -> { return new ItemStack(ModBlocks.COCONUT_LOG); } ).build());
    	ModCreativeModeTabContents.populateTabDatabase();
    	if (FabricLoader.getInstance().isModLoaded("farmersdelight")) {
    		Ecologics.farmersDelight.registerCreativeTabContent();
    	}
    	if (FabricLoader.getInstance().isModLoaded("rusticdelight")) {
    		Ecologics.rusticDelight.registerCreativeTabContent();
    	}
    }

    public static void setupCreativeTabs() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> assignItemsToTab(entries, CreativeModeTabs.BUILDING_BLOCKS));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> assignItemsToTab(entries, CreativeModeTabs.NATURAL_BLOCKS));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> assignItemsToTab(entries, CreativeModeTabs.FUNCTIONAL_BLOCKS));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> assignItemsToTab(entries, CreativeModeTabs.TOOLS_AND_UTILITIES));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> assignItemsToTab(entries, CreativeModeTabs.COMBAT));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> assignItemsToTab(entries, CreativeModeTabs.FOOD_AND_DRINKS));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(entries -> assignItemsToTab(entries, CreativeModeTabs.INGREDIENTS));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> assignItemsToTab(entries, CreativeModeTabs.SPAWN_EGGS));
        CreativeModeTabEvents.modifyOutputEvent(ModCreativeModeTabContents.ECOLOGICS_TAB).register(entries -> assignItemsToTab(entries, ModCreativeModeTabContents.ECOLOGICS_TAB));
    }
    
    private static void assignItemsToTab(FabricCreativeModeTabOutput entries, ResourceKey<CreativeModeTab> tab) {
        for (Quartet<ItemLike, ResourceKey<CreativeModeTab>, ModCreativeModeTabContents.Operation, ItemLike> entry : ModCreativeModeTabContents.TAB_ITEMS) {
            if (entry.getB() != tab) {
                continue;
            }
            if (entry.getC() == ModCreativeModeTabContents.Operation.INSERT) {
                entries.accept(entry.getA(), TabVisibility.PARENT_AND_SEARCH_TABS);
            }
            else if (entry.getC() == ModCreativeModeTabContents.Operation.BEFORE) {
                entries.insertBefore(entry.getD(), entry.getA());
            }
            else if (entry.getC() == ModCreativeModeTabContents.Operation.AFTER) {
                entries.insertAfter(entry.getD(), entry.getA());
            }
        }
    }
    
    public void registerEntityAttributes() {
        Map<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> attributes = new HashMap<>();
        Ecologics.registerEntityAttributes(attributes);
        attributes.forEach(FabricDefaultAttributeRegistry::register);
    }

    public void registerBlockTransforms() {
    	BlockTransformerHelper.registerStripping(ModBlocks.AZALEA_LOG, ModBlocks.STRIPPED_AZALEA_LOG);
    	BlockTransformerHelper.registerStripping(ModBlocks.FLOWERING_AZALEA_LOG, ModBlocks.STRIPPED_AZALEA_LOG);
    	BlockTransformerHelper.registerStripping(ModBlocks.MAPLE_LOG, ModBlocks.STRIPPED_MAPLE_LOG);
    	BlockTransformerHelper.registerStripping(ModBlocks.SAPPY_MAPLE_LOG, ModBlocks.STRIPPED_MAPLE_LOG);
    	BlockTransformerHelper.registerStripping(ModBlocks.COCONUT_LOG, ModBlocks.STRIPPED_COCONUT_LOG);
    	BlockTransformerHelper.registerStripping(ModBlocks.WALNUT_LOG, ModBlocks.STRIPPED_WALNUT_LOG);
    	BlockTransformerHelper.registerStripping(ModBlocks.AZALEA_WOOD, ModBlocks.STRIPPED_AZALEA_WOOD);
    	BlockTransformerHelper.registerStripping(ModBlocks.FLOWERING_AZALEA_WOOD, ModBlocks.STRIPPED_AZALEA_WOOD);
    	BlockTransformerHelper.registerStripping(ModBlocks.MAPLE_WOOD, ModBlocks.STRIPPED_MAPLE_WOOD);
    	BlockTransformerHelper.registerStripping(ModBlocks.COCONUT_WOOD, ModBlocks.STRIPPED_COCONUT_WOOD);
    	BlockTransformerHelper.registerStripping(ModBlocks.WALNUT_WOOD, ModBlocks.STRIPPED_WALNUT_WOOD);
    }
    
    public void registerEvents() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            BlockState state = world.getBlockState(hitResult.getBlockPos());
            if (state.is(ModBlocks.POT) && player.isCrouching()) {
                if (player.getMainHandItem().is(ItemTags.PICKAXES) && hand.equals(InteractionHand.MAIN_HAND)) {
                    world.setBlockAndUpdate(hitResult.getBlockPos(), state.cycle(PotBlock.CHISEL));
                    world.playSound(null, hitResult.getBlockPos(), SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, world.getRandom().nextFloat() * 0.4F + 0.8F);
                    player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
                    player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                }
                if (player.getOffhandItem().is(ItemTags.PICKAXES) && !(player.getMainHandItem().is(ItemTags.PICKAXES)) && hand.equals(InteractionHand.OFF_HAND)){
                    world.setBlockAndUpdate(hitResult.getBlockPos(), state.cycle(PotBlock.CHISEL));
                    world.playSound(null, hitResult.getBlockPos(), SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, world.getRandom().nextFloat() * 0.4F + 0.8F);
                    player.swing(InteractionHand.OFF_HAND, SwingAnimation.DEFAULT, false);
                    player.getOffhandItem().hurtAndBreak(1, player, EquipmentSlot.OFFHAND);
                }
            }
            ItemStack stack = player.getItemInHand(hand);
            Direction direction = hitResult.getDirection().getAxis() == Direction.Axis.Y ? hitResult.getDirection().getOpposite() : hitResult.getDirection();
            if (stack.is(Items.SHEARS)) {
                if (state.is(Blocks.FLOWERING_AZALEA)) {
                    FloweringAzaleaLogBlock.shearAzalea(world, player, hitResult.getBlockPos(), stack, hand, direction, Blocks.AZALEA.defaultBlockState());
                    player.swing(hand, SwingAnimation.DEFAULT, true);
                }
                if (state.is(Blocks.FLOWERING_AZALEA_LEAVES)) {
                    FloweringAzaleaLogBlock.shearAzalea(world, player, hitResult.getBlockPos(), stack, hand, direction, Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, state.getValue(LeavesBlock.PERSISTENT)).setValue(LeavesBlock.DISTANCE, state.getValue(LeavesBlock.DISTANCE)));
                    player.swing(hand, SwingAnimation.DEFAULT, true);
                }
            }
            return InteractionResult.PASS;
        });
    }

    public boolean shouldModifyBiomesLegacy() {
        try {
            VersionPredicate predicate = VersionPredicate.parse("<0.166");
            return predicate.test(FabricLoader.getInstance().getModContainer("fabric-api").get().getMetadata().getVersion());
        }
        catch(VersionParsingException e) {}
        return false;
    }

    public void addFeatures() {
        if (ConfigCommon.generateCoconutTrees.get()) {
            BiomeModifications.addFeature(
                (biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.BEACH),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                getPlacedFeatureKey("coconut")
            );
        }
        if (ConfigCommon.generateSeashells.get()) {
            BiomeModifications.addFeature(
                (biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.BEACH),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                getPlacedFeatureKey("seashell")
            );
        }
        if (ConfigCommon.generateThinIcePatches.get()) {
            BiomeModifications.addFeature(
                (biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.FROZEN_RIVER) || biomeSelector.getBiomeKey().equals(Biomes.FROZEN_OCEAN) || biomeSelector.getBiomeKey().equals(Biomes.SNOWY_PLAINS),
                GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
                getPlacedFeatureKey("disk_thin_ice")
            );
        }
        if (ConfigCommon.generatePricklyPears.get()) {
            BiomeModifications.addFeature(
                (biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.DESERT),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                getPlacedFeatureKey("prickly_pear")
            );
        }
        /*if (ConfigCommon.generateNetherGoldOreVeins.get()) {
            BiomeModifications.addFeature((biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.NETHER_WASTES), GenerationStep.Decoration.UNDERGROUND_ORES, getPlacedFeatureKey("ore_vein_nether_gold"));
        }*/
        if (ConfigCommon.generateMapleTrees.get()) {
            BiomeModifications.addFeature((biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, getPlacedFeatureKey("trees_maple_green_leaf_litter"));
            BiomeModifications.addFeature((biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.FLOWER_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, getPlacedFeatureKey("trees_maple_green"));
            BiomeModifications.addFeature((biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.DAPPLED_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, getPlacedFeatureKey("trees_maple_autumnal_leaf_litter"));
            BiomeModifications.addFeature((biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.WINDSWEPT_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, getPlacedFeatureKey("trees_maple_autumnal"));
            BiomeModifications.addFeature((biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.WINDSWEPT_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, getPlacedFeatureKey("trees_maple_green"));
        }
    }

    public void replaceFeatures() {
        BiomeModifications.create(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "remove_azalea_trees")).add(ModificationPhase.REPLACEMENTS, biomeSelectionContext -> (biomeSelectionContext.getBiomeKey().equals(Biomes.LUSH_CAVES)), (c) -> {
            if (ConfigCommon.replaceAzaleaTrees.get()) {
                c.getGenerationSettings().removeFeature(CavePlacements.ROOTED_AZALEA_TREE);
                c.getGenerationSettings().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, getPlacedFeatureKey("rooted_azalea_tree"));
            }
            if (ConfigCommon.generateSurfaceMoss.get()) {
                c.getGenerationSettings().removeFeature(CavePlacements.CLASSIC_VINES);
                c.getGenerationSettings().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, getPlacedFeatureKey("surface_moss_patch"));
            }
        });
        BiomeModifications.create(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "remove_oak_trees")).add(ModificationPhase.REPLACEMENTS, biomeSelectionContext -> (biomeSelectionContext.getBiomeKey().equals(Biomes.PLAINS)), (c) -> {
            if (ConfigCommon.generateWalnutTrees.get()) {
                c.getGenerationSettings().removeFeature(VegetationPlacements.TREES_PLAINS);
                c.getGenerationSettings().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, getPlacedFeatureKey("trees_plains"));
            }
        });
    }

    public void addSpawns() {
    	SpawnPlacements.register(ModEntityTypes.PENGUIN, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Penguin::checkPenguinSpawnRules);
    	SpawnPlacements.register(ModEntityTypes.SQUIRREL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
        if (ConfigCommon.spawnPenguins.get()) {
            BiomeModifications.addSpawn((biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.FROZEN_RIVER) || biomeSelector.getBiomeKey().equals(Biomes.FROZEN_OCEAN) || biomeSelector.getBiomeKey().equals(Biomes.ICE_SPIKES) || biomeSelector.getBiomeKey().equals(Biomes.SNOWY_PLAINS) || biomeSelector.getBiomeKey().equals(Biomes.SNOWY_BEACH), MobCategory.CREATURE, ModEntityTypes.PENGUIN, 2, 4, 5);
        }
        if (ConfigCommon.spawnSquirrels.get()) {
            BiomeModifications.addSpawn((biomeSelector) -> biomeSelector.getBiomeKey().equals(Biomes.PLAINS), MobCategory.CREATURE, ModEntityTypes.SQUIRREL, 10, 2, 3);
            BiomeModifications.addSpawn((biomeSelector) -> biomeSelector.hasTag(BiomeTags.IS_FOREST), MobCategory.CREATURE, ModEntityTypes.SQUIRREL, 10, 2, 3);
            BiomeModifications.addSpawn((biomeSelector) -> biomeSelector.hasTag(BiomeTags.IS_TAIGA), MobCategory.CREATURE, ModEntityTypes.SQUIRREL, 10, 2, 3);
        }
        if (ConfigCommon.spawnFoxesInForests.get()) {
            BiomeModifications.addSpawn((biomeSelector) -> biomeSelector.hasTag(BiomeTags.IS_FOREST), MobCategory.CREATURE, EntityTypes.FOX, 5, 2, 4);
        }
        if (ConfigCommon.spawnRabbitsInForests.get()) {
            BiomeModifications.addSpawn((biomeSelector) -> biomeSelector.hasTag(BiomeTags.IS_FOREST), MobCategory.CREATURE, EntityTypes.RABBIT, 15, 2, 4);
        }
    }

    public void addChestLoot() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, _) -> {
            if (source.isBuiltin() && BuiltInLootTables.BURIED_TREASURE.equals(key)) {
                LootPool.Builder poolBuilder = LootPool.lootPool().add(LootItem.lootTableItem(ModItems.MUSIC_DISC_COCONUT));
                tableBuilder.pool(poolBuilder.build());
            }
        });
    }

    private ResourceKey<PlacedFeature> getPlacedFeatureKey(String key) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, key));
    }
    
    public void registerAliases() {
        BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "thin_ice"), BuiltInRegistries.BLOCK.getKey(Blocks.BRITTLE_ICE));
        BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_bricks"), BuiltInRegistries.BLOCK.getKey(Blocks.SNOW_BRICKS));
        BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_stairs"), BuiltInRegistries.BLOCK.getKey(Blocks.SNOW_BRICK_STAIRS));
        BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_slab"), BuiltInRegistries.BLOCK.getKey(Blocks.SNOW_BRICK_SLAB));
        BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_wall"), BuiltInRegistries.BLOCK.getKey(Blocks.SNOW_BRICK_WALL));
        BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "thin_ice"), BuiltInRegistries.ITEM.getKey(Items.BRITTLE_ICE));
        BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_bricks"), BuiltInRegistries.ITEM.getKey(Items.SNOW_BRICKS));
        BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_stairs"), BuiltInRegistries.ITEM.getKey(Items.SNOW_BRICK_STAIRS));
        BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_slab"), BuiltInRegistries.ITEM.getKey(Items.SNOW_BRICK_SLAB));
        BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_wall"), BuiltInRegistries.ITEM.getKey(Items.SNOW_BRICK_WALL));
    }
}