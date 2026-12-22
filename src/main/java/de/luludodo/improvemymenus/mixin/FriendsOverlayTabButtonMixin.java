package de.luludodo.improvemymenus.mixin;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import de.luludodo.improvemymenus.config.Config;
import de.luludodo.improvemymenus.mixinInterface.AbstractWidgetWithType;
import de.luludodo.improvemymenus.util.IdentifierUtil;
import de.luludodo.improvemymenus.util.SocialInteractionScreenUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.screens.friends.FriendsOverlayTabButton;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FriendsOverlayTabButton.class)
public abstract class FriendsOverlayTabButtonMixin extends TabButton implements AbstractWidgetWithType {
    @Unique
    private static final WidgetSprites IMPROVEMYMENUS$SOCIAL_INTERACTIONS_TAB = new WidgetSprites(
            IdentifierUtil.id("social_interactions/tab_selected"),
            IdentifierUtil.id("social_interactions/tab"),
            IdentifierUtil.id("social_interactions/tab_selected"),
            IdentifierUtil.id("social_interactions/tab")
    );

    private FriendsOverlayTabButtonMixin(TabManager tabManager, Tab tab, int width, int height, Component label) {
        super(tabManager, tab, width, height, label);
    }

    @ModifyReceiver(
            method = "extractWidgetRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/WidgetSprites;get(ZZ)Lnet/minecraft/resources/Identifier;"
            )
    )
    private WidgetSprites improvemymenus$modifySprite(WidgetSprites instance, boolean enabled, boolean focused) {
        return Config.Other.IMPROVE_SOCIAL_INTERACTIONS ? IMPROVEMYMENUS$SOCIAL_INTERACTIONS_TAB : instance;
    }

    @ModifyArg(
            method = "renderLabel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/ActiveTextCollector;acceptScrollingWithDefaultCenter(Lnet/minecraft/network/chat/Component;IIII)V"
            ),
            index = 0
    )
    private Component improvemymenus$selectedUnderline(Component message) {
        return Config.Other.IMPROVE_SOCIAL_INTERACTIONS && isSelected() ?
                message.copy().withStyle(ChatFormatting.UNDERLINE) : message;
    }

    @Inject(
            method = "renderFocusUnderline",
            at = @At("HEAD"),
            cancellable = true
    )
    private void improvemymenus$removeBadUnderline(GuiGraphicsExtractor graphics, Font font, int color, CallbackInfo ci) {
        if (Config.Other.IMPROVE_SOCIAL_INTERACTIONS) {
            ci.cancel();
        }
    }

    @ModifyArg(
            method = "extractWidgetRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
            ),
            index = 5
    )
    private int improvemymenus$modifyHeight(int original) {
        return Config.Other.IMPROVE_SOCIAL_INTERACTIONS ? original + 2 : original;
    }

    @ModifyArg(
            method = "extractWidgetRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
            ),
            index = 4
    )
    private int improvemymenus$modifyWidth(int original) {
        return Config.Other.IMPROVE_SOCIAL_INTERACTIONS ? original - 1 : original;
    }

    @ModifyArg(
            method = "extractWidgetRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
            ),
            index = 3
    )
    private int improvemymenus$modifyY(int original) {
        return Config.Other.IMPROVE_SOCIAL_INTERACTIONS ? original + 1 : original;
    }

    @ModifyArg(
            method = "renderLabel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/ActiveTextCollector;acceptScrollingWithDefaultCenter(Lnet/minecraft/network/chat/Component;IIII)V"
            ),
            index = 3
    )
    private int improvemymenus$modifyLabelTop(int original) {
        return Config.Other.IMPROVE_SOCIAL_INTERACTIONS ?
                original + SocialInteractionScreenUtil.downAdjustment() : original;
    }

    @ModifyArg(
            method = "renderLabel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/ActiveTextCollector;acceptScrollingWithDefaultCenter(Lnet/minecraft/network/chat/Component;IIII)V"
            ),
            index = 4
    )
    private int improvemymenus$modifyLabelBottom(int original) {
        return Config.Other.IMPROVE_SOCIAL_INTERACTIONS ?
                original + SocialInteractionScreenUtil.downAdjustment() : original;
    }
}
