package ru.coretroll;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class GuiListener implements Listener {
    private final CoreTrollPlugin plugin;

    public GuiListener(CoreTrollPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder() instanceof MenuHolder) e.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof MenuHolder h)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player op)) return;
        if (e.getClickedInventory() != e.getInventory()) return;
        String action = h.actions.get(e.getSlot());
        if (action == null) return;

        if (!op.hasPermission("coretroll.use")) {
            op.closeInventory();
            op.sendMessage(plugin.msg("no-permission"));
            return;
        }

        if (action.equals("close")) {
            op.closeInventory();
        } else if (action.equals("back")) {
            Menus.openSelector(plugin, op);
        } else if (action.equals("garage")) {
            Menus.openGarage(plugin, op);
        } else if (action.startsWith("sel:")) {
            Player t = Bukkit.getPlayerExact(action.substring(4));
            if (t == null) {
                op.sendMessage(plugin.msg("player-offline"));
                Menus.openSelector(plugin, op);
            } else {
                Menus.openTroll(plugin, op, t);
            }
        } else if (action.startsWith("veh:")) {
            VehicleType type;
            try {
                type = VehicleType.valueOf(action.substring(4));
            } catch (IllegalArgumentException ex) {
                return;
            }
            op.closeInventory();
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!op.isOnline()) return;
                VehicleJob old = plugin.vehicles().get(op.getUniqueId());
                if (old != null) old.finish();
                new VehicleJob(plugin, op, type).begin();
                op.sendMessage(plugin.msg("vehicle", "%vehicle%", type.title));
            });
        } else if (action.startsWith("troll:")) {
            Player t = h.target;
            if (t == null || !t.isOnline()) {
                op.sendMessage(plugin.msg("player-offline"));
                op.closeInventory();
                return;
            }
            if (!t.equals(op) && t.hasPermission("coretroll.exempt")) {
                op.sendMessage(plugin.msg("exempt"));
                return;
            }
            String kind = action.substring(6);
            op.closeInventory();
            Bukkit.getScheduler().runTask(plugin, () -> runTroll(op, t, kind));
        }
    }

    private void runTroll(Player op, Player t, String kind) {
        String name;
        switch (kind) {
            case "nuke" -> { name = "Ядерная бомба"; Strikes.nuke(plugin, t); }
            case "shahed" -> { name = "Шахед"; Strikes.shahed(plugin, t); }
            case "swarm" -> { name = "Рой шахедов"; Strikes.swarm(plugin, t); }
            case "pilot" -> {
                name = "Управляемый шахед";
                Strikes.pilotedShahed(plugin, op, t);
                op.sendMessage(plugin.msg("shahed-controls"));
            }
            case "missiles" -> { name = "Ракетный удар"; Strikes.missiles(plugin, t); }
            case "tck" -> { name = "Бусик ТЦК"; new CrewJob(plugin, t, CrewJob.Kind.TCK).start(); }
            case "psych" -> { name = "Психбольница"; new CrewJob(plugin, t, CrewJob.Kind.PSYCH).start(); }
            case "cows" -> { name = "Коровий дождь"; Strikes.cows(plugin, t); }
            case "space" -> { name = "Космонавт"; Strikes.space(plugin, t); }
            case "fireworks" -> { name = "Салют"; Strikes.fireworks(plugin, t); }
            default -> { return; }
        }
        op.sendMessage(plugin.msg("started", "%type%", name, "%target%", t.getName()));
    }
}
