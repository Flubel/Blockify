package com.flubel.blockify;

import com.flubel.blockify.metrics.Metrics;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.vehicle.VehicleCreateEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public final class Blockify extends JavaPlugin implements Listener {

    private final Map<Chunk, Map<Material, Integer>> blockCounts = new HashMap<>();

    private Map<Material, Integer> blockLimits = new HashMap<>();
    private Map<EntityType, Integer> entityLimits = new HashMap<>();
    private final Gson gson = new Gson();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadLimits();
        loadEntityLimits();

        this.getCommand("blockify").setExecutor(this);

        getServer().getPluginManager().registerEvents(this, this);


        int pluginId = 27240;
        Metrics metrics = new Metrics(this, pluginId);


        getLogger().info("\u001B[38;2;23;138;214m====================================================================\u001B[0m");
        getLogger().info(" \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ██████╗ ██╗      ██████╗  ██████╗██╗  ██╗██╗███████╗██╗   ██╗\u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ██╔══██╗██║     ██╔═══██╗██╔════╝██║ ██╔╝██║██╔════╝╚██╗ ██╔╝\u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ██████╔╝██║     ██║   ██║██║     █████╔╝ ██║█████╗   ╚████╔╝ \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ██╔══██╗██║     ██║   ██║██║     ██╔═██╗ ██║██╔══╝    ╚██╔╝  \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ██████╔╝███████╗╚██████╔╝╚██████╗██║  ██╗██║██║        ██║   \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ╚═════╝ ╚══════╝ ╚═════╝  ╚═════╝╚═╝  ╚═╝╚═╝╚═╝        ╚═╝   \u001B[0m");
        getLogger().info(" \u001B[0m");
        getLogger().info("\u001B[38;2;225;215;0m                           Version: 1.0.0                           \u001B[0m");
        getLogger().info("\u001B[38;2;0;255;0m                           Plugin Started                           \u001B[0m");
        getLogger().info(" \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m                          (Made by Flubel)                          \u001B[0m");
        getLogger().info(" \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m====================================================================\u001B[0m");




        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            JsonObject pluginData = fetchVersion("JByomf7ouwBQAJWE8KNJ");

            if (pluginData != null) {
                String currentVersion = getDescription().getVersion();
                String latestVersion = pluginData.get("version").getAsString();

                if (isNewerVersion(currentVersion, latestVersion)) {
                    Bukkit.getLogger().info("[Blockify] Update available: " + latestVersion);
                    Bukkit.getLogger().info("[Blockify] Changelog: " + pluginData.get("changelog").getAsString());
                }else{
                    Bukkit.getLogger().info("[Blockify] Plugin Running at latest Version");
                }
            }
        });

    }
    private boolean isNewerVersion(String current, String latest) {
        String[] cParts = current.split("\\.");
        String[] lParts = latest.split("\\.");
        int length = Math.max(cParts.length, lParts.length);

        for (int i = 0; i < length; i++) {
            int c = i < cParts.length ? Integer.parseInt(cParts[i]) : 0;
            int l = i < lParts.length ? Integer.parseInt(lParts[i]) : 0;
            if (l > c) return true;
            if (l < c) return false;
        }
        return false;
    }
    @Override
    public void onDisable() {
        blockCounts.clear();

        getLogger().info("\u001B[38;2;23;138;214m====================================================================\u001B[0m");
        getLogger().info(" \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ██████╗ ██╗      ██████╗  ██████╗██╗  ██╗██╗███████╗██╗   ██╗\u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ██╔══██╗██║     ██╔═══██╗██╔════╝██║ ██╔╝██║██╔════╝╚██╗ ██╔╝\u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ██████╔╝██║     ██║   ██║██║     █████╔╝ ██║█████╗   ╚████╔╝ \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ██╔══██╗██║     ██║   ██║██║     ██╔═██╗ ██║██╔══╝    ╚██╔╝  \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ██████╔╝███████╗╚██████╔╝╚██████╗██║  ██╗██║██║        ██║   \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m   ╚═════╝ ╚══════╝ ╚═════╝  ╚═════╝╚═╝  ╚═╝╚═╝╚═╝        ╚═╝   \u001B[0m");
        getLogger().info(" \u001B[0m");
        getLogger().info("\u001B[38;2;225;215;0m                           Version: 1.0.0                           \u001B[0m");
        getLogger().info("\u001B[38;2;255;0;0m                           Plugin Stopped                           \u001B[0m");
        getLogger().info(" \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m                          (Made by Flubel)                          \u001B[0m");
        getLogger().info(" \u001B[0m");
        getLogger().info("\u001B[38;2;23;138;214m====================================================================\u001B[0m");
    }

    private void loadLimits() {
        blockLimits.clear();
        for (String key : getConfig().getConfigurationSection("limits").getKeys(false)) {
            try {
                Material mat = Material.valueOf(key.toUpperCase());
                int limit = getConfig().getInt("limits." + key);
                blockLimits.put(mat, limit);
            } catch (IllegalArgumentException e) {
                getLogger().warning("Invalid material in config: " + key);
            }
        }
    }

    private void loadEntityLimits() {
        entityLimits.clear();
        if (getConfig().isConfigurationSection("entity-limits")) {
            for (String key : getConfig().getConfigurationSection("entity-limits").getKeys(false)) {
                try {
                    EntityType type = EntityType.valueOf(key.toUpperCase());
                    int limit = getConfig().getInt("entity-limits." + key);
                    entityLimits.put(type, limit);
                } catch (IllegalArgumentException e) {
                    getLogger().warning("Invalid entity type in config: " + key);
                }
            }
        }
    }


    @Override
    public boolean onCommand(CommandSender player, Command command, String label, String[] args) {
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                if (!player.hasPermission("blockify.admin")) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "| " + ChatColor.RED + "You don't have permission to use this command");
                    return true;
                }
                reloadConfig();
                loadLimits();
                loadEntityLimits();
                player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "| " + ChatColor.GREEN + "Config reloaded!");
                return true;
            }
            else if (args.length > 0 && args[0].equalsIgnoreCase("update")){
                if (player.hasPermission("blockify.admin")) {
                    JsonObject pluginData = fetchVersion("JByomf7ouwBQAJWE8KNJ");

                    if (pluginData != null) {
                        String currentVersion = getDescription().getVersion();
                        String latestVersion = pluginData.get("version").getAsString();

                        if (isNewerVersion(currentVersion, latestVersion)) {


                            player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "------------------- " + ChatColor.GOLD + "" + ChatColor.BOLD +  "Blockify" + ChatColor.AQUA + "" + ChatColor.BOLD +  " -------------------");
                            player.sendMessage(" ");
                            player.sendMessage(ChatColor.BLUE + "A new Version is Available.");
                            player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Current: " + ChatColor.RED + currentVersion + ChatColor.AQUA + " | " + ChatColor.GREEN + "" + ChatColor.BOLD + "Latest: " + ChatColor.GREEN + latestVersion);
                            player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "[Download] " + ChatColor.RESET + ChatColor.UNDERLINE + "https://modrinth.com/plugin/flubel-blockify");
                            player.sendMessage(" ");
                            player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "Changelog: " + ChatColor.GOLD + pluginData.get("changelog").getAsString());
                            player.sendMessage(" ");
                            player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "--------------------------------------------");

                        } else {
                            player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "| " + ChatColor.GOLD + "Plugin is at the latest version");
                        }
                    }
                } else {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "| " + ChatColor.RED + "You don't have permission to use this command");
                }
            }
        return false;
    }


    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();
        Material type = block.getType();

        if (!blockLimits.containsKey(type)) return;

        int max = blockLimits.get(type);
        Chunk chunk = block.getChunk();

        Map<Material, Integer> counts = blockCounts.computeIfAbsent(chunk, c -> new HashMap<>());
        int count = counts.getOrDefault(type, 0);

        if (count >= max) {
            event.setCancelled(true);
            return;
        }

        counts.put(type, count + 1);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event){

        Player player = event.getPlayer();


        if (player.hasPermission("blockify.admin") || player.isOp()) {
            JsonObject pluginData = fetchVersion("JByomf7ouwBQAJWE8KNJ");

            if (pluginData != null) {
                String currentVersion = getDescription().getVersion();
                String latestVersion = pluginData.get("version").getAsString();

                if (isNewerVersion(currentVersion, latestVersion)) {


                    player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "------------------- " + ChatColor.GOLD + "" + ChatColor.BOLD +  "Blockify" + ChatColor.AQUA + "" + ChatColor.BOLD +  " -------------------");
                    player.sendMessage(" ");
                    player.sendMessage(ChatColor.BLUE + "A new Version is Available.");
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Current: " + ChatColor.RED + currentVersion + ChatColor.AQUA + " | " + ChatColor.GREEN + "" + ChatColor.BOLD + "Latest: " + ChatColor.GREEN + latestVersion);
                    player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "[Download] " + ChatColor.RESET + ChatColor.UNDERLINE + "https://modrinth.com/plugin/flubel-blockify");
                    player.sendMessage(" ");
                    player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "Changelog: " + ChatColor.GOLD + pluginData.get("changelog").getAsString());
                    player.sendMessage(" ");
                    player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "--------------------------------------------");

                }
            }
        }


    }


    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Material type = block.getType();

        if (!blockLimits.containsKey(type)) return;

        Chunk chunk = block.getChunk();
        Map<Material, Integer> counts = blockCounts.get(chunk);

        if (counts != null) {
            int count = counts.getOrDefault(type, 0);
            if (count > 0) {
                counts.put(type, count - 1);
            }
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        Chunk chunk = event.getChunk();
        Map<Material, Integer> counts = new HashMap<>();
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < chunk.getWorld().getMaxHeight(); y++) {
                for (int z = 0; z < 16; z++) {
                    Block block = chunk.getBlock(x, y, z);
                    Material type = block.getType();
                    if (blockLimits.containsKey(type)) {
                        counts.put(type, counts.getOrDefault(type, 0) + 1);
                    }
                }
            }
        }
        blockCounts.put(chunk, counts);
    }


    @EventHandler
    public void onEntitySpawn(EntitySpawnEvent event) {
        Entity entity = event.getEntity();
        EntityType type = entity.getType();


        if (!entityLimits.containsKey(type)) return;

        int max = entityLimits.get(type);
        Chunk chunk = entity.getLocation().getChunk();

        long count = chunk.getEntities().length > 0
                ? java.util.Arrays.stream(chunk.getEntities())
                .filter(e -> e.getType() == type)
                .count()
                : 0;

        if (count >= max) {
            event.setCancelled(true);
        }
    }



    @EventHandler
    public void onVehiclePlace(VehicleCreateEvent event) {
        Entity entity = event.getVehicle();
        EntityType type = entity.getType();

        if (!entityLimits.containsKey(type)) return;

        int max = entityLimits.get(type);
        Chunk chunk = entity.getLocation().getChunk();

        long count = java.util.Arrays.stream(chunk.getEntities())
                .filter(e -> e.getType() == type)
                .count();

        if (count >= max) {
            entity.remove();
        }
    }




    public JsonObject fetchVersion(String id) {
        try {
            URL url = new URL("https://api.flubel.com/minecraft/plugins/fetch");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer <Key-Redacted>");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            // Request body with plugin doc ID
            String jsonInput = "{\"id\":\"" + id + "\"}";
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonInput.getBytes());
                os.flush();
            }

            // Read response
            Scanner scanner = new Scanner(conn.getInputStream());
            StringBuilder response = new StringBuilder();
            while (scanner.hasNext()) {
                response.append(scanner.nextLine());
            }
            scanner.close();

            // Parse JSON
            JsonObject json = gson.fromJson(response.toString(), JsonObject.class);

            if (json.has("success") && json.get("success").getAsBoolean()) {
                return json.getAsJsonObject("data");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
