package de.luludodo.improvemymenus.util;

import de.luludodo.improvemymenus.config.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

public class CycleButtonUtil {
    public static <R> R color(R original) {
        if (!Config.CycleButton.RANDOM_COLORS || (Config.CycleButton.ON_OFF_COLORS && (original == CommonComponents.OPTION_ON || original == CommonComponents.OPTION_OFF))) {
            return original;
        } else if (original instanceof Component component) {
            int id;
            if (component.getContents() instanceof TranslatableContents translation) {
                id = translation.getKey().hashCode() * 17;
            } else {
                id = component.hashCode() * 17;
            }
            if (id < 0) id = -id;
            ChatFormatting color = switch(id % 8) {
                case 0 -> ChatFormatting.DARK_BLUE;
                case 1 -> ChatFormatting.DARK_AQUA;
                case 2 -> ChatFormatting.DARK_PURPLE;
                case 3 -> ChatFormatting.GOLD;
                case 4 -> ChatFormatting.BLUE;
                case 5 -> ChatFormatting.AQUA;
                case 6 -> ChatFormatting.LIGHT_PURPLE;
                case 7 -> ChatFormatting.YELLOW;
                // This should never happen, but it doesn't warrant a crash
                default -> ChatFormatting.WHITE;
            };
            //noinspection unchecked
            return (R) component.copy().withStyle(color);
        }
        return original;
    }
}
