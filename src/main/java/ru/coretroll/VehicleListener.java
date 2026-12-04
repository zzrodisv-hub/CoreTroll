package ru.coretroll;

import org.bukkit.Input;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class VehicleListener implements Listener {
    private final CoreTrollPlugin plugin;

    public VehicleListener(CoreTrollPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInput(PlayerInputEvent e) {
        VehicleJob v = plugin.vehicles().get(e.getPlayer().getUniqueId());
        if (v == null) return;
        Input in = e.getInput();
        v.fwd = in.isForward();
        v.back = in.isBackward();
        v.left = in.isLeft();
        v.right = in.isRight();
        v.jump = in.isJump();
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.LEFT_CLICK_AIR && e.getAction() != Action.LEFT_CLICK_BLOCK) return;
        VehicleJob v = plugin.vehicles().get(e.getPlayer().getUniqueId());
        if (v != null && v.type() == VehicleType.TANK) {
            e.setCancelled(true);
            v.shoot();
        }
    }
}
