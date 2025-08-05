package com.black.minecraft.medService.domain;

import java.util.UUID;

public class Call {
    public enum State { OPEN, ASSIGNED, COMPLETED, EXPIRED, CANCELED }
    public final UUID patient;
    public UUID doctor;
    public final long createdAt;
    public long expiresAt;
    public double price;
    public State state = State.OPEN;

    public Call(UUID patient, double price, long createdAt, long expiresAt){
        this.patient=patient; this.price=price; this.createdAt=createdAt; this.expiresAt=expiresAt;
    }
}
