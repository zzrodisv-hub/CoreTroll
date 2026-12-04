package ru.coretroll;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.function.Consumer;

/** Летящий объект: шахед, ракета, снаряд, бомба. */
public final class FlyingJob extends Job {
    private final World world;
    private final Model model;
    private final Location pos;
    private Vector dir;
    private final double speed;
    private final Player homing;
    private final double turn;
    private final int maxLife;
    private final boolean drone;
    private final Consumer<Location> impact;
    private int life;
    private boolean hit;

    /**
     * @param homing  цель самонаведения или null
     * @param drone   true - шахед (жужжание), false - ракета/снаряд (огонь)
     */
    public FlyingJob(CoreTrollPlugin plugin, Model model, Location start, Vector dir, double speed,
                     Player homing, double turn, int maxLife, boolean drone, Consumer<Location> impact) {
        super(plugin);
        this.world = start.getWorld();
        this.model = model;
        this.pos = start.clone();
        this.dir = dir.clone().normalize();
        this.speed = speed;
        this.homing = homing;
        this.turn = turn;
        this.maxLife = maxLife;
        this.drone = drone;
        this.impact = impact;
        render();
    }

    private void render() {
        Location b = pos.clone();
        b.setYaw(Util.yawOf(dir));
        b.setPitch(Util.pitchOf(dir));
        model.update(b);
    }

    private void boom() {
        if (hit) return;
        hit = true;
        impact.accept(pos.clone());
    }

    @Override
    protected boolean step() {
        life++;
        if (life > maxLife) {
            boom();
            return true;
        }

        if (homing != null && homing.isOnline() && homing.getWorld().equals(world)) {
            Vector to = homing.getLocation().add(0, 1, 0).toVector().subtract(pos.toVector());
            if (to.lengthSquared() < 5.0) {
                boom();
                return true;
            }
            dir = dir.multiply(1.0 - turn).add(to.normalize().multiply(turn)).normalize();
        }

        double remaining = speed;
        while (remaining > 0) {
            double s = Math.min(0.5, remaining);
            remaining -= s;
            pos.add(dir.getX() * s, dir.getY() * s, dir.getZ() * s);
            if (pos.getY() < world.getMinHeight()) {
                boom();
                return true;
            }
            if (world.isChunkLoaded(pos.getBlockX() >> 4, pos.getBlockZ() >> 4)
                    && !pos.getBlock().isPassable()) {
                boom();
                return true;
            }
        }
        render();

        Location tail = pos.clone().subtract(dir.clone().multiply(1.3));
        if (drone) {
            Util.fx(world, Particle.SMOKE, tail.getX(), tail.getY(), tail.getZ(), 1, 0.02, 0.02, 0.02, 0);
            if (life % 10 == 1) world.playSound(pos, Sound.ENTITY_BEE_LOOP_AGGRESSIVE, 4.0f, 0.5f);
        } else {
            Util.fx(world, Particle.FLAME, tail.getX(), tail.getY(), tail.getZ(), 2, 0.05, 0.05, 0.05, 0.01);
            Util.fx(world, Particle.LARGE_SMOKE, tail.getX(), tail.getY(), tail.getZ(), 1, 0.05, 0.05, 0.05, 0);
        }
        return false;
    }

    @Override
    protected void cleanup() {
        model.remove();
    }
}
