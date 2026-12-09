package samebutdifferent.ecologics.config;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import com.google.common.util.concurrent.AtomicDouble;

import oshi.util.tuples.Pair;

public class ConfigCommon 
{
    public static final String CATEGORY_ANIMAL = "Animal";
    public static final String CATEGORY_TREE = "Tree";
    public static final String CATEGORY_WORLDGEN = "World Feature";
    public static final String CATEGORY_MISC = "Miscellaneous";

    public static final String CONFIG_COCONUT_CRAB_SPAWN_CHANCE = "coconutCrabSpawnChance";
    public static final String CONFIG_SPAWN_PENGUINS = "spawnPenguins";
    public static final String CONFIG_SPAWN_SQUIRRELS = "spawnSquirrels";
    public static final String CONFIG_SPAWN_FOXES_IN_FORESTS = "spawnFoxesInForests";
    public static final String CONFIG_SPAWN_RABBITS_IN_FORESTS = "spawnRabbitsInForests";
    public static final String CONFIG_FOXES_ATTACK_SQUIRRELS = "foxesAttackSquirrels";
    public static final String CONFIG_CAMEL_CHESTS_ENABLED = "camelChestsEnabled";

    public static final String CONFIG_REPLACE_AZALEA_TREES = "replaceAzaleaTrees";
    public static final String CONFIG_GENERATE_COCONUT_TREES = "generateCoconutTrees";
    public static final String CONFIG_GENERATE_WALNUT_TREES = "generateWalnutTrees";
    public static final String CONFIG_GENERATE_MAPLE_TREES = "generateMapleTrees";
    public static final String CONFIG_MAPLE_SAP_DEPLETION_CHANCE = "mapleSapDepletionChance";

    public static final String CONFIG_GENERATE_PRICKLY_PEARS = "generatePricklyPears";
    public static final String CONFIG_PRICKLY_PEAR_GROWTH_CHANCE = "pricklyPearGrowthChance";
    public static final String CONFIG_GENERATE_SEASHELLS = "generateSeashells";
    public static final String CONFIG_GENERATE_SURFACE_MOSS = "generateSurfaceMoss";
    public static final String CONFIG_GENERATE_THIN_ICE_PATCHES = "generateThinIcePatches";

    public static final String CONFIG_USE_VANILLA_CREATIVE_TABS = "useVanillaCreativeTabs";

    private static ModConfigProvider configProvider;
    public static SimpleConfig CONFIG;

    // Common configs
    public static final AtomicDouble coconutCrabSpawnChance = new AtomicDouble(0.25F);
    public static final AtomicBoolean foxesAttackSquirrels = new AtomicBoolean(true);
    public static final AtomicBoolean camelChestsEnabled = new AtomicBoolean(true);
    public static final AtomicBoolean replaceAzaleaTrees = new AtomicBoolean(true);
    public static final AtomicDouble pricklyPearGrowthChance = new AtomicDouble(0.4F);
    public static final AtomicDouble mapleSapDepletionChance = new AtomicDouble(0.2F);
    public static final AtomicBoolean useVanillaTabs = new AtomicBoolean(true);
    
    // Fabric-only configs (Legacy)
    public static final AtomicBoolean spawnPenguins = new AtomicBoolean(true);
    public static final AtomicBoolean spawnSquirrels = new AtomicBoolean(true);
    public static final AtomicBoolean spawnFoxesInForests = new AtomicBoolean(true);
    public static final AtomicBoolean spawnRabbitsInForests = new AtomicBoolean(true);

    public static final AtomicBoolean generateCoconutTrees = new AtomicBoolean(true);
    public static final AtomicBoolean generateMapleTrees = new AtomicBoolean(true);
    public static final AtomicBoolean generateWalnutTrees = new AtomicBoolean(true);
    
    public static final AtomicBoolean generatePricklyPears = new AtomicBoolean(true);
    public static final AtomicBoolean generateSeashells = new AtomicBoolean(true);
    public static final AtomicBoolean generateSurfaceMoss = new AtomicBoolean(true);
    public static final AtomicBoolean generateThinIcePatches = new AtomicBoolean(true);
    
    public static void initializeConfigs() {
        configProvider = new ModConfigProvider();
        createConfigs();

        CONFIG = SimpleConfig.of("ecologics-common").provider(configProvider).request();
        assignConfigs();
    }
    
    private static void createConfigs() {
        configProvider.addComment("Ecologics");
        configProvider.addNewLine();
        configProvider.addComment("Configurations marked with [*] denote that those configurations only work on Fabric, unless otherwise noted. NeoForge side of Ecologics has its own data pack entries.");
        configProvider.addComment("NOTE: As of Fabric API 0.166+ for versions 26.3+, Fabric settings are legacy and will no longer apply if you use the newer version of Fabric API as the mod now uses data-driven biome modifications.");
        configProvider.addNewLine();
        configProvider.addCategory(ConfigCommon.CATEGORY_ANIMAL);
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_COCONUT_CRAB_SPAWN_CHANCE, 0.25F), "How often (in percentage) should Coconut Crabs spawn when a coconut breaks? Set it to 0.0 to disable this. (Values: 0.0 ~ 1.0)");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_SPAWN_PENGUINS, true), "Spawn Penguins in snowy and icy biomes. [*Fabric]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_SPAWN_SQUIRRELS, true), "Spawn Squirrels in the plains and forest biomes. [*Fabric]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_SPAWN_FOXES_IN_FORESTS, true), "Spawn Foxes in all Forest biomes. [*Fabric]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_SPAWN_RABBITS_IN_FORESTS, true), "Spawn Rabbits in all Forest biomes. [*Fabric]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_FOXES_ATTACK_SQUIRRELS, true), "Should Foxes attack Squirrels?");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_CAMEL_CHESTS_ENABLED, true), "Should you be able to place Chests on vanilla Camels? Disable for compatibility with certain camel mods.");
        configProvider.addNewLine();
        configProvider.addCategory(ConfigCommon.CATEGORY_TREE);
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_REPLACE_AZALEA_TREES, true), "Vanilla Azalea trees will have azalea logs instead of oak logs. If you disable this, you can still obtain this mod's azalea wood by growing a tree from an Azalea Flower.  [*Fabric Worldgen]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_GENERATE_COCONUT_TREES, true), "Generate Coconut Trees on beaches. [*Fabric]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_GENERATE_WALNUT_TREES, true), "Generate Walnut trees in plains biomes. [*Fabric]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_GENERATE_MAPLE_TREES, true), "Generate Maple trees in certain forest biomes. [*Fabric]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_MAPLE_SAP_DEPLETION_CHANCE, true), "The probability that Sappy Maple Logs will deplete when the bucket hanging from Spile completely fills up. (Values: 0.0 ~ 1.0)");
        configProvider.addNewLine();
        configProvider.addCategory(ConfigCommon.CATEGORY_WORLDGEN);
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_GENERATE_PRICKLY_PEARS, true), "Should Prickly Pears generate naturally on top of cacti during worldgen? [*Fabric]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_PRICKLY_PEAR_GROWTH_CHANCE, true), "How often (in percentage) should Prickly Pears grow when a cactus reaches full height? Set it to 0.0 to disable this. (Values: 0.0 ~ 1.0)");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_GENERATE_SEASHELLS, true), "Generate Seashells on beaches. [*Fabric]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_GENERATE_SURFACE_MOSS, true), "Generate surface moss in lush cave biomes. [*Fabric]");
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_GENERATE_THIN_ICE_PATCHES, true), "Generate Thin Ice patches in icy biomes. [*Fabric]");
        configProvider.addNewLine();
        configProvider.addCategory(ConfigCommon.CATEGORY_MISC);
        configProvider.addKeyValuePair(new Pair<>(ConfigCommon.CONFIG_USE_VANILLA_CREATIVE_TABS, true), "Should Ecologics items be added to vanilla Creative Tabs?");
    }

    private static void assignConfigs() {
        // Animal
        coconutCrabSpawnChance.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_COCONUT_CRAB_SPAWN_CHANCE, 0.25F));
        spawnPenguins.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_SPAWN_PENGUINS, true));
        spawnSquirrels.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_SPAWN_SQUIRRELS, true));
        spawnFoxesInForests.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_SPAWN_FOXES_IN_FORESTS, true));
        spawnRabbitsInForests.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_SPAWN_RABBITS_IN_FORESTS, true));
        foxesAttackSquirrels.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_FOXES_ATTACK_SQUIRRELS, true));
        camelChestsEnabled.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_CAMEL_CHESTS_ENABLED, true));        
        
        // Tree
        replaceAzaleaTrees.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_REPLACE_AZALEA_TREES, true));
        generateCoconutTrees.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_GENERATE_COCONUT_TREES, true));
        generateWalnutTrees.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_GENERATE_WALNUT_TREES, true));
        generateMapleTrees.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_GENERATE_MAPLE_TREES, true));
        mapleSapDepletionChance.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_MAPLE_SAP_DEPLETION_CHANCE, 0.2F));
        
        // World Feature
        generatePricklyPears.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_GENERATE_PRICKLY_PEARS, true));
        pricklyPearGrowthChance.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_PRICKLY_PEAR_GROWTH_CHANCE, 0.5F));
        generateSeashells.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_GENERATE_SEASHELLS, true));
        generateSurfaceMoss.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_GENERATE_SURFACE_MOSS, true));
        generateThinIcePatches.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_GENERATE_THIN_ICE_PATCHES, true));
        
        // Miscellaneous
        useVanillaTabs.set(CONFIG.getOrDefault(ConfigCommon.CONFIG_USE_VANILLA_CREATIVE_TABS, true));
    }
    
    public static void saveConfigs() {
        // Animal
        CONFIG.set(ConfigCommon.CONFIG_COCONUT_CRAB_SPAWN_CHANCE, coconutCrabSpawnChance.get());
        CONFIG.set(ConfigCommon.CONFIG_SPAWN_PENGUINS, spawnPenguins.get());
        CONFIG.set(ConfigCommon.CONFIG_SPAWN_SQUIRRELS, spawnSquirrels.get());
        CONFIG.set(ConfigCommon.CONFIG_SPAWN_FOXES_IN_FORESTS, spawnFoxesInForests.get());
        CONFIG.set(ConfigCommon.CONFIG_SPAWN_RABBITS_IN_FORESTS, spawnRabbitsInForests.get());
        CONFIG.set(ConfigCommon.CONFIG_FOXES_ATTACK_SQUIRRELS, foxesAttackSquirrels.get());
        CONFIG.set(ConfigCommon.CONFIG_CAMEL_CHESTS_ENABLED, camelChestsEnabled.get());
        
        // Tree
        CONFIG.set(ConfigCommon.CONFIG_REPLACE_AZALEA_TREES, replaceAzaleaTrees.get());
        CONFIG.set(ConfigCommon.CONFIG_GENERATE_COCONUT_TREES, generateCoconutTrees.get());
        CONFIG.set(ConfigCommon.CONFIG_GENERATE_WALNUT_TREES, generateWalnutTrees.get());
        CONFIG.set(ConfigCommon.CONFIG_GENERATE_MAPLE_TREES, generateMapleTrees.get());
        CONFIG.set(ConfigCommon.CONFIG_MAPLE_SAP_DEPLETION_CHANCE, mapleSapDepletionChance.get());
        
        // World Feature
        CONFIG.set(ConfigCommon.CONFIG_GENERATE_PRICKLY_PEARS, generatePricklyPears.get());
        CONFIG.set(ConfigCommon.CONFIG_PRICKLY_PEAR_GROWTH_CHANCE, pricklyPearGrowthChance.get());
        CONFIG.set(ConfigCommon.CONFIG_GENERATE_SEASHELLS, generateSeashells.get());
        CONFIG.set(ConfigCommon.CONFIG_GENERATE_SURFACE_MOSS, generateSurfaceMoss.get());
        CONFIG.set(ConfigCommon.CONFIG_GENERATE_THIN_ICE_PATCHES, generateThinIcePatches.get());
        
        // Miscellaneous
        CONFIG.set(ConfigCommon.CONFIG_USE_VANILLA_CREATIVE_TABS, useVanillaTabs.get());        
        
        // We try saving the file, throw an exception if there was an issue.
        try {
            CONFIG.save();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void setCoconutCrabSpawnChance(double newValue) { coconutCrabSpawnChance.set(newValue); }
    public static double getCoconutCrabSpawnChance() { return coconutCrabSpawnChance.get(); }

    public static void setFoxesAttackSquirrels(boolean newValue) { foxesAttackSquirrels.set(newValue); }
    public static boolean getFoxesAttackSquirrels() { return foxesAttackSquirrels.get(); }    

    public static void setCamelChestsEnabled(boolean newValue) { camelChestsEnabled.set(newValue); }
    public static boolean getCamelChestsEnabled() { return camelChestsEnabled.get(); }

    public static void setReplaceAzaleaTree(boolean newValue) { replaceAzaleaTrees.set(newValue); }
    public static boolean getReplaceAzaleaTree() { return replaceAzaleaTrees.get(); }

    public static void setMapleSapDepletionChance(double newValue) { mapleSapDepletionChance.set(newValue); }
    public static double getMapleSapleDepletionChance() { return mapleSapDepletionChance.get(); }

    public static void setPricklyPearGrowthChance(double newValue) { pricklyPearGrowthChance.set(newValue); }
    public static double getPricklyPearGrowthChance() { return pricklyPearGrowthChance.get(); }

    public static void setUseVanillaTabs(boolean newValue) { useVanillaTabs.set(newValue); }
    public static boolean getUseVanillaTabs() { return useVanillaTabs.get(); }
}
