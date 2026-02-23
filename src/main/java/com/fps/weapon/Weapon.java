package com.fps.weapon;

import com.fps.inventory.Item;
import com.fps.inventory.ItemType;

/**
 * Abstract base class for all weapons in the game.
 * <p>
 * Implements the {@link Item} interface so weapons can be held in the inventory.
 * Uses the Template Method pattern: this class provides the shared algorithms
 * for firing, reloading, and cooldown management, while concrete subclasses
 * supply weapon-specific parameters via abstract methods.
 * <p>
 * Pure Java — no jME dependencies.
 *
 * @see Handgun
 */
public abstract class Weapon implements Item {

    // ----- State fields ----- //
    private int magazineAmmo;
    private int reserveAmmo;
    private boolean reloading;
    private float reloadProgress;
    private float cooldownRemaining;

    // ----- Template methods (subclasses provide weapon parameters) ----- //

    /**
     * Returns the maximum number of rounds the magazine can hold.
     */
    public abstract int getMagazineCapacity();

    /**
     * Returns the maximum reserve ammo this weapon can carry.
     */
    public abstract int getMaxReserveAmmo();

    /**
     * Returns the cooldown duration in seconds between consecutive shots.
     */
    public abstract float getFireCooldown();

    /**
     * Returns the time in seconds required to complete a reload.
     */
    public abstract float getReloadDuration();

    /**
     * Returns a unique string identifier for this weapon type.
     */
    public abstract String getWeaponId();

    // ----- Constructor ----- //

    /**
     * Creates a weapon with the given initial ammo state.
     *
     * @param magazineAmmo initial rounds in the magazine
     * @param reserveAmmo  initial rounds in reserve
     */
    protected Weapon(int magazineAmmo, int reserveAmmo) {
        this.magazineAmmo = magazineAmmo;
        this.reserveAmmo = reserveAmmo;
        this.reloading = false;
        this.reloadProgress = 0f;
        this.cooldownRemaining = 0f;
    }

    // ----- Item interface ----- //

    @Override
    public ItemType getType() {
        return ItemType.WEAPON;
    }

    // ----- Getters ----- //

    /**
     * Returns the current number of rounds in the magazine.
     */
    public int getMagazineAmmo() {
        return magazineAmmo;
    }

    /**
     * Returns the current number of rounds in reserve.
     */
    public int getReserveAmmo() {
        return reserveAmmo;
    }

    /**
     * Returns whether the weapon is currently reloading.
     */
    public boolean isReloading() {
        return reloading;
    }

    /**
     * Returns the current reload progress in seconds (0 when not reloading).
     */
    public float getReloadProgress() {
        return reloadProgress;
    }

    // ----- Query methods ----- //

    /**
     * Returns {@code true} if the weapon can fire: magazine has ammo,
     * not currently reloading, and fire cooldown has elapsed.
     */
    public boolean canFire() {
        return magazineAmmo > 0 && !reloading && cooldownRemaining <= 0;
    }

    /**
     * Returns {@code true} if the weapon can start a reload: reserve has ammo,
     * magazine is not full, and not already reloading.
     */
    public boolean canReload() {
        return reserveAmmo > 0 && magazineAmmo < getMagazineCapacity() && !reloading;
    }

    // ----- Action methods ----- //

    /**
     * Attempts to fire the weapon. If successful, decrements magazine ammo
     * by one and sets the fire cooldown.
     *
     * @return {@code true} if the weapon fired, {@code false} otherwise
     */
    public boolean fire() {
        if (!canFire()) {
            return false;
        }
        magazineAmmo--;
        cooldownRemaining = getFireCooldown();
        return true;
    }

    /**
     * Attempts to start a reload. If successful, sets the weapon into the
     * reloading state with progress at zero.
     *
     * @return {@code true} if reload started, {@code false} otherwise
     */
    public boolean startReload() {
        if (!canReload()) {
            return false;
        }
        reloading = true;
        reloadProgress = 0f;
        return true;
    }

    /**
     * Updates weapon timers each frame.
     * <p>
     * Decrements fire cooldown (clamped to zero). If reloading, advances
     * reload progress and completes the reload when the duration is reached,
     * transferring rounds from reserve to magazine (preserving partial mags).
     *
     * @param tpf time per frame in seconds
     */
    public void update(float tpf) {
        // Tick cooldown
        if (cooldownRemaining > 0) {
            cooldownRemaining -= tpf;
            if (cooldownRemaining < 0) {
                cooldownRemaining = 0;
            }
        }

        // Tick reload
        if (reloading) {
            reloadProgress += tpf;
            if (reloadProgress >= getReloadDuration()) {
                // Complete reload: transfer rounds from reserve to magazine
                int ammoNeeded = getMagazineCapacity() - magazineAmmo;
                int ammoAvailable = Math.min(ammoNeeded, reserveAmmo);
                magazineAmmo += ammoAvailable;
                reserveAmmo -= ammoAvailable;
                reloading = false;
            }
        }
    }
}
