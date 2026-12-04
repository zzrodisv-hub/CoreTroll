package ru.coretroll;

import org.bukkit.scheduler.BukkitRunnable;

import java.util.logging.Level;

/** Тик-задача (каждый тик). step() возвращает true, когда задача закончена. */
public abstract class Job extends BukkitRunnable {
    protected final CoreTrollPlugin plugin;
    private boolean finished;

    protected Job(CoreTrollPlugin plugin) {
        this.plugin = plugin;
    }

    protected abstract boolean step();

    protected void cleanup() {}

    public final void start() {
        plugin.jobs().add(this);
        runTaskTimer(plugin, 0L, 1L);
    }

    @Override
    public final void run() {
        try {
            if (step()) finish();
        } catch (Throwable t) {
            plugin.getLogger().log(Level.WARNING, "Ошибка в задаче " + getClass().getSimpleName(), t);
            finish();
        }
    }

    public final void finish() {
        if (finished) return;
        finished = true;
        plugin.jobs().remove(this);
        try {
            cleanup();
        } catch (Throwable t) {
            plugin.getLogger().log(Level.WARNING, "Ошибка очистки " + getClass().getSimpleName(), t);
        }
        try {
            cancel();
        } catch (IllegalStateException ignored) {
        }
    }
}
