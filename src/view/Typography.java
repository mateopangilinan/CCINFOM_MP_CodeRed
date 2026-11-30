package view;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Typography.java
 *
 * Loads the bundled Poppins font files and provides regular, medium and bold fonts at requested
 * sizes. It falls back to a system font if a bundled font cannot be read.
 */
public final class Typography {
    private static final Font REGULAR = load("Poppins-Regular.ttf");
    private static final Font MEDIUM = load("Poppins-Medium.ttf");
    private static final Font BOLD = load("Poppins-SemiBold.ttf");

    private Typography() {}

    // Choose a bundled face for the requested style and size.
    public static Font font(int style, int size) {
        Font face = REGULAR;
        if ((style & Font.BOLD) != 0) {
            face = MEDIUM;
        }
        return sized(face, size);
    }

    // Return the bundled heading font at the requested size.
    public static Font bold(int size) {
        return sized(BOLD, size);
    }

    // Return the bundled medium-weight font for controls.
    public static Font medium(int size) {
        return sized(MEDIUM, size);
    }

    // Derive a font size without changing the original bundled face.
    private static Font sized(Font face, int size) {
        return face.deriveFont(
                Map.of(
                        TextAttribute.SIZE,
                        (float) size,
                        TextAttribute.KERNING,
                        TextAttribute.KERNING_ON));
    }

    // Load a font from the resources classpath; use a system font if the bundled file is
    // unavailable.
    private static Font load(String file) {
        try (InputStream in = Typography.class.getResourceAsStream("/fonts/" + file)) {
            if (in == null) throw new IOException("Missing bundled font");
            Font font = Font.createFont(Font.TRUETYPE_FONT, in);
            java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (IOException | FontFormatException e) {
            return new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        }
    }
}
