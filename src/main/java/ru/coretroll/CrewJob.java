package ru.coretroll;

import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Husk;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

/**
 * Бусик подъезжает, выходят двое, хватают игрока, грузят в машину и увозят.
 * TCK - ТЦК (зелёный бусик), PSYCH - санитары (белый бусик).
 */
public final class CrewJob extends Job {
    public enum Kind {
        TCK("tck", "ТЦК", Color.fromRGB(0x4B5320), Material.PAPER),
        PSYCH("psych", "Санитар", Color.WHITE, Material.GLASS_BOTTLE);

        final String path;
        final String label;
        final Color color;
        final Material hand;

        Kind(String path, String label, Color color, Material hand) {
            this.path = path;
            this.label = label;
            this.color = color;
            this.hand = hand;
        }
    }

    private static final int APPROACH = 0, EXIT = 1, RUN = 2, GRAB = 3, CARRY = 4, LOAD = 5, LEAVE = 6;

    private final Player target;
    private final Kind kind;
    private final World world;
    private final Location origin;
    private final List<Husk> crew = new ArrayList<>();
    private final Model van;
    private final Location vanPos;
    private float vanYaw;
    private double vanSpeed;
    private ArmorStand seat;
    private Location carryPos;
    private int state = APPROACH;
    private int t;
    private boolean finishedAction;
    private final List<String> lines;

    public CrewJob(CoreTrollPlugin plugin, Player target, Kind kind) {
        super(plugin);
        this.target = target;
        this.kind = kind;
        this.world = target.getWorld();
        this.origin = target.getLocation().clone();
        this.lines = plugin.getConfig().getStringList("crew." + kind.path + ".lines");

        double a = Math.random() * Math.PI * 2;
        double x = origin.getX() + Math.cos(a) * 32;
        double z = origin.getZ() + Math.sin(a) * 32;
        this.vanPos = new Location(world, x, Util.groundNear(world, x, z, origin.getY()), z);
        Vector toT = origin.toVector().subtract(vanPos.toVector()).setY(0).normalize();
        this.vanYaw = Util.yawOf(toT);
        Location base = vanPos.clone();
        base.setYaw(vanYaw);
        this.van = Models.van(base, kind == Kind.PSYCH);
        renderVan();

        target.sendMessage(Text.raw(plugin.raw("prefix") + (kind == Kind.TCK
                ? "&2К вам едет бусик ТЦК..." : "&fК вам едет психбригада...")));
        target.playSound(origin, Sound.BLOCK_NOTE_BLOCK_PLING, 2.0f, 0.5f);
    }

    private Location vanBase() {
        Location b = vanPos.clone();
        b.setYaw(vanYaw);
        b.setPitch(0);
        return b;
    }

    private void renderVan() {
        van.update(vanBase());
        if (seat != null && seat.isValid()) {
            Location s = Model.local(vanBase(), 0, 0.6, 0.2);
            seat.teleport(s, PlayerTeleportEvent.TeleportCause.PLUGIN, TeleportFlag.EntityState.RETAIN_PASSENGERS);
        }
    }

    private void moveVan(double speed) {
        double rad = Math.toRadians(vanYaw);
        vanPos.add(-Math.sin(rad) * speed, 0, Math.cos(rad) * speed);
        vanPos.setY(Util.groundNear(world, vanPos.getX(), vanPos.getZ(), vanPos.getY()));
    }

    private void say(int i) {
        if (lines.isEmpty()) return;
        String s = lines.get(Math.min(i, lines.size() - 1));
        Util.sayNear(target.getLocation(), 25, Text.raw(s));
    }

    private void spawnCrew() {
        for (int i = 0; i < 2; i++) {
            Location l = Model.local(vanBase(), i == 0 ? 1.6 : -1.6, 0, -1.0);
            l.setY(Util.groundNear(world, l.getX(), l.getZ(), vanPos.getY()));
            crew.add(world.spawn(l, Husk.class, h -> {
                h.setAI(false);
                h.setSilent(true);
                h.setInvulnerable(true);
                h.setPersistent(false);
                h.setCanPickupItems(false);
                h.setCustomNameVisible(true);
                h.customName(Text.raw("&e" + kind.label));
                EntityEquipment eq = h.getEquipment();
                eq.setHelmet(armor(Material.LEATHER_HELMET));
                eq.setChestplate(armor(Material.LEATHER_CHESTPLATE));
                eq.setLeggings(armor(Material.LEATHER_LEGGINGS));
                eq.setBoots(armor(Material.LEATHER_BOOTS));
                eq.setItemInMainHand(new ItemStack(kind.hand));
                eq.setHelmetDropChance(0f);
                eq.setChestplateDropChance(0f);
                eq.setLeggingsDropChance(0f);
                eq.setBootsDropChance(0f);
                eq.setItemInMainHandDropChance(0f);
            }));
        }
    }

    private ItemStack armor(Material m) {
        ItemStack it = new ItemStack(m);
        LeatherArmorMeta meta = (LeatherArmorMeta) it.getItemMeta();
        meta.setColor(kind.color);
        it.setItemMeta(meta);
        return it;
    }

    /** Шаг моба к точке; возвращает оставшееся расстояние по горизонтали. */
    private double walk(Husk h, Location to, double speed) {
        Location l = h.getLocation();
        Vector d = to.toVector().subtract(l.toVector()).setY(0);
        double len = d.length();
        if (len < 0.05) return 0;
        d.normalize();
        double step = Math.min(speed, len);
        Location n = l.clone().add(d.getX() * step, 0, d.getZ() * step);
        n.setY(Util.groundNear(world, n.getX(), n.getZ(), l.getY()));
        n.setYaw(Util.yawOf(d));
        n.setPitch(0);
        h.teleport(n);
        return len - step;
    }

    private void freeze() {
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 1200, 10, false, false, false));
        target.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 1200, 250, false, false, false));
    }

    @Override
    protected boolean step() {
        if (!target.isOnline() || target.isDead()) return true;
        t++;
        switch (state) {
            case APPROACH -> {
                Vector to = target.getLocation().toVector().subtract(vanPos.toVector()).setY(0);
                double d = to.length();
                if (d <= 7) {
                    state = EXIT;
                    t = 0;
                    break;
                }
                vanYaw = Util.yawOf(to);
                moveVan(Math.min(0.55, d));
                renderVan();
                if (t % 20 == 0) world.playSound(vanPos, Sound.BLOCK_NOTE_BLOCK_PLING, 3.0f, t % 40 == 0 ? 1.5f : 1.0f);
                Util.fx(world, Particle.END_ROD, vanPos.getX(), vanPos.getY() + 2.4, vanPos.getZ(), 1, 0.2, 0.1, 0.2, 0);
            }
            case EXIT -> {
                if (t == 10) {
                    spawnCrew();
                    world.playSound(vanPos, Sound.BLOCK_IRON_DOOR_OPEN, 2.0f, 1.0f);
                    say(0);
                }
                if (t >= 20) {
                    state = RUN;
                    t = 0;
                }
            }
            case RUN -> {
                Location tl = target.getLocation();
                boolean close = true;
                for (Husk h : crew) {
                    if (walk(h, tl, 0.36) > 1.6) close = false;
                }
                if (close) {
                    freeze();
                    state = GRAB;
                    t = 0;
                }
            }
            case GRAB -> {
                Location tl = target.getLocation();
                Vector face = vanPos.toVector().subtract(tl.toVector()).setY(0).normalize();
                Vector perp = new Vector(-face.getZ(), 0, face.getX());
                for (int i = 0; i < crew.size(); i++) {
                    double side = i == 0 ? 0.9 : -0.9;
                    Location l = tl.clone().add(perp.getX() * side, 0, perp.getZ() * side);
                    l.setY(Util.groundNear(world, l.getX(), l.getZ(), tl.getY()));
                    l.setYaw(Util.yawOf(tl.toVector().subtract(l.toVector())));
                    crew.get(i).teleport(l);
                }
                if (t == 5) say(1);
                if (t == 40) say(2);
                if (t >= 70) {
                    carryPos = target.getLocation().clone();
                    state = CARRY;
                    t = 0;
                }
            }
            case CARRY -> {
                Location rear = Model.local(vanBase(), 0, 0, -3.2);
                Vector d = rear.toVector().subtract(carryPos.toVector()).setY(0);
                double len = d.length();
                if (len < 1.3) {
                    state = LOAD;
                    t = 0;
                    break;
                }
                d.normalize();
                carryPos.add(d.getX() * 0.2, 0, d.getZ() * 0.2);
                carryPos.setY(Util.groundNear(world, carryPos.getX(), carryPos.getZ(), carryPos.getY()));
                float yaw = Util.yawOf(d);
                Vector perp = new Vector(-d.getZ(), 0, d.getX());
                for (int i = 0; i < crew.size(); i++) {
                    double side = i == 0 ? 0.9 : -0.9;
                    Location l = carryPos.clone().add(perp.getX() * side, 0, perp.getZ() * side);
                    l.setY(carryPos.getY());
                    l.setYaw(yaw);
                    crew.get(i).teleport(l);
                }
                Location pl = carryPos.clone();
                pl.setYaw(yaw);
                pl.setPitch(15);
                target.teleport(pl);
            }
            case LOAD -> {
                for (Husk h : crew) {
                    Location l = h.getLocation();
                    Util.fx(world, Particle.POOF, l.getX(), l.getY() + 1, l.getZ(), 10, 0.3, 0.5, 0.3, 0.02);
                    h.remove();
                }
                crew.clear();
                world.playSound(vanPos, Sound.BLOCK_IRON_DOOR_CLOSE, 2.0f, 0.8f);
                Location s = Model.local(vanBase(), 0, 0.6, 0.2);
                seat = Util.seat(s);
                target.teleport(s);
                seat.addPassenger(target);
                vanYaw += 180f;
                vanSpeed = 0.05;
                state = LEAVE;
                t = 0;
            }
            case LEAVE -> {
                vanSpeed = Math.min(0.6, vanSpeed + 0.012);
                moveVan(vanSpeed);
                renderVan();
                if (t % 20 == 0) world.playSound(vanPos, Sound.BLOCK_NOTE_BLOCK_PLING, 3.0f, 1.5f);
                if (t > 110) {
                    finishAction();
                    return true;
                }
            }
            default -> {
                return true;
            }
        }
        return false;
    }

    private void releaseTarget() {
        if (seat != null && seat.isValid()) seat.eject();
        target.removePotionEffect(PotionEffectType.SLOWNESS);
        target.removePotionEffect(PotionEffectType.JUMP_BOOST);
    }

    private void finishAction() {
        if (finishedAction) return;
        finishedAction = true;
        releaseTarget();
        String base = "crew." + kind.path + ".";
        if (plugin.getConfig().getBoolean(base + "kick", true)) {
            target.kick(Text.raw(plugin.getConfig().getString(base + "kick-message", "&cВас увезли!")));
        } else {
            target.teleport(origin);
            target.sendMessage(Text.raw(plugin.raw("prefix")
                    + plugin.getConfig().getString(base + "return-message", "&aВас отпустили.")));
        }
    }

    @Override
    protected void cleanup() {
        if (!finishedAction && target.isOnline()) releaseTarget();
        for (Husk h : crew) {
            if (h.isValid()) h.remove();
        }
        crew.clear();
        if (seat != null && seat.isValid()) seat.remove();
        van.remove();
    }
}
