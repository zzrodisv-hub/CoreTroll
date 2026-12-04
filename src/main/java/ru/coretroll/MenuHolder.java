package ru.coretroll;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

public final class MenuHolder implements InventoryHolder {
    public final Map<Integer, String> actions = new HashMap<>();
    public final Player target;
    private Inventory inventory;

    public MenuHolder(Player target) {
        this.target = target;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
