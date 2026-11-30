package gui.theme;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.prefs.Preferences;

/**
 * Singleton coordinator managing the active {@link Theme}, listener notifications,
 * and persistent user preferences via {@link Preferences}.
 */
public class ThemeManager {

    private static final String PREF_KEY = "active_theme";
    private static ThemeManager instance;

    private Theme currentTheme;
    private final List<Consumer<Theme>> listeners;

    private ThemeManager() {
        this.currentTheme = ThemeCatalog.DEFAULT;
        this.listeners = new ArrayList<>();
    }

    /**
     * Returns the singleton {@link ThemeManager} instance.
     *
     * @return shared ThemeManager instance
     */
    public static synchronized ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    /**
     * Applies the given theme and notifies all registered UI listeners.
     *
     * @param theme the theme to activate (defaults to {@link ThemeCatalog#DEFAULT} if null)
     */
    public void applyTheme(Theme theme) {
        this.currentTheme = (theme != null) ? theme : ThemeCatalog.DEFAULT;
        for (Consumer<Theme> listener : new ArrayList<>(listeners)) {
            listener.accept(this.currentTheme);
        }
    }

    /**
     * Registers a UI listener to be invoked whenever the active theme changes.
     *
     * @param listener consumer accepting the newly applied {@link Theme}
     */
    public void addListener(Consumer<Theme> listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Returns the currently active {@link Theme}.
     *
     * @return active theme
     */
    public Theme getCurrentTheme() {
        return currentTheme;
    }

    /**
     * Persists the selected theme name to user preferences.
     *
     * @param themeName name of the theme to save
     */
    public void savePreference(String themeName) {
        String value = (themeName != null && !themeName.isBlank())
                ? themeName
                : ThemeCatalog.DEFAULT.getName();
        Preferences.userNodeForPackage(ThemeManager.class).put(PREF_KEY, value);
    }

    /**
     * Loads the persisted theme name from user preferences.
     *
     * @return saved theme name, or {@code "Default (No Style)"} if absent
     */
    public String loadPreference() {
        return Preferences.userNodeForPackage(ThemeManager.class)
                .get(PREF_KEY, ThemeCatalog.DEFAULT.getName());
    }

    /**
     * Loads the saved theme preference on startup and applies it.
     */
    public void initialize() {
        Theme saved = ThemeCatalog.getByName(loadPreference());
        applyTheme(saved);
    }
}
