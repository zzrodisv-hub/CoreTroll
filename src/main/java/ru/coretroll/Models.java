package ru.coretroll;

import org.bukkit.Location;
import org.bukkit.Material;

/** Все 3D-модели плагина. Начало координат - земля под центром, z - вперёд. */
public final class Models {
    private Models() {}

    private static void wheels(Model m, double x, double zFront, double zBack, float w, float d) {
        m.block(Material.BLACK_CONCRETE, x, d / 2f, zFront, w, d, d);
        m.block(Material.BLACK_CONCRETE, -x, d / 2f, zFront, w, d, d);
        m.block(Material.BLACK_CONCRETE, x, d / 2f, zBack, w, d, d);
        m.block(Material.BLACK_CONCRETE, -x, d / 2f, zBack, w, d, d);
    }

    public static Model body(VehicleType t, Location o) {
        Model m = new Model(o);
        switch (t) {
            case CAR -> {
                m.block(Material.RED_CONCRETE, 0, 0.55, 0, 1.7f, 0.5f, 3.6f);
                m.block(Material.LIGHT_BLUE_STAINED_GLASS, 0, 1.05, -0.2, 1.5f, 0.5f, 1.7f);
                m.block(Material.RED_CONCRETE, 0, 1.33, -0.2, 1.6f, 0.08f, 1.8f);
                wheels(m, 0.9, 1.1, -1.1, 0.3f, 0.6f);
                m.block(Material.YELLOW_CONCRETE, 0.55, 0.65, 1.82, 0.35f, 0.2f, 0.06f);
                m.block(Material.YELLOW_CONCRETE, -0.55, 0.65, 1.82, 0.35f, 0.2f, 0.06f);
                m.block(Material.REDSTONE_BLOCK, 0.55, 0.65, -1.82, 0.35f, 0.2f, 0.06f);
                m.block(Material.REDSTONE_BLOCK, -0.55, 0.65, -1.82, 0.35f, 0.2f, 0.06f);
            }
            case SPORT -> {
                m.block(Material.YELLOW_CONCRETE, 0, 0.4, 0, 1.8f, 0.4f, 4.0f);
                m.block(Material.BLACK_STAINED_GLASS, 0, 0.78, -0.3, 1.4f, 0.36f, 1.5f);
                m.block(Material.YELLOW_CONCRETE, 0, 0.98, -0.3, 1.4f, 0.06f, 1.4f);
                m.block(Material.BLACK_CONCRETE, 0, 0.85, -1.9, 1.8f, 0.07f, 0.4f);
                m.block(Material.BLACK_CONCRETE, 0.8, 0.65, -1.9, 0.07f, 0.4f, 0.3f);
                m.block(Material.BLACK_CONCRETE, -0.8, 0.65, -1.9, 0.07f, 0.4f, 0.3f);
                wheels(m, 0.95, 1.3, -1.3, 0.35f, 0.6f);
                m.block(Material.WHITE_CONCRETE, 0, 0.62, 0.2, 0.3f, 0.01f, 3.2f);
            }
            case TRUCK -> {
                m.block(Material.BLACK_CONCRETE, 0, 0.5, 0, 2.0f, 0.3f, 6.6f);
                m.block(Material.BLUE_CONCRETE, 0, 1.55, 2.2, 2.1f, 1.8f, 1.6f);
                m.block(Material.LIGHT_BLUE_STAINED_GLASS, 0, 1.95, 3.02, 1.8f, 0.7f, 0.05f);
                m.block(Material.LIGHT_GRAY_CONCRETE, 0, 1.75, -1.1, 2.3f, 2.2f, 4.3f);
                wheels(m, 1.1, 2.3, -2.3, 0.4f, 0.9f);
                m.block(Material.BLACK_CONCRETE, 1.1, 0.45, 0.2, 0.4f, 0.9f, 0.9f);
                m.block(Material.BLACK_CONCRETE, -1.1, 0.45, 0.2, 0.4f, 0.9f, 0.9f);
            }
            case BUS -> {
                m.block(Material.YELLOW_CONCRETE, 0, 1.3, 0, 2.3f, 2.0f, 7.0f);
                m.block(Material.LIGHT_BLUE_STAINED_GLASS, 0, 1.75, 0, 2.34f, 0.7f, 6.4f);
                m.block(Material.BLACK_CONCRETE, 0, 0.3, 0, 2.2f, 0.3f, 7.0f);
                m.block(Material.LIGHT_BLUE_STAINED_GLASS, 0, 1.6, 3.52, 2.0f, 0.9f, 0.05f);
                wheels(m, 1.15, 2.2, -2.2, 0.4f, 0.9f);
                m.text("&e&lАВТОБУС", 0, 3.0, 0);
            }
            case MOTO -> {
                m.block(Material.BLACK_CONCRETE, 0, 0.55, 0, 0.3f, 0.35f, 1.4f);
                m.block(Material.RED_CONCRETE, 0, 0.85, 0.3, 0.4f, 0.3f, 0.6f);
                m.block(Material.BLACK_CONCRETE, 0, 0.35, 0.85, 0.2f, 0.7f, 0.7f);
                m.block(Material.BLACK_CONCRETE, 0, 0.35, -0.85, 0.25f, 0.7f, 0.7f);
                m.block(Material.IRON_BLOCK, 0, 1.1, 0.7, 0.9f, 0.08f, 0.08f);
                m.block(Material.BROWN_CONCRETE, 0, 0.85, -0.3, 0.35f, 0.12f, 0.7f);
                m.block(Material.YELLOW_CONCRETE, 0, 0.9, 0.95, 0.2f, 0.2f, 0.1f);
            }
            case TANK -> {
                m.block(Material.BLACK_CONCRETE, 1.3, 0.45, 0, 0.8f, 0.9f, 4.6f);
                m.block(Material.BLACK_CONCRETE, -1.3, 0.45, 0, 0.8f, 0.9f, 4.6f);
                m.block(Material.GREEN_TERRACOTTA, 0, 0.95, 0, 2.2f, 0.7f, 4.2f);
                m.block(Material.GREEN_TERRACOTTA, 0, 0.8, 2.3, 2.0f, 0.5f, 0.6f);
            }
            case HELI -> {
                m.block(Material.RED_CONCRETE, 0, 1.2, 0, 1.4f, 1.2f, 2.8f);
                m.block(Material.LIGHT_BLUE_STAINED_GLASS, 0, 1.3, 1.1, 1.3f, 0.9f, 0.9f);
                m.block(Material.RED_CONCRETE, 0, 1.45, -2.4, 0.3f, 0.35f, 2.6f);
                m.block(Material.WHITE_CONCRETE, 0, 1.9, -3.6, 0.1f, 0.9f, 0.6f);
                m.block(Material.IRON_BLOCK, 0, 1.95, 0, 0.2f, 0.4f, 0.2f);
                m.block(Material.BLACK_CONCRETE, 0.8, 0.12, 0, 0.12f, 0.12f, 3.0f);
                m.block(Material.BLACK_CONCRETE, -0.8, 0.12, 0, 0.12f, 0.12f, 3.0f);
                m.block(Material.BLACK_CONCRETE, 0.8, 0.5, 0.7, 0.1f, 0.8f, 0.1f);
                m.block(Material.BLACK_CONCRETE, -0.8, 0.5, 0.7, 0.1f, 0.8f, 0.1f);
                m.block(Material.BLACK_CONCRETE, 0.8, 0.5, -0.7, 0.1f, 0.8f, 0.1f);
                m.block(Material.BLACK_CONCRETE, -0.8, 0.5, -0.7, 0.1f, 0.8f, 0.1f);
            }
        }
        return m;
    }

    /** Вращающаяся часть: башня танка или винт вертолёта (иначе null). */
    public static Model extra(VehicleType t, Location o) {
        if (t == VehicleType.TANK) {
            Model m = new Model(o);
            m.block(Material.GREEN_TERRACOTTA, 0, 0, 0, 1.6f, 0.6f, 1.8f);
            m.block(Material.GRAY_CONCRETE, 0, 0.05, 1.9, 0.25f, 0.25f, 2.4f);
            return m;
        }
        if (t == VehicleType.HELI) {
            Model m = new Model(o);
            m.block(Material.BLACK_CONCRETE, 0, 0, 0, 0.25f, 0.05f, 7.0f);
            m.block(Material.BLACK_CONCRETE, 0, 0, 0, 7.0f, 0.05f, 0.25f);
            return m;
        }
        return null;
    }

    public static Model shahed(Location o) {
        Model m = new Model(o);
        m.block(Material.WHITE_CONCRETE, 0, 0, 0, 0.35f, 0.35f, 2.6f);
        m.block(Material.ORANGE_CONCRETE, 0, 0, 1.4, 0.25f, 0.25f, 0.4f);
        m.block(Material.LIGHT_GRAY_CONCRETE, 0, 0, -0.55, 3.2f, 0.06f, 0.7f);
        m.block(Material.LIGHT_GRAY_CONCRETE, 0, 0, 0.0, 1.8f, 0.06f, 0.7f);
        m.block(Material.LIGHT_GRAY_CONCRETE, 0, 0, 0.55, 0.8f, 0.06f, 0.6f);
        m.block(Material.WHITE_CONCRETE, 1.55, 0.2, -0.55, 0.06f, 0.4f, 0.5f);
        m.block(Material.WHITE_CONCRETE, -1.55, 0.2, -0.55, 0.06f, 0.4f, 0.5f);
        m.block(Material.BLACK_CONCRETE, 0, 0, -1.4, 0.2f, 0.2f, 0.3f);
        m.block(Material.BLACK_CONCRETE, 0, 0, -1.6, 0.7f, 0.06f, 0.06f);
        return m;
    }

    public static Model rocket(Location o) {
        Model m = new Model(o);
        m.block(Material.WHITE_CONCRETE, 0, 0, 0, 0.35f, 0.35f, 1.6f);
        m.block(Material.RED_CONCRETE, 0, 0, 1.0, 0.25f, 0.25f, 0.4f);
        m.block(Material.BLACK_CONCRETE, 0, 0, -0.7, 0.9f, 0.05f, 0.4f);
        m.block(Material.BLACK_CONCRETE, 0, 0, -0.7, 0.05f, 0.9f, 0.4f);
        return m;
    }

    public static Model shell(Location o) {
        Model m = new Model(o);
        m.block(Material.BLACK_CONCRETE, 0, 0, 0, 0.25f, 0.25f, 0.6f);
        m.block(Material.ORANGE_CONCRETE, 0, 0, 0.35, 0.18f, 0.18f, 0.15f);
        return m;
    }

    public static Model nukeBomb(Location o) {
        Model m = new Model(o);
        m.block(Material.BLACK_CONCRETE, 0, 0, 0, 1.0f, 1.0f, 2.6f);
        m.block(Material.YELLOW_CONCRETE, 0, 0, 0.3, 1.04f, 1.04f, 0.3f);
        m.block(Material.RED_CONCRETE, 0, 0, 1.5, 0.7f, 0.7f, 0.5f);
        m.block(Material.GRAY_CONCRETE, 0, 0, -1.5, 1.6f, 0.08f, 0.6f);
        m.block(Material.GRAY_CONCRETE, 0, 0, -1.5, 0.08f, 1.6f, 0.6f);
        m.text("&e&l☢", 0, 1.3, 0);
        return m;
    }

    /** Бусик: TCK - зелёный, PSYCH - белый с красной полосой. */
    public static Model van(Location o, boolean psych) {
        Model m = new Model(o);
        Material body = psych ? Material.WHITE_CONCRETE : Material.GREEN_CONCRETE;
        m.block(body, 0, 1.3, 0, 2.1f, 1.8f, 4.4f);
        m.block(body, 0, 0.85, 2.5, 2.0f, 0.9f, 0.7f);
        m.block(Material.LIGHT_BLUE_STAINED_GLASS, 0, 1.75, 1.2, 2.14f, 0.55f, 1.5f);
        m.block(Material.LIGHT_BLUE_STAINED_GLASS, 0, 1.55, 2.2, 1.8f, 0.7f, 0.05f);
        m.block(Material.BLACK_CONCRETE, 0, 0.35, 0, 2.0f, 0.3f, 5.2f);
        m.block(psych ? Material.RED_CONCRETE : Material.YELLOW_CONCRETE, 0, 1.15, 0, 2.14f, 0.25f, 4.4f);
        wheels(m, 1.05, 1.6, -1.6, 0.35f, 0.8f);
        m.block(Material.RED_CONCRETE, 0.5, 2.3, 1.2, 0.4f, 0.2f, 0.3f);
        m.block(Material.BLUE_CONCRETE, -0.5, 2.3, 1.2, 0.4f, 0.2f, 0.3f);
        m.text(psych ? "&c&l+ ПСИХБРИГАДА" : "&a&lТЦК", 0, 3.1, 0);
        return m;
    }
}
