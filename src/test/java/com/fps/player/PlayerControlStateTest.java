package com.fps.player;

import com.jme3.app.state.BaseAppState;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link PlayerControlState} — verifies class hierarchy,
 * interface implementation, public API, physics integration, and constant
 * declarations without starting the jME rendering pipeline.
 *
 * <p>TICKET-004-02: Tests updated to verify BetterCharacterControl integration,
 * player Node creation, and named physics constants.
 */
class PlayerControlStateTest {

    // ------------------------------------------------------------------ //
    //  Class hierarchy and structure
    // ------------------------------------------------------------------ //

    @Test
    void extendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(PlayerControlState.class),
                "PlayerControlState must extend BaseAppState");
    }

    @Test
    void implementsActionListener() {
        assertTrue(ActionListener.class.isAssignableFrom(PlayerControlState.class),
                "PlayerControlState must implement ActionListener");
    }

    @Test
    void implementsAnalogListener() {
        assertTrue(AnalogListener.class.isAssignableFrom(PlayerControlState.class),
                "PlayerControlState must implement AnalogListener");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(PlayerControlState.class.getModifiers()),
                "PlayerControlState must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(PlayerControlState.class.getModifiers()),
                "PlayerControlState must not be abstract");
    }

    @Test
    void canBeInstantiated() {
        PlayerControlState state = new PlayerControlState();
        assertNotNull(state, "PlayerControlState instance should be created successfully");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.player", PlayerControlState.class.getPackageName(),
                "PlayerControlState must be in the com.fps.player package");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "PlayerControlState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "PlayerControlState must override cleanup(Application)");
    }

    @Test
    void declaresUpdateMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getDeclaredMethod("update", float.class);
        assertNotNull(method, "PlayerControlState must override update(float)");
    }

    // ------------------------------------------------------------------ //
    //  Listener interface methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresOnActionMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getMethod("onAction",
                String.class, boolean.class, float.class);
        assertNotNull(method, "PlayerControlState must implement onAction(String, boolean, float)");
    }

    @Test
    void declaresOnAnalogMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getMethod("onAnalog",
                String.class, float.class, float.class);
        assertNotNull(method, "PlayerControlState must implement onAnalog(String, float, float)");
    }

    // ------------------------------------------------------------------ //
    //  Physics constants (AC-07: named constants for physics parameters)
    // ------------------------------------------------------------------ //

    @Test
    void hasGravityConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("GRAVITY");
        assertPublicStaticFinalFloat(field, "GRAVITY");
        float value = (float) field.get(null);
        assertTrue(value > 0f, "GRAVITY must be positive");
    }

    @Test
    void hasCapsuleRadiusConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("CAPSULE_RADIUS");
        assertPublicStaticFinalFloat(field, "CAPSULE_RADIUS");
        float value = (float) field.get(null);
        assertTrue(value > 0f, "CAPSULE_RADIUS must be positive");
        assertTrue(value < 2f, "CAPSULE_RADIUS should be a reasonable human half-width (< 2m)");
    }

    @Test
    void hasCapsuleHeightConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("CAPSULE_HEIGHT");
        assertPublicStaticFinalFloat(field, "CAPSULE_HEIGHT");
        float value = (float) field.get(null);
        assertTrue(value > 0f, "CAPSULE_HEIGHT must be positive");
        assertTrue(value < 5f, "CAPSULE_HEIGHT should be a reasonable human height (< 5m)");
    }

    @Test
    void hasMassConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("MASS");
        assertPublicStaticFinalFloat(field, "MASS");
        float value = (float) field.get(null);
        assertTrue(value > 0f, "MASS must be positive");
    }

    @Test
    void hasEyeHeightConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("EYE_HEIGHT");
        assertPublicStaticFinalFloat(field, "EYE_HEIGHT");
        float value = (float) field.get(null);
        assertTrue(value > 0f, "EYE_HEIGHT must be positive");
        assertTrue(value < 5f, "EYE_HEIGHT should be a reasonable human eye height (< 5m)");
    }

    @Test
    void hasMoveSpeedConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("MOVE_SPEED");
        assertPublicStaticFinalFloat(field, "MOVE_SPEED");
        float value = (float) field.get(null);
        assertTrue(value > 0f, "MOVE_SPEED must be positive");
    }

    @Test
    void hasSpawnPointConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("SPAWN_POINT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "SPAWN_POINT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "SPAWN_POINT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "SPAWN_POINT must be final");
        assertEquals(Vector3f.class, field.getType(), "SPAWN_POINT must be of type Vector3f");
        Vector3f value = (Vector3f) field.get(null);
        assertNotNull(value, "SPAWN_POINT must not be null");
    }

    // ------------------------------------------------------------------ //
    //  Jump mechanic constants (TICKET-004-03)
    // ------------------------------------------------------------------ //

    @Test
    void hasJumpForceConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("JUMP_FORCE");
        assertTrue(Modifier.isPublic(field.getModifiers()), "JUMP_FORCE must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "JUMP_FORCE must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "JUMP_FORCE must be final");
        assertEquals(Vector3f.class, field.getType(), "JUMP_FORCE must be of type Vector3f");
        Vector3f value = (Vector3f) field.get(null);
        assertNotNull(value, "JUMP_FORCE must not be null");
        assertTrue(value.y > 0f, "JUMP_FORCE must have a positive Y component");
    }

    // ------------------------------------------------------------------ //
    //  AC-01: Player Node and BetterCharacterControl — source-level checks
    // ------------------------------------------------------------------ //

    @Test
    void sourceImportsBetterCharacterControl() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        assertTrue(Files.exists(source), "PlayerControlState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.bullet.control.BetterCharacterControl;"),
                "PlayerControlState must import BetterCharacterControl");
    }

    @Test
    void sourceImportsBulletAppState() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.bullet.BulletAppState;"),
                "PlayerControlState must import BulletAppState");
    }

    @Test
    void sourceImportsNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.scene.Node;"),
                "PlayerControlState must import Node for the player node");
    }

    @Test
    void sourceCreatesPlayerNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new Node("),
                "PlayerControlState must create a player Node");
    }

    @Test
    void sourceCreatesBetterCharacterControl() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new BetterCharacterControl("),
                "PlayerControlState must create a BetterCharacterControl");
    }

    @Test
    void sourceAddsControlToPlayerNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("addControl(characterControl)"),
                "PlayerControlState must add the character control to the player node");
    }

    @Test
    void sourceAddsControlToPhysicsSpace() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("getPhysicsSpace().add(characterControl)"),
                "PlayerControlState must add the character control to the physics space");
    }

    @Test
    void sourceUsesSetWalkDirection() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("setWalkDirection("),
                "PlayerControlState must use setWalkDirection for physics-based movement");
    }

    @Test
    void sourceCameraFollowsPlayerNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("playerNode.getWorldTranslation()"),
                "Camera must follow player node's world translation");
        assertTrue(content.contains("EYE_HEIGHT"),
                "Camera position must include eye height offset");
    }

    @Test
    void sourceUsesSpawnPoint() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("SPAWN_POINT"),
                "PlayerControlState must use SPAWN_POINT for initial player position");
    }

    // ------------------------------------------------------------------ //
    //  TICKET-004-03: Jump mechanic — source-level checks
    // ------------------------------------------------------------------ //

    @Test
    void sourceHandlesJumpAction() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        assertTrue(Files.exists(source), "PlayerControlState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("MAPPING_JUMP"),
                "PlayerControlState must handle MAPPING_JUMP in onAction");
        assertTrue(content.contains("characterControl.jump()"),
                "PlayerControlState must call characterControl.jump() for jump action");
    }

    @Test
    void sourceCallsSetJumpForce() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        assertTrue(Files.exists(source), "PlayerControlState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("setJumpForce"),
                "PlayerControlState must call setJumpForce to configure jump force");
    }

    // ------------------------------------------------------------------ //
    //  BetterCharacterControl class is on classpath
    // ------------------------------------------------------------------ //

    @Test
    void betterCharacterControlClassIsOnClasspath() {
        assertDoesNotThrow(() -> Class.forName("com.jme3.bullet.control.BetterCharacterControl"),
                "BetterCharacterControl must be on the classpath (jme3-jbullet dependency)");
    }

    // ------------------------------------------------------------------ //
    //  Cross-reference: uses PlayerInputState constants
    // ------------------------------------------------------------------ //

    @Test
    void playerInputStateConstantsAreAccessible() {
        // Verify that PlayerControlState can reference the mapping constants
        // from PlayerInputState. This test ensures the coupling contract.
        assertNotNull(PlayerInputState.MAPPING_MOVE_FORWARD);
        assertNotNull(PlayerInputState.MAPPING_MOVE_BACKWARD);
        assertNotNull(PlayerInputState.MAPPING_MOVE_LEFT);
        assertNotNull(PlayerInputState.MAPPING_MOVE_RIGHT);
        assertNotNull(PlayerInputState.MAPPING_LOOK_LEFT);
        assertNotNull(PlayerInputState.MAPPING_LOOK_RIGHT);
        assertNotNull(PlayerInputState.MAPPING_LOOK_UP);
        assertNotNull(PlayerInputState.MAPPING_LOOK_DOWN);
        assertNotNull(PlayerInputState.ALL_MAPPINGS);
        assertTrue(PlayerInputState.MOUSE_SENSITIVITY > 0f);
    }

    @Test
    void moveSpeedMigratedToPlayerControlState() {
        // MOVE_SPEED should now live in PlayerControlState (SA guidance from TICKET-004-02)
        assertTrue(PlayerControlState.MOVE_SPEED > 0f,
                "MOVE_SPEED must be defined in PlayerControlState");
    }

    // ------------------------------------------------------------------ //
    //  AC-03: WorldState ground physics — source-level checks
    // ------------------------------------------------------------------ //

    @Test
    void worldStateSourceImportsRigidBodyControl() throws IOException {
        Path source = Path.of("src/main/java/com/fps/world/WorldState.java");
        assertTrue(Files.exists(source), "WorldState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.bullet.control.RigidBodyControl;"),
                "WorldState must import RigidBodyControl for ground collision");
    }

    @Test
    void worldStateSourceAddsGroundPhysics() throws IOException {
        Path source = Path.of("src/main/java/com/fps/world/WorldState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new RigidBodyControl(0f)"),
                "WorldState must add a RigidBodyControl(0f) for static ground collision");
    }

    // ------------------------------------------------------------------ //
    //  Helper
    // ------------------------------------------------------------------ //

    private void assertPublicStaticFinalFloat(Field field, String name) {
        assertTrue(Modifier.isPublic(field.getModifiers()), name + " must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), name + " must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), name + " must be final");
        assertEquals(float.class, field.getType(), name + " must be of type float");
    }
}
