package me.ansandr.superfly;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.*;

public class ArrowTrailManager {

    private final SuperFly plugin;
    private final TrailStorage storage;
    private final Map<String, ParticleTrail> styles = new LinkedHashMap<>();
    private final Map<UUID, String> selected = new HashMap<>();

    public ArrowTrailManager(SuperFly plugin) {
        this.plugin = plugin;
        this.storage = new TrailStorage(plugin);
    }

    //на случай перезагрузки
    public void start() {
        storage.open();
        for (Player p : plugin.getServer().getOnlinePlayers()) loadFor(p);
    }

    public void stop() {
        storage.close();
        selected.clear();
    }

    public void load() {
        styles.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("arrowtrail.styles");
        if (section == null) return;
        for (String id : section.getKeys(false)) {
            ConfigurationSection s = section.getConfigurationSection(id);
            ParticleTrail trail = s == null ? null : ParticleTrail.fromComfig(id, s);
            if (trail == null) {
                plugin.getLogger().warning("Allow trail style " + id + " skipped: invalid particle/data");
                continue;
            }
            styles.put(id, trail);
        }
        selected.values().removeIf(id -> !styles.containsKey(id));  //Если стиль пропал из конфига
    }

    public Collection<ParticleTrail> getStyles() {
        return styles.values();
    }

    public  ParticleTrail getStyle(String id) {
        return styles.get(id);
    }

    // Куплен ли стиль полета у игрока
    public boolean canUse(Player player, ParticleTrail trail) {
        return player.hasPermission("arrowtrail.use")
                    && player.hasPermission("arrowtrail.style" + trail.id());
    }

    public boolean select(Player player, String id) {
        ParticleTrail trail = styles.get(id);
        if (trail == null || !canUse(player, trail)) return false;
        selected.put(player.getUniqueId(), id);
        storage.saveAsync(player.getUniqueId(), id);
        return true;
    }

    public void deselect(Player player) {
        selected.remove(player.getUniqueId());
        storage.saveAsync(player.getUniqueId(), null);
    }

    public ParticleTrail getSelected(Player player) {
        String id = selected.get(player.getUniqueId());
        ParticleTrail trail = id == null ? null : styles.get(id);
        return trail != null && canUse(player, trail) ? trail : null;
    }

    public void loadFor(Player player) {
        UUID uuid = player.getUniqueId();
        storage.loadAsync(uuid, style -> {
            if (style != null && plugin.getServer().getPlayer(uuid) != null) {
                selected.put(uuid, style);
            }
        });
    }

    public void clear(UUID uuid) {
        selected.remove(uuid);
    }
}
