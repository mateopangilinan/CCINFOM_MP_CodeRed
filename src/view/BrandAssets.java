package view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * BrandAssets.java
 *
 * Loads the bundled CODE RED logo, trims transparent margins and scales it for Swing icons.
 * Shared loading keeps the same image and proportions across screens.
 */
public final class BrandAssets {
    private static final BufferedImage LOGO = load();

    private BrandAssets() {}

    // Wrap the scaled image in an icon that Swing controls can display.
    public static ImageIcon icon(int size) {
        return new ImageIcon(image(size));
    }

    // Scale the logo with its proportions preserved and center it in a square image.
    public static BufferedImage image(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        double scale = (double) (size - 2) / Math.max(LOGO.getWidth(), LOGO.getHeight());
        int width = (int) Math.round(LOGO.getWidth() * scale);
        int height = (int) Math.round(LOGO.getHeight() * scale);
        g.drawImage(LOGO, (size - width) / 2, (size - height) / 2, width, height, null);
        g.dispose();
        return image;
    }

    // Read the logo resource and trim transparent margins before using it.
    private static BufferedImage load() {
        try (var in = BrandAssets.class.getResourceAsStream("/branding/code-red-logo.png")) {
            if (in == null) throw new IOException("Missing app logo");
            BufferedImage image = ImageIO.read(in);
            // Exclude the transparent canvas margin when placing the existing asset.
            int left = image.getWidth(), top = image.getHeight(), right = 0, bottom = 0;
            for (int y = 0; y < image.getHeight(); y++)
                for (int x = 0; x < image.getWidth(); x++)
                    if ((image.getRGB(x, y) >>> 24) > 32) {
                        left = Math.min(left, x);
                        top = Math.min(top, y);
                        right = Math.max(right, x);
                        bottom = Math.max(bottom, y);
                    }
            return image.getSubimage(left, top, right - left + 1, bottom - top + 1);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load the app logo", e);
        }
    }
}
