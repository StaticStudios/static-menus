package net.staticstudios.menus.menu;

import net.staticstudios.menus.button.Button;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.ApiStatus;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.IntFunction;

/** A template can place the same button in several slots. Advance it once and refresh each copy. */
@ApiStatus.Internal
public final class ButtonTicker {
    private final Map<Button, Boolean> updates = new IdentityHashMap<>();

    public void tick(Menu menu, Inventory inventory, IntFunction<Button> buttonAt) {
        if (inventory == null) {
            return;
        }
        int size = inventory.getSize();
        try {
            for (int slot = 0; slot < size; slot++) {
                Button button = buttonAt.apply(slot);
                if (button == null || !updates.computeIfAbsent(button, Button::tick)) {
                    continue;
                }
                // An update callback can replace its own button.
                if (buttonAt.apply(slot) == button) {
                    inventory.setItem(slot, button.getItemRepresentation(menu.getViewer(), menu));
                }
            }
        } finally {
            updates.clear();
        }
    }
}
