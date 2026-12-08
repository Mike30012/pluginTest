package de.mike;

import de.mike.commands.BackSystem;
import de.mike.commands.EconomyCommand;
import de.mike.commands.GamemodeCommand;
import de.mike.commands.HomeCommand;
import de.mike.commands.ModerationCommand;
import de.mike.commands.SmpTabCompleter;
import de.mike.commands.SpawnCommand;
import de.mike.commands.TpaCommand;
import de.mike.commands.WarpCommand;
import de.mike.economy.EconomyManager;
import de.mike.gui.GuiSystem;
import de.mike.gui.PunishGui;
import de.mike.ranks.ScoreboardManager;
import org.bukkit.plugin.java.JavaPlugin;

public class MeinPlugin extends JavaPlugin {

    private EconomyManager economyManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.economyManager = new EconomyManager(this);
        SmpTabCompleter tabCompleter = new SmpTabCompleter(this);

        getCommand("hello").setExecutor((sender, cmd, label, args) -> {
            sender.sendMessage("§aHello, welcome to the server!");
            return true;
        });

        getCommand("gm").setExecutor(new GamemodeCommand());
        getCommand("gm").setTabCompleter(tabCompleter);

        WarpCommand warpCommand = new WarpCommand(this);
        getCommand("setwarp").setExecutor(warpCommand);
        getCommand("warp").setExecutor(warpCommand);
        getCommand("warp").setTabCompleter(tabCompleter);
        getCommand("delwarp").setExecutor(warpCommand);
        getCommand("delwarp").setTabCompleter(tabCompleter);

        SpawnCommand spawnCommand = new SpawnCommand(this);
        getCommand("setspawn").setExecutor(spawnCommand);
        getCommand("spawn").setExecutor(spawnCommand);
        getServer().getPluginManager().registerEvents(spawnCommand, this);

        HomeCommand homeCommand = new HomeCommand(this);
        getCommand("sethome").setExecutor(homeCommand);
        getCommand("home").setExecutor(homeCommand);
        getCommand("home").setTabCompleter(tabCompleter);
        getCommand("delhome").setExecutor(homeCommand);
        getCommand("delhome").setTabCompleter(tabCompleter);

        BackSystem backSystem = new BackSystem();
        getCommand("back").setExecutor(backSystem);
        getServer().getPluginManager().registerEvents(backSystem, this);

        TpaCommand tpaCommand = new TpaCommand();
        getCommand("tpa").setExecutor(tpaCommand);
        getCommand("tpaccept").setExecutor(tpaCommand);
        getCommand("tpdeny").setExecutor(tpaCommand);

        EconomyCommand economyCommand = new EconomyCommand(economyManager);
        getCommand("money").setExecutor(economyCommand);
        getCommand("pay").setExecutor(economyCommand);
        getCommand("eco").setExecutor(economyCommand);

        ScoreboardManager scoreboardManager = new ScoreboardManager(this);
        getServer().getPluginManager().registerEvents(scoreboardManager, this);

        GuiSystem guiSystem = new GuiSystem(this);
        getCommand("shop").setExecutor(guiSystem);
        getCommand("warps").setExecutor(guiSystem);
        getServer().getPluginManager().registerEvents(guiSystem, this);

        ModerationCommand modCommand = new ModerationCommand();
        getCommand("kick").setExecutor(modCommand);
        getCommand("ban").setExecutor(modCommand);
        getCommand("tempban").setExecutor(modCommand);
        getCommand("unban").setExecutor(modCommand);

        PunishGui punishGui = new PunishGui();
        getCommand("punish").setExecutor(punishGui);
        getServer().getPluginManager().registerEvents(punishGui, this);
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }
}
