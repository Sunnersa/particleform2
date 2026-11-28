package com.example.particleform.client;

public enum Form {
    HUMAN, SWARM, CUBE, DISGUISED;

    public Form next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
