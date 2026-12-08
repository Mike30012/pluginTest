package de.mike.economy;

import de.mike.MeinPlugin;
import java.util.UUID;

public class EconomyManager {

    private final MeinPlugin plugin;

    public EconomyManager(MeinPlugin plugin) {
        this.plugin = plugin;
    }

    public double getBalance(UUID uuid) {
        return plugin.getConfig().getDouble("economy." + uuid, 100.0);
    }

    public void setBalance(UUID uuid, double amount) {
        plugin.getConfig().set("economy." + uuid, Math.max(0, amount));
        plugin.saveConfig();
    }

    public void addBalance(UUID uuid, double amount) {
        setBalance(uuid, getBalance(uuid) + amount);
    }

    public boolean removeBalance(UUID uuid, double amount) {
        double current = getBalance(uuid);
        if (current < amount) {
            return false;
        }
        setBalance(uuid, current - amount);
        return true;
    }
}
