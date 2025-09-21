package com.durabilityplus;

import com.durabilityplus.cmd.DurabilityCommands;
import com.durabilityplus.logic.DurabilityService;
import com.durabilityplus.logic.LoreUtil;
import com.durabilityplus.cmd.DurabilityTabCompleter;
import com.durabilityplus.logic.MaterialMatcher;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class DurabilityPlusPlugin extends JavaPlugin {

    private DurabilityService service;
    private LoreUtil loreUtil;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        MaterialMatcher matcher = new MaterialMatcher(getConfig());
        service = new DurabilityService(this, matcher);
        loreUtil = new LoreUtil(this);

        // Listeners
        Bukkit.getPluginManager().registerEvents(service, this);

        // Commands
        getCommand("durabilityplus").setExecutor(new DurabilityCommands(this, service));
        getCommand("durabilityplus").setTabCompleter(new DurabilityTabCompleter());

        // Update lore on already-online players’ main-hand item (small QoL)
        Bukkit.getOnlinePlayers().forEach(p -> loreUtil.refreshHandItemLore(p));
    }

    @Override
    public void onDisable() {
        // nothing persistent to save; config-driven
    }

    public DurabilityService getService() { return service; }
    public LoreUtil getLoreUtil() { return loreUtil; }
}
