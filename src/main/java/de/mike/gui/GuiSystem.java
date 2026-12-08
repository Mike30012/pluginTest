package de.mike.gui;

import de.mike.MeinPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public class GuiSystem implements CommandExecutor, Listener {

    private final MeinPlugin plugin;
    private static final String SHOP_TITLE = "§6§lSMP Markt";
    private static final String WARPS_TITLE = "§b§lServer Warps";

    public GuiSystem(MeinPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur für Spieler!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("shop")) {
            openShopGui(player);
            return true;
        }

        if (command.getName().equalsIgnoreCase("warps")) {
            openWarpsGui(player);
            return true;
        }

        return false;
    }

    public void openShopGui(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, LegacyComponentSerializer.legacySection().deserialize(SHOP_TITLE));

        inv.setItem(10, createShopItem(Material.DIAMOND, "§bDiamant", 50.0, 25.0));
        inv.setItem(11, createShopItem(Material.NETHERITE_INGOT, "§8Netherite-Barren", 250.0, 120.0));
        inv.setItem(12, createShopItem(Material.GOLDEN_APPLE, "§6Goldener Apfel", 40.0, 15.0));
        inv.setItem(13, createShopItem(Material.EXPERIENCE_BOTTLE, "§aErfahrungsfläschchen", 15.0, 5.0));
        inv.setItem(14, createShopItem(Material.ENDER_PEARL, "§3Enderperle", 20.0, 8.0));
        inv.setItem(15, createShopItem(Material.COOKED_BEEF, "§eGebratenes Rindfleisch", 5.0, 2.0));
        inv.setItem(16, createShopItem(Material.ELYTRA, "§dElytra", 1000.0, 400.0));

        player.openInventory(inv);
    }

    public void openWarpsGui(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, LegacyComponentSerializer.legacySection().deserialize(WARPS_TITLE));

        if (plugin.getConfig().getConfigurationSection("warps") != null) {
            Set<String> warps = plugin.getConfig().getConfigurationSection("warps").getKeys(false);
            int slot = 0;
            for (String warp : warps) {
                if (slot >= 27) break;
                ItemStack item = new ItemStack(Material.ENDER_EYE);
                ItemMeta meta = item.getItemMeta();
                meta.displayName(LegacyComponentSerializer.legacySection().deserialize("§e" + warp));
                meta.lore(List.of(
                        LegacyComponentSerializer.legacySection().deserialize("§7Klicke zum Teleportieren!")
                ));
                item.setItemMeta(meta);
                inv.setItem(slot++, item);
            }
        }

        player.openInventory(inv);
    }

    private ItemStack createShopItem(Material mat, String name, double buyPrice, double sellPrice) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(LegacyComponentSerializer.legacySection().deserialize(name));
        meta.lore(List.of(
                LegacyComponentSerializer.legacySection().deserialize("§aLinksklick: §fKaufen für §e" + buyPrice + " Coins"),
                LegacyComponentSerializer.legacySection().deserialize("§cRechtsklick: §fVerkaufen für §e" + sellPrice + " Coins")
        ));
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = LegacyComponentSerializer.legacySection().serialize(event.getView().title());

        if (title.equals(SHOP_TITLE)) {
            event.setCancelled(true);
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.AIR) return;

            double buyPrice = getPrice(clicked.getType(), true);
            double sellPrice = getPrice(clicked.getType(), false);
            if (buyPrice <= 0) return;

            if (event.getClick() == ClickType.LEFT) {
                if (!plugin.getEconomyManager().removeBalance(player.getUniqueId(), buyPrice)) {
                    player.sendMessage("§cDu hast nicht genug Coins!");
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                    return;
                }
                player.getInventory().addItem(new ItemStack(clicked.getType(), 1));
                player.sendMessage("§aGekauft: §e1x " + clicked.getType().name() + " §afür §e" + buyPrice + " Coins§a!");
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
            } else if (event.getClick() == ClickType.RIGHT) {
                if (!player.getInventory().contains(clicked.getType(), 1)) {
                    player.sendMessage("§cDu hast dieses Item nicht im Inventar!");
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                    return;
                }
                player.getInventory().removeItem(new ItemStack(clicked.getType(), 1));
                plugin.getEconomyManager().addBalance(player.getUniqueId(), sellPrice);
                player.sendMessage("§aVerkauft: §e1x " + clicked.getType().name() + " §afür §e" + sellPrice + " Coins§a!");
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
            }
        }

        if (title.equals(WARPS_TITLE)) {
            event.setCancelled(true);
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() != Material.ENDER_EYE || !clicked.hasItemMeta()) return;

            Component display = clicked.getItemMeta().displayName();
            if (display == null) return;
            String warpName = LegacyComponentSerializer.legacySection().serialize(display).replace("§e", "");

            Location loc = plugin.getConfig().getLocation("warps." + warpName);
            if (loc != null) {
                player.closeInventory();
                player.teleport(loc);
                player.sendMessage("§aDu wurdest zu §e" + warpName + " §ateleportiert!");
                player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
            }
        }
    }

    private double getPrice(Material mat, boolean buy) {
        return switch (mat) {
            case DIAMOND -> buy ? 50.0 : 25.0;
            case NETHERITE_INGOT -> buy ? 250.0 : 120.0;
            case GOLDEN_APPLE -> buy ? 40.0 : 15.0;
            case EXPERIENCE_BOTTLE -> buy ? 15.0 : 5.0;
            case ENDER_PEARL -> buy ? 20.0 : 8.0;
            case COOKED_BEEF -> buy ? 5.0 : 2.0;
            case ELYTRA -> buy ? 1000.0 : 400.0;
            default -> -1;
        };
    }
}
