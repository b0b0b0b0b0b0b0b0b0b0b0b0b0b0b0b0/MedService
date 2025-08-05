package com.black.minecraft.medService.logic;

import com.black.minecraft.medService.config.ConfigService;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DutyService {
    private final Set<UUID> onDuty = new HashSet<>();
    private final ConfigService cfg;
    public DutyService(ConfigService cfg){ this.cfg=cfg; }

    public boolean toggle(Player p){
        if(!p.hasPermission(cfg.permDuty())) return false;
        if(onDuty.contains(p.getUniqueId())) { onDuty.remove(p.getUniqueId()); return false; }
        onDuty.add(p.getUniqueId()); return true;
    }
    public boolean isOnDuty(UUID id){ return onDuty.contains(id); }
    public Set<UUID> online(){ return onDuty; }
    public void off(UUID id){ onDuty.remove(id); }
}
