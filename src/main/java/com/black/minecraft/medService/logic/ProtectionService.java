package com.black.minecraft.medService.logic;

import com.black.minecraft.medService.config.ConfigService;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ProtectionService {
    private final Map<UUID, UUID> docToPat = new HashMap<>();
    private final Map<UUID, UUID> patToDoc = new HashMap<>();
    private final ConfigService cfg;

    public ProtectionService(ConfigService cfg){ this.cfg = cfg; }

    public void bind(UUID doctor, UUID patient){
        docToPat.put(doctor, patient);
        patToDoc.put(patient, doctor);
    }

    public void unbind(UUID doctor){
        UUID pat = docToPat.remove(doctor);
        if (pat != null) patToDoc.remove(pat);
    }

    public void clear(){ docToPat.clear(); patToDoc.clear(); }

    public boolean isDoctor(UUID id){ return docToPat.containsKey(id); }
    public boolean isPatient(UUID id){ return patToDoc.containsKey(id); }

    public UUID partner(UUID id){
        UUID p = docToPat.get(id);
        if (p != null) return p;
        return patToDoc.get(id);
    }

    public ConfigService cfg(){ return cfg; }
}
