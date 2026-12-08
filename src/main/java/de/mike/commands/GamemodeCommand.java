package de.mike.commands;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class GamemodeCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0 || args.length > 2) {
            sender.sendMessage("§cNutze: /gm <0|1|2|3> [Spieler]");
            return true;
        }

        GameMode mode = switch (args[0].toLowerCase()) {
            case "0", "s", "survival" -> GameMode.SURVIVAL;
            case "1", "c", "creative" -> GameMode.CREATIVE;
            case "2", "a", "adventure" -> GameMode.ADVENTURE;
            case "3", "sp", "spectator" -> GameMode.SPECTATOR;
            default -> null;
        };

        if (mode == null) {
            sender.sendMessage("§cUngültiger Spielmodus! Nutze 0, 1, 2 oder 3.");
            return true;
        }

        Player target;
        if (args.length == 2) {
            target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage("§cDer Spieler §e" + args[1] + " §cist nicht online!");
                return true;
            }
        } else {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("§cIn der Konsole musst du einen Spieler angeben: /gm <0|1|2|3> <Spieler>");
                return true;
            }
            target = player;
        }

        target.setGameMode(mode);
        target.sendMessage("§aDein Spielmodus wurde auf §e" + mode.name() + " §agesetzt!");

        if (!target.equals(sender)) {
            sender.sendMessage("§aSpielmodus von §e" + target.getName() + " §aauf §e" + mode.name() + " §agesetzt!");
        }

        return true;
    }
}
