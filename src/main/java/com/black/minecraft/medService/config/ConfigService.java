package com.black.minecraft.medService.config;

import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfigService {
    private final JavaPlugin plugin; private FileConfiguration c;
    public ConfigService(JavaPlugin p){this.plugin=p; this.c=p.getConfig();}
    public void reload(){ plugin.reloadConfig(); c = plugin.getConfig(); }

    // perms
    public String permDoctor(){return c.getString("permissions.doctor","med.doctor");}
    public String permDuty(){return c.getString("permissions.duty","med.duty");}
    public String permReload(){return c.getString("permissions.reload","med.reload");}
    public String permTake(){return c.getString("permissions.take","med.take");}

    // call
    public boolean requireBelowThreshold(){return c.getBoolean("call.requireBelowThreshold",true);}
    public double patientMinHp(){return c.getDouble("call.patientMinHp",0.5);}
    public long expireMs(){return c.getLong("call.expireSeconds",60)*1000L;}
    public long cdPatientMs(){return c.getLong("call.cooldownPatientSeconds",30)*1000L;}
    public long cdDoctorMs(){return c.getLong("call.cooldownDoctorSeconds",60)*1000L;}
    public Sound notifySound(){return Sound.valueOf(c.getString("call.notifySound","ENTITY_EXPERIENCE_ORB_PICKUP"));}

    // tp
    public boolean tpEnabled(){return c.getBoolean("teleport.enabled",true);}
    public boolean tpSameWorldOnly(){return c.getBoolean("teleport.sameWorldOnly",true);}
    public double tpSafeRadius(){return c.getDouble("teleport.safeRadius",2.0);}

    // heal
    public String healMode(){return c.getString("healing.mode","BY_HEARTS");}
    public int heartsPerHeal(){return c.getInt("healing.heartsPerHeal",5);}
    public int percentPerHeal(){return c.getInt("healing.percentPerHeal",50);}
    public boolean maxOverheal(){return c.getBoolean("healing.maxOverheal",false);}
    public double healDistance(){return c.getDouble("healing.distanceToHeal",4.0);}

    // pricing
    public double priceBase(){return c.getDouble("pricing.base",20.0);}
    public double pricePerHalfHeart(){return c.getDouble("pricing.perHalfHeartMissing",5.0);}
    public double priceMin(){return c.getDouble("pricing.min",10.0);}
    public double priceMax(){return c.getDouble("pricing.max",1000.0);}
    public double priceRound(){return c.getDouble("pricing.roundTo",1.0);}

    // rules
    public boolean protect(){return c.getBoolean("rules.protectFromDoctorDamage",true);}
    public double caseMaxDistance(){return c.getDouble("rules.maxDistanceDuringCase",20.0);}
    public boolean acceptLock(){return c.getBoolean("rules.acceptLock",true);}
    public boolean protectDoctorFromPatient(){ return c.getBoolean("rules.protectDoctorFromPatient", true); }
    public boolean protectDoctorFromOthers(){ return c.getBoolean("rules.protectDoctorFromOthers", false); }

    public String locale(){return c.getString("messages.locale","ru");}
}
