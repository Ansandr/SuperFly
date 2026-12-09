package me.ansandr.superfly;

import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public record ParticleTrail(String id, String displayName, Particle particle, int count,
                            double offsetX, double offsetY, double offsetZ,
                            double speed, Object data, Material icon) {

    // Если конфиг некорректен
    public static ParticleTrail fromComfig(String id, ConfigurationSection s) {
        Particle particle = Registry.PARTICLE_TYPE.get(
                NamespacedKey.minecraft(s.getString("particle", "").toLowerCase()));
        if (particle == null) return  null;

        Class<?> type = particle.getDataType();
        Object data;
        if (type == Void.class) {
            data = null;
        } else if (type == Particle.DustOptions.class) {
            Color color = parseColor(s.getString("color"));
            if (color == null) return null;
            data = new Particle.DustOptions(color, (float) s.getDouble("size", 1.0));
        } else if (type == Float.class) {
            data = (float) s.getDouble("power", 1.0);
        } else {
            return null;
        }

        List<Double> off = s.getDoubleList("offset");
        double ox = off.size() == 3 ? off.get(0) : 0;
        double oy = off.size() == 3 ? off.get(1) : 0;
        double oz = off.size() == 3 ? off.get(2) : 0;

        Material icon = Material.matchMaterial(s.getString("icon", "BRAIN_CORAL"));
        if (icon == null || !icon.isItem()) icon = Material.BRAIN_CORAL;

        return new ParticleTrail(id, s.getString("name", id), particle,
                Math.max(1, s.getInt("count", 1)), ox, oy, oz, s.getDouble("speed", 0), data, icon);
    }

    public void spawn(Location loc) {
        loc.getWorld().spawnParticle(particle, loc, count, offsetX, offsetY, offsetZ, speed, data);
    }

    private static  Color parseColor(String raw) {
        if (raw == null) return null;
        String[] p = raw.split(",");
        if (p.length != 3) return null;
        try {
            return Color.fromRGB(Integer.parseInt(p[0].trim()),
                    Integer.parseInt(p[1].trim()), Integer.parseInt(p[2].trim()));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
