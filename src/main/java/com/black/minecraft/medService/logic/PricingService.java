package com.black.minecraft.medService.logic;

import com.black.minecraft.medService.config.ConfigService;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

public class PricingService {
    private final ConfigService cfg;
    public PricingService(ConfigService cfg){ this.cfg = cfg; }

    public double compute(Player patient){
        double max = patient.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue();
        double cur = patient.getHealth();
        double missingHp = Math.max(0, max - cur);

        double price = cfg.priceBase() + missingHp * cfg.pricePerHalfHeart();
        price = Math.max(cfg.priceMin(), Math.min(cfg.priceMax(), price));

        double step = cfg.priceRound();
        if (step > 0) price = Math.round(price / step) * step;

        return price;
    }

    public double healAmount(Player p){
        double max = p.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue();
        double cur = p.getHealth();
        String mode = cfg.healMode();
        if ("FULL".equalsIgnoreCase(mode))      return Math.max(0, max - cur);
        if ("BY_PERCENT".equalsIgnoreCase(mode)) return max * (cfg.percentPerHeal() / 100.0);
        return cfg.heartsPerHeal() * 2.0;
    }
}
