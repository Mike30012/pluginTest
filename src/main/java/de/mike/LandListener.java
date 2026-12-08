package de.mike;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.UUID;

public class LandListener implements Listener {

    private final LandManager landManager;

    public LandListener(LandManager landManager) {
        this.landManager = landManager;
    }

    private boolean canBuild(Player player, Location loc) {
        if (player.hasPermission("meinplugin.admin")) return true;
        UUID owner = landManager.getOwner(loc);
        return owner == null || owner.equals(player.getUniqueId());
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (!canBuild(event.getPlayer(), event.getBlock().getLocation())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cDu darfst hier nicht abbauen – dieses Grundstück ist geclaimt!");
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (!canBuild(event.getPlayer(), event.getBlock().getLocation())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cDu darfst hier nicht bauen – dieses Grundstück ist geclaimt!");
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) return;
        if (!canBuild(event.getPlayer(), event.getClickedBlock().getLocation())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cDu darfst hier nichts benutzen – dieses Grundstück ist geclaimt!");
        }
    }
}
