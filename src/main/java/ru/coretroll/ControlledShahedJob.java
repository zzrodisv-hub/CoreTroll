package ru.coretroll;

import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;

/** Шахед, которым управляет оператор (взглядом). Shift - подрыв. */
public final class ControlledShahedJob extends Job {
    private final Player pilot;
    private final Location origin;
    private final World world;
    private final Location pos;
    private final ArmorStand seat;
    private final Model model;
    private Vector dir;
    private double speed = 0.4;
    private int life;
    private boolean done;

    public ControlledShahedJob(CoreTrollPlugin plugin, Player pilot, Location start) {
        super(plugin);
        this.pilot = pilot;
        this.origin = pilot.getLocation().clone();
        this.world = start.getWorld();
        this.pos = start.clone();
        this.dir = start.getDirection().normalize();
        pilot.teleport(start);
        this.model = Models.shahed(start);
        this.seat = Util.seat(start);
        this.seat.addPassenger(pilot);
        render();
    }

    private void render() {
        Location b = pos.clone();
        b.setYaw(Util.yawOf(dir));
        b.setPitch(Util.pitchOf(dir));
        model.update(b);
        seat.teleport(pos, PlayerTeleportEvent.TeleportCause.PLUGIN, TeleportFlag.EntityState.RETAIN_PASSENGERS);
    }

    private void detonate() {
        if (done) return;
        done = true;
        returnPilot();
        Strikes.boom(plugin, pos.clone(), (float) plugin.getConfig().getDouble("settings.shahed-power", 4.0));
    }

    private void returnPilot() {
        if (pilot.isOnline()) {
            seat.eject();
            pilot.teleport(origin);
        }
    }

    @Override
    protected boolean step() {
        if (done) return true;
        if (!pilot.isOnline() || pilot.isDead()) {
            done = true;
            return true;
        }
        life++;
        if (!seat.isValid() || seat.getPassengers().isEmpty() || life > 2400) {
            detonate();
            return true;
        }

        dir = pilot.getLocation().getDirection().normalize();
        speed = Math.min(1.1, speed + 0.02);

        double remaining = speed;
        while (remaining > 0) {
            double s = Math.min(0.5, remaining);
            remaining -= s;
            pos.add(dir.getX() * s, dir.getY() * s, dir.getZ() * s);
            if (pos.getY() < world.getMinHeight()
                    || (world.isChunkLoaded(pos.getBlockX() >> 4, pos.getBlockZ() >> 4) && !pos.getBlock().isPassable())) {
                detonate();
                return true;
            }
        }
        render();

        Location tail = pos.clone().subtract(dir.clone().multiply(1.5));
        Util.fx(world, Particle.SMOKE, tail.getX(), tail.getY(), tail.getZ(), 1, 0.02, 0.02, 0.02, 0);
        if (life % 10 == 1) world.playSound(pos, Sound.ENTITY_BEE_LOOP_AGGRESSIVE, 4.0f, 0.5f);
        pilot.sendActionBar(Text.raw("&cШахед &8| &f" + (int) (speed * 72) + " км/ч &8| &eShift - подрыв"));
        return false;
    }

    @Override
    protected void cleanup() {
        if (!done) {
            done = true;
            returnPilot();
        }
        if (seat.isValid()) seat.remove();
        model.remove();
    }
}
