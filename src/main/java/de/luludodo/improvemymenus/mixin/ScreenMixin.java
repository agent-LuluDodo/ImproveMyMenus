package de.luludodo.improvemymenus.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.InputConstants;
import de.luludodo.improvemymenus.config.Config;
import de.luludodo.improvemymenus.mixinInterface.AbstractScrollAreaWithPageScrolling;
import de.luludodo.improvemymenus.mixinInterface.ScreenWithParent;
import de.luludodo.improvemymenus.util.Globals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.client.input.KeyEvent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Screen.class)
public abstract class ScreenMixin implements ScreenWithParent {
    @Shadow
    @Final
    protected Minecraft minecraft;

    @Shadow
    @Final
    private List<GuiEventListener> children;
    @Unique
    private Screen improvemymenus$parent = null;

    @Inject(
            method = "extractBlurredBackground",
            at = @At("HEAD"),
            cancellable = true
    )
    private void improvemymenus$unblur(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (Config.Other.UNBLUR_VIDEO_SETTINGS && minecraft.level != null && (Object) this instanceof VideoSettingsScreen) {
            if (Globals.MENU_BACKGROUND_BLUR_SLIDER_HIGHLIGHTED) {
                Globals.MENU_BACKGROUND_BLUR_SLIDER_HIGHLIGHTED = false;
            } else {
                ci.cancel();
            }
        }
    }

    @Override
    public void improvemymenus$setParent(Screen parent) {
        this.improvemymenus$parent = parent;
    }

    @Override
    public Screen improvemymenus$getParent() {
        return improvemymenus$parent;
    }

    @ModifyArg(
            method = "onClose",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"
            )
    )
    private Screen improvemymenus$parent(@Nullable Screen screen) {
        if (improvemymenus$parent != null)
            return improvemymenus$parent;
        return screen;
    }

    @ModifyExpressionValue(
            method = "keyPressed",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/events/AbstractContainerEventHandler;keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"
            )
    )
    private boolean improvemymenus$pageScroll(boolean original, KeyEvent event) {
        if (!Config.List.SUPPORT_PAGE_KEYS || original) return original;

        return switch (event.key()) {
            case InputConstants.KEY_PAGEUP -> improvemymenus$scrollPage(-1);
            case InputConstants.KEY_PAGEDOWN -> improvemymenus$scrollPage(1);
            default -> false;
        };
    }

    @Unique
    private boolean improvemymenus$scrollPage(int down) {
        AbstractScrollAreaWithPageScrolling found = null;
        for (GuiEventListener child : children) {
            if (child instanceof AbstractScrollAreaWithPageScrolling scrollable) {
                if (found != null) return false;
                found = scrollable;
            }
        }
        if (found == null) return false;
        found.improvemymenus$scrollPage(down);
        return true;
    }
}
