package com.black.minecraft.medService.config;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Map;

public class MessagesService {
    private final JavaPlugin plugin;
    private YamlConfiguration yml;

    public MessagesService(JavaPlugin plugin, String locale) {
        this.plugin = plugin; load(locale);
    }

    public void load(String loc) {
        File f = new File(plugin.getDataFolder(), "messages_"+loc+".yml");
        if (!f.exists()) plugin.saveResource("messages_"+loc+".yml", false);
        yml = YamlConfiguration.loadConfiguration(f);
    }

    public String get(String key){ return color(yml.getString(key, key)); }
    public String pref(){ return get("prefix"); }

    public String fmt(String key, Map<String,String> vars){
        String s = get(key);
        for (Map.Entry<String,String> e: vars.entrySet())
            s = s.replace("%"+e.getKey()+"%", e.getValue());
        return s;
    }
    private String color(String s){ return ChatColor.translateAlternateColorCodes('&', s==null? "": s); }
}
