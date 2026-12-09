package me.ansandr.superfly.menu;

import me.ansandr.superfly.ArrowTrailManager;
import me.ansandr.superfly.ParticleTrail;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrailMenu implements InventoryHolder {

    private final ArrowTrailManager manager;
    private final Player player;
    private final Inventory inventory;
    private final Map<Integer, String> slots = new HashMap<>();
    private int styleSlots;   // сколько слотов выделено для стилей // final почему-то не работает
    private int offSlot;                                            // тоже

    public TrailMenu(ArrowTrailManager manager, Player player) {

        this.manager = manager;
        this.player = player;
        this.styleSlots = styleSlots;
        int n = manager.getStyles().size();
        int rows = Math.min(6, (n + 8) / 9 + 1);
        this.styleSlots = (rows - 1) * 9;
        this.offSlot = styleSlots + 4;
        this.inventory = Bukkit.createInventory(this, rows * 9, Component.text("Следы стрел"));
        render();
    }

    public void open() {
        player.openInventory(inventory);
    }

    private  void render() {
        inventory.clear();
        slots.clear();
        ParticleTrail curent = manager.getSelected(player);

        int slot = 0;
        for (ParticleTrail t : manager.getStyles()) {
            if (slot >= styleSlots) break;
            boolean owned = manager.canUse(player, t);
            boolean active = curent != null && curent.id().equals(t.id());

            ItemStack item = new ItemStack(t.icon());
            ItemMeta meta = item.getItemMeta();
            NamedTextColor nameColor = active ? NamedTextColor.GREEN : owned ?
                    NamedTextColor.YELLOW : NamedTextColor.GRAY;
            meta.displayName(line(t.displayName(), nameColor));

            List<Component> lore = new ArrayList<>();
            if (active) {
                lore.add(line("Выбран", NamedTextColor.GREEN));
                meta.setEnchantmentGlintOverride(true);
            } else if (owned) {
                lore.add(line("Нажмите, что бы выбрать", NamedTextColor.GRAY));
            } else {
                lore.add(line("Недоступно", NamedTextColor.RED));
                lore.add(line("Приобретается на сайте", NamedTextColor.RED));
            }
            meta.lore(lore);
            item.setItemMeta(meta);

            inventory.setItem(slot, item);
            slots.put(slot, t.id());
            slot++;
        }

        ItemStack off = new ItemStack(Material.BARRIER);
        ItemMeta offMeta = off.getItemMeta();
        offMeta.displayName(line("Выключить след", NamedTextColor.RED));
        off.setItemMeta(offMeta);
        inventory.setItem(offSlot, off);
    }

    //
    public void handleClick(int slot) {
        if (slot == offSlot) {
            manager.deselect(player);
            click();
            render();
        }
        String id = slots.get(slot);
        if (id == null) return;
        ParticleTrail trail = manager.getStyle(id);
        if (trail == null) return;

        if (!manager.canUse(player, trail)) {
            player.sendMessage(line("Этот стиль не куплен", NamedTextColor.RED));
            return;
        }
        manager.select(player, id);
        click();
        render();
    }

    private void click() {
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HARP, 1f, 12f);
    }

    private static Component line(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
    @Override
    public @NotNull Inventory getInventory() {
        return null;
    }
}
