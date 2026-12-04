package ru.coretroll;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.List;

public final class Text {
    private static final LegacyComponentSerializer L = LegacyComponentSerializer.legacyAmpersand();

    private Text() {}

    /** Компонент без курсива (для названий предметов и лора). */
    public static Component c(String s) {
        return L.deserialize(s).decoration(TextDecoration.ITALIC, false);
    }

    public static Component raw(String s) {
        return L.deserialize(s);
    }

    public static List<Component> lore(String... lines) {
        List<Component> r = new ArrayList<>();
        for (String l : lines) r.add(c(l));
        return r;
    }
}
