package com.fps.weapon;

import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link WeaponModelFactory} and the weapon model
 * integration in {@link WeaponState}.
 *
 * <p>All tests are reflective / structural only — no jME rendering pipeline
 * is started (KL-005).
 */
class WeaponModelFactoryTest {

    // ================================================================== //
    //  WeaponModelFactory — class structure
    // ================================================================== //

    @Test
    void factoryClassExistsInCorrectPackage() {
        assertEquals("com.fps.weapon", WeaponModelFactory.class.getPackageName(),
                "WeaponModelFactory must be in the com.fps.weapon package");
    }

    @Test
    void factoryClassIsPublic() {
        assertTrue(Modifier.isPublic(WeaponModelFactory.class.getModifiers()),
                "WeaponModelFactory must be a public class");
    }

    @Test
    void factoryClassIsNotAbstract() {
        assertFalse(Modifier.isAbstract(WeaponModelFactory.class.getModifiers()),
                "WeaponModelFactory must not be abstract");
    }

    // ================================================================== //
    //  WeaponModelFactory.createHandgunModel — method structure
    // ================================================================== //

    @Test
    void createHandgunModelMethodExists() throws NoSuchMethodException {
        Method method = WeaponModelFactory.class.getDeclaredMethod(
                "createHandgunModel", AssetManager.class);
        assertNotNull(method,
                "WeaponModelFactory must declare createHandgunModel(AssetManager)");
    }

    @Test
    void createHandgunModelIsPublicStatic() throws NoSuchMethodException {
        Method method = WeaponModelFactory.class.getDeclaredMethod(
                "createHandgunModel", AssetManager.class);
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "createHandgunModel must be public");
        assertTrue(Modifier.isStatic(method.getModifiers()),
                "createHandgunModel must be static");
    }

    @Test
    void createHandgunModelReturnsNode() throws NoSuchMethodException {
        Method method = WeaponModelFactory.class.getDeclaredMethod(
                "createHandgunModel", AssetManager.class);
        assertEquals(Node.class, method.getReturnType(),
                "createHandgunModel must return com.jme3.scene.Node");
    }

    // ================================================================== //
    //  WeaponModelFactory — private helper method
    // ================================================================== //

    @Test
    void createLightingMaterialMethodExists() throws NoSuchMethodException {
        // The helper is private, so use getDeclaredMethod
        Method method = WeaponModelFactory.class.getDeclaredMethod(
                "createLightingMaterial",
                AssetManager.class,
                com.jme3.math.ColorRGBA.class);
        assertNotNull(method,
                "WeaponModelFactory must declare createLightingMaterial(AssetManager, ColorRGBA)");
        assertTrue(Modifier.isPrivate(method.getModifiers()),
                "createLightingMaterial must be private");
        assertTrue(Modifier.isStatic(method.getModifiers()),
                "createLightingMaterial must be static");
    }

    // ================================================================== //
    //  WeaponState — positioning constants
    // ================================================================== //

    @Test
    void weaponForwardOffsetConstant() throws NoSuchFieldException {
        Field field = WeaponState.class.getField("WEAPON_FORWARD_OFFSET");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "WEAPON_FORWARD_OFFSET must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "WEAPON_FORWARD_OFFSET must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "WEAPON_FORWARD_OFFSET must be final");
        assertEquals(float.class, field.getType(),
                "WEAPON_FORWARD_OFFSET must be of type float");
    }

    @Test
    void weaponDownOffsetConstant() throws NoSuchFieldException {
        Field field = WeaponState.class.getField("WEAPON_DOWN_OFFSET");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "WEAPON_DOWN_OFFSET must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "WEAPON_DOWN_OFFSET must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "WEAPON_DOWN_OFFSET must be final");
        assertEquals(float.class, field.getType(),
                "WEAPON_DOWN_OFFSET must be of type float");
    }

    @Test
    void weaponRightOffsetConstant() throws NoSuchFieldException {
        Field field = WeaponState.class.getField("WEAPON_RIGHT_OFFSET");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "WEAPON_RIGHT_OFFSET must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "WEAPON_RIGHT_OFFSET must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "WEAPON_RIGHT_OFFSET must be final");
        assertEquals(float.class, field.getType(),
                "WEAPON_RIGHT_OFFSET must be of type float");
    }

    // ================================================================== //
    //  WeaponState — weapon model node field
    // ================================================================== //

    @Test
    void weaponStateHasWeaponModelNodeField() throws NoSuchFieldException {
        Field field = WeaponState.class.getDeclaredField("weaponModelNode");
        assertNotNull(field,
                "WeaponState must have a weaponModelNode field");
        assertEquals(Node.class, field.getType(),
                "weaponModelNode must be of type Node");
    }

    // ================================================================== //
    //  WeaponState — animation offset fields
    // ================================================================== //

    @Test
    void weaponStateHasRecoilOffsetField() throws NoSuchFieldException {
        Field field = WeaponState.class.getDeclaredField("recoilOffset");
        assertNotNull(field,
                "WeaponState must have a recoilOffset field");
        assertEquals(float.class, field.getType(),
                "recoilOffset must be of type float");
    }

    @Test
    void weaponStateHasReloadAnimOffsetField() throws NoSuchFieldException {
        Field field = WeaponState.class.getDeclaredField("reloadAnimOffset");
        assertNotNull(field,
                "WeaponState must have a reloadAnimOffset field");
        assertEquals(float.class, field.getType(),
                "reloadAnimOffset must be of type float");
    }
}
