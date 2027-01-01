package net.staticstudios.menus.button;

import net.kyori.adventure.text.Component;
import net.staticstudios.menus.StaticMenus;
import net.staticstudios.menus.menu.Menu;
import net.staticstudios.menus.menu.PagedMenu;
import net.staticstudios.menus.viewer.MenuViewer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PreviousPageButton implements Button {
    protected PreviousPageButton() {
        ButtonRegistry.register("previous", "page", this);
    }

    @Nullable
    @Override
    public ItemStack getItemRepresentation(MenuViewer viewer, Menu menu) {
        return StaticMenus.getNavigationOptions().previousPage(viewer).buildNavigationItem();
    }

    @Override
    public void invokeActions(@NotNull Action action, @NotNull Menu menu, @NotNull MenuViewer viewer) {
        if (menu instanceof PagedMenu pagedMenu) {
            pagedMenu.previousPage();
        }
    }

    @Override
    public void setName(Component name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void componentDescription(List<Component> description) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean tick() {
        // no-op
        return false;
    }
}
