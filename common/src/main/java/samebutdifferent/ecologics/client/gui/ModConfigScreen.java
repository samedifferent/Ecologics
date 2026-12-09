package samebutdifferent.ecologics.client.gui;

import java.util.concurrent.atomic.AtomicBoolean;

import org.jetbrains.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import samebutdifferent.ecologics.config.ConfigCommon;

public class ModConfigScreen extends Screen
{
    private static final Component TITLE = Component.translatable("config.ecologics.title");
    private static final Component CATEGORY_ANIMAL = Component.translatable("config.ecologics.category.animal");
    private static final Component CATEGORY_TREE = Component.translatable("config.ecologics.category.tree");
    private static final Component CATEGORY_WORLDGEN = Component.translatable("config.ecologics.category.worldgen");
    private static final Component CATEGORY_MISC = Component.translatable("config.ecologics.category.misc");
    private static final Component CONFIG_COCONUT_CRAB_SPAWN_CHANCE = Component.translatable("config.ecologics.option.coconut_crab_spawn_chance");
    private static final Component TOOLTIP_COCONUT_CRAB_SPAWN_CHANCE = Component.translatable("config.ecologics.option.coconut_crab_spawn_chance.tooltip");
    private static final Component CONFIG_SPAWN_PENGUINS = Component.translatable("config.ecologics.option.spawn_penguins");
    private static final Component TOOLTIP_SPAWN_PENGUINS = Component.translatable("config.ecologics.option.spawn_penguins.tooltip");
    private static final Component CONFIG_SPAWN_SQUIRRELS = Component.translatable("config.ecologics.option.spawn_squirrels");
    private static final Component TOOLTIP_SPAWN_SQUIRRELS = Component.translatable("config.ecologics.option.spawn_squirrels.tooltip");
    private static final Component CONFIG_SPAWN_FOXES_IN_FORESTS = Component.translatable("config.ecologics.option.spawn_foxes_in_forests");
    private static final Component TOOLTIP_SPAWN_FOXES_IN_FORESTS = Component.translatable("config.ecologics.option.spawn_foxes_in_forests.tooltip");
    private static final Component CONFIG_SPAWN_RABBITS_IN_FORESTS = Component.translatable("config.ecologics.option.spawn_rabbits_in_forests");
    private static final Component TOOLTIP_SPAWN_RABBITS_IN_FORESTS = Component.translatable("config.ecologics.option.spawn_rabbits_in_forests.tooltip");
    private static final Component CONFIG_FOXES_ATTACK_SQUIRRELS = Component.translatable("config.ecologics.option.foxes_attack_squirrels");
    private static final Component TOOLTIP_FOXES_ATTACK_SQUIRRELS = Component.translatable("config.ecologics.option.foxes_attack_squirrels.tooltip");
    private static final Component CONFIG_CAMEL_CHESTS_ENABLED = Component.translatable("config.ecologics.option.camel_chests_enabled");
    private static final Component TOOLTIP_CAMEL_CHESTS_ENABLED = Component.translatable("config.ecologics.option.camel_chests_enabled.tooltip");

    private static final Component CONFIG_REPLACE_AZALEA_TREES = Component.translatable("config.ecologics.option.replace_azalea_trees");
    private static final Component TOOLTIP_REPLACE_AZALEA_TREES = Component.translatable("config.ecologics.option.replace_azalea_trees.tooltip");
    private static final Component CONFIG_GENERATE_COCONUT_TREES = Component.translatable("config.ecologics.option.generate_coconut_trees");
    private static final Component TOOLTIP_GENERATE_COCONUT_TREES = Component.translatable("config.ecologics.option.generate_coconut_trees.tooltip");
    private static final Component CONFIG_GENERATE_MAPLE_TREES = Component.translatable("config.ecologics.option.generate_maple_trees");
    private static final Component TOOLTIP_GENERATE_MAPLE_TREES = Component.translatable("config.ecologics.option.generate_maple_trees.tooltip");
    private static final Component CONFIG_GENERATE_WALNUT_TREES = Component.translatable("config.ecologics.option.generate_walnut_trees");
    private static final Component TOOLTIP_GENERATE_WALNUT_TREES = Component.translatable("config.ecologics.option.generate_walnut_trees.tooltip");
    private static final Component CONFIG_MAPLE_SAP_DEPLETION_CHANCE = Component.translatable("config.ecologics.option.maple_sap_depletion_chance");
    private static final Component TOOLTIP_MAPLE_SAP_DEPLETION_CHANCE = Component.translatable("config.ecologics.option.maple_sap_depletion_chance.tooltip");

    private static final Component CONFIG_GENERATE_PRICKLY_PEARS = Component.translatable("config.ecologics.option.generate_prickly_pears");
    private static final Component TOOLTIP_GENERATE_PRICKLY_PEARS = Component.translatable("config.ecologics.option.generate_prickly_pears.tooltip");
    private static final Component CONFIG_PRICKLY_PEAR_GROWTH_CHANCE = Component.translatable("config.ecologics.option.prickly_pear_growth_chance");
    private static final Component TOOLTIP_PRICKLY_PEAR_GROWTH_CHANCE = Component.translatable("config.ecologics.option.prickly_pear_growth_chance.tooltip");
    private static final Component CONFIG_GENERATE_SEASHELLS = Component.translatable("config.ecologics.option.generate_seashells");
    private static final Component TOOLTIP_GENERATE_SEASHELLS = Component.translatable("config.ecologics.option.generate_seashells.tooltip");
    private static final Component CONFIG_GENERATE_SURFACE_MOSS = Component.translatable("config.ecologics.option.generate_surface_moss");
    private static final Component TOOLTIP_GENERATE_SURFACE_MOSS = Component.translatable("config.ecologics.option.generate_surface_moss.tooltip");
    private static final Component CONFIG_GENERATE_THIN_ICE_PATCHES = Component.translatable("config.ecologics.option.generate_thin_ice_patches");
    private static final Component TOOLTIP_GENERATE_THIN_ICE_PATCHES = Component.translatable("config.ecologics.option.generate_thin_ice_patches.tooltip");

    private static final Component CONFIG_USE_VANILLA_CREATIVE_TABS = Component.translatable("config.ecologics.option.use_vanilla_creative_tabs");
    private static final Component TOOLTIP_USE_VANILLA_CREATIVE_TABS = Component.translatable("config.ecologics.option.use_vanilla_creative_tabs.tooltip");
    
    public static final ModConfigScreen SCREEN_INSTANCE = new ModConfigScreen(null);
    
    private final Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33);
    private ScrollableLayout scrollable;
    //private final Screen lastScreen;

    public ModConfigScreen(@Nullable Screen parent) {
        super(TITLE);
        this.parent = parent;
    }
        
    @Override
    public void init() {
        LinearLayout header = this.layout.addToHeader(LinearLayout.vertical().spacing(8));
        header.addChild(new StringWidget(TITLE, this.font), LayoutSettings::alignHorizontallyCenter);
        LinearLayout contents = LinearLayout.vertical().spacing(8);
        contents.defaultCellSetting().paddingBottom(1);
        // Animal
        LinearLayout category1 = contents.addChild(LinearLayout.vertical(), settings -> settings.paddingTop(8)).spacing(8);
        category1.addChild(new StringWidget(CATEGORY_ANIMAL, this.font), LayoutSettings::alignHorizontallyCenter);
        GridLayout gridLayout1 = new GridLayout();
        gridLayout1.defaultCellSetting().paddingHorizontal(4).paddingBottom(4).alignHorizontallyCenter();
        GridLayout.RowHelper helper1 = gridLayout1.createRowHelper(2);
        helper1.addChild(new ModConfigSliderButton(this.layout.getX(), 0, Button.DEFAULT_WIDTH * 2 + Button.DEFAULT_SPACING, Button.DEFAULT_HEIGHT, CONFIG_COCONUT_CRAB_SPAWN_CHANCE, ConfigCommon.getCoconutCrabSpawnChance(), ConfigCommon.coconutCrabSpawnChance, TOOLTIP_COCONUT_CRAB_SPAWN_CHANCE), 2);
        helper1.addChild(createBooleanCycleButton(CONFIG_SPAWN_PENGUINS, TOOLTIP_SPAWN_PENGUINS, ConfigCommon.spawnPenguins));
        helper1.addChild(createBooleanCycleButton(CONFIG_SPAWN_SQUIRRELS, TOOLTIP_SPAWN_SQUIRRELS, ConfigCommon.spawnSquirrels)) ;
        helper1.addChild(createBooleanCycleButton(CONFIG_SPAWN_FOXES_IN_FORESTS, TOOLTIP_SPAWN_FOXES_IN_FORESTS, ConfigCommon.spawnFoxesInForests));
        helper1.addChild(createBooleanCycleButton(CONFIG_SPAWN_RABBITS_IN_FORESTS, TOOLTIP_SPAWN_RABBITS_IN_FORESTS, ConfigCommon.spawnRabbitsInForests));
        helper1.addChild(createBooleanCycleButton(CONFIG_FOXES_ATTACK_SQUIRRELS, TOOLTIP_FOXES_ATTACK_SQUIRRELS, ConfigCommon.foxesAttackSquirrels));
        helper1.addChild(createBooleanCycleButton(CONFIG_CAMEL_CHESTS_ENABLED, TOOLTIP_CAMEL_CHESTS_ENABLED, ConfigCommon.camelChestsEnabled));
        category1.addChild(gridLayout1);
        
        // Tree
        LinearLayout category2 = contents.addChild(LinearLayout.vertical()).spacing(8);
        category2.addChild(new StringWidget(CATEGORY_TREE, this.font), LayoutSettings::alignHorizontallyCenter);
        GridLayout gridLayout2 = new GridLayout();
        gridLayout2.defaultCellSetting().paddingHorizontal(4).paddingBottom(4).alignHorizontallyCenter();
        GridLayout.RowHelper helper2 = gridLayout2.createRowHelper(2);
        helper2.addChild(createBooleanCycleButton(CONFIG_REPLACE_AZALEA_TREES, TOOLTIP_REPLACE_AZALEA_TREES, ConfigCommon.replaceAzaleaTrees));
        helper2.addChild(createBooleanCycleButton(CONFIG_GENERATE_COCONUT_TREES, TOOLTIP_GENERATE_COCONUT_TREES, ConfigCommon.generateCoconutTrees));
        helper2.addChild(createBooleanCycleButton(CONFIG_GENERATE_WALNUT_TREES, TOOLTIP_GENERATE_WALNUT_TREES, ConfigCommon.generateWalnutTrees));
        helper2.addChild(createBooleanCycleButton(CONFIG_GENERATE_MAPLE_TREES, TOOLTIP_GENERATE_MAPLE_TREES, ConfigCommon.generateMapleTrees));
        helper2.addChild(new ModConfigSliderButton(0, 0, Button.DEFAULT_WIDTH * 2 + Button.DEFAULT_SPACING, Button.DEFAULT_HEIGHT, CONFIG_MAPLE_SAP_DEPLETION_CHANCE, ConfigCommon.getMapleSapleDepletionChance(), ConfigCommon.mapleSapDepletionChance, TOOLTIP_MAPLE_SAP_DEPLETION_CHANCE), 2);
        category2.addChild(gridLayout2);

        // World Feature
        LinearLayout category3 = contents.addChild(LinearLayout.vertical()).spacing(8);
        category3.addChild(new StringWidget(CATEGORY_WORLDGEN, this.font), LayoutSettings::alignHorizontallyCenter);
        GridLayout gridLayout3 = new GridLayout();
        gridLayout3.defaultCellSetting().paddingHorizontal(4).paddingBottom(4).alignHorizontallyCenter();
        GridLayout.RowHelper helper3 = gridLayout3.createRowHelper(2);
        helper3.addChild(createBooleanCycleButton(CONFIG_GENERATE_PRICKLY_PEARS, TOOLTIP_GENERATE_PRICKLY_PEARS, ConfigCommon.generatePricklyPears));
        helper3.addChild(createBooleanCycleButton(CONFIG_GENERATE_SEASHELLS, TOOLTIP_GENERATE_SEASHELLS, ConfigCommon.generateSeashells));
        helper3.addChild(createBooleanCycleButton(CONFIG_GENERATE_SURFACE_MOSS, TOOLTIP_GENERATE_SURFACE_MOSS, ConfigCommon.generateSurfaceMoss));
        helper3.addChild(createBooleanCycleButton(CONFIG_GENERATE_THIN_ICE_PATCHES, TOOLTIP_GENERATE_THIN_ICE_PATCHES, ConfigCommon.generateThinIcePatches));
        helper3.addChild(new ModConfigSliderButton(0, 0, Button.DEFAULT_WIDTH * 2 + Button.DEFAULT_SPACING, Button.DEFAULT_HEIGHT, CONFIG_PRICKLY_PEAR_GROWTH_CHANCE, ConfigCommon.getPricklyPearGrowthChance(), ConfigCommon.pricklyPearGrowthChance, TOOLTIP_PRICKLY_PEAR_GROWTH_CHANCE), 2);
        category3.addChild(gridLayout3);
        
        // Miscellaneous
        LinearLayout category4 = contents.addChild(LinearLayout.vertical()).spacing(8);
        category4.addChild(new StringWidget(CATEGORY_MISC, this.font), LayoutSettings::alignHorizontallyCenter);
        GridLayout gridLayout4 = new GridLayout();
        gridLayout4.defaultCellSetting().paddingHorizontal(4).paddingBottom(4).alignHorizontallyCenter();
        GridLayout.RowHelper helper4 = gridLayout4.createRowHelper(2);
        helper4.addChild(createBooleanCycleButton(CONFIG_USE_VANILLA_CREATIVE_TABS, TOOLTIP_USE_VANILLA_CREATIVE_TABS, ConfigCommon.useVanillaTabs));
        category4.addChild(gridLayout4);
        
        scrollable = this.layout.addToContents(new ScrollableLayout(this.minecraft, contents, this.layout.getContentHeight() + 20));
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, _ -> this.onClose()).width(200).build());
        this.layout.visitWidgets(widget -> this.addRenderableWidget(widget));
        this.repositionElements();
    }
    
    @Override
    protected void repositionElements() {
        this.layout.arrangeElements();
        if (this.scrollable != null) {
            this.scrollable.setMaxHeight(this.layout.getContentHeight());
        }
        this.layout.arrangeElements();
    }
    
    @Override
    public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.HEADER_SEPARATOR, 0, this.layout.getHeaderHeight() - 2, 0.0F, 0.0F, this.width, 2, 32, 2);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.FOOTER_SEPARATOR, 0, this.height - this.layout.getFooterHeight(), 0.0F, 0.0F, this.width, 2, 32, 2);
    }
    
    @Override
    protected void extractMenuBackground(final GuiGraphicsExtractor graphics) {
        this.extractMenuBackground(graphics, 0, 0, this.width, this.height);
        graphics.blit(RenderPipelines.GUI_TEXTURED, OptionsScreen.MENU_BACKGROUND, 0, this.layout.getHeaderHeight(), 0.0F, 0.0F, this.width, this.layout.getContentHeight(), 16, 16);
    }
    
    @Override
    public void onClose() {
        ConfigCommon.saveConfigs();
        if (this.minecraft != null && this.parent != null) {
            this.minecraft.setScreenAndShow(this.parent);
        }
        else {
            super.onClose();
        }
    }
    
    private CycleButton<Boolean> createBooleanCycleButton(Component label, Component tooltip, AtomicBoolean configValue) {
        return CycleButton.onOffBuilder(configValue.get()).withTooltip(value -> {
            Component state = value ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
            Component fullTooltip = Component.empty().append(tooltip).append(CommonComponents.NEW_LINE).append(Component.literal("▶ ")).append(state.copy().withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED));
            return Tooltip.create(fullTooltip);
        }).create(0, 0, Button.DEFAULT_WIDTH, Button.DEFAULT_HEIGHT, label, (_, newValue) -> { configValue.set(newValue); } );
    }
}
