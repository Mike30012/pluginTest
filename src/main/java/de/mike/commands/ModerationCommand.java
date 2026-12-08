package de.mike.commands;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.ban.BanListType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;

public class ModerationCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        String cmd = command.getName().toLowerCase();

        if (cmd.equals("kick")) {
            if (args.length < 1) {
                sender.sendMessage("§cNutze: /kick <Spieler> [Grund]");
                return true;
            }
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage("§cDieser Spieler ist nicht online!");
                return true;
            }
            String reason = args.length > 1 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length)) : "Regelverstoß";
            Component kickMsg = LegacyComponentSerializer.legacySection().deserialize("§cDu wurdest gekickt!\n§7Grund: §f" + reason);
            target.kick(kickMsg);
            Bukkit.broadcast(LegacyComponentSerializer.legacySection().deserialize("§e" + target.getName() + " §cwurde von §e" + sender.getName() + " §cgekickt (§7" + reason + "§c)."));
            return true;
        }

        if (cmd.equals("ban")) {
            if (args.length < 1) {
                sender.sendMessage("§cNutze: /ban <Spieler> [Grund]");
                return true;
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
            String reason = args.length > 1 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length)) : "Permanent gebannt";

            BanList<PlayerProfile> banList = Bukkit.getBanList(BanListType.PROFILE);
            banList.addBan(target.getPlayerProfile(), reason, (Date) null, sender.getName());

            if (target.isOnline() && target.getPlayer() != null) {
                target.getPlayer().kick(LegacyComponentSerializer.legacySection().deserialize("§4Du wurdest permanent gebannt!\n§7Grund: §f" + reason));
            }
            Bukkit.broadcast(LegacyComponentSerializer.legacySection().deserialize("§e" + args[0] + " §4wurde permanent gebannt (§7" + reason + "§4)."));
            return true;
        }

        if (cmd.equals("tempban")) {
            if (args.length < 2) {
                sender.sendMessage("§cNutze: /tempban <Spieler> <Minuten> [Grund]");
                return true;
            }
            long minutes;
            try {
                minutes = Long.parseLong(args[1]);
            } catch (NumberFormatException e) {
                sender.sendMessage("§cBitte gib eine gültige Minutenzahl an!");
                return true;
            }
            if (minutes <= 0) {
                sender.sendMessage("§cDie Dauer muss größer als 0 Minuten sein!");
                return true;
            }

            OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
            String reason = args.length > 2 ? String.join(" ", Arrays.copyOfRange(args, 2, args.length)) : "Temporärer Bann";
            Instant expires = Instant.now().plus(minutes, ChronoUnit.MINUTES);

            BanList<PlayerProfile> banList = Bukkit.getBanList(BanListType.PROFILE);
            banList.addBan(target.getPlayerProfile(), reason, expires, sender.getName());

            if (target.isOnline() && target.getPlayer() != null) {
                target.getPlayer().kick(LegacyComponentSerializer.legacySection().deserialize("§cDu wurdest für §e" + minutes + " Minuten §cgebannt!\n§7Grund: §f" + reason));
            }
            Bukkit.broadcast(LegacyComponentSerializer.legacySection().deserialize("§e" + args[0] + " §cwurde für §e" + minutes + " Min. §cgebannt (§7" + reason + "§c)."));
            return true;
        }

        if (cmd.equals("unban")) {
            if (args.length != 1) {
                sender.sendMessage("§cNutze: /unban <Spieler>");
                return true;
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
            BanList<PlayerProfile> banList = Bukkit.getBanList(BanListType.PROFILE);

            if (!banList.isBanned(target.getPlayerProfile())) {
                sender.sendMessage("§cDieser Spieler ist gar nicht gebannt!");
                return true;
            }
            banList.pardon(target.getPlayerProfile());
            sender.sendMessage("§aDer Spieler §e" + args[0] + " §awurde entbannt!");
            return true;
        }

        return false;
    }
}
