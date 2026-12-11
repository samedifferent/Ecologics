package samebutdifferent.ecologics.neoforge;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCauldronInteractionEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import oshi.util.tuples.Quartet;
import samebutdifferent.ecologics.Ecologics;
import samebutdifferent.ecologics.block.FloweringAzaleaLogBlock;
import samebutdifferent.ecologics.block.PotBlock;
import samebutdifferent.ecologics.block.interaction.MapleSapCauldronInteraction;
import samebutdifferent.ecologics.config.ConfigCommon;
import samebutdifferent.ecologics.entity.Penguin;
import samebutdifferent.ecologics.entity.data.CamelChestDataHelper;
import samebutdifferent.ecologics.neoforge.registry.CamelChestDataHelperNeoForge;
import samebutdifferent.ecologics.neoforge.registry.ModDataAttachments;
import samebutdifferent.ecologics.neoforge.registry.ModGlobalLootModifiers;
import samebutdifferent.ecologics.registry.ModBlockEntityTypes;
import samebutdifferent.ecologics.registry.ModBlocks;
import samebutdifferent.ecologics.registry.ModCreativeModeTabContents;
import samebutdifferent.ecologics.registry.ModEntityTypes;
import samebutdifferent.ecologics.registry.ModFeatures;
import samebutdifferent.ecologics.registry.ModFoliagePlacerTypes;
import samebutdifferent.ecologics.registry.ModItems;
import samebutdifferent.ecologics.registry.ModMobEffects;
import samebutdifferent.ecologics.registry.ModParticleTypes;
import samebutdifferent.ecologics.registry.ModPotions;
import samebutdifferent.ecologics.registry.ModSoundEvents;
import samebutdifferent.ecologics.registry.ModStructures;
import samebutdifferent.ecologics.registry.ModTreeDecoratorTypes;
import samebutdifferent.ecologics.registry.ModTrunkPlacerTypes;
import samebutdifferent.ecologics.worldgen.structure.pieces.ModStructurePieces;

@Mod(Ecologics.MOD_ID)
@EventBusSubscriber(modid = Ecologics.MOD_ID)
public class EcologicsNeoForge 
{
    public EcologicsNeoForge(IEventBus bus, ModContainer container) {
        ConfigCommon.initializeConfigs();

        ModGlobalLootModifiers.GLM.register(bus);
        ModDataAttachments.ATTACHMENTS.register(bus);
        bus.addListener(this::registerEntityAttributes);
        bus.addListener(this::registerModContent);
        bus.addListener(this::registerSpawnPlacements);
        bus.addListener(this::setup);
        bus.addListener(this::assignItemsToTab);
    }

    public void registerEntityAttributes(EntityAttributeCreationEvent event) {
        Map<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> attributes = new HashMap<>();
        Ecologics.registerEntityAttributes(attributes);
        attributes.forEach((entity, builder) -> event.put(entity, builder.build()));
    }

    private void setup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Ecologics.commonSetup();
            //ModConfigNeoForge.updateConfigs();
            CamelChestDataHelper.registerHandler(new CamelChestDataHelperNeoForge());
        });
    }

    private void registerModContent(RegisterEvent event) {
        /*if (ModList.get().isLoaded("farmersdelight") && Ecologics.farmersDelight == null) {
            Ecologics.farmersDelight = new FarmersDelightCompat();
        }*/
        event.register(Registries.SOUND_EVENT, _ -> { ModSoundEvents.init(); });
        event.register(Registries.BLOCK, _ -> { 
            ModBlocks.init();
            BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "thin_ice"), BuiltInRegistries.BLOCK.getKey(Blocks.BRITTLE_ICE));
            BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_bricks"), BuiltInRegistries.BLOCK.getKey(Blocks.SNOW_BRICKS));
            BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_stairs"), BuiltInRegistries.BLOCK.getKey(Blocks.SNOW_BRICK_STAIRS));
            BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_slab"), BuiltInRegistries.BLOCK.getKey(Blocks.SNOW_BRICK_SLAB));
            BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_wall"), BuiltInRegistries.BLOCK.getKey(Blocks.SNOW_BRICK_WALL));
        });
        event.register(Registries.ITEM, _ -> { 
            ModItems.init(); 
            BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "thin_ice"), BuiltInRegistries.ITEM.getKey(Items.BRITTLE_ICE));
            BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_bricks"), BuiltInRegistries.ITEM.getKey(Items.SNOW_BRICKS));
            BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_stairs"), BuiltInRegistries.ITEM.getKey(Items.SNOW_BRICK_STAIRS));
            BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_slab"), BuiltInRegistries.ITEM.getKey(Items.SNOW_BRICK_SLAB));
            BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "snow_brick_wall"), BuiltInRegistries.ITEM.getKey(Items.SNOW_BRICK_WALL));
        });
        event.register(Registries.ENTITY_TYPE, _ -> { ModEntityTypes.init(); });
        event.register(Registries.BLOCK_ENTITY_TYPE, _ -> { ModBlockEntityTypes.init(); });
        event.register(Registries.FEATURE, _ -> { ModFeatures.init(); });
        event.register(Registries.TRUNK_PLACER_TYPE, _ -> { ModTrunkPlacerTypes.init(); });
        event.register(Registries.FOLIAGE_PLACER_TYPE, _ -> { ModFoliagePlacerTypes.init(); });
        event.register(Registries.TREE_DECORATOR_TYPE, _ -> { ModTreeDecoratorTypes.init(); });
        event.register(Registries.STRUCTURE_TYPE, _ -> { ModStructures.init(); });
        event.register(Registries.STRUCTURE_PIECE, _ -> { ModStructurePieces.init(); });
        event.register(Registries.MOB_EFFECT, _ -> { ModMobEffects.init(); });
        event.register(Registries.POTION, _ -> { ModPotions.init(); });
        event.register(Registries.PARTICLE_TYPE, _ -> { ModParticleTypes.init(); });
        event.register(Registries.CREATIVE_MODE_TAB, helper -> {
            helper.register(ModCreativeModeTabContents.ECOLOGICS_TAB.identifier(), CreativeModeTab.builder().title(Component.translatable("itemGroup.ecologics.tab")).withTabsBefore(CreativeModeTabs.SPAWN_EGGS).icon(() -> { return new ItemStack(ModBlocks.COCONUT_LOG); }).build());
            ModCreativeModeTabContents.populateTabDatabase();
            /*if (Ecologics.farmersDelight != null) {
                Ecologics.farmersDelight.registerCreativeTabContent();
            }*/
        });
    }

    private void assignItemsToTab(BuildCreativeModeTabContentsEvent event) {
        for (Quartet<ItemLike, ResourceKey<CreativeModeTab>, ModCreativeModeTabContents.Operation, ItemLike> entry : ModCreativeModeTabContents.TAB_ITEMS) {
            if (entry.getB() != event.getTabKey()) {
                continue;
            }
            if (entry.getC() == ModCreativeModeTabContents.Operation.INSERT) {
                event.accept(entry.getA(), TabVisibility.PARENT_AND_SEARCH_TABS);
            }
            else if (entry.getC() == ModCreativeModeTabContents.Operation.BEFORE) {
                event.insertBefore(entry.getD().asItem().getDefaultInstance(), entry.getA().asItem().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
            }
            else if (entry.getC() == ModCreativeModeTabContents.Operation.AFTER) {
                event.insertAfter(entry.getD().asItem().getDefaultInstance(), entry.getA().asItem().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
            }
        }
    }
    
    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntityTypes.PENGUIN, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Penguin::checkPenguinSpawnRules, Operation.OR);
        event.register(ModEntityTypes.SQUIRREL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules, Operation.OR);
    }

    @SubscribeEvent
    public static void onCropGrow(CropGrowEvent.Post event) {
        BlockPos pos = event.getPos();
        LevelAccessor level = event.getLevel();
        BlockState state = event.getState();
        if (state.is(Blocks.CACTUS)) {
            if (level.getBlockState(pos.above()).is(Blocks.CACTUS) && level.getBlockState(pos.below()).is(Blocks.CACTUS)) {
                if (level.isEmptyBlock(pos.above(2)) && level.getRandom().nextFloat() <= ConfigCommon.getPricklyPearGrowthChance()) {
                    level.setBlock(pos.above(2), ModBlocks.PRICKLY_PEAR.defaultBlockState(), 2);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        InteractionHand hand = event.getHand();
        if (state.is(ModBlocks.POT) && player.isCrouching()) {
            if (player.getMainHandItem().is(ItemTags.PICKAXES) && hand.equals(InteractionHand.MAIN_HAND)){
                level.setBlockAndUpdate(pos, state.cycle(PotBlock.CHISEL));
                level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
                player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            }
            if (player.getOffhandItem().is(ItemTags.PICKAXES) && !(player.getMainHandItem().is(ItemTags.PICKAXES)) && hand.equals(InteractionHand.OFF_HAND)){
                level.setBlockAndUpdate(pos, state.cycle(PotBlock.CHISEL));
                level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                player.swing(InteractionHand.OFF_HAND, SwingAnimation.DEFAULT, false);
                player.getOffhandItem().hurtAndBreak(1, player, EquipmentSlot.OFFHAND);
            }
        }
        if (!event.getLevel().isClientSide()) {
            ItemStack stack = event.getItemStack();
            Direction direction = event.getHitVec().getDirection().getAxis() == Direction.Axis.Y ? event.getHitVec().getDirection().getOpposite() : event.getHitVec().getDirection();
            if (stack.is(Items.SHEARS)) {
                if (state.is(Blocks.FLOWERING_AZALEA)) {
                    FloweringAzaleaLogBlock.shearAzalea(level, player, pos, stack, hand, direction, Blocks.AZALEA.defaultBlockState());
                    player.swing(hand, SwingAnimation.DEFAULT, true);
                }
                if (state.is(Blocks.FLOWERING_AZALEA_LEAVES)) {
                    FloweringAzaleaLogBlock.shearAzalea(level, player, pos, stack, hand, direction, Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, state.getValue(LeavesBlock.PERSISTENT)).setValue(LeavesBlock.DISTANCE, state.getValue(LeavesBlock.DISTANCE)));
                    player.swing(hand, SwingAnimation.DEFAULT, true);
                }
            }
        }
    }
    
    @SubscribeEvent
    public static void onRegisterCauldronInteractions(RegisterCauldronInteractionEvent.Dispatcher event) {
        event.register(Identifier.fromNamespaceAndPath(Ecologics.MOD_ID, "maple_sap"), MapleSapCauldronInteraction.MAPLE_SAP_CAULDRON_INTERACTIONS);
    }
}