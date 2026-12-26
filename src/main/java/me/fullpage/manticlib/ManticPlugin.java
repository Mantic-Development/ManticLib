package me.fullpage.manticlib;

import com.google.common.annotations.Beta;
import lombok.Getter;
import me.fullpage.manticlib.command.ManticCommand;
import me.fullpage.manticlib.settings.Settings;
import me.fullpage.manticlib.utils.Schedulers;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Getter
public class ManticPlugin extends JavaPlugin {


    /**
     * Use ManticPlugin#onInnerDisable() instead.
     */
    @Override
    public void onDisable() {
        super.onDisable();

        // Stop netty-thread listeners first so they never run against services onInnerDisable tears down.
        ManticLib lib = ManticLib.get();
        if (lib != null && lib.getNmsHandler() != null) {
            try {
                lib.getNmsHandler().removePacketListeners(this);
            } catch (NoSuchMethodError ignored) {
                // the legacy jar shades an older NMSLib without packet listeners
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
        try {
            onInnerDisable();
        } catch (Throwable t) {
            t.printStackTrace();
        }
        try {
            Settings.shutdownSaves(this, 10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            getLogger().warning("Interrupted while waiting for settings writes during shutdown");
        }
        HandlerList.unregisterAll(this);
        Schedulers.cancelAll(this);
        Set<ManticCommand> toClear = ManticCommand.getCommands(this);
        for (ManticCommand command : toClear) {
            if (command != null) {
                toClear.add(command);
            }
        }
        toClear.forEach(ManticCommand::unregister);
        toClear.clear();
    }

    public void onInnerDisable() {
    }

    private static final HashMap<String, String> providingPluginData = new HashMap<>();

    @Beta
    @NotNull
    public static JavaPlugin getProvidingPlugin(@NotNull Class<?> clazz) {
        JavaPlugin plugin = null;
        Throwable exception = null;
        try {
            plugin = JavaPlugin.getProvidingPlugin(clazz);
            if (!providingPluginData.containsKey(clazz.getName())) {
                providingPluginData.put(clazz.getName(), plugin.getName());
            }
        } catch (IllegalStateException e) {
            exception = e;
            try {
                String name = providingPluginData.get(clazz.getName());
                if (name != null) {
                    plugin = (JavaPlugin) Bukkit.getPluginManager().getPlugin(name);
                }
            } catch (Throwable ex) {
                exception = ex;
               plugin = null;
            }
        }
        if (plugin == null) {
            throw new IllegalStateException("\033[1;31mPlease do not use plugins like \"Plugman\" to load or unload a plugin during runtime. Instead use built-in reload commands in plugins or restart where possible.", exception);
        }
        return plugin;
    }


}
