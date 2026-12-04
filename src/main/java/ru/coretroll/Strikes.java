package ru.coretroll;

import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Все атаки и приколы по игроку. */
public final class Strikes {
    private Strikes() {}

    private static void warn(Player t, String title, String sub) {
        t.showTitle(Title.title(Text.raw(title), Text.raw(sub)));
        t.playSound(t.getLocation(), Sound.BLOCK_BELL_USE, 2.0f, 0.6f);
    }

    public static void boom(CoreTrollPlugin plugin, Location loc, float power) {
        World w = loc.getWorld();
        w.createExplosion(loc, power, false, plugin.getConfig().getBoolean("settings.break-blocks", false));
        Util.fx(w, Particle.EXPLOSION_EMITTER, loc.getX(), loc.getY(), loc.getZ(), 1, 0, 0, 0, 0);
    }

    /** Точка в воздухе вокруг цели: bearing - направление (радианы). */
    private static Location around(Location centre, double bearing, double dist, double height) {
        Location l = centre.clone().add(Math.cos(bearing) * dist, 0, Math.sin(bearing) * dist);
        double maxY = centre.getWorld().getMaxHeight() - 3;
        l.setY(Math.min(maxY, centre.getY() + height));
        return l;
    }

    // ---------- ядерка ----------

    public static void nuke(CoreTrollPlugin plugin, Player t) {
        warn(t, "&4&l☢ ЯДЕРНАЯ УГРОЗА ☢", "&cБомба уже в пути!");
        Location tl = t.getLocation();
        Location start = tl.clone();
        start.setY(Math.min(tl.getWorld().getMaxHeight() - 3, tl.getY() + 150));
        Vector down = new Vector(0, -1, 0);
        Location mdl = start.clone();
        mdl.setYaw(0);
        mdl.setPitch(90);
        FlyingJob j = new FlyingJob(plugin, Models.nukeBomb(mdl), mdl, down, 2.0, null, 0, 400, false,
                impact -> new NukeJob(plugin, impact).start());
        j.start();
    }

    // ---------- шахеды ----------

    private static void launchShahed(CoreTrollPlugin plugin, Player t, double bearing, double dist, double height) {
        Location start = around(t.getLocation(), bearing, dist, height);
        Vector dir = t.getLocation().add(0, 1, 0).toVector().subtract(start.toVector()).normalize();
        start.setYaw(Util.yawOf(dir));
        start.setPitch(Util.pitchOf(dir));
        float power = (float) plugin.getConfig().getDouble("settings.shahed-power", 4.0);
        new FlyingJob(plugin, Models.shahed(start), start, dir, 1.0, t, 0.08, 600, true,
                impact -> boom(plugin, impact, power)).start();
    }

    public static void shahed(CoreTrollPlugin plugin, Player t) {
        warn(t, "&c&l⚠ ВОЗДУШНАЯ ТРЕВОГА ⚠", "&eСлышен гул шахеда...");
        launchShahed(plugin, t, ThreadLocalRandom.current().nextDouble(Math.PI * 2), 90, 40);
    }

    public static void swarm(CoreTrollPlugin plugin, Player t) {
        warn(t, "&c&l⚠ РОЙ ШАХЕДОВ ⚠", "&eУкрывайтесь!");
        int n = Math.max(1, plugin.getConfig().getInt("settings.swarm-count", 8));
        ThreadLocalRandom r = ThreadLocalRandom.current();
        double bearing = r.nextDouble(Math.PI * 2);
        for (int i = 0; i < n; i++) {
            double b = bearing + (r.nextDouble() - 0.5) * 1.4;
            double d = 80 + r.nextDouble(30);
            double h = 35 + r.nextDouble(20);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (t.isOnline()) launchShahed(plugin, t, b, d, h);
            }, i * 6L);
        }
    }

    /** Оператор пилотирует шахед, стартуя примерно в 90 блоках от цели. */
    public static void pilotedShahed(CoreTrollPlugin plugin, Player op, Player target) {
        Location tl = target.getLocation().add(0, 1, 0);
        double bearing = ThreadLocalRandom.current().nextDouble(Math.PI * 2);
        Location start = around(target.getLocation(), bearing, 90, 45);
        Vector dir = tl.toVector().subtract(start.toVector()).normalize();
        start.setYaw(Util.yawOf(dir));
        start.setPitch(Util.pitchOf(dir));
        warn(target, "&c&l⚠ ВОЗДУШНАЯ ТРЕВОГА ⚠", "&eШахед с пилотом идёт на вас!");
        new ControlledShahedJob(plugin, op, start).start();
    }

    // ---------- ракеты ----------

    public static void missiles(CoreTrollPlugin plugin, Player t) {
        warn(t, "&6&l⚠ РАКЕТНЫЙ УДАР ⚠", "&eУкрывайтесь!");
        int n = Math.max(1, plugin.getConfig().getInt("settings.missile-count", 6));
        float power = (float) plugin.getConfig().getDouble("settings.missile-power", 3.5);
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (int i = 0; i < n; i++) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!t.isOnline()) return;
                Location tl = t.getLocation();
                Location aim = tl.clone().add(r.nextDouble(-6, 6), 0, r.nextDouble(-6, 6));
                Location start = aim.clone().add(r.nextDouble(-25, 25), 60, r.nextDouble(-25, 25));
                start.setY(Math.min(tl.getWorld().getMaxHeight() - 3, start.getY()));
                Vector dir = aim.toVector().subtract(start.toVector()).normalize();
                start.setYaw(Util.yawOf(dir));
                start.setPitch(Util.pitchOf(dir));
                tl.getWorld().playSound(start, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 6.0f, 0.6f);
                new FlyingJob(plugin, Models.rocket(start), start, dir, 1.8, null, 0, 200, false,
                        impact -> boom(plugin, impact, power)).start();
            }, i * 8L);
        }
    }

    /** Снаряд танка. */
    public static void shell(CoreTrollPlugin plugin, Location start, Vector dir) {
        float power = (float) plugin.getConfig().getDouble("settings.tank-power", 3.0);
        Location s = start.clone();
        s.setYaw(Util.yawOf(dir));
        s.setPitch(Util.pitchOf(dir));
        s.getWorld().playSound(s, Sound.ENTITY_GENERIC_EXPLODE, 3.0f, 1.4f);
        new FlyingJob(plugin, Models.shell(s), s, dir, 2.5, null, 0, 80, false,
                impact -> boom(plugin, impact, power)).start();
    }

    // ---------- приколы ----------

    public static void cows(CoreTrollPlugin plugin, Player t) {
        int n = Math.max(1, plugin.getConfig().getInt("settings.cow-count", 24));
        ThreadLocalRandom r = ThreadLocalRandom.current();
        List<Cow> cows = new ArrayList<>();
        Location tl = t.getLocation();
        double y = Math.min(tl.getWorld().getMaxHeight() - 2, tl.getY() + 25);
        for (int i = 0; i < n; i++) {
            Location l = new Location(tl.getWorld(), tl.getX() + r.nextDouble(-6, 6), y + r.nextDouble(0, 8),
                    tl.getZ() + r.nextDouble(-6, 6));
            cows.add(tl.getWorld().spawn(l, Cow.class, c -> {
                c.setInvulnerable(true);
                c.setPersistent(false);
            }));
        }
        t.playSound(tl, Sound.ENTITY_COW_AMBIENT, 2.0f, 0.8f);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Cow c : cows) {
                if (c.isValid()) {
                    Location l = c.getLocation();
                    Util.fx(l.getWorld(), Particle.CLOUD, l.getX(), l.getY() + 0.5, l.getZ(), 8, 0.3, 0.3, 0.3, 0.02);
                    c.remove();
                }
            }
        }, 140L);
    }

    public static void space(CoreTrollPlugin plugin, Player t) {
        warn(t, "&b&lПоехали!", "&7Космонавт готов к старту");
        t.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 80, 20));
        t.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 600, 0));
        t.playSound(t.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 3.0f, 0.7f);
        Util.fx(t.getWorld(), Particle.FLAME, t.getLocation().getX(), t.getLocation().getY(), t.getLocation().getZ(),
                60, 0.4, 0.2, 0.4, 0.1);
    }

    public static void fireworks(CoreTrollPlugin plugin, Player t) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        Color[] colors = {Color.RED, Color.ORANGE, Color.YELLOW, Color.LIME, Color.AQUA, Color.FUCHSIA, Color.WHITE};
        for (int i = 0; i < 10; i++) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!t.isOnline()) return;
                Location tl = t.getLocation();
                Location l = tl.clone().add(r.nextDouble(-6, 6), r.nextDouble(0, 4), r.nextDouble(-6, 6));
                Firework fw = tl.getWorld().spawn(l, Firework.class);
                FireworkMeta m = fw.getFireworkMeta();
                m.addEffect(FireworkEffect.builder()
                        .with(FireworkEffect.Type.BALL_LARGE)
                        .withColor(colors[r.nextInt(colors.length)], colors[r.nextInt(colors.length)])
                        .withFade(Color.WHITE)
                        .trail(true).flicker(true).build());
                fw.setFireworkMeta(m);
                fw.detonate();
            }, i * 5L);
        }
    }
}
