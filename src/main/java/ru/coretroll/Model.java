package ru.coretroll;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Модель из BlockDisplay. Координаты частей локальные:
 * x - вправо, y - вверх, z - вперёд (центр детали).
 */
public final class Model {
    private static final class Part {
        final Display d;
        final double x, y, z;

        Part(Display d, double x, double y, double z) {
            this.d = d;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private final World world;
    private final Location origin;
    private final List<Part> parts = new ArrayList<>();

    public Model(Location origin) {
        this.world = origin.getWorld();
        this.origin = origin.clone();
    }

    public Model block(Material m, double x, double y, double z, float sx, float sy, float sz) {
        BlockDisplay d = world.spawn(origin, BlockDisplay.class, e -> {
            e.setBlock(m.createBlockData());
            e.setTransformation(new Transformation(
                    new Vector3f(-sx / 2f, -sy / 2f, -sz / 2f),
                    new AxisAngle4f(),
                    new Vector3f(sx, sy, sz),
                    new AxisAngle4f()));
            e.setTeleportDuration(1);
            e.setViewRange(2.5f);
            e.setPersistent(false);
        });
        parts.add(new Part(d, x, y, z));
        return this;
    }

    public Model text(String text, double x, double y, double z) {
        TextDisplay d = world.spawn(origin, TextDisplay.class, e -> {
            e.text(Text.raw(text));
            e.setBillboard(Display.Billboard.CENTER);
            e.setTeleportDuration(1);
            e.setViewRange(2.0f);
            e.setPersistent(false);
        });
        parts.add(new Part(d, x, y, z));
        return this;
    }

    /** Переместить/повернуть всю модель. Берёт yaw и pitch из base. */
    public void update(Location base) {
        for (Part p : parts) {
            Location l = local(base, p.x, p.y, p.z);
            l.setYaw(base.getYaw());
            l.setPitch(base.getPitch());
            p.d.teleport(l);
        }
    }

    public void remove() {
        for (Part p : parts) {
            if (p.d.isValid()) p.d.remove();
        }
        parts.clear();
    }

    /** Точка в локальной системе координат base (x вправо, y вверх, z вперёд). */
    public static Location local(Location base, double x, double y, double z) {
        double yaw = Math.toRadians(base.getYaw());
        double pit = Math.toRadians(base.getPitch());
        Vector f = new Vector(-Math.sin(yaw) * Math.cos(pit), -Math.sin(pit), Math.cos(yaw) * Math.cos(pit));
        Vector r = new Vector(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vector u = r.clone().crossProduct(f);
        return base.clone().add(
                r.getX() * x + u.getX() * y + f.getX() * z,
                r.getY() * x + u.getY() * y + f.getY() * z,
                r.getZ() * x + u.getZ() * y + f.getZ() * z);
    }
}
