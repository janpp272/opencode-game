package com.fps.weapon;

import com.fps.inventory.Item;
import com.fps.inventory.ItemType;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural and reflective tests for {@link Weapon} — verifies it is an
 * abstract class implementing {@link Item}, declares the required abstract
 * and concrete methods, and has no jME dependencies.
 */
class WeaponTest {

    // ------------------------------------------------------------------ //
    //  Structural: Weapon is an abstract class implementing Item
    // ------------------------------------------------------------------ //

    @Test
    void isAbstract() {
        assertTrue(Modifier.isAbstract(Weapon.class.getModifiers()),
                "Weapon must be an abstract class");
    }

    @Test
    void isPublic() {
        assertTrue(Modifier.isPublic(Weapon.class.getModifiers()),
                "Weapon must be a public class");
    }

    @Test
    void implementsItemInterface() {
        assertTrue(Item.class.isAssignableFrom(Weapon.class),
                "Weapon must implement the Item interface");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.weapon", Weapon.class.getPackageName(),
                "Weapon must be in the com.fps.weapon package");
    }

    // ------------------------------------------------------------------ //
    //  Structural: abstract template methods exist
    // ------------------------------------------------------------------ //

    @Test
    void declaresGetMagazineCapacity() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("getMagazineCapacity");
        assertEquals(int.class, m.getReturnType());
        assertTrue(Modifier.isAbstract(m.getModifiers()),
                "getMagazineCapacity() should be abstract");
    }

    @Test
    void declaresGetMaxReserveAmmo() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("getMaxReserveAmmo");
        assertEquals(int.class, m.getReturnType());
        assertTrue(Modifier.isAbstract(m.getModifiers()),
                "getMaxReserveAmmo() should be abstract");
    }

    @Test
    void declaresGetFireCooldown() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("getFireCooldown");
        assertEquals(float.class, m.getReturnType());
        assertTrue(Modifier.isAbstract(m.getModifiers()),
                "getFireCooldown() should be abstract");
    }

    @Test
    void declaresGetReloadDuration() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("getReloadDuration");
        assertEquals(float.class, m.getReturnType());
        assertTrue(Modifier.isAbstract(m.getModifiers()),
                "getReloadDuration() should be abstract");
    }

    @Test
    void declaresGetWeaponId() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("getWeaponId");
        assertEquals(String.class, m.getReturnType());
        assertTrue(Modifier.isAbstract(m.getModifiers()),
                "getWeaponId() should be abstract");
    }

    // ------------------------------------------------------------------ //
    //  Structural: concrete state-query methods exist
    // ------------------------------------------------------------------ //

    @Test
    void declaresGetMagazineAmmo() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("getMagazineAmmo");
        assertEquals(int.class, m.getReturnType());
        assertFalse(Modifier.isAbstract(m.getModifiers()),
                "getMagazineAmmo() should be concrete");
    }

    @Test
    void declaresGetReserveAmmo() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("getReserveAmmo");
        assertEquals(int.class, m.getReturnType());
        assertFalse(Modifier.isAbstract(m.getModifiers()),
                "getReserveAmmo() should be concrete");
    }

    @Test
    void declaresIsReloading() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("isReloading");
        assertEquals(boolean.class, m.getReturnType());
        assertFalse(Modifier.isAbstract(m.getModifiers()),
                "isReloading() should be concrete");
    }

    @Test
    void declaresGetReloadProgress() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("getReloadProgress");
        assertEquals(float.class, m.getReturnType());
        assertFalse(Modifier.isAbstract(m.getModifiers()),
                "getReloadProgress() should be concrete");
    }

    @Test
    void declaresCanFire() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("canFire");
        assertEquals(boolean.class, m.getReturnType());
        assertFalse(Modifier.isAbstract(m.getModifiers()),
                "canFire() should be concrete");
    }

    @Test
    void declaresCanReload() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("canReload");
        assertEquals(boolean.class, m.getReturnType());
        assertFalse(Modifier.isAbstract(m.getModifiers()),
                "canReload() should be concrete");
    }

    @Test
    void declaresFire() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("fire");
        assertEquals(boolean.class, m.getReturnType());
        assertFalse(Modifier.isAbstract(m.getModifiers()),
                "fire() should be concrete");
    }

    @Test
    void declaresStartReload() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("startReload");
        assertEquals(boolean.class, m.getReturnType());
        assertFalse(Modifier.isAbstract(m.getModifiers()),
                "startReload() should be concrete");
    }

    @Test
    void declaresUpdate() throws NoSuchMethodException {
        Method m = Weapon.class.getMethod("update", float.class);
        assertEquals(void.class, m.getReturnType());
        assertFalse(Modifier.isAbstract(m.getModifiers()),
                "update(float) should be concrete");
    }

    // ------------------------------------------------------------------ //
    //  Behavioral: getType() returns ItemType.WEAPON (via Handgun)
    // ------------------------------------------------------------------ //

    @Test
    void getTypeReturnsWeapon() {
        Weapon weapon = new Handgun();
        assertEquals(ItemType.WEAPON, weapon.getType(),
                "getType() must return ItemType.WEAPON");
    }

    // ------------------------------------------------------------------ //
    //  No jME imports (source-level check)
    // ------------------------------------------------------------------ //

    @Test
    void sourceFileHasNoJmeImports() throws Exception {
        Path source = Path.of("src/main/java/com/fps/weapon/Weapon.java");
        assertTrue(Files.exists(source), "Weapon.java source file must exist");
        String content = Files.readString(source);
        assertFalse(content.contains("com.jme3"),
                "Weapon.java must not contain any com.jme3 imports");
    }
}
