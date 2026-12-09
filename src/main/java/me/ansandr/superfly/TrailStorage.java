package me.ansandr.superfly;

import org.bukkit.Bukkit;

import java.io.File;
import java.sql.*;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class TrailStorage {

    private final SuperFly plugin;
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SuperCosmetic-D8");
       t.setDaemon(true);
       return t;
    });
    private Connection connection;

    public TrailStorage(SuperFly plugin) {
        this.plugin = plugin;
    }

    public boolean open() {
        try {
            plugin.getDataFolder().mkdirs();
            File file = new File(plugin.getDataFolder(), "data.db");
            connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
            try (Statement st = connection.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS arrow_trail_selection ("
                        + "uuid TEXT PRIMARY KEY, style TEXT NOT NULL)");
            }
            return true;
        } catch (SQLException e) {
            plugin.getLogger().severe("Cannot open SQLite database, selection will not be saved: " + e.getMessage());
            connection = null;
            return false;
        }
    }

    //Читает выбранный стиль в отдельном потоке, callback в главном потоке

    public void loadAsync(UUID uuid, Consumer<String> callback) {
        if (executor.isShutdown()) return;
        executor.execute(() -> {
            String style = null;
            if (connection != null) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "SELECT style FROM arrow_trail_selection WHERE uuid = ?")) {
                    ps.setString(1, uuid.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) style = rs.getString(1);
                    }
                } catch (SQLException e) {
                    plugin.getLogger().warning("Load failed for " + uuid + ": " + e.getMessage());
                }
            }
            final String result = style;
            if (plugin.isEnabled()) {
                Bukkit.getScheduler().runTask(plugin, () -> callback.accept(result));
            }
        });
    }

    // style == null -- удалить запись (эффект выкл.)

    public void saveAsync(UUID uuid, String style) {
        if (executor.isShutdown()) return;
        executor.execute(() -> {
            if (connection == null) return;
            String sql = style == null
                    ? "DELETE FROM arrow_trail_selection WHERE uuid = ?"
                    : "INSERT OR REPLACE INTO arrow_trail_selection (style, uuid) VALUES (?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                if (style == null) {
                    ps.setString(1, uuid.toString());
                } else {
                    ps.setString(1, style);
                    ps.setString(2, uuid.toString());
                }
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().warning("Save failed for " + uuid + ": " + e.getMessage());
            }
        });
    }

    public void close() {
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) {
        }
    }
}
