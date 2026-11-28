package com.prehistorica.species;

public enum Locomotion {
    LAND,
    FLYING,
    AQUATIC;

    public String displayName() {
        return switch (this) {
            case LAND -> "Land";
            case FLYING -> "Flying";
            case AQUATIC -> "Aquatic";
        };
    }
}
