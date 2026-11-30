package service;

import java.io.File;

/**
 * Utility class providing shared file-export helpers for the GUI and service layers.
 */
public final class ExportUtil {

    private ExportUtil() {
        // Utility class; prevent instantiation.
    }

    /**
     * Resolves the default export directory, preferring the user's Desktop folder
     * and falling back to the user's home directory when Desktop is unavailable.
     *
     * @return target export directory {@link File}
     */
    public static File getExportDirectory() {
        File desktop = new File(System.getProperty("user.home"), "Desktop");
        if (desktop.exists() && desktop.isDirectory()) {
            return desktop;
        }
        return new File(System.getProperty("user.home"));
    }
}
