package com.prehistorica.species;

import java.util.Locale;

public enum Locomotion {
    LAND,
    FLYING,
    AQUATIC,
    SEMI_AQUATIC;

    public boolean isAquaticLike() {
        return this == AQUATIC || this == SEMI_AQUATIC;
    }

    public String displayName() {
        return switch (this) {
            case LAND -> "Land";
            case FLYING -> "Flying";
            case AQUATIC -> "Aquatic";
            case SEMI_AQUATIC -> "Semi-Aquatic";
        };
    }

    public static Locomotion fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Locomotion value must not be null or blank");
        }
        return Locomotion.valueOf(raw.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
    }
}
