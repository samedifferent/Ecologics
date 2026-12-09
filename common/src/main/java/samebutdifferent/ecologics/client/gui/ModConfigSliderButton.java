package samebutdifferent.ecologics.client.gui;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.google.common.util.concurrent.AtomicDouble;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ModConfigSliderButton extends AbstractSliderButton 
{
    private Component baseMessage;
    private Component baseTooltip;
    private AtomicDouble config;

    public ModConfigSliderButton(int x, int y, int width, int height, Component message, double initialValue, AtomicDouble configValue, Component tooltipComponent) {
        super(x, y, width, height, message, initialValue);
        this.baseMessage = message;
        this.baseTooltip = tooltipComponent;
        this.config = configValue;
        updateMessage();
    }

    private double getSteppedValue() {
        double clamped = Math.clamp(this.value, 0.0, 1.0);
        return BigDecimal.valueOf(Math.round(clamped * 200.0) / 200.0).setScale(4, RoundingMode.HALF_UP).doubleValue();
    }
    
    private String getFormattedValue() {
        return String.valueOf((Math.floor(this.getSteppedValue() * 1000) / 10)) + "%";
    }

    private Tooltip getFullTooltip() {
        Component fullTooltip = Component.empty().append(this.baseTooltip).append(CommonComponents.NEW_LINE).append(Component.literal("▶ ")).append(Component.literal(String.valueOf(getSteppedValue())).withStyle(ChatFormatting.YELLOW));
        return Tooltip.create(fullTooltip);    
    }

    @Override
    protected void updateMessage() {
        this.setMessage(baseMessage.copy().append(": " + getFormattedValue()));
        this.setTooltip(getFullTooltip());
    }

    @Override
    protected void applyValue() {
        this.config.set(this.getSteppedValue());
    }
}