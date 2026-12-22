package de.luludodo.improvemymenus.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.luludodo.improvemymenus.config.Config;
import de.luludodo.improvemymenus.util.CycleButtonUtil;
import de.luludodo.improvemymenus.mixinInterface.*;
import de.luludodo.improvemymenus.util.DropdownOverlayScreen;
import de.luludodo.improvemymenus.util.Globals;
import de.luludodo.improvemymenus.util.IdentifierUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractCycleButton;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.network.chat.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

@Mixin(CycleButton.class)
public abstract class CycleButtonMixin<Value> extends AbstractCycleButton<Value> implements AbstractWidgetWithType, CycleButtonWithDropdown, CycleButtonWithIndicators {
    @Shadow
    @Final
    private CycleButton.SpriteSupplier<Value> spriteSupplier;
    @Unique
    private boolean improvemymenus$indicatorHovered = false;

    @Unique
    private int improvemymenus$hoveredIndex = 0;

    @Unique
    private Component improvemymenus$indicatorMessage = null;

    @Unique
    private final WidgetTooltipHolder improvemymenus$indicatorTooltip = new WidgetTooltipHolder();

    @Unique private static final Identifier IMPROVEMYMENUS$INDICATOR =
            IdentifierUtil.id("cycle_button/indicator");
    @Unique private static final Identifier IMPROVEMYMENUS$INDICATOR_UNFOCUSED =
            IdentifierUtil.id("cycle_button/indicator_unfocused");
    @Unique private static final Identifier IMPROVEMYMENUS$INDICATOR_HIGHLIGHTED =
            IdentifierUtil.id("cycle_button/indicator_highlighted");
    @Unique private static final Identifier IMPROVEMYMENUS$INDICATOR_CURRENT =
            IdentifierUtil.id("cycle_button/indicator_current");
    @Unique private static final Identifier IMPROVEMYMENUS$INDICATOR_CURRENT_UNFOCUSED =
            IdentifierUtil.id("cycle_button/indicator_current_unfocused");
    @Unique private static final Identifier IMPROVEMYMENUS$INDICATOR_CURRENT_HIGHLIGHTED =
            IdentifierUtil.id("cycle_button/indicator_current_highlighted");

    private CycleButtonMixin(int x, int y, int width, int height, Component name, int index, Value value, Supplier<Value> defaultValueSupplier, ValueListSupplier<Value> values, Function<Value, Component> valueStringifier, OnValueChange<Value> onValueChange, OptionInstance.TooltipSupplier<Value> tooltipSupplier) {
        super(x, y, width, height, name, index, value, defaultValueSupplier, values, valueStringifier, onValueChange, tooltipSupplier);
    }

    @Inject(
            method = "extractContents",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/CycleButton;extractDefaultSprite(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void improvemymenus$indicators(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (Globals.RELOAD_MESSAGES) {
            updateValue(value);
        }

        if (!improvemymenus$indicatorHovered)
            improvemymenus$hoveredIndex = -1;

        improvemymenus$indicatorHovered = false;
        if (this.improvemymenus$getType() != Type.NORMAL || !Config.CycleButton.INDICATORS) return;

        List<Value> values = this.values.getSelectedList();

        boolean reverse = values.size() == 2 && Objects.equals(values.get(0), true) && Objects.equals(values.get(1), false);

        int count = values.size();
        int index = this.index;
        int width = this.getWidth() - 2;

        int elementWidth = width / (count + 1);
        int gap = Math.ceilDiv(elementWidth, 10);
        int rightGap = gap / 2;
        int leftGap = gap - rightGap;

        int indicatorWidth = elementWidth * count;

        int x = this.getX() + 1 + width / 2 - indicatorWidth / 2;
        int y = this.getY();
        int height = this.getHeight();
        int endY = y + height;
        int startY = endY - 5;

        int spriteWidth = elementWidth - leftGap - rightGap;

        boolean highlighted = isHighlighted();

        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();

        for (int i = 0; i < count; i++) {
            int startX = x + (reverse ? count - 1 - i : i) * elementWidth;
            int endX = startX + elementWidth;

            boolean hovered = this.active &&
                    highlighted &&
                    Config.CycleButton.INDICATOR != Config.ButtonBinding.UNBOUND &&
                    graphics.containsPointInScissor(mouseX, mouseY) &&
                    mouseX >= startX && mouseY >= startY &&
                    mouseX < endX && mouseY < endY;

            graphics.blitSprite(
                    GuiPipeline.TEXTURED,
                    i == index
                            ? highlighted ? hovered ? IMPROVEMYMENUS$INDICATOR_CURRENT_HIGHLIGHTED : IMPROVEMYMENUS$INDICATOR_CURRENT : IMPROVEMYMENUS$INDICATOR_CURRENT_UNFOCUSED
                            : highlighted ? hovered ? IMPROVEMYMENUS$INDICATOR_HIGHLIGHTED         : IMPROVEMYMENUS$INDICATOR         : IMPROVEMYMENUS$INDICATOR_UNFOCUSED,
                    startX + leftGap,
                    y,
                    spriteWidth,
                    height,
                    ARGB.white(alpha)
            );

            if (hovered) {
                improvemymenus$indicatorHovered = true;
                if (improvemymenus$hoveredIndex != i) {
                    improvemymenus$hoveredIndex = i;
                    if (i == index) {
                        improvemymenus$indicatorMessage = message;
                        improvemymenus$indicatorTooltip.set(((AbstractWidgetWithTooltipGetter) this).improvemymenus$getTooltip());
                    } else {
                        Value value = values.get(i);
                        MutableComponent message = createLabelForValue(value).copy();
                        Style style = message.getStyle();
                        TextColor color = style.getColor();
                        if (color == null) {
                            improvemymenus$indicatorMessage = message.withStyle(
                                    style.withColor(TextColorWithAlpha.fromArgb(0xAAFFFFFF))
                            );
                        } else {
                            improvemymenus$indicatorMessage = message.withStyle(
                                    style.withColor(TextColorWithAlpha.withAlpha(color, 0xAA))
                            );
                        }
                        improvemymenus$indicatorTooltip.set(tooltipSupplier.apply(value));
                    }
                }
            }
        }
    }

    @Override
    public boolean improvemymenus$isIndicatorHovered() {
        return improvemymenus$indicatorHovered;
    }

    @Override
    public int improvemymenus$hoveredIndex() {
        return improvemymenus$hoveredIndex;
    }

    @Override
    public Component improvemymenus$getIndicatorMessage() {
        return improvemymenus$indicatorMessage;
    }

    @Override
    public WidgetTooltipHolder improvemymenus$getIndicatorTooltip() {
        return improvemymenus$indicatorTooltip;
    }

    @ModifyReturnValue(
            method = "onOffBuilder",
            at = @At("RETURN")
    )
    private static CycleButton.Builder<Boolean> improvemymenus$switch(CycleButton.Builder<Boolean> original) {
        CycleButtonBuilderWithType.setType(original, CycleButtonBuilderWithType.Type.ON_OFF_BUILDER);
        return original;
    }

    @ModifyExpressionValue(
            method = "createLabelForValue",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private <R> R improvemymenus$randomColor$0(R original) {
        return CycleButtonUtil.color(original);
    }

    @Inject(
            method = "<init>",
            at = @At("RETURN")
    )
    private void improvemymenus$randomColor$1(int x, int y, int width, int height, Component name, int index, Value value, Supplier<Value> defaultValueSupplier, AbstractCycleButton.ValueListSupplier<Value> values, Function<Value, Component> valueStringifier, Function<CycleButton<Value>, MutableComponent> narrationProvider, AbstractCycleButton.OnValueChange<Value> onValueChange, OptionInstance.TooltipSupplier<Value> tooltipSupplier, CycleButton.DisplayState displayState, CycleButton.SpriteSupplier<Value> spriteSupplier, CallbackInfo ci) {
        updateValue(value);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void improvemymenus$openDropdown() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() != null) {
            minecraft.gui.setScreen(new DropdownOverlayScreen<>(
                    minecraft.gui.screen(),
                    (CycleButton<Value>) (Object) this,
                    this.values,
                    this.spriteSupplier,
                    this.valueStringifier,
                    this.onValueChange
            ));
        }
    }
}
