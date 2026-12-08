package de.mike.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TpaCommand implements CommandExecutor {

    // Speichert: Zielspieler-UUID -> Anfragender-Spieler-UUID
    private final Map<UUID, UUID> tpaRequests = new HashMap<>();

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur für Spieler!");
            return true;
        }

        String cmd = command.getName().toLowerCase();

        if (cmd.equals("tpa")) {
            if (args.length != 1) {
                player.sendMessage("§cNutze: /tpa <Spieler>");
                return true;
            }
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                player.sendMessage("§cDieser Spieler ist nicht online!");
                return true;
            }
            if (target.equals(player)) {
                player.sendMessage("§cDu kannst dir selbst keine Anfrage schicken!");
                return true;
            }

            tpaRequests.put(target.getUniqueId(), player.getUniqueId());
            player.sendMessage("§aTeleport-Anfrage an §e" + target.getName() + " §agesendet!");

            // Anklickbare Nachricht für den Zielspieler bauen
            Component message = Component.text(player.getName(), NamedTextColor.YELLOW)
                    .append(Component.text(" möchte sich zu dir teleportieren: ", NamedTextColor.GRAY))
                    .append(Component.text("[Annehmen]", NamedTextColor.GREEN)
                            .clickEvent(ClickEvent.runCommand("/tpaccept")))
                    .append(Component.text(" "))
                    .append(Component.text("[Ablehnen]", NamedTextColor.RED)
                            .clickEvent(ClickEvent.runCommand("/tpdeny")));

            target.sendMessage(message);
            return true;
        }

        if (cmd.equals("tpaccept")) {
            UUID requesterId = tpaRequests.remove(player.getUniqueId());
            if (requesterId == null) {
                player.sendMessage("§cDu hast keine offene Teleport-Anfrage!");
                return true;
            }
            Player requester = Bukkit.getPlayer(requesterId);
            if (requester == null) {
                player.sendMessage("§cDer Spieler ist nicht mehr online!");
                return true;
            }

            requester.teleport(player.getLocation());
            requester.sendMessage("§aAnfrage angenommen! Du wurdest zu §e" + player.getName() + " §ateleportiert.");
            player.sendMessage("§aDu hast die Anfrage von §e" + requester.getName() + " §aangenommen.");
            return true;
        }

        if (cmd.equals("tpdeny")) {
            UUID requesterId = tpaRequests.remove(player.getUniqueId());
            if (requesterId == null) {
                player.sendMessage("§cDu hast keine offene Teleport-Anfrage!");
                return true;
            }
            Player requester = Bukkit.getPlayer(requesterId);
            if (requester != null) {
                requester.sendMessage("§c" + player.getName() + " hat deine Teleport-Anfrage abgelehnt.");
            }
            player.sendMessage("§7Du hast die Anfrage abgelehnt.");
            return true;
        }

        return false;
    }
}
