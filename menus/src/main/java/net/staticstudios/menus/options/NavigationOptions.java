package net.staticstudios.menus.options;

import net.staticstudios.menus.button.Button;
import net.staticstudios.menus.button.SimpleButtonBuilder;
import net.staticstudios.menus.viewer.MenuViewer;
import org.bukkit.Material;

import java.util.Objects;

/** Presentation of the built-in navigation buttons, configured once when enabling StaticMenus. */
public final class NavigationOptions {
    private final Style back;
    private final Style previousPage;
    private final Style nextPage;

    private NavigationOptions(Builder builder) {
        this.back = builder.back;
        this.previousPage = builder.previousPage;
        this.nextPage = builder.nextPage;
    }

    public static Builder builder() {
        return new Builder();
    }

    public SimpleButtonBuilder back(MenuViewer viewer) {
        return style(viewer, back, Material.ARROW, "<red>Go Back");
    }

    public SimpleButtonBuilder previousPage(MenuViewer viewer) {
        return style(viewer, previousPage, Material.SPECTRAL_ARROW, "<yellow>Previous page");
    }

    public SimpleButtonBuilder nextPage(MenuViewer viewer) {
        return style(viewer, nextPage, Material.SPECTRAL_ARROW, "<yellow>Next page");
    }

    private SimpleButtonBuilder style(MenuViewer viewer, Style style, Material material, String name) {
        SimpleButtonBuilder button = Button.builder().mutableSimple().material(material).name(name);
        style.apply(viewer, button);
        return button;
    }

    @FunctionalInterface
    public interface Style {
        /**
         * Customize a fresh builder initialized with the default material and name.
         * Only presentation is used. The built-in button still handles clicks and navigation.
         */
        public void apply(MenuViewer viewer, SimpleButtonBuilder button);
    }

    public static final class Builder {
        private static final Style DEFAULT = (viewer, button) -> {};
        private Style back = DEFAULT;
        private Style previousPage = DEFAULT;
        private Style nextPage = DEFAULT;

        private Builder() {
        }

        public Builder back(Style style) {
            this.back = Objects.requireNonNull(style, "back");
            return this;
        }

        public Builder previousPage(Style style) {
            this.previousPage = Objects.requireNonNull(style, "previousPage");
            return this;
        }

        public Builder nextPage(Style style) {
            this.nextPage = Objects.requireNonNull(style, "nextPage");
            return this;
        }

        public NavigationOptions build() {
            return new NavigationOptions(this);
        }
    }
}
