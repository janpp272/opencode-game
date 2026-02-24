package com.fps.enemy;

import com.jme3.scene.control.AbstractControl;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link EnemyHealthControl}.
 *
 * <p>All tests are reflective / structural only — no jME rendering pipeline
 * is started (KL-005). Tests verify class structure, method signatures,
 * named constants, and source-level patterns for the death sequence.
 */
class EnemyHealthControlTest {

    // ================================================================== //
    //  AC-01: Class exists in com.fps.enemy and extends AbstractControl
    // ================================================================== //

    @Test
    void classExistsInCorrectPackage() {
        assertEquals("com.fps.enemy", EnemyHealthControl.class.getPackageName(),
                "EnemyHealthControl must be in the com.fps.enemy package");
    }

    @Test
    void classIsPublic() {
        assertTrue(Modifier.isPublic(EnemyHealthControl.class.getModifiers()),
                "EnemyHealthControl must be a public class");
    }

    @Test
    void classExtendsAbstractControl() {
        assertTrue(AbstractControl.class.isAssignableFrom(EnemyHealthControl.class),
                "EnemyHealthControl must extend AbstractControl");
    }

    @Test
    void classIsNotAbstract() {
        assertFalse(Modifier.isAbstract(EnemyHealthControl.class.getModifiers()),
                "EnemyHealthControl must not be abstract");
    }

    // ================================================================== //
    //  AC-02: Method signatures — takeDamage, getHealth, isAlive
    // ================================================================== //

    @Test
    void hasTakeDamageMethod() throws NoSuchMethodException {
        Method method = EnemyHealthControl.class.getMethod("takeDamage", int.class);
        assertNotNull(method, "EnemyHealthControl must declare takeDamage(int)");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "takeDamage must be public");
        assertEquals(void.class, method.getReturnType(),
                "takeDamage must return void");
    }

    @Test
    void hasGetHealthMethod() throws NoSuchMethodException {
        Method method = EnemyHealthControl.class.getMethod("getHealth");
        assertNotNull(method, "EnemyHealthControl must declare getHealth()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getHealth must be public");
        assertEquals(int.class, method.getReturnType(),
                "getHealth must return int");
    }

    @Test
    void hasIsAliveMethod() throws NoSuchMethodException {
        Method method = EnemyHealthControl.class.getMethod("isAlive");
        assertNotNull(method, "EnemyHealthControl must declare isAlive()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "isAlive must be public");
        assertEquals(boolean.class, method.getReturnType(),
                "isAlive must return boolean");
    }

    // ================================================================== //
    //  AC-03: Constants — MAX_HEALTH = 100, DAMAGE_PER_SHOT = 25
    // ================================================================== //

    @Test
    void hasMaxHealthConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = EnemyHealthControl.class.getField("MAX_HEALTH");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAX_HEALTH must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAX_HEALTH must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAX_HEALTH must be final");
        assertEquals(int.class, field.getType(), "MAX_HEALTH must be of type int");

        int value = (int) field.get(null);
        assertEquals(100, value, "MAX_HEALTH must equal 100");
    }

    @Test
    void hasDamagePerShotConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = EnemyHealthControl.class.getField("DAMAGE_PER_SHOT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "DAMAGE_PER_SHOT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "DAMAGE_PER_SHOT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "DAMAGE_PER_SHOT must be final");
        assertEquals(int.class, field.getType(), "DAMAGE_PER_SHOT must be of type int");

        int value = (int) field.get(null);
        assertEquals(25, value, "DAMAGE_PER_SHOT must equal 25");
    }

    @Test
    void fourShotsKillEnemy() throws NoSuchFieldException, IllegalAccessException {
        int maxHealth = (int) EnemyHealthControl.class.getField("MAX_HEALTH").get(null);
        int damagePerShot = (int) EnemyHealthControl.class.getField("DAMAGE_PER_SHOT").get(null);
        assertEquals(0, maxHealth % damagePerShot,
                "MAX_HEALTH must be evenly divisible by DAMAGE_PER_SHOT");
        assertEquals(4, maxHealth / damagePerShot,
                "Enemy must die in exactly 4 shots (100 / 25 = 4)");
    }

    // ================================================================== //
    //  AC-06: Death sequence — source-level verification
    // ================================================================== //

    @Test
    void sourceDisablesEnemyBehaviorControlOnDeath() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("EnemyBehaviorControl"),
                "EnemyHealthControl must reference EnemyBehaviorControl for death sequence");
        assertTrue(content.contains("setEnabled(false)"),
                "EnemyHealthControl must call setEnabled(false) to disable controls on death");
    }

    @Test
    void sourceDisablesWalkAnimationControlOnDeath() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("WalkAnimationControl"),
                "EnemyHealthControl must reference WalkAnimationControl for death sequence");
    }

    @Test
    void sourceAttachesDeathAnimationControlOnDeath() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("DeathAnimationControl"),
                "EnemyHealthControl must reference DeathAnimationControl for death sequence");
        assertTrue(content.contains("new DeathAnimationControl()"),
                "EnemyHealthControl must create a new DeathAnimationControl on death");
        assertTrue(content.contains("addControl("),
                "EnemyHealthControl must attach DeathAnimationControl via addControl()");
    }

    @Test
    void sourceUsesGetControlForSiblingLookup() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("getControl(EnemyBehaviorControl.class)"),
                "EnemyHealthControl must use getControl() to find EnemyBehaviorControl");
        assertTrue(content.contains("getControl(WalkAnimationControl.class)"),
                "EnemyHealthControl must use getControl() to find WalkAnimationControl");
    }

    // ================================================================== //
    //  AbstractControl implementation — controlUpdate and controlRender
    // ================================================================== //

    @Test
    void hasControlUpdateMethod() throws NoSuchMethodException {
        Method method = EnemyHealthControl.class.getDeclaredMethod("controlUpdate", float.class);
        assertNotNull(method, "EnemyHealthControl must declare controlUpdate(float)");
    }

    @Test
    void hasControlRenderMethod() throws NoSuchMethodException {
        Method method = EnemyHealthControl.class.getDeclaredMethod("controlRender",
                com.jme3.renderer.RenderManager.class,
                com.jme3.renderer.ViewPort.class);
        assertNotNull(method, "EnemyHealthControl must declare controlRender(RenderManager, ViewPort)");
    }

    // ================================================================== //
    //  DeathAnimationControl stub exists
    // ================================================================== //

    @Test
    void deathAnimationControlClassExists() {
        assertEquals("com.fps.enemy", DeathAnimationControl.class.getPackageName(),
                "DeathAnimationControl must be in the com.fps.enemy package");
    }

    @Test
    void deathAnimationControlExtendsAbstractControl() {
        assertTrue(AbstractControl.class.isAssignableFrom(DeathAnimationControl.class),
                "DeathAnimationControl must extend AbstractControl");
    }

    // ================================================================== //
    //  Helpers
    // ================================================================== //

    private String readSourceFile() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/enemy/EnemyHealthControl.java");
        assertTrue(Files.exists(source),
                "EnemyHealthControl.java source must exist");
        return Files.readString(source);
    }
}
