package com.akito_sekuna.candy;

import com.akito_sekuna.core.AkitosAddon;
import com.akito_sekuna.core.ReloadReason;
import com.akito_sekuna.core.api.ICoreAPI;
import com.akito_sekuna.candy.sweettooth.SweetToothCommand;
import com.akito_sekuna.candy.sweettooth.SweetToothManager;
import com.akito_sekuna.candy.effects.DriftEffect;
import com.akito_sekuna.candy.managers.DriftStore;
import com.akito_sekuna.candy.managers.EffectEngine;
import com.akito_sekuna.candy.managers.EffectsTracker;
import com.akito_sekuna.candy.managers.SettingsManager;
import com.akito_sekuna.candy.utils.DriftListener;
import com.akito_sekuna.candy.utils.CandyEffectListener;
import com.akito_sekuna.candy.utils.CandyMenuListener;
import com.akito_sekuna.candy.utils.PeaceEffectListener;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class Main extends JavaPlugin implements AkitosAddon {

    private static Main instance;
    private ICoreAPI coreAPI;

    private SweetToothManager sweetToothManager;
    private SettingsManager settingsManager;
    private DriftStore driftStore;
    private final EffectsTracker effectsTracker = new EffectsTracker();

    public static File getPluginFolder() {
        return new File(instance.getServer().getPluginsFolder(), "AkitosPlugins/AkitosCandy");
    }

    public static Main getInstance() {
        return instance;
    }

    public SweetToothManager getSweetToothManager() {
        return sweetToothManager;
    }

    public SettingsManager getSettingsManager() {
        return settingsManager;
    }

    public DriftStore getDriftStore() {
        return driftStore;
    }

    public EffectsTracker getEffectsTracker() {
        return effectsTracker;
    }

    public ICoreAPI getCoreAPI() {
        return coreAPI;
    }

    // --- AkitosAddon ---

    @Override
    public String getAddonName() {
        return "AkitosCandy";
    }

    @Override
    public String getAddonVersion() {
        return getPluginMeta().getVersion();
    }

    @Override
    public void onCoreReady(ICoreAPI api) {
        this.coreAPI = api;
        api.getMetrics().registerBarChart("candy_effects_triggered", effectsTracker::getAndReset);
    }

    @Override
    public void onCoreReload(ICoreAPI newApi, ReloadReason reason) {
        this.coreAPI = newApi;
        settingsManager = new SettingsManager(this);
        sweetToothManager = new SweetToothManager(this);
    }

    @Override
    public void onCoreShutdown() {}

    // --- Lifecycle ---

    @Override
    public void onEnable() {
        instance = this;

        com.akito_sekuna.core.Main.registerAddon(this);

        sweetToothManager = new SweetToothManager(this);
        settingsManager = new SettingsManager(this);
        driftStore = new DriftStore(this);

        PluginCommand candyCmd = getCommand("akitoscandy");
        if (candyCmd != null) {
            candyCmd.setExecutor(new MainCommand(this));
            candyCmd.setTabCompleter(new MainTabCompleter(this));
        } else {
            getLogger().severe("Failed to register 'akitoscandy' command, check plugin.yml!");
        }

        PluginCommand sweetToothCmd = getCommand("sweettooth");
        if (sweetToothCmd != null) {
            sweetToothCmd.setExecutor(new SweetToothCommand(this));
        } else {
            getLogger().severe("Failed to register 'sweettooth' command, check plugin.yml!");
        }

        getServer().getPluginManager().registerEvents(new CandyMenuListener(this), this);
        getServer().getPluginManager().registerEvents(new CandyEffectListener(this), this);
        getServer().getPluginManager().registerEvents(new PeaceEffectListener(), this);
        getServer().getPluginManager().registerEvents(new DriftListener(), this);
        Bukkit.getOnlinePlayers().forEach(DriftEffect::resume); // plugin reload with players online

        long decayInterval = settingsManager.getDecayInterval() * 20L;
        Bukkit.getScheduler().runTaskTimer(this, () ->
                sweetToothManager.decayAll(settingsManager.getDecayRate()), decayInterval, decayInterval);

        long crashInterval = settingsManager.getCrashInterval() * 20L;
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                for (String candy : sweetToothManager.getCandiesForPlayer(player.getUniqueId())) {
                    double score = sweetToothManager.getScore(player.getUniqueId(), candy);
                    EffectEngine.applyNegatives(player, candy, score, settingsManager);
                }
            }
        }, crashInterval, crashInterval);

        getLogger().info("AkitosCandy v" + getPluginMeta().getVersion() + " enabled!");
    }

    @Override
    public void onDisable() {
        DriftEffect.suspendAll();
        getLogger().info("AkitosCandy disabled!");
    }
}
