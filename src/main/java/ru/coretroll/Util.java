package ru.coretroll;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class Util {
    private Util() {}

    /** Yaw (в градусах) для горизонтального направления. */
    public static float yawOf(Vector v) {
        return (float) Math.toDegrees(Math.atan2(-v.getX(), v.getZ()));
    }

    /** Pitch (в градусах) для направления. */
    public static float pitchOf(Vector v) {
        Vector n = v.clone().normalize();
        return (float) Math.toDegrees(-Math.asin(Math.max(-1, Math.min(1, n.getY()))));
    }

    /** Высота земли рядом с refY (ищет твёрдый блок с двумя свободными сверху). */
    public static double groundNear(World w, double x, double z, double refY) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        int top = (int) Math.floor(refY) + 3;
        int bottom = Math.max(w.getMinHeight(), (int) Math.floor(refY) - 8);
        for (int y = top; y >= bottom; y--) {
            Block b = w.getBlockAt(bx, y, bz);
            if (!b.isPassable()
                    && w.getBlockAt(bx, y + 1, bz).isPassable()
                    && w.getBlockAt(bx, y + 2, bz).isPassable()) {
                return y + 1;
            }
        }
        return refY;
    }

    /** Частицы, видимые издалека. */
    public static void fx(World w, Particle p, double x, double y, double z, int count,
                          double ox, double oy, double oz, double extra) {
        w.spawnParticle(p, x, y, z, count, ox, oy, oz, extra, null, true);
    }

    /** Невидимая маркер-стойка, на которую сажают игрока. */
    public static ArmorStand seat(Location loc) {
        return loc.getWorld().spawn(loc, ArmorStand.class, s -> {
            s.setInvisible(true);
            s.setGravity(false);
            s.setInvulnerable(true);
            s.setSilent(true);
            s.setMarker(true);
            s.setPersistent(false);
        });
    }

    public static void sayNear(Location loc, double radius, net.kyori.adventure.text.Component msg) {
        double r2 = radius * radius;
        for (Player p : loc.getWorld().getPlayers()) {
            if (p.getLocation().distanceSquared(loc) <= r2) p.sendMessage(msg);
        }
    }
}
