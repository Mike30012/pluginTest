package de.mike.gui;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.ban.BanListType;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PunishGui implements CommandExecutor, Listener {

    private static final String GUI_TITLE = "§4§lSpieler Bestrafen";
    private final Map<UUID, String> punishTargets = new HashMap<>();

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player staff)) {
            sender.sendMessage("Nur für Spieler!");
            return true;
        }
        if (args.length != 1) {
            staff.sendMessage("§cNutze: /punish <Spieler>");
            return true;
        }

        punishTargets.put(staff.getUniqueId(), args[0]);
        openPunishMenu(staff, args[0]);
        return true;
    }

    private void openPunishMenu(Player staff, String targetName) {
        Inventory inv = Bukkit.createInventory(null, 27, LegacyComponentSerializer.legacySection().deserialize(GUI_TITLE));

        inv.setItem(10, createReasonItem(Material.DIAMOND_SWORD, "§c1. Hacking / Cheats", "§7Dauer: §e30 Tage Bann"));
        inv.setItem(11, createReasonItem(Material.TNT, "§c2. Griefing / Diebstahl", "§7Dauer: §e7 Tage Bann"));
        inv.setItem(12, createReasonItem(Material.COMMAND_BLOCK, "§43. Bugusing / Duping", "§7Dauer: §4Permanent"));
        inv.setItem(13, createReasonItem(Material.WRITABLE_BOOK, "§e4. Beleidigung / Chat", "§7Dauer: §e1 Tag Bann"));
        inv.setItem(14, createReasonItem(Material.PLAYER_HEAD, "§45. Bannumgehung / Alt", "§7Dauer: §4Permanent"));
        inv.setItem(15, createReasonItem(Material.PAPER, "§66. Fremdwerbung", "§7Dauer: §e3 Tage Bann"));
        inv.setItem(16, createReasonItem(Material.IRON_BOOTS, "§aVerwarnung (Kick)", "§7Aktion: §fSofortiger Kick"));

        staff.openInventory(inv);
    }

    private ItemStack createReasonItem(Material mat, String title, String durationLore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(LegacyComponentSerializer.legacySection().deserialize(title));
        meta.lore(List.of(
                LegacyComponentSerializer.legacySection().deserialize(durationLore),
                LegacyComponentSerializer.legacySection().deserialize("§8Klicke zum Ausführen")
        ));
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onPunishClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player staff)) return;
        String title = LegacyComponentSerializer.legacySection().serialize(event.getView().title());
        if (!title.equals(GUI_TITLE)) return;

        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        String targetName = punishTargets.get(staff.getUniqueId());
        if (targetName == null) return;

        String reason;
        long minutes; // -1 = permanent, 0 = nur kick

        switch (clicked.getType()) {
            case DIAMOND_SWORD -> { reason = "Hacking / Unerlaubte Client-Mods"; minutes = 60L * 24 * 30; }
            case TNT -> { reason = "Griefing / Diebstahl"; minutes = 60L * 24 * 7; }
            case COMMAND_BLOCK -> { reason = "Bugusing / Duping"; minutes = -1; }
            case WRITABLE_BOOK -> { reason = "Beleidigung / Toxisches Verhalten"; minutes = 60L * 24; }
            case PLAYER_HEAD -> { reason = "Bannumgehung / Alt-Account"; minutes = -1; }
            case PAPER -> { reason = "Fremdwerbung"; minutes = 60L * 24 * 3; }
            case IRON_BOOTS -> { reason = "Verwarnung / Regelverstoß"; minutes = 0; }
            default -> { return; }
        }

        staff.closeInventory();
        punishTargets.remove(staff.getUniqueId());
        staff.playSound(staff.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 1f);

        if (minutes == 0) {
            Player onlineTarget = Bukkit.getPlayer(targetName);
            if (onlineTarget != null) {
                onlineTarget.kick(LegacyComponentSerializer.legacySection().deserialize("§cDu wurdest gekickt!\n§7Grund: §f" + reason));
                Bukkit.broadcast(LegacyComponentSerializer.legacySection().deserialize("§e" + targetName + " §cwurde gekickt (§7" + reason + "§c)."));
            } else {
                staff.sendMessage("§cSpieler ist nicht online (für einen Kick muss er online sein).");
            }
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
        BanList<PlayerProfile> banList = Bukkit.getBanList(BanListType.PROFILE);

        if (minutes < 0) {
            banList.addBan(target.getPlayerProfile(), reason, (Date) null, staff.getName());
            if (target.isOnline() && target.getPlayer() != null) {
                target.getPlayer().kick(LegacyComponentSerializer.legacySection().deserialize("§4Du wurdest permanent gebannt!\n§7Grund: §f" + reason));
            }
            Bukkit.broadcast(LegacyComponentSerializer.legacySection().deserialize("§e" + targetName + " §4wurde permanent gebannt (§7" + reason + "§4)."));
        } else {
            Instant expires = Instant.now().plus(minutes, ChronoUnit.MINUTES);
            banList.addBan(target.getPlayerProfile(), reason, expires, staff.getName());
            if (target.isOnline() && target.getPlayer() != null) {
                target.getPlayer().kick(LegacyComponentSerializer.legacySection().deserialize("§cDu wurdest temporär gebannt!\n§7Grund: §f" + reason));
            }
            Bukkit.broadcast(LegacyComponentSerializer.legacySection().deserialize("§e" + targetName + " §cwurde gebannt (§7" + reason + "§c)."));
        }
    }
}
