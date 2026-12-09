package me.ansandr.superfly.listener;

import me.ansandr.superfly.ArrowTrailManager;
import me.ansandr.superfly.ParticleTrail;
import me.ansandr.superfly.task.TaskArrowTrail;
import org.bukkit.Bukkit;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class ArrowTrailListener implements Listener {

    private final ArrowTrailManager manager;
    private final TaskArrowTrail task;

    public ArrowTrailListener(ArrowTrailManager manager, TaskArrowTrail task) {
        this.manager = manager;
        this.task = task;
    }

    @EventHandler
    public void onArrowShoot(ProjectileLaunchEvent event) {

        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;	// Если не стрела

        if (!(event.getEntity().getShooter() instanceof Player shooter)) return;
        if (!(shooter.hasPermission("arrowtrail.use"))) return;

        ParticleTrail trail = manager.getSelected(shooter);
        if (trail == null) return;

        task.track(arrow, trail);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        manager.loadFor(event.getPlayer());
    }

    @EventHandler
    public  void onQuit(PlayerQuitEvent event) {
        manager.clear(event.getPlayer().getUniqueId());
    }
}
