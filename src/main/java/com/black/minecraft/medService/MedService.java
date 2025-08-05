package com.black.minecraft.medService;

import com.black.minecraft.medService.cmd.MedCommand;
import com.black.minecraft.medService.config.ConfigService;
import com.black.minecraft.medService.config.MessagesService;
import com.black.minecraft.medService.econ.EconomyService;
import com.black.minecraft.medService.logic.*;
import com.black.minecraft.medService.listeners.*;
import org.bukkit.plugin.java.JavaPlugin;

public final class MedService extends JavaPlugin {
    private ConfigService cfg;
    private MessagesService msg;
    private EconomyService eco;
    private DutyService duty;
    private CallService calls;
    private PricingService pricing;
    private ProtectionService protection;

    @Override public void onEnable() {
        saveDefaultConfig();
        this.cfg = new ConfigService(this);
        this.msg = new MessagesService(this, cfg.locale());
        try {
            this.eco = new EconomyService(this);
        } catch (Exception ex) {
            prettyShutdown(
                    "ЭКОНОМИКА НЕ НАЙДЕНА",
                    "Не обнаружен провайдер экономики через Vault.",
                    "Установите: Vault + плагин экономики",
                    "(EssentialsX Economy / CMI Economy / др.).",
                    "После установки перезапустите сервер."
            );
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.duty = new DutyService(cfg);
        this.pricing = new PricingService(cfg);
        this.protection = new ProtectionService(cfg);
        this.calls = new CallService(this, cfg, msg, duty, pricing, eco, protection);

        getServer().getPluginManager().registerEvents(new DamageListener(protection), this);
        getServer().getPluginManager().registerEvents(new InteractListener(this, calls, cfg, msg), this);
        getServer().getPluginManager().registerEvents(new QuitListener(calls, protection), this);

        MedCommand med = new MedCommand(this, cfg, msg, duty, calls);
        getCommand("med").setExecutor(med);
        getCommand("med").setTabCompleter(med);

        calls.startExpiryTask(this);
    }
    private void prettyShutdown(String title, String... lines) {
        final String TOP = "╔════════════════════════════════════════════════════════════════╗";
        final String SEP = "║ ----------------------------------------------------------------";
        final String MID = "║ ";
        final String BOT = "╚════════════════════════════════════════════════════════════════╝";
        getLogger().severe("");
        getLogger().severe(TOP);
        getLogger().severe(MID + "MedService — " + title);
        getLogger().severe(SEP);
        for (String l : lines) getLogger().severe(MID + l);
        getLogger().severe(SEP);
        getLogger().severe(MID + "Плагин будет отключён.");
        getLogger().severe(BOT);
        getLogger().severe("");
    }


    @Override public void onDisable() { calls.stopExpiryTask(); protection.clear(); }

    public ConfigService cfg(){return cfg;}
    public MessagesService msg(){return msg;}
    public EconomyService eco(){return eco;}
    public DutyService duty(){return duty;}
    public CallService calls(){return calls;}
    public PricingService pricing(){return pricing;}
    public ProtectionService protection(){return protection;}
}
