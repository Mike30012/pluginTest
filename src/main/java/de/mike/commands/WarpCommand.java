package de.mike.commands;

import de.mike.MeinPlugin;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class WarpCommand implements CommandExecutor {

    private final MeinPlugin plugin;

    public WarpCommand(MeinPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur für Spieler!");
            return true;
        }

        String cmdName = command.getName().toLowerCase();

        if (cmdName.equals("setwarp")) {
            if (args.length != 1) {
                player.sendMessage("§cNutze: /setwarp <Name>");
                return true;
            }
            String warpName = args[0].toLowerCase();
            plugin.getConfig().set("warps." + warpName, player.getLocation());
            plugin.saveConfig();
            player.sendMessage("§aWarp §e" + warpName + " §awurde gesetzt!");
            return true;
        }

        if (cmdName.equals("delwarp")) {
            if (args.length != 1) {
                player.sendMessage("§cNutze: /delwarp <Name>");
                return true;
            }
            String warpName = args[0].toLowerCase();
            if (!plugin.getConfig().contains("warps." + warpName)) {
                player.sendMessage("§cDieser Warp existiert nicht!");
                return true;
            }
            plugin.getConfig().set("warps." + warpName, null);
            plugin.saveConfig();
            player.sendMessage("§aWarp §e" + warpName + " §awurde gelöscht!");
            return true;
        }

        if (cmdName.equals("warp")) {
            if (args.length == 0) {
                if (plugin.getConfig().getConfigurationSection("warps") == null) {
                    player.sendMessage("§7Es gibt aktuell keine Warps.");
                    return true;
                }
                Set<String> warps = plugin.getConfig().getConfigurationSection("warps").getKeys(false);
                player.sendMessage("§7Verfügbare Warps: §e" + String.join(", ", warps));
                return true;
            }

            String warpName = args[0].toLowerCase();
            Location loc = plugin.getConfig().getLocation("warps." + warpName);
            if (loc == null) {
                player.sendMessage("§cWarp §e" + warpName + " §cwurde nicht gefunden!");
                return true;
            }
            player.teleport(loc);
            player.sendMessage("§aDu wurdest zu §e" + warpName + " §ateleportiert!");
            return true;
        }

        return false;
    }
}
