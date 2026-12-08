package de.mike.commands;

import de.mike.MeinPlugin;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.NotNull;

public class SpawnCommand implements CommandExecutor, Listener {

    private final MeinPlugin plugin;

    public SpawnCommand(MeinPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur für Spieler!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("setspawn")) {
            plugin.getConfig().set("spawn", player.getLocation());
            plugin.saveConfig();
            player.sendMessage("§aDer Server-Spawn wurde gesetzt!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("spawn")) {
            Location spawn = plugin.getConfig().getLocation("spawn");
            if (spawn == null) {
                player.sendMessage("§cEs wurde noch kein Spawn gesetzt!");
                return true;
            }
            player.teleport(spawn);
            player.sendMessage("§aDu wurdest zum §eSpawn §ateleportiert!");
            return true;
        }

        return false;
    }

    @EventHandler
    public void onFirstJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!player.hasPlayedBefore()) {
            Location spawn = plugin.getConfig().getLocation("spawn");
            if (spawn != null) {
                player.teleport(spawn);
            }
        }
    }
}
