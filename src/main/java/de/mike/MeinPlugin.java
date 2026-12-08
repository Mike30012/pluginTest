package de.mike;

import de.mike.commands.BackSystem;
import de.mike.commands.GamemodeCommand;
import de.mike.commands.HomeCommand;
import de.mike.commands.SpawnCommand;
import de.mike.commands.WarpCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class MeinPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();

        getCommand("hello").setExecutor((sender, cmd, label, args) -> {
            sender.sendMessage("§aHello, welcome to the server!");
            return true;
        });

        getCommand("gm").setExecutor(new GamemodeCommand());

        WarpCommand warpCommand = new WarpCommand(this);
        getCommand("setwarp").setExecutor(warpCommand);
        getCommand("warp").setExecutor(warpCommand);
        getCommand("delwarp").setExecutor(warpCommand);

        SpawnCommand spawnCommand = new SpawnCommand(this);
        getCommand("setspawn").setExecutor(spawnCommand);
        getCommand("spawn").setExecutor(spawnCommand);
        getServer().getPluginManager().registerEvents(spawnCommand, this);

        HomeCommand homeCommand = new HomeCommand(this);
        getCommand("sethome").setExecutor(homeCommand);
        getCommand("home").setExecutor(homeCommand);
        getCommand("delhome").setExecutor(homeCommand);

        BackSystem backSystem = new BackSystem();
        getCommand("back").setExecutor(backSystem);
        getServer().getPluginManager().registerEvents(backSystem, this);
    }
}
