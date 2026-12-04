package ru.coretroll;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class TrollCommand implements CommandExecutor, TabCompleter {
    private final CoreTrollPlugin plugin;

    public TrollCommand(CoreTrollPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("coretroll")) {
            if (!sender.hasPermission("coretroll.reload")) {
                sender.sendMessage(plugin.msg("no-permission"));
                return true;
            }
            plugin.reloadConfig();
            sender.sendMessage(plugin.msg("reloaded"));
            return true;
        }

        if (!(sender instanceof Player p)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }
        if (!p.hasPermission("coretroll.use")) {
            p.sendMessage(plugin.msg("no-permission"));
            return true;
        }
        if (args.length >= 1) {
            Player t = Bukkit.getPlayerExact(args[0]);
            if (t == null) {
                p.sendMessage(plugin.msg("player-offline"));
                return true;
            }
            Menus.openTroll(plugin, p, t);
        } else {
            Menus.openSelector(plugin, p);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (command.getName().equalsIgnoreCase("troll") && args.length == 1) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(args[0].toLowerCase())) out.add(p.getName());
            }
        } else if (command.getName().equalsIgnoreCase("coretroll") && args.length == 1) {
            out.add("reload");
        }
        return out;
    }
}
