package com.prehistorica.species;

import java.util.Locale;
import java.util.Set;

public final class SpeciesDefinition {
    public static final String DEFAULT_MOUNT_TYPE = "none";
    public static final Set<String> VALID_MOUNT_TYPES = Set.of("none", "sprint", "charge", "glide", "swim");

    private final String id;
    private final String displayName;
    private final Diet diet;
    private final Temperament temperament;
    private final Locomotion locomotion;
    private final float maxHealth;
    private final float damage;
    private final float speed;
    private final float scale;
    private final float hitboxWidth;
    private final float hitboxHeight;
    private final int hatchlingTicks;
    private final int juvenileTicks;
    private final int gestationTicks;
    private final String mountType;

    /** Backward-compatible 14-arg constructor (defaults {@code mountType} to {@code "none"}). */
    public SpeciesDefinition(
            String id,
            String displayName,
            Diet diet,
            Temperament temperament,
            Locomotion locomotion,
            float maxHealth,
            float damage,
            float speed,
            float scale,
            float hitboxWidth,
            float hitboxHeight,
            int hatchlingTicks,
            int juvenileTicks,
            int gestationTicks
    ) {
        this(
                id, displayName, diet, temperament, locomotion,
                maxHealth, damage, speed, scale, hitboxWidth, hitboxHeight,
                hatchlingTicks, juvenileTicks, gestationTicks, DEFAULT_MOUNT_TYPE
        );
    }

    public SpeciesDefinition(
            String id,
            String displayName,
            Diet diet,
            Temperament temperament,
            Locomotion locomotion,
            float maxHealth,
            float damage,
            float speed,
            float scale,
            float hitboxWidth,
            float hitboxHeight,
            int hatchlingTicks,
            int juvenileTicks,
            int gestationTicks,
            String mountType
    ) {
        this.id = id;
        this.displayName = displayName;
        this.diet = diet;
        this.temperament = temperament;
        this.locomotion = locomotion != null ? locomotion : Locomotion.LAND;
        this.maxHealth = maxHealth;
        this.damage = damage;
        this.speed = speed;
        this.scale = scale;
        this.hitboxWidth = hitboxWidth;
        this.hitboxHeight = hitboxHeight;
        this.hatchlingTicks = hatchlingTicks;
        this.juvenileTicks = juvenileTicks;
        this.gestationTicks = gestationTicks;
        this.mountType = normalizeAndValidateMountType(id, mountType);
    }

    public static String normalizeAndValidateMountType(String speciesId, String mountType) {
        if (mountType == null) {
            return DEFAULT_MOUNT_TYPE;
        }
        String normalized = mountType.trim().toLowerCase(Locale.ROOT);
        if (!VALID_MOUNT_TYPES.contains(normalized)) {
            throw new IllegalArgumentException(
                    "Invalid mountType '" + mountType + "' for species '" + speciesId + "'. Expected one of: " + VALID_MOUNT_TYPES
            );
        }
        return normalized;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public Diet diet() {
        return diet;
    }

    public Temperament temperament() {
        return temperament;
    }

    public Locomotion locomotion() {
        return locomotion;
    }

    public float maxHealth() {
        return maxHealth;
    }

    public float damage() {
        return damage;
    }

    public float speed() {
        return speed;
    }

    public float scale() {
        return scale;
    }

    public float hitboxWidth() {
        return hitboxWidth;
    }

    public float hitboxHeight() {
        return hitboxHeight;
    }

    public int hatchlingTicks() {
        return hatchlingTicks;
    }

    public int juvenileTicks() {
        return juvenileTicks;
    }

    public int gestationTicks() {
        return gestationTicks;
    }

    public String mountType() {
        return mountType;
    }

    public boolean isRideable() {
        return !DEFAULT_MOUNT_TYPE.equals(mountType);
    }

    public boolean isSemiAquatic() {
        return locomotion == Locomotion.SEMI_AQUATIC;
    }
}
