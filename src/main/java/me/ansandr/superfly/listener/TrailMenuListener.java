package me.ansandr.superfly.listener;

import me.ansandr.superfly.menu.TrailMenu;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

import java.net.http.WebSocket;

public class TrailMenuListener implements Listener {

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!((event.getInventory().getHolder()) instanceof TrailMenu menu)) return;
        event.setCancelled(true);
        if (event.getClickedInventory() != event.getInventory()) return;
        menu.handleClick(event.getSlot());
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof TrailMenu) {
            event.setCancelled(true);
        }
    }
}
