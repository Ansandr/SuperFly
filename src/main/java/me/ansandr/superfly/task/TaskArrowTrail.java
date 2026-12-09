package me.ansandr.superfly.task;

import me.ansandr.superfly.ParticleTrail;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class TaskArrowTrail extends BukkitRunnable {

    private static final int MAX_AGE_TICKS = 200;   // 10 секунд, на всякий случай
    private static final int MAX_TRACKED = 300;     // защита от спама
    private static final double STEP = 0.6;         // шаг между частицами для быстрой стрелы
    private static final int MAX_STEPS = 6;

    private static class Tracked {
    final ParticleTrail trail;
    Location last;
    int age;

    Tracked(ParticleTrail trail) {

        this.trail = trail;
        }
    }

    private final Map<AbstractArrow, Tracked> tracked = new HashMap<>();

    public void track(AbstractArrow arrow, ParticleTrail trail) {
        if (tracked.size() >= MAX_TRACKED) return;
        tracked.put(arrow, new Tracked(trail));
    }

    @Override
    public void run() {
        Iterator<Map.Entry<AbstractArrow, Tracked>> it = tracked.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<AbstractArrow, Tracked> e = it.next();
            AbstractArrow arrow = e.getKey();
            Tracked t = e.getValue();

            boolean valid = arrow.isValid();
            boolean inBlock = arrow.isInBlock();
            int age = ++t.age;

            if ( !valid || inBlock || age > MAX_AGE_TICKS) {      // Если стрела не в полете
                it.remove();
                continue;
            }
            Location now = arrow.getLocation();
            draw(t, now);
            t.last = now;
        }
    }

    private void draw(Tracked t, Location now) {
        Location last = t.last;
        if (last == null || last.getWorld() != now.getWorld()) {
            t.trail.spawn(now);
            return;
        }
        double dx = now.getX() - last.getX();
        double dy = now.getY() - last.getY();
        double dz = now.getZ() - last.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        int steps = Math.clamp((int) Math.ceil(dist / STEP), 1, MAX_STEPS);
        for (int i = 1; i <= steps; i++) {
            double f = (double) i / steps;
            t.trail.spawn(last.clone().add(dx * f, dy * f, dz *f));
        }
    }
}