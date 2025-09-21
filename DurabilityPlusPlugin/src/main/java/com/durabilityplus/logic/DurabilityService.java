package com.durabilityplus.logic;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent; // ← CORRECT PACKAGE
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerItemMendEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.Random;

public class DurabilityService implements Listener {

    private final Plugin plugin;
    private final MaterialMatcher matcher;
    private final Random rng = new Random();

    public DurabilityService(Plugin plugin, MaterialMatcher matcher) {
        this.plugin = plugin;
        this.matcher = matcher;
    }

    // Core durability scaling
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemDamage(PlayerItemDamageEvent e) {
        Player p = e.getPlayer();
        ItemStack item = e.getItem();
        if (item == null || item.getType() == Material.AIR) return;
        
        //Ignoring unbreakable items
        if (item.hasItemMeta() && item.getItemMeta() instanceof Damageable d && d.isUnbreakable()) {
          return;
}

        // Armor include toggle
        if (!plugin.getConfig().getBoolean("includeArmor", true)) {
            if (isArmorItem(item.getType())) return;
        }

        double factor = effectiveMultiplier(p, item.getType());
        if (factor <= 0.0) {
            e.setCancelled(true); // never breaks
            return;
        }

        // Expected damage scaling via fractional roll
        int baseDamage = e.getDamage(); // usually 1
        double expected = baseDamage * factor;
        int out = (int) Math.floor(expected);
        double frac = expected - out;
        if (rng.nextDouble() < frac) out++;

        if (out <= 0) {
            e.setCancelled(true); // negate this tick's damage
            return;
        }

        e.setDamage(out);

        // Update our lore line if enabled
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            var loreUtil = ((com.durabilityplus.DurabilityPlusPlugin) plugin).getLoreUtil();
            if (loreUtil != null) loreUtil.updateLore(item);
        });
    }

    private boolean isArmorItem(Material m) {
        String n = m.name();
        return n.endsWith("_HELMET") || n.endsWith("_CHESTPLATE") || n.endsWith("_LEGGINGS") || n.endsWith("_BOOTS")
                || n.equals("ELYTRA");
    }

    // Elytra: optionally block anvil repair
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrepareAnvil(PrepareAnvilEvent e) {
        var cfg = plugin.getConfig();
        if (cfg.getBoolean("elytra.repairable", true)) return;

        var inv = e.getInventory();
        ItemStack left = inv.getItem(0); // left input
        ItemStack right = inv.getItem(1); // right input
        if (left == null || right == null) return;

        if (left.getType() == Material.ELYTRA || right.getType() == Material.ELYTRA) {
            e.setResult(null);
        }
    }

    // Elytra: optionally block mending restoring durability
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemMend(PlayerItemMendEvent e) {
        var cfg = plugin.getConfig();
        if (cfg.getBoolean("elytra.repairable", true)) return;
        if (e.getItem().getType() == Material.ELYTRA) {
            e.setCancelled(true);
        }
    }

// Set the Unbreakable flag on the item in the player's main hand.
// Returns true if changed/applied, false if not applicable.
public boolean setUnbreakable(Player p, boolean value) {
    ItemStack item = p.getInventory().getItem(EquipmentSlot.HAND);
    if (item == null || item.getType() == Material.AIR) return false;

    ItemMeta meta = item.getItemMeta();
    if (!(meta instanceof Damageable d)) return false;

    if (d.isUnbreakable() == value) {
        // Already in desired state; still refresh lore for consistency
        item.setItemMeta(meta);
        ((com.durabilityplus.DurabilityPlusPlugin) plugin).getLoreUtil().updateLore(item);
        return true;
    }

    d.setUnbreakable(value);
    item.setItemMeta(meta);
    ((com.durabilityplus.DurabilityPlusPlugin) plugin).getLoreUtil().updateLore(item);
    return true;
}

public boolean toggleUnbreakable(Player p) {
    ItemStack item = p.getInventory().getItem(EquipmentSlot.HAND);
    if (item == null || item.getType() == Material.AIR) return false;
    ItemMeta meta = item.getItemMeta();
    if (!(meta instanceof Damageable d)) return false;
    return setUnbreakable(p, !d.isUnbreakable());
}

    // ===== Multipliers =====

    private double effectiveMultiplier(Player p, Material mat) {
    FileConfiguration cfg = plugin.getConfig();

    // 1) base = global
    double base = cfg.getDouble("globalMultiplier", 1.0);

    // 2) per-world OVERRIDE (if present, replace base)
    var worldMap = cfg.getConfigurationSection("perWorldMultipliers");
    if (worldMap != null) {
        String w = p.getWorld().getName();
        if (worldMap.isDouble(w)) {
            base = worldMap.getDouble(w, base); // OVERRIDE, not multiply
        }
    }

    // 3) per-item OVERRIDE (if present, replace base)
    // Elytra gets its own default fallback if no explicit per-item entry exists.
    if (mat == Material.ELYTRA) {
        double elyFallback = cfg.getDouble("elytra.multiplier", base);
        base = matcher.resolve(mat, elyFallback); // per-item (or elytra default) overrides world/global
    } else {
        base = matcher.resolve(mat, base); // per-item overrides world/global
    }

    // 4) donor permission BONUS (multiplies at the end)
    var donor = cfg.getConfigurationSection("donorBonuses");
    if (donor != null) {
        for (String key : donor.getKeys(false)) {
            String perm = "durabilityplus.bonus." + key;
            if (p.hasPermission(perm)) {
                base *= donor.getDouble(key, 1.0);
                break; // first match wins
            }
        }
    }

    return base;
}

    // ===== Item edit helpers for commands =====

    public boolean addDurability(Player p, int amount) {
        ItemStack item = p.getInventory().getItem(EquipmentSlot.HAND);
        if (item == null) return false;
        var meta = item.getItemMeta();
        if (!(meta instanceof Damageable d)) return false;
        int max = item.getType().getMaxDurability();
        if (max <= 0) return false;

        int damage = Math.max(0, d.getDamage() - amount); // adding durability reduces damage
        d.setDamage(Math.min(max, Math.max(0, damage)));
        item.setItemMeta(meta);
        ((com.durabilityplus.DurabilityPlusPlugin) plugin).getLoreUtil().updateLore(item);
        return true;
    }

    public boolean takeDurability(Player p, int amount) {
        ItemStack item = p.getInventory().getItem(EquipmentSlot.HAND);
        if (item == null) return false;
        var meta = item.getItemMeta();
        if (!(meta instanceof Damageable d)) return false;
        int max = item.getType().getMaxDurability();
        if (max <= 0) return false;

        int damage = Math.min(max, d.getDamage() + amount);
        d.setDamage(damage);
        item.setItemMeta(meta);
        ((com.durabilityplus.DurabilityPlusPlugin) plugin).getLoreUtil().updateLore(item);
        return true;
    }

    public boolean setRemaining(Player p, int remaining) {
        ItemStack item = p.getInventory().getItem(EquipmentSlot.HAND);
        if (item == null) return false;
        var meta = item.getItemMeta();
        if (!(meta instanceof Damageable d)) return false;
        int max = item.getType().getMaxDurability();
        if (max <= 0) return false;

        int clampedRemaining = Math.max(0, Math.min(max, remaining));
        int damage = max - clampedRemaining;
        d.setDamage(damage);
        item.setItemMeta(meta);
        ((com.durabilityplus.DurabilityPlusPlugin) plugin).getLoreUtil().updateLore(item);
        return true;
    }
}
