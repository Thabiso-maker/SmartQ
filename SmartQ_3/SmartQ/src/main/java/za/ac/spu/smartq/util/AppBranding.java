package za.ac.spu.smartq.util;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Central place for SmartQ's logo/branding so every screen looks consistent.
 * The logo file lives at <project-root>/assets/smartq_logo.png and is loaded
 * relative to the working directory the app is launched from (SmartQ/).
 */
public class AppBranding {

    private static final String LOGO_PATH = "assets/smartq_logo.png";
    private static BufferedImage cachedLogo;

    private AppBranding() {
    }

    /** Loads the raw logo image, or null if it can't be found (app still runs fine without it). */
    public static BufferedImage loadLogo() {
        if (cachedLogo != null) return cachedLogo;
        try {
            File file = new File(LOGO_PATH);
            if (file.exists()) {
                cachedLogo = javax.imageio.ImageIO.read(file);
            }
        } catch (IOException e) {
            System.err.println("AppBranding.loadLogo: " + e.getMessage());
        }
        return cachedLogo;
    }

    /** Sets the window/taskbar icon for a frame. Safe to call even if the logo file is missing. */
    public static void applyIcon(JFrame frame) {
        BufferedImage logo = loadLogo();
        if (logo != null) {
            frame.setIconImage(logo);
        }
    }

    /** Returns a JLabel containing the logo scaled to the given width (height scales proportionally), centered. */
    public static JLabel createLogoLabel(int width) {
        BufferedImage logo = loadLogo();
        JLabel label = new JLabel();
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        if (logo != null) {
            int height = (int) (logo.getHeight() * (width / (double) logo.getWidth()));
            Image scaled = logo.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(scaled));
        }
        return label;
    }
}
