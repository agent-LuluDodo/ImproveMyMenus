package de.luludodo.improvemymenus.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.luludodo.improvemymenus.config.Config;
import de.luludodo.improvemymenus.util.CycleButtonUtil;
import de.luludodo.improvemymenus.mixinInterface.CycleButtonWithDropdown;
import de.luludodo.improvemymenus.mixinInterface.CycleButtonWithIndicators;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractCycleButton;
import net.minecraft.client.input.InputWithModifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractCycleButton.class)
public abstract class AbstractCycleButtonMixin {

    @Shadow
    protected abstract void cycleValue(int delta);

    @Shadow
    protected int index;

    @Inject(
            method = "onPress",
            at = @At(
                    value = "HEAD"
            ),
            cancellable = true
    )
    private void improvemymenus$onIndicatorPress(InputWithModifiers input, CallbackInfo ci) {
        if (this instanceof CycleButtonWithIndicators indicators && this instanceof CycleButtonWithDropdown dropdown) {
            if (indicators.improvemymenus$isIndicatorHovered() && Config.CycleButton.INDICATOR.matches(input)) {
                cycleValue(indicators.improvemymenus$hoveredIndex() - index);
                ci.cancel();
            } else if (Config.CycleButton.DROPDOWN.matches(input)) {
                dropdown.improvemymenus$openDropdown();
                ci.cancel();
            }
        }
    }

    @ModifyExpressionValue(
            method = "onPress",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/input/InputWithModifiers;hasShiftDown()Z"
            )
    )
    private boolean improvemymenus$inputModifier(boolean original, InputWithModifiers input) {
        return Config.CycleButton.PREVIOUS.getModifier() == Config.Modifier.SHIFT ? original : Config.CycleButton.PREVIOUS.matches(input);
    }

    @Inject(
            method = "mouseScrolled",
            at = @At("HEAD"),
            cancellable = true
    )
    private void improvemymenus$scroll(double x, double y, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
        if (!Config.CycleButton.SCROLL) cir.setReturnValue(false);
    }

    @ModifyReturnValue(
            method = "lambda$static$0",
            at = @At("RETURN")
    )
    private static boolean improvemymenus$alternativeList(boolean original) {
        return switch (Config.CycleButton.SHOW_ALTERNATIVES) {
            case NEVER -> false;
            case ALT -> original;
            case SHIFT -> Minecraft.getInstance().hasShiftDown();
            case CONTROL -> Minecraft.getInstance().hasControlDown();
            case ALWAYS -> true;
        };
    }

    @ModifyExpressionValue(
            method = "createFullName",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private <R> R improvemymenus$randomColor$2(R original) {
        return CycleButtonUtil.color(original);
    }
}
