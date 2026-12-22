package de.luludodo.improvemymenus.mixinInterface;

import net.minecraft.client.gui.components.AbstractButton;

public interface AbstractWidgetWithType {
    static void setType(AbstractButton button, Type type) {
        ((AbstractWidgetWithType) button).improvemymenus$setType(type);
    }

    static Type getType(AbstractButton button) {
        return ((AbstractWidgetWithType) button).improvemymenus$getType();
    }

    enum Type {
        ON_OFF,
        NORMAL,
        DEBUG_OPTION_LEFT,
        DEBUG_OPTION_CENTER,
        DEBUG_OPTION_RIGHT
    }

    void improvemymenus$setType(Type type);
    Type improvemymenus$getType();
}
