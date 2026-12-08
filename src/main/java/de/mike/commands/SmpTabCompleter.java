package de.mike.commands;

import de.mike.MeinPlugin;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class SmpTabCompleter implements TabCompleter {

    private final MeinPlugin plugin;

    public SmpTabCompleter(MeinPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        String cmd = command.getName().toLowerCase();
        List<String> suggestions = new ArrayList<>();

        if (cmd.equals("gm")) {
            if (args.length == 1) {
                suggestions.addAll(List.of("0", "1", "2", "3", "survival", "creative", "adventure", "spectator"));
            } else if (args.length == 2) {
                for (Player online : Bukkit.getOnlinePlayers()) {
                    suggestions.add(online.getName());
                }
            }
        }

        if (cmd.equals("warp") || cmd.equals("delwarp")) {
            if (args.length == 1 && plugin.getConfig().getConfigurationSection("warps") != null) {
                Set<String> warps = plugin.getConfig().getConfigurationSection("warps").getKeys(false);
                suggestions.addAll(warps);
            }
        }

        if ((cmd.equals("home") || cmd.equals("delhome")) && sender instanceof Player player) {
            String basePath = "homes." + player.getUniqueId();
            if (args.length == 1 && plugin.getConfig().getConfigurationSection(basePath) != null) {
                Set<String> homes = plugin.getConfig().getConfigurationSection(basePath).getKeys(false);
                suggestions.addAll(homes);
            }
        }

        // Filtert die Vorschläge live nach dem, was der Spieler schon getippt hat
        String currentInput = args[args.length - 1].toLowerCase();
        return suggestions.stream()
                .filter(s -> s.toLowerCase().startsWith(currentInput))
                .toList();
    }
}
