package net.staticstudios.menus.menu;

import net.kyori.adventure.text.Component;
import net.staticstudios.menus.button.Button;
import net.staticstudios.menus.options.MenuOptions;
import net.staticstudios.menus.viewer.MenuViewer;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class MenuButtonTest {
    private final Component title = Component.text("Test");
    private final MenuViewer viewer = mock(MenuViewer.class);
    private final MenuOptions options = new MenuOptions();
    private final Inventory inventory = mock(Inventory.class);
    private final Button first = mock(Button.class);
    private final Button second = mock(Button.class);
    private final ItemStack next = mock(ItemStack.class);
    private final Button cycle = Button.cycling(2, 2, index -> index == 0 ? first : second);

    private void open(Menu menu) {
        when(inventory.getSize()).thenReturn(9);
        when(second.getItemRepresentation(viewer, menu)).thenReturn(next);
        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(() -> Bukkit.createInventory(menu, 9, title)).thenReturn(inventory);
            assertSame(inventory, menu.getInventory());
        }
        clearInvocations(inventory);
    }

    @Test
    public void onlyTicksVisibleButtonsAndResumesAPartialFrameOnReturn() {
        Button fixed = mock(Button.class);
        PagedMenu menu = new PagedMenu("pages", viewer, title, Map.of(), """
                R########
                """.strip(), 'R', Button.EMPTY, false, List.of(fixed, cycle), Map.of(), options);
        open(menu);
        menu.tick();
        menu.tick();
        verifyNoInteractions(first, second);
        verify(fixed, times(2)).tick();
        menu.nextPage();
        clearInvocations(fixed);
        menu.tick();
        verifyNoInteractions(fixed);
        menu.previousPage();
        menu.tick();
        menu.tick();
        menu.nextPage();
        verifyNoInteractions(second);
        clearInvocations(fixed);
        menu.tick();
        verifyNoInteractions(fixed);
        verify(inventory).setItem(0, next);
        assertSame(inventory, menu.getInventory());
    }

    @Test
    public void redrawsOnlyTheChangedSlotInASimpleMenu() {
        List<Button> buttons = new ArrayList<>(Collections.nCopies(9, Button.EMPTY));
        buttons.set(4, cycle);
        SimpleMenu menu = new SimpleMenu("simple", viewer, title, 9, Map.of(), buttons, options);
        open(menu);
        menu.tick();
        menu.tick();
        verify(inventory).setItem(4, next);
        verify(inventory).setItem(anyInt(), nullable(ItemStack.class));
    }

    @Test
    public void updatesCannotOverwriteAReplacementInstalledByTheCallback() {
        List<Button> buttons = new ArrayList<>(Collections.nCopies(9, Button.EMPTY));
        buttons.set(4, first);
        SimpleMenu menu = new SimpleMenu("replacement", viewer, title, 9, Map.of(), buttons, options);
        open(menu);
        when(first.tick()).thenAnswer(call -> {
            menu.setButton(4, second);
            return true;
        });
        menu.tick();
        assertSame(second, menu.getButton(4));
        verify(inventory).setItem(4, next);
        verify(inventory).setItem(anyInt(), nullable(ItemStack.class));
    }

    @Test
    public void aRepeatedTemplateMarkerAdvancesOnceAndRefreshesBothSlots() {
        TemplatedMenu menu = new TemplatedMenu("template", viewer, title, 9, Map.of(), """
                ##X###X##
                """.strip(), Map.of('X', cycle), options);
        open(menu);
        menu.tick();
        verifyNoInteractions(second);
        menu.tick();
        verify(inventory).setItem(2, next);
        verify(inventory).setItem(6, next);
    }

    @Test
    public void neverReplacesPlayerItemsWhenRefreshingAnInteractableMenu() {
        InteractableMenu menu = new InteractableMenu("input", viewer, title, 9, Map.of(), """
                XXXXXXXXB
                """.strip(), 'X', Map.of('B', cycle), options.defaultPlaceholder(cycle),
                List.of(), List.of(), ignored -> true);
        open(menu);
        menu.tick();
        menu.tick();
        verify(inventory).setItem(8, next);
        for (int slot = 0; slot < 8; slot++) {
            verify(inventory, never()).setItem(slot, next);
        }
    }
}
