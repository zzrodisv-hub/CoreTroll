package ru.coretroll;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.concurrent.ThreadLocalRandom;

/** Взрыв: вспышка, ударная волна и грибовидное облако. */
public final class NukeJob extends Job {
    private final World w;
    private final Location c;
    private int t;

    public NukeJob(CoreTrollPlugin plugin, Location impact) {
        super(plugin);
        this.w = impact.getWorld();
        this.c = impact.clone();
    }

    @Override
    protected boolean step() {
        if (t == 0) {
            float power = (float) plugin.getConfig().getDouble("settings.nuke-power", 14.0);
            w.createExplosion(c, power, false, plugin.getConfig().getBoolean("settings.break-blocks", false));
            Util.fx(w, Particle.EXPLOSION_EMITTER, c.getX(), c.getY() + 2, c.getZ(), 10, 5, 2, 5, 0);
            for (Player p : w.getPlayers()) {
                double d = p.getLocation().distance(c);
                if (d < 120) {
                    p.playSound(p.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 0.4f);
                    p.playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 4.0f, 0.5f);
                }
                if (d < 70) {
                    p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 0));
                    p.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 160, 0));
                }
            }
        }

        // Ударная волна (кольцо по земле)
        double radius = t * 1.4;
        if (radius < 70) {
            for (int i = 0; i < 48; i++) {
                double a = Math.PI * 2 * i / 48.0;
                Util.fx(w, Particle.CLOUD, c.getX() + Math.cos(a) * radius, c.getY() + 1,
                        c.getZ() + Math.sin(a) * radius, 1, 0, 0.4, 0, 0.02);
            }
        }

        // Ножка гриба
        double h = Math.min(t * 0.7, 32);
        for (double y = 0; y <= h; y += 2.5) {
            Util.fx(w, Particle.LARGE_SMOKE, c.getX(), c.getY() + y, c.getZ(), 3, 1.1, 0.3, 1.1, 0.01);
            if (y < 10) Util.fx(w, Particle.FLAME, c.getX(), c.getY() + y, c.getZ(), 2, 0.8, 0.3, 0.8, 0.02);
        }

        // Шапка гриба
        if (t >= 35) {
            double r = Math.min((t - 35) * 0.25, 12);
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            for (int i = 0; i < 40; i++) {
                double a = rnd.nextDouble(Math.PI * 2);
                double b = rnd.nextDouble(Math.PI) - Math.PI / 2;
                double x = Math.cos(a) * Math.cos(b) * r;
                double z = Math.sin(a) * Math.cos(b) * r;
                double y = Math.sin(b) * r * 0.55;
                Util.fx(w, i % 2 == 0 ? Particle.FLAME : Particle.LARGE_SMOKE,
                        c.getX() + x, c.getY() + 34 + y, c.getZ() + z, 1, 0, 0, 0, 0.0);
            }
        }

        t++;
        return t >= 130;
    }
}
