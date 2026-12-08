package de.mike.ranks;

import de.mike.MeinPlugin;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

public class ScoreboardManager implements Listener {

    private final MeinPlugin plugin;
    private LuckPerms luckPerms;

    public ScoreboardManager(MeinPlugin plugin) {
        this.plugin = plugin;

        RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        if (provider != null) {
            this.luckPerms = provider.getProvider();
        }

        // Aktualisiert alle 2 Sekunden (40 Ticks) Scoreboard & Tablist live
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player online : Bukkit.getOnlinePlayers()) {
                updateTablist(online);
                updateScoreboard(online);
            }
        }, 20L, 40L);
    }

    public String getPrefix(Player player) {
        if (luckPerms == null) {
            return "§7Spieler";
        }
        User user = luckPerms.getUserManager().getUser(player.getUniqueId());
        if (user == null) {
            return "§7Spieler";
        }
        String prefix = user.getCachedData().getMetaData().getPrefix();
        if (prefix == null || prefix.isEmpty()) {
            return "§7Spieler";
        }
        // Wandelt &-Farbcodes aus LuckPerms in §-Farbcodes um
        return prefix.replace("&", "§");
    }

    public void updateTablist(Player player) {
        String prefix = getPrefix(player);
        player.playerListName(LegacyComponentSerializer.legacySection().deserialize(prefix + " §f" + player.getName()));
    }

    public void updateScoreboard(Player player) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective obj = board.registerNewObjective("smp", Criteria.DUMMY,
                LegacyComponentSerializer.legacySection().deserialize("§6§lDEIN SMP"));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        String prefix = getPrefix(player);
        double coins = plugin.getEconomyManager().getBalance(player.getUniqueId());
        int online = Bukkit.getOnlinePlayers().size();

        obj.getScore("§7----------------").setScore(6);
        obj.getScore("§fRang: " + prefix).setScore(5);
        obj.getScore(" ").setScore(4);
        obj.getScore("§fCoins: §e" + coins).setScore(3);
        obj.getScore("  ").setScore(2);
        obj.getScore("§fOnline: §a" + online).setScore(1);
        obj.getScore("§7---------------- ").setScore(0);

        player.setScoreboard(board);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        updateTablist(player);
        updateScoreboard(player);
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        String prefix = getPrefix(player);
        Component prefixComp = LegacyComponentSerializer.legacySection().deserialize(prefix + " §f" + player.getName() + " §8» §f");

        event.renderer((source, sourceDisplayName, message, viewer) ->
                prefixComp.append(message));
    }
}
