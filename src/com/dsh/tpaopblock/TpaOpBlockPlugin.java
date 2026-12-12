package com.dsh.tpaopblock;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 禁止 OP 使用 /tpa、/tpahere（普通玩家的权限由 LuckPerms 默认组提供） */
public class TpaOpBlockPlugin extends JavaPlugin implements Listener {

    private final List<String> blocked = new ArrayList<String>();
    private String message = "&cOP 不能使用 /tpa，请直接用 /tp";

    @Override
    public void onEnable() {
        copyResource("config.yml");
        load();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("TpaOpBlock enabled: " + blocked);
    }

    private void copyResource(String name) {
        File f = new File(getDataFolder(), name);
        if (f.exists()) return;
        java.io.InputStream in = getResource(name);
        if (in == null) return;
        try {
            getDataFolder().mkdirs();
            java.nio.file.Files.copy(in, f.toPath());
            in.close();
        } catch (Exception ignored) {
        }
    }

    private void load() {
        blocked.clear();
        File f = new File(getDataFolder(), "config.yml");
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.load(new InputStreamReader(new java.io.FileInputStream(f), StandardCharsets.UTF_8));
        } catch (Exception e) {
            getLogger().warning("读取 config.yml 失败: " + e.getMessage());
        }
        for (String s : yaml.getStringList("blocked-commands")) {
            if (s != null && !s.trim().isEmpty()) blocked.add(s.trim().toLowerCase(Locale.ROOT).replace("/", ""));
        }
        message = yaml.getString("message", "&cOP 不能使用 /tpa，请直接用 /tp");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (!player.isOp()) return;
        String raw = event.getMessage();
        if (raw == null || raw.isEmpty()) return;
        String root = raw.split("\\s+")[0];
        if (root.startsWith("/")) root = root.substring(1);
        int idx = root.indexOf(':');
        if (idx > 0) root = root.substring(idx + 1);
        if (blocked.contains(root.toLowerCase(Locale.ROOT))) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        }
    }
}
