package com.fps.weapon;

import com.fps.inventory.ItemType;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural and behavioral tests for {@link Handgun}.
 * <p>
 * Since {@code Handgun} is a pure Java class (no jME dependency), we can
 * test actual behavior — fire, reload, state transitions — not just structure.
 * <p>
 * A private {@link TestWeapon} inner class is used for scenarios that require
 * custom initial ammo states (e.g., partial reserve reload).
 */
class HandgunTest {

    // ================================================================== //
    //  Test helper: concrete Weapon with configurable initial ammo
    // ================================================================== //

    /**
     * Minimal concrete Weapon for testing scenarios that require
     * custom initial ammo (e.g., partial reserve, empty magazine).
     */
    private static class TestWeapon extends Weapon {
        TestWeapon(int magAmmo, int reserveAmmo) {
            super(magAmmo, reserveAmmo);
        }

        @Override public String getName()           { return "TestWeapon"; }
        @Override public int getMagazineCapacity()   { return 10; }
        @Override public int getMaxReserveAmmo()     { return 100; }
        @Override public float getFireCooldown()     { return 0.1f; }
        @Override public float getReloadDuration()   { return 1.0f; }
        @Override public String getWeaponId()        { return "test"; }
    }

    // ================================================================== //
    //  Structural tests
    // ================================================================== //

    @Test
    void extendsWeapon() {
        assertTrue(Weapon.class.isAssignableFrom(Handgun.class),
                "Handgun must extend Weapon");
    }

    @Test
    void isPublic() {
        assertTrue(Modifier.isPublic(Handgun.class.getModifiers()),
                "Handgun must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(Handgun.class.getModifiers()),
                "Handgun must not be abstract");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.weapon", Handgun.class.getPackageName(),
                "Handgun must be in the com.fps.weapon package");
    }

    @Test
    void getNameReturnsHandgun() {
        assertEquals("Handgun", new Handgun().getName());
    }

    @Test
    void getWeaponIdReturnsHandgun() {
        assertEquals("handgun", new Handgun().getWeaponId());
    }

    @Test
    void getTypeReturnsWeapon() {
        assertEquals(ItemType.WEAPON, new Handgun().getType());
    }

    // ------------------------------------------------------------------ //
    //  Structural: constants exist with correct values and modifiers
    // ------------------------------------------------------------------ //

    @Test
    void magazineCapacityConstant() throws NoSuchFieldException {
        Field f = Handgun.class.getField("MAGAZINE_CAPACITY");
        assertTrue(Modifier.isPublic(f.getModifiers()));
        assertTrue(Modifier.isStatic(f.getModifiers()));
        assertTrue(Modifier.isFinal(f.getModifiers()));
        assertEquals(10, Handgun.MAGAZINE_CAPACITY);
    }

    @Test
    void maxReserveAmmoConstant() throws NoSuchFieldException {
        Field f = Handgun.class.getField("MAX_RESERVE_AMMO");
        assertTrue(Modifier.isPublic(f.getModifiers()));
        assertTrue(Modifier.isStatic(f.getModifiers()));
        assertTrue(Modifier.isFinal(f.getModifiers()));
        assertEquals(90, Handgun.MAX_RESERVE_AMMO);
    }

    @Test
    void fireCooldownConstant() throws NoSuchFieldException {
        Field f = Handgun.class.getField("FIRE_COOLDOWN");
        assertTrue(Modifier.isPublic(f.getModifiers()));
        assertTrue(Modifier.isStatic(f.getModifiers()));
        assertTrue(Modifier.isFinal(f.getModifiers()));
        assertEquals(0.1f, Handgun.FIRE_COOLDOWN);
    }

    @Test
    void reloadDurationConstant() throws NoSuchFieldException {
        Field f = Handgun.class.getField("RELOAD_DURATION");
        assertTrue(Modifier.isPublic(f.getModifiers()));
        assertTrue(Modifier.isStatic(f.getModifiers()));
        assertTrue(Modifier.isFinal(f.getModifiers()));
        assertEquals(2.0f, Handgun.RELOAD_DURATION);
    }

    @Test
    void getMagazineCapacityMatchesConstant() {
        assertEquals(Handgun.MAGAZINE_CAPACITY, new Handgun().getMagazineCapacity());
    }

    @Test
    void getMaxReserveAmmoMatchesConstant() {
        assertEquals(Handgun.MAX_RESERVE_AMMO, new Handgun().getMaxReserveAmmo());
    }

    @Test
    void getFireCooldownMatchesConstant() {
        assertEquals(Handgun.FIRE_COOLDOWN, new Handgun().getFireCooldown());
    }

    @Test
    void getReloadDurationMatchesConstant() {
        assertEquals(Handgun.RELOAD_DURATION, new Handgun().getReloadDuration());
    }

    // ================================================================== //
    //  Behavioral: initial state
    // ================================================================== //

    @Test
    void initialMagazineAmmoIsFull() {
        Handgun gun = new Handgun();
        assertEquals(10, gun.getMagazineAmmo(),
                "New Handgun should start with a full magazine (10)");
    }

    @Test
    void initialReserveAmmoIsFull() {
        Handgun gun = new Handgun();
        assertEquals(90, gun.getReserveAmmo(),
                "New Handgun should start with full reserve (90)");
    }

    @Test
    void initiallyNotReloading() {
        Handgun gun = new Handgun();
        assertFalse(gun.isReloading(),
                "New Handgun should not be reloading");
    }

    @Test
    void initiallyCanFire() {
        assertTrue(new Handgun().canFire(),
                "New Handgun with full magazine should be able to fire");
    }

    @Test
    void initiallyCannotReload() {
        assertFalse(new Handgun().canReload(),
                "New Handgun with full magazine should not be able to reload");
    }

    // ================================================================== //
    //  Behavioral: firing
    // ================================================================== //

    @Test
    void fireDecrementsMagazine() {
        Handgun gun = new Handgun();
        gun.fire();
        assertEquals(9, gun.getMagazineAmmo(),
                "Firing should decrement magazine from 10 to 9");
    }

    @Test
    void fireReturnsTrueOnSuccess() {
        assertTrue(new Handgun().fire(),
                "fire() should return true when successful");
    }

    @Test
    void fireReturnsFalseWhenMagazineEmpty() {
        Handgun gun = new Handgun();
        // Empty the magazine
        for (int i = 0; i < 10; i++) {
            gun.fire();
            gun.update(0.2f); // clear cooldown between shots
        }
        assertFalse(gun.canFire(), "canFire() should be false with empty magazine");
        assertFalse(gun.fire(), "fire() should return false with empty magazine");
    }

    @Test
    void cannotFireWithEmptyMagazineEvenWithReserve() {
        Handgun gun = new Handgun();
        // Empty the magazine (10 shots)
        for (int i = 0; i < 10; i++) {
            gun.fire();
            gun.update(0.2f);
        }
        assertEquals(0, gun.getMagazineAmmo());
        assertEquals(90, gun.getReserveAmmo(),
                "Reserve should be untouched after firing");
        assertFalse(gun.canFire(),
                "canFire() must be false when magazine is empty, even with reserve ammo (dry fire)");
    }

    @Test
    void reserveUnchangedAfterFiring() {
        Handgun gun = new Handgun();
        gun.fire();
        assertEquals(90, gun.getReserveAmmo(),
                "Firing should not affect reserve ammo");
    }

    // ================================================================== //
    //  Behavioral: fire cooldown
    // ================================================================== //

    @Test
    void cannotFireDuringCooldown() {
        Handgun gun = new Handgun();
        gun.fire(); // sets cooldown = 0.1f
        // No update — cooldown still active
        assertFalse(gun.canFire(),
                "canFire() should be false during fire cooldown");
        assertFalse(gun.fire(),
                "fire() should return false during fire cooldown");
    }

    @Test
    void canFireAfterCooldownElapsed() {
        Handgun gun = new Handgun();
        gun.fire(); // cooldown = 0.1f
        gun.update(0.1f); // cooldown should reach 0
        assertTrue(gun.canFire(),
                "canFire() should be true after cooldown has elapsed");
    }

    @Test
    void cooldownDoesNotGoBelowZero() {
        Handgun gun = new Handgun();
        gun.fire(); // cooldown = 0.1f
        gun.update(10.0f); // way more than needed
        assertTrue(gun.canFire(),
                "Cooldown should be clamped to 0, allowing fire");
    }

    // ================================================================== //
    //  Behavioral: reload
    // ================================================================== //

    @Test
    void canReloadAfterFiring() {
        Handgun gun = new Handgun();
        gun.fire();
        gun.update(0.2f);
        assertTrue(gun.canReload(),
                "Should be able to reload when magazine is not full and reserve > 0");
    }

    @Test
    void cannotReloadWhenMagazineFull() {
        assertFalse(new Handgun().canReload(),
                "canReload() should be false when magazine is already full");
    }

    @Test
    void cannotReloadWhenReserveEmpty() {
        // Create a weapon with empty reserve
        TestWeapon weapon = new TestWeapon(5, 0);
        assertFalse(weapon.canReload(),
                "canReload() should be false when reserve is 0");
    }

    @Test
    void cannotReloadWhileAlreadyReloading() {
        Handgun gun = new Handgun();
        gun.fire();
        gun.update(0.2f);
        assertTrue(gun.startReload(), "First startReload() should succeed");
        assertTrue(gun.isReloading());
        assertFalse(gun.canReload(),
                "canReload() should be false while already reloading");
        assertFalse(gun.startReload(),
                "startReload() should return false while already reloading");
    }

    @Test
    void startReloadSetsReloadingTrue() {
        Handgun gun = new Handgun();
        gun.fire();
        gun.update(0.2f);
        gun.startReload();
        assertTrue(gun.isReloading(),
                "isReloading() should be true after startReload()");
    }

    @Test
    void startReloadReturnsTrueOnSuccess() {
        Handgun gun = new Handgun();
        gun.fire();
        gun.update(0.2f);
        assertTrue(gun.startReload(),
                "startReload() should return true when reload is possible");
    }

    @Test
    void startReloadReturnsFalseWhenCannotReload() {
        assertFalse(new Handgun().startReload(),
                "startReload() should return false when magazine is full");
    }

    @Test
    void cannotFireWhileReloading() {
        Handgun gun = new Handgun();
        gun.fire();
        gun.update(0.2f);
        gun.startReload();
        assertFalse(gun.canFire(),
                "canFire() should be false while reloading");
        assertFalse(gun.fire(),
                "fire() should return false while reloading");
    }

    // ================================================================== //
    //  Behavioral: reload completion — full reload
    // ================================================================== //

    @Test
    void reloadCompletesAfterDuration() {
        Handgun gun = new Handgun();
        // Fire 7 shots: magazine goes 10 → 3, reserve stays 90
        for (int i = 0; i < 7; i++) {
            gun.fire();
            gun.update(0.2f);
        }
        assertEquals(3, gun.getMagazineAmmo());
        assertEquals(90, gun.getReserveAmmo());

        gun.startReload();
        assertTrue(gun.isReloading());

        // Update with enough time to complete the 2.0s reload
        gun.update(2.0f);

        assertFalse(gun.isReloading(), "Should no longer be reloading after duration");
        assertEquals(10, gun.getMagazineAmmo(),
                "Magazine should be full after reload (3 + 7 from reserve)");
        assertEquals(83, gun.getReserveAmmo(),
                "Reserve should decrease by 7 (90 - 7 = 83)");
    }

    @Test
    void reloadFromEmptyMagazine() {
        Handgun gun = new Handgun();
        // Empty the magazine
        for (int i = 0; i < 10; i++) {
            gun.fire();
            gun.update(0.2f);
        }
        assertEquals(0, gun.getMagazineAmmo());
        assertEquals(90, gun.getReserveAmmo());

        gun.startReload();
        gun.update(2.0f);

        assertEquals(10, gun.getMagazineAmmo(),
                "Magazine should be fully loaded from empty");
        assertEquals(80, gun.getReserveAmmo(),
                "Reserve should decrease by 10 (90 - 10 = 80)");
    }

    // ================================================================== //
    //  Behavioral: reload with insufficient reserve (partial reload)
    // ================================================================== //

    @Test
    void reloadWithInsufficientReserve() {
        // 0 in magazine, only 5 in reserve — can only reload 5
        TestWeapon weapon = new TestWeapon(0, 5);
        assertEquals(0, weapon.getMagazineAmmo());
        assertEquals(5, weapon.getReserveAmmo());

        assertTrue(weapon.startReload());
        weapon.update(1.0f); // TestWeapon reload duration = 1.0f

        assertEquals(5, weapon.getMagazineAmmo(),
                "Magazine should receive only 5 rounds (all that reserve had)");
        assertEquals(0, weapon.getReserveAmmo(),
                "Reserve should be 0 after transferring all rounds");
    }

    @Test
    void reloadPreservesPartialMagazine() {
        // 3 in magazine, 80 in reserve — needs 7 to fill, has plenty
        TestWeapon weapon = new TestWeapon(3, 80);

        assertTrue(weapon.startReload());
        weapon.update(1.0f);

        assertEquals(10, weapon.getMagazineAmmo(),
                "Magazine should be full (3 + 7 from reserve)");
        assertEquals(73, weapon.getReserveAmmo(),
                "Reserve should decrease by 7 (80 - 7 = 73)");
    }

    @Test
    void reloadPartialReserveWithPartialMag() {
        // 8 in magazine, 1 in reserve — needs 2, has only 1
        TestWeapon weapon = new TestWeapon(8, 1);

        assertTrue(weapon.startReload());
        weapon.update(1.0f);

        assertEquals(9, weapon.getMagazineAmmo(),
                "Magazine should gain only 1 round from reserve");
        assertEquals(0, weapon.getReserveAmmo(),
                "Reserve should be depleted");
    }

    @Test
    void cannotReloadAfterReserveFullyDepleted() {
        // Use up all reserve via TestWeapon
        TestWeapon weapon = new TestWeapon(10, 0);
        assertFalse(weapon.canReload(),
                "Cannot reload with 0 reserve, even though magazine could be empty");

        // Now fire and check again
        weapon.fire();
        weapon.update(0.2f);
        assertEquals(9, weapon.getMagazineAmmo());
        assertFalse(weapon.canReload(),
                "Cannot reload with 0 reserve, even with partial magazine");
    }

    // ================================================================== //
    //  Behavioral: reload does not complete before duration
    // ================================================================== //

    @Test
    void reloadDoesNotCompleteEarly() {
        Handgun gun = new Handgun();
        gun.fire();
        gun.update(0.2f);
        gun.startReload();

        // Update with less than reload duration
        gun.update(1.0f); // Only 1.0s of 2.0s reload
        assertTrue(gun.isReloading(),
                "Should still be reloading before duration completes");
        assertEquals(9, gun.getMagazineAmmo(),
                "Magazine should not change until reload completes");
    }

    @Test
    void reloadProgressTracksTime() {
        Handgun gun = new Handgun();
        gun.fire();
        gun.update(0.2f);
        gun.startReload();

        assertEquals(0f, gun.getReloadProgress(), 0.001f,
                "Reload progress should start at 0");

        gun.update(0.5f);
        assertEquals(0.5f, gun.getReloadProgress(), 0.001f,
                "Reload progress should reflect elapsed time");

        gun.update(0.5f);
        assertEquals(1.0f, gun.getReloadProgress(), 0.001f,
                "Reload progress should accumulate");
    }

    // ================================================================== //
    //  No jME imports (source-level check)
    // ================================================================== //

    @Test
    void sourceFileHasNoJmeImports() throws Exception {
        Path source = Path.of("src/main/java/com/fps/weapon/Handgun.java");
        assertTrue(Files.exists(source), "Handgun.java source file must exist");
        String content = Files.readString(source);
        assertFalse(content.contains("com.jme3"),
                "Handgun.java must not contain any com.jme3 imports");
    }
}
