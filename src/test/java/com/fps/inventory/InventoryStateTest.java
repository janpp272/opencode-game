package com.fps.inventory;

import com.jme3.app.state.BaseAppState;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural/reflective tests for {@link InventoryState}.
 *
 * <p>Per KL-005, jME AppStates cannot be runtime-tested in headless CI.
 * These tests verify class hierarchy, interface implementation, constant
 * declarations, and source-level registration order.
 */
class InventoryStateTest {

    // ------------------------------------------------------------------ //
    //  Class structure
    // ------------------------------------------------------------------ //

    @Test
    void extendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(InventoryState.class),
                "InventoryState must extend BaseAppState");
    }

    @Test
    void implementsActionListener() {
        assertTrue(ActionListener.class.isAssignableFrom(InventoryState.class),
                "InventoryState must implement ActionListener");
    }

    @Test
    void implementsAnalogListener() {
        assertTrue(AnalogListener.class.isAssignableFrom(InventoryState.class),
                "InventoryState must implement AnalogListener");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(InventoryState.class.getModifiers()),
                "InventoryState must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(InventoryState.class.getModifiers()),
                "InventoryState must not be abstract");
    }

    @Test
    void canBeInstantiated() {
        InventoryState state = new InventoryState();
        assertNotNull(state, "InventoryState instance should be created successfully");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.inventory", InventoryState.class.getPackageName(),
                "InventoryState must be in the com.fps.inventory package");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = InventoryState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "InventoryState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = InventoryState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "InventoryState must override cleanup(Application)");
    }

    // ------------------------------------------------------------------ //
    //  Listener interface methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresOnActionMethod() throws NoSuchMethodException {
        Method method = InventoryState.class.getMethod("onAction",
                String.class, boolean.class, float.class);
        assertNotNull(method, "InventoryState must implement onAction(String, boolean, float)");
    }

    @Test
    void declaresOnAnalogMethod() throws NoSuchMethodException {
        Method method = InventoryState.class.getMethod("onAnalog",
                String.class, float.class, float.class);
        assertNotNull(method, "InventoryState must implement onAnalog(String, float, float)");
    }

    // ------------------------------------------------------------------ //
    //  Public API
    // ------------------------------------------------------------------ //

    @Test
    void hasGetInventoryMethod() throws NoSuchMethodException {
        Method method = InventoryState.class.getMethod("getInventory");
        assertEquals(Inventory.class, method.getReturnType(),
                "getInventory() must return Inventory");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getInventory() must be public");
    }

    // ------------------------------------------------------------------ //
    //  Slot mapping constants (MAPPING_SLOT_1 through MAPPING_SLOT_9)
    // ------------------------------------------------------------------ //

    @Test
    void hasMappingSlot1Constant() throws Exception {
        assertSlotMappingConstant("MAPPING_SLOT_1");
    }

    @Test
    void hasMappingSlot2Constant() throws Exception {
        assertSlotMappingConstant("MAPPING_SLOT_2");
    }

    @Test
    void hasMappingSlot3Constant() throws Exception {
        assertSlotMappingConstant("MAPPING_SLOT_3");
    }

    @Test
    void hasMappingSlot4Constant() throws Exception {
        assertSlotMappingConstant("MAPPING_SLOT_4");
    }

    @Test
    void hasMappingSlot5Constant() throws Exception {
        assertSlotMappingConstant("MAPPING_SLOT_5");
    }

    @Test
    void hasMappingSlot6Constant() throws Exception {
        assertSlotMappingConstant("MAPPING_SLOT_6");
    }

    @Test
    void hasMappingSlot7Constant() throws Exception {
        assertSlotMappingConstant("MAPPING_SLOT_7");
    }

    @Test
    void hasMappingSlot8Constant() throws Exception {
        assertSlotMappingConstant("MAPPING_SLOT_8");
    }

    @Test
    void hasMappingSlot9Constant() throws Exception {
        assertSlotMappingConstant("MAPPING_SLOT_9");
    }

    // ------------------------------------------------------------------ //
    //  Scroll mapping constants
    // ------------------------------------------------------------------ //

    @Test
    void hasMappingScrollUpConstant() throws Exception {
        assertSlotMappingConstant("MAPPING_SCROLL_UP");
    }

    @Test
    void hasMappingScrollDownConstant() throws Exception {
        assertSlotMappingConstant("MAPPING_SCROLL_DOWN");
    }

    // ------------------------------------------------------------------ //
    //  All slot mapping values are unique
    // ------------------------------------------------------------------ //

    @Test
    void allMappingValuesAreUnique() throws Exception {
        Set<String> values = new HashSet<>();
        String[] fieldNames = {
                "MAPPING_SLOT_1", "MAPPING_SLOT_2", "MAPPING_SLOT_3",
                "MAPPING_SLOT_4", "MAPPING_SLOT_5", "MAPPING_SLOT_6",
                "MAPPING_SLOT_7", "MAPPING_SLOT_8", "MAPPING_SLOT_9",
                "MAPPING_SCROLL_UP", "MAPPING_SCROLL_DOWN"
        };
        for (String fieldName : fieldNames) {
            Field field = InventoryState.class.getField(fieldName);
            String value = (String) field.get(null);
            assertTrue(values.add(value),
                    "Duplicate mapping value found: " + value + " (field: " + fieldName + ")");
        }
    }

    // ------------------------------------------------------------------ //
    //  INVENTORY_MAPPINGS array
    // ------------------------------------------------------------------ //

    @Test
    void hasInventoryMappingsArray() throws NoSuchFieldException {
        Field field = InventoryState.class.getField("INVENTORY_MAPPINGS");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "INVENTORY_MAPPINGS must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "INVENTORY_MAPPINGS must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "INVENTORY_MAPPINGS must be final");
        assertEquals(String[].class, field.getType(),
                "INVENTORY_MAPPINGS must be of type String[]");
    }

    @Test
    void inventoryMappingsContainsAll11Names() throws Exception {
        Field field = InventoryState.class.getField("INVENTORY_MAPPINGS");
        String[] mappings = (String[]) field.get(null);
        assertNotNull(mappings, "INVENTORY_MAPPINGS must not be null");
        assertEquals(11, mappings.length,
                "INVENTORY_MAPPINGS must contain exactly 11 entries "
                        + "(9 slot mappings + scroll up + scroll down)");

        Set<String> mappingSet = new HashSet<>(Arrays.asList(mappings));

        // Verify all 9 slot mappings are present
        for (int i = 1; i <= 9; i++) {
            String fieldName = "MAPPING_SLOT_" + i;
            Field slotField = InventoryState.class.getField(fieldName);
            String value = (String) slotField.get(null);
            assertTrue(mappingSet.contains(value),
                    "INVENTORY_MAPPINGS must contain " + fieldName + " value: " + value);
        }

        // Verify scroll mappings are present
        String scrollUp = (String) InventoryState.class.getField("MAPPING_SCROLL_UP").get(null);
        String scrollDown = (String) InventoryState.class.getField("MAPPING_SCROLL_DOWN").get(null);
        assertTrue(mappingSet.contains(scrollUp),
                "INVENTORY_MAPPINGS must contain MAPPING_SCROLL_UP value: " + scrollUp);
        assertTrue(mappingSet.contains(scrollDown),
                "INVENTORY_MAPPINGS must contain MAPPING_SCROLL_DOWN value: " + scrollDown);
    }

    // ------------------------------------------------------------------ //
    //  Main.java registration order
    // ------------------------------------------------------------------ //

    @Test
    void mainSourceImportsInventoryState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java source file must exist");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("import com.fps.inventory.InventoryState;"),
                "Main.java must import InventoryState");
    }

    @Test
    void mainSourceRegistersInventoryStateBetweenPlayerControlAndShooting() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);

        int controlPos = content.indexOf("stateManager.attach(new PlayerControlState())");
        int inventoryPos = content.indexOf("stateManager.attach(new InventoryState())");
        int shootingPos = content.indexOf("stateManager.attach(new ShootingState())");

        assertTrue(controlPos > 0,
                "PlayerControlState must be attached via stateManager");
        assertTrue(inventoryPos > 0,
                "InventoryState must be attached via stateManager");
        assertTrue(shootingPos > 0,
                "ShootingState must be attached via stateManager");

        assertTrue(controlPos < inventoryPos,
                "PlayerControlState must be registered before InventoryState");
        assertTrue(inventoryPos < shootingPos,
                "InventoryState must be registered before ShootingState");
    }

    @Test
    void mainSourceRegistersFullOrderCorrectly() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);

        int bulletPos = content.indexOf("stateManager.attach(bulletAppState)");
        int mapPos = content.indexOf("stateManager.attach(new MapState())");
        int inputPos = content.indexOf("stateManager.attach(new PlayerInputState())");
        int controlPos = content.indexOf("stateManager.attach(new PlayerControlState())");
        int inventoryPos = content.indexOf("stateManager.attach(new InventoryState())");
        int shootingPos = content.indexOf("stateManager.attach(new ShootingState())");

        assertTrue(bulletPos > 0, "BulletAppState must be attached");
        assertTrue(mapPos > 0, "MapState must be attached");
        assertTrue(inputPos > 0, "PlayerInputState must be attached");
        assertTrue(controlPos > 0, "PlayerControlState must be attached");
        assertTrue(inventoryPos > 0, "InventoryState must be attached");
        assertTrue(shootingPos > 0, "ShootingState must be attached");

        assertTrue(bulletPos < mapPos,
                "BulletAppState must be before MapState");
        assertTrue(mapPos < inputPos,
                "MapState must be before PlayerInputState");
        assertTrue(inputPos < controlPos,
                "PlayerInputState must be before PlayerControlState");
        assertTrue(controlPos < inventoryPos,
                "PlayerControlState must be before InventoryState");
        assertTrue(inventoryPos < shootingPos,
                "InventoryState must be before ShootingState");
    }

    // ------------------------------------------------------------------ //
    //  Helper
    // ------------------------------------------------------------------ //

    /**
     * Asserts that the named field is a public static final String constant
     * with a non-null, non-blank value.
     */
    private void assertSlotMappingConstant(String fieldName) throws Exception {
        Field field = InventoryState.class.getField(fieldName);
        assertTrue(Modifier.isPublic(field.getModifiers()),
                fieldName + " must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                fieldName + " must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                fieldName + " must be final");
        assertEquals(String.class, field.getType(),
                fieldName + " must be of type String");

        String value = (String) field.get(null);
        assertNotNull(value, fieldName + " must not be null");
        assertFalse(value.isBlank(), fieldName + " must not be blank");
    }
}
