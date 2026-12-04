package ru.coretroll;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;

public final class Menus {
    private Menus() {}

    private static ItemStack item(Material m, String name, String... lore) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        meta.displayName(Text.c(name));
        if (lore.length > 0) meta.lore(Text.lore(lore));
        it.setItemMeta(meta);
        return it;
    }

    private static void put(MenuHolder h, Inventory inv, int slot, ItemStack it, String action) {
        inv.setItem(slot, it);
        if (action != null) h.actions.put(slot, action);
    }

    private static void filler(Inventory inv) {
        ItemStack f = item(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, f);
    }

    /** Выбор игрока. */
    public static void openSelector(CoreTrollPlugin plugin, Player op) {
        MenuHolder h = new MenuHolder(null);
        Inventory inv = Bukkit.createInventory(h, 54, Text.c("&c&lCoreTroll &8| &7Выбор игрока"));
        h.setInventory(inv);
        int slot = 0;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (slot >= 45) break;
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta sm = (SkullMeta) head.getItemMeta();
            sm.setOwningPlayer(p);
            sm.displayName(Text.c("&e" + p.getName()));
            sm.lore(Text.lore("&7Нажмите, чтобы затроллить"));
            head.setItemMeta(sm);
            put(h, inv, slot++, head, "sel:" + p.getName());
        }
        put(h, inv, 49, item(Material.NETHER_STAR, "&6&lГараж", "&7Свой транспорт: машины,", "&7грузовик, танк, вертолёт..."), "garage");
        put(h, inv, 53, item(Material.BARRIER, "&cЗакрыть"), "close");
        op.openInventory(inv);
    }

    /** Меню приколов для выбранного игрока. */
    public static void openTroll(CoreTrollPlugin plugin, Player op, Player target) {
        MenuHolder h = new MenuHolder(target);
        Inventory inv = Bukkit.createInventory(h, 54, Text.c("&c&lTroll &8| &e" + target.getName()));
        h.setInventory(inv);
        filler(inv);

        put(h, inv, 10, item(Material.TNT, "&4&l☢ Ядерная бомба",
                "&7Бомба падает с неба, вспышка,", "&7ударная волна и грибок."), "troll:nuke");
        put(h, inv, 11, item(Material.PHANTOM_MEMBRANE, "&c&lШахед",
                "&7Дрон-камикадзе летит на игрока", "&7и самонаводится."), "troll:shahed");
        put(h, inv, 12, item(Material.BEEHIVE, "&c&lРой шахедов",
                "&7Целая стая дронов со всех сторон."), "troll:swarm");
        put(h, inv, 13, item(Material.COMPASS, "&e&lУправляемый шахед",
                "&7Вы - пилот: летите взглядом,", "&7Shift - подрыв."), "troll:pilot");
        put(h, inv, 14, item(Material.FIRE_CHARGE, "&6&lРакетный удар",
                "&7Залп ракет по цели."), "troll:missiles");

        put(h, inv, 19, item(Material.GREEN_BANNER, "&2&lБусик ТЦК",
                "&7Подъезжает бусик, выходят двое,", "&7хватают и увозят."), "troll:tck");
        put(h, inv, 20, item(Material.WHITE_BANNER, "&f&lПсихбольница",
                "&7Санитары в белом заберут", "&7в палату №6."), "troll:psych");
        put(h, inv, 21, item(Material.COW_SPAWN_EGG, "&a&lКоровий дождь",
                "&7С неба сыплются коровы."), "troll:cows");
        put(h, inv, 22, item(Material.FIREWORK_STAR, "&b&lКосмонавт",
                "&7Запустить игрока в космос."), "troll:space");
        put(h, inv, 23, item(Material.FIREWORK_ROCKET, "&d&lСалют",
                "&7Праздничный фейерверк вокруг."), "troll:fireworks");

        put(h, inv, 48, item(Material.NETHER_STAR, "&6&lГараж", "&7Свой транспорт"), "garage");
        put(h, inv, 49, item(Material.ARROW, "&7← Назад к списку игроков"), "back");
        put(h, inv, 50, item(Material.BARRIER, "&cЗакрыть"), "close");
        op.openInventory(inv);
    }

    /** Гараж: транспорт для самого оператора. */
    public static void openGarage(CoreTrollPlugin plugin, Player op) {
        MenuHolder h = new MenuHolder(null);
        Inventory inv = Bukkit.createInventory(h, 27, Text.c("&6&lГараж"));
        h.setInventory(inv);
        filler(inv);
        VehicleType[] all = VehicleType.values();
        int[] slots = {10, 11, 12, 13, 14, 15, 16};
        for (int i = 0; i < all.length && i < slots.length; i++) {
            VehicleType t = all[i];
            List<String> lore = t.loreLines();
            put(h, inv, slots[i], item(t.icon, "&e&l" + t.title, lore.toArray(new String[0])), "veh:" + t.name());
        }
        put(h, inv, 22, item(Material.ARROW, "&7← Назад"), "back");
        op.openInventory(inv);
    }
}
