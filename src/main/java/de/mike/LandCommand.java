package de.mike;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class LandCommand implements CommandExecutor {

    private final LandManager landManager;

    public LandCommand(LandManager landManager) {
        this.landManager = landManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur für Spieler!");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("§eNutze: §7/land claim §8| §7/land unclaim §8| §7/land info");
            return true;
        }

        Location loc = player.getLocation();
        UUID owner = landManager.getOwner(loc);
        String sub = args[0].toLowerCase();

        if (sub.equals("claim")) {
            if (owner != null) {
                player.sendMessage("§cDieses 32x32-Grundstück gehört bereits jemandem!");
                return true;
            }
            landManager.claimPlot(loc, player.getUniqueId());

            int startX = Math.floorDiv(loc.getBlockX(), 32) * 32;
            int startZ = Math.floorDiv(loc.getBlockZ(), 32) * 32;
            player.sendMessage("§a32x32-Grundstück geclaimt! §7(X: " + startX + " bis " + (startX + 31) + ", Z: " + startZ + " bis " + (startZ + 31) + ")");
            return true;
        }

        if (sub.equals("unclaim")) {
            if (owner == null || !owner.equals(player.getUniqueId())) {
                player.sendMessage("§cDieses Grundstück gehört dir nicht!");
                return true;
            }
            landManager.unclaimPlot(loc);
            player.sendMessage("§aDein 32x32-Grundstück wurde freigegeben!");
            return true;
        }

        if (sub.equals("info")) {
            if (owner == null) {
                player.sendMessage("§7Dieses 32x32-Grundstück gehört §aniemandem§7.");
            } else {
                String ownerName = Bukkit.getOfflinePlayer(owner).getName();
                player.sendMessage("§7Besitzer dieses 32x32-Grundstücks: §e" + (ownerName != null ? ownerName : owner));
            }
            return true;
        }

        return true;
    }
}
