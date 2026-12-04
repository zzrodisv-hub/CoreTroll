package ru.coretroll;

import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;

/** Управляемый транспорт оператора. */
public final class VehicleJob extends Job {
    private final Player p;
    private final VehicleType t;
    private final World world;
    private final Location pos;
    private final ArmorStand seat;
    private final Model body;
    private final Model extra;

    private float yaw;
    private double speed;
    private double vy;
    private float rotor;
    private long lastShot;

    // Вводы игрока (обновляются из VehicleListener)
    public boolean fwd, back, left, right, jump;

    public VehicleJob(CoreTrollPlugin plugin, Player p, VehicleType t) {
        super(plugin);
        this.p = p;
        this.t = t;
        this.world = p.getWorld();
        Location l = p.getLocation();
        this.yaw = l.getYaw();
        this.pos = l.clone();
        this.pos.setPitch(0);
        this.body = Models.body(t, pos);
        this.extra = Models.extra(t, pos);
        Location s = pos.clone().add(0, t.seatHeight, 0);
        this.seat = Util.seat(s);
        this.seat.addPassenger(p);
        render();
    }

    /** Зарегистрировать и запустить. */
    public void begin() {
        plugin.vehicles().put(p.getUniqueId(), this);
        start();
    }

    public VehicleType type() {
        return t;
    }

    private boolean clear(Location l) {
        int x = l.getBlockX(), z = l.getBlockZ(), y = l.getBlockY();
        for (int i = 0; i < t.height; i++) {
            if (!world.getBlockAt(x, y + i, z).isPassable()) return false;
        }
        return true;
    }

    private boolean isGround(Location l) {
        Block b = world.getBlockAt(l.getBlockX(), (int) Math.floor(l.getY() - 0.2), l.getBlockZ());
        return !b.isPassable() || b.isLiquid();
    }

    private void snap(Location l) {
        l.setY(Math.floor(l.getY() - 0.2) + 1);
    }

    @Override
    protected boolean step() {
        if (!p.isOnline() || p.isDead() || !seat.isValid() || seat.getPassengers().isEmpty()) return true;

        double max = t.maxSpeed;
        if (fwd && !back) speed = Math.min(max, speed + t.accel);
        else if (back && !fwd) speed = Math.max(-max * 0.4, speed - t.accel * 1.8);
        else speed *= t.fly ? 0.985 : 0.965;
        if (Math.abs(speed) < 0.004) speed = 0;

        int steer = (right ? 1 : 0) - (left ? 1 : 0);
        if (steer != 0) {
            double k = Math.max(0.4, Math.abs(speed) / max);
            yaw += (float) (steer * t.turn * k) * (speed < 0 ? -1 : 1);
        }

        double rad = Math.toRadians(yaw);
        Location next = pos.clone().add(-Math.sin(rad) * speed, 0, Math.cos(rad) * speed);
        if (!clear(next)) {
            Location up = next.clone().add(0, 1, 0);
            if (!t.fly && clear(up)) {
                next = up;
            } else {
                speed = 0;
                next = pos.clone();
            }
        }

        if (t.fly) {
            if (jump) vy = Math.min(0.3, vy + 0.03);
            else vy = Math.max(-0.22, vy - 0.02);
            Location v = next.clone().add(0, vy, 0);
            if (clear(v)) next = v;
            else vy = 0;
            if (vy < 0 && isGround(next)) {
                vy = 0;
                snap(next);
            }
        } else {
            if (isGround(next)) {
                vy = 0;
                snap(next);
            } else {
                vy = Math.max(vy - 0.08, -0.9);
                next.add(0, vy, 0);
                if (isGround(next)) {
                    vy = 0;
                    snap(next);
                }
            }
        }

        pos.setX(next.getX());
        pos.setY(next.getY());
        pos.setZ(next.getZ());
        render();

        if (t.fly && plugin.getServer().getCurrentTick() % 6 == 0) {
            world.playSound(pos, Sound.ENTITY_PHANTOM_FLAP, 1.5f, 0.5f);
        }
        int kmh = (int) Math.round(Math.abs(speed) * 72);
        p.sendActionBar(Text.raw("&e" + t.title + " &8| &f" + kmh + " км/ч"
                + (t == VehicleType.TANK ? " &8| &cЛКМ - огонь" : "")));
        return false;
    }

    private void render() {
        Location base = pos.clone();
        base.setYaw(yaw);
        base.setPitch(t.fly ? (float) (speed / t.maxSpeed * 12) : 0f);
        body.update(base);

        if (extra != null) {
            if (t == VehicleType.TANK) {
                Location tb = pos.clone().add(0, 1.55, 0);
                Location pl = p.getLocation();
                tb.setYaw(pl.getYaw());
                tb.setPitch(Math.max(-12f, Math.min(20f, pl.getPitch())));
                extra.update(tb);
            } else if (t == VehicleType.HELI) {
                rotor += 55f;
                Location rl = pos.clone().add(0, 2.3, 0);
                rl.setYaw(rotor);
                rl.setPitch(0);
                extra.update(rl);
            }
        }

        Location s = pos.clone().add(0, t.seatHeight, 0);
        s.setYaw(yaw);
        seat.teleport(s, PlayerTeleportEvent.TeleportCause.PLUGIN, TeleportFlag.EntityState.RETAIN_PASSENGERS);
    }

    /** Выстрел из танка. */
    public void shoot() {
        if (t != VehicleType.TANK) return;
        long now = System.currentTimeMillis();
        if (now - lastShot < 1000) return;
        lastShot = now;
        Vector dir = p.getLocation().getDirection().normalize();
        Location start = pos.clone().add(0, 1.65, 0).add(dir.clone().multiply(2.8));
        Strikes.shell(plugin, start, dir);
    }

    @Override
    protected void cleanup() {
        plugin.vehicles().remove(p.getUniqueId(), this);
        if (seat.isValid()) {
            seat.eject();
            seat.remove();
        }
        body.remove();
        if (extra != null) extra.remove();
    }
}
