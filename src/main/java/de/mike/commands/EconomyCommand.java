package de.mike.commands;

import de.mike.economy.EconomyManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class EconomyCommand implements CommandExecutor {

    private final EconomyManager economy;

    public EconomyCommand(EconomyManager economy) {
        this.economy = economy;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        String cmd = command.getName().toLowerCase();

        if (cmd.equals("money")) {
            if (args.length == 0) {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Nutze: /money <Spieler>");
                    return true;
                }
                player.sendMessage("§aDein Kontostand: §e" + economy.getBalance(player.getUniqueId()) + " Coins");
                return true;
            }
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage("§cSpieler ist nicht online!");
                return true;
            }
            sender.sendMessage("§aKontostand von §e" + target.getName() + "§a: §e" + economy.getBalance(target.getUniqueId()) + " Coins");
            return true;
        }

        if (cmd.equals("pay")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Nur für Spieler!");
                return true;
            }
            if (args.length != 2) {
                player.sendMessage("§cNutze: /pay <Spieler> <Betrag>");
                return true;
            }
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null || target.equals(player)) {
                player.sendMessage("§cUngültiger Empfänger!");
                return true;
            }
            double amount;
            try {
                amount = Double.parseDouble(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage("§cBitte gib eine gültige Zahl ein!");
                return true;
            }
            if (amount <= 0) {
                player.sendMessage("§cDer Betrag muss größer als 0 sein!");
                return true;
            }
            if (!economy.removeBalance(player.getUniqueId(), amount)) {
                player.sendMessage("§cDu hast nicht genug Coins!");
                return true;
            }
            economy.addBalance(target.getUniqueId(), amount);
            player.sendMessage("§aDu hast §e" + amount + " Coins §aan §e" + target.getName() + " §agesendet!");
            target.sendMessage("§aDu hast §e" + amount + " Coins §avon §e" + player.getName() + " §aerhalten!");
            return true;
        }

        if (cmd.equals("eco")) {
            if (args.length != 3) {
                sender.sendMessage("§cNutze: /eco <give|set|take> <Spieler> <Betrag>");
                return true;
            }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage("§cSpieler ist nicht online!");
                return true;
            }
            double amount;
            try {
                amount = Double.parseDouble(args[2]);
            } catch (NumberFormatException e) {
                sender.sendMessage("§cUngültiger Betrag!");
                return true;
            }
            switch (args[0].toLowerCase()) {
                case "give" -> economy.addBalance(target.getUniqueId(), amount);
                case "set" -> economy.setBalance(target.getUniqueId(), amount);
                case "take" -> economy.removeBalance(target.getUniqueId(), amount);
                default -> {
                    sender.sendMessage("§cNutze: /eco <give|set|take> <Spieler> <Betrag>");
                    return true;
                }
            }
            sender.sendMessage("§aKontostand von §e" + target.getName() + " §awurde aktualisiert (§e" + economy.getBalance(target.getUniqueId()) + " Coins§a).");
            return true;
        }

        return false;
    }
}
