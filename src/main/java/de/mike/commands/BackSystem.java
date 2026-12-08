package de.mike.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BackSystem implements CommandExecutor, Listener {

    private final Map<UUID, Location> lastDeathLocations = new HashMap<>();

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        lastDeathLocations.put(player.getUniqueId(), player.getLocation());
        player.sendMessage("§7Tipp: Nutze §e/back§7, um zu deinem Todespunkt zurückzukehren.");
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur für Spieler!");
            return true;
        }

        Location deathLoc = lastDeathLocations.get(player.getUniqueId());
        if (deathLoc == null) {
            player.sendMessage("§cKein letzter Todespunkt gespeichert!");
            return true;
        }

        player.teleport(deathLoc);
        player.sendMessage("§aDu wurdest zu deinem letzten Todespunkt teleportiert!");
        return true;
    }
}
