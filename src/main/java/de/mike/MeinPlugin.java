package de.mike;

import org.bukkit.plugin.java.JavaPlugin;

public class MeinPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        getCommand("hello").setExecutor((sender, cmd, label, args) -> {
            sender.sendMessage("Hello, welcome to the server!");
            return true;
        });
    }
}
