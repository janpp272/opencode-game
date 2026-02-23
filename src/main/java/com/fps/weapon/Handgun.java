package com.fps.weapon;

/**
 * Concrete weapon: a semi-automatic handgun.
 * <p>
 * 10-round magazine, 90 reserve rounds, 0.1s fire cooldown, 2.0s reload.
 * Starts fully loaded.
 * <p>
 * Pure Java — no jME dependencies.
 */
public class Handgun extends Weapon {

    /** Maximum rounds the magazine can hold. */
    public static final int MAGAZINE_CAPACITY = 10;

    /** Maximum reserve ammo this weapon can carry. */
    public static final int MAX_RESERVE_AMMO = 90;

    /** Cooldown in seconds between consecutive shots. */
    public static final float FIRE_COOLDOWN = 0.1f;

    /** Time in seconds required to complete a reload. */
    public static final float RELOAD_DURATION = 2.0f;

    /**
     * Creates a fully loaded handgun (full magazine and full reserve).
     */
    public Handgun() {
        super(MAGAZINE_CAPACITY, MAX_RESERVE_AMMO);
    }

    @Override
    public String getName() {
        return "Handgun";
    }

    @Override
    public String getWeaponId() {
        return "handgun";
    }

    @Override
    public int getMagazineCapacity() {
        return MAGAZINE_CAPACITY;
    }

    @Override
    public int getMaxReserveAmmo() {
        return MAX_RESERVE_AMMO;
    }

    @Override
    public float getFireCooldown() {
        return FIRE_COOLDOWN;
    }

    @Override
    public float getReloadDuration() {
        return RELOAD_DURATION;
    }
}
