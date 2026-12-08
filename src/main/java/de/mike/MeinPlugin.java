package de.mike;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class MeinPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();

        LandManager landManager = new LandManager(this);
        getCommand("land").setExecutor(new LandCommand(landManager));
        getServer().getPluginManager().registerEvents(new LandListener(landManager), this);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Dieser Befehl geht nur als Spieler im Spiel!");
            return true;
        }

        String cmdName = command.getName().toLowerCase();

        if (cmdName.equals("setwarp")) {
            if (args.length != 1) {
                player.sendMessage("§cNutze: /setwarp <Name>");
                return true;
            }
            String warpName = args[0].toLowerCase();
            getConfig().set("warps." + warpName, player.getLocation());
            saveConfig();
            player.sendMessage("§aWarp §e" + warpName + " §awurde gesetzt!");
            return true;
        }

        if (cmdName.equals("delwarp")) {
            if (args.length != 1) {
                player.sendMessage("§cNutze: /delwarp <Name>");
                return true;
            }
            String warpName = args[0].toLowerCase();
            if (!getConfig().contains("warps." + warpName)) {
                player.sendMessage("§cDieser Warp existiert nicht!");
                return true;
            }
            getConfig().set("warps." + warpName, null);
            saveConfig();
            player.sendMessage("§aWarp §e" + warpName + " §awurde gelöscht!");
            return true;
        }

        if (cmdName.equals("warp")) {
            if (args.length == 0) {
                if (getConfig().getConfigurationSection("warps") == null) {
                    player.sendMessage("§7Es gibt aktuell keine Warps.");
                    return true;
                }
                Set<String> warps = getConfig().getConfigurationSection("warps").getKeys(false);
                player.sendMessage("§7Verfügbare Warps: §e" + String.join(", ", warps));
                return true;
            }

            String warpName = args[0].toLowerCase();
            Location loc = getConfig().getLocation("warps." + warpName);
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
