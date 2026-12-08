package de.mike.commands;

import de.mike.MeinPlugin;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class HomeCommand implements CommandExecutor {

    private final MeinPlugin plugin;

    public HomeCommand(MeinPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur für Spieler!");
            return true;
        }

        String basePath = "homes." + player.getUniqueId();
        String cmd = command.getName().toLowerCase();

        if (cmd.equals("sethome")) {
            String homeName = args.length > 0 ? args[0].toLowerCase() : "home";
            if (plugin.getConfig().getConfigurationSection(basePath) != null) {
                Set<String> existing = plugin.getConfig().getConfigurationSection(basePath).getKeys(false);
                if (!existing.contains(homeName) && existing.size() >= 3) {
                    player.sendMessage("§cDu kannst maximal 3 Homes setzen!");
                    return true;
                }
            }
            plugin.getConfig().set(basePath + "." + homeName, player.getLocation());
            plugin.saveConfig();
            player.sendMessage("§aHome §e" + homeName + " §awurde gespeichert!");
            return true;
        }

        if (cmd.equals("delhome")) {
            String homeName = args.length > 0 ? args[0].toLowerCase() : "home";
            if (!plugin.getConfig().contains(basePath + "." + homeName)) {
                player.sendMessage("§cDieses Home existiert nicht!");
                return true;
            }
            plugin.getConfig().set(basePath + "." + homeName, null);
            plugin.saveConfig();
            player.sendMessage("§aHome §e" + homeName + " §awurde gelöscht!");
            return true;
        }

        if (cmd.equals("home")) {
            if (args.length == 0 && plugin.getConfig().getConfigurationSection(basePath) != null) {
                Set<String> homes = plugin.getConfig().getConfigurationSection(basePath).getKeys(false);
                if (homes.size() > 1) {
                    player.sendMessage("§7Deine Homes: §e" + String.join(", ", homes));
                    return true;
                }
            }
            String homeName = args.length > 0 ? args[0].toLowerCase() : "home";
            Location loc = plugin.getConfig().getLocation(basePath + "." + homeName);
            if (loc == null) {
                player.sendMessage("§cHome §e" + homeName + " §cwurde nicht gefunden!");
                return true;
            }
            player.teleport(loc);
            player.sendMessage("§aWillkommen zu Hause (§e" + homeName + "§a)!");
            return true;
        }

        return false;
    }
}
