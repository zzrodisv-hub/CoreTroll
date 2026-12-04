package ru.coretroll;

import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

public enum VehicleType {
    //   название        иконка                       макс.скор. разгон поворот посадка высота летает
    CAR("Легковушка", Material.MINECART, 0.42, 0.015, 3.2, 0.6, 2, false),
    SPORT("Спорткар", Material.FURNACE_MINECART, 0.78, 0.025, 3.8, 0.45, 2, false),
    TRUCK("Грузовик", Material.CHEST_MINECART, 0.30, 0.008, 2.0, 1.7, 3, false),
    BUS("Автобус", Material.HOPPER_MINECART, 0.26, 0.007, 1.8, 1.6, 3, false),
    MOTO("Мотоцикл", Material.SADDLE, 0.55, 0.022, 4.5, 0.5, 2, false),
    TANK("Танк", Material.TNT_MINECART, 0.20, 0.010, 2.2, 1.0, 2, false),
    HELI("Вертолёт", Material.ELYTRA, 0.50, 0.020, 3.0, 1.0, 3, true);

    public final String title;
    public final Material icon;
    public final double maxSpeed;
    public final double accel;
    public final double turn;
    public final double seatHeight;
    public final int height;
    public final boolean fly;

    VehicleType(String title, Material icon, double maxSpeed, double accel, double turn,
                double seatHeight, int height, boolean fly) {
        this.title = title;
        this.icon = icon;
        this.maxSpeed = maxSpeed;
        this.accel = accel;
        this.turn = turn;
        this.seatHeight = seatHeight;
        this.height = height;
        this.fly = fly;
    }

    public List<String> loreLines() {
        List<String> l = new ArrayList<>();
        l.add("&7Макс. скорость: &f" + (int) (maxSpeed * 72) + " км/ч");
        if (fly) l.add("&7Пробел - вверх, иначе снижение");
        if (this == TANK) l.add("&7ЛКМ - выстрел из пушки");
        l.add("&aНажмите, чтобы сесть");
        return l;
    }
}
