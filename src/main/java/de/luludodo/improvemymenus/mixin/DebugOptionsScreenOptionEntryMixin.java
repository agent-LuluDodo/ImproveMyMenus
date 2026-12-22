package de.luludodo.improvemymenus.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import de.luludodo.improvemymenus.config.Config;
import de.luludodo.improvemymenus.mixinInterface.AbstractWidgetWithType;
import de.luludodo.improvemymenus.util.DebugOptionsScreenUtil;
import de.luludodo.improvemymenus.util.IdentifierUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(targets = "net.minecraft.client.gui.screens.debug.DebugOptionsScreen$OptionEntry")
public abstract class DebugOptionsScreenOptionEntryMixin {
    @Shadow
    @Final
    private CycleButton<Boolean> always;

    @Shadow
    @Final
    private CycleButton<Boolean> overlay;

    @Shadow
    @Final
    private CycleButton<Boolean> never;

    @Shadow
    @Final
    private boolean isAllowed;

    @Unique
    private Component improvemymenus$name;

    @Unique
    private List<Component> improvemymenus$tooltip;

    @Inject(
            method = "<init>",
            at = @At("RETURN")
    )
    private void improvemymenus$noIndicators(DebugOptionsScreen key, ResourceKey<DebugScreenEntry> entry, CallbackInfo ci, @Local(name = "name") String name) {
        AbstractWidgetWithType.setType(this.always, AbstractWidgetWithType.Type.DEBUG_OPTION_RIGHT);
        AbstractWidgetWithType.setType(this.overlay, AbstractWidgetWithType.Type.DEBUG_OPTION_CENTER);
        AbstractWidgetWithType.setType(this.never, AbstractWidgetWithType.Type.DEBUG_OPTION_LEFT);

        if (!Config.Other.IMPROVE_DEBUG_OPTIONS) return;

        String translationKey = DebugOptionsScreenUtil.getTranslationKey(entry);
        MutableComponent newName = Component.translatableWithFallback(translationKey, name);

        if (!this.isAllowed) newName.withStyle(ChatFormatting.ITALIC);

        improvemymenus$name = newName;

        List<Component> newTooltip = new ArrayList<>();
        newTooltip.add(Component.literal(name).withStyle(ChatFormatting.YELLOW));

        String tooltipTranslationKey = translationKey + ".tooltip";
        if (Language.getInstance().has(tooltipTranslationKey))
            newTooltip.add(Component.translatable(tooltipTranslationKey).withStyle(ChatFormatting.WHITE));

        java.util.Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> defaults = DebugScreenEntries.PROFILES.get(DebugScreenProfile.DEFAULT);
        DebugScreenEntryStatus defaultValue = defaults.getOrDefault(entry, DebugScreenEntryStatus.NEVER);
        newTooltip.add(Component.translatable("improvemymenus.debug.options.tooltip.default", (switch (defaultValue) {
            case ALWAYS_ON -> DebugOptionsScreen.ENABLED_TEXT;
            case IN_OVERLAY -> DebugOptionsScreen.IN_OVERLAY_TEXT;
            case NEVER -> DebugOptionsScreen.DISABLED_TEXT;
        }).copy().withStyle(ChatFormatting.GRAY)).withStyle(ChatFormatting.GRAY));

        improvemymenus$tooltip = newTooltip;
    }

    @ModifyArg(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/CycleButton;booleanBuilder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/Component;Z)Lnet/minecraft/client/gui/components/CycleButton$Builder;"
            ),
            index = 0
    )
    private Component improvemymenus$buttonText(Component trueText) {
        if (Config.Other.IMPROVE_DEBUG_OPTIONS)
            return trueText.copy().withColor(0xFFFFFFFF);
        return trueText;
    }

    @Inject(
            method = "extractContent",
            at = @At("HEAD")
    )
    private void improvemymenus$tooltip(GuiGraphicsExtractor graphics, boolean hovered, CallbackInfo ci) {
        if (hovered && Config.Other.IMPROVE_DEBUG_OPTIONS) graphics.setComponentTooltipForNextFrame(
                Minecraft.getInstance().font,
                improvemymenus$tooltip,
                graphics.mouseX(), graphics.mouseY()
        );
    }

    @ModifyArg(
            method = "extractContent",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V"
            ),
            index = 1
    )
    private String improvemymenus$name(@Nullable String str) {
        if (Config.Other.IMPROVE_DEBUG_OPTIONS) {
            return improvemymenus$name.getString();
        }
        return str;
    }

    @Unique private static final Identifier IMPROVEMYMENUS$BORDER =
            IdentifierUtil.id("debug_option/border");
    @Unique private static final Identifier IMPROVEMYMENUS$BORDER_PRESSED =
            IdentifierUtil.id("debug_option/border_pressed");
    @Unique private static final Identifier IMPROVEMYMENUS$BORDER_HIGHLIGHTED =
            IdentifierUtil.id("debug_option/border_highlighted");
    @Unique private static final Identifier IMPROVEMYMENUS$BORDER_PRESSED_HIGHLIGHTED =
            IdentifierUtil.id("debug_option/border_pressed_highlighted");

    @Inject(
            method = "extractContent",
            at = @At("TAIL")
    )
    private void improvemymenus$extractBorder(GuiGraphicsExtractor graphics, boolean hovered, CallbackInfo ci) {
        if (Config.Other.IMPROVE_DEBUG_OPTIONS) {
            boolean leftBorderHighlighted = this.never.isHighlighted() || this.overlay.isHighlighted();
            boolean leftBorderPressed = this.never.getValue() || this.overlay.getValue();
            graphics.blitSprite(
                    GuiPipeline.TEXTURED,
                    leftBorderPressed ?
                            leftBorderHighlighted ? IMPROVEMYMENUS$BORDER_PRESSED_HIGHLIGHTED : IMPROVEMYMENUS$BORDER_PRESSED :
                            leftBorderHighlighted ? IMPROVEMYMENUS$BORDER_HIGHLIGHTED : IMPROVEMYMENUS$BORDER,
                    this.overlay.getX(),
                    this.overlay.getY(),
                    1,
                    this.overlay.getHeight()
            );

            boolean rightBorderHighlighted = this.overlay.isHighlighted() || this.always.isHighlighted();
            boolean rightBorderPressed = this.overlay.getValue() || this.always.getValue();
            graphics.blitSprite(
                    GuiPipeline.TEXTURED,
                    rightBorderPressed ?
                            rightBorderHighlighted ? IMPROVEMYMENUS$BORDER_PRESSED_HIGHLIGHTED : IMPROVEMYMENUS$BORDER_PRESSED :
                            rightBorderHighlighted ? IMPROVEMYMENUS$BORDER_HIGHLIGHTED : IMPROVEMYMENUS$BORDER,
                    this.overlay.getX() + this.overlay.getWidth() - 1,
                    this.overlay.getY(),
                    1,
                    this.overlay.getHeight()
            );
        }
    }
}
