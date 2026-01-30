package com.example.model;

public enum Location {
    GRENOBLE,
    TENCIN,
    GONCELIN,
    CROLLES,
    VOIRON,
    PONTCHARRA;

    public String getLabel() {
        String name = name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }
}