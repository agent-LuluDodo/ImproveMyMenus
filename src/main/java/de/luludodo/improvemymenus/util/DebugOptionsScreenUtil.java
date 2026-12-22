package de.luludodo.improvemymenus.util;

import de.luludodo.improvemymenus.config.Config;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class DebugOptionsScreenUtil {

    public static String getTranslationKey(ResourceKey<DebugScreenEntry> identifier) {
        StringBuilder builder = new StringBuilder("improvemymenus.");

        String namespace = identifier.identifier().getNamespace();
        if (!Identifier.DEFAULT_NAMESPACE.equals(namespace)) {
            builder.append(namespace).append(".");
        }

        builder.append("debug.options.").append(identifier.identifier().getPath());

        return builder.toString();
    }

    public static int leftAdjustment() {
        if (Config.Other.IMPROVE_DEBUG_OPTIONS)
            return TextAdjustments.DEBUG_OPTION_ADJUSTMENT.left();
        return 0;
    }

    public static int centerAdjustment() {
        if (Config.Other.IMPROVE_DEBUG_OPTIONS)
            return TextAdjustments.DEBUG_OPTION_ADJUSTMENT.center();
        return 0;
    }

    public static int rightAdjustment() {
        if (Config.Other.IMPROVE_DEBUG_OPTIONS)
            return TextAdjustments.DEBUG_OPTION_ADJUSTMENT.right();
        return 0;
    }
}
