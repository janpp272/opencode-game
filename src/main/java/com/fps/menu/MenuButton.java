package com.fps.menu;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;

/**
 * Reusable menu button utility for jME guiNode-based menus.
 *
 * <p>Encapsulates a clickable rectangular button composed of a {@link Quad}
 * background with an {@link com.jme3.material.Material Unshaded.j3md} material
 * and a {@link BitmapText} label centered on it. Provides 2D bounding-box
 * hit testing for click and hover detection.
 *
 * <p>This is a view + hit-test component only. It does not register
 * input listeners. The owning AppState is responsible for querying
 * {@link #isClicked(float, float)} and {@link #isHovered(float, float)}
 * during its update loop or via its own input handling callback.
 *
 * <p>Z-ordering follows KL-022 conventions: background at z=1, text at z=2.
 *
 * <p>Coordinate system: jME's guiNode uses Y=0 at the bottom of the screen.
 * The Quad origin is the bottom-left corner. A button at (x, y) with size
 * (w, h) covers the area from (x, y) to (x+w, y+h).
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-015-29: Reusable click-based menu buttons</li>
 *   <li>REQ-015-30: Consistent button look and behavior across menus</li>
 * </ul>
 *
 * @see com.fps.hud.HudState HudState for the established Quad + Unshaded pattern
 */
public class MenuButton {

    /** Default background color for the button (dark gray, semi-transparent). */
    public static final ColorRGBA DEFAULT_COLOR = new ColorRGBA(0.3f, 0.3f, 0.3f, 0.8f);

    /** Default hover color for the button (lighter gray, semi-transparent). */
    public static final ColorRGBA DEFAULT_HOVER_COLOR = new ColorRGBA(0.5f, 0.5f, 0.5f, 0.9f);

    /** Z-depth for the background quad (KL-022). */
    public static final float BACKGROUND_Z = 1f;

    /** Z-depth for the text label (KL-022). */
    public static final float TEXT_Z = 2f;

    private final float x;
    private final float y;
    private final float width;
    private final float height;

    private final Geometry background;
    private final BitmapText label;
    private final Material material;
    private final Node node;

    private ColorRGBA normalColor;
    private ColorRGBA hoverColor;
    private boolean hovered;

    /**
     * Creates a new MenuButton.
     *
     * @param labelText    the text to display on the button
     * @param x            the x position of the button's bottom-left corner (screen pixels)
     * @param y            the y position of the button's bottom-left corner (screen pixels)
     * @param width        the width of the button in pixels
     * @param height       the height of the button in pixels
     * @param assetManager the jME AssetManager for loading materials and fonts
     */
    public MenuButton(String labelText, float x, float y, float width, float height,
                      AssetManager assetManager) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.normalColor = DEFAULT_COLOR.clone();
        this.hoverColor = DEFAULT_HOVER_COLOR.clone();
        this.hovered = false;

        this.node = new Node("MenuButton_" + labelText);

        // -- Background quad with Unshaded.j3md (KL-022) --
        Quad quad = new Quad(width, height);
        this.background = new Geometry("MenuButtonBg_" + labelText, quad);
        this.material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        this.material.setColor("Color", normalColor);
        this.background.setMaterial(material);
        this.background.setLocalTranslation(x, y, BACKGROUND_Z);
        this.node.attachChild(background);

        // -- BitmapText label centered on the button --
        BitmapFont guiFont = assetManager.loadFont("Interface/Fonts/Default.fnt");
        this.label = new BitmapText(guiFont);
        this.label.setText(labelText);
        this.label.setSize(guiFont.getCharSet().getRenderedSize());
        this.label.setColor(ColorRGBA.White);

        // Center the text within the button bounds
        float textX = x + (width - label.getLineWidth()) / 2f;
        // BitmapText renders from top-left, so add lineHeight to vertically center
        float textY = y + (height + label.getLineHeight()) / 2f;
        this.label.setLocalTranslation(textX, textY, TEXT_Z);
        this.node.attachChild(label);
    }

    /**
     * Returns true if the given cursor coordinates fall within the button's
     * bounding box. Uses simple 2D AABB hit testing.
     *
     * @param cursorX the cursor X position in screen pixels
     * @param cursorY the cursor Y position in screen pixels
     * @return true if the cursor is within the button bounds
     */
    public boolean isClicked(float cursorX, float cursorY) {
        return cursorX >= x && cursorX <= x + width
                && cursorY >= y && cursorY <= y + height;
    }

    /**
     * Returns true if the given cursor coordinates fall within the button's
     * bounding box. Alias for hit testing used for hover detection.
     *
     * @param cursorX the cursor X position in screen pixels
     * @param cursorY the cursor Y position in screen pixels
     * @return true if the cursor is within the button bounds
     */
    public boolean isHovered(float cursorX, float cursorY) {
        return cursorX >= x && cursorX <= x + width
                && cursorY >= y && cursorY <= y + height;
    }

    /**
     * Updates the button's visual state based on hover detection.
     * Changes the background color to the hover color when the cursor
     * is within bounds, and back to the normal color when it is not.
     *
     * @param cursorX the cursor X position in screen pixels
     * @param cursorY the cursor Y position in screen pixels
     */
    public void updateHover(float cursorX, float cursorY) {
        boolean nowHovered = isHovered(cursorX, cursorY);
        if (nowHovered != hovered) {
            hovered = nowHovered;
            if (hovered) {
                material.setColor("Color", hoverColor);
            } else {
                material.setColor("Color", normalColor);
            }
        }
    }

    /**
     * Attaches the button's node (background + label) to the given parent node.
     *
     * @param parent the parent node (typically the guiNode)
     */
    public void attachTo(Node parent) {
        parent.attachChild(node);
    }

    /**
     * Detaches the button's node from its parent, removing it from the scene graph.
     */
    public void detachFromParent() {
        node.removeFromParent();
    }

    /**
     * Returns the Node containing the button's background and label geometries.
     *
     * @return the button's container Node
     */
    public Node getNode() {
        return node;
    }

    /**
     * Sets the normal (non-hover) background color.
     *
     * @param color the normal background color
     */
    public void setNormalColor(ColorRGBA color) {
        this.normalColor = color.clone();
        if (!hovered) {
            material.setColor("Color", normalColor);
        }
    }

    /**
     * Sets the hover background color.
     *
     * @param color the hover background color
     */
    public void setHoverColor(ColorRGBA color) {
        this.hoverColor = color.clone();
        if (hovered) {
            material.setColor("Color", hoverColor);
        }
    }

    /**
     * Sets the label text color.
     *
     * @param color the text color
     */
    public void setTextColor(ColorRGBA color) {
        label.setColor(color);
    }

    /**
     * Returns the background Geometry.
     *
     * @return the background geometry
     */
    public Geometry getBackground() {
        return background;
    }

    /**
     * Returns the label BitmapText.
     *
     * @return the label text
     */
    public BitmapText getLabel() {
        return label;
    }
}
