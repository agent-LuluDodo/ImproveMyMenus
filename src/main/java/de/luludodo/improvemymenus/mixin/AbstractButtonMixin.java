package de.luludodo.improvemymenus.mixin;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import de.luludodo.improvemymenus.config.Config;
import de.luludodo.improvemymenus.mixinInterface.AbstractWidgetWithType;
import de.luludodo.improvemymenus.mixinInterface.CycleButtonWithIndicators;
import de.luludodo.improvemymenus.util.IdentifierUtil;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AbstractButton.class)
public abstract class AbstractButtonMixin implements AbstractWidgetWithType {

    @Unique
    private static final Component EMPTY = Component.empty();

    @ModifyArg(
            method = "extractDefaultLabel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/AbstractButton;extractScrollingStringOverContents(Lnet/minecraft/client/gui/ActiveTextCollector;Lnet/minecraft/network/chat/Component;I)V"
            )
    )
    private Component improvemymenus$indicatorMessage(Component original) {
        if (Config.CycleButton.SWITCHES && improvemymenus$getType() == Type.ON_OFF) {
            return EMPTY;
        } else {
            return (this instanceof CycleButtonWithIndicators self && self.improvemymenus$isIndicatorHovered())
                    ? self.improvemymenus$getIndicatorMessage()
                    : original;
        }
    }

    @Unique
    private static final WidgetSprites IMPROVEMYMENUS$ON_BUTTON = new WidgetSprites(
            IdentifierUtil.id("on_off_button/button_on"),
            IdentifierUtil.id("on_off_button/button_on_disabled"),
            IdentifierUtil.id("on_off_button/button_on_highlighted")
    );

    @Unique
    private static final WidgetSprites IMPROVEMYMENUS$OFF_BUTTON = new WidgetSprites(
            IdentifierUtil.id("on_off_button/button_off"),
            IdentifierUtil.id("on_off_button/button_off_disabled"),
            IdentifierUtil.id("on_off_button/button_off_highlighted")
    );

    @Unique
    private static final WidgetSprites IMPROVEMYMENUS$DEBUG_OPTION_LEFT = new WidgetSprites(
            IdentifierUtil.id("debug_option/left"),
            IdentifierUtil.id("debug_option/left_highlighted")
    );

    @Unique
    private static final WidgetSprites IMPROVEMYMENUS$DEBUG_OPTION_LEFT_PRESSED = new WidgetSprites(
            IdentifierUtil.id("debug_option/left_pressed"),
            IdentifierUtil.id("debug_option/left_pressed_highlighted")
    );

    @Unique
    private static final WidgetSprites IMPROVEMYMENUS$DEBUG_OPTION_CENTER = new WidgetSprites(
            IdentifierUtil.id("debug_option/center"),
            IdentifierUtil.id("debug_option/center_highlighted")
    );

    @Unique
    private static final WidgetSprites IMPROVEMYMENUS$DEBUG_OPTION_CENTER_PRESSED = new WidgetSprites(
            IdentifierUtil.id("debug_option/center_pressed"),
            IdentifierUtil.id("debug_option/center_pressed_highlighted")
    );

    @Unique
    private static final WidgetSprites IMPROVEMYMENUS$DEBUG_OPTION_RIGHT = new WidgetSprites(
            IdentifierUtil.id("debug_option/right"),
            IdentifierUtil.id("debug_option/right_highlighted")
    );

    @Unique
    private static final WidgetSprites IMPROVEMYMENUS$DEBUG_OPTION_RIGHT_PRESSED = new WidgetSprites(
            IdentifierUtil.id("debug_option/right_pressed"),
            IdentifierUtil.id("debug_option/right_pressed_highlighted")
    );

    @SuppressWarnings("ConstantValue")
    @ModifyReceiver(
            method = "extractDefaultSprite",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/WidgetSprites;get(ZZ)Lnet/minecraft/resources/Identifier;"
            )
    )
    private WidgetSprites improvemymenus$modifySprite(WidgetSprites original, boolean enabled, boolean focused) {
        boolean boolValue = ((Object) this instanceof CycleButton<?> cb) && cb.getValue() instanceof Boolean bool && bool;

        if (Config.CycleButton.SWITCHES && improvemymenus$getType() == Type.ON_OFF) {
            return boolValue ? IMPROVEMYMENUS$ON_BUTTON : IMPROVEMYMENUS$OFF_BUTTON;
        }

        if (Config.Other.IMPROVE_DEBUG_OPTIONS) {
            switch (improvemymenus$getType()) {
                case DEBUG_OPTION_LEFT -> {
                    return boolValue ?
                            IMPROVEMYMENUS$DEBUG_OPTION_LEFT_PRESSED :
                            IMPROVEMYMENUS$DEBUG_OPTION_LEFT;
                }
                case DEBUG_OPTION_CENTER -> {
                    return boolValue ?
                            IMPROVEMYMENUS$DEBUG_OPTION_CENTER_PRESSED :
                            IMPROVEMYMENUS$DEBUG_OPTION_CENTER;
                }
                case DEBUG_OPTION_RIGHT -> {
                    return boolValue ?
                            IMPROVEMYMENUS$DEBUG_OPTION_RIGHT_PRESSED :
                            IMPROVEMYMENUS$DEBUG_OPTION_RIGHT;
                }
            }
        }

        return original;
    }
}