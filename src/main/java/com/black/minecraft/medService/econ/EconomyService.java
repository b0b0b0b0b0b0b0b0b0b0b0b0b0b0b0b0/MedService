package com.black.minecraft.medService.econ;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class EconomyService {
    private final Economy eco;
    public EconomyService(JavaPlugin p){
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp == null || rsp.getProvider()==null) throw new IllegalStateException("Vault economy not found");
        this.eco = rsp.getProvider();
    }
    public Economy handle(){ return eco; }
}