package de.mike;

import org.bukkit.Location;

import java.util.UUID;

public class LandManager {

    private final MeinPlugin plugin;

    public LandManager(MeinPlugin plugin) {
        this.plugin = plugin;
    }

    public String getPlotKey(Location loc) {
        int plotX = Math.floorDiv(loc.getBlockX(), 32);
        int plotZ = Math.floorDiv(loc.getBlockZ(), 32);
        return loc.getWorld().getName() + "_" + plotX + "_" + plotZ;
    }

    public UUID getOwner(Location loc) {
        String uuidString = plugin.getConfig().getString("claims." + getPlotKey(loc));
        if (uuidString == null) return null;
        return UUID.fromString(uuidString);
    }

    public void claimPlot(Location loc, UUID owner) {
        plugin.getConfig().set("claims." + getPlotKey(loc), owner.toString());
        plugin.saveConfig();
    }

    public void unclaimPlot(Location loc) {
        plugin.getConfig().set("claims." + getPlotKey(loc), null);
        plugin.saveConfig();
    }
}
