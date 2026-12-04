package ru.coretroll;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CoreTrollPlugin extends JavaPlugin {
    private static CoreTrollPlugin instance;
    private final Set<Job> jobs = new LinkedHashSet<>();
    private final Map<UUID, VehicleJob> vehicles = new HashMap<>();

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        TrollCommand cmd = new TrollCommand(this);
        PluginCommand troll = getCommand("troll");
        if (troll != null) {
            troll.setExecutor(cmd);
            troll.setTabCompleter(cmd);
        }
        PluginCommand core = getCommand("coretroll");
        if (core != null) {
            core.setExecutor(cmd);
            core.setTabCompleter(cmd);
        }

        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new VehicleListener(this), this);
        getLogger().info("CoreTroll включён.");
    }

    @Override
    public void onDisable() {
        for (Job j : new ArrayList<>(jobs)) j.finish();
        jobs.clear();
        vehicles.clear();
    }

    public static CoreTrollPlugin getInstance() {
        return instance;
    }

    public Set<Job> jobs() {
        return jobs;
    }

    public Map<UUID, VehicleJob> vehicles() {
        return vehicles;
    }

    public String raw(String key) {
        return getConfig().getString("messages." + key, key);
    }

    /** Сообщение с префиксом. Замены парами: "%target%", "Вася", ... */
    public net.kyori.adventure.text.Component msg(String key, String... repl) {
        String s = raw(key);
        for (int i = 0; i + 1 < repl.length; i += 2) s = s.replace(repl[i], repl[i + 1]);
        return Text.raw(raw("prefix") + s);
    }
}
